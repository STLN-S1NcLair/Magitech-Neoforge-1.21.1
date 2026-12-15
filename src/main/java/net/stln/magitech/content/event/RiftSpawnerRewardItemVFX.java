package net.stln.magitech.content.event;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.stln.magitech.Magitech;
import net.stln.magitech.effect.visual.TrailRenderHelper;
import net.stln.magitech.effect.visual.preset.PointVFX;
import net.stln.magitech.effect.visual.preset.TrailVFX;
import net.stln.magitech.effect.visual.spawner.SquareParticles;
import net.stln.magitech.effect.visual.trail.TrailData;
import net.stln.magitech.effect.visual.trail.TrailRenderer;
import net.stln.magitech.feature.element.Element;
import team.lodestar.lodestone.systems.rendering.trail.TrailPoint;
import team.lodestar.lodestone.systems.rendering.trail.TrailPointBuilder;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@EventBusSubscriber(modid = Magitech.MOD_ID, value = Dist.CLIENT)
public final class RiftSpawnerRewardItemVFX {
    private static final int PARTICLE_INTERVAL_TICKS = 2;
    private static final int MISSING_ENTITY_GRACE_TICKS = 40;
    private static final int ITEM_TRAIL_LENGTH = 16;
    private static final float ITEM_TRAIL_SCALE = 0.35F;
    private static final Map<Integer, Integer> TRACKED_ITEM_ENTITY_MISSING_TICKS = new HashMap<>();
    private static final Map<Integer, TrailData> ITEM_TRAILS = new HashMap<>();
    private static Level trackedLevel;
    private static long lastParticleTick = Long.MIN_VALUE;

    private RiftSpawnerRewardItemVFX() {
    }

    public static void track(Level level, int entityId) {
        if (level == null || Minecraft.getInstance().level != level) {
            return;
        }
        ensureLevel(level);
        TRACKED_ITEM_ENTITY_MISSING_TICKS.put(entityId, 0);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            clear();
            return;
        }
        ensureLevel(level);
        long gameTime = level.getGameTime();
        if (gameTime == lastParticleTick) {
            return;
        }
        lastParticleTick = gameTime;

        Iterator<Map.Entry<Integer, Integer>> iterator = TRACKED_ITEM_ENTITY_MISSING_TICKS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> entry = iterator.next();
            Entity entity = level.getEntity(entry.getKey());
            if (!(entity instanceof ItemEntity itemEntity) || entity.isRemoved()) {
                int missingTicks = entry.getValue() + 1;
                if (missingTicks >= MISSING_ENTITY_GRACE_TICKS) {
                    iterator.remove();
                    ITEM_TRAILS.remove(entry.getKey());
                } else {
                    entry.setValue(missingTicks);
                }
                continue;
            }

            entry.setValue(0);
            Vec3 center = itemEntity.position().add(0.0D, itemEntity.getBbHeight() * 0.5D, 0.0D);
            updateItemTrail(itemEntity, level, center);
            if (Math.floorMod(gameTime + itemEntity.getId(), PARTICLE_INTERVAL_TICKS) == 0) {
                spawnItemParticle(level, center);
            }
        }
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void spawnItemParticle(Level level, Vec3 center) {
        double angle = level.getRandom().nextDouble() * Math.PI * 2.0D;
        double offset = 0.05D + level.getRandom().nextDouble() * 0.05D;
        Vec3 particleOrigin = center.add(Math.cos(angle) * offset, 0.0D, Math.sin(angle) * offset);
        PointVFX.spray(level, particleOrigin, Element.HOLLOW, SquareParticles::squareParticle,
                new Vec3(0.0D, 1.0D, 0.0D), 1, 0.025F, 0.005F);
    }

    private static void updateItemTrail(ItemEntity itemEntity, Level level, Vec3 center) {
        TrailData trailData = ITEM_TRAILS.computeIfAbsent(itemEntity.getId(), ignored -> new TrailData(
                level,
                TrailRenderHelper.defaultBuilderFunc(),
                TrailPointBuilder.create(ITEM_TRAIL_LENGTH),
                Element.HOLLOW.getPrimary(),
                Element.HOLLOW.getSecondary(),
                ITEM_TRAIL_SCALE,
                TrailVFX.PRIMARY_TRAIL_ALPHA
        ));
        TrailRenderer.updateTrail(itemEntity, trailData, new TrailPoint(center), TrailRenderer.TRAIL);
    }

    private static void ensureLevel(Level level) {
        if (trackedLevel != level) {
            TRACKED_ITEM_ENTITY_MISSING_TICKS.clear();
            ITEM_TRAILS.clear();
            trackedLevel = level;
            lastParticleTick = Long.MIN_VALUE;
        }
    }

    private static void clear() {
        TRACKED_ITEM_ENTITY_MISSING_TICKS.clear();
        ITEM_TRAILS.clear();
        trackedLevel = null;
        lastParticleTick = Long.MIN_VALUE;
    }
}
