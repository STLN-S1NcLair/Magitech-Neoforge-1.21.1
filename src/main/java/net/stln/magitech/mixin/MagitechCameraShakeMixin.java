package net.stln.magitech.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.stln.magitech.core.api.vfx.camera.CameraShakeClientHandler;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * カメラ設定後に振動オフセットを適用します。
 * Applies shake offsets after camera setup.
 */
@Mixin(Camera.class)
public abstract class MagitechCameraShakeMixin {
    @Shadow
    protected abstract void setRotation(float yRot, float xRot, float roll);

    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Inject(method = "setup", at = @At("TAIL"))
    @Unique
    private void magitech$applyShake(
            BlockGetter level,
            Entity entity,
            boolean detached,
            boolean thirdPersonReverse,
            float partialTick,
            CallbackInfo callbackInfo
    ) {
        Camera camera = (Camera) (Object) this;
        CameraShakeClientHandler.ShakeOffset offset = CameraShakeClientHandler.sample(camera, partialTick);
        if (offset.yaw() == 0.0D && offset.pitch() == 0.0D && offset.roll() == 0.0D
                && offset.translationX() == 0.0D && offset.translationY() == 0.0D) {
            return;
        }

        this.setRotation(
                camera.getYRot() + (float) offset.yaw(),
                camera.getXRot() + (float) offset.pitch(),
                camera.getRoll() + (float) offset.roll()
        );

        Vector3f left = camera.getLeftVector();
        Vector3f up = camera.getUpVector();
        Vec3 translation = new Vec3(left.x(), left.y(), left.z()).scale(offset.translationX())
                .add(new Vec3(up.x(), up.y(), up.z()).scale(offset.translationY()));
        if (translation.lengthSqr() > 0.0D) {
            this.setPosition(camera.getPosition().add(translation));
        }
    }
}
