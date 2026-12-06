// Compat shader dump #5 (fragment)
// Transformed: true
// Caller: openmods.renderer.shaders.ShaderHelper$GL20ShaderMethods.glShaderSource:159

#version 330 core

uniform float angelica_currentAlphaTest ; 
layout ( location = 0 ) out vec4 angelica_FragData0 ; 
uniform vec4 angelica_FogColor ; 
uniform float angelica_FogEnd ; 
uniform float angelica_FogStart ; 
uniform float angelica_FogDensity ; 
uniform mat4 angelica_LightmapTextureMatrix ; 
uniform mat3 angelica_NormalMatrix ; 
uniform mat4 angelica_ProjectionMatrixInverse ; 
uniform mat4 angelica_ProjectionMatrix ; 
uniform mat4 angelica_ModelViewMatrixInverse ; 
uniform mat4 angelica_ModelViewMatrix ; 
uniform float uHasTexture ; 
uniform float uHasColor ; 
uniform sampler2D uDefaultTexture ; 
uniform vec3 uColor ; 
in vec2 vTexCoord ; 
in vec4 vColor ; 
struct angelica_FogParameters { 
	 vec4 color ; 
	float density ; 
	float start ; 
	float end ; 
	float scale ; 
} 
; 
angelica_FogParameters angelica_Fog ; 
void main ( ) { 
	 angelica_Fog = angelica_FogParameters ( angelica_FogColor , angelica_FogDensity , angelica_FogStart , angelica_FogEnd , 1.0 / ( angelica_FogEnd - angelica_FogStart ) ) ; 
	vec4 color = vec4 ( uColor , 1.0 ) ; 
	color *= 1.0 - ( 1.0 - texture ( uDefaultTexture , vTexCoord ) ) * uHasTexture ; 
	color *= 1.0 - ( 1.0 - vColor ) * uHasColor ; 
	angelica_FragData0 = color ; 
	if ( angelica_FragData0 . a <= angelica_currentAlphaTest ) discard ; 
} 
