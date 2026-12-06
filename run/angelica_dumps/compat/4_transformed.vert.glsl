// Compat shader dump #4 (vertex)
// Transformed: true
// Caller: openmods.renderer.shaders.ShaderHelper$GL20ShaderMethods.glShaderSource:159

#version 330 core

out vec4 angelica_FrontColor ; 
uniform vec4 angelica_FogColor ; 
uniform float angelica_FogEnd ; 
uniform float angelica_FogStart ; 
uniform float angelica_FogDensity ; 
out float angelica_FogFragCoord ; 
uniform mat4 angelica_LightmapTextureMatrix ; 
uniform mat3 angelica_NormalMatrix ; 
uniform mat4 angelica_ProjectionMatrixInverse ; 
uniform mat4 angelica_ProjectionMatrix ; 
uniform mat4 angelica_ModelViewMatrixInverse ; 
uniform mat4 angelica_ModelViewMatrix ; 
layout ( location = 0 ) in vec3 aVertex ; 
layout ( location = 1 ) in vec2 aTexCoord ; 
layout ( location = 2 ) in vec4 aColor ; 
layout ( location = 3 ) in vec3 aPosition ; 
uniform float uScale ; 
out vec2 vTexCoord ; 
out vec4 vColor ; 
const vec3 offset = vec3 ( 0.5 , 0 , 0.5 ) ; 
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
	 angelica_FrontColor = vec4 ( 1.0 ) ; 
	angelica_Fog = angelica_FogParameters ( angelica_FogColor , angelica_FogDensity , angelica_FogStart , angelica_FogEnd , 1.0 / ( angelica_FogEnd - angelica_FogStart ) ) ; 
	angelica_FogFragCoord = 0.0 ; 
	vTexCoord = aTexCoord ; 
	vColor = aColor ; 
	gl_Position = ( angelica_ProjectionMatrix * angelica_ModelViewMatrix ) * vec4 ( aVertex * uScale + aPosition + offset , 1 ) ; 
} 
