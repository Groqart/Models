// Compat shader dump #18 (vertex)
// Transformed: false
// Caller: org.taumc.celeritas.lwjgl.lwjgl2.LWJGL2Service.glShaderSourceSafe:406

#version 330 core
#extension GL_ARB_shader_storage_buffer_object : require
#extension GL_ARB_shader_image_load_store : require
#extension GL_ARB_shading_language_420pack : require
#define USE_TEXEL_SNAP
#define TERRAIN_GUTTER 16.0
#define USE_RGSS
#define VERT_QUAD_RDH_FACTOR
#define USE_FOG
#define USE_ANISOTROPIC
#define USE_VERTEX_PULLING
#define USE_FOG_SMOOTH
#define TRANSLUCENCY_SPLIT
#define USE_FRAGMENT_DISCARD
#define VERTEX_SHADER

#ifdef LEGACY
#extension GL_EXT_gpu_shader4 : require
#endif

const int FOG_SHAPE_SPHERICAL = 0;
const int FOG_SHAPE_CYLINDRICAL = 1;
const int FOG_SHAPE_PLANAR = 2;

uniform int u_FogShape;
uniform vec4 u_FogColor;

#ifdef USE_FOG_SMOOTH
uniform float u_FogStart;
uniform float u_FogEnd;
#endif

#ifdef USE_FOG_POSTMODERN
uniform float u_RenderDistFogStart;
uniform float u_RenderDistFogEnd;
uniform float u_EnvFogStart;
uniform float u_EnvFogEnd;
#endif

#if defined(USE_FOG_EXP) || defined(USE_FOG_EXP2)
uniform float u_FogDensity;
#endif

#if defined(USE_SKY_FOG) && defined(FRAGMENT_SHADER)
#define CELERITAS_SKY_FOG

uniform sampler2D u_SkyTex;
uniform float u_SkyFogEdgeStart;
uniform float u_SkyFogEdgeEnd;

vec3 _skyColor() {
#ifdef LEGACY
    return texelFetch2D(u_SkyTex, ivec2(gl_FragCoord.xy), 0).rgb;
#else
    return texelFetch(u_SkyTex, ivec2(gl_FragCoord.xy), 0).rgb;
#endif
}
#endif

float _linearFogValue(float fragDistance, float fogStart, float fogEnd) {
#ifdef USE_FOG
    if (fragDistance <= fogStart) {
        return 0.0;
    } else if (fragDistance >= fogEnd) {
        return 1.0;
    }

    return smoothstep(fogStart, fogEnd, fragDistance);
#else
    return 1.0;
#endif
}

vec3 _fogBackground(vec4 fogColor) {
#ifdef CELERITAS_SKY_FOG
    return _skyColor();
#else
    return fogColor.rgb;
#endif
}

// environment: fog from the surroundings (water, weather, blindness), which fades toward the fog color.
// edge: fog hiding the render distance limit, which with sky fog fades toward the sky behind the fragment.
vec4 _blendFog(vec4 fragColor, float environment, float edge, vec4 fogColor) {
    float fogValue = max(environment, edge);

    if (fogValue <= 0.0) {
        return fragColor;
    }

    vec3 target = fogColor.rgb;

#ifdef CELERITAS_SKY_FOG
    // The dominant fog picks the color. Nearly opaque environmental fog also turns into the sky, so that fully
    // fogged terrain matches the background.
    float skyWeight = edge >= environment ? 1.0 : edge / environment;
    skyWeight = max(skyWeight, smoothstep(0.9, 1.0, environment));
    if (skyWeight > 0.0) {
        target = mix(target, _skyColor(), skyWeight);
    }
#endif

    return vec4(mix(fragColor.rgb, target, fogValue * fogColor.a), fragColor.a);
}

// Single-range fog. With sky fog, the render distance edge comes from u_SkyFogEdge* and fades into the sky separately.
vec4 _linearFog(vec4 fragColor, float fragDistance, vec4 fogColor, float fogStart, float fogEnd) {
#ifdef USE_FOG
#ifdef CELERITAS_SKY_FOG
    float environment = _linearFogValue(fragDistance, fogStart, fogEnd);
    float edge = _linearFogValue(fragDistance, u_SkyFogEdgeStart, u_SkyFogEdgeEnd);
    return _blendFog(fragColor, environment, edge, fogColor);
#else
    if (fragDistance <= fogStart) {
        return fragColor;
    }
    float factor = fragDistance < fogEnd ? smoothstep(fogStart, fogEnd, fragDistance) : 1.0;
    return vec4(mix(fragColor.rgb, fogColor.rgb, factor * fogColor.a), fragColor.a);
#endif
#else
    return fragColor;
#endif
}

vec4 _exp2Fog(vec4 fragColor, float fragDistance, vec4 fogColor, float fogDensity) {
#ifdef USE_FOG
    float dist = fragDistance * fogDensity;
    float factor = clamp(1.0 / exp2(dist * dist), 0.0, 1.0);
    vec3 blended = mix(fogColor.rgb, fragColor.rgb, factor * fogColor.a);

    return vec4(blended, fragColor.a); // alpha value of fragment cannot be modified
#else
    return fragColor;
#endif
}

vec4 _expFog(vec4 fragColor, float fragDistance, vec4 fogColor, float fogDensity) {
#ifdef USE_FOG
    float dist = fragDistance * fogDensity;
    float factor = clamp(1.0 / exp(dist), 0.0, 1.0);
    vec3 blended = mix(fogColor.rgb, fragColor.rgb, factor * fogColor.a);

    return vec4(blended, fragColor.a); // alpha value of fragment cannot be modified
#else
    return fragColor;
#endif
}

float getFragDistance(int fogShape, vec3 position) {
    // Use the maximum of the horizontal and vertical distance to get cylindrical fog if fog shape is cylindrical
    if (fogShape == FOG_SHAPE_CYLINDRICAL) {
        return max(length(position.xz), abs(position.y));
    } else {
        return length(position);
    }
}
// The position of the vertex around the model origin
vec3 _vert_position;

// The block texture coordinate of the vertex
vec2 _vert_tex_diffuse_coord;

// The light texture coordinate of the vertex
ivec2 _vert_tex_light_coord;

// The color of the vertex
vec4 _vert_color;

// The "rdh factor" of the vertex, used when applying AO correction
vec4 _vert_rdh_factor;

// The index of the draw command which this vertex belongs to
uint _draw_id;

// The material bits for the primitive
uint _material_params;

#define REGION_SIZE 256

uvec3 _get_relative_chunk_coord(uint pos) {
    // Packing scheme is defined by LocalSectionIndex
    return uvec3(pos) >> uvec3(5u, 0u, 2u) & uvec3(7u, 3u, 7u);
}

vec3 _get_draw_translation(uint pos) {
    return _get_relative_chunk_coord(pos) * vec3(16.0);
}

#define VERT_HAS_a_QuadData
#define VERT_HAS_a_Position
#define VERT_HAS_a_LightCoord
#define VERT_HAS_a_TexCoord
#define VERT_HAS_a_Color
#define VERT_HAS_a_LowBits

uvec2 a_QuadData;
uvec3 a_Position;
uint a_LightCoord;
uvec2 a_TexCoord;
vec4 a_Color;
uint a_LowBits;

int _vert_corner;

#define VERT_CAN_FETCH_CORNERS

layout(std430, binding = 15) readonly buffer _VertexData { uint _vf_words[]; };

struct _VertInputs {
    uvec3 a_Position;
    uint a_LightCoord;
    uvec2 a_TexCoord;
    vec4 a_Color;
    uint a_LowBits;
};

_VertInputs _vert_fetch_corner(int corner) {
    int _vf_vertex = ((gl_VertexID / 4) * 22) + 2 + (corner * 5);
    uint _vf_v0 = _vf_words[_vf_vertex + 0];
    uint _vf_v1 = _vf_words[_vf_vertex + 1];
    uint _vf_v2 = _vf_words[_vf_vertex + 2];
    uint _vf_v3 = _vf_words[_vf_vertex + 3];
    uint _vf_v4 = _vf_words[_vf_vertex + 4];
    _VertInputs v;
    v.a_Position = uvec3((_vf_v0 & 0xFFFFu), ((_vf_v0 >> 16u) & 0xFFFFu), (_vf_v1 & 0xFFFFu));
    v.a_LightCoord = ((_vf_v1 >> 16u) & 0xFFFFu);
    v.a_TexCoord = uvec2((_vf_v2 & 0xFFFFu), ((_vf_v2 >> 16u) & 0xFFFFu));
    v.a_Color = vec4((float((_vf_v3 & 0xFFu)) / 255.0), (float(((_vf_v3 >> 8u) & 0xFFu)) / 255.0), (float(((_vf_v3 >> 16u) & 0xFFu)) / 255.0), (float(((_vf_v3 >> 24u) & 0xFFu)) / 255.0));
    v.a_LowBits = _vf_v4;
    return v;
}

void _vert_fetch() {
    _vert_corner = gl_VertexID % 4;
    int _vf_record = (gl_VertexID / 4) * 22;
    uint _vf_h0 = _vf_words[_vf_record + 0];
    uint _vf_h1 = _vf_words[_vf_record + 1];
    a_QuadData = uvec2(_vf_h0, _vf_h1);
    _VertInputs v = _vert_fetch_corner(_vert_corner);
    a_Position = v.a_Position;
    a_LightCoord = v.a_LightCoord;
    a_TexCoord = v.a_TexCoord;
    a_Color = v.a_Color;
    a_LowBits = v.a_LowBits;
}

vec4 _get_rdh_factor() {
#ifdef VERT_HAS_a_RdhFactor
    return a_RdhFactor;
#else
    return vec4(0.0);
#endif
}

// The layout is defined by QuadRelativeChunkVertex

#ifndef VERT_CAN_FETCH_CORNERS
#error "QuadRelativeChunkVertex can only be pulled"
#endif

// The quad's origin, in 1/4 blocks relative to the section
ivec3 _vert_quad_origin() {
    return ivec3((uvec3(a_QuadData.x) >> uvec3(0u, 7u, 14u)) & uvec3(0x7Fu)) - 32;
}

vec3 _vert_decode_position(uvec3 position, uint low_bits) {
    uvec3 offset = (position << 5u) | ((uvec3(low_bits) >> uvec3(0u, 5u, 10u)) & uvec3(0x1Fu));
    ivec3 origin = _vert_quad_origin() << 18;
    int shift = int((a_QuadData.x >> 21u) & 0x7u);
    // Summed as integers so the only rounding is the conversion to float
    return vec3(origin + (ivec3(offset) << shift)) * (1.0 / 1048576.0);
}

vec2 _vert_decode_tex_coord(uvec2 tex_coord, uint low_bits) {
    uvec2 coord = (tex_coord << 4u) | ((uvec2(low_bits) >> uvec2(15u, 19u)) & uvec2(0xFu));
    return vec2(coord) * (1.0 / 1048576.0);
}

vec4 _vert_decode_color(vec4 color, uint low_bits) {
    float ao = float((low_bits >> 23u) & 0xFFu) / 255.0;
    return vec4(color.rgb * ao, color.a);
}

ivec2 _vert_decode_light_coord(uint light_coord) {
    return ivec2(uvec2(light_coord, light_coord >> 8u) & uvec2(0xFFu));
}

void _vert_init() {
    _vert_fetch();

    _vert_position = _vert_decode_position(a_Position, a_LowBits);
    _vert_tex_diffuse_coord = _vert_decode_tex_coord(a_TexCoord, a_LowBits);
    _vert_color = _vert_decode_color(a_Color, a_LowBits);
#ifdef VERT_QUAD_RDH_FACTOR
    _vert_rdh_factor = vec4(ivec4(uvec4(a_QuadData.y) << uvec4(21u, 14u, 7u, 0u)) >> 25) * (1.0 / 63.0);
#else
    _vert_rdh_factor = _get_rdh_factor();
#endif

    _material_params = a_QuadData.y & 0xFu;
    _draw_id = a_QuadData.x >> 24u;
    _vert_tex_light_coord = _vert_decode_light_coord(a_LightCoord);
}

vec3 _vert_corner_position(int corner) {
    _VertInputs v = _vert_fetch_corner(corner);
    return _vert_decode_position(v.a_Position, v.a_LowBits);
}

vec2 _vert_corner_tex_coord(int corner) {
    _VertInputs v = _vert_fetch_corner(corner);
    return _vert_decode_tex_coord(v.a_TexCoord, v.a_LowBits);
}
// The projection matrix
uniform mat4 u_ProjectionMatrix;

// The model-view matrix
uniform mat4 u_ModelViewMatrix;

// The model-view-projection matrix
#define u_ModelViewProjectionMatrix (uProjectionMatrix * u_ModelViewMatrix)
const uint MATERIAL_USE_MIP_OFFSET = 0u;
const uint MATERIAL_ALPHA_CUTOFF_OFFSET = 1u;

// Indexed by the ordinal of AlphaCutoffParameter.
const float[4] ALPHA_CUTOFF = float[4](0.0, 0.01, 0.1, 0.5);

float _material_mip_bias(uint material) {
    return ((material >> MATERIAL_USE_MIP_OFFSET) & 1u) != 0u ? 0.0 : -4.0;
}

float _material_alpha_cutoff(uint material) {
    return ALPHA_CUTOFF[(material >> MATERIAL_ALPHA_CUTOFF_OFFSET) & 3u];
}
// Lighting and bilinear color correction for block_layer_opaque.vsh. Must be imported after chunk_vertex.glsl.

#ifndef CELERITAS_NO_LIGHTMAP
uniform sampler2D u_LightTex; // The light map texture sampler

vec4 _sample_lightmap(sampler2D lightMap, ivec2 uv) {
    // Explicit LOD: Mesa's d3d12 driver lowers texture() on a linear GL_CLAMP sampler (the 1.8 lightmap) to a
    // derivative-based angelica_renamed_sample even in vertex shaders, which then fails to compile.
    return textureLod(lightMap, clamp(uv / 256.0, vec2(0.5 / 16.0), vec2(15.5 / 16.0)), 0.0);
}
#endif

vec4 _light_color(ivec2 lightCoord) {
#ifdef CELERITAS_NO_LIGHTMAP
    return vec4(1.0);
#else
    return _sample_lightmap(u_LightTex, lightCoord);
#endif
}

// How far the lit colors of this vertex's quad are from varying bilinearly across it, which is split along its 0-2
// diagonal.
vec4 _vert_lit_rdh_factor(vec4 lightColor) {
    return _vert_rdh_factor * 2.0 * vec4(lightColor.rgb, 1.0);
}

// Avoid z-fighting between the solid and cutout copies of this program
invariant gl_Position;

out vec4 v_Color;
out vec4 v_RdhFactor;
out vec2 v_QuadCoord;
out vec2 v_TexCoord;

#if defined(USE_FOG) && defined(CHUNK_FADE_IN_DURATION_MS) && CHUNK_FADE_IN_DURATION_MS > 0
out float v_ChunkAgeMs;
#endif

out float v_MaterialMipBias;
#ifdef USE_FRAGMENT_DISCARD
out float v_MaterialAlphaCutoff;
#endif

#if defined(USE_FOG_POSTMODERN)
out float v_SphericalFragDistance;
out float v_CylindricalFragDistance;
#elif defined(USE_FOG)
out float v_FragDistance;
#endif

uniform vec3 u_RegionOffset;

#if defined(USE_FOG) && defined(CHUNK_FADE_IN_DURATION_MS) && CHUNK_FADE_IN_DURATION_MS > 0
uniform float celeritas_ChunkAges[REGION_SIZE];
#endif

void main() {
    _vert_init();

    // Transform the chunk-local vertex position into world model space
    vec3 translation = u_RegionOffset + _get_draw_translation(_draw_id);
    vec3 position = _vert_position + translation;

#if defined(USE_FOG_POSTMODERN)
    v_SphericalFragDistance = getFragDistance(FOG_SHAPE_SPHERICAL, position);
    v_CylindricalFragDistance = getFragDistance(FOG_SHAPE_CYLINDRICAL, position);
#elif defined(USE_FOG)
    v_FragDistance = getFragDistance(u_FogShape, position);
#endif

    // Transform the vertex position into model-view-projection space
    gl_Position = u_ProjectionMatrix * u_ModelViewMatrix * vec4(position, 1.0);

    // Add the light color to the vertex color, and pass the texture coordinates to the fragment shader
    vec4 lightColor = _light_color(_vert_tex_light_coord);
    v_Color = _vert_color * lightColor;
    v_RdhFactor = _vert_lit_rdh_factor(lightColor);

    int corner = _vert_corner;
    v_QuadCoord = vec2(corner >= 2 ? 1.0 : 0.0,
            corner == 1 || corner == 2 ? 1.0 : 0.0);
    v_TexCoord = _vert_tex_diffuse_coord;

    v_MaterialMipBias = _material_mip_bias(_material_params);
#ifdef USE_FRAGMENT_DISCARD
    v_MaterialAlphaCutoff = _material_alpha_cutoff(_material_params);
#endif
#if defined(USE_FOG) && defined(CHUNK_FADE_IN_DURATION_MS) && CHUNK_FADE_IN_DURATION_MS > 0
    v_ChunkAgeMs = celeritas_ChunkAges[_draw_id];
#endif
}