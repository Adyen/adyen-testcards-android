package com.adyen.testcards.data

import javax.inject.Inject
import javax.inject.Singleton

internal interface PaymentMethodRepository {

    suspend fun getCreditCards(): List<CreditCardGroupData>

    suspend fun getPaymentMethods(): List<PaymentMethodData>
}

@Singleton
internal class DefaultPaymentMethodRepository @Inject constructor(
    private val testDataSource: TestDataSource,
) : PaymentMethodRepository {

    override suspend fun getCreditCards(): List<CreditCardGroupData> = testDataSource.getTestData().cardGroups

    override suspend fun getPaymentMethods(): List<PaymentMethodData> = testDataSource.getTestData().paymentMethods
}
