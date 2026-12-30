package com.example.tfcatlasgeology.geology;

public final class ClimatePalette {
    private ClimatePalette() {}

    public static int colorForTemperature(float tempC) {
        float t = clamp((tempC + 20.0f) / 55.0f, 0.0f, 1.0f);
        if (t < 0.25f) {
            return lerpColor(0xDD2B4C9B, 0xDD4BA3C7, t / 0.25f);
        } else if (t < 0.50f) {
            return lerpColor(0xDD4BA3C7, 0xDD6BC46D, (t - 0.25f) / 0.25f);
        } else if (t < 0.75f) {
            return lerpColor(0xDD6BC46D, 0xDDE8C547, (t - 0.50f) / 0.25f);
        } else {
            return lerpColor(0xDDE8C547, 0xDDD94E3B, (t - 0.75f) / 0.25f);
        }
    }

    public static int colorForRainfall(float rainfallMm) {
        float t = clamp(rainfallMm / 500.0f, 0.0f, 1.0f);
        if (t < 0.25f) {
            return lerpColor(0xDDC9A86A, 0xDD9EB36D, t / 0.25f);
        } else if (t < 0.50f) {
            return lerpColor(0xDD9EB36D, 0xDD4E9E8C, (t - 0.25f) / 0.25f);
        } else if (t < 0.75f) {
            return lerpColor(0xDD4E9E8C, 0xDD326FA8, (t - 0.50f) / 0.25f);
        } else {
            return lerpColor(0xDD326FA8, 0xDD1A3469, (t - 0.75f) / 0.25f);
        }
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    private static int lerpColor(int a, int b, float t) {
        int aa = (a >>> 24) & 0xFF, ar = (a >>> 16) & 0xFF, ag = (a >>> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >>> 16) & 0xFF, bg = (b >>> 8) & 0xFF, bb = b & 0xFF;

        int oa = Math.round(aa + (ba - aa) * t);
        int or = Math.round(ar + (br - ar) * t);
        int og = Math.round(ag + (bg - ag) * t);
        int ob = Math.round(ab + (bb - ab) * t);
        return (oa << 24) | (or << 16) | (og << 8) | ob;
    }
}
