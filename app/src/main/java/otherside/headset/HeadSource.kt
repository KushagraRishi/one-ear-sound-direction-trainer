package otherside.headset

import com.pico.spatial.tracking.DataProvider
import com.pico.spatial.tracking.hmd.HMDTrackingProvider
import otherside.core.HeadPose
import otherside.core.Vec3

/**
 * Where the head is and which way it faces, in the Stage's own metres. If tracking is not running (no full space, or
 * the provider is not ready), the head is taken to stand at eye height looking ahead, so sounds still play.
 */
class HeadSource {
    private val provider = runCatching { HMDTrackingProvider() }.getOrNull()
    @Volatile var tracking = false
        private set

    fun start() {
        tracking = runCatching { provider?.start(); provider != null }.getOrDefault(false)
    }

    fun stop() {
        runCatching { provider?.stop() }
        tracking = false
    }

    fun pose(): HeadPose {
        val p = provider
        if (p == null || !tracking || p.state != DataProvider.State.STARTED) return FALLBACK
        return runCatching {
            val d = p.latestData.hmdPose
            val q = d.rotation
            if (q.x == 0f && q.y == 0f && q.z == 0f && q.w == 0f) FALLBACK
            else HeadPose.fromQuaternion(
                Vec3(d.position.x.toDouble(), d.position.y.toDouble(), d.position.z.toDouble()),
                q.x.toDouble(), q.y.toDouble(), q.z.toDouble(), q.w.toDouble(),
            )
        }.getOrDefault(FALLBACK)
    }

    companion object {
        val FALLBACK: HeadPose = HeadPose.fromYawPitch(Vec3(0.0, 1.6, 0.0), 0.0)
    }
}
