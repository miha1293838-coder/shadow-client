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

    float p = 0.5 + 0.5 * sin(GlowTime * 4.0);
    vec3 glow = mix(vec3(0.2, 0.6, 1.0), vec3(1.0, 1.0, 1.0), p);
    fragColor = vec4(glow, 1.0);
}
