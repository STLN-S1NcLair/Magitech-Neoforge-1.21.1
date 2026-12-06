#version 150

uniform float GameTime;
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 PortalSize;
uniform float PortalNoiseSeed;
uniform vec2 ShapeOriginOffset;
uniform vec2 WorldGridPhase;
uniform vec4 ShapeUvTransform;
uniform vec4 RectangleMaskBounds;
uniform float ShapeDistanceRange;
uniform float ShapeInterpolation;
uniform int RectangleMaskCount;
uniform int RectangleMaskDataOffset;
uniform vec3 CameraLocal;
uniform vec3 PrimaryColor;
uniform vec3 EdgeNoiseDarkColor;
uniform vec3 EdgeNoiseDeeperColor;
uniform vec3 EdgeGradientColor0;
uniform vec3 EdgeGradientColor1;
uniform vec3 EdgeGradientColor2;
uniform vec3 EdgeGradientColor3;
uniform vec3 EdgeGradientColor4;
uniform vec3 EdgeGradientColor5;
uniform vec3 EdgeGradientColor6;
uniform vec3 EdgeGradientColor7;
uniform vec3 EdgeGradientColor8;
uniform vec3 CloudColor0;
uniform vec3 CloudColor1;
uniform vec3 CloudColor2;
uniform vec3 CloudColor3;
uniform vec3 CloudColor4;
uniform vec3 CloudColor5;
uniform vec3 CloudColor6;
uniform float CloudScale;
uniform float CloudPixelSize;
uniform float CloudContrast;
uniform float FlowSpeed;
uniform float MarbleStrength;
uniform float MarbleScale;
uniform float StarSize;
uniform float StarDensity;
uniform float StarFlowSpeed;
uniform float DistortionStrength;
uniform float VortexStrength;
uniform float ViewAngleDistortion;
uniform float ParallaxStrength;
uniform float Opacity;
uniform float GlowWidth;
uniform float GlowStrength;
uniform float EdgeTintWidth;
uniform float EdgeTintStrength;
uniform float PixelSize;
uniform float PixelBrightness;
uniform float EdgeFlowSpeed;
uniform float EdgeFlameScale;
uniform float EdgeFlameStrength;
uniform float EdgeNoiseGammaDistancePixels;
uniform float EdgeNoiseGammaStrength;
uniform float EdgeNoiseBlackThreshold;
uniform float EdgeNoiseThirdColorThreshold;
uniform float EdgeNoisePrimaryThreshold;
uniform float EdgeNoiseColorTransitionWidth;

const float VIEW_DISTORTION_FREQUENCY = 1.5;
const float STAR_DISTORTION_RATE = 0.025;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

float hash21(vec2 point) {
    return fract(sin(dot(point, vec2(127.1, 311.7))) * 43758.5453123);
}

float valueNoise(vec2 point) {
    vec2 cell = floor(point);
    vec2 blend = fract(point);
    blend = blend * blend * (3.0 - 2.0 * blend);
    float lower = mix(hash21(cell), hash21(cell + vec2(1.0, 0.0)), blend.x);
    float upper = mix(hash21(cell + vec2(0.0, 1.0)), hash21(cell + vec2(1.0, 1.0)), blend.x);
    return mix(lower, upper, blend.y);
}

float fbm(vec2 point) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int octave = 0; octave < 4; octave++) {
        value += valueNoise(point) * amplitude;
        point = point * 2.03 + vec2(17.1, 9.2);
        amplitude *= 0.5;
    }
    return value;
}

float broadCloudNoise(vec2 point) {
    float broad = valueNoise(point);
    float medium = valueNoise(point * 2.03 + vec2(17.1, 9.2));
    float detail = valueNoise(point * 4.12 + vec2(51.8, 27.8));
    return broad * 0.62 + medium * 0.26 + detail * 0.12;
}

vec2 pixelizeLayerPosition(vec2 layerPosition, float requestedPixelSize) {
    float pixelSize = max(requestedPixelSize, 0.001);
    return (floor(layerPosition / pixelSize) + 0.5) * pixelSize;
}

vec2 pixelizeLayerPosition(vec2 layerPosition) {
    return pixelizeLayerPosition(layerPosition, CloudPixelSize);
}

vec2 virtualLayerPosition(vec2 portalPosition, float depth, float shorterSide) {
    float safeDepth = max(abs(CameraLocal.z), max(shorterSide * 0.018, 0.035));
    vec2 rayOffset = (portalPosition - CameraLocal.xy) * (depth / safeDepth);
    return portalPosition + rayOffset;
}

vec2 curlNoise(vec2 point, float time, float seed, float frequency, float timeScale) {
    vec2 potentialPoint = point * frequency + vec2(time * timeScale * 0.11, -time * timeScale * 0.08) + seed * 1.37;
    float delta = 0.16;
    float left = valueNoise(potentialPoint - vec2(delta, 0.0));
    float right = valueNoise(potentialPoint + vec2(delta, 0.0));
    float down = valueNoise(potentialPoint - vec2(0.0, delta));
    float up = valueNoise(potentialPoint + vec2(0.0, delta));
    vec2 curl = vec2(up - down, left - right);
    return curl / max(length(curl), 0.12);
}

vec3 viewCoordinateNoiseOffset(float pixelStep, float shorterSide, float time, float cameraMotionScale) {
    if (ViewAngleDistortion <= 0.0) {
        return vec3(0.0);
    }

    vec3 tickOffset = vec3(time, -time * 0.73, time * 0.41) * 0.01;
    vec3 animatedCameraLocal = CameraLocal * cameraMotionScale + tickOffset;
    float layerNoiseScale = max(pixelStep, 0.001) / max(CloudPixelSize, 0.001);
    float coordinateGain = ViewAngleDistortion * layerNoiseScale / max(shorterSide, 1.0);
    return animatedCameraLocal * coordinateGain;
}

vec2 distortedCloudPoint(
        vec2 point,
        float pixelStep,
        float shorterSide,
        float time,
        float seed,
        float cameraMotionScale
) {
    vec2 flow = vec2(time * 0.73, -time * 0.51);
    vec3 cameraCoordinateOffset = viewCoordinateNoiseOffset(pixelStep, shorterSide, time, cameraMotionScale);
    float cameraDepthPhase = cameraCoordinateOffset.z;
    float marbleFrequency = max(MarbleScale * 5.8, 0.05);
    float broadWarpFrequency = marbleFrequency * 0.42 * VIEW_DISTORTION_FREQUENCY;
    vec2 firstWarpPoint = point * broadWarpFrequency
            + vec2(flow.x * 0.12, flow.y * 0.09)
            + seed + cameraDepthPhase * VIEW_DISTORTION_FREQUENCY;
    float firstWarpX = valueNoise(firstWarpPoint);
    float firstWarpY = valueNoise(vec2(firstWarpPoint.y, -firstWarpPoint.x) + seed * 2.17 - flow.yx * 0.11);
    vec2 warped = point + (vec2(firstWarpX, firstWarpY) - 0.5)
            * (DistortionStrength * 2.4 + MarbleStrength * 4.0);

    vec2 secondWarpPoint = vec2(
            warped.x * 0.74 - warped.y * 0.19,
            warped.x * 0.19 + warped.y * 0.74
    ) * (broadWarpFrequency * 1.65);
    float secondWarpX = valueNoise(
            secondWarpPoint - flow * 0.07 + seed * 3.71 + cameraDepthPhase * VIEW_DISTORTION_FREQUENCY
    );
    float secondWarpY = valueNoise(vec2(secondWarpPoint.y, -secondWarpPoint.x) + flow.yx * 0.08 + seed * 4.93);
    warped += (vec2(secondWarpX, secondWarpY) - 0.5) * MarbleStrength * 8.0;

    vec2 broadCurl = curlNoise(warped, time, seed, 0.16, 1.0);
    vec2 crossCurl = curlNoise(vec2(warped.y, -warped.x), time, seed + 23.7, 0.28, 0.72);
    warped += (broadCurl * 0.68 + crossCurl * 0.32)
            * VortexStrength * DistortionStrength * 0.85;

    float mediumCurlFrequency = (0.28 + MarbleScale * 2.0) * VIEW_DISTORTION_FREQUENCY;
    vec2 mediumCurlPoint = vec2(
            warped.x * 0.8 + warped.y * 0.6,
            -warped.x * 0.6 + warped.y * 0.8
    );
    vec2 mediumCurl = curlNoise(mediumCurlPoint, time, seed + 47.3, mediumCurlFrequency, 1.28);
    warped += mediumCurl * VortexStrength * DistortionStrength * 0.22;

    float fineCurlFrequency = mediumCurlFrequency * 5.0;
    vec2 fineCurlPoint = vec2(
            warped.x * 0.6 + warped.y * 0.8,
            -warped.x * 0.8 + warped.y * 0.6
    );
    vec2 fineCurl = curlNoise(fineCurlPoint, time, seed + 71.9, fineCurlFrequency, 1.55);
    warped += fineCurl * VortexStrength * DistortionStrength * 0.12;

    return warped + flow * 0.74 + cameraCoordinateOffset.xy;
}

float cloudLayer(
        vec2 point,
        float pixelStep,
        float shorterSide,
        float time,
        float seed
) {
    float marbleFrequency = max(MarbleScale * 5.8, 0.05);
    vec2 flow = vec2(time * 0.73, -time * 0.51);
    vec2 cloudPoint = distortedCloudPoint(point, pixelStep, shorterSide, time, seed, 1.0);
    float clouds = fbm(cloudPoint);
    float cloudDetail = valueNoise(cloudPoint * (marbleFrequency * 4.2) + flow.yx * 0.16 + seed * 5.13);
    float detailRegion = smoothstep(0.24, 0.70, clouds) * (1.0 - smoothstep(0.86, 0.98, clouds));
    clouds += (cloudDetail - 0.5) * 0.08 * detailRegion;
    return clamp(clouds, 0.0, 1.0);
}

float shapeSignedDistance(vec2 localPosition) {
    vec2 commonOriginPosition = localPosition + ShapeOriginOffset;
    vec2 shapeUv = commonOriginPosition * ShapeUvTransform.xy + ShapeUvTransform.zw;
    vec4 packedDistance = texture(Sampler0, shapeUv);
    float currentDistance = packedDistance.r * 255.0 * 256.0 + packedDistance.g * 255.0;
    float previousDistance = packedDistance.b * 255.0 * 256.0 + packedDistance.a * 255.0;
    float encodedDistance = mix(previousDistance, currentDistance, clamp(ShapeInterpolation, 0.0, 1.0));
    float normalizedDistance = encodedDistance / 65535.0;
    return (normalizedDistance * 2.0 - 1.0) * ShapeDistanceRange;
}

float decodeRectangleCoordinate(float highByte, float lowByte) {
    return (highByte * 255.0 * 256.0 + lowByte * 255.0) / 65535.0;
}

bool rectangleMaskContains(vec2 localPosition) {
    if (RectangleMaskCount < 0) {
        return shapeSignedDistance(localPosition) <= 0.0;
    }

    vec2 position = localPosition + ShapeOriginOffset;
    if (position.x < RectangleMaskBounds.x || position.y < RectangleMaskBounds.y
            || position.x > RectangleMaskBounds.z || position.y > RectangleMaskBounds.w) {
        return false;
    }

    ivec2 dataTextureSize = textureSize(Sampler1, 0);
    int rectangleIndex = 0;
    int minDataIndex = 0;
    int maxDataIndex = 0;
    ivec2 minDataCoordinate = ivec2(0);
    ivec2 maxDataCoordinate = ivec2(0);
    vec4 minData = vec4(0.0);
    vec4 maxData = vec4(0.0);
    vec2 rectangleMin = vec2(0.0);
    vec2 rectangleMax = vec2(0.0);
    while (rectangleIndex < RectangleMaskCount) {
        minDataIndex = rectangleIndex * 2;
        maxDataIndex = minDataIndex + 1;
        minDataCoordinate = ivec2(
                minDataIndex % dataTextureSize.x,
                RectangleMaskDataOffset + minDataIndex / dataTextureSize.x
        );
        maxDataCoordinate = ivec2(
                maxDataIndex % dataTextureSize.x,
                RectangleMaskDataOffset + maxDataIndex / dataTextureSize.x
        );
        minData = texelFetch(Sampler1, minDataCoordinate, 0);
        maxData = texelFetch(Sampler1, maxDataCoordinate, 0);
        rectangleMin = mix(
                RectangleMaskBounds.xy,
                RectangleMaskBounds.zw,
                vec2(
                        decodeRectangleCoordinate(minData.r, minData.g),
                        decodeRectangleCoordinate(minData.b, minData.a)
                )
        );
        rectangleMax = mix(
                RectangleMaskBounds.xy,
                RectangleMaskBounds.zw,
                vec2(
                        decodeRectangleCoordinate(maxData.r, maxData.g),
                        decodeRectangleCoordinate(maxData.b, maxData.a)
                )
        );
        if (position.x >= rectangleMin.x && position.y >= rectangleMin.y
                && position.x <= rectangleMax.x && position.y <= rectangleMax.y) {
            return true;
        }
        rectangleIndex = rectangleIndex + 1;
    }
    return false;
}

vec2 shapeDistanceGradient(vec2 position) {
    float normalStep = max(min(PixelSize * 0.25, min(PortalSize.x, PortalSize.y) * 0.01), 0.001);
    return vec2(
            shapeSignedDistance(position + vec2(normalStep, 0.0))
                    - shapeSignedDistance(position - vec2(normalStep, 0.0)),
            shapeSignedDistance(position + vec2(0.0, normalStep))
                    - shapeSignedDistance(position - vec2(0.0, normalStep))
    );
}

vec2 shapeOutwardNormal(vec2 position) {
    vec2 distanceGradient = shapeDistanceGradient(position);
    float gradientLength = length(distanceGradient);
    if (gradientLength > 0.0001) {
        return distanceGradient / gradientLength;
    }

    vec2 halfSize = PortalSize * 0.5;
    vec2 edgeDistance = halfSize - abs(position);
    return edgeDistance.x < edgeDistance.y
            ? vec2(sign(position.x), 0.0)
            : vec2(0.0, sign(position.y));
}
float contrastNoise(float value) {
    float contrast = 1.0 + CloudContrast * 2.0;
    return clamp((value - 0.47) * contrast + 0.5, 0.0, 1.0);
}

vec3 cloudPaletteColor(int index) {
    if (index == 0) return CloudColor0;
    if (index == 1) return CloudColor1;
    if (index == 2) return CloudColor2;
    if (index == 3) return CloudColor3;
    if (index == 4) return CloudColor4;
    if (index == 5) return CloudColor5;
    return CloudColor6;
}

vec3 edgeGradientStop(int index) {
    if (index == 0) return EdgeGradientColor0;
    if (index == 1) return EdgeGradientColor1;
    if (index == 2) return EdgeGradientColor2;
    if (index == 3) return EdgeGradientColor3;
    if (index == 4) return EdgeGradientColor4;
    if (index == 5) return EdgeGradientColor5;
    if (index == 6) return EdgeGradientColor6;
    if (index == 7) return EdgeGradientColor7;
    return EdgeGradientColor8;
}

vec3 edgeGradientColor(float primaryAmount) {
    float palettePosition = clamp(primaryAmount, 0.0, 1.0) * 8.0;
    int lowerIndex = min(int(floor(palettePosition)), 7);
    float blend = clamp(palettePosition - float(lowerIndex), 0.0, 1.0);
    return mix(edgeGradientStop(lowerIndex), edgeGradientStop(lowerIndex + 1), blend);
}

float portalPixelSize() {
    return max(PixelSize, 0.001);
}

vec2 portalPixelCellCoordinates(vec2 localPosition) {
    return (localPosition + WorldGridPhase) / portalPixelSize();
}

vec2 portalPixelCellCenter(vec2 cell) {
    return (cell + 0.5) * portalPixelSize() - WorldGridPhase;
}

float edgeCloudAxisDensity(float inwardDistance, float tangentPosition, float time, float seed) {
    float shorterSide = max(min(PortalSize.x, PortalSize.y), 0.001);
    vec2 axisPoint = vec2(inwardDistance, tangentPosition) * (EdgeFlameScale / shorterSide);
    vec2 broadPoint = axisPoint * vec2(0.14, 0.66);
    vec2 mediumPoint = axisPoint * vec2(0.29, 1.22) + vec2(seed * 0.31, -seed * 0.17);
    vec2 broadCurl = curlNoise(broadPoint, time, seed, 0.62, 0.72);
    vec2 mediumCurl = curlNoise(mediumPoint, time, seed + 23.7, 0.95, 1.18);

    float inwardSpeed = 0.72 + broadCurl.x * 0.20 + mediumCurl.x * 0.08;
    float normalWarp = (broadCurl.x * 0.60 + mediumCurl.x * 0.34) * EdgeFlameStrength;
    float tangentWarp = (broadCurl.y * 0.12 + mediumCurl.y * 0.07) * EdgeFlameStrength;
    vec2 flowedPoint = axisPoint + vec2(
            -inwardSpeed * time * 0.55 + normalWarp,
            -time * 0.38 + tangentWarp
    );

    float broadCloud = fbm(flowedPoint * vec2(0.16, 0.64) + vec2(seed, -seed * 0.73));
    float mediumCloud = fbm(
            flowedPoint * vec2(0.35, 1.40)
                    + broadCurl * 0.18
                    + vec2(-seed * 1.31, seed * 0.47)
    );
    float fineCloud = valueNoise(
            flowedPoint * vec2(0.625, 2.50)
                    + mediumCurl * 0.12
                    + vec2(seed * 1.73, seed * 1.09)
    );
    float detail = valueNoise(
            flowedPoint * vec2(1.05, 4.20)
                    + mediumCurl * 0.07
                    + vec2(-seed * 2.17, -seed * 0.53)
    );

    return clamp(
            broadCloud * 0.56
                    + mediumCloud * 0.29
                    + fineCloud * 0.11
                    + detail * 0.04,
            0.0,
            1.0
    );
}

float edgeCloudDensity(
        vec2 cellCenter,
        float time,
        out float sampleSignedDistance
) {
    float cellSignedDistance = shapeSignedDistance(cellCenter);
    sampleSignedDistance = cellSignedDistance;
    float inwardDistance = max(-sampleSignedDistance, 0.0);
    vec2 outwardNormal = shapeOutwardNormal(cellCenter);
    vec2 tangent = vec2(-outwardNormal.y, outwardNormal.x);
    vec2 cameraMotion = CameraLocal.xy * 0.005;
    inwardDistance = max(inwardDistance + dot(cameraMotion, outwardNormal), 0.0);
    float tangentPosition = dot(cellCenter, tangent) + dot(cameraMotion, tangent);
    vec2 commonOriginPosition = cellCenter + ShapeOriginOffset;
    float spatialSeed = 37.9 + PortalNoiseSeed * 0.013
            + dot(commonOriginPosition, vec2(0.137, 0.271));
    return edgeCloudAxisDensity(inwardDistance, tangentPosition, time, spatialSeed);
}

float edgeNoiseGammaAdjustedDensity(float density, float signedDistance, vec2 cellSize) {
    float inwardDistance = max(-signedDistance, 0.0);
    float edgeDepthPixels = inwardDistance / max(min(cellSize.x, cellSize.y), 0.001);
    float gammaExponent = 1.0 + EdgeNoiseGammaStrength
            * edgeDepthPixels / max(EdgeNoiseGammaDistancePixels, 0.001);
    return pow(clamp(density, 0.0, 1.0), gammaExponent);
}

vec3 edgeNoiseThresholdColor(float adjustedDensity) {
    if (EdgeNoiseColorTransitionWidth <= 0.0) {
        if (adjustedDensity < EdgeNoiseBlackThreshold) return vec3(0.0);
        if (adjustedDensity < EdgeNoiseThirdColorThreshold) return EdgeNoiseDeeperColor;
        if (adjustedDensity < EdgeNoisePrimaryThreshold) return EdgeNoiseDarkColor;
        return PrimaryColor;
    }

    float closestBandGap = min(
            EdgeNoiseThirdColorThreshold - EdgeNoiseBlackThreshold,
            EdgeNoisePrimaryThreshold - EdgeNoiseThirdColorThreshold
    );
    float transitionWidth = min(EdgeNoiseColorTransitionWidth, max(closestBandGap * 0.8, 0.001));
    float halfTransition = transitionWidth * 0.5;
    float blackToThird = smoothstep(
            EdgeNoiseBlackThreshold - halfTransition,
            EdgeNoiseBlackThreshold + halfTransition,
            adjustedDensity
    );
    float thirdToDark = smoothstep(
            EdgeNoiseThirdColorThreshold - halfTransition,
            EdgeNoiseThirdColorThreshold + halfTransition,
            adjustedDensity
    );
    float darkToPrimary = smoothstep(
            EdgeNoisePrimaryThreshold - halfTransition,
            EdgeNoisePrimaryThreshold + halfTransition,
            adjustedDensity
    );
    vec3 color = mix(vec3(0.0), EdgeNoiseDeeperColor, blackToThird);
    color = mix(color, EdgeNoiseDarkColor, thirdToDark);
    return mix(color, PrimaryColor, darkToPrimary);
}

void renderDeepCloud(vec2 localPosition) {
    if (!rectangleMaskContains(localPosition)) {
        discard;
    }

    float shorterSide = min(PortalSize.x, PortalSize.y);
    float time = GameTime * FlowSpeed * 420.0;
    float deepDepth = ParallaxStrength * 4.0;
    vec2 deepLayerPosition = pixelizeLayerPosition(
            virtualLayerPosition(localPosition, deepDepth, shorterSide)
    );
    vec2 deepCloudPoint = deepLayerPosition * CloudScale * 0.62
            + vec2(time * 0.22, -time * 0.16)
            + PortalNoiseSeed * vec2(0.013, -0.017);
    float deepCloudDensity = broadCloudNoise(deepCloudPoint);
    float deepCloudCoverage = smoothstep(0.43, 0.65, deepCloudDensity) * 0.58;
    vec3 deepCloudColor = deepCloudDensity >= 0.72
            ? CloudColor2 * 0.68
            : CloudColor1 * 0.48;
    fragColor = vec4(deepCloudColor, deepCloudCoverage * Opacity * vertexColor.a);
}

vec3 portalInnerEdgeContribution(vec2 localPosition) {
    if (!rectangleMaskContains(localPosition)) {
        return vec3(0.0);
    }

    float signedDistance = -abs(shapeSignedDistance(localPosition));
    float fragmentInwardDistance = max(-signedDistance, 0.0);
    float edgeTint = 0.0;
    if (EdgeTintWidth > 0.0001) {
        edgeTint = 1.0 - smoothstep(0.0, EdgeTintWidth, fragmentInwardDistance);
    }

    float pixelSize = portalPixelSize();
    vec2 cellSize = vec2(pixelSize);
    vec2 pixelPosition = portalPixelCellCoordinates(localPosition);
    vec2 cell = floor(pixelPosition);
    vec2 cellCenter = portalPixelCellCenter(cell);
    float edgeTime = GameTime * EdgeFlowSpeed * 840.0;
    float sampleSignedDistance;
    float cloudDensity = edgeCloudDensity(cellCenter, edgeTime, sampleSignedDistance);
    float adjustedDensity = edgeNoiseGammaAdjustedDensity(cloudDensity, sampleSignedDistance, cellSize);
    vec3 dotColor = edgeNoiseThresholdColor(adjustedDensity);

    float edgeGradientRange = max(max(EdgeTintWidth, GlowWidth), 0.0001);
    float edgePrimaryAmount = 1.0 - smoothstep(0.0, edgeGradientRange, abs(signedDistance));
    float baseContribution = clamp(edgeTint * EdgeTintStrength, 0.0, 1.0) * vertexColor.a;
    float dotContribution = PixelBrightness * vertexColor.a;
    vec3 edgeColor = edgeGradientColor(edgePrimaryAmount);
    return edgeColor * baseContribution + dotColor * dotContribution;
}

void renderClouds(vec2 localPosition) {
    if (!rectangleMaskContains(localPosition)) {
        discard;
    }

    float shorterSide = min(PortalSize.x, PortalSize.y);
    float time = GameTime * FlowSpeed * 420.0;
    float brightDepth = ParallaxStrength * 3.0;
    vec2 brightLayerPosition = pixelizeLayerPosition(virtualLayerPosition(localPosition, brightDepth, shorterSide));
    vec2 brightPosition = brightLayerPosition * CloudScale * 0.90;
    float brightDensity = cloudLayer(
            brightPosition,
            max(CloudPixelSize, 0.001) * CloudScale * 0.90,
            shorterSide,
            time * 0.91,
            83.71 + PortalNoiseSeed * 0.013
    );

    float compositeField = contrastNoise(brightDensity);
    vec3 color = vec3(0.0);
    if (compositeField >= 0.90) {
        color = cloudPaletteColor(6);
    } else if (compositeField >= 0.75) {
        color = cloudPaletteColor(5);
    } else if (compositeField >= 0.60) {
        color = cloudPaletteColor(4);
    } else if (compositeField >= 0.48) {
        float darkBand = (compositeField - 0.48) / 0.12;
        int paletteIndex = 1 + int(floor(clamp(darkBand, 0.0, 0.999999) * 3.0));
        color = cloudPaletteColor(paletteIndex);
    } else if (compositeField >= 0.33) {
        color = cloudPaletteColor(0);
    }
    color *= Opacity;

    float starDepth = ParallaxStrength * 1.0;
    float starCellSize = StarSize * 5.0;
    float starTime = time * StarFlowSpeed * STAR_DISTORTION_RATE;
    vec2 starFlow = vec2(starTime * 0.12, -starTime * 0.085);
    vec2 starLayerPosition = pixelizeLayerPosition(
            virtualLayerPosition(localPosition, starDepth, shorterSide) + starFlow,
            CloudPixelSize
    );
    float cloudCoordinateScale = CloudScale * 0.90;
    float starPixelStep = max(CloudPixelSize, 0.001) * cloudCoordinateScale;
    vec2 starDistortedPoint = distortedCloudPoint(
            starLayerPosition * cloudCoordinateScale,
            starPixelStep,
            shorterSide,
            time * 0.91 * STAR_DISTORTION_RATE,
            83.71 + PortalNoiseSeed * 0.013,
            STAR_DISTORTION_RATE
    );
    vec2 starCloudPoint = starDistortedPoint;
    vec2 starCoordinates = starCloudPoint / max(starCellSize * cloudCoordinateScale, 0.001);
    vec2 starCell = floor(starCoordinates);
    vec2 starLocal = fract(starCoordinates);
    vec2 starSeedOffset = PortalNoiseSeed * vec2(0.013, -0.017);
    float starRoll = hash21(starCell + vec2(11.3, 7.9) + starSeedOffset);
    vec2 starJitter = vec2(
            hash21(starCell + vec2(31.7, 13.1) + starSeedOffset),
            hash21(starCell + vec2(5.2, 47.3) + starSeedOffset)
    ) * 0.42 + 0.29;
    float starRadius = StarSize * 0.72 / starCellSize;
    float starShape = 1.0 - smoothstep(starRadius * 0.35, starRadius, length(starLocal - starJitter));
    float stars = step(1.0 - StarDensity, starRoll) * starShape;
    vec3 starColor = PrimaryColor;
    color += starColor * stars * Opacity;

    color += portalInnerEdgeContribution(localPosition);
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}

void renderOuterGlow(vec2 localPosition) {
    if (rectangleMaskContains(localPosition)) {
        discard;
    }

    float signedDistance = abs(shapeSignedDistance(localPosition));
    if (signedDistance > GlowWidth) {
        discard;
    }

    float glow = GlowWidth > 0.0001
            ? exp(-signedDistance / max(GlowWidth * 0.34, 0.001))
            : 0.0;
    float edgeGradientRange = max(max(EdgeTintWidth, GlowWidth), 0.0001);
    float edgePrimaryAmount = 1.0 - smoothstep(0.0, edgeGradientRange, signedDistance);
    float baseContribution = clamp(glow * GlowStrength, 0.0, 1.0) * vertexColor.a;
    vec3 edgeColor = edgeGradientColor(edgePrimaryAmount);
    fragColor = vec4(edgeColor * baseContribution, 0.0);
}

void main() {
    vec2 localPosition = (texCoord0 - 0.5) * PortalSize;
    int passMode = int(floor(vertexColor.r * 3.0 + 0.5));
    if (passMode == 0) {
        renderClouds(localPosition);
    } else if (passMode == 1) {
        renderOuterGlow(localPosition);
    } else {
        renderDeepCloud(localPosition);
    }
}
