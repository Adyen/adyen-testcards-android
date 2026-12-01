package com.adyen.testcards.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.adyen.testcards.R

private val IconShape = RoundedCornerShape(5.dp)

@Composable
internal fun PaymentMethodIcon(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    width: Dp = 36.dp,
    contentDescription: String? = null,
) {
    Image(
        imageVector = ImageVector.vectorResource(resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .width(width)
            .clip(IconShape)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, IconShape),
    )
}

@Preview(showBackground = true)
@Composable
private fun PaymentMethodIconPreview() {
    Column {
        PaymentMethodIcon(R.drawable.ic_pm_bank)
        Spacer(Modifier.padding(4.dp))
        PaymentMethodIcon(R.drawable.ic_pm_visa)
    }
}
