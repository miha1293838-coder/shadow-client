#version 150
uniform float GlowTime;
in vec4 vertexColor;
out vec4 fragColor;
void main() {
    float t = GlowTime * 3.0;
    float f = 0.5 + 0.5 * sin(t);
    vec3 glow = mix(vec3(1.0, 0.25, 0.0), vec3(1.0, 0.9, 0.2), f);
    fragColor = vec4(glow * vertexColor.rgb, vertexColor.a);
}
