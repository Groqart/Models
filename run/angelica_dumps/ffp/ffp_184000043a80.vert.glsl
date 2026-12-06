#version 330 core

// Vertex attributes
layout(location = 0) in vec3 a_Position;
layout(location = 2) in vec2 a_TexCoord0;
layout(location = 5) in vec4 a_InstCenterHalf;
layout(location = 6) in vec4 a_InstUv;
layout(location = 8) in vec4 a_InstColor;
layout(location = 10) in vec2 a_InstLightmap;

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
out vec4 v_TexCoord0;
out vec4 v_TexCoord1;
out float v_FogCoord;

void main() {
  // Position transform
  vec4 pos4 = vec4(a_InstCenterHalf.xyz + a_Position * a_InstCenterHalf.w, 1.0);
  gl_Position = u_MVPMatrix * pos4;
  vec4 eyePos = u_ModelViewMatrix * pos4;

  // Color passthrough (no lighting)
  v_Color = a_InstColor;

  // Texture coordinates - unit 0
  v_TexCoord0 = vec4(mix(a_InstUv.x, a_InstUv.z, a_TexCoord0.x), mix(a_InstUv.y, a_InstUv.w, a_TexCoord0.y), 0.0, 1.0);
  v_TexCoord1 = u_LightmapTextureMatrix * vec4(a_InstLightmap, 0.0, 1.0);
  // Fog distance
  v_FogCoord = abs(eyePos.z);
}
