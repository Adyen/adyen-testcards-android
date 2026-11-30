package com.adyen.testcards.data

import javax.inject.Inject
import javax.inject.Singleton

internal interface PaymentMethodRepository {

    suspend fun getCreditCards(): List<CreditCardGroupData>

    suspend fun getGiftCards(): List<GiftCardData>

    suspend fun getIBANs(): List<IBANData>

    suspend fun getUPIs(): List<UPIData>

    suspend fun getUsernamePasswords(): List<UsernamePasswordData>
}

@Singleton
internal class DefaultPaymentMethodRepository @Inject constructor(
    private val testDataSource: TestDataSource,
) : PaymentMethodRepository {

    override suspend fun getCreditCards(): List<CreditCardGroupData> = testDataSource.getTestData().cardGroups

    override suspend fun getGiftCards(): List<GiftCardData> = entries(GIFT_CARDS).mapNotNull { (_, entry) ->
        GiftCardData(
            number = entry["number"] ?: entry["card-number"] ?: return@mapNotNull null,
            securityCode = entry["security-code"] ?: entry["pin"].orEmpty(),
            type = entry["type"] ?: entry["card-type"].orEmpty(),
            logo = GIFT_CARD_LOGO,
        )
    }

    override suspend fun getIBANs(): List<IBANData> = entries(SEPA_DIRECT_DEBIT).mapNotNull { (_, entry) ->
        IBANData(
            iban = entry["iban"] ?: return@mapNotNull null,
            holderName = entry["account-name"].orEmpty(),
            issuingCountry = entry["country-region"].orEmpty(),
        )
    }

    override suspend fun getUPIs(): List<UPIData> = entries(UPI).mapNotNull { (_, entry) ->
        UPIData(virtualPaymentAddress = entry["virtual-payment-address"] ?: return@mapNotNull null)
    }

    override suspend fun getUsernamePasswords(): List<UsernamePasswordData> =
        entries(*USERNAME_PASSWORD_METHODS).mapNotNull { (method, entry) ->
            UsernamePasswordData(
                username = entry["username"] ?: return@mapNotNull null,
                password = entry["password"] ?: entry["pin"] ?: return@mapNotNull null,
                type = listOfNotNull(method.name, entry.context).joinToString(" - "),
            )
        }

    private suspend fun entries(vararg methodIds: String): List<Pair<PaymentMethodData, PaymentMethodEntryData>> =
        testDataSource.getTestData().paymentMethods
            .filter { it.id in methodIds }
            .flatMap { method -> method.entries.map { method to it } }

    companion object {
        private const val GIFT_CARDS = "gift-cards"
        private const val GIFT_CARD_LOGO = "giftcard"
        private const val SEPA_DIRECT_DEBIT = "sepa-direct-debit"
        private const val UPI = "upi"
        private val USERNAME_PASSWORD_METHODS = arrayOf("alipay", "alipay-hong-kong", "paybybank")
    }
}
