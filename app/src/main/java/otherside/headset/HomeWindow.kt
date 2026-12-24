package otherside.headset

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeWindowContainer
import com.pico.spatial.ui.platform.containers.openStage
import kotlinx.coroutines.launch
import otherside.core.Ear
import otherside.core.HearingSetup
import otherside.core.Progress
import otherside.core.Ring
import otherside.core.Side
import otherside.core.Sides
import kotlin.math.cos
import kotlin.math.sin

/** Set up once, start a session, and see progress: side accuracy per session, and which spots are still hard. */
@Composable
fun HomeWindow(modifier: Modifier = Modifier) {
    val trainer = OtherSideApp.trainer
    val setup by trainer.setup.collectAsState()
    val results by trainer.results.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val current = setup ?: HearingSetup(Ear.LEFT, simulate = true)
    val mine = results.filter { it.deafEar == current.deafEar }

    Column(modifier.fillMaxSize().background(Look.page).padding(36.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text("Other Side", color = Look.violet, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Text("Learn which side a sound is on, with one ear.", color = Look.ink, fontSize = 20.sp)

        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight().card(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Which ear can't hear?", color = Look.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (ear in Ear.entries) {
                        Choice(if (ear == Ear.LEFT) "Left ear" else "Right ear", current.deafEar == ear) {
                            trainer.choose(current.copy(deafEar = ear))
                        }
                    }
                }
                Row(
                    Modifier.toggleable(current.simulate, role = Role.Switch) { trainer.choose(current.copy(simulate = it)) }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Toggle(current.simulate)
                    Text("Both my ears hear. Turn that ear off for me.", color = Look.muted, fontSize = 16.sp)
                }
                Box(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (setup == null) trainer.choose(current)
                        trainer.requestStart()
                        scope.launch {
                            context.openStage(RING, StageStyle.Mixed)
                            // The ring stands all around the person; the home window would only be in the way.
                            context.closeWindowContainer(HOME)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Look.violet, contentColor = Color.White),
                ) { Text("Start: 36 sounds, about 5 minutes", color = Color.White, fontWeight = FontWeight.SemiBold) }
                Text("12 spots stand all around you, behind you too. Tap where each sound is.", color = Look.muted, fontSize = 15.sp)
            }

            Column(Modifier.weight(1f).fillMaxHeight().card(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Your progress", color = Look.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                if (mine.isEmpty()) {
                    Text("No sessions yet. Your first one sets your starting point.", color = Look.muted, fontSize = 16.sp)
                } else {
                    val points = Progress.bySession(mine)
                    val last = points.last()
                    Text(
                        "${points.size} session${if (points.size == 1) "" else "s"}. Last: correct side ${Trainer.pct(last.sideAccuracy)}, deaf side ${Trainer.pct(last.deafSide)}.",
                        color = Look.muted, fontSize = 16.sp,
                    )
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        SessionBars(points.takeLast(10).map { it.sideAccuracy }, Modifier.weight(1f).fillMaxHeight())
                        SpotMap(Progress.bySpot(mine.takeLast(144)), current.deafEar, Modifier.size(180.dp).align(Alignment.CenterVertically))
                    }
                    Text("Bars: correct side per session. Ring: each spot, darker is better.", color = Look.muted, fontSize = 13.sp)
                }
            }
        }
    }
}

private fun Modifier.card() = this.background(Look.card, RoundedCornerShape(24.dp)).border(1.dp, Look.line, RoundedCornerShape(24.dp)).padding(24.dp)

@Composable
private fun Choice(label: String, picked: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.background(if (picked) Look.violet else Look.card, RoundedCornerShape(16.dp))
            .border(2.dp, Look.violet, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 12.dp),
    ) { Text(label, color = if (picked) Color.White else Look.violet, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
}

/** On is a violet track with the knob right; off is an outlined grey track with the knob left, so both are easy to see. */
@Composable
private fun Toggle(on: Boolean) {
    Canvas(Modifier.size(width = 52.dp, height = 30.dp)) {
        val r = size.height / 2
        val corner = androidx.compose.ui.geometry.CornerRadius(r, r)
        val line = 2.dp.toPx()
        if (on) drawRoundRect(Look.violet, size = size, cornerRadius = corner)
        else drawRoundRect(Look.muted, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), corner, style = Stroke(line))
        drawCircle(if (on) Color.White else Look.muted, r - 5.dp.toPx(), Offset(if (on) size.width - r else r, r))
    }
}

/** Side accuracy per session, with a line at 50% (guessing). */
@Composable
private fun SessionBars(values: List<Double>, modifier: Modifier) {
    Canvas(modifier) {
        val n = values.size.coerceAtLeast(1)
        val gap = 8.dp.toPx()
        val w = minOf((size.width - gap * (n - 1)) / n, 44.dp.toPx())
        values.forEachIndexed { i, v ->
            // a sliver even at 0%, so every session shows
            val h = if (v.isNaN()) 0f else maxOf((v * size.height).toFloat(), 4.dp.toPx())
            drawRoundRect(Look.violet, Offset(i * (w + gap), size.height - h), Size(w, h), androidx.compose.ui.geometry.CornerRadius(6f, 6f))
        }
        val y = size.height / 2
        drawLine(Look.sky, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx())
    }
}

/** The ring seen from above, nose up: each spot shaded by how often its side was right. */
@Composable
private fun SpotMap(byspot: DoubleArray, deaf: Ear, modifier: Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension / 2 - 16.dp.toPx()
        drawCircle(Look.line, r, c, style = Stroke(2.dp.toPx()))
        drawCircle(Look.ink, 10.dp.toPx(), c)
        for (i in 0 until Ring.SPOTS) {
            val a = Math.toRadians(Ring.azimuth(i))
            // azimuth 90 is to the left; on screen, left is -x and ahead is up
            val p = Offset(c.x - (sin(a) * r).toFloat(), c.y - (cos(a) * r).toFloat())
            val v = byspot[i]
            val base = if (Sides.of(Ring.azimuth(i), deaf) == Side.DEAF) Look.paleViolet else Look.violet
            val col = if (v.isNaN()) Look.line else base.copy(alpha = (0.2 + 0.8 * v).toFloat())
            drawCircle(col, 11.dp.toPx(), p)
        }
    }
}
