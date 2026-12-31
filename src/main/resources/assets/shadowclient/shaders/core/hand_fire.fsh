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
    float t = GlowTime * 3.0 + texCoord0.y * 6.0;
    float f = 0.5 + 0.5 * sin(t);
    vec3 glow = mix(vec3(1.0, 0.25, 0.0), vec3(1.0, 0.9, 0.2), f);
    fragColor = vec4(mix(base.rgb, glow, 0.55), base.a);
}
