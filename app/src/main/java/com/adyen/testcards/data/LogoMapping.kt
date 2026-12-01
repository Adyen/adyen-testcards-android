package com.adyen.testcards.data

import androidx.annotation.DrawableRes
import com.adyen.testcards.R

internal object LogoMapping {

    fun getResourceId(type: String): Int? = when (type) {
        "amex" -> R.drawable.ic_pm_amex
        "cartebancaire" -> R.drawable.ic_pm_carte_bancaire
        "cup" -> R.drawable.ic_pm_unionpay
        "dankort" -> R.drawable.ic_pm_dankort
        "diners" -> R.drawable.ic_pm_diners
        "discover" -> R.drawable.ic_pm_discover
        "jcb" -> R.drawable.ic_pm_jcb
        "maestro" -> R.drawable.ic_pm_maestro
        "mc" -> R.drawable.ic_pm_mastercard
        "visa" -> R.drawable.ic_pm_visa
        "vpay" -> R.drawable.ic_pm_vpay
        else -> null
    }

    /**
     * Icons per payment method ID (the docs section anchor). Payment methods that are not listed use the card icon.
     */
    val paymentMethodIcons: Map<String, Int> = buildMap {
        put("gift-cards", R.drawable.ic_pm_gift_card)
        put("upi", R.drawable.ic_pm_upi)
        listOf("ach", "bacs", "blik", "boleto", "eps", "ideal", "paybybank", "sepa-direct-debit")
            .forEach { put(it, R.drawable.ic_pm_bank) }
        listOf("alipay", "alipay-hong-kong", "doku-wallet").forEach { put(it, R.drawable.ic_pm_wallet) }
    }

    @DrawableRes
    fun getPaymentMethodIcon(paymentMethodId: String): Int =
        paymentMethodIcons[paymentMethodId] ?: R.drawable.ic_pm_card
}
