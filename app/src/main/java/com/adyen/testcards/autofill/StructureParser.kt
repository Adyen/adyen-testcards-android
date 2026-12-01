package com.adyen.testcards.autofill

import android.app.assist.AssistStructure
import android.app.assist.AssistStructure.ViewNode
import android.text.InputType
import android.util.Log
import android.view.View
import androidx.autofill.HintConstants

internal class StructureParser {

    fun parse(structure: AssistStructure): ParsedStructure? {
        val result = ParsedStructure()

        for (i in 0 until structure.windowNodeCount) {
            val node = structure.getWindowNodeAt(i)
            // The title isn't annotated for nullability, so null is handled instead of crashing the service.
            val applicationId = node.title?.toString()?.substringBefore('/').orEmpty()
            when {
                blockedAppIds.any { applicationId.startsWith(it) } -> {
                    // Off by default, as it logs which apps are autofilled. Enable with
                    // `adb shell setprop log.tag.StructureParser DEBUG`.
                    if (Log.isLoggable(TAG, Log.DEBUG)) Log.d(TAG, "Application ID ignored: $applicationId")
                }

                else -> parseNode(node.rootViewNode, result)
            }
        }

        if (result.usernameId == null && result.passwordId != null) {
            result.usernameId = result.usernameCandidate
        }

        return if (result.isValid()) {
            result
        } else {
            null
        }
    }

    private fun parseNode(node: ViewNode, result: ParsedStructure) {
        if (node.visibility == View.VISIBLE) {
            if (node.autofillId != null) {
                if (!node.autofillHints.isNullOrEmpty()) {
                    parseNodeByAutofillHint(node, result)
                } else if (node.htmlInfo != null) {
                    parseNodeByHtmlInfo(node, result)
                } else {
                    parseNodeByInputType(node, result)
                }
            }

            for (i in 0 until node.childCount) {
                parseNode(node.getChildAt(i), result)
            }
        }
    }

    private fun parseNodeByAutofillHint(node: ViewNode, result: ParsedStructure) {
        node.autofillHints?.forEach { hint ->
            when (fieldForHint(hint)) {
                HintField.USERNAME -> {
                    if (result.passwordId == null) {
                        result.usernameId = node.autofillId
                    } else {
                        result.usernameCandidate = node.autofillId
                    }
                }

                HintField.PASSWORD -> result.passwordId = node.autofillId

                HintField.CREDIT_CARD_NUMBER -> result.creditCardNumberId = node.autofillId

                HintField.CREDIT_CARD_EXPIRY_DATE -> result.creditCardExpiryDateId = node.autofillId

                HintField.CREDIT_CARD_SECURITY_CODE -> result.creditCardSecurityCodeId = node.autofillId

                HintField.GIFT_CARD_NUMBER -> result.giftCardNumberId = node.autofillId

                HintField.GIFT_CARD_PIN -> result.giftCardPinId = node.autofillId

                HintField.UPI_VPA -> result.upiVpaId = node.autofillId

                null -> Unit
            }
        }
    }

    private fun parseNodeByHtmlInfo(node: ViewNode, result: ParsedStructure) {
        val htmlInfo = node.htmlInfo
        if (htmlInfo?.tag?.lowercase() == "input") {
            htmlInfo.attributes?.forEach { attrPair ->
                if (attrPair?.first?.lowercase() == "type") {
                    when (attrPair.second?.lowercase()) {
                        ATTR_TEL, ATTR_EMAIL -> {
                            if (result.passwordId == null) {
                                result.usernameId = node.autofillId
                            }
                        }

                        ATTR_TEXT -> {
                            if (result.passwordId == null) {
                                result.usernameCandidate = node.autofillId
                            }
                        }

                        ATTR_PASSWORD -> {
                            result.passwordId = node.autofillId
                        }
                    }
                }
            }
        }
    }

    private fun parseNodeByInputType(node: ViewNode, result: ParsedStructure) {
        when (node.inputType and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_TEXT -> parseByInputTypeText(node, result)
            InputType.TYPE_CLASS_NUMBER -> parseByInputTypeNumber(node, result)
            InputType.TYPE_NULL -> parseByInputTypeNull(node, result)
        }
    }

    private fun parseByInputTypeText(node: ViewNode, result: ParsedStructure) {
        when (node.inputType and InputType.TYPE_MASK_VARIATION) {
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> {
                if (result.passwordId == null) {
                    result.usernameId = node.autofillId
                }
            }

            InputType.TYPE_TEXT_VARIATION_NORMAL,
            InputType.TYPE_TEXT_VARIATION_PERSON_NAME,
            InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT -> {
                if (result.passwordId == null) {
                    result.usernameCandidate = node.autofillId
                }
            }

            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD -> {
                result.passwordId = node.autofillId
            }
        }
    }

    private fun parseByInputTypeNumber(node: ViewNode, result: ParsedStructure) {
        when (node.inputType and InputType.TYPE_MASK_VARIATION) {
            InputType.TYPE_NUMBER_VARIATION_NORMAL -> {
                if (result.usernameCandidate == null) {
                    result.usernameCandidate = node.autofillId
                }
            }

            InputType.TYPE_NUMBER_VARIATION_PASSWORD -> {
                result.passwordId = node.autofillId
            }
        }
    }

    private fun parseByInputTypeNull(node: ViewNode, result: ParsedStructure) {
        when (node.className) {
            EDIT_TEXT_CLASSNAME,
            APP_COMPAT_EDIT_TEXT_CLASSNAME -> {
                if (result.passwordId == null) {
                    result.usernameCandidate = node.autofillId
                }
            }
        }
    }

    companion object {
        private const val TAG = "StructureParser"

        private const val AUTOFILL_HINT_EMAIL = "email"
        private const val AUTOFILL_HINT_LOGIN = "login"

        private val WHITESPACE = Regex("\\s+")

        // Lowercase, as the hint words are lowercased before they are compared.
        private val CREDIT_CARD_NUMBER_HINTS = setOf(View.AUTOFILL_HINT_CREDIT_CARD_NUMBER.lowercase(), "cc-number")
        private val CREDIT_CARD_EXPIRY_DATE_HINTS =
            setOf(View.AUTOFILL_HINT_CREDIT_CARD_EXPIRATION_DATE.lowercase(), "cc-exp")
        private val CREDIT_CARD_SECURITY_CODE_HINTS =
            setOf(View.AUTOFILL_HINT_CREDIT_CARD_SECURITY_CODE.lowercase(), "cc-csc")

        private const val ATTR_EMAIL = "email"
        private const val ATTR_PASSWORD = "password"
        private const val ATTR_TEL = "tel"
        private const val ATTR_TEXT = "text"

        private const val EDIT_TEXT_CLASSNAME = "android.widget.EditText"
        private const val APP_COMPAT_EDIT_TEXT_CLASSNAME = "androidx.appcompat.widget.AppCompatEditText"

        private val blockedAppIds = listOf(
            "PopupWindow:",
            "com.android.settings",
            "com.google.android.settings",
        )

        /**
         * Returns the field that an autofill [hint] stands for, or `null` when it isn't supported.
         */
        internal fun fieldForHint(hint: String): HintField? {
            // Card hints are compared per word, so "cc-exp-month" doesn't count as "cc-exp". Web hints can have several
            // words, for example "billing cc-exp".
            val words = hint.lowercase().split(WHITESPACE)
            fun matches(hints: Set<String>) = words.any { it in hints }
            return when {
                hint.contains(View.AUTOFILL_HINT_USERNAME, true) ||
                    hint.contains(View.AUTOFILL_HINT_EMAIL_ADDRESS, true) ||
                    hint.contains(View.AUTOFILL_HINT_PHONE, true) ||
                    hint.contains(AUTOFILL_HINT_EMAIL, true) ||
                    hint.contains(AUTOFILL_HINT_LOGIN, true) -> HintField.USERNAME

                hint.contains(View.AUTOFILL_HINT_PASSWORD, true) -> HintField.PASSWORD

                matches(CREDIT_CARD_NUMBER_HINTS) -> HintField.CREDIT_CARD_NUMBER

                matches(CREDIT_CARD_EXPIRY_DATE_HINTS) -> HintField.CREDIT_CARD_EXPIRY_DATE

                matches(CREDIT_CARD_SECURITY_CODE_HINTS) -> HintField.CREDIT_CARD_SECURITY_CODE

                hint.contains(HintConstants.AUTOFILL_HINT_GIFT_CARD_NUMBER, true) -> HintField.GIFT_CARD_NUMBER

                hint.contains(HintConstants.AUTOFILL_HINT_GIFT_CARD_PIN, true) -> HintField.GIFT_CARD_PIN

                hint.contains(HintConstants.AUTOFILL_HINT_UPI_VPA, true) -> HintField.UPI_VPA

                else -> null
            }
        }
    }
}

/**
 * A form field that can be recognized by its autofill hint.
 */
internal enum class HintField {
    USERNAME,
    PASSWORD,
    CREDIT_CARD_NUMBER,
    CREDIT_CARD_EXPIRY_DATE,
    CREDIT_CARD_SECURITY_CODE,
    GIFT_CARD_NUMBER,
    GIFT_CARD_PIN,
    UPI_VPA,
}
