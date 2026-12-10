#version 150

#moj_import <lodestone:common_math.glsl>

uniform sampler2D Sampler0;
uniform float LumiTransparency;
uniform vec4 ColorModulator;
uniform float AtlasSize;
uniform float GameTime;
uniform float TimeOffset;
uniform float Speed;
uniform float Intensity;
uniform float AmplitudeScale;
uniform float XFrequency;
uniform float YFrequency;
uniform float DistortionScale;
uniform float DistortionMargin;
uniform float SurfaceRipple;
uniform float RippleStrength;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 distortionCoordinate;

out vec4 fragColor;

void main() {
    float time = GameTime * Speed + TimeOffset;
    float amplitudeScale = max(AmplitudeScale, 0.0);
    if (SurfaceRipple > 0.5) {
        vec2 worldCoordinate = distortionCoordinate * DistortionScale;
        float intensity = max(Intensity, 1.0);
        vec2 rippleUv = texCoord0 + vec2(
                cos(worldCoordinate.y * XFrequency + time),
                sin(worldCoordinate.x * YFrequency + time)
        ) / (intensity * 2.0) * amplitudeScale;
        vec4 rippleMask = texture(Sampler0, clamp(rippleUv, 0.0, 1.0));
        float pulse = 0.82 + 0.18 * sin(time * 0.35 + worldCoordinate.x + worldCoordinate.y);
        float alpha = rippleMask.a * pulse * RippleStrength * vertexColor.a * ColorModulator.a;
        if (alpha <= 0.005) {
            discard;
        }
        fragColor = vec4(vertexColor.rgb * ColorModulator.rgb, alpha);
        return;
    }

    float atlasSize = max(AtlasSize, 1.0);
    vec2 atlasCoordinate = texCoord0 * atlasSize;
    vec2 tileCoordinate = floor(atlasCoordinate);
    vec2 tileUv = fract(atlasCoordinate);
    float distortionMargin = max(DistortionMargin, 0.0);
    if (atlasSize == 1.0 && distortionMargin > 0.0) {
        float expandedSize = 1.0 + distortionMargin * 2.0;
        tileUv = tileUv * expandedSize - distortionMargin;
    }
    float intensity = max(Intensity, 1.0);
    vec2 stableCoordinate = distortionCoordinate * DistortionScale;

    tileUv += vec2(
            cos(stableCoordinate.y * XFrequency + time),
            sin(stableCoordinate.x * YFrequency + time)
    ) / intensity * amplitudeScale;
    if (atlasSize == 1.0 && distortionMargin > 0.0) {
        if (tileUv.x < 0.0 || tileUv.x > 1.0 || tileUv.y < 0.0 || tileUv.y > 1.0) {
            discard;
        }
    } else {
        tileUv = clamp(tileUv, 0.0, 1.0);
    }

    vec4 textureColor = texture(Sampler0, (tileCoordinate + tileUv) / atlasSize);
    if (textureColor.a == 0.0) {
        discard;
    }
    fragColor = transformColor(textureColor, LumiTransparency, vertexColor, ColorModulator);
}
