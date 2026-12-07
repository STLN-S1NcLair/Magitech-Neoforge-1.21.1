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
uniform float WaveThickness;
uniform float MaxDisplacement;
uniform float WaveFade;
uniform float Time;

in vec2 texCoord0;

out vec4 fragColor;

vec3 reconstructViewPosition(vec2 uv, float depth) {
    vec4 clipPosition = vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 viewPosition = inverse(ProjMat) * clipPosition;
    return viewPosition.xyz / viewPosition.w;
}

void main() {
    float sceneDepth = texture(Sampler0, texCoord0).r;
    if (sceneDepth >= 0.999999) {
        discard;
    }

    vec3 scenePosition = reconstructViewPosition(texCoord0, sceneDepth);
    vec2 displacement = vec2(0.0);

    if (EffectType == 0) {
        float sceneDistance = length(scenePosition);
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
    } else {
        vec3 radial = scenePosition - WaveOrigin;
        float radialDistance = length(radial);
        float halfThickness = max(WaveThickness * 0.5, 0.0001);
        float shellDistance = abs(radialDistance - WaveRadius);
        float shell = 1.0 - smoothstep(halfThickness * 0.35, halfThickness, shellDistance);
        vec2 radialDirection = radial.xy;
        float radialLength = length(radialDirection);
        if (shell <= 0.0 || radialLength <= 0.0001) {
            discard;
        }
        displacement = radialDirection / radialLength * MaxDisplacement * shell * WaveFade;
    }

    fragColor = vec4(
            max(displacement.x, 0.0),
            max(-displacement.x, 0.0),
            max(displacement.y, 0.0),
            max(-displacement.y, 0.0)
    );
}
