// Compat shader dump #13 (fragment)
// Transformed: false
// Caller: org.taumc.celeritas.lwjgl.lwjgl2.LWJGL2Service.glShaderSourceSafe:406

#version 330 core
#define UNTEXTURED
#define FRAGMENT_SHADER

uniform vec4 u_FogParams; // linear: x=-1/(end-start), y=end/(end-start); exp/exp2: z=density; w=mode (0=linear, 1=exp, 2=exp2)
uniform vec4 u_FogColor;
uniform bool u_FogEnabled;

vec3 applyCloudFog(vec3 color, vec3 eyePos) {
    if (!u_FogEnabled) return color;

    float fogCoord = length(eyePos);
    float f;
    if (u_FogParams.w == 0.0) {
        f = fogCoord * u_FogParams.x + u_FogParams.y;
    } else if (u_FogParams.w == 1.0) {
        f = exp(-u_FogParams.z * fogCoord);
    } else {
        float d = u_FogParams.z * fogCoord;
        f = exp(-d * d);
    }
    return mix(u_FogColor.rgb, color, clamp(f, 0.0, 1.0));
}

#ifndef UNTEXTURED
in vec2 v_UV;
#endif
in vec3 v_EyePos;
in float v_Shade;

#ifndef UNTEXTURED
uniform sampler2D u_Tex;
#endif
uniform vec4 u_ColorMult;

out vec4 fragColor;

void main() {
#ifdef UNTEXTURED
    vec4 color = u_ColorMult;
#else
    vec4 texel = texture(u_Tex, v_UV);
    if (texel.a < 0.1) discard;
    vec4 color = texel * u_ColorMult;
#endif
    color.rgb *= v_Shade;
    color.rgb = applyCloudFog(color.rgb, v_EyePos);

    fragColor = color;
}