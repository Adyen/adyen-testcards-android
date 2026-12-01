package com.adyen.testcards.autofill

import android.os.Parcelable
import android.view.autofill.AutofillId
import com.adyen.testcards.domain.AutofillTarget
import kotlinx.parcelize.Parcelize

/**
 * The fields of a form that can be autofilled, as found by [StructureParser].
 */
@Parcelize
internal data class ParsedStructure(
    val creditCardNumberId: AutofillId? = null,
    val creditCardExpiryDateId: AutofillId? = null,
    val creditCardSecurityCodeId: AutofillId? = null,
    val giftCardNumberId: AutofillId? = null,
    val giftCardPinId: AutofillId? = null,
    val upiVpaId: AutofillId? = null,
    val usernameId: AutofillId? = null,
    val passwordId: AutofillId? = null,
) : Parcelable {

    fun autofillIdFor(target: AutofillTarget): AutofillId? = when (target) {
        AutofillTarget.CREDIT_CARD_NUMBER -> creditCardNumberId
        AutofillTarget.CREDIT_CARD_EXPIRY_DATE -> creditCardExpiryDateId
        AutofillTarget.CREDIT_CARD_SECURITY_CODE -> creditCardSecurityCodeId
        AutofillTarget.GIFT_CARD_NUMBER -> giftCardNumberId
        AutofillTarget.GIFT_CARD_PIN -> giftCardPinId
        AutofillTarget.UPI_VPA -> upiVpaId
        AutofillTarget.USERNAME -> usernameId
        AutofillTarget.PASSWORD -> passwordId
    }

    /**
     * The targets that the form has a field for.
     */
    fun targets(): Set<AutofillTarget> = AutofillTarget.entries.filterTo(mutableSetOf()) { autofillIdFor(it) != null }

    fun allIds(): List<AutofillId> = AutofillTarget.entries.mapNotNull { autofillIdFor(it) }
}
