package com.adyen.testcards.autofill

import android.view.View
import androidx.autofill.HintConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StructureParserTest {

    private fun field(hint: String) = StructureParser.fieldForHint(hint)

    @Test
    fun `recognizes Android card hints`() {
        assertEquals(HintField.CREDIT_CARD_NUMBER, field(View.AUTOFILL_HINT_CREDIT_CARD_NUMBER))
        assertEquals(HintField.CREDIT_CARD_EXPIRY_DATE, field(View.AUTOFILL_HINT_CREDIT_CARD_EXPIRATION_DATE))
        assertEquals(HintField.CREDIT_CARD_SECURITY_CODE, field(View.AUTOFILL_HINT_CREDIT_CARD_SECURITY_CODE))
    }

    @Test
    fun `recognizes web card hints`() {
        assertEquals(HintField.CREDIT_CARD_NUMBER, field("cc-number"))
        assertEquals(HintField.CREDIT_CARD_EXPIRY_DATE, field("cc-exp"))
        assertEquals(HintField.CREDIT_CARD_SECURITY_CODE, field("cc-csc"))
    }

    @Test
    fun `recognizes card hints with several words`() {
        assertEquals(HintField.CREDIT_CARD_NUMBER, field("billing cc-number"))
        assertEquals(HintField.CREDIT_CARD_EXPIRY_DATE, field("section-payment  billing CC-EXP"))
    }

    @Test
    fun `does not take expiry month or year fields for the expiry date`() {
        assertNull(field("cc-exp-month"))
        assertNull(field("cc-exp-year"))
        assertNull(field(View.AUTOFILL_HINT_CREDIT_CARD_EXPIRATION_MONTH))
        assertNull(field(View.AUTOFILL_HINT_CREDIT_CARD_EXPIRATION_YEAR))
    }

    @Test
    fun `recognizes username and password hints`() {
        assertEquals(HintField.USERNAME, field(View.AUTOFILL_HINT_USERNAME))
        assertEquals(HintField.USERNAME, field(View.AUTOFILL_HINT_EMAIL_ADDRESS))
        assertEquals(HintField.USERNAME, field(View.AUTOFILL_HINT_PHONE))
        assertEquals(HintField.USERNAME, field("email"))
        assertEquals(HintField.USERNAME, field("login"))
        assertEquals(HintField.PASSWORD, field(View.AUTOFILL_HINT_PASSWORD))
        assertEquals(HintField.PASSWORD, field("current-password"))
    }

    @Test
    fun `recognizes gift card and UPI hints`() {
        assertEquals(HintField.GIFT_CARD_NUMBER, field(HintConstants.AUTOFILL_HINT_GIFT_CARD_NUMBER))
        assertEquals(HintField.GIFT_CARD_PIN, field(HintConstants.AUTOFILL_HINT_GIFT_CARD_PIN))
        assertEquals(HintField.UPI_VPA, field(HintConstants.AUTOFILL_HINT_UPI_VPA))
    }

    @Test
    fun `ignores unsupported hints`() {
        assertNull(field(View.AUTOFILL_HINT_POSTAL_CODE))
        assertNull(field("cc-name"))
    }
}
