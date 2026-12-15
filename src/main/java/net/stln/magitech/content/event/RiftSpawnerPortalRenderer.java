package net.stln.magitech.content.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.RiftSpawnerBlock;
import net.stln.magitech.content.block.block_entity.RiftSpawnerBlockEntity;
import net.stln.magitech.core.api.vfx.PortalSurfaceRenderer;
import net.stln.magitech.core.api.vfx.PortalSurfaceSettings;
import net.stln.magitech.core.api.vfx.PortalSurfaceShape;
import net.stln.magitech.feature.element.Element;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = Magitech.MOD_ID, value = Dist.CLIENT)
public final class RiftSpawnerPortalRenderer {
    private static final Vec3 RIGHT = new Vec3(1.0D, 0.0D, 0.0D);
    private static final Vec3 UP = new Vec3(0.0D, 0.0D, -1.0D);
    private static final long CACHE_REFRESH_TICKS = 10L;
    private static final long LAYOUT_SEED = 0x4D41474954454348L;
    private static final double SIZE_PULSE_PERIOD_TICKS = 160.0D;
    private static final double POSITION_DRIFT_PERIOD_TICKS = 320.0D;
    private static final int MAX_TILE_START_DELAY_TICKS = 8;
    private static final float PORTAL_LAYOUT_SCALE = 0.5F;
    private static final float PORTAL_HALF_EXTENT = 0.75F;
    private static final float PORTAL_RENDER_HALF_EXTENT = 3.5F;
    private static final float MIN_RENDERABLE_TILE_SIZE = 0.0001F;
    private static final int SPAWN_PATCH_OPEN_TICKS = 40;
    private static final int TILE_COUNT = 20;
    private static final int FLOATING_TILE_COUNT = 7;
    private static final int CHUNK_SEARCH_RADIUS = 9;
    private static final double MAX_RENDER_DISTANCE_SQUARED = 128.0D * 128.0D;
    private static final PortalSurfaceSettings SETTINGS = PortalSurfaceSettings.builder()
            .element(Element.HOLLOW)
            .surfaceOffset(0.0F)
            .build();

    private static Level cachedLevel;
    private static long cachedSpawnerTick = Long.MIN_VALUE;
    private static int cachedChunkX = Integer.MIN_VALUE;
    private static int cachedChunkZ = Integer.MIN_VALUE;
    private static List<RiftSpawnerBlockEntity> cachedSpawners = List.of();
    private static final Map<Long, PortalShapeAnimation> SHAPE_ANIMATIONS = new HashMap<>();

    private RiftSpawnerPortalRenderer() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            resetCaches();
            return;
        }

        Camera camera = minecraft.gameRenderer.getMainCamera();
        long gameTime = level.getGameTime();
        float partialTick = Math.max(0.0F, Math.min(1.0F,
                event.getPartialTick().getGameTimeDeltaPartialTick(false)));
        refreshSpawners(level, camera.getPosition(), gameTime);

        PoseStack poseStack = event.getPoseStack();
        var buffers = minecraft.renderBuffers().bufferSource();
        List<RiftSpawnerBlockEntity> visibleSpawners = new ArrayList<>();
        for (RiftSpawnerBlockEntity spawner : cachedSpawners) {
            if (spawner.isRemoved() || spawner.getLevel() != level) {
                continue;
            }
            BlockPos pos = spawner.getBlockPos();
            Vec3 center = new Vec3(pos.getX() + 0.5D, pos.getY() + 0.001D, pos.getZ() + 0.5D);
            boolean includeMainPortal = spawner.shouldRenderMainPortal(partialTick);
            List<RiftSpawnerBlockEntity.ClientPortalPatch> patches = spawner.getClientPortalPatches();
            boolean hasPortalPatch = patches.stream().anyMatch(patch ->
                    RiftSpawnerBlockEntity.getPortalPatchScale(patch, gameTime + partialTick) > 0.0001F);
            if ((includeMainPortal && spawner.getPortalGrowthProgress(partialTick) > 0.0F || hasPortalPatch)
                    && camera.getPosition().distanceToSqr(center) <= MAX_RENDER_DISTANCE_SQUARED) {
                visibleSpawners.add(spawner);
            }
        }

        for (int atlasSlot = 0; atlasSlot < visibleSpawners.size(); atlasSlot++) {
            RiftSpawnerBlockEntity spawner = visibleSpawners.get(atlasSlot);
            BlockPos pos = spawner.getBlockPos();
            Vec3 center = new Vec3(pos.getX() + 0.5D, pos.getY() + 0.001D, pos.getZ() + 0.5D);

            PortalShapeAnimation animation = SHAPE_ANIMATIONS.computeIfAbsent(
                    pos.asLong(), key -> new PortalShapeAnimation(createLayouts(layoutSeed(level, pos))));
            boolean includeMainPortal = spawner.shouldRenderMainPortal(partialTick);
            List<RiftSpawnerBlockEntity.ClientPortalPatch> portalPatches = spawner.getClientPortalPatches();
            animation.refresh(
                    gameTime,
                    partialTick,
                    includeMainPortal ? spawner.getPortalGrowthProgress(0.0F) : 0.0F,
                    includeMainPortal ? spawner.getPortalGrowthProgress(1.0F) : 0.0F,
                    includeMainPortal ? spawner.getPortalGrowthProgress(partialTick) : 0.0F,
                    includeMainPortal,
                    portalPatches,
                    pos
            );
            PortalSurfaceRenderer.renderInterpolatedAtlas(
                    poseStack,
                    buffers,
                    camera,
                    center,
                    RIGHT,
                    UP,
                    animation.previousTickShape,
                    animation.currentTickShape,
                    animation.interpolatedShape,
                    partialTick,
                    SETTINGS,
                    atlasSlot,
                    visibleSpawners.size()
            );
        }
    }

    private static void refreshSpawners(Level level, Vec3 cameraPosition, long gameTime) {
        int chunkX = BlockPos.containing(cameraPosition).getX() >> 4;
        int chunkZ = BlockPos.containing(cameraPosition).getZ() >> 4;
        if (cachedLevel == level
                && gameTime >= cachedSpawnerTick
                && gameTime - cachedSpawnerTick < CACHE_REFRESH_TICKS
                && chunkX == cachedChunkX
                && chunkZ == cachedChunkZ) {
            return;
        }

        List<RiftSpawnerBlockEntity> foundSpawners = new ArrayList<>();
        for (int x = chunkX - CHUNK_SEARCH_RADIUS; x <= chunkX + CHUNK_SEARCH_RADIUS; x++) {
            for (int z = chunkZ - CHUNK_SEARCH_RADIUS; z <= chunkZ + CHUNK_SEARCH_RADIUS; z++) {
                ChunkAccess chunk = level.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) {
                    continue;
                }
                if (!(chunk instanceof LevelChunk levelChunk)) {
                    continue;
                }
                for (var blockEntity : levelChunk.getBlockEntities().values()) {
                    if (blockEntity instanceof RiftSpawnerBlockEntity spawner
                            && spawner.getBlockState().getValue(RiftSpawnerBlock.HALF) == DoubleBlockHalf.LOWER) {
                        foundSpawners.add(spawner);
                    }
                }
            }
        }

        if (cachedLevel != level) {
            SHAPE_ANIMATIONS.clear();
        }
        foundSpawners.sort(Comparator.comparingLong(spawner -> spawner.getBlockPos().asLong()));
        Set<Long> foundPositions = new HashSet<>();
        for (RiftSpawnerBlockEntity spawner : foundSpawners) {
            foundPositions.add(spawner.getBlockPos().asLong());
        }
        SHAPE_ANIMATIONS.keySet().retainAll(foundPositions);
        cachedLevel = level;
        cachedSpawnerTick = gameTime;
        cachedChunkX = chunkX;
        cachedChunkZ = chunkZ;
        cachedSpawners = List.copyOf(foundSpawners);
    }

    private static PortalSurfaceShape shapeAt(double gameTick, TileLayout[] tileLayouts, float growthScale,
                                              boolean includeMainPortal,
                                              List<RiftSpawnerBlockEntity.ClientPortalPatch> portalPatches,
                                              BlockPos spawnerPos,
                                              Map<java.util.UUID, TileLayout[]> patchTileLayouts) {
        float progress = clampProgress(growthScale);
        float baseScale = Math.max(easeOutCubic(progress), 0.0001F);
        double sizePhase = cyclePhase(gameTick, SIZE_PULSE_PERIOD_TICKS);
        double driftPhase = cyclePhase(gameTick, POSITION_DRIFT_PERIOD_TICKS);
        PortalSurfaceShape.Builder builder = PortalSurfaceShape.builder();
        float renderExtent = PORTAL_RENDER_HALF_EXTENT;
        boolean hasRectangle = false;
        if (includeMainPortal) {
            builder.rectangle(0.0F, 0.0F, 1.5F * baseScale, 1.5F * baseScale);
            hasRectangle = true;
            for (int index = 0; index < TILE_COUNT; index++) {
                TileLayout tile = tileLayouts[index];
                double tileSizePhase = sizePhase + tile.phase();
                double tileDriftPhase = driftPhase + tile.phase();
                float targetX = tile.centerX() + tile.driftX() * (float) Math.sin(tileDriftPhase);
                float targetY = tile.centerY() + tile.driftY() * (float) Math.sin(tileDriftPhase + 1.7D);
                float tileProgressStart = tile.startDelayTicks() / (float) RiftSpawnerBlockEntity.PORTAL_GROW_TICKS;
                float tileProgress = easeOutCubic(clampProgress(
                        (progress - tileProgressStart) / (1.0F - tileProgressStart)));
                if (tileProgress <= 0.0F) {
                    continue;
                }
                float centerX = lerp(tile.startX(), targetX, tileProgress);
                float centerY = lerp(tile.startY(), targetY, tileProgress);
                float size = tile.baseSize()
                        * (1.0F + tile.sizeAmplitude() * (float) Math.sin(tileSizePhase)) * tileProgress;
                addRenderableTile(builder, centerX, centerY, size);
            }
        }
        for (RiftSpawnerBlockEntity.ClientPortalPatch patch : portalPatches) {
            float scale = RiftSpawnerBlockEntity.getPortalPatchScale(patch, gameTick);
            if (scale <= 0.0001F) {
                continue;
            }
            float centerX = (float) (patch.worldX() - (spawnerPos.getX() + 0.5D));
            float centerY = (float) - (patch.worldZ() - (spawnerPos.getZ() + 0.5D));
            float size = 1.5F * scale;
            builder.rectangle(centerX, centerY, size, size);
            hasRectangle = true;

            TileLayout[] patchTiles = patchTileLayouts.computeIfAbsent(
                    patch.id(), id -> createLayouts(id.getMostSignificantBits() ^ id.getLeastSignificantBits()));
            for (TileLayout tile : patchTiles) {
                double tileSizePhase = sizePhase + tile.phase();
                double tileDriftPhase = driftPhase + tile.phase();
                float targetX = centerX + tile.centerX() + tile.driftX() * (float) Math.sin(tileDriftPhase);
                float targetY = centerY + tile.centerY() + tile.driftY() * (float) Math.sin(tileDriftPhase + 1.7D);
                float tileProgressStart = tile.startDelayTicks() / (float) SPAWN_PATCH_OPEN_TICKS;
                float tileProgress = easeOutCubic(clampProgress(
                        (scale - tileProgressStart) / (1.0F - tileProgressStart)));
                if (tileProgress <= 0.0F) {
                    continue;
                }
                float tileCenterX = lerp(centerX + tile.startX(), targetX, tileProgress);
                float tileCenterY = lerp(centerY + tile.startY(), targetY, tileProgress);
                float tileSize = tile.baseSize()
                        * (1.0F + tile.sizeAmplitude() * (float) Math.sin(tileSizePhase)) * tileProgress;
                addRenderableTile(builder, tileCenterX, tileCenterY, tileSize);
            }
        }
        if (!hasRectangle) {
            builder.rectangle(0.0F, 0.0F, 0.0001F, 0.0001F);
        }
        return builder.renderBounds(-renderExtent, -renderExtent, renderExtent, renderExtent).build();
    }

    private static void addRenderableTile(PortalSurfaceShape.Builder builder, float centerX, float centerY, float size) {
        if (!Float.isFinite(centerX) || !Float.isFinite(centerY)
                || !Float.isFinite(size) || size < MIN_RENDERABLE_TILE_SIZE) {
            return;
        }
        float halfSize = size * 0.5F;
        float minX = centerX - halfSize;
        float minY = centerY - halfSize;
        float maxX = centerX + halfSize;
        float maxY = centerY + halfSize;
        if (!Float.isFinite(minX) || !Float.isFinite(minY)
                || !Float.isFinite(maxX) || !Float.isFinite(maxY)
                || minX >= maxX || minY >= maxY) {
            return;
        }
        builder.rectangle(centerX, centerY, size, size);
    }

    private static TileLayout[] createLayouts(long seed) {
        Random random = new Random(seed);
        TileLayout[] tiles = new TileLayout[TILE_COUNT];

        int[] floatingSides = {0, 1, 2, 3, 0, 1, 2};
        for (int index = floatingSides.length - 1; index > 0; index--) {
            int swapIndex = random.nextInt(index + 1);
            int side = floatingSides[index];
            floatingSides[index] = floatingSides[swapIndex];
            floatingSides[swapIndex] = side;
        }

        for (int tile = 0; tile < FLOATING_TILE_COUNT; tile++) {
            int side = floatingSides[tile];
            float size = randomRange(random, 0.34F, 0.42F) * PORTAL_LAYOUT_SCALE;
            float gap = randomRange(random, 0.65F, 0.85F) * PORTAL_LAYOUT_SCALE;
            float tangent = randomRange(random, -1.12F, 1.12F) * PORTAL_LAYOUT_SCALE;
            float radialDistance = size * 0.5F + gap;
            float centerX;
            float centerY;
            switch (side) {
                case 0 -> {
                    centerX = -PORTAL_HALF_EXTENT - radialDistance;
                    centerY = tangent;
                }
                case 1 -> {
                    centerX = PORTAL_HALF_EXTENT + radialDistance;
                    centerY = tangent;
                }
                case 2 -> {
                    centerX = tangent;
                    centerY = -PORTAL_HALF_EXTENT - radialDistance;
                }
                default -> {
                    centerX = tangent;
                    centerY = PORTAL_HALF_EXTENT + radialDistance;
                }
            }
            tiles[tile] = createTileLayout(centerX, centerY, size, 0.15F,
                    randomRange(random, 0.0F, (float) (Math.PI * 2.0D)),
                    randomRange(random, 0.0F, 0.018F) * PORTAL_LAYOUT_SCALE,
                    randomRange(random, 0.0F, 0.018F) * PORTAL_LAYOUT_SCALE, random);
        }

        for (int tile = FLOATING_TILE_COUNT; tile < FLOATING_TILE_COUNT + 10; tile++) {
            int side = tile & 3;
            float unscaledInwardOffset = randomRange(random, 0.20F, 0.58F);
            float size = randomRange(random,
                    Math.max(1.15F, (2.0F * unscaledInwardOffset + 0.18F) / 0.88F), 1.85F)
                    * PORTAL_LAYOUT_SCALE;
            float inwardOffset = unscaledInwardOffset * PORTAL_LAYOUT_SCALE;
            float tangent = randomRange(random, -1.22F, 1.22F) * PORTAL_LAYOUT_SCALE;
            float centerX;
            float centerY;
            switch (side) {
                case 0 -> {
                    centerX = -PORTAL_HALF_EXTENT + inwardOffset;
                    centerY = tangent;
                }
                case 1 -> {
                    centerX = PORTAL_HALF_EXTENT - inwardOffset;
                    centerY = tangent;
                }
                case 2 -> {
                    centerX = tangent;
                    centerY = -PORTAL_HALF_EXTENT + inwardOffset;
                }
                default -> {
                    centerX = tangent;
                    centerY = PORTAL_HALF_EXTENT - inwardOffset;
                }
            }
            tiles[tile] = createTileLayout(centerX, centerY, size, 0.12F,
                    randomRange(random, 0.0F, (float) (Math.PI * 2.0D)),
                    randomRange(random, 0.0F, 0.018F) * PORTAL_LAYOUT_SCALE,
                    randomRange(random, 0.0F, 0.018F) * PORTAL_LAYOUT_SCALE, random);
        }

        for (int tile = FLOATING_TILE_COUNT + 10; tile < TILE_COUNT; tile++) {
            int side = tile & 3;
            float size = randomRange(random, 0.72F, 0.96F) * PORTAL_LAYOUT_SCALE;
            float gap = randomRange(random, 0.08F, 0.24F) * PORTAL_LAYOUT_SCALE;
            float tangent = randomRange(random, -1.12F, 1.12F) * PORTAL_LAYOUT_SCALE;
            float radialDistance = size * 0.5F + gap;
            float centerX;
            float centerY;
            switch (side) {
                case 0 -> {
                    centerX = -PORTAL_HALF_EXTENT - radialDistance;
                    centerY = tangent;
                }
                case 1 -> {
                    centerX = PORTAL_HALF_EXTENT + radialDistance;
                    centerY = tangent;
                }
                case 2 -> {
                    centerX = tangent;
                    centerY = -PORTAL_HALF_EXTENT - radialDistance;
                }
                default -> {
                    centerX = tangent;
                    centerY = PORTAL_HALF_EXTENT + radialDistance;
                }
            }
            tiles[tile] = createTileLayout(centerX, centerY, size, 0.14F,
                    randomRange(random, 0.0F, (float) (Math.PI * 2.0D)),
                    randomRange(random, 0.0F, 0.018F) * PORTAL_LAYOUT_SCALE,
                    randomRange(random, 0.0F, 0.018F) * PORTAL_LAYOUT_SCALE, random);
        }

        return tiles;
    }

    private static TileLayout createTileLayout(float centerX, float centerY, float size, float sizeAmplitude,
                                               double phase, float driftX, float driftY, Random random) {
        double startAngle = randomRange(random, 0.0F, (float) (Math.PI * 2.0D));
        float startRadius = randomRange(random, 0.0F, 0.08F);
        float startX = (float) Math.cos(startAngle) * startRadius;
        float startY = (float) Math.sin(startAngle) * startRadius;
        int startDelayTicks = random.nextInt(MAX_TILE_START_DELAY_TICKS + 1);
        return new TileLayout(centerX, centerY, size, sizeAmplitude, phase, driftX, driftY,
                startX, startY, startDelayTicks);
    }

    private static float lerp(float start, float end, float progress) {
        return start + (end - start) * progress;
    }

    private static float clampProgress(float progress) {
        return Math.max(0.0F, Math.min(1.0F, progress));
    }

    private static float easeOutCubic(float progress) {
        float inverse = 1.0F - clampProgress(progress);
        return 1.0F - inverse * inverse * inverse;
    }

    private static double cyclePhase(double gameTick, double periodTicks) {
        double cycleTick = gameTick % periodTicks;
        return cycleTick * (Math.PI * 2.0D / periodTicks);
    }

    private static float randomRange(Random random, float minimum, float maximum) {
        return minimum + random.nextFloat() * (maximum - minimum);
    }

    private static long layoutSeed(Level level, BlockPos pos) {
        long seed = LAYOUT_SEED ^ pos.asLong();
        String dimension = level.dimension().location().toString();
        for (int index = 0; index < dimension.length(); index++) {
            seed = mix64(seed ^ dimension.charAt(index));
        }
        return seed;
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private static void resetCaches() {
        cachedLevel = null;
        cachedSpawnerTick = Long.MIN_VALUE;
        cachedChunkX = Integer.MIN_VALUE;
        cachedChunkZ = Integer.MIN_VALUE;
        cachedSpawners = List.of();
        SHAPE_ANIMATIONS.clear();
    }

    private record TileLayout(float centerX, float centerY, float baseSize, float sizeAmplitude,
                              double phase, float driftX, float driftY,
                              float startX, float startY, int startDelayTicks) {
    }

    private static final class PortalShapeAnimation {
        private final TileLayout[] tileLayouts;
        private long cachedTick = Long.MIN_VALUE;
        private float cachedPartialTick = Float.NaN;
        private float cachedPreviousProgress = Float.NaN;
        private float cachedCurrentProgress = Float.NaN;
        private float cachedInterpolatedProgress = Float.NaN;
        private boolean cachedIncludeMainPortal;
        private List<RiftSpawnerBlockEntity.ClientPortalPatch> cachedPortalPatches = List.of();
        private final Map<java.util.UUID, TileLayout[]> patchTileLayouts = new HashMap<>();
        private PortalSurfaceShape previousTickShape;
        private PortalSurfaceShape currentTickShape;
        private PortalSurfaceShape interpolatedShape;

        private PortalShapeAnimation(TileLayout[] tileLayouts) {
            this.tileLayouts = tileLayouts;
        }

        private void refresh(long gameTime, float partialTick, float previousProgress,
                             float currentProgress, float interpolatedProgress, boolean includeMainPortal,
                             List<RiftSpawnerBlockEntity.ClientPortalPatch> portalPatches, BlockPos spawnerPos) {
            if (cachedTick != gameTime || previousTickShape == null || currentTickShape == null
                    || Float.compare(cachedPreviousProgress, previousProgress) != 0
                    || Float.compare(cachedCurrentProgress, currentProgress) != 0
                    || cachedIncludeMainPortal != includeMainPortal
                    || !cachedPortalPatches.equals(portalPatches)) {
                patchTileLayouts.keySet().retainAll(portalPatches.stream()
                        .map(RiftSpawnerBlockEntity.ClientPortalPatch::id).collect(java.util.stream.Collectors.toSet()));
                previousTickShape = shapeAt(gameTime, tileLayouts, previousProgress,
                        includeMainPortal, portalPatches, spawnerPos, patchTileLayouts);
                currentTickShape = shapeAt(gameTime + 1L, tileLayouts, currentProgress,
                        includeMainPortal, portalPatches, spawnerPos, patchTileLayouts);
                cachedTick = gameTime;
                cachedPartialTick = Float.NaN;
                cachedPreviousProgress = previousProgress;
                cachedCurrentProgress = currentProgress;
                cachedIncludeMainPortal = includeMainPortal;
                cachedPortalPatches = List.copyOf(portalPatches);
            }
            if (Float.compare(cachedPartialTick, partialTick) != 0 || interpolatedShape == null
                    || Float.compare(cachedInterpolatedProgress, interpolatedProgress) != 0) {
                interpolatedShape = shapeAt((double) gameTime + partialTick, tileLayouts, interpolatedProgress,
                        includeMainPortal, portalPatches, spawnerPos, patchTileLayouts);
                cachedPartialTick = partialTick;
                cachedInterpolatedProgress = interpolatedProgress;
            }
        }
    }
}
