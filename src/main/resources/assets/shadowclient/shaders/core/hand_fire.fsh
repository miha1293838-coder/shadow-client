#version 150
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float GlowTime;
in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;
void main() {
    float edge = min(min(texCoord0.x, 1.0 - texCoord0.x), min(texCoord0.y, 1.0 - texCoord0.y));
    if (edge > 0.07) discard;

    float t = GlowTime * 3.0 + texCoord0.y * 6.0;
    float f = 0.5 + 0.5 * sin(t);
    vec3 glow = mix(vec3(1.0, 0.25, 0.0), vec3(1.0, 0.9, 0.2), f);
    fragColor = vec4(glow, 1.0);
}
