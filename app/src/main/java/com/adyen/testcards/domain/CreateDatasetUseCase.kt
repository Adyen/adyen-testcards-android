package com.adyen.testcards.domain

import android.os.Build
import android.service.autofill.Dataset
import android.service.autofill.Field
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import com.adyen.testcards.autofill.ParsedStructure
import javax.inject.Inject

internal class CreateDatasetUseCase @Inject constructor() {

    fun createDataset(input: Any, parsedStructure: ParsedStructure): Dataset = when (input) {
        is CreditCard -> createCreditCardDataset(input, parsedStructure)
        is PaymentMethodEntry -> createPaymentMethodEntryDataset(input, parsedStructure)
        else -> error("Unknown input: $input")
    }

    private fun createCreditCardDataset(card: CreditCard, parsedStructure: ParsedStructure): Dataset {
        val datasetBuilder = Dataset.Builder()

        with(parsedStructure) {
            creditCardNumberId?.let {
                datasetBuilder.setValueCompat(it, AutofillValue.forText(card.number.replaceSpaces()))
            }
            creditCardExpiryDateId?.let {
                datasetBuilder.setValueCompat(it, AutofillValue.forText(card.expiryDate))
            }
            creditCardSecurityCodeId?.let {
                datasetBuilder.setValueCompat(it, AutofillValue.forText(card.securityCode))
            }
        }

        return datasetBuilder.build()
    }

    private fun createPaymentMethodEntryDataset(entry: PaymentMethodEntry, parsedStructure: ParsedStructure): Dataset {
        val datasetBuilder = Dataset.Builder()

        AutofillFieldMapping.values(entry, AutofillTarget.entries.toSet()).forEach { (target, value) ->
            val autofillId = parsedStructure.autofillIdFor(target) ?: return@forEach
            val text = if (target == AutofillTarget.GIFT_CARD_NUMBER) value.replaceSpaces() else value
            datasetBuilder.setValueCompat(autofillId, AutofillValue.forText(text))
        }

        return datasetBuilder.build()
    }

    private fun ParsedStructure.autofillIdFor(target: AutofillTarget): AutofillId? = when (target) {
        AutofillTarget.GIFT_CARD_NUMBER -> giftCardNumberId
        AutofillTarget.GIFT_CARD_PIN -> giftCardPinId
        AutofillTarget.UPI_VPA -> upiVpaId
        AutofillTarget.USERNAME -> usernameId
        AutofillTarget.PASSWORD -> passwordId
    }

    private fun Dataset.Builder.setValueCompat(
        id: AutofillId,
        autofillValue: AutofillValue?
    ): Dataset.Builder {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setField(
                id,
                autofillValue?.let {
                    Field.Builder()
                        .setValue(it)
                        .build()
                },
            )
        } else {
            @Suppress("DEPRECATION")
            setValue(id, autofillValue)
        }
        return this
    }

    private fun String.replaceSpaces(): String {
        return this.replace(" ", "")
    }
}
