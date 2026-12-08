#version 150

uniform sampler2D Sampler0;
uniform mat4 ProjMat;
uniform int EffectType;
uniform vec3 PlaneCenter;
uniform vec3 PlaneRight;
uniform vec3 PlaneUp;
uniform vec3 PlaneNormal;
uniform vec2 PlaneHalfSize;
uniform vec3 WaveOrigin;
uniform float WaveRadius;
uniform float WaveMaxRadius;
uniform float WaveThickness;
uniform float MaxDisplacement;
uniform float WaveFade;
uniform float Time;

const float MAX_DISPLACEMENT_PIXELS = 32.0;

in vec2 texCoord0;

out vec4 fragColor;

vec3 reconstructViewPosition(vec2 uv, float depth) {
    vec4 clipPosition = vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 viewPosition = inverse(ProjMat) * clipPosition;
    return viewPosition.xyz / viewPosition.w;
}

vec3 reconstructViewRay(vec2 uv) {
    vec4 farPosition = inverse(ProjMat) * vec4(uv * 2.0 - 1.0, 1.0, 1.0);
    return normalize(farPosition.xyz / farPosition.w);
}

vec2 projectViewDisplacement(vec3 viewPosition, vec2 viewDisplacement) {
    vec4 originalClip = ProjMat * vec4(viewPosition, 1.0);
    vec4 displacedClip = ProjMat * vec4(viewPosition + vec3(viewDisplacement, 0.0), 1.0);
    if (originalClip.w <= 0.0001 || displacedClip.w <= 0.0001) {
        return vec2(0.0);
    }

    vec2 originalUv = originalClip.xy / originalClip.w * 0.5 + 0.5;
    vec2 displacedUv = displacedClip.xy / displacedClip.w * 0.5 + 0.5;
    return displacedUv - originalUv;
}

vec2 clampDisplacementToPixels(vec2 uvDisplacement) {
    vec2 viewportSize = vec2(textureSize(Sampler0, 0));
    vec2 pixelDisplacement = uvDisplacement * viewportSize;
    float pixelDistance = length(pixelDisplacement);
    if (pixelDistance > MAX_DISPLACEMENT_PIXELS) {
        pixelDisplacement *= MAX_DISPLACEMENT_PIXELS / pixelDistance;
    }
    return pixelDisplacement / viewportSize;
}

void main() {
    float sceneDepth = texture(Sampler0, texCoord0).r;
    bool hasSceneGeometry = sceneDepth < 0.999999;
    vec3 scenePosition = vec3(0.0);
    float sceneDistance = 0.0;
    if (hasSceneGeometry) {
        scenePosition = reconstructViewPosition(texCoord0, sceneDepth);
        sceneDistance = length(scenePosition);
    }

    vec2 displacement = vec2(0.0);
    vec3 projectionPosition = vec3(0.0);

    if (EffectType == 0) {
        if (!hasSceneGeometry) {
            discard;
        }
        vec3 rayDirection = scenePosition / max(sceneDistance, 0.0001);
        float denominator = dot(rayDirection, PlaneNormal);
        if (abs(denominator) < 0.0001) {
            discard;
        }

        float planeDistance = dot(PlaneCenter, PlaneNormal) / denominator;
        if (planeDistance <= 0.0 || planeDistance >= sceneDistance) {
            discard;
        }

        vec3 planePosition = rayDirection * planeDistance;
        vec3 localPosition = planePosition - PlaneCenter;
        vec2 local = vec2(dot(localPosition, PlaneRight), dot(localPosition, PlaneUp));
        if (abs(local.x) > PlaneHalfSize.x || abs(local.y) > PlaneHalfSize.y) {
            discard;
        }
        vec2 edgeDistance = 1.0 - abs(local) / max(PlaneHalfSize, vec2(0.0001));
        float edgeFade = smoothstep(0.0, 0.08, min(edgeDistance.x, edgeDistance.y));
        if (edgeFade <= 0.0) {
            discard;
        }

        float waveX = sin(local.x * 1.35 + sin(local.y * 0.82 + Time * 0.42) + Time * 0.25);
        float waveY = cos(local.y * 1.18 + cos(local.x * 0.73 - Time * 0.31) - Time * 0.20);
        vec2 direction = vec2(waveX, waveY);
        float directionLength = length(direction);
        if (directionLength > 1.0) {
            direction /= directionLength;
        }
        displacement = direction * MaxDisplacement * edgeFade;
        projectionPosition = scenePosition;
    } else {
        vec3 rayDirection = reconstructViewRay(texCoord0);
        float centerAlongRay = dot(WaveOrigin, rayDirection);
        float perpendicularDistanceSquared = max(
                dot(WaveOrigin, WaveOrigin) - centerAlongRay * centerAlongRay,
                0.0
        );
        float impactDistance = sqrt(perpendicularDistanceSquared);
        float maxRadius = max(WaveMaxRadius, 0.0001);
        float waveRadius = clamp(WaveRadius, 0.0, maxRadius);
        float halfThickness = max(WaveThickness * 0.5, 0.0001);

        vec4 projectedOrigin = ProjMat * vec4(WaveOrigin, 1.0);
        vec2 projectedOriginUv = vec2(0.5);
        if (abs(projectedOrigin.w) > 0.0001) {
            projectedOriginUv = projectedOrigin.xy / projectedOrigin.w * 0.5 + 0.5;
        }
        vec2 screenRadial = texCoord0 - projectedOriginUv;
        float screenDistance = length(screenRadial);
        if (screenDistance <= 0.0001) {
            discard;
        }
        vec2 screenDirection = screenRadial / screenDistance;
        float angle = atan(screenDirection.y, screenDirection.x);

        float radiusWarp = 0.075 * sin(angle * 2.0 + Time * 0.23)
                + 0.045 * cos(angle * 3.0 - Time * 0.17);
        float localWaveRadius = min(maxRadius, max(0.0, waveRadius * (1.0 + radiusWarp)));
        float visibleShellRadius = min(maxRadius, waveRadius * 1.12) + halfThickness;
        float intersectionDiscriminant = visibleShellRadius * visibleShellRadius
                - perpendicularDistanceSquared;
        if (intersectionDiscriminant < 0.0) {
            discard;
        }
        float intersectionOffset = sqrt(intersectionDiscriminant);
        float nearIntersection = centerAlongRay - intersectionOffset;
        float farIntersection = centerAlongRay + intersectionOffset;
        float shellDistance = nearIntersection > 0.0 ? nearIntersection : farIntersection;
        if (shellDistance <= 0.0 || (hasSceneGeometry && shellDistance > sceneDistance)) {
            discard;
        }
        projectionPosition = hasSceneGeometry ? scenePosition : rayDirection * shellDistance;

        float progress = waveRadius / maxRadius;
        float angularPhase = 0.38 * sin(angle * 2.0 + Time * 0.23)
                + 0.22 * cos(angle * 3.0 - Time * 0.17);
        float angularPattern = 0.60 * sin(angle * 2.0 - Time * 0.11)
                + 0.40 * cos(angle * 3.0 + Time * 0.13);
        float radialPattern = sin(6.2831853 * 1.5 * impactDistance / maxRadius
                + 0.35 * sin(angle * 2.0 + Time * 0.19) + Time * 0.25);
        float organicPattern = clamp(angularPattern * 0.55 + radialPattern * 0.45, -1.0, 1.0);
        float strengthVariation = mix(0.10, 1.50, organicPattern * 0.5 + 0.5);

        float phase = 6.2831853 * 4.0 * (impactDistance / maxRadius - progress) + angularPhase;
        float insideFade = smoothstep(0.0, max(WaveThickness, 0.0001), localWaveRadius - impactDistance);
        float interiorWaves = sin(phase) * insideFade * 0.85;
        float frontBand = 1.0 - smoothstep(0.0, halfThickness, abs(impactDistance - localWaveRadius));
        float waveShape = clamp((interiorWaves + frontBand * 0.55) * strengthVariation, -1.0, 1.0);

        displacement = screenDirection * MaxDisplacement * waveShape * WaveFade;
    }

    displacement = clampDisplacementToPixels(projectViewDisplacement(projectionPosition, displacement));

    fragColor = vec4(
            max(displacement.x, 0.0),
            max(-displacement.x, 0.0),
            max(displacement.y, 0.0),
            max(-displacement.y, 0.0)
    );
}
