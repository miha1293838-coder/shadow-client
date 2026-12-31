#version 150
uniform float GlowTime;
in vec4 vertexColor;
out vec4 fragColor;
void main() {
    float t = GlowTime * 2.0;
    float f = 0.5 + 0.5 * sin(t);
    vec3 glow = mix(vec3(0.0, 0.35, 1.0), vec3(0.4, 0.9, 1.0), f);
    fragColor = vec4(glow * vertexColor.rgb, vertexColor.a);
}
