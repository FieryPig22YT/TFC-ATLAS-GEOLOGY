package com.example.tfcatlasgeology.client;

import com.example.tfcatlasgeology.TfcAtlasGeologyMod;
import com.example.tfcatlasgeology.geology.ChunkGeology;
import com.example.tfcatlasgeology.geology.ClimatePalette;
import com.example.tfcatlasgeology.geology.GeologyPalette;
import com.example.tfcatlasgeology.network.ModNetwork;
import com.example.tfcatlasgeology.network.RequestGeologyPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Mod.EventBusSubscriber(modid = TfcAtlasGeologyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AtlasGeologyOverlay {
    private static final String ATLAS_SCREEN_CLASS = "pepjebs.mapatlases.client.screen.AtlasOverviewScreen";
    private static final int MAP_SIZE = 192;
    private static final int MIN_TILE_PX = 4;
    private static final int MAX_TILE_PX = 24;

    public enum OverlayMode {
        TERRAIN("gui.tfc_atlas_geology.mode.terrain"),
        GEOLOGY("gui.tfc_atlas_geology.mode.geology"),
        TEMPERATURE("gui.tfc_atlas_geology.mode.temperature"),
        RAINFALL("gui.tfc_atlas_geology.mode.rainfall");

        private final String langKey;

        OverlayMode(String langKey) {
            this.langKey = langKey;
        }

        public OverlayMode next() {
            OverlayMode[] vals = values();
            return vals[(ordinal() + 1) % vals.length];
        }

        public Component label() {
            return Component.translatable(langKey);
        }
    }

    private static OverlayMode mode = OverlayMode.TERRAIN;
    private static int tilePx = 8;
    private static double panOffsetChunksX = 0.0;
    private static double panOffsetChunksZ = 0.0;

    private static boolean dragging = false;
    private static double dragStartMouseX = 0.0;
    private static double dragStartMouseY = 0.0;
    private static double dragStartPanX = 0.0;
    private static double dragStartPanZ = 0.0;

    private static int lastRequestedChunkX = Integer.MIN_VALUE;
    private static int lastRequestedChunkZ = Integer.MIN_VALUE;
    private static int lastRequestedRadius = -1;

    private static Button resetButton;

    private AtlasGeologyOverlay() {}

    private static boolean isMapAtlasesScreen(Screen screen) {
        return screen != null && ATLAS_SCREEN_CLASS.equals(screen.getClass().getName());
    }

    private static int mapLeft(Screen screen) {
        return (screen.width - MAP_SIZE) / 2;
    }

    private static int mapTop(Screen screen) {
        return (screen.height - MAP_SIZE) / 2;
    }

    private static boolean isInsideMap(Screen screen, double mouseX, double mouseY) {
        int left = mapLeft(screen);
        int top = mapTop(screen);
        return mouseX >= left && mouseX < left + MAP_SIZE && mouseY >= top && mouseY < top + MAP_SIZE;
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!isMapAtlasesScreen(screen)) return;

        int btnY = screen.height - 26;
        int modeBtnW = 86;
        int resetBtnW = 54;
        int startX = (screen.width - (modeBtnW + 4 + resetBtnW)) / 2;

        Button modeToggle = Button.builder(
            mode.label(),
            button -> {
                mode = mode.next();
                button.setMessage(mode.label());
                if (resetButton != null) {
                    resetButton.visible = (mode != OverlayMode.TERRAIN);
                }
                if (mode != OverlayMode.TERRAIN) {
                    requestVisibleArea(true);
                }
            }
        ).bounds(startX, btnY, modeBtnW, 20).build();

        resetButton = Button.builder(
            Component.translatable("gui.tfc_atlas_geology.reset"),
            button -> {
                panOffsetChunksX = 0.0;
                panOffsetChunksZ = 0.0;
                requestVisibleArea(true);
            }
        ).bounds(startX + modeBtnW + 4, btnY, resetBtnW, 20).build();
        resetButton.visible = (mode != OverlayMode.TERRAIN);

        event.addListener(modeToggle);
        event.addListener(resetButton);
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (mode == OverlayMode.TERRAIN || !isMapAtlasesScreen(event.getScreen())) return;
        if (event.getButton() == 0 && isInsideMap(event.getScreen(), event.getMouseX(), event.getMouseY())) {
            dragging = true;
            dragStartMouseX = event.getMouseX();
            dragStartMouseY = event.getMouseY();
            dragStartPanX = panOffsetChunksX;
            dragStartPanZ = panOffsetChunksZ;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMouseDragged(ScreenEvent.MouseDragged.Pre event) {
        if (!dragging || mode == OverlayMode.TERRAIN || !isMapAtlasesScreen(event.getScreen())) return;
        double dxPx = event.getMouseX() - dragStartMouseX;
        double dyPx = event.getMouseY() - dragStartMouseY;
        panOffsetChunksX = dragStartPanX - (dxPx / tilePx);
        panOffsetChunksZ = dragStartPanZ - (dyPx / tilePx);
        requestVisibleArea(false);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (dragging && event.getButton() == 0) {
            dragging = false;
            if (mode != OverlayMode.TERRAIN && isMapAtlasesScreen(event.getScreen())) {
                requestVisibleArea(false);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (mode == OverlayMode.TERRAIN || !isMapAtlasesScreen(event.getScreen())) return;
        if (!isInsideMap(event.getScreen(), event.getMouseX(), event.getMouseY())) return;

        int delta = event.getScrollDelta() > 0 ? 2 : -2;
        int newTilePx = Math.max(MIN_TILE_PX, Math.min(MAX_TILE_PX, tilePx + delta));
        if (newTilePx != tilePx) {
            tilePx = newTilePx;
            requestVisibleArea(false);
        }
        event.setCanceled(true);
    }

    private static void requestVisibleArea(boolean force) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ChunkPos playerPos = mc.player.chunkPosition();
        int centerX = playerPos.x + (int) Math.round(panOffsetChunksX);
        int centerZ = playerPos.z + (int) Math.round(panOffsetChunksZ);
        int radius = Math.min(16, (MAP_SIZE / (tilePx * 2)) + 2);

        if (!force &&
            centerX == lastRequestedChunkX &&
            centerZ == lastRequestedChunkZ &&
            radius == lastRequestedRadius) {
            return;
        }

        lastRequestedChunkX = centerX;
        lastRequestedChunkZ = centerZ;
        lastRequestedRadius = radius;

        ModNetwork.sendToServer(new RequestGeologyPacket(centerX, centerZ, radius));
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (mode == OverlayMode.TERRAIN) return;
        Screen screen = event.getScreen();
        if (!isMapAtlasesScreen(screen)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        GuiGraphics gg = event.getGuiGraphics();
        int left = mapLeft(screen);
        int top = mapTop(screen);

        ChunkPos playerPos = mc.player.chunkPosition();
        int centerX = playerPos.x + (int) Math.round(panOffsetChunksX);
        int centerZ = playerPos.z + (int) Math.round(panOffsetChunksZ);
        int radius = (MAP_SIZE / (tilePx * 2)) + 1;

        gg.fill(left - 2, top - 2, left + MAP_SIZE + 2, top + MAP_SIZE + 2, 0xEE1E1A16);
        gg.enableScissor(left, top, left + MAP_SIZE, top + MAP_SIZE);

        Set<String> visibleRocks = new LinkedHashSet<>();
        ChunkGeology hovered = null;

        int originX = left + (MAP_SIZE / 2) - (tilePx / 2);
        int originY = top + (MAP_SIZE / 2) - (tilePx / 2);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int cx = centerX + dx;
                int cz = centerZ + dz;
                ChunkGeology g = ClientGeologyCache.get(cx, cz);

                int x0 = originX + dx * tilePx;
                int y0 = originY + dz * tilePx;
                int color = 0x66302B26;

                if (g != null) {
                    color = switch (mode) {
                        case GEOLOGY -> GeologyPalette.colorFor(g.topRockId());
                        case TEMPERATURE -> ClimatePalette.colorForTemperature(g.avgTempC());
                        case RAINFALL -> ClimatePalette.colorForRainfall(g.rainfallMm());
                        default -> color;
                    };
                    visibleRocks.add(g.topRockId());
                }

                gg.fill(x0, y0, x0 + tilePx, y0 + tilePx, color);

                if (isInsideMap(screen, event.getMouseX(), event.getMouseY()) &&
                    event.getMouseX() >= x0 && event.getMouseX() < x0 + tilePx &&
                    event.getMouseY() >= y0 && event.getMouseY() < y0 + tilePx) {
                    hovered = g;
                }
            }
        }

        int playerPxX = originX + (playerPos.x - centerX) * tilePx + (tilePx / 2);
        int playerPxY = originY + (playerPos.z - centerZ) * tilePx + (tilePx / 2);
        gg.fill(playerPxX - 2, playerPxY - 2, playerPxX + 2, playerPxY + 2, 0xFFFF3333);

        gg.disableScissor();

        gg.drawCenteredString(
            mc.font,
            Component.translatable("gui.tfc_atlas_geology.controls"),
            left + MAP_SIZE / 2,
            top - 12,
            0xFFD8D8D8
        );

        int legendX = left + MAP_SIZE + 10;
        int legendY = top;
        if (mode == OverlayMode.GEOLOGY) {
            gg.drawString(mc.font, Component.translatable("gui.tfc_atlas_geology.legend.geology"), legendX, legendY, 0xFFFFFFFF);
            legendY += 12;
            int shown = 0;
            for (String rockId : visibleRocks) {
                if (shown >= 14) break;
                gg.fill(legendX, legendY + 1, legendX + 8, legendY + 9, GeologyPalette.colorFor(rockId));
                gg.drawString(mc.font, GeologyPalette.prettyName(rockId), legendX + 12, legendY, 0xFFEAEAEA);
                legendY += 11;
                shown++;
            }
        } else if (mode == OverlayMode.TEMPERATURE) {
            gg.drawString(mc.font, Component.translatable("gui.tfc_atlas_geology.legend.temperature"), legendX, legendY, 0xFFFFFFFF);
            drawScaleBar(gg, mc, legendX, legendY + 12, new String[]{"35°C", "20°C", "5°C", "-20°C"},
                i -> ClimatePalette.colorForTemperature(35.0f - (i / 48.0f) * 55.0f));
        } else if (mode == OverlayMode.RAINFALL) {
            gg.drawString(mc.font, Component.translatable("gui.tfc_atlas_geology.legend.rainfall"), legendX, legendY, 0xFFFFFFFF);
            drawScaleBar(gg, mc, legendX, legendY + 12, new String[]{"500+", "330", "165", "0"},
                i -> ClimatePalette.colorForRainfall(500.0f - (i / 48.0f) * 500.0f));
        }

        if (hovered != null) {
            String tempStr = String.format(Locale.ROOT, "%.1f °C", hovered.avgTempC());
            String rainStr = String.format(Locale.ROOT, "%.0f mm", hovered.rainfallMm());
            List<Component> lines = List.of(
                Component.literal(GeologyPalette.prettyName(hovered.topRockId()) + " (" + GeologyPalette.categoryFor(hovered.topRockId()) + ")"),
                Component.literal("Mid: " + GeologyPalette.prettyName(hovered.middleRockId()) + " | Deep: " + GeologyPalette.prettyName(hovered.bottomRockId())),
                Component.literal("Avg Temp: " + tempStr + " | Rain: " + rainStr),
                Component.literal("Chunk: " + hovered.chunkX() + ", " + hovered.chunkZ())
            );
            gg.renderComponentTooltip(mc.font, lines, event.getMouseX(), event.getMouseY());
        }
    }

    @FunctionalInterface
    private interface IntColorSupplier {
        int get(int step);
    }

    private static void drawScaleBar(GuiGraphics gg, Minecraft mc, int x, int y, String[] labels, IntColorSupplier supplier) {
        int height = 48;
        for (int i = 0; i < height; i++) {
            gg.fill(x, y + i, x + 10, y + i + 1, supplier.get(i));
        }
        int[] offsets = {0, 14, 28, 42};
        for (int i = 0; i < labels.length; i++) {
            gg.drawString(mc.font, labels[i], x + 14, y + offsets[i], 0xFFEAEAEA);
        }
    }
}
