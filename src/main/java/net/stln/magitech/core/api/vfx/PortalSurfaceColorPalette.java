package net.stln.magitech.core.api.vfx;

import java.awt.Color;

/**
 * ポータル雲用のOKLCH色階調を生成します。
 * Generates the OKLCH color steps used by portal clouds.
 */
final class PortalSurfaceColorPalette {
    private static final int COLOR_COUNT = 7;
    private static final int EDGE_GRADIENT_STOP_COUNT = 9;
    private static final int DARK_LEVEL_COUNT = 4;

    private PortalSurfaceColorPalette() {
    }

    static Color[] create(Color primary, Color secondary, float saturation, float lightnessReduction) {
        Oklch secondaryColor = fromColor(secondary);
        double darkLightness = Math.min(secondaryColor.lightness, Math.max(0.06, secondaryColor.lightness * 0.30));
        Oklch darkSecondary = new Oklch(
                darkLightness,
                secondaryColor.chroma * saturation,
                secondaryColor.hue
        );
        Oklch primaryColor = fromColor(primary);
        double brightStartLightness = Math.max(0.0, primaryColor.lightness - lightnessReduction);
        double darkestLightness = Math.min(darkSecondary.lightness, brightStartLightness * 0.60);
        Oklch[] levels = new Oklch[COLOR_COUNT];
        levels[0] = withLightness(
                new Oklch(darkSecondary.lightness, darkSecondary.chroma * 0.80, darkSecondary.hue),
                darkestLightness * 0.60
        );
        levels[1] = withLightness(darkSecondary, darkestLightness);
        levels[2] = withLightness(
                interpolate(darkSecondary, secondaryColor, 0.5),
                lerp(darkestLightness, brightStartLightness, 1.0 / 3.0)
        );
        levels[3] = withLightness(
                interpolate(darkSecondary, secondaryColor, 2.0 / 3.0),
                lerp(darkestLightness, brightStartLightness, 2.0 / 3.0)
        );
        levels[DARK_LEVEL_COUNT] = new Oklch(brightStartLightness, secondaryColor.chroma, secondaryColor.hue);
        levels[DARK_LEVEL_COUNT + 1] = withLightness(
                interpolate(secondaryColor, primaryColor, 0.5),
                lerp(brightStartLightness, primaryColor.lightness, 0.5)
        );
        levels[COLOR_COUNT - 1] = primaryColor;

        Color[] palette = new Color[COLOR_COUNT];
        for (int index = 0; index < COLOR_COUNT; index++) {
            palette[index] = index == COLOR_COUNT - 1 ? primary : toColor(levels[index]);
        }
        return palette;
    }

    static Color[] createEdgeGradient(Color primary, Color secondary) {
        Oklch secondaryColor = fromColor(secondary);
        Oklch primaryColor = fromColor(primary);
        Color[] gradient = new Color[EDGE_GRADIENT_STOP_COUNT];
        for (int index = 0; index < EDGE_GRADIENT_STOP_COUNT; index++) {
            if (index == 0) {
                gradient[index] = secondary;
            } else if (index == EDGE_GRADIENT_STOP_COUNT - 1) {
                gradient[index] = primary;
            } else {
                double amount = index / (double) (EDGE_GRADIENT_STOP_COUNT - 1);
                gradient[index] = toColor(interpolate(secondaryColor, primaryColor, amount));
            }
        }
        return gradient;
    }

    static Color darkenOklch(Color source, double lightnessReduction) {
        Oklch color = fromColor(source);
        return toColor(new Oklch(
                Math.max(0.0, color.lightness - lightnessReduction),
                color.chroma,
                color.hue
        ));
    }

    private static Oklch withLightness(Oklch color, double lightness) {
        return new Oklch(lightness, color.chroma, color.hue);
    }

    private static Oklch fromColor(Color color) {
        double red = toLinear(color.getRed() / 255.0);
        double green = toLinear(color.getGreen() / 255.0);
        double blue = toLinear(color.getBlue() / 255.0);

        double l = Math.cbrt(0.4122214708 * red + 0.5363325363 * green + 0.0514459929 * blue);
        double m = Math.cbrt(0.2119034982 * red + 0.6806995451 * green + 0.1073969566 * blue);
        double s = Math.cbrt(0.0883024619 * red + 0.2817188376 * green + 0.6299787005 * blue);

        double lightness = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s;
        double a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s;
        double b = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s;
        return new Oklch(lightness, Math.hypot(a, b), Math.atan2(b, a));
    }

    private static Oklch interpolate(Oklch from, Oklch to, double amount) {
        double hueDelta = shortestHueDelta(from.hue, to.hue);
        return new Oklch(
                lerp(from.lightness, to.lightness, amount),
                lerp(from.chroma, to.chroma, amount),
                from.hue + hueDelta * amount
        );
    }

    private static Color toColor(Oklch color) {
        Rgb rgb = toLinearRgb(color);
        if (!isInGamut(rgb)) {
            double minimumChroma = 0.0;
            double maximumChroma = color.chroma;
            for (int iteration = 0; iteration < 18; iteration++) {
                double candidateChroma = (minimumChroma + maximumChroma) * 0.5;
                Rgb candidate = toLinearRgb(new Oklch(color.lightness, candidateChroma, color.hue));
                if (isInGamut(candidate)) {
                    minimumChroma = candidateChroma;
                    rgb = candidate;
                } else {
                    maximumChroma = candidateChroma;
                }
            }
        }
        return new Color(toSrgbByte(rgb.red), toSrgbByte(rgb.green), toSrgbByte(rgb.blue));
    }

    private static Rgb toLinearRgb(Oklch color) {
        double a = color.chroma * Math.cos(color.hue);
        double b = color.chroma * Math.sin(color.hue);
        double l = color.lightness + 0.3963377774 * a + 0.2158037573 * b;
        double m = color.lightness - 0.1055613458 * a - 0.0638541728 * b;
        double s = color.lightness - 0.0894841775 * a - 1.2914855480 * b;

        l *= l * l;
        m *= m * m;
        s *= s * s;

        return new Rgb(
                4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
                -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
                -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
        );
    }

    private static boolean isInGamut(Rgb rgb) {
        return rgb.red >= 0.0 && rgb.red <= 1.0
                && rgb.green >= 0.0 && rgb.green <= 1.0
                && rgb.blue >= 0.0 && rgb.blue <= 1.0;
    }

    private static double toLinear(double srgb) {
        return srgb <= 0.04045 ? srgb / 12.92 : Math.pow((srgb + 0.055) / 1.055, 2.4);
    }

    private static int toSrgbByte(double linear) {
        double clamped = Math.max(0.0, Math.min(1.0, linear));
        double srgb = clamped <= 0.0031308
                ? clamped * 12.92
                : 1.055 * Math.pow(clamped, 1.0 / 2.4) - 0.055;
        return (int) Math.round(srgb * 255.0);
    }

    private static double shortestHueDelta(double from, double to) {
        double turn = Math.PI * 2.0;
        double delta = (to - from) % turn;
        if (delta > Math.PI) {
            delta -= turn;
        } else if (delta < -Math.PI) {
            delta += turn;
        }
        return delta;
    }

    private static double lerp(double from, double to, double amount) {
        return from + (to - from) * amount;
    }

    private record Oklch(double lightness, double chroma, double hue) {
    }

    private record Rgb(double red, double green, double blue) {
    }
}
