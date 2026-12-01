package pl.gotowi.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.gotowi.AppInfo

val Paper = Color(0xFFF8F7F1)
val Ink = Color(0xFF172F2A)
val Pine = Color(0xFF235E4D)
val Mist = Color(0xFFE2ECE1)
val Muted = Color(0xFF51625B)
val Line = Color(0xFFCBD3C8)
val Clay = Color(0xFFA64322)
val guideColors =
    lightColorScheme(
        primary = Pine,
        onPrimary = Color.White,
        surface = Paper,
        background = Paper,
        onSurface = Ink,
        onBackground = Ink,
        onSurfaceVariant = Muted,
        primaryContainer = Mist,
        onPrimaryContainer = Ink,
        outline = Muted,
        outlineVariant = Line,
    )
val corners = RoundedCornerShape(12.dp)

@Composable
fun Masthead(
    back: (() -> Unit)?,
    backLabel: String,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(32.dp).background(Pine, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(21.dp)) {
                val w = size.width
                val h = size.height
                val peak = Offset(w * .5f, h * .17f)
                drawLine(Color.White, Offset(w * .08f, h * .58f), peak, w * .11f)
                drawLine(Color.White, peak, Offset(w * .92f, h * .58f), w * .11f)
                drawLine(Color.White, Offset(w * .27f, h * .68f), Offset(w * .73f, h * .68f), w * .11f)
            }
        }
        Text(AppInfo.NAME, Modifier.padding(start = 9.dp), fontWeight = FontWeight.Bold, fontSize = 23.sp)
        Spacer(Modifier.weight(1f))
        trailing()
        if (back != null) TextButton(onClick = back) { Text(backLabel) }
    }
    HorizontalDivider(color = Line)
}

@Composable
fun Title(text: String) {
    Text(
        text,
        Modifier.semantics { heading() },
        color = Ink,
        fontFamily = FontFamily.Serif,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = Ink)
}

@Composable
fun Caption(text: String) {
    Text(text, color = Muted, style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun Action(
    label: String,
    primary: Boolean = false,
    enabled: Boolean = true,
    selected: Boolean? = null,
    onClick: () -> Unit,
) {
    val modifier =
        Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics {
            if (selected != null) this.selected = selected
        }
    if (primary) {
        Button(onClick, modifier, enabled = enabled, shape = corners) { Text(label, fontSize = 16.sp) }
    } else {
        OutlinedButton(onClick, modifier, enabled = enabled, shape = corners) { Text(label, fontSize = 16.sp) }
    }
}

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier.fillMaxWidth().border(1.dp, Line, corners), shape = corners, color = Color.White) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun Field(
    label: String,
    value: String,
    change: (String) -> Unit,
) {
    OutlinedTextField(
        value,
        change,
        Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = corners,
    )
}

@Composable
fun ListLink(
    title: String,
    detail: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 4.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (detail.isNotEmpty()) Caption(detail)
        }
        Canvas(Modifier.padding(horizontal = 8.dp).size(12.dp)) {
            val w = size.width
            drawLine(Pine, Offset(w * .3f, 0f), Offset(w * .8f, w * .5f), 2.dp.toPx())
            drawLine(Pine, Offset(w * .8f, w * .5f), Offset(w * .3f, w), 2.dp.toPx())
        }
    }
}

fun Modifier.described(text: String) = semantics { contentDescription = text }
