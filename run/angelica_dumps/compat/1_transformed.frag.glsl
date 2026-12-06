// Compat shader dump #1 (fragment)
// Transformed: false
// Caller: org.taumc.celeritas.lwjgl.lwjgl2.LWJGL2Service.glShaderSourceSafe:406

#version 330 core
#define FRAGMENT_SHADER

uniform vec4 u_Color;
out vec4 fragColor;

void main() {
    fragColor = u_Color;
}