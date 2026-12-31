#version 150
uniform float GlowTime;
in vec4 vertexColor;
out vec4 fragColor;
void main() {
    float p = 0.5 + 0.5 * sin(GlowTime * 4.0);
    vec3 glow = mix(vec3(0.2, 0.6, 1.0), vec3(1.0, 1.0, 1.0), p);
    fragColor = vec4(glow * vertexColor.rgb, vertexColor.a);
}
