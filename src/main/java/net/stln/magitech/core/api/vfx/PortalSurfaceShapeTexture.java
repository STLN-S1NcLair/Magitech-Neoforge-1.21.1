package net.stln.magitech.core.api.vfx;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.stln.magitech.Magitech;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

final class PortalSurfaceShapeTexture {
    static final ResourceLocation TEXTURE_ID = Magitech.id("textures/vfx/portal_shape_sdf.png");
    static final ResourceLocation ATLAS_TEXTURE_ID = Magitech.id("textures/vfx/portal_shape_sdf_atlas.png");
    private static final int TEXTURE_SIZE = 1024;
    private static final int MIN_RESOLUTION = 16;
    private static final int MAX_RESOLUTION = TEXTURE_SIZE;
    private static final Comparator<Interval> INTERVAL_ORDER = Comparator.comparingDouble(Interval::min);

    private static DynamicTexture texture;
    private static DynamicTexture atlasTexture;
    private static int atlasWidth;
    private static int atlasHeight;
    private static int atlasColumns;
    private static int atlasRows;
    private static int atlasTileWidth;
    private static int atlasTileHeight;
    private static int atlasVersion;
    private static final Map<Integer, AtlasSlot> atlasSlots = new HashMap<>();
    private static PortalSurfaceShape cachedShape;
    private static PortalSurfaceShape cachedPreviousShape;
    private static float cachedGlowWidth = Float.NaN;
    private static float cachedPixelSize = Float.NaN;
    private static float cachedPadding;
    private static int cachedWidth;
    private static int cachedHeight;
    private static float cachedMinX;
    private static float cachedMinY;
    private static float cachedMaxX;
    private static float cachedMaxY;
    private static float cachedDistanceRange;
    private static int[] cachedDistanceValues;
    private static int[] workingDistanceValues;

    private PortalSurfaceShapeTexture() {
    }

    static void register() {
        RenderSystem.assertOnRenderThreadOrInit();
        DynamicTexture newTexture = new DynamicTexture(TEXTURE_SIZE, TEXTURE_SIZE, false);
        newTexture.setFilter(true, false);
        Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, newTexture);
        texture = newTexture;
        atlasSlots.clear();
        atlasTexture = null;
        atlasWidth = 0;
        atlasHeight = 0;
        atlasColumns = 0;
        atlasRows = 0;
        atlasTileWidth = 0;
        atlasTileHeight = 0;
        ensureAtlasDimensions(1, MIN_RESOLUTION, MIN_RESOLUTION);
        cachedShape = null;
        cachedPreviousShape = null;
        cachedGlowWidth = Float.NaN;
        cachedPixelSize = Float.NaN;
        cachedDistanceValues = null;
        workingDistanceValues = null;
    }

    static void invalidateHistory() {
        cachedShape = null;
        cachedPreviousShape = null;
        cachedDistanceValues = null;
        workingDistanceValues = null;
        atlasSlots.clear();
    }

    static Mapping prepareAtlas(
            int slot,
            int slotCount,
            PortalSurfaceShape previousShape,
            PortalSurfaceShape shape,
            float glowWidth,
            float pixelSize
    ) {
        RenderSystem.assertOnRenderThread();
        if (slot < 0 || slotCount <= slot || previousShape == null || shape == null) {
            throw new IllegalArgumentException("Atlas slot and portal shapes must be valid");
        }
        if (!Float.isFinite(glowWidth) || glowWidth < 0.0F
                || !Float.isFinite(pixelSize) || pixelSize <= 0.0F) {
            throw new IllegalArgumentException("Glow width must be finite and non-negative; pixel size must be finite and positive");
        }
        if (Float.compare(previousShape.minX(), shape.minX()) != 0
                || Float.compare(previousShape.minY(), shape.minY()) != 0
                || Float.compare(previousShape.maxX(), shape.maxX()) != 0
                || Float.compare(previousShape.maxY(), shape.maxY()) != 0) {
            throw new IllegalArgumentException("Interpolated portal shapes must share the same render bounds");
        }

        float targetTexelSize = Math.max(pixelSize, 0.0025F);
        float padding = Math.max(glowWidth + targetTexelSize * 2.0F, targetTexelSize * 2.0F);
        float domainWidth = shape.maxX() - shape.minX() + padding * 2.0F;
        float domainHeight = shape.maxY() - shape.minY() + padding * 2.0F;
        int width = resolution(domainWidth, targetTexelSize);
        int height = resolution(domainHeight, targetTexelSize);
        float distanceRange = (float) Math.hypot(domainWidth, domainHeight);
        if (!Float.isFinite(domainWidth) || !Float.isFinite(domainHeight)
                || !Float.isFinite(distanceRange) || distanceRange <= 0.0F) {
            throw new IllegalArgumentException("Portal shape is too large for the signed distance atlas");
        }
        int strideX = width + 2;
        int strideY = height + 2;
        ensureAtlasDimensions(slotCount, strideX, strideY);

        AtlasSlot data = atlasSlots.computeIfAbsent(slot, ignored -> new AtlasSlot());
        boolean compatible = data.currentDistances != null
                && Float.compare(glowWidth, data.glowWidth) == 0
                && Float.compare(pixelSize, data.pixelSize) == 0
                && Float.compare(padding, data.padding) == 0
                && Float.compare(shape.minX(), data.minX) == 0
                && Float.compare(shape.minY(), data.minY) == 0
                && Float.compare(shape.maxX(), data.maxX) == 0
                && Float.compare(shape.maxY(), data.maxY) == 0
                && Float.compare(distanceRange, data.distanceRange) == 0
                && width == data.width
                && height == data.height;
        boolean pairChanged = !compatible
                || !shape.equals(data.currentShape)
                || !previousShape.equals(data.previousShape);
        if (pairChanged) {
            int texelCount = width * height;
            int[] currentDistances = compatible && shape.equals(data.currentShape)
                    ? data.currentDistances
                    : new int[texelCount];
            if (currentDistances != data.currentDistances) {
                fillDistanceValues(shape, padding, domainWidth, domainHeight,
                        width, height, distanceRange, currentDistances);
            }
            int[] previousDistances;
            if (previousShape.equals(shape)) {
                previousDistances = currentDistances;
            } else if (compatible && previousShape.equals(data.currentShape)) {
                previousDistances = data.currentDistances;
            } else {
                previousDistances = new int[texelCount];
                fillDistanceValues(previousShape, padding, domainWidth, domainHeight,
                        width, height, distanceRange, previousDistances);
            }
            data.previousDistances = previousDistances;
            data.currentDistances = currentDistances;
            data.previousShape = previousShape;
            data.currentShape = shape;
            data.glowWidth = glowWidth;
            data.pixelSize = pixelSize;
            data.padding = padding;
            data.width = width;
            data.height = height;
            data.minX = shape.minX();
            data.minY = shape.minY();
            data.maxX = shape.maxX();
            data.maxY = shape.maxY();
            data.distanceRange = distanceRange;
        }

        if (data.uploadedVersion != atlasVersion) {
            uploadAtlasSlot(slot, data);
            data.uploadedVersion = atlasVersion;
        } else if (pairChanged) {
            uploadAtlasSlot(slot, data);
        }

        int slotX = (slot % atlasColumns) * atlasTileWidth;
        int slotY = (slot / atlasColumns) * atlasTileHeight;
        float scaleX = width / domainWidth / atlasWidth;
        float scaleY = height / domainHeight / atlasHeight;
        float biasX = (slotX + 1.0F) / atlasWidth
                + (padding - shape.minX()) * width / domainWidth / atlasWidth;
        float biasY = (slotY + 1.0F) / atlasHeight
                + (padding - shape.minY()) * height / domainHeight / atlasHeight;
        return new Mapping(scaleX, scaleY, biasX, biasY, distanceRange, shape.centerX(), shape.centerY());
    }

    private static void ensureAtlasDimensions(int slotCount, int tileWidth, int tileHeight) {
        int requiredColumns = Math.max(8, (int) Math.ceil(Math.sqrt(slotCount)));
        int requiredRows = Math.max(8, (slotCount + requiredColumns - 1) / requiredColumns);
        int columns = atlasTexture == null || tileWidth != atlasTileWidth || tileHeight != atlasTileHeight
                ? requiredColumns : Math.max(atlasColumns, requiredColumns);
        int rows = atlasTexture == null || tileWidth != atlasTileWidth || tileHeight != atlasTileHeight
                ? requiredRows : Math.max(atlasRows, (slotCount + columns - 1) / columns);
        int width = columns * tileWidth;
        int height = rows * tileHeight;
        if (width > 4096 || height > 4096) {
            throw new IllegalArgumentException("Portal shape atlas exceeds the supported texture dimensions");
        }
        if (atlasTexture != null && width == atlasWidth && height == atlasHeight
                && columns == atlasColumns && tileWidth == atlasTileWidth && tileHeight == atlasTileHeight) {
            return;
        }
        if (atlasTexture != null) {
            Minecraft.getInstance().getTextureManager().release(ATLAS_TEXTURE_ID);
        }
        atlasTexture = new DynamicTexture(width, height, false);
        atlasTexture.setFilter(true, false);
        Minecraft.getInstance().getTextureManager().register(ATLAS_TEXTURE_ID, atlasTexture);
        atlasWidth = width;
        atlasHeight = height;
        atlasColumns = columns;
        atlasRows = rows;
        atlasTileWidth = tileWidth;
        atlasTileHeight = tileHeight;
        atlasVersion++;
    }

    private static void uploadAtlasSlot(int slot, AtlasSlot data) {
        NativeImage pixels = atlasTexture.getPixels();
        int slotX = (slot % atlasColumns) * atlasTileWidth;
        int slotY = (slot / atlasColumns) * atlasTileHeight;
        for (int y = 0; y < atlasTileHeight; y++) {
            for (int x = 0; x < atlasTileWidth; x++) {
                pixels.setPixelRGBA(slotX + x, slotY + y, 0);
            }
        }
        for (int y = 0; y < data.height; y++) {
            for (int x = 0; x < data.width; x++) {
                int index = y * data.width + x;
                int previousDistance = data.previousDistances[index];
                int currentDistance = data.currentDistances[index];
                pixels.setPixelRGBA(slotX + x + 1, slotY + y + 1,
                        abgr(previousDistance & 0xFF, previousDistance >>> 8 & 0xFF,
                                currentDistance & 0xFF, currentDistance >>> 8 & 0xFF));
            }
        }
        atlasTexture.bind();
        pixels.upload(0, slotX, slotY, slotX, slotY,
                atlasTileWidth, atlasTileHeight, false, false, false, false);
    }

    static Mapping prepare(PortalSurfaceShape shape, float glowWidth, float pixelSize) {
        RenderSystem.assertOnRenderThread();
        if (shape == null) {
            throw new IllegalArgumentException("Portal shape must not be null");
        }
        if (!Float.isFinite(glowWidth) || glowWidth < 0.0F
                || !Float.isFinite(pixelSize) || pixelSize <= 0.0F) {
            throw new IllegalArgumentException("Glow width must be finite and non-negative; pixel size must be finite and positive");
        }
        if (texture == null) {
            register();
        }

        float targetTexelSize = Math.max(pixelSize, 0.0025F);
        float padding = Math.max(glowWidth + targetTexelSize * 2.0F, targetTexelSize * 2.0F);
        float domainWidth = shape.maxX() - shape.minX() + padding * 2.0F;
        float domainHeight = shape.maxY() - shape.minY() + padding * 2.0F;
        if (!Float.isFinite(domainWidth) || !Float.isFinite(domainHeight)) {
            throw new IllegalArgumentException("Portal shape is too large for the signed distance texture");
        }
        int width = resolution(domainWidth, targetTexelSize);
        int height = resolution(domainHeight, targetTexelSize);
        float distanceRange = (float) Math.hypot(domainWidth, domainHeight);
        if (!Float.isFinite(distanceRange) || distanceRange <= 0.0F) {
            throw new IllegalArgumentException("Portal shape distance range must be finite and positive");
        }

        if (!shape.equals(cachedShape)
                || Float.compare(glowWidth, cachedGlowWidth) != 0
                || Float.compare(pixelSize, cachedPixelSize) != 0
                || width != cachedWidth
                || height != cachedHeight) {
            PortalSurfaceShape previousShape = cachedShape;
            boolean compatibleHistory = cachedDistanceValues != null
                    && Float.compare(glowWidth, cachedGlowWidth) == 0
                    && Float.compare(pixelSize, cachedPixelSize) == 0
                    && Float.compare(padding, cachedPadding) == 0
                    && Float.compare(shape.minX(), cachedMinX) == 0
                    && Float.compare(shape.minY(), cachedMinY) == 0
                    && Float.compare(shape.maxX(), cachedMaxX) == 0
                    && Float.compare(shape.maxY(), cachedMaxY) == 0
                    && Float.compare(distanceRange, cachedDistanceRange) == 0
                    && width == cachedWidth
                    && height == cachedHeight;
            upload(shape, padding, domainWidth, domainHeight, width, height, distanceRange, compatibleHistory);
            cachedPreviousShape = compatibleHistory && previousShape != null ? previousShape : shape;
            cachedShape = shape;
            cachedGlowWidth = glowWidth;
            cachedPixelSize = pixelSize;
            cachedPadding = padding;
            cachedWidth = width;
            cachedHeight = height;
            cachedMinX = shape.minX();
            cachedMinY = shape.minY();
            cachedMaxX = shape.maxX();
            cachedMaxY = shape.maxY();
            cachedDistanceRange = distanceRange;
        }

        float scaleX = width / domainWidth / TEXTURE_SIZE;
        float scaleY = height / domainHeight / TEXTURE_SIZE;
        float biasX = (cachedPadding - shape.minX()) / domainWidth * width / TEXTURE_SIZE;
        float biasY = (cachedPadding - shape.minY()) / domainHeight * height / TEXTURE_SIZE;
        return new Mapping(
                scaleX,
                scaleY,
                biasX,
                biasY,
                distanceRange,
                shape.centerX(),
                shape.centerY()
        );
    }

    static Mapping prepare(
            PortalSurfaceShape previousTickShape,
            PortalSurfaceShape shape,
            float glowWidth,
            float pixelSize
    ) {
        RenderSystem.assertOnRenderThread();
        if (previousTickShape == null || shape == null) {
            throw new IllegalArgumentException("Previous and current portal shapes must not be null");
        }
        if (!Float.isFinite(glowWidth) || glowWidth < 0.0F
                || !Float.isFinite(pixelSize) || pixelSize <= 0.0F) {
            throw new IllegalArgumentException("Glow width must be finite and non-negative; pixel size must be finite and positive");
        }
        if (Float.compare(previousTickShape.minX(), shape.minX()) != 0
                || Float.compare(previousTickShape.minY(), shape.minY()) != 0
                || Float.compare(previousTickShape.maxX(), shape.maxX()) != 0
                || Float.compare(previousTickShape.maxY(), shape.maxY()) != 0) {
            throw new IllegalArgumentException("Interpolated portal shapes must share the same render bounds");
        }
        if (texture == null) {
            register();
        }

        float targetTexelSize = Math.max(pixelSize, 0.0025F);
        float padding = Math.max(glowWidth + targetTexelSize * 2.0F, targetTexelSize * 2.0F);
        float domainWidth = shape.maxX() - shape.minX() + padding * 2.0F;
        float domainHeight = shape.maxY() - shape.minY() + padding * 2.0F;
        if (!Float.isFinite(domainWidth) || !Float.isFinite(domainHeight)) {
            throw new IllegalArgumentException("Portal shape is too large for the signed distance texture");
        }
        int width = resolution(domainWidth, targetTexelSize);
        int height = resolution(domainHeight, targetTexelSize);
        float distanceRange = (float) Math.hypot(domainWidth, domainHeight);
        if (!Float.isFinite(distanceRange) || distanceRange <= 0.0F) {
            throw new IllegalArgumentException("Portal shape distance range must be finite and positive");
        }

        boolean compatibleHistory = hasCompatibleHistory(
                glowWidth,
                pixelSize,
                padding,
                shape,
                distanceRange,
                width,
                height
        );
        boolean currentShapeCached = compatibleHistory && shape.equals(cachedShape);
        boolean pairCached = currentShapeCached && previousTickShape.equals(cachedPreviousShape);
        if (!pairCached) {
            uploadTickPair(
                    previousTickShape,
                    shape,
                    padding,
                    domainWidth,
                    domainHeight,
                    width,
                    height,
                    distanceRange,
                    compatibleHistory,
                    currentShapeCached
            );
            cachedPreviousShape = previousTickShape;
            cachedShape = shape;
            cachedGlowWidth = glowWidth;
            cachedPixelSize = pixelSize;
            cachedPadding = padding;
            cachedWidth = width;
            cachedHeight = height;
            cachedMinX = shape.minX();
            cachedMinY = shape.minY();
            cachedMaxX = shape.maxX();
            cachedMaxY = shape.maxY();
            cachedDistanceRange = distanceRange;
        }

        float scaleX = width / domainWidth / TEXTURE_SIZE;
        float scaleY = height / domainHeight / TEXTURE_SIZE;
        float biasX = (cachedPadding - shape.minX()) / domainWidth * width / TEXTURE_SIZE;
        float biasY = (cachedPadding - shape.minY()) / domainHeight * height / TEXTURE_SIZE;
        return new Mapping(
                scaleX,
                scaleY,
                biasX,
                biasY,
                distanceRange,
                shape.centerX(),
                shape.centerY()
        );
    }

    private static boolean hasCompatibleHistory(
            float glowWidth,
            float pixelSize,
            float padding,
            PortalSurfaceShape shape,
            float distanceRange,
            int width,
            int height
    ) {
        return cachedDistanceValues != null
                && Float.compare(glowWidth, cachedGlowWidth) == 0
                && Float.compare(pixelSize, cachedPixelSize) == 0
                && Float.compare(padding, cachedPadding) == 0
                && Float.compare(shape.minX(), cachedMinX) == 0
                && Float.compare(shape.minY(), cachedMinY) == 0
                && Float.compare(shape.maxX(), cachedMaxX) == 0
                && Float.compare(shape.maxY(), cachedMaxY) == 0
                && Float.compare(distanceRange, cachedDistanceRange) == 0
                && width == cachedWidth
                && height == cachedHeight;
    }

    private static void uploadTickPair(
            PortalSurfaceShape previousShape,
            PortalSurfaceShape shape,
            float padding,
            float domainWidth,
            float domainHeight,
            int width,
            int height,
            float distanceRange,
            boolean compatibleHistory,
            boolean currentShapeCached
    ) {
        int texelCount = width * height;
        int[] currentDistances = currentShapeCached
                ? cachedDistanceValues
                : acquireWorkingArray(texelCount);
        if (!currentShapeCached) {
            fillDistanceValues(
                    shape,
                    padding,
                    domainWidth,
                    domainHeight,
                    width,
                    height,
                    distanceRange,
                    currentDistances
            );
        }

        int[] previousDistances;
        if (previousShape.equals(shape)) {
            previousDistances = currentDistances;
        } else if (compatibleHistory && previousShape.equals(cachedShape)) {
            previousDistances = cachedDistanceValues;
        } else {
            previousDistances = new int[texelCount];
            fillDistanceValues(
                    previousShape,
                    padding,
                    domainWidth,
                    domainHeight,
                    width,
                    height,
                    distanceRange,
                    previousDistances
            );
        }

        NativeImage pixels = texture.getPixels();
        for (int index = 0; index < texelCount; index++) {
            int previousDistance = previousDistances[index];
            int currentDistance = currentDistances[index];
            pixels.setPixelRGBA(index % width, index / width,
                    abgr(previousDistance & 0xFF, previousDistance >>> 8 & 0xFF,
                            currentDistance & 0xFF, currentDistance >>> 8 & 0xFF));
        }
        texture.bind();
        pixels.upload(0, 0, 0, 0, 0, width, height, false, false, false, false);

        if (!currentShapeCached) {
            int[] previousCurrentDistances = cachedDistanceValues;
            cachedDistanceValues = currentDistances;
            workingDistanceValues = previousCurrentDistances != null && previousCurrentDistances.length == texelCount
                    ? previousCurrentDistances
                    : new int[texelCount];
        }
    }

    private static int[] acquireWorkingArray(int texelCount) {
        return workingDistanceValues != null && workingDistanceValues.length == texelCount
                ? workingDistanceValues
                : new int[texelCount];
    }

    private static void fillDistanceValues(
            PortalSurfaceShape shape,
            float padding,
            float domainWidth,
            float domainHeight,
            int width,
            int height,
            float distanceRange,
            int[] distances
    ) {
        double stepX = domainWidth / width;
        double stepY = domainHeight / height;
        double left = shape.minX() - padding;
        double bottom = shape.minY() - padding;
        UnionOutline outline = buildOutline(shape);
        for (int y = 0; y < height; y++) {
            double yPosition = bottom + (y + 0.5D) * stepY;
            int bandIndex = 0;
            for (int x = 0; x < width; x++) {
                double xPosition = left + (x + 0.5D) * stepX;
                while (bandIndex < outline.bands.size()
                        && xPosition >= outline.bands.get(bandIndex).maxX) {
                    bandIndex++;
                }
                List<Interval> intervals = bandIndex < outline.bands.size()
                        && xPosition >= outline.bands.get(bandIndex).minX
                        ? outline.bands.get(bandIndex).intervals
                        : List.of();
                distances[y * width + x] = encodeDistance(
                        outline,
                        intervals,
                        xPosition,
                        yPosition,
                        distanceRange
                );
            }
        }
    }

    private static int resolution(float worldSize, float targetTexelSize) {
        return Math.max(MIN_RESOLUTION, Math.min(MAX_RESOLUTION, (int) Math.ceil(worldSize / targetTexelSize)));
    }

    private static void upload(
            PortalSurfaceShape shape,
            float padding,
            float domainWidth,
            float domainHeight,
            int width,
            int height,
            float distanceRange,
            boolean compatibleHistory
    ) {
        NativeImage pixels = texture.getPixels();
        int texelCount = width * height;
        int[] currentDistances = workingDistanceValues;
        if (currentDistances == null || currentDistances.length != texelCount) {
            currentDistances = new int[texelCount];
        }
        double stepX = domainWidth / width;
        double stepY = domainHeight / height;
        double left = shape.minX() - padding;
        double bottom = shape.minY() - padding;
        UnionOutline outline = buildOutline(shape);

        for (int y = 0; y < height; y++) {
            double yPosition = bottom + (y + 0.5D) * stepY;
            int bandIndex = 0;
            for (int x = 0; x < width; x++) {
                double xPosition = left + (x + 0.5D) * stepX;
                while (bandIndex < outline.bands.size()
                        && xPosition >= outline.bands.get(bandIndex).maxX) {
                    bandIndex++;
                }
                List<Interval> intervals = bandIndex < outline.bands.size()
                        && xPosition >= outline.bands.get(bandIndex).minX
                        ? outline.bands.get(bandIndex).intervals
                        : List.of();
                int distance = encodeDistance(outline, intervals, xPosition, yPosition, distanceRange);
                int index = y * width + x;
                int previousDistance = compatibleHistory ? cachedDistanceValues[index] : distance;
                currentDistances[index] = distance;
                int highByte = distance >>> 8 & 0xFF;
                int lowByte = distance & 0xFF;
                int previousHighByte = previousDistance >>> 8 & 0xFF;
                int previousLowByte = previousDistance & 0xFF;
                pixels.setPixelRGBA(x, y,
                        abgr(previousLowByte, previousHighByte, lowByte, highByte));
            }
        }
        texture.bind();
        pixels.upload(0, 0, 0, 0, 0, width, height, false, false, false, false);
        int[] previousDistances = cachedDistanceValues;
        cachedDistanceValues = currentDistances;
        workingDistanceValues = previousDistances != null && previousDistances.length == texelCount
                ? previousDistances
                : new int[texelCount];
    }

    private static int encodeDistance(
            UnionOutline outline,
            List<Interval> intervals,
            double x,
            double y,
            float distanceRange
    ) {
        boolean inside = contains(intervals, y);
        double distance = Math.sqrt(outline.boundaryIndex.distanceSquared(x, y));
        double signedDistance = inside ? -distance : distance;
        double normalized = Math.max(0.0D, Math.min(1.0D,
                signedDistance / (2.0D * distanceRange) + 0.5D));
        return (int) Math.round(normalized * 65535.0D);
    }

    private static UnionOutline buildOutline(PortalSurfaceShape shape) {
        List<RectangleBounds> rectangles = new ArrayList<>(shape.rectangles().size());
        TreeSet<Double> xBoundaries = new TreeSet<>();
        for (PortalSurfaceShape.Rectangle rectangle : shape.rectangles()) {
            RectangleBounds bounds = new RectangleBounds(
                    rectangle.minX(),
                    rectangle.minY(),
                    rectangle.maxX(),
                    rectangle.maxY()
            );
            rectangles.add(bounds);
            xBoundaries.add(bounds.minX);
            xBoundaries.add(bounds.maxX);
        }

        List<Double> xCoordinates = new ArrayList<>(xBoundaries);
        List<XBand> bands = new ArrayList<>(Math.max(0, xCoordinates.size() - 1));
        List<Segment> boundarySegments = new ArrayList<>();
        for (int index = 0; index + 1 < xCoordinates.size(); index++) {
            double minX = xCoordinates.get(index);
            double maxX = xCoordinates.get(index + 1);
            List<Interval> intervals = new ArrayList<>();
            for (RectangleBounds rectangle : rectangles) {
                if (rectangle.minX <= minX && rectangle.maxX >= maxX) {
                    intervals.add(new Interval(rectangle.minY, rectangle.maxY));
                }
            }
            intervals.sort(INTERVAL_ORDER);
            List<Interval> mergedIntervals = mergeIntervals(intervals);
            bands.add(new XBand(minX, maxX, mergedIntervals));
            for (Interval interval : mergedIntervals) {
                boundarySegments.add(new Segment(minX, interval.min, maxX, interval.min));
                boundarySegments.add(new Segment(minX, interval.max, maxX, interval.max));
            }
        }

        for (int index = 0; index < xCoordinates.size(); index++) {
            double x = xCoordinates.get(index);
            List<Interval> leftIntervals = index == 0 ? List.of() : bands.get(index - 1).intervals;
            List<Interval> rightIntervals = index == bands.size() ? List.of() : bands.get(index).intervals;
            addVerticalBoundarySegments(x, leftIntervals, rightIntervals, boundarySegments);
        }
        return new UnionOutline(bands, new BoundaryIndex(boundarySegments));
    }

    private static void addVerticalBoundarySegments(
            double x,
            List<Interval> leftIntervals,
            List<Interval> rightIntervals,
            List<Segment> boundarySegments
    ) {
        TreeSet<Double> yBoundaries = new TreeSet<>();
        for (Interval interval : leftIntervals) {
            yBoundaries.add(interval.min);
            yBoundaries.add(interval.max);
        }
        for (Interval interval : rightIntervals) {
            yBoundaries.add(interval.min);
            yBoundaries.add(interval.max);
        }
        if (yBoundaries.size() < 2) {
            return;
        }

        List<Double> yCoordinates = new ArrayList<>(yBoundaries);
        double segmentStart = Double.NaN;
        for (int index = 0; index + 1 < yCoordinates.size(); index++) {
            double minY = yCoordinates.get(index);
            double maxY = yCoordinates.get(index + 1);
            double midpoint = (minY + maxY) * 0.5D;
            boolean differs = contains(leftIntervals, midpoint) != contains(rightIntervals, midpoint);
            if (differs && Double.isNaN(segmentStart)) {
                segmentStart = minY;
            } else if (!differs && !Double.isNaN(segmentStart)) {
                boundarySegments.add(new Segment(x, segmentStart, x, minY));
                segmentStart = Double.NaN;
            }
        }
        if (!Double.isNaN(segmentStart)) {
            boundarySegments.add(new Segment(x, segmentStart, x, yCoordinates.getLast()));
        }
    }

    private static List<Interval> mergeIntervals(List<Interval> sortedIntervals) {
        if (sortedIntervals.isEmpty()) {
            return List.of();
        }
        List<Interval> merged = new ArrayList<>();
        double start = sortedIntervals.getFirst().min;
        double end = sortedIntervals.getFirst().max;
        for (int index = 1; index < sortedIntervals.size(); index++) {
            Interval next = sortedIntervals.get(index);
            if (next.min <= end) {
                end = Math.max(end, next.max);
            } else {
                merged.add(new Interval(start, end));
                start = next.min;
                end = next.max;
            }
        }
        merged.add(new Interval(start, end));
        return merged;
    }


    private static boolean contains(List<Interval> intervals, double y) {
        for (Interval interval : intervals) {
            if (y < interval.min) {
                return false;
            }
            if (y <= interval.max) {
                return true;
            }
        }
        return false;
    }

    record RectangleBounds(double minX, double minY, double maxX, double maxY) {
    }

    private record XBand(double minX, double maxX, List<Interval> intervals) {
    }

    private record Segment(double startX, double startY, double endX, double endY) {
        private double minX() {
            return Math.min(startX, endX);
        }

        private double minY() {
            return Math.min(startY, endY);
        }

        private double maxX() {
            return Math.max(startX, endX);
        }

        private double maxY() {
            return Math.max(startY, endY);
        }

        private double distanceSquared(double x, double y) {
            double nearestX = Math.max(minX(), Math.min(maxX(), x));
            double nearestY = Math.max(minY(), Math.min(maxY(), y));
            double dx = x - nearestX;
            double dy = y - nearestY;
            return dx * dx + dy * dy;
        }
    }

    private record UnionOutline(List<XBand> bands, BoundaryIndex boundaryIndex) {
    }

    private static final class BoundaryIndex {
        private static final int LEAF_SEGMENT_COUNT = 8;
        private final BoundaryNode root;

        private BoundaryIndex(List<Segment> segments) {
            if (segments.isEmpty()) {
                throw new IllegalArgumentException("Portal shape must have a non-empty boundary");
            }
            root = buildNode(new ArrayList<>(segments), 0, segments.size());
        }

        private static BoundaryNode buildNode(List<Segment> segments, int start, int end) {
            double minX = Double.POSITIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY;
            double maxX = Double.NEGATIVE_INFINITY;
            double maxY = Double.NEGATIVE_INFINITY;
            for (int index = start; index < end; index++) {
                Segment segment = segments.get(index);
                minX = Math.min(minX, segment.minX());
                minY = Math.min(minY, segment.minY());
                maxX = Math.max(maxX, segment.maxX());
                maxY = Math.max(maxY, segment.maxY());
            }
            int count = end - start;
            if (count <= LEAF_SEGMENT_COUNT) {
                return new BoundaryNode(minX, minY, maxX, maxY,
                        List.copyOf(segments.subList(start, end)), null, null);
            }

            boolean splitAlongX = maxX - minX >= maxY - minY;
            Comparator<Segment> comparator = splitAlongX
                    ? Comparator.comparingDouble(segment -> (segment.minX() + segment.maxX()) * 0.5D)
                    : Comparator.comparingDouble(segment -> (segment.minY() + segment.maxY()) * 0.5D);
            segments.subList(start, end).sort(comparator);
            int middle = start + count / 2;
            BoundaryNode left = buildNode(segments, start, middle);
            BoundaryNode right = buildNode(segments, middle, end);
            return new BoundaryNode(minX, minY, maxX, maxY, List.of(), left, right);
        }

        private double distanceSquared(double x, double y) {
            return root.distanceSquared(x, y, Double.POSITIVE_INFINITY);
        }
    }

    private record BoundaryNode(
            double minX,
            double minY,
            double maxX,
            double maxY,
            List<Segment> segments,
            BoundaryNode left,
            BoundaryNode right
    ) {
        private double distanceSquared(double x, double y, double bestSquared) {
            if (boundsDistanceSquared(x, y) >= bestSquared) {
                return bestSquared;
            }
            if (left == null) {
                double best = bestSquared;
                for (Segment segment : segments) {
                    best = Math.min(best, segment.distanceSquared(x, y));
                }
                return best;
            }

            double leftDistance = left.boundsDistanceSquared(x, y);
            double rightDistance = right.boundsDistanceSquared(x, y);
            if (leftDistance <= rightDistance) {
                bestSquared = left.distanceSquared(x, y, bestSquared);
                return right.distanceSquared(x, y, bestSquared);
            }
            bestSquared = right.distanceSquared(x, y, bestSquared);
            return left.distanceSquared(x, y, bestSquared);
        }

        private double boundsDistanceSquared(double x, double y) {
            double dx = Math.max(Math.max(minX - x, 0.0D), x - maxX);
            double dy = Math.max(Math.max(minY - y, 0.0D), y - maxY);
            return dx * dx + dy * dy;
        }
    }

    private static int abgr(int alpha, int blue, int green, int red) {
        return (alpha & 0xFF) << 24
                | (blue & 0xFF) << 16
                | (green & 0xFF) << 8
                | red & 0xFF;
    }

    record Mapping(
            float scaleX,
            float scaleY,
            float biasX,
            float biasY,
            float distanceRange,
            float originX,
            float originY
    ) {
    }

    private static final class AtlasSlot {
        private PortalSurfaceShape previousShape;
        private PortalSurfaceShape currentShape;
        private float glowWidth = Float.NaN;
        private float pixelSize = Float.NaN;
        private float padding;
        private int width;
        private int height;
        private float minX;
        private float minY;
        private float maxX;
        private float maxY;
        private float distanceRange;
        private int[] previousDistances;
        private int[] currentDistances;
        private int uploadedVersion;
    }

    private record Interval(double min, double max) {
    }
}
