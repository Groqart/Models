// Compat shader dump #19 (fragment)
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
#define FRAGMENT_SHADER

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
// Block atlas sampling, configured by TerrainSampling. For the filtered modes, the sampler bound to the atlas must
// use LINEAR_MIPMAP_LINEAR/LINEAR filtering.
#if defined(CELERITAS_TEX_FILTER_NEAREST_EMULATED) || defined(CELERITAS_TEX_FILTER_RGSS)

const vec2 ATLAS_TEXEL_SIZE = 1.0 / CELERITAS_ATLAS_SIZE;
const float ATLAS_MAX_DIMENSION = max(CELERITAS_ATLAS_SIZE.x, CELERITAS_ATLAS_SIZE.y);

#ifdef CELERITAS_ATLAS_EDGE_MASK
uniform usampler2D u_AtlasEdgeMask;

// Must match AtlasEdgeMask.
const uint EDGE_MASK_BORDER_LEFT = 1u;
const uint EDGE_MASK_BORDER_RIGHT = 2u;
const uint EDGE_MASK_BORDER_TOP = 4u;
const uint EDGE_MASK_BORDER_BOTTOM = 8u;
const uint EDGE_MASK_FALLBACK = 16u;

// Bounds of the fragment's sprite, in texels, on the sides of its cell that border another sprite.
vec2 _atlas_bound_min;
vec2 _atlas_bound_max;

// Returns false if the cell has no usable bounds and must be sampled like NATIVE.
bool _atlas_load_bounds(vec2 uv) {
    ivec2 cell = clamp(ivec2(uv * (CELERITAS_ATLAS_SIZE / CELERITAS_ATLAS_CELL_SIZE)),
            ivec2(0), CELERITAS_ATLAS_EDGE_MASK_CELLS - 1);
    uint flags = texelFetch(u_AtlasEdgeMask, cell, 0).r;

    vec2 origin = vec2(cell) * CELERITAS_ATLAS_CELL_SIZE;
    _atlas_bound_min = vec2((flags & EDGE_MASK_BORDER_LEFT) != 0u ? origin.x : -1.0e9,
            (flags & EDGE_MASK_BORDER_TOP) != 0u ? origin.y : -1.0e9);
    _atlas_bound_max = vec2((flags & EDGE_MASK_BORDER_RIGHT) != 0u ? origin.x + CELERITAS_ATLAS_CELL_SIZE : 1.0e9,
            (flags & EDGE_MASK_BORDER_BOTTOM) != 0u ? origin.y + CELERITAS_ATLAS_CELL_SIZE : 1.0e9);

    return (flags & EDGE_MASK_FALLBACK) == 0u;
}

// The UV range (min in xy, max in zw) that keeps the bilinear footprint of fetches from the given mip level inside
// the bounds.
vec4 _atlas_tap_bounds(float level) {
    float inset = 0.5 * exp2(level);
    return vec4((_atlas_bound_min + inset) * ATLAS_TEXEL_SIZE, (_atlas_bound_max - inset) * ATLAS_TEXEL_SIZE);
}

vec2 _atlas_clamp(vec2 uv, vec4 bounds) {
    return clamp(uv, bounds.xy, bounds.zw);
}

// Mip levels past the last one would make the inset larger than the cell.
float _atlas_limit_level(float level) {
    return min(level, CELERITAS_ATLAS_MAX_MIP);
}

// The mask is only used without anisotropic filtering, so textureGrad() stays within the clamp.
void _atlas_limit_footprint(inout vec2 du, inout vec2 dv) {
}
#else
// The atlas padding keeps every fetch inside its sprite.
bool _atlas_load_bounds(vec2 uv) {
    return true;
}

vec4 _atlas_tap_bounds(float level) {
    return vec4(0.0);
}

vec2 _atlas_clamp(vec2 uv, vec4 bounds) {
    return uv;
}

float _atlas_limit_level(float level) {
    return level;
}

// Anisotropic filtering spreads its samples over the whole footprint even past the last mip level, which near the
// horizon reaches beyond the padding. Without anisotropy, this only shortens footprints that use the last level anyway.
void _atlas_limit_footprint(inout vec2 du, inout vec2 dv) {
    float major = max(length(du * CELERITAS_ATLAS_SIZE), length(dv * CELERITAS_ATLAS_SIZE));

    if (major > CELERITAS_ATLAS_PADDING) {
        float scale = CELERITAS_ATLAS_PADDING / major;
        du *= scale;
        dv *= scale;
    }
}
#endif

// A level at least as coarse as the ones textureGrad() reads for these derivatives.
float _atlas_grad_level(vec2 du, vec2 dv) {
    vec2 dx = du * CELERITAS_ATLAS_SIZE;
    vec2 dy = dv * CELERITAS_ATLAS_SIZE;
    float lod = 0.5 * log2(max(dot(dx, dx), dot(dy, dy)));
    return _atlas_limit_level(max(floor(lod) + 1.0, 0.0));
}

vec4 _sample_texel_center(sampler2D tex, vec2 uv, float level) {
    float scale = exp2(level);
    vec2 texel = floor(uv * CELERITAS_ATLAS_SIZE / scale) + 0.5;
    return textureLod(tex, texel * (ATLAS_TEXEL_SIZE * scale), level);
}

// Matches what NATIVE sampling with NEAREST_MIPMAP_LINEAR filtering returns.
vec4 _sample_native(sampler2D tex, vec2 uv, vec2 du, vec2 dv) {
    vec2 dx = du * CELERITAS_ATLAS_SIZE;
    vec2 dy = dv * CELERITAS_ATLAS_SIZE;
    float lod = _atlas_limit_level(max(0.5 * log2(max(dot(dx, dx), dot(dy, dy))), 0.0));
    float low = floor(lod);

    return mix(_sample_texel_center(tex, uv, low),
            _sample_texel_center(tex, uv, _atlas_limit_level(low + 1.0)),
            lod - low);
}

// du and dv select the mip level; texelScreenSize is the unbiased footprint of one screen pixel in UV space.
vec4 _sample_nearest(sampler2D tex, vec2 uv, vec2 du, vec2 dv, vec2 texelScreenSize) {
    // Find out how far the UV is from the nearest texel center
    vec2 uvTexelCoords = uv * CELERITAS_ATLAS_SIZE;
    vec2 texelCenter = round(uvTexelCoords) - 0.5;
    vec2 texelOffset = uvTexelCoords - texelCenter;

    // Move the offset closer to the texel center based on the texel's size on screen
    texelOffset = (texelOffset - 0.5) * ATLAS_TEXEL_SIZE / texelScreenSize + 0.5;
    texelOffset = clamp(texelOffset, 0.0, 1.0);

    vec2 sampleUv = _atlas_clamp((texelCenter + texelOffset) * ATLAS_TEXEL_SIZE,
            _atlas_tap_bounds(_atlas_grad_level(du, dv)));
    _atlas_limit_footprint(du, dv);
    vec4 color = textureGrad(tex, sampleUv, du, dv);

#ifdef USE_FRAGMENT_DISCARD
    // The edge blend mixes in the color of transparent texels, which is often black, so the part of a cutout edge
    // that passes the alpha test would be darkened. Redo the blend between the surrounding level 0 texels weighted by
    // alpha. Further away, mip levels darken edges in the same way, so the correction fades out over the same range
    // where RGSS takes over, leaving no visible boundary.
    float correction = 1.0 - smoothstep(1.0, 2.0, max(texelScreenSize.x, texelScreenSize.y) * ATLAS_MAX_DIMENSION);

    if (correction > 0.0 && color.a > 0.0 && color.a < 1.0) {
        vec2 weight = clamp(sampleUv * CELERITAS_ATLAS_SIZE - texelCenter, 0.0, 1.0);
        vec4 bounds = _atlas_tap_bounds(0.0);

        vec4 t00 = textureLod(tex, _atlas_clamp(texelCenter * ATLAS_TEXEL_SIZE, bounds), 0.0);
        vec4 t10 = textureLod(tex, _atlas_clamp((texelCenter + vec2(1.0, 0.0)) * ATLAS_TEXEL_SIZE, bounds), 0.0);
        vec4 t01 = textureLod(tex, _atlas_clamp((texelCenter + vec2(0.0, 1.0)) * ATLAS_TEXEL_SIZE, bounds), 0.0);
        vec4 t11 = textureLod(tex, _atlas_clamp((texelCenter + vec2(1.0, 1.0)) * ATLAS_TEXEL_SIZE, bounds), 0.0);

        vec4 premultiplied = mix(
                mix(vec4(t00.rgb * t00.a, t00.a), vec4(t10.rgb * t10.a, t10.a), weight.x),
                mix(vec4(t01.rgb * t01.a, t01.a), vec4(t11.rgb * t11.a, t11.a), weight.x),
                weight.y);

        if (premultiplied.a > 0.0) {
            color.rgb = mix(color.rgb, premultiplied.rgb / premultiplied.a, correction);
        }
    }
#endif

    return color;
}

// Rotated-grid supersampling. du and dv are unbiased; biasScale is exp2(bias).
vec4 _sample_rgss(sampler2D tex, vec2 uv, vec2 du, vec2 dv, vec2 texelScreenSize, float bias, float biasScale) {
    float maxTexelSize = max(texelScreenSize.x, texelScreenSize.y);
    float minPixelSize = 1.0 / ATLAS_MAX_DIMENSION;

    float blendFactor = smoothstep(minPixelSize, minPixelSize * 2.0, maxTexelSize);

    if (blendFactor <= 0.0) {
        return _sample_nearest(tex, uv, du * biasScale, dv * biasScale, texelScreenSize);
    }

    // log2(sqrt(length(du) * length(dv)) / minPixelSize)
    vec2 duTexels = du * ATLAS_MAX_DIMENSION;
    vec2 dvTexels = dv * ATLAS_MAX_DIMENSION;
    float lod = _atlas_limit_level(max(0.0, 0.25 * log2(dot(duTexels, duTexels) * dot(dvTexels, dvTexels)) + bias));

    // The sampler blends the two levels around lod, so the coarser one sets the inset.
    vec4 bounds = _atlas_tap_bounds(_atlas_limit_level(floor(lod) + 1.0));

    vec4 rgssColor = textureLod(tex, _atlas_clamp(uv + vec2(0.125, 0.375) * ATLAS_TEXEL_SIZE, bounds), lod);
    rgssColor += textureLod(tex, _atlas_clamp(uv + vec2(-0.125, -0.375) * ATLAS_TEXEL_SIZE, bounds), lod);
    rgssColor += textureLod(tex, _atlas_clamp(uv + vec2(0.375, -0.125) * ATLAS_TEXEL_SIZE, bounds), lod);
    rgssColor += textureLod(tex, _atlas_clamp(uv + vec2(-0.375, 0.125) * ATLAS_TEXEL_SIZE, bounds), lod);
    rgssColor *= 0.25;

    if (blendFactor >= 1.0) {
        return rgssColor;
    }

    vec4 nearestColor = _sample_nearest(tex, uv, du * biasScale, dv * biasScale, texelScreenSize);

    return mix(nearestColor, rgssColor, blendFactor);
}

#endif

// Samples the block atlas, offsetting the selected mip level by bias like texture(tex, uv, bias) does.
vec4 _sample_terrain(sampler2D tex, vec2 uv, float bias) {
#if defined(CELERITAS_TEX_FILTER_NEAREST_EMULATED) || defined(CELERITAS_TEX_FILTER_RGSS)
    vec2 du = dFdx(uv);
    vec2 dv = dFdy(uv);
    vec2 texelScreenSize = sqrt(du * du + dv * dv);
    float biasScale = exp2(bias);

    if (!_atlas_load_bounds(uv)) {
        return _sample_native(tex, uv, du * biasScale, dv * biasScale);
    }

#ifdef CELERITAS_TEX_FILTER_RGSS
    return _sample_rgss(tex, uv, du, dv, texelScreenSize, bias, biasScale);
#else
    return _sample_nearest(tex, uv, du * biasScale, dv * biasScale, texelScreenSize);
#endif
#else
    return texture(tex, uv, bias);
#endif
}

in vec4 v_Color;
in vec4 v_RdhFactor;
in vec2 v_QuadCoord;
in vec2 v_TexCoord;

#if defined(USE_FOG) && defined(CHUNK_FADE_IN_DURATION_MS) && CHUNK_FADE_IN_DURATION_MS > 0
in float v_ChunkAgeMs;
#endif

in float v_MaterialMipBias;
#ifdef USE_FRAGMENT_DISCARD
in float v_MaterialAlphaCutoff;
#endif

#if defined(USE_FOG_POSTMODERN)
in float v_SphericalFragDistance;
in float v_CylindricalFragDistance;
#elif defined(USE_FOG)
in float v_FragDistance;
#endif

uniform sampler2D u_BlockTex; // The block texture

#ifndef LEGACY
out vec4 fragColor; // The output fragment for the color framebuffer
#else
#define fragColor gl_FragColor
#endif

#if !defined(LEGACY) && defined(TRANSLUCENCY_SPLIT)
// Fragments behind the block-entity layer's depth go to a second sheet (TranslucencyLayers).
uniform bool u_SplitEnabled;
uniform sampler2D u_SplitDepth;
layout(location = 1) out vec4 fragBehind;
#endif

vec2 snapToTexelCentre(vec2 uv, vec2 texelSize, vec2 texelsPerPixel) {
    vec2 centreCoords = uv / texelSize - 0.5;
    vec2 lowerCentre = floor(centreCoords);
    vec2 alongSeam = centreCoords - lowerCentre;

    vec2 rampWidth = clamp(texelsPerPixel, vec2(1e-8), vec2(1.0));
    alongSeam = clamp((alongSeam - 0.5) / rampWidth + 0.5, 0.0, 1.0);

    return (lowerCentre + alongSeam + 0.5) * texelSize;
}

vec2 texelsPerPixelOf(vec2 du, vec2 dv, vec2 texelSize) {
    return sqrt(du * du + dv * dv) / texelSize;
}

#ifdef USE_ANISOTROPIC
float footprintScale(vec2 du, vec2 dv, vec2 texelSize, float limitTexels) {
    float footprint = max(length(du / texelSize), length(dv / texelSize));
    return min(1.0, limitTexels / max(footprint, 1e-8));
}
#endif

vec4 sampleTexelSnapped(sampler2D tex, vec2 uv, vec2 texelSize, vec2 du, vec2 dv, vec2 texelsPerPixel) {
    vec2 snapped = snapToTexelCentre(uv, texelSize, texelsPerPixel);

#if defined(TERRAIN_NO_MIPS) && !defined(USE_ANISOTROPIC)
    return textureLod(tex, snapped, 0.0);
#else
    float gradientScale = exp2(v_MaterialMipBias);
#ifdef USE_ANISOTROPIC
    gradientScale *= footprintScale(du * gradientScale, dv * gradientScale, texelSize, TERRAIN_GUTTER);
#endif

    return textureGrad(tex, snapped, du * gradientScale, dv * gradientScale);
#endif
}

vec4 sampleTexelSnapped(sampler2D tex, vec2 uv, vec2 texelSize) {
    vec2 du = dFdx(uv);
    vec2 dv = dFdy(uv);

    return sampleTexelSnapped(tex, uv, texelSize, du, dv, texelsPerPixelOf(du, dv, texelSize));
}

#ifdef USE_RGSS

#ifndef RGSS_MIP_BIAS
#define RGSS_MIP_BIAS -1.0
#endif

// Standard rotated-grid supersampling offsets, in texels.
const vec2 RGSS_OFFSETS[4] = vec2[4](
    vec2( 0.125,  0.375),
    vec2(-0.125, -0.375),
    vec2( 0.375, -0.125),
    vec2(-0.375,  0.125)
);

#ifdef USE_ANISOTROPIC
const float RGSS_FOOTPRINT_LIMIT = 0.75 * TERRAIN_GUTTER;
#endif

vec4 sampleRGSS(sampler2D tex, vec2 uv, vec2 texelSize) {
    vec2 du = dFdx(uv);
    vec2 dv = dFdy(uv);

    vec2 texelsPerPixel = texelsPerPixelOf(du, dv, texelSize);
    float rgssFactor = smoothstep(1.0, 2.0, max(texelsPerPixel.x, texelsPerPixel.y));

#ifdef USE_ANISOTROPIC
    float footprint = max(length(du / texelSize), length(dv / texelSize));
    rgssFactor *= 1.0 - smoothstep(RGSS_FOOTPRINT_LIMIT, TERRAIN_GUTTER, footprint);
#endif

    if (rgssFactor <= 0.0) {
        return sampleTexelSnapped(tex, uv, texelSize, du, dv, texelsPerPixel);
    }

    vec4 rgss = vec4(0.0);
#ifdef USE_ANISOTROPIC
    float fit = footprintScale(du, dv, texelSize, RGSS_FOOTPRINT_LIMIT);
    vec2 spreadU = du * fit;
    vec2 spreadV = dv * fit;

    // The taps span the footprint; the gradients are one mip sharper, which is what four of them buy.
    float gradientScale = exp2(v_MaterialMipBias + RGSS_MIP_BIAS);
    vec2 gradU = spreadU * gradientScale;
    vec2 gradV = spreadV * gradientScale;

    for (int i = 0; i < 4; i++) {
        rgss += textureGrad(tex, uv + RGSS_OFFSETS[i].x * spreadU + RGSS_OFFSETS[i].y * spreadV, gradU, gradV);
    }
#elif defined(TERRAIN_NO_MIPS)
    const float lod = 0.0;

    for (int i = 0; i < 4; i++) {
        rgss += textureLod(tex, uv + RGSS_OFFSETS[i] * texelSize, lod);
    }
#else
    float duLength = length(du / texelSize);
    float dvLength = length(dv / texelSize);
    float lod = max(0.0, 0.5 * log2(duLength * dvLength) + v_MaterialMipBias + RGSS_MIP_BIAS);

    for (int i = 0; i < 4; i++) {
        rgss += textureLod(tex, uv + RGSS_OFFSETS[i] * texelSize, lod);
    }
#endif
    rgss *= 0.25;

    if (rgssFactor >= 1.0) {
        return rgss;
    }

    return mix(sampleTexelSnapped(tex, uv, texelSize, du, dv, texelsPerPixel), rgss, rgssFactor);
}
#endif

void main() {
#ifdef USE_TEXEL_SNAP
    vec2 texelSize = 1.0 / vec2(textureSize(u_BlockTex, 0));
#ifdef USE_RGSS
    vec4 diffuseColor = sampleRGSS(u_BlockTex, v_TexCoord, texelSize);
#else
    vec4 diffuseColor = sampleTexelSnapped(u_BlockTex, v_TexCoord, texelSize);
#endif
#else
    vec4 diffuseColor = _sample_terrain(u_BlockTex, v_TexCoord, v_MaterialMipBias);
#endif

#ifdef USE_FRAGMENT_DISCARD
    if (diffuseColor.a < v_MaterialAlphaCutoff) {
        discard;
    }
#endif

    vec4 m_color = v_Color;
    // Apply correction factor to make the resulting color very close to what true bilinear interpolation would obtain
    // min(x, y) * (1 - max(x, y)) == min(x, y) - (x * y)
    float correctionWeight = min(v_QuadCoord.x, v_QuadCoord.y) - (v_QuadCoord.x * v_QuadCoord.y);
    m_color += v_RdhFactor * correctionWeight;

#ifdef USE_VANILLA_COLOR_FORMAT
    // Apply per-vertex color. AO shade is applied ahead of time on the CPU.
    diffuseColor *= m_color;
#else
    // Apply per-vertex color
    diffuseColor.rgb *= m_color.rgb;

    // Apply ambient occlusion "shade"
    diffuseColor.rgb *= m_color.a;
#endif

#ifdef USE_FOG

#if defined(CHUNK_FADE_IN_DURATION_MS) && CHUNK_FADE_IN_DURATION_MS > 0
    // Make chunk fade in over a short duration
    if (v_ChunkAgeMs < CHUNK_FADE_IN_DURATION_MS) {
        diffuseColor = vec4(mix(_fogBackground(u_FogColor), diffuseColor.rgb, (clamp(v_ChunkAgeMs, 0, CHUNK_FADE_IN_DURATION_MS) / CHUNK_FADE_IN_DURATION_MS)), diffuseColor.a);
    }
#endif

#if defined(USE_FOG_POSTMODERN)
    fragColor = _blendFog(diffuseColor,
                          _linearFogValue(v_SphericalFragDistance, u_EnvFogStart, u_EnvFogEnd),
                          _linearFogValue(v_CylindricalFragDistance, u_RenderDistFogStart, u_RenderDistFogEnd),
                          u_FogColor);
#else // Legacy fog
    float fragDistance;
    if (u_FogShape == FOG_SHAPE_PLANAR) {
        fragDistance = gl_FragCoord.z / gl_FragCoord.w;
    } else {
        fragDistance = v_FragDistance;
    }
#if defined(USE_FOG_EXP2)
    fragColor = _exp2Fog(diffuseColor, fragDistance, u_FogColor, u_FogDensity);
#elif defined(USE_FOG_EXP)
    fragColor = _expFog(diffuseColor, fragDistance, u_FogColor, u_FogDensity);
#elif defined(USE_FOG_SMOOTH)
    fragColor = _linearFog(diffuseColor, fragDistance, u_FogColor, u_FogStart, u_FogEnd);
#endif
#endif

#else // No fog
    fragColor = diffuseColor;
#endif

#if !defined(LEGACY) && defined(TRANSLUCENCY_SPLIT)
    fragBehind = vec4(0.0);
    if (u_SplitEnabled && gl_FragCoord.z > texelFetch(u_SplitDepth, ivec2(gl_FragCoord.xy), 0).r) {
        fragBehind = fragColor;
        fragColor = vec4(0.0);
    }
#endif
}