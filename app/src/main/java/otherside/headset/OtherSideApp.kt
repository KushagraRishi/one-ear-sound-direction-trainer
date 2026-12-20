package otherside.headset

import android.app.Application
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Immersion
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.spatial.ui.foundation.dsl.launch
import java.io.File

const val HOME = "home"
const val RING = "ring"

class OtherSideApp : Application() {
    override fun onCreate() {
        super.onCreate()
        trainer = Trainer(ResultStore(File(filesDir, "results.csv")), SetupStore(PrefsKeyValue(getSharedPreferences("setup", MODE_PRIVATE))))
        launch(::containers)
    }

    companion object {
        /** One trainer, shared by the home window and the ring. */
        lateinit var trainer: Trainer
            private set
    }
}

/** A home window to set up and see progress, and a Stage where the ring of sounds stands around the person. */
fun containers(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer { PicoTheme { HomeWindow(Modifier.windowConstraints(width = 1000.dp, height = 680.dp)) } }
        // Passthrough stays on: the person trains in their own room, and the ring stands in it.
        Stage(id = RING, immersion = Immersion(default = 0, min = 0, max = 0)) { PicoTheme { RingStage() } }
    }
