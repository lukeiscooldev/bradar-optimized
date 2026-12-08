package dev.lukeiscooldev.lowend.mixin;

import dev.lukeiscooldev.lowend.LowEndConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Don't even spawn particles that are far from the camera. */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(
        method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void lowend$distanceCull(ParticleEffect parameters, double x, double y, double z,
                                     double vx, double vy, double vz,
                                     CallbackInfoReturnable<Particle> cir) {
        if (!LowEndConfig.particleCulling) return;
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (!camera.isReady()) return;
        Vec3d pos = camera.getPos();
        double dx = pos.x - x, dy = pos.y - y, dz = pos.z - z;
        double max = LowEndConfig.particleMaxDistance;
        if (dx * dx + dy * dy + dz * dz > max * max) {
            cir.setReturnValue(null);
        }
    }
}
