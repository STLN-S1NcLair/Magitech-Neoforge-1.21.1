package net.stln.magitech.core.api.vfx;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.stln.magitech.Magitech;

import java.util.HashMap;
import java.util.Map;

final class PortalSurfaceRectangleMaskTexture {
    static final ResourceLocation TEXTURE_ID = Magitech.id("textures/vfx/portal_shape_rectangles.png");
    static final ResourceLocation ATLAS_TEXTURE_ID = Magitech.id("textures/vfx/portal_shape_rectangles_atlas.png");
    private static final int TEXTURE_SIZE = 1024;
    private static final int MAX_RECTANGLE_COUNT = TEXTURE_SIZE * TEXTURE_SIZE / 2;
    private static final int MAX_ATLAS_SLOT_COUNT = 4096;

    private static DynamicTexture texture;
    private static DynamicTexture atlasTexture;
    private static int atlasHeight;
    private static PortalSurfaceShape cachedShape;
    private static Mapping cachedMapping;
    private static final Map<Integer, PortalSurfaceShape> cachedAtlasShapes = new HashMap<>();

    private PortalSurfaceRectangleMaskTexture() {
    }

    static void register() {
        RenderSystem.assertOnRenderThreadOrInit();
        DynamicTexture newTexture = new DynamicTexture(TEXTURE_SIZE, TEXTURE_SIZE, false);
        newTexture.setFilter(false, false);
        Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, newTexture);
        texture = newTexture;
        if (atlasTexture != null) {
            Minecraft.getInstance().getTextureManager().release(ATLAS_TEXTURE_ID);
        }
        createAtlasTexture(256);
        cachedAtlasShapes.clear();
        invalidateHistory();
    }

    static void invalidateHistory() {
        cachedShape = null;
        cachedMapping = null;
    }

    static Mapping prepare(PortalSurfaceShape shape) {
        RenderSystem.assertOnRenderThread();
        if (shape == null) {
            throw new IllegalArgumentException("Portal mask shape must not be null");
        }
        if (texture == null) {
            register();
        }
        if (shape.equals(cachedShape) && cachedMapping != null) {
            return cachedMapping;
        }

        int rectangleCount = shape.rectangles().size();
        if (rectangleCount > MAX_RECTANGLE_COUNT) {
            throw new IllegalArgumentException("Portal mask contains more rectangles than the GPU data texture can hold");
        }

        NativeImage pixels = texture.getPixels();
        for (int index = 0; index < rectangleCount; index++) {
            PortalSurfaceShape.Rectangle rectangle = shape.rectangles().get(index);
            int minX = encodeCoordinate(rectangle.minX(), shape.minX(), shape.maxX());
            int minY = encodeCoordinate(rectangle.minY(), shape.minY(), shape.maxY());
            int maxX = encodeCoordinate(rectangle.maxX(), shape.minX(), shape.maxX());
            int maxY = encodeCoordinate(rectangle.maxY(), shape.minY(), shape.maxY());

            setTexel(pixels, index * 2,
                    abgr(minY & 0xFF, minY >>> 8 & 0xFF, minX & 0xFF, minX >>> 8 & 0xFF));
            setTexel(pixels, index * 2 + 1,
                    abgr(maxY & 0xFF, maxY >>> 8 & 0xFF, maxX & 0xFF, maxX >>> 8 & 0xFF));
        }

        int texelCount = rectangleCount * 2;
        int uploadWidth = Math.min(TEXTURE_SIZE, texelCount);
        int uploadHeight = (texelCount + uploadWidth - 1) / uploadWidth;
        texture.bind();
        pixels.upload(0, 0, 0, 0, 0, uploadWidth, uploadHeight, false, false, false, false);

        cachedShape = shape;
        cachedMapping = new Mapping(
                rectangleCount,
                shape.minX(),
                shape.minY(),
                shape.maxX(),
                shape.maxY(),
                0
        );
        return cachedMapping;
    }

    static Mapping prepareAtlas(PortalSurfaceShape shape, int slot) {
        RenderSystem.assertOnRenderThread();
        if (shape == null || slot < 0 || slot >= MAX_ATLAS_SLOT_COUNT) {
            throw new IllegalArgumentException("Portal mask atlas slot and shape must be valid");
        }
        if (atlasTexture == null) {
            register();
        }
        ensureAtlasHeight(slot + 1);
        int rectangleCount = shape.rectangles().size();
        if (rectangleCount * 2 > TEXTURE_SIZE) {
            throw new IllegalArgumentException("Portal mask contains more rectangles than one atlas row can hold");
        }
        if (!shape.equals(cachedAtlasShapes.get(slot))) {
            NativeImage pixels = atlasTexture.getPixels();
            int uploadWidth = Math.max(1, rectangleCount * 2);
            for (int x = 0; x < uploadWidth; x++) {
                pixels.setPixelRGBA(x, slot, 0);
            }
            for (int index = 0; index < rectangleCount; index++) {
                PortalSurfaceShape.Rectangle rectangle = shape.rectangles().get(index);
                int minX = encodeCoordinate(rectangle.minX(), shape.minX(), shape.maxX());
                int minY = encodeCoordinate(rectangle.minY(), shape.minY(), shape.maxY());
                int maxX = encodeCoordinate(rectangle.maxX(), shape.minX(), shape.maxX());
                int maxY = encodeCoordinate(rectangle.maxY(), shape.minY(), shape.maxY());
                pixels.setPixelRGBA(index * 2, slot,
                        abgr(minY & 0xFF, minY >>> 8 & 0xFF, minX & 0xFF, minX >>> 8 & 0xFF));
                pixels.setPixelRGBA(index * 2 + 1, slot,
                        abgr(maxY & 0xFF, maxY >>> 8 & 0xFF, maxX & 0xFF, maxX >>> 8 & 0xFF));
            }
            atlasTexture.bind();
            pixels.upload(0, 0, slot, 0, slot, uploadWidth, 1, false, false, false, false);
            cachedAtlasShapes.put(slot, shape);
        }
        return new Mapping(
                rectangleCount,
                shape.minX(),
                shape.minY(),
                shape.maxX(),
                shape.maxY(),
                slot
        );
    }

    private static void setTexel(NativeImage pixels, int index, int rgba) {
        pixels.setPixelRGBA(index % TEXTURE_SIZE, index / TEXTURE_SIZE, rgba);
    }

    private static void ensureAtlasHeight(int requiredHeight) {
        if (requiredHeight <= atlasHeight) {
            return;
        }
        int height = atlasHeight;
        while (height < requiredHeight && height < MAX_ATLAS_SLOT_COUNT) {
            height = Math.min(MAX_ATLAS_SLOT_COUNT, height * 2);
        }
        if (height < requiredHeight) {
            throw new IllegalArgumentException("Portal mask atlas exceeds the supported texture dimensions");
        }
        Minecraft.getInstance().getTextureManager().release(ATLAS_TEXTURE_ID);
        createAtlasTexture(height);
        cachedAtlasShapes.clear();
    }

    private static void createAtlasTexture(int height) {
        atlasTexture = new DynamicTexture(TEXTURE_SIZE, height, false);
        atlasTexture.setFilter(false, false);
        Minecraft.getInstance().getTextureManager().register(ATLAS_TEXTURE_ID, atlasTexture);
        atlasHeight = height;
    }

    private static int encodeCoordinate(float coordinate, float minimum, float maximum) {
        float normalized = (coordinate - minimum) / (maximum - minimum);
        return Math.round(Math.max(0.0F, Math.min(1.0F, normalized)) * 65535.0F);
    }

    private static int abgr(int alpha, int blue, int green, int red) {
        return (alpha & 0xFF) << 24
                | (blue & 0xFF) << 16
                | (green & 0xFF) << 8
                | red & 0xFF;
    }

    record Mapping(int rectangleCount, float minX, float minY, float maxX, float maxY, int dataOffsetRow) {
    }
}
