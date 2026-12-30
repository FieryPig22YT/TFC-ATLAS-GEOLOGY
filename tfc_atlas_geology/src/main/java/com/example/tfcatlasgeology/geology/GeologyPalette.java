package com.example.tfcatlasgeology.geology;

import java.util.Map;

public final class GeologyPalette {
    private GeologyPalette() {}

    private static final Map<String, Integer> ROCK_COLORS = Map.ofEntries(
        Map.entry("shale", 0xCC5C646B),
        Map.entry("claystone", 0xCCB87A56),
        Map.entry("limestone", 0xCCD8D3BE),
        Map.entry("conglomerate", 0xCC8F7E65),
        Map.entry("dolomite", 0xCCA8A69E),
        Map.entry("chert", 0xCC997B6C),
        Map.entry("chalk", 0xCCECE8DC),
        Map.entry("quartzite", 0xCCE0C7C2),
        Map.entry("slate", 0xCC4A555E),
        Map.entry("phyllite", 0xCC6B7069),
        Map.entry("schist", 0xCC7B856E),
        Map.entry("gneiss", 0xCC8C8A7A),
        Map.entry("marble", 0xCCF2F0EA),
        Map.entry("granite", 0xCCA38F89),
        Map.entry("diorite", 0xFFB8B8B8),
        Map.entry("gabbro", 0xCC4E524E),
        Map.entry("rhyolite", 0xCC9E7D78),
        Map.entry("basalt", 0xCC3B3D42),
        Map.entry("andesite", 0xCC7D8085),
        Map.entry("dacite", 0xCC8C8F94)
    );

    public static int colorFor(String rockId) {
        return ROCK_COLORS.getOrDefault(rockId, 0x99444444);
    }

    public static String categoryFor(String rockId) {
        return switch (rockId) {
            case "shale", "claystone", "limestone", "conglomerate", "dolomite", "chert", "chalk" -> "Sedimentary";
            case "quartzite", "slate", "phyllite", "schist", "gneiss", "marble" -> "Metamorphic";
            case "granite", "diorite", "gabbro" -> "Igneous Intrusive";
            case "rhyolite", "basalt", "andesite", "dacite" -> "Igneous Extrusive";
            default -> "Unknown";
        };
    }

    public static String prettyName(String rockId) {
        if (rockId == null || rockId.isEmpty() || "unknown".equals(rockId)) return "Unknown";
        return Character.toUpperCase(rockId.charAt(0)) + rockId.substring(1).replace('_', ' ');
    }
}
