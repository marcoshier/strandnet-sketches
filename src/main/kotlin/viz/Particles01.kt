package viz

import org.openrndr.Program
import org.openrndr.color.ColorRGBa
import org.openrndr.extra.kdtree.buildKDTree
import org.openrndr.extra.noise.scatter
import org.openrndr.extra.noise.uniform
import org.openrndr.extra.noise.uniformRing
import org.openrndr.extra.shapes.hobbycurve.hobbyCurve
import org.openrndr.extra.shapes.rectify.rectified
import org.openrndr.math.Vector2
import org.openrndr.math.mix
import org.openrndr.math.smoothstep
import org.openrndr.shape.Rectangle
import kotlin.math.sqrt

fun Program.particles01() {

    val radius = 3.0

    class Particle(
        var pos: Vector2
    ) {
        var smoothPos = pos
        var vx = Double.uniform(0.0, 5.0)
        var vy = Double.uniform(0.0, 5.0)
        var force = Vector2.ZERO

        fun addForce(value: Vector2) {
            force += value
        }

        fun attract(to: Vector2, attrRadius: Double, strength: Double) {
            val diff = to - pos
            val len = diff.length

            if(len in 0.1..attrRadius) {
                val norm = diff / len
                addForce(norm * strength * smoothstep(0.1, 0.6, len / attrRadius))
            }
        }

        fun constrain(rect: Rectangle) {
            if (pos.x !in rect.x..rect.x + rect.width) {
                vx *= -1.0
            }
            if (pos.y !in rect.y..rect.y + rect.height) {
                vy *= -1.0
            }
        }

        fun repulse(from: Vector2, strength: Double) {
            attract(from, radius, -strength)
        }

        fun collide(other: Particle) {
            val diff = other.pos - pos
            var diffMag = diff.length
            val combinedRadius = (radius + radius) * 1.0
            if (diffMag < combinedRadius * combinedRadius) {
                diffMag = sqrt(diffMag)
                val forceMag = (diffMag - combinedRadius) / diffMag * 0.5
                addForce(diff * forceMag)
            }
        }


        fun update(bounds: Rectangle, dt: Double) {
            vx += force.x
            vy += force.y
            val r = Vector2.uniformRing(0.01, 0.1)
            vx += r.x
            vy += r.y
            vx *= 0.9
            vy *= 0.9
            constrain(bounds)

            pos += Vector2(vx,vy) * dt

            smoothPos = mix(smoothPos, pos, 0.1)
            force = Vector2.ZERO
        }
    }

    fun particleMapper(p: Particle, dimension: Int): Double {
        return when (dimension) {
            0 -> p.pos.x
            else -> p.pos.y
        }
    }

    val points = drawer.bounds.scatter(radius * 2.5)
    val particles = MutableList(points.size) { Particle(points[it]) }

    val attractor = hobbyCurve(drawer.bounds.scatter(40.0), true).rectified()

    extend {

        val kd = buildKDTree(particles, 2, ::particleMapper)

        for (p in particles) {
            val others = kd.findKNearest(p, 30)

            for (o in others) {
                if (o != p) {
                    p.repulse(o.pos, 0.5)
                    p.collide(o)
                    p.attract(
                        attractor.position((seconds * 0.01).mod(1.0)),
                        100.0,
                        0.25
                    )
                }
            }
        }

        for (p in particles) {
            p.update(drawer.bounds, 1.0)
        }


        drawer.stroke = null
        drawer.fill = ColorRGBa.WHITE
        drawer.circles {
            for (p in particles) {
                this.fill = ColorRGBa.WHITE
                this.circle(p.smoothPos, radius)
            }
        }


    }

}
