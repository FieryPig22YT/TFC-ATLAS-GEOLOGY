package com.example.tfcatlasgeology.geology;

import net.dries007.tfc.util.climate.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class GeologySampler {
    private GeologySampler() {}

    public static ChunkGeology sample(ServerLevel level, ChunkPos pos) {
        int x = pos.getMiddleBlockX();
        int z = pos.getMiddleBlockZ();
        int surfaceY = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);

        String top = findRockName(level, x, Math.max(level.getMinBuildHeight(), surfaceY - 12), z);
        String mid = findRockName(level, x, Math.max(level.getMinBuildHeight(), surfaceY - 45), z);
        String bot = findRockName(level, x, Math.max(level.getMinBuildHeight(), level.getMinBuildHeight() + 16), z);

        BlockPos surfacePos = new BlockPos(x, Math.max(level.getMinBuildHeight(), surfaceY), z);
        float avgTempC = Climate.getAverageTemperature(level, surfacePos);
        float rainfallMm = Climate.getRainfall(level, surfacePos);

        return new ChunkGeology(pos.x, pos.z, top, mid, bot, avgTempC, rainfallMm);
    }

    private static String findRockName(ServerLevel level, int x, int startY, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, startY, z);
        int minY = level.getMinBuildHeight();

        for (int y = startY; y >= minY; y -= 2) {
            cursor.setY(y);
            BlockState state = level.getBlockState(cursor);
            String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();

            if (path.startsWith("rock/raw/")) {
                return path.substring("rock/raw/".length());
            }
        }
        return "unknown";
    }
}
