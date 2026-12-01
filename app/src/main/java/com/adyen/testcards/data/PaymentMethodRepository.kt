package com.adyen.testcards.data

import com.adyen.testcards.domain.PaymentMethods
import javax.inject.Inject
import javax.inject.Singleton

internal interface PaymentMethodRepository {

    /**
     * Returns the bundled test cards and payment methods.
     */
    suspend fun getPaymentMethods(): PaymentMethods
}

@Singleton
internal class DefaultPaymentMethodRepository @Inject constructor(
    private val testDataSource: TestDataSource,
) : PaymentMethodRepository {

    override suspend fun getPaymentMethods(): PaymentMethods {
        val testData = testDataSource.getTestData()
        return PaymentMethods(
            creditCards = testData.cardGroups.map { it.toDomain() },
            paymentMethods = testData.paymentMethods.map { it.toDomain() },
        )
    }
}
