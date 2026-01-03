import org.openrndr.application
import org.openrndr.draw.ColorBuffer
import org.openrndr.draw.Filter1to1
import org.openrndr.draw.Shader
import org.openrndr.draw.loadImage
import org.openrndr.extra.fx.Post
import org.openrndr.extra.fx.mppFilterShader
import org.openrndr.extra.imageFit.imageFit
import org.openrndr.extra.parameters.DoubleParameter
import org.openrndr.extra.parameters.IntParameter
import org.openrndr.shape.Rectangle

fun main() {
    application {
        configure {
            width = 1920
            height = 1080
        }

        program {

            val pixelatorShader = """
                uniform sampler2D tex0;
                uniform float time;
                uniform float random;

                in vec2 v_texCoord0;
                
                uniform int samples;
                uniform float mmToPx;
                uniform float radius;
                
                out vec4 o_color;
               
                vec2 sampleOffsets[4] = vec2[](
                    vec2(-0.25, -0.25),
                    vec2( 0.25, -0.25),
                    vec2(-0.25,  0.25),
                    vec2( 0.25,  0.25)
                );
                
                void main() {
                    vec2 windowSize = vec2(1920, 1080);
                    vec2 windowCoord = v_texCoord0 * windowSize;
                    
                    // point in the wall sampled by this fragment
                    vec2 ledPosMm = windowCoord / mmToPx;
                    
                    // this fragment covers a square of pxToMm size on the led wall
                    vec2 pxToMm = vec2(1 / mmToPx);
                    
                    
                    float totalWeight = 0.0;
                    vec3 acc = vec3(0.0);
                    
                    for (int i = 0; i < samples; i++) {
                        
                        float weight = 1.0;
                        vec2 offsetMm = sampleOffsets[i] * pxToMm * radius;
                        vec2 samplePosMm = ledPosMm + offsetMm;
                    
                        vec3 sampleLight = vec3(1.0);
                        acc += sampleLight * weight;
                        totalWeight += weight;
                    }
                    
                    vec3 color = acc / totalWeight;
                    o_color = vec4(color, 1.0);
                }
                
            """.trimIndent()

            class Pixelator: Filter1to1(mppFilterShader(pixelatorShader, "pixelator")) {
                @DoubleParameter("mm-to-px", 0.5, 5.0)
                var mmToPx by parameters

                @DoubleParameter("diffusion-gap", 0.0, 3.0)
                var diffusion by parameters

                @DoubleParameter("diffusion-falloff", 0.0, 1.0)
                var radius by parameters

                @DoubleParameter("bloom-amt", 0.0, 1.0)
                var bloomAmt by parameters

                @IntParameter("samples", 1, 9)
                var samples by parameters

                override fun apply(source: Array<ColorBuffer>, target: Array<ColorBuffer>, clip: Rectangle?) {
                    // ps is any filtering / mipmaps needed at this stage?
                    super.apply(source, target, clip)
                }

                init {
                    mmToPx = 1.0
                    diffusion = 2.0
                    radius = 0.0
                    bloomAmt = 0.0
                    samples = 4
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