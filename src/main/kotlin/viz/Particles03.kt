package viz

import org.openrndr.application
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.colorBuffer
import org.openrndr.draw.isolatedWithTarget
import org.openrndr.draw.renderTarget
import org.openrndr.draw.shadeStyle
import org.openrndr.extra.fx.blur.FrameBlur
import org.openrndr.extra.kdtree.buildKDTree
import org.openrndr.extra.noise.scatter
import org.openrndr.extra.noise.uniform
import org.openrndr.extra.noise.uniformRing
import org.openrndr.math.Vector2
import org.openrndr.math.mix
import org.openrndr.orsl.extension.noise.functions.fbm
import org.openrndr.orsl.extension.noise.functions.perturb
import org.openrndr.orsl.extension.noise.phrases.Mod289Phrases
import org.openrndr.orsl.extension.noise.phrases.Mod289PhrasesIndex
import org.openrndr.orsl.extension.noise.phrases.PermutePhrases
import org.openrndr.orsl.extension.noise.phrases.PermutePhrasesIndex
import org.openrndr.orsl.extension.noise.phrases.SimplexPhrases
import org.openrndr.orsl.extension.noise.phrases.SimplexPhrasesIndex
import org.openrndr.orsl.extension.noise.phrases.simplex13
import org.openrndr.orsl.extension.noise.phrases.simplex22
import org.openrndr.orsl.shadergenerator.dsl.functions.function
import org.openrndr.orsl.shadergenerator.dsl.functions.symbol
import org.openrndr.orsl.shadergenerator.dsl.shadestyle.fragmentTransform
import org.openrndr.shape.Rectangle
import kotlin.math.pow
import kotlin.math.sqrt

fun main() {
    application {
        configure {
            width = 1080
            height = 1080
        }

        program {

            // use real sea footage to drive the particles!

            val maxRadius = 3.0

            class Particle(
                var pos: Vector2
            ) {
                var smoothPos = pos
                var vx = Double.uniform(0.0, 5.0)
                var vy = Double.uniform(0.0, 5.0)
                var force = Vector2.ZERO
                var radius = maxRadius
                var smoothRadius = radius

                fun addForce(value: Vector2) {
                    force += value
                }

                fun attract(to: Vector2, attrRadius: Double, strength: Double) {
                    val diff = to - pos
                    val len = diff.length

                    if(len in 0.1..attrRadius) {
                        val norm = diff / len
                        addForce(norm * strength )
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
                    val combinedRadius = (radius + other.radius) * 1.0
                    if (diffMag < combinedRadius * combinedRadius) {
                        diffMag = sqrt(diffMag)
                        val forceMag = (diffMag - combinedRadius) / diffMag * 0.5
                        addForce(diff * forceMag * 0.1)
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
                    smoothRadius = mix(smoothRadius, radius, 0.1)

                    force = Vector2.ZERO
                }
            }

            fun particleMapper(p: Particle, dimension: Int): Double {
                return when (dimension) {
                    0 -> p.pos.x
                    else -> p.pos.y
                }
            }

            val points = drawer.bounds.scatter(maxRadius * 2.5)
            val particles = MutableList(points.size) { Particle(points[it]) }

            val rt = renderTarget(width, height) {
                colorBuffer()
                depthBuffer()
            }

            val ss = shadeStyle {
                @Suppress("LocalVariableName")
                fragmentTransform (
                    SimplexPhrasesIndex(SimplexPhrases()),
                    Mod289PhrasesIndex(Mod289Phrases()),
                    PermutePhrasesIndex(PermutePhrases())
                ) {
                    val p_time by parameter<Double>()
                    val va_texCoord0 by varyingIn<Vector2>()

                    val s2 by function<Vector2, Double> {
                        simplex13(Vector3(it, p_time))
                    }
                    val distort by function<Vector2, Vector2> {
                        it * 0.1 + simplex22(it * 0.17) * 0.4
                    }
                    val ps2 by perturb(s2, distort)
                    val fps2 by fbm(ps2, 4, 0.1, 1.74)

                    val c by fps2(va_texCoord0 * 8.0 + Vector2(p_time, 0.0.symbol)) * 0.5 + 0.5

                    x_fill = Vector4(c, c, c, 1.0)
                }
                parameter("time", seconds * 1.0)
            }

            val grayscale = colorBuffer(width, height)

            val fb = FrameBlur()
            fb.blend = 0.075
            val fbed = colorBuffer(width, height)

            val centers = drawer.bounds.scatter(150.0)

            extend {

                drawer.isolatedWithTarget(rt) {
                    ss.parameter("time", seconds * 0.1)
                    drawer.stroke = null
                    drawer.shadeStyle = ss
                    drawer.rectangle(drawer.bounds)

                    drawer.shadeStyle = null
                    drawer.fill = ColorRGBa.WHITE

                }

                rt.colorBuffer(0).copyTo(grayscale)
                fb.apply(grayscale, fbed)
                val shad = fbed.shadow.apply { download() }

                val kd = buildKDTree(particles, 2, ::particleMapper)

                for (p in particles) {
                    val ix = p.smoothPos.x.toInt().coerceIn(1, width - 1)
                    val iy = p.smoothPos.y.toInt().coerceIn(1, height - 1)
                    p.radius = maxRadius * (0.5 + 0.5 * shad[ix, iy].r)
                    val others = kd.findKNearest(p, 30)

                    for (o in others) {
                        o.radius =( maxRadius * (0.2 + 0.8 * shad[ix, iy].r) * 1.0).pow(2.0)

                        if (o != p) {
                            p.repulse(o.pos, 0.5)
                            o.repulse(p.pos, 0.1)
                            p.collide(o)
                        }
                    }

                    for (c in centers) {
                        val d = p.pos - c
                        val dn = -d.normalized.rotate(seconds*5.0).perpendicular() * 0.1

                        p.addForce(dn)
                    }
                }

                for (p in particles) {
                    p.update(drawer.bounds, 1.0)
                }


                drawer.stroke = null
                drawer.fill = ColorRGBa.WHITE
                drawer.circles {
                    for (p in particles) {
                        this.fill = ColorRGBa.WHITE.opacify(p.smoothRadius / maxRadius.pow(2))
                        this.circle(p.smoothPos, p.smoothRadius / 2.0)
                    }
                }


            }
        }
    }
}