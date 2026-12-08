#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

in vec2 texCoord0;

out vec4 fragColor;

const float MAX_DISPLACEMENT_PIXELS = 32.0;

void main() {
    vec4 sceneColor = texture(Sampler0, texCoord0);
    vec4 packedDisplacement = texture(Sampler1, texCoord0);
    vec2 displacement = vec2(
            packedDisplacement.r - packedDisplacement.g,
            packedDisplacement.b - packedDisplacement.a
    );
    if (dot(displacement, displacement) <= 1.0E-10) {
        fragColor = sceneColor;
        return;
    }

    vec2 viewportSize = vec2(textureSize(Sampler0, 0));
    vec2 pixelDisplacement = displacement * viewportSize;
    float pixelDistance = length(pixelDisplacement);
    if (pixelDistance > MAX_DISPLACEMENT_PIXELS) {
        pixelDisplacement *= MAX_DISPLACEMENT_PIXELS / pixelDistance;
    }

    vec2 warpedUv = texCoord0 + pixelDisplacement / viewportSize;
    if (warpedUv.x < 0.0 || warpedUv.x > 1.0 || warpedUv.y < 0.0 || warpedUv.y > 1.0) {
        fragColor = sceneColor;
        return;
    }
    fragColor = texture(Sampler0, warpedUv);
}
