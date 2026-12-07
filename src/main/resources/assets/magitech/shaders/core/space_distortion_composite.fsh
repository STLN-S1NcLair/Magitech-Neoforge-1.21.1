#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform mat4 ProjMat;

in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 sceneColor = texture(Sampler0, texCoord0);
    float sceneDepth = texture(Sampler2, texCoord0).r;
    if (sceneDepth >= 0.999999) {
        fragColor = sceneColor;
        return;
    }

    vec4 packedDisplacement = texture(Sampler1, texCoord0);
    vec2 displacement = vec2(
            packedDisplacement.r - packedDisplacement.g,
            packedDisplacement.b - packedDisplacement.a
    );
    if (dot(displacement, displacement) <= 1.0E-10) {
        fragColor = sceneColor;
        return;
    }

    vec4 clipPosition = vec4(texCoord0 * 2.0 - 1.0, sceneDepth * 2.0 - 1.0, 1.0);
    vec4 viewPosition = inverse(ProjMat) * clipPosition;
    viewPosition /= viewPosition.w;
    viewPosition.xy += displacement;

    vec4 warpedClipPosition = ProjMat * viewPosition;
    vec2 warpedUv = warpedClipPosition.xy / warpedClipPosition.w * 0.5 + 0.5;
    if (warpedUv.x < 0.0 || warpedUv.x > 1.0 || warpedUv.y < 0.0 || warpedUv.y > 1.0) {
        fragColor = sceneColor;
        return;
    }
    fragColor = texture(Sampler0, warpedUv);
}
