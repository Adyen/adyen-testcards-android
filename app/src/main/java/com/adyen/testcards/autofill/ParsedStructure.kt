package com.adyen.testcards.autofill

import android.os.Parcelable
import android.view.autofill.AutofillId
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

    fun allIds() = listOfNotNull(
        creditCardNumberId,
        creditCardExpiryDateId,
        creditCardSecurityCodeId,
        giftCardNumberId,
        giftCardPinId,
        upiVpaId,
        usernameId,
        passwordId,
    )
}
