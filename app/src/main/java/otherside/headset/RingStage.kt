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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import otherside.core.HeadTurn
import otherside.core.Phase
import otherside.core.Ring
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
    val starts by trainer.starts.collectAsState()
    var engine by remember { mutableStateOf<Engine?>(null) }
    var active by remember { mutableStateOf(true) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val turn = remember { HeadTurn() }
    var content by remember { mutableStateOf<SpatialViewContent?>(null) }
    var ring by remember { mutableStateOf<Pair<otherside.core.Vec3, Double>?>(null) }
    val panelSize = panelSize(760.dp, 380.dp)

    LaunchedEffect(Unit) { engine = OtherSideApp.engine.await() }

    // The sound pauses while the person is out of the app, and plays again when they come back.
    DisposableEffect(lifecycle) {
        val watch = LifecycleEventObserver { _, _ -> active = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) }
        lifecycle.addObserver(watch)
        onDispose { lifecycle.removeObserver(watch) }
    }

    DisposableEffect(engine) {
        val e = engine
        val audio = e?.let { AudioOut(it.voice, it.sampleRate, head::pose) }
        audio?.start()
        onDispose {
            e?.let { synchronized(it.voice) { it.voice.stop() } }
            audio?.stop()
        }
    }

    DisposableEffect(Unit) {
        head.start()
        onDispose {
            head.stop()
            trainer.end()
            scene.destroy()
        }
    }

    // Once the view is ready and the head has been seen, the ring is built around the person and the session begins.
    // Pressing Start again while an old ring is still open builds a new ring for the new setup.
    LaunchedEffect(content, engine, starts) {
        val voice = engine?.voice ?: return@LaunchedEffect
        if (content == null) return@LaunchedEffect
        while (!active) delay(TURN_SAMPLE_MS)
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
    LaunchedEffect(ui?.phase, active) {
        scene.show(ui)
        val e = engine ?: return@LaunchedEffect
        val voice = e.voice
        if (!active) {
            synchronized(voice) { voice.stop() }
            return@LaunchedEffect
        }
        val p = ui?.phase
        val (centre, yaw) = ring ?: return@LaunchedEffect
        when (p) {
            is Phase.Listening -> {
                turn.reset()
                val spot = Ring.nearestSpot(p.trial.targetAzimuth)
                synchronized(voice) { voice.play(e.sounds.getValue(p.trial.sound), Ring.position(centre, yaw, spot), p.trial.gainDb, PERIOD_MS, MAX_PLAYS) }
                while (true) {
                    turn.see(head.pose().yawDeg())
                    delay(TURN_SAMPLE_MS)
                }
            }
            is Phase.Feedback -> {
                delay(FEEDBACK_MS)
                trainer.next(System.currentTimeMillis())
            }
            else -> synchronized(voice) { voice.stop() }
        }
    }

    SpatialView(
        modifier = Modifier.fillMaxSize().pointerInput(Unit) {
            detectSpatialTapGesture(context = context, targetedToEntity = TargetEntity.any { scene.spot(it) != null }) { tap ->
                val spot = scene.spot(tap.targetEntity) ?: return@detectSpatialTapGesture
                val voice = engine?.voice ?: return@detectSpatialTapGesture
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
        Text(ui.message, color = if (ui.phase is Phase.Feedback && !ui.phase.result.sideCorrect) Look.wrong else Look.ink,
            fontSize = 32.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, lineHeight = 40.sp)
        Button(onClick = onLeave, size = ButtonDefaults.Max, colors = ButtonDefaults.buttonColors(containerColor = Look.violet, contentColor = androidx.compose.ui.graphics.Color.White)) {
            Text(if (done) "Back home" else "Stop for now", color = androidx.compose.ui.graphics.Color.White, fontSize = 22.sp)
        }
    }
}

private const val SETTLE_MS = 700L
private const val PERIOD_MS = 1000
/** Two minutes: long enough that nobody is left waiting in silence. */
private const val MAX_PLAYS = 120
private const val TURN_SAMPLE_MS = 50L
private const val FEEDBACK_MS = 2600L
