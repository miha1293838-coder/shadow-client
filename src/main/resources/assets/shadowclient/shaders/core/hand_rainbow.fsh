#version 150
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float GlowTime;
in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;
vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0/3.0, 1.0/3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}
void main() {
    vec4 base = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (base.a < 0.05) discard;
    float hue = fract(GlowTime * 0.15 + texCoord0.y * 0.6);
    vec3 glow = hsv2rgb(vec3(hue, 1.0, 1.0));
    fragColor = vec4(mix(base.rgb, glow, 0.55), base.a);
}
