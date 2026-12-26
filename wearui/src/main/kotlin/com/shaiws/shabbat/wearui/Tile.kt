package com.shaiws.shabbat.wearui

import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_MEDIUM
import androidx.wear.protolayout.LayoutElementBuilders.FontStyle
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.LayoutElementBuilders.Text
import androidx.wear.protolayout.ModifiersBuilders.Background
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ModifiersBuilders.Corner
import androidx.wear.protolayout.ModifiersBuilders.Modifiers
import androidx.wear.protolayout.ModifiersBuilders.Padding
import com.shaiws.shabbat.core.Hebrew
import com.shaiws.shabbat.core.Period

/**
 * The swipe-over tile: the parasha, entry and exit, and a button into the app.
 * [rtlSystem] says whether the watch already lays rows out right to left, so entry always ends up on the right.
 */
fun tileLayout(period: Period?, open: Clickable, rtlSystem: Boolean): LayoutElement {
    val column = Column.Builder()
    if (period == null) {
        column.addContent(text("פתחו את האפליקציה", 13f, 0xFFFFFFFF))
    } else {
        val entry = box("כניסה", Hebrew.time(period.start.toLocalTime()))
        val exit = box("יציאה", Hebrew.time(period.end.toLocalTime()))
        val row = Row.Builder()
            .addContent(if (rtlSystem) entry else exit)
            .addContent(Spacer.Builder().setWidth(dp(8f)).build())
            .addContent(if (rtlSystem) exit else entry)
        column.addContent(text(period.title, 13f, 0xFFC3C6CF))
            .addContent(Spacer.Builder().setHeight(dp(8f)).build())
            .addContent(row.build())
    }
    column.addContent(Spacer.Builder().setHeight(dp(12f)).build())
        .addContent(
            Box.Builder()
                .setModifiers(
                    Modifiers.Builder().setClickable(open)
                        .setBackground(background(0xFFFFC978, 99f))
                        .setPadding(Padding.Builder().setStart(dp(24f)).setEnd(dp(24f)).setTop(dp(6f)).setBottom(dp(6f)).build())
                        .build()
                )
                .addContent(text("פתיחה", 13f, 0xFF3D2600))
                .build()
        )
    return Box.Builder().setWidth(expand()).setHeight(expand()).addContent(column.build()).build()
}

private fun text(value: String, size: Float, color: Long) = Text.Builder()
    .setText(value)
    .setMaxLines(2)
    .setFontStyle(FontStyle.Builder().setSize(sp(size)).setColor(argb(color.toInt())).setWeight(FONT_WEIGHT_MEDIUM).build())
    .build()

private fun background(color: Long, radius: Float) = Background.Builder()
    .setColor(argb(color.toInt()))
    .setCorner(Corner.Builder().setRadius(dp(radius)).build())
    .build()

private fun box(label: String, time: String): LayoutElement = Box.Builder()
    .setWidth(dp(78f))
    .setModifiers(
        Modifiers.Builder().setBackground(background(0xFF243A66, 18f))
            .setPadding(Padding.Builder().setTop(dp(8f)).setBottom(dp(8f)).build())
            .build()
    )
    .addContent(Column.Builder().addContent(text(label, 11f, 0xFFBFCBE6)).addContent(text(time, 23f, 0xFFFFFFFF)).build())
    .build()
