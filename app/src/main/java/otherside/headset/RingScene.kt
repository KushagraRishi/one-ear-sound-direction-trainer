package otherside.headset

import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.LookAtComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import otherside.core.Ear
import otherside.core.Ring
import otherside.core.Side
import otherside.core.Sides
import otherside.core.Vec3

/**
 * The ring of 12 spots around the person, at ear height, 1.6 m out. Spots on the deaf side are paler, so the person
 * always knows which half is which. After an answer the right spot turns green, and a wrong pick turns coral.
 * All calls come from the main thread.
 */
class RingScene {
    private val root = Entity()
    private val spots = ArrayList<Entity>()
    private val materials = ArrayList<UnlitMaterial>()
    private var deafEar = Ear.LEFT
    private var panel: Entity? = null

    fun attach(content: SpatialViewContent, panel: Entity?) {
        content.addEntity(root)
        // A SpatialView has its origin in the middle of its box; the head pose is in Stage coordinates.
        root.transform.setPosition(root.convertPositionFrom(Vector3(0f, 0f, 0f), null))
        this.panel = panel
        panel?.let {
            root.addChild(it)
            it.enabled = false
            it.components.set(LookAtComponent().apply { setViewerAsTarget() })
        }
    }

    /** Builds the ring around [centre], its front where the person faced when the session began. */
    fun build(centre: Vec3, yawDeg: Double, deaf: Ear) {
        deafEar = deaf
        spots.forEach { it.destroy(true) }
        spots.clear(); materials.clear()
        val mesh = MeshResource.createSphere(SPOT_RADIUS)
        val shape = ShapeResource.createSphere(SPOT_RADIUS * 1.6f)
        val physics = PhysicsMaterialResource()
        for (i in 0 until Ring.SPOTS) {
            val mat = UnlitMaterial.create().apply { setBaseColor(idle(i)) }
            val e = Entity()
            e.components.set(ModelComponent(mesh, mat))
            e.components.set(InteractableComponent())
            e.components.set(CollisionComponent(listOf(shape), physics))
            val p = Ring.position(centre, yawDeg, i)
            e.transform.setPosition(Vector3(p.x.toFloat(), p.y.toFloat(), p.z.toFloat()))
            root.addChild(e)
            spots.add(e); materials.add(mat)
        }
        panel?.let {
            val ahead = Ring.pointAt(centre, yawDeg, PANEL_AHEAD)
            it.transform.setPosition(Vector3(ahead.x.toFloat(), (ahead.y - PANEL_BELOW).toFloat(), ahead.z.toFloat()))
            it.enabled = true
        }
    }

    /** The spot [e] is, or null if it is not one. */
    fun spot(e: Entity?): Int? {
        if (e == null) return null
        val i = spots.indexOfFirst { it.id == e.id }
        return if (i >= 0) i else null
    }

    fun show(ui: RingUi?) {
        for (i in materials.indices) {
            val c = when {
                ui == null -> idle(i)
                i == ui.target -> RIGHT
                i == ui.chosen -> WRONG
                else -> idle(i)
            }
            materials[i].setBaseColor(c)
        }
    }

    fun destroy() = root.destroy(true)

    private fun idle(i: Int): Color4 = if (Sides.of(Ring.azimuth(i), deafEar) == Side.DEAF) DEAF_SIDE else HEARING_SIDE

    private companion object {
        const val SPOT_RADIUS = 0.07f
        const val PANEL_AHEAD = 1.3
        const val PANEL_BELOW = 0.42
        val HEARING_SIDE = Color4(0.353f, 0.282f, 0.784f, 1f) // violet #5A48C8
        val DEAF_SIDE = Color4(0.741f, 0.722f, 0.902f, 1f) // pale violet
        val RIGHT = Color4(0.180f, 0.490f, 0.310f, 1f) // green #2E7D4F
        val WRONG = Color4(0.820f, 0.286f, 0.357f, 1f) // coral #D1495B
    }
}

/** Every entity gets a transform when it is made. */
private val Entity.transform: TransformComponent
    get() = components[TransformComponent::class.java] ?: TransformComponent().also { components.set(it) }
