// Compat shader dump #0 (vertex)
// Transformed: false
// Caller: org.taumc.celeritas.lwjgl.lwjgl2.LWJGL2Service.glShaderSourceSafe:406

#version 330 core
#define VERTEX_SHADER

layout(location = 0) in vec3 a_Position;

uniform mat4 u_MVP;

void main() {
    gl_Position = u_MVP * vec4(a_Position, 1.0);
}