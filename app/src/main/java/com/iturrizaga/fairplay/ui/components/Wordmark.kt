package com.iturrizaga.fairplay.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.Coral

@Composable
fun Wordmark(label: String, modifier: Modifier = Modifier) {
    val text = buildAnnotatedString {
        withStyle(SpanStyle(color = Cloud, fontWeight = FontWeight.Black)) { append("convocados") }
        withStyle(SpanStyle(color = Coral, fontWeight = FontWeight.Black)) { append(".") }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall,
        modifier = modifier.semantics { contentDescription = label }
    )
}
