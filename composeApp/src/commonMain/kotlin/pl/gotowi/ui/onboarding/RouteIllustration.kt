package pl.gotowi.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.resources.Res
import pl.gotowi.resources.route_illustration
import pl.gotowi.ui.Pine
import pl.gotowi.ui.corners
import pl.gotowi.ui.described

/** A schematic walking route from a home to its meeting point. */
@Composable
fun RouteIllustration() {
    Canvas(
        Modifier
            .fillMaxWidth()
            .aspectRatio(2.55f)
            .clip(corners)
            .described(stringResource(Res.string.route_illustration)),
    ) {
        drawRect(Color(0xFFE1E9D7))
        withTransform({ scale(size.width / 360f, size.height / 140f, Offset.Zero) }) {
            val block = Color(0xFFC5D2B9)
            for (x in -1..8) {
                for (y in -1..4) {
                    drawRect(block, Offset(x * 51f + y * 10, y * 42f), Size(41f, 30f))
                }
            }
            val river =
                Path().apply {
                    moveTo(215f, -10f)
                    cubicTo(174f, 38f, 251f, 65f, 198f, 154f)
                }
            drawPath(river, Color(0xFF9DC8BE), style = Stroke(25f))
            val road =
                Path().apply {
                    moveTo(-10f, 117f)
                    lineTo(115f, 84f)
                    lineTo(202f, 84f)
                    lineTo(320f, 35f)
                    lineTo(375f, 35f)
                }
            drawPath(road, Color(0xFFFAF8EB), style = Stroke(14f))
            val route =
                Path().apply {
                    moveTo(68f, 96f)
                    lineTo(115f, 84f)
                    lineTo(202f, 84f)
                    lineTo(286f, 49f)
                }
            drawPath(
                route,
                Pine,
                style = Stroke(3f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 7f))),
            )
            drawCircle(Pine, 17f, Offset(68f, 82f))
            val house =
                Path().apply {
                    moveTo(58f, 82f)
                    lineTo(68f, 73f)
                    lineTo(78f, 82f)
                    lineTo(75f, 82f)
                    lineTo(75f, 91f)
                    lineTo(61f, 91f)
                    lineTo(61f, 82f)
                    close()
                }
            drawPath(house, Color.White)
            drawCircle(Pine, 5f, Offset(286f, 49f))
            drawLine(Pine, Offset(286f, 49f), Offset(286f, 17f), 3f)
            val flag =
                Path().apply {
                    moveTo(288f, 17f)
                    lineTo(312f, 21f)
                    lineTo(288f, 32f)
                    close()
                }
            drawPath(flag, Color(0xFFB44F2F))
        }
    }
}
