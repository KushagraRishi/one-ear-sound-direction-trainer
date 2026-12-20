package otherside.headset

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.panelSize
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.pico.spatial.ui.platform.containers.closeStage
import com.pico.spatial.ui.platform.containers.openWindowContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import otherside.core.EarFilterSet
import otherside.core.HeadTrackedVoice
import otherside.core.HeadTurn
import otherside.core.Phase
import otherside.core.Ring
import otherside.core.SoundBank
import otherside.core.SoundId
import otherside.core.yawDeg

private const val PANEL = "panel"

/**
 * The training ring in the person's own room. A sound plays from one spot and repeats until they tap a spot; the
 * sound stays put in the room while the head turns, so turning the good ear toward it is a cue they can use.
 */
@Composable
fun RingStage() {
    val context = LocalContext.current
    val trainer = OtherSideApp.trainer
    val ui by trainer.ring.collectAsState()
    val scope = rememberCoroutineScope()
    val scene = remember { RingScene() }
    val head = remember { HeadSource() }
    val filters = remember { context.assets.open("average-ear-full.bin").use { EarFilterSet.fromBinary(it.readBytes()) } }
    val sounds = remember { SoundId.entries.associateWith { SoundBank.make(it, filters.sampleRate.toInt()) } }
    val voice = remember { HeadTrackedVoice(filters, trainer.setup.value?.mutedChannel) }
    val audio = remember { AudioOut(voice, filters.sampleRate.toInt(), head::pose) }
    val turn = remember { HeadTurn() }
    var content by remember { mutableStateOf<SpatialViewContent?>(null) }
    var ring by remember { mutableStateOf<Pair<otherside.core.Vec3, Double>?>(null) }
    val panelSize = panelSize(760.dp, 380.dp)

    DisposableEffect(Unit) {
        head.start()
        audio.start()
        onDispose {
            audio.stop()
            head.stop()
            trainer.end()
            scene.destroy()
        }
    }

    // Once the view is ready and the head has been seen, the ring is built around the person and the session begins.
    LaunchedEffect(content) {
        if (content == null) return@LaunchedEffect
        delay(SETTLE_MS)
        val pose = head.pose()
        val setup = trainer.setup.value ?: return@LaunchedEffect
        val centre = pose.position
        val yaw = pose.yawDeg()
        android.util.Log.i("OtherSide", "ring built: tracking=${head.tracking} head=${pose.position} yaw=${yaw.toInt()}")
        scene.build(centre, yaw, setup.deafEar)
        ring = centre to yaw
        synchronized(voice) { voice.muted = setup.mutedChannel }
        trainer.begin(System.currentTimeMillis())
    }

    // Each new sound: aim it at its spot and play it until an answer comes.
    LaunchedEffect(ui?.phase) {
        scene.show(ui)
        val p = ui?.phase
        val (centre, yaw) = ring ?: return@LaunchedEffect
        when (p) {
            is Phase.Listening -> {
                turn.reset()
                val spot = Ring.nearestSpot(p.trial.targetAzimuth)
                synchronized(voice) { voice.play(sounds.getValue(p.trial.sound), Ring.position(centre, yaw, spot), p.trial.gainDb, PERIOD_MS, MAX_PLAYS) }
                while (true) {
                    turn.see(head.pose().yawDeg())
                    delay(TURN_SAMPLE_MS)
                }
            }
            is Phase.Feedback -> {
                delay(FEEDBACK_MS)
                trainer.next(System.currentTimeMillis())
            }
            else -> {}
        }
    }

    SpatialView(
        modifier = Modifier.fillMaxSize().pointerInput(Unit) {
            detectSpatialTapGesture(context = context, targetedToEntity = TargetEntity.any { scene.spot(it) != null }) { tap ->
                val spot = scene.spot(tap.targetEntity) ?: return@detectSpatialTapGesture
                val plays = synchronized(voice) { voice.plays.also { voice.stop() } }
                trainer.answer(spot, System.currentTimeMillis(), turn.degrees, plays)
            }
        },
        attachments = {
            AttachmentPanel(id = PANEL, size = panelSize, alignment = AttachmentPanelComponent.Alignment.BOTTOM_CENTER) {
                val now by trainer.ring.collectAsState()
                PicoTheme {
                    RingPanel(now) {
                        scope.launch {
                            trainer.end()
                            context.openWindowContainer(HOME)
                            closeStage()
                        }
                    }
                }
            }
        },
        initial = { c, panels ->
            scene.attach(c, panels.entity(PANEL))
            content = c
        },
    )
}

@Composable
private fun RingPanel(ui: RingUi?, onLeave: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Look.card, RoundedCornerShape(28.dp)).padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (ui == null) {
            Text("Getting the ring ready...", color = Look.ink, fontSize = 24.sp)
            return@Column
        }
        val done = ui.phase is Phase.Done
        Text(
            if (done) "Session done" else "Sound ${minOf(ui.answered + if (ui.phase is Phase.Listening) 1 else 0, ui.total)} of ${ui.total}",
            color = Look.violet, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
        )
        Text(ui.message, color = if (ui.phase is Phase.Feedback && ui.chosen != ui.target) Look.wrong else Look.ink,
            fontSize = 32.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, lineHeight = 40.sp)
        Button(onClick = onLeave, size = ButtonDefaults.Max, colors = ButtonDefaults.buttonColors(containerColor = Look.violet, contentColor = androidx.compose.ui.graphics.Color.White)) {
            Text(if (done) "Back home" else "Stop for now", color = androidx.compose.ui.graphics.Color.White, fontSize = 22.sp)
        }
    }
}

private const val SETTLE_MS = 700L
private const val PERIOD_MS = 1000
private const val MAX_PLAYS = 8
private const val TURN_SAMPLE_MS = 50L
private const val FEEDBACK_MS = 1800L
