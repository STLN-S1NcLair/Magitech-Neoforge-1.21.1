package net.stln.magitech.content.network;

import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.stln.magitech.content.event.RiftSpawnerRewardItemVFX;

public final class RiftSpawnerRewardVFXPayloadHandler {
    private RiftSpawnerRewardVFXPayloadHandler() {
    }

    public static void handle(RiftSpawnerRewardVFXPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist != Dist.CLIENT) {
                return;
            }
            Level level = context.player().level();
            RiftSpawnerRewardItemVFX.track(level, payload.entityId());
        });
    }
}
