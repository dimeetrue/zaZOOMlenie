package team.laniakea.zazoomlenie.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.gen.Invoker;
import team.laniakea.zazoomlenie.ZoomState;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

@Mixin(Camera.class)
public abstract class CameraMixin {
    private static final double TOP_DOWN_CAMERA_DISTANCE = 8.0;
    private static final float TOP_DOWN_ANGLE = 45.0F;

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Invoker("getMaxZoom")
    protected abstract float zazoomlenie$getMaxZoom(float cameraDist);

    @Shadow
    protected abstract void move(float forwards, float up, float right);

    @ModifyArg(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Camera;setupPerspective(FFFFF)V",
                    remap = false
            ),
            index = 2,
            remap = false
    )
    private float zazoomlenie$applyZoom(float fov) {
        return ZoomState.applyWorldFov(fov);
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"), remap = false)
    private void zazoomlenie$applyTopDownCamera(float partialTick, CallbackInfo callback) {
        double distance = ZoomState.topDownDistance();
        if (distance <= 0.001) {
            return;
        }

        Camera camera = (Camera) (Object) this;
        if (camera.entity() == null) {
            return;
        }

        float yaw = camera.entity().getViewYRot(partialTick);
        float playerPitch = camera.entity().getViewXRot(partialTick);
        Vec3 eyePosition = camera.entity().getEyePosition(partialTick);
        double progress = distance / TOP_DOWN_CAMERA_DISTANCE;
        float pitch = (float) (playerPitch + (TOP_DOWN_ANGLE - playerPitch) * progress);
        setPosition(eyePosition.x, eyePosition.y, eyePosition.z);
        setRotation(yaw, pitch);
        float desiredDistance = (float) (distance * Math.sqrt(2.0));
        move(-zazoomlenie$getMaxZoom(desiredDistance), 0.0F, 0.0F);
    }
}
