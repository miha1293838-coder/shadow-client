#version 150
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float GlowTime;
in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;
void main() {
    vec4 base = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (base.a < 0.05) discard;
    float p = 0.5 + 0.5 * sin(GlowTime * 4.0);
    vec3 glow = mix(vec3(0.2, 0.6, 1.0), vec3(1.0, 1.0, 1.0), p);
    fragColor = vec4(mix(base.rgb, glow, 0.55), base.a);
}
