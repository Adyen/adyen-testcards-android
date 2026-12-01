package com.adyen.testcards.ui

import com.adyen.testcards.domain.CombinedPaymentMethods

/**
 * State of a screen that lists the payment methods, such as the main screen and the autofill sheet.
 */
internal sealed interface PaymentMethodsUIState {

    val query: String

    data class Loading(override val query: String) : PaymentMethodsUIState

    data class Content(
        override val query: String,
        val paymentMethods: CombinedPaymentMethods,
    ) : PaymentMethodsUIState

    /**
     * Nothing to list, usually because the search query has no matches.
     */
    data class Empty(override val query: String) : PaymentMethodsUIState

    data class Error(override val query: String) : PaymentMethodsUIState
}
