package com.shaiws.shabbat.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun Glyph(@DrawableRes id: Int, size: Dp = 24.dp, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant, label: String? = null) =
    Icon(painterResource(id), contentDescription = label, modifier = Modifier.size(size), tint = tint)

@Composable
internal fun BarButton(@DrawableRes id: Int, label: String, onClick: () -> Unit) =
    IconButton(onClick = onClick) { Glyph(id, label = label) }

@Composable
internal fun SectionTitle(text: String) = Text(
    text, Modifier.padding(start = 28.dp, end = 28.dp, top = 14.dp, bottom = 6.dp),
    fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
internal fun SoftCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.padding(horizontal = 16.dp).fillMaxWidth().shadow(3.dp, shape).clip(shape).background(LocalExtra.current.card),
        content = content,
    )
}

/** The small square with a day number, used in lists. */
@Composable
internal fun DateTile(top: String, bottom: String) {
    Column(
        Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(LocalExtra.current.tint),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Text(top, fontSize = 17.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
        Text(bottom, fontSize = 11.sp, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Times are always left to right. */
@Composable
internal fun TimeText(text: String, size: Int, modifier: Modifier = Modifier, color: Color = Color.Unspecified, weight: FontWeight = FontWeight.Normal) =
    Text(text, modifier, color = color, fontSize = size.sp, lineHeight = (size * 1.2f).sp, fontWeight = weight,
        style = TextStyle(textDirection = TextDirection.Ltr, fontFeatureSettings = "tnum"), maxLines = 1)
