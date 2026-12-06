#version 330 core

// Vertex attributes
layout(location = 0) in vec3 a_Position;
layout(location = 1) in vec4 a_Color;
layout(location = 4) in vec3 a_Normal;
layout(location = 2) in vec4 a_CubeMid;
layout(location = 3) in vec4 a_CubeDelta;
layout(location = 5) in vec4 a_InstRow0;
layout(location = 6) in vec4 a_InstRow1;
layout(location = 7) in vec4 a_InstRow2;
layout(location = 8) in vec4 a_InstColor;
layout(location = 9) in vec4 a_InstOverlay;
layout(location = 10) in vec4 a_InstLightmapScale;
layout(location = 15) in vec4 a_CubeTex;

layout(std140) uniform FFPUniformBlock {
  mat4 u_ModelViewMatrix;
  mat4 u_ProjectionMatrix;
  mat4 u_MVPMatrix;
  mat3 u_NormalMatrix;
  mat4 u_TextureMatrix0;
  mat4 u_TextureMatrix2;
  mat4 u_TextureMatrix3;
  mat4 u_LightmapTextureMatrix;
  vec4 u_CurrentColor;
  vec4 u_CurrentTexCoord0;
  vec4 u_CurrentTexCoord2;
  vec4 u_CurrentTexCoord3;
  vec4 u_Viewport;
  vec3 u_CurrentNormal;
  vec2 u_CurrentLightmapCoord;
  vec2 u_ViewportSize;
  float u_NormalScale;
  float u_MaterialShininess;
  float u_AlphaRef;
  float u_LineWidth;
  int u_LineStipple;
  vec4 u_TexGenObjPlaneS;
  vec4 u_TexGenObjPlaneT;
  vec4 u_TexGenObjPlaneR;
  vec4 u_TexGenObjPlaneQ;
  vec4 u_TexGenEyePlaneS;
  vec4 u_TexGenEyePlaneT;
  vec4 u_TexGenEyePlaneR;
  vec4 u_TexGenEyePlaneQ;
  vec4 u_ClipPlane[8];
  vec4 u_LightModelAmbient;
  vec4 u_MaterialEmission;
  vec4 u_MaterialAmbient;
  vec4 u_MaterialDiffuse;
  vec4 u_MaterialSpecular;
  vec4 u_Light0Ambient;
  vec4 u_Light0Diffuse;
  vec4 u_Light0Specular;
  vec4 u_Light0Position;
  vec4 u_Light1Ambient;
  vec4 u_Light1Diffuse;
  vec4 u_Light1Specular;
  vec4 u_Light1Position;
  vec4 u_SceneColor;
  vec3 u_LightProd0Ambient;
  vec3 u_LightProd0Diffuse;
  vec3 u_LightProd0Specular;
  vec3 u_LightProd1Ambient;
  vec3 u_LightProd1Diffuse;
  vec3 u_LightProd1Specular;
  vec4 u_TexEnvColor0;
  vec4 u_TexEnvColor1;
  vec4 u_TexEnvColor2;
  vec4 u_TexEnvColor3;
  vec4 u_OverlayColor;
  vec3 u_SecondaryColor;
  float u_AtlasGutter;
  vec4 u_FogParams;
  vec4 u_FogColor;
  vec4 u_WeatherParams0;
  vec4 u_WeatherParams1;
  vec4 u_WeatherParams2;
  vec4 u_WeatherParams3;
};

// Outputs
out vec4 v_Color;
invariant gl_Position;
out vec4 v_Overlay;
out vec4 v_TexCoord0;
out vec4 v_TexCoord1;
out float v_FogCoord;

void main() {
  // Position transform
  vec4 pos4 = vec4(a_Position, 1.0);
  mat4 instMV = mat4(vec4(a_InstRow0.x, a_InstRow1.x, a_InstRow2.x, 0.0), vec4(a_InstRow0.y, a_InstRow1.y, a_InstRow2.y, 0.0), vec4(a_InstRow0.z, a_InstRow1.z, a_InstRow2.z, 0.0), vec4(a_InstRow0.w, a_InstRow1.w, a_InstRow2.w, 1.0));
  vec4 eyePos = instMV * pos4;
  gl_Position = u_ProjectionMatrix * eyePos;
  v_Overlay = a_InstOverlay;

  // Normal transform
  vec3 normal = normalize(mat3(instMV) * a_Normal);

  // Gouraud lighting
  vec4 matColor = a_Color * a_InstColor;
  vec3 sceneColor = u_MaterialEmission.rgb + matColor.rgb * u_LightModelAmbient.rgb;
  float outAlpha = matColor.a;
  vec3 color0 = sceneColor;
  { // Light 0
    vec3 VPpli = normalize(u_Light0Position.xyz);
    float NdotVP = max(dot(normal, VPpli), 0.0);
    vec3 halfVec = normalize(VPpli + vec3(0.0, 0.0, 1.0));
    float NdotHV = max(dot(normal, halfVec), 0.0);
    float spec = (NdotVP > 0.0 && u_MaterialShininess > 0.0) ? pow(NdotHV, u_MaterialShininess) : 0.0;
    vec3 ambient = u_Light0Ambient.rgb * matColor.rgb;
    vec3 diffuse = u_Light0Diffuse.rgb * matColor.rgb;
    vec3 specular = u_Light0Specular.rgb * u_MaterialSpecular.rgb;
    color0 += ambient + NdotVP * diffuse;
    color0 += spec * specular;
  }
  { // Light 1
    vec3 VPpli = normalize(u_Light1Position.xyz);
    float NdotVP = max(dot(normal, VPpli), 0.0);
    vec3 halfVec = normalize(VPpli + vec3(0.0, 0.0, 1.0));
    float NdotHV = max(dot(normal, halfVec), 0.0);
    float spec = (NdotVP > 0.0 && u_MaterialShininess > 0.0) ? pow(NdotHV, u_MaterialShininess) : 0.0;
    vec3 ambient = u_Light1Ambient.rgb * matColor.rgb;
    vec3 diffuse = u_Light1Diffuse.rgb * matColor.rgb;
    vec3 specular = u_Light1Specular.rgb * u_MaterialSpecular.rgb;
    color0 += ambient + NdotVP * diffuse;
    color0 += spec * specular;
  }
  v_Color = vec4(clamp(color0, 0.0, 1.0), outAlpha);

  // Cube texture net
  float cubeMirror = a_CubeTex.z < 0.0 ? 1.0 : 0.0;
  vec2 cubeMidU = a_CubeMid.xy - cubeMirror * a_Normal.x;
  vec2 cubeU = cubeMidU + (1.0 - 2.0 * cubeMirror) * a_CubeDelta.xy;
  vec2 cubeV = a_CubeMid.zw + a_CubeDelta.zw;
  vec4 cubeUv = vec4(a_CubeTex.x + cubeU.x * abs(a_CubeTex.z) + cubeU.y * a_InstLightmapScale.z, a_CubeTex.y + cubeV.x * a_CubeTex.w + cubeV.y * a_InstLightmapScale.w, 0.0, 1.0);

  // Texture coordinates - unit 0
  v_TexCoord0 = cubeUv;
  v_TexCoord1 = u_LightmapTextureMatrix * vec4(a_InstLightmapScale.xy, 0.0, 1.0);
  // Fog distance
  v_FogCoord = abs(eyePos.z);
}
