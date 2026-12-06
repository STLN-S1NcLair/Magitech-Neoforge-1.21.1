package net.stln.magitech.content.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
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
    private static final Vec3 UP = new Vec3(0.0D, 1.0D, 0.0D);
    private static final long CACHE_REFRESH_TICKS = 10L;
    private static final long LAYOUT_SEED = 0x4D41474954454348L;
    private static final double SIZE_PULSE_PERIOD_TICKS = 160.0D;
    private static final double POSITION_DRIFT_PERIOD_TICKS = 320.0D;
    private static final int TILE_COUNT = 20;
    private static final int FLOATING_TILE_COUNT = 7;
    private static final int CHUNK_SEARCH_RADIUS = 9;
    private static final double MAX_RENDER_DISTANCE_SQUARED = 128.0D * 128.0D;
    private static final PortalSurfaceSettings SETTINGS = PortalSurfaceSettings.builder()
            .element(Element.HOLLOW)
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
            Vec3 center = new Vec3(pos.getX() + 0.5D, pos.getY() + 3.5D, pos.getZ() + 0.5D);
            if (camera.getPosition().distanceToSqr(center) <= MAX_RENDER_DISTANCE_SQUARED) {
                visibleSpawners.add(spawner);
            }
        }

        for (int atlasSlot = 0; atlasSlot < visibleSpawners.size(); atlasSlot++) {
            RiftSpawnerBlockEntity spawner = visibleSpawners.get(atlasSlot);
            BlockPos pos = spawner.getBlockPos();
            Vec3 center = new Vec3(pos.getX() + 0.5D, pos.getY() + 3.5D, pos.getZ() + 0.5D);

            PortalShapeAnimation animation = SHAPE_ANIMATIONS.computeIfAbsent(
                    pos.asLong(), key -> new PortalShapeAnimation(createLayouts(layoutSeed(level, pos))));
            animation.refresh(gameTime, partialTick);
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
                    if (blockEntity instanceof RiftSpawnerBlockEntity spawner) {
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

    private static PortalSurfaceShape shapeAt(double gameTick, TileLayout[] tileLayouts) {
        double sizePhase = cyclePhase(gameTick, SIZE_PULSE_PERIOD_TICKS);
        double driftPhase = cyclePhase(gameTick, POSITION_DRIFT_PERIOD_TICKS);
        PortalSurfaceShape.Builder builder = PortalSurfaceShape.builder()
                .rectangle(0.0F, 0.0F, 2.0F, 3.0F);
        for (int index = 0; index < TILE_COUNT; index++) {
            TileLayout tile = tileLayouts[index];
            double tileSizePhase = sizePhase + tile.phase();
            double tileDriftPhase = driftPhase + tile.phase();
            float centerX = tile.centerX() + tile.driftX() * (float) Math.sin(tileDriftPhase);
            float centerY = tile.centerY() + tile.driftY() * (float) Math.sin(tileDriftPhase + 1.7D);
            float size = tile.baseSize() * (1.0F + tile.sizeAmplitude() * (float) Math.sin(tileSizePhase));
            builder.rectangle(centerX, centerY, size, size);
        }
        return builder.renderBounds(-3.0F, -3.5F, 3.0F, 3.5F).build();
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
            float size = randomRange(random, 0.34F, 0.42F);
            float gap = randomRange(random, 0.65F, 0.85F);
            float tangent = side < 2
                    ? randomRange(random, -1.12F, 1.12F)
                    : randomRange(random, -0.62F, 0.62F);
            float radialDistance = size * 0.5F + gap;
            float centerX;
            float centerY;
            switch (side) {
                case 0 -> {
                    centerX = -1.0F - radialDistance;
                    centerY = tangent;
                }
                case 1 -> {
                    centerX = 1.0F + radialDistance;
                    centerY = tangent;
                }
                case 2 -> {
                    centerX = tangent;
                    centerY = -1.5F - radialDistance;
                }
                default -> {
                    centerX = tangent;
                    centerY = 1.5F + radialDistance;
                }
            }
            tiles[tile] = new TileLayout(centerX, centerY, size, 0.15F,
                    randomRange(random, 0.0F, (float) (Math.PI * 2.0D)),
                    randomRange(random, 0.0F, 0.018F), randomRange(random, 0.0F, 0.018F));
        }

        for (int tile = FLOATING_TILE_COUNT; tile < FLOATING_TILE_COUNT + 10; tile++) {
            int side = tile & 3;
            float inwardOffset = randomRange(random, 0.20F, 0.58F);
            float size = randomRange(random, Math.max(1.15F, (2.0F * inwardOffset + 0.18F) / 0.88F), 1.85F);
            float tangent = side < 2
                    ? randomRange(random, -1.22F, 1.22F)
                    : randomRange(random, -0.72F, 0.72F);
            float centerX;
            float centerY;
            switch (side) {
                case 0 -> {
                    centerX = -1.0F + inwardOffset;
                    centerY = tangent;
                }
                case 1 -> {
                    centerX = 1.0F - inwardOffset;
                    centerY = tangent;
                }
                case 2 -> {
                    centerX = tangent;
                    centerY = -1.5F + inwardOffset;
                }
                default -> {
                    centerX = tangent;
                    centerY = 1.5F - inwardOffset;
                }
            }
            tiles[tile] = new TileLayout(centerX, centerY, size, 0.12F,
                    randomRange(random, 0.0F, (float) (Math.PI * 2.0D)),
                    randomRange(random, 0.0F, 0.018F), randomRange(random, 0.0F, 0.018F));
        }

        for (int tile = FLOATING_TILE_COUNT + 10; tile < TILE_COUNT; tile++) {
            int side = tile & 3;
            float size = randomRange(random, 0.72F, 0.96F);
            float gap = randomRange(random, 0.08F, 0.24F);
            float tangent = side < 2
                    ? randomRange(random, -1.12F, 1.12F)
                    : randomRange(random, -0.62F, 0.62F);
            float radialDistance = size * 0.5F + gap;
            float centerX;
            float centerY;
            switch (side) {
                case 0 -> {
                    centerX = -1.0F - radialDistance;
                    centerY = tangent;
                }
                case 1 -> {
                    centerX = 1.0F + radialDistance;
                    centerY = tangent;
                }
                case 2 -> {
                    centerX = tangent;
                    centerY = -1.5F - radialDistance;
                }
                default -> {
                    centerX = tangent;
                    centerY = 1.5F + radialDistance;
                }
            }
            tiles[tile] = new TileLayout(centerX, centerY, size, 0.14F,
                    randomRange(random, 0.0F, (float) (Math.PI * 2.0D)),
                    randomRange(random, 0.0F, 0.018F), randomRange(random, 0.0F, 0.018F));
        }

        return tiles;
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
                              double phase, float driftX, float driftY) {
    }

    private static final class PortalShapeAnimation {
        private final TileLayout[] tileLayouts;
        private long cachedTick = Long.MIN_VALUE;
        private float cachedPartialTick = Float.NaN;
        private PortalSurfaceShape previousTickShape;
        private PortalSurfaceShape currentTickShape;
        private PortalSurfaceShape interpolatedShape;

        private PortalShapeAnimation(TileLayout[] tileLayouts) {
            this.tileLayouts = tileLayouts;
        }

        private void refresh(long gameTime, float partialTick) {
            if (cachedTick != gameTime || previousTickShape == null || currentTickShape == null) {
                previousTickShape = shapeAt(gameTime, tileLayouts);
                currentTickShape = shapeAt(gameTime + 1L, tileLayouts);
                cachedTick = gameTime;
                cachedPartialTick = Float.NaN;
            }
            if (Float.compare(cachedPartialTick, partialTick) != 0 || interpolatedShape == null) {
                interpolatedShape = shapeAt((double) gameTime + partialTick, tileLayouts);
                cachedPartialTick = partialTick;
            }
        }
    }
}
