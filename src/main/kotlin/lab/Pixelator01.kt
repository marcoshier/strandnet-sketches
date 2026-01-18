package lab

import org.openrndr.application
import org.openrndr.draw.ColorBuffer
import org.openrndr.draw.Filter1to1
import org.openrndr.draw.MagnifyingFilter
import org.openrndr.draw.MinifyingFilter
import org.openrndr.draw.filterShaderFromCode
import org.openrndr.draw.loadImage
import org.openrndr.extra.fx.Post
import org.openrndr.extra.imageFit.imageFit
import org.openrndr.extra.parameters.DoubleParameter
import org.openrndr.extra.parameters.IntParameter
import org.openrndr.shape.Rectangle

fun main() {
    application {
        configure {
            width = 1620
            height = 1080
            hideWindowDecorations = true
        }

        program {

            val pixelatorShader = """
                uniform float time;
                uniform float random;
                
                uniform int outputWidthPx;
                uniform int outputHeightPx;
                uniform float outputWidthMm;
                uniform float outputHeightMm;
                uniform float ledSizeMm;
                uniform float pitch;
                uniform float softness;
                
                uniform vec2 windowSize;

                in vec2 v_texCoord0;
                uniform sampler2D tex0;
                out vec4 o_color;
                
                void lab.lab.viz.main() {
                    
                    vec2 outputSizeMm = vec2(outputWidthMm, outputHeightMm);
                    vec2 outputSizePx = vec2(outputWidthPx, outputHeightPx);
                    vec2 posMm = v_texCoord0 * outputSizeMm;
                    
                    vec2 pitch2 = vec2(pitch);
                    vec2 ledPos = floor(posMm / pitch2);
                    vec2 posInLed = mod(posMm, pitch2);
                    
                    vec2 ledTexCoord = (ledPos + 0.5) / outputSizePx;
                    vec4 ledColor = texture(tex0, ledTexCoord);
                    
                    vec2 ledCenter = vec2(pitch * 0.5);
                    float d = length(posInLed - ledCenter);
    
                    float emitRadius = ledSizeMm * 0.5;
                    float alpha = 1.0 - smoothstep(emitRadius - softness, emitRadius + softness, d);
                    
                    o_color = vec4(ledColor.rgb * alpha, 1.0);
                }
                
            """.trimIndent()

            class Pixelator(): Filter1to1(filterShaderFromCode(pixelatorShader, "pixelator")) {
                @IntParameter("output width px", 2, 2560)
                var outputWidthPx by parameters

                @IntParameter("output height px", 2, 1440)
                var outputHeightPx by parameters

                @DoubleParameter("output width mm", 1.0, 1920.0)
                var outputWidthMm by parameters

                @DoubleParameter("output height mm", 1.0, 1080.0)
                var outputHeightMm by parameters

                @DoubleParameter("led size mm", 0.1, 3.0)
                var ledSizeMm by parameters

                @DoubleParameter("pitch", 0.0, 3.0)
                var pitch by parameters

                @DoubleParameter("softness", 0.0, 1.0)
                var softness by parameters

                override fun apply(source: Array<ColorBuffer>, target: Array<ColorBuffer>, clip: Rectangle?) {
                    source[0].filter(MinifyingFilter.LINEAR_MIPMAP_LINEAR, MagnifyingFilter.LINEAR)
                    super.apply(source, target, clip)
                }

                init {
                    outputWidthPx = 750
                    outputHeightPx = 500
                    outputWidthMm = 1500.0
                    outputHeightMm = 1000.0
                    ledSizeMm = 1.5 // SMD1515
                    pitch = 2.0
                    softness = 0.1
                }

            }

            val img = loadImage("data/images/cheeta.jpg")

            extend(Post()) {
                val pix = Pixelator()
                post { input, output ->
                    pix.apply(input, output)
                }
            }
            extend {

                drawer.imageFit(img, drawer.bounds)
            }
        }
    }
}