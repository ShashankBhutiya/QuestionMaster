package com.shash.questionmaster.ui.components

import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.Markwon
import io.noties.markwon.ext.latex.JLatexMathPlugin
import io.noties.markwon.inlineparser.MarkwonInlineParserPlugin

@Composable
fun LatexText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    fontSize: TextUnit = TextUnit.Unspecified
) {
    val context = LocalContext.current
    
    // Convert SP to PX for JLatexMathPlugin which expects pixels
    val density = LocalContext.current.resources.displayMetrics.density
    val textSizePx = if (fontSize.isSp) fontSize.value * density else 16f * density

    val markwon = remember(textSizePx) {
        Markwon.builder(context)
            .usePlugin(MarkwonInlineParserPlugin.create())
            .usePlugin(JLatexMathPlugin.create(textSizePx) {
                it.inlinesEnabled(true)
            }) 
            .build()
    }

    // Pre-process text to replace single $...$ with $$...$$ which Markwon uses for inline math.
    // We add spaces around the double dollars to ensure they are parsed correctly.
    val formattedText = remember(text) {
        text.replace(Regex("""(?<![\\$])\$([^$]+?)(?<![\\$])\$(?!\$)""")) { matchResult ->
            " $$${matchResult.groupValues[1]}$$ "
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextView(ctx).apply {
                setTextColor(color.toArgb())
                if (fontSize.isSp) {
                    textSize = fontSize.value
                }
            }
        },
        update = { textView ->
            textView.setTextColor(color.toArgb())
            if (fontSize.isSp) {
                textView.textSize = fontSize.value
            }
            if (textView.tag != formattedText) {
                markwon.setMarkdown(textView, formattedText)
                textView.tag = formattedText
            }
        }
    )
}
