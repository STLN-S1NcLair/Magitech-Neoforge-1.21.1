package net.stln.magitech.core.api.vfx;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * 面内の長方形の和集合として定義するポータル形状です。
 * A portal shape defined as the union of axis-aligned rectangles in its plane.
 */
public final class PortalSurfaceShape {
    private static final Comparator<Rectangle> RECTANGLE_ORDER = Comparator
            .comparingDouble(Rectangle::minX)
            .thenComparingDouble(Rectangle::minY)
            .thenComparingDouble(Rectangle::width)
            .thenComparingDouble(Rectangle::height);

    private final List<Rectangle> rectangles;
    private final Bounds bounds;
    private final float minX;
    private final float minY;
    private final float maxX;
    private final float maxY;

    private PortalSurfaceShape(List<Rectangle> rectangles, Bounds requestedBounds) {
        this.rectangles = rectangles.stream().sorted(RECTANGLE_ORDER).toList();
        float foundMinX = Float.POSITIVE_INFINITY;
        float foundMinY = Float.POSITIVE_INFINITY;
        float foundMaxX = Float.NEGATIVE_INFINITY;
        float foundMaxY = Float.NEGATIVE_INFINITY;
        for (Rectangle rectangle : this.rectangles) {
            foundMinX = Math.min(foundMinX, rectangle.minX());
            foundMinY = Math.min(foundMinY, rectangle.minY());
            foundMaxX = Math.max(foundMaxX, rectangle.maxX());
            foundMaxY = Math.max(foundMaxY, rectangle.maxY());
        }
        Bounds rectangleBounds = new Bounds(foundMinX, foundMinY, foundMaxX, foundMaxY);
        if (requestedBounds != null
                && (requestedBounds.minX > rectangleBounds.minX
                || requestedBounds.minY > rectangleBounds.minY
                || requestedBounds.maxX < rectangleBounds.maxX
                || requestedBounds.maxY < rectangleBounds.maxY)) {
            throw new IllegalArgumentException("Portal render bounds must contain every rectangle");
        }
        this.bounds = requestedBounds == null ? rectangleBounds : requestedBounds;
        this.minX = bounds.minX;
        this.minY = bounds.minY;
        this.maxX = bounds.maxX;
        this.maxY = bounds.maxY;
        if (!Float.isFinite(width()) || width() <= 0.0F
                || !Float.isFinite(height()) || height() <= 0.0F) {
            throw new IllegalArgumentException("Portal surface bounds must be finite and positive");
        }
    }

    /**
     * 長方形を追加する形状Builderを作成します。
     * Creates a shape builder that accepts rectangles.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 形状を構成する不変な長方形一覧を返します。
     * Returns the immutable rectangles that compose this shape.
     */
    public List<Rectangle> rectangles() {
        return rectangles;
    }

    float minX() {
        return minX;
    }

    float minY() {
        return minY;
    }

    float maxX() {
        return maxX;
    }

    float maxY() {
        return maxY;
    }

    float width() {
        return maxX - minX;
    }

    float height() {
        return maxY - minY;
    }

    float centerX() {
        return minX * 0.5F + maxX * 0.5F;
    }

    float centerY() {
        return minY * 0.5F + maxY * 0.5F;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof PortalSurfaceShape shape
                && rectangles.equals(shape.rectangles)
                && bounds.equals(shape.bounds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rectangles, bounds);
    }

    private record Bounds(float minX, float minY, float maxX, float maxY) {
        private Bounds {
            if (!Float.isFinite(minX) || !Float.isFinite(minY)
                    || !Float.isFinite(maxX) || !Float.isFinite(maxY)
                    || minX >= maxX || minY >= maxY) {
                throw new IllegalArgumentException("Portal render bounds must be finite and positive");
            }
        }
    }

    /**
     * 共通の面内軸に揃った長方形です。
     * A rectangle aligned to the shared in-plane axes.
     *
     * @param centerX ポータル中心からの右方向位置 / right-axis offset from the portal origin
     * @param centerY ポータル中心からの上方向位置 / up-axis offset from the portal origin
     * @param width 長方形の幅 / rectangle width
     * @param height 長方形の高さ / rectangle height
     */
    public record Rectangle(float centerX, float centerY, float width, float height) {
        public Rectangle {
            if (!Float.isFinite(centerX) || !Float.isFinite(centerY)) {
                throw new IllegalArgumentException("Rectangle center must be finite");
            }
            if (!Float.isFinite(width) || width <= 0.0F
                    || !Float.isFinite(height) || height <= 0.0F) {
                throw new IllegalArgumentException("Rectangle dimensions must be finite and positive");
            }
            float minX = centerX - width * 0.5F;
            float minY = centerY - height * 0.5F;
            float maxX = centerX + width * 0.5F;
            float maxY = centerY + height * 0.5F;
            if (!Float.isFinite(minX) || !Float.isFinite(minY)
                    || !Float.isFinite(maxX) || !Float.isFinite(maxY)
                    || minX >= maxX || minY >= maxY) {
                throw new IllegalArgumentException("Rectangle bounds must be finite and have positive extent");
            }
        }

        float minX() {
            return centerX - width * 0.5F;
        }

        float minY() {
            return centerY - height * 0.5F;
        }

        float maxX() {
            return centerX + width * 0.5F;
        }

        float maxY() {
            return centerY + height * 0.5F;
        }
    }

    /**
     * ポータル形状のBuilderです。
     * Builder for portal shapes.
     */
    public static final class Builder {
        private final List<Rectangle> rectangles = new ArrayList<>();
        private Bounds renderBounds;

        private Builder() {
        }

        /**
         * ポータル中心からの位置と寸法を指定して長方形を和集合へ追加します。
         * Adds a rectangle to the union using its offset and dimensions from the portal origin.
         */
        public Builder rectangle(float centerX, float centerY, float width, float height) {
            rectangles.add(new Rectangle(centerX, centerY, width, height));
            return this;
        }

        /**
         * 形状に長方形を追加します。
         * Adds a rectangle to the shape.
         */
        public Builder rectangle(Rectangle rectangle) {
            rectangles.add(Objects.requireNonNull(rectangle, "rectangle"));
            return this;
        }

        /**
         * 描画範囲を矩形の和集合とは独立して固定します。
         * Sets a fixed render domain independently of the rectangle union.
         *
         * @param minX ポータル原点基準の最小X座標 / minimum X coordinate from the portal origin
         * @param minY ポータル原点基準の最小Y座標 / minimum Y coordinate from the portal origin
         * @param maxX ポータル原点基準の最大X座標 / maximum X coordinate from the portal origin
         * @param maxY ポータル原点基準の最大Y座標 / maximum Y coordinate from the portal origin
         */
        public Builder renderBounds(float minX, float minY, float maxX, float maxY) {
            this.renderBounds = new Bounds(minX, minY, maxX, maxY);
            return this;
        }

        /**
         * 不変な形状を作成します。長方形がない場合は例外になります。
         * Creates an immutable shape and rejects an empty rectangle list.
         */
        public PortalSurfaceShape build() {
            if (rectangles.isEmpty()) {
                throw new IllegalStateException("Portal surface shape must contain at least one rectangle");
            }
            return new PortalSurfaceShape(rectangles, renderBounds);
        }
    }
}
