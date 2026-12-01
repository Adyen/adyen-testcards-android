package com.adyen.testcards.domain

import android.os.Build
import android.service.autofill.Dataset
import android.service.autofill.Field
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import com.adyen.testcards.autofill.ParsedStructure
import javax.inject.Inject

internal class CreateDatasetUseCase @Inject constructor() {

    fun createDataset(item: TestDataItem, parsedStructure: ParsedStructure): Dataset {
        val datasetBuilder = Dataset.Builder()

        AutofillFieldMapping.values(item, parsedStructure.targets()).forEach { (target, value) ->
            val autofillId = parsedStructure.autofillIdFor(target) ?: return@forEach
            datasetBuilder.setValueCompat(autofillId, AutofillValue.forText(value))
        }

        return datasetBuilder.build()
    }

    private fun Dataset.Builder.setValueCompat(id: AutofillId, autofillValue: AutofillValue) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setField(id, Field.Builder().setValue(autofillValue).build())
        } else {
            @Suppress("DEPRECATION")
            setValue(id, autofillValue)
        }
    }
}
