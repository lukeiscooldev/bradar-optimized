package dev.lukeiscooldev.lowend.mixin;

import dev.lukeiscooldev.lowend.LowEndConfig;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skip rendering entities past a hard distance (players and big mobs excluded). */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void lowend$distanceCull(Entity entity, Frustum frustum, double x, double y, double z,
                                     CallbackInfoReturnable<Boolean> cir) {
        if (!LowEndConfig.entityCulling) return;
        if (entity instanceof PlayerEntity || entity.getWidth() > 3.0f || entity.getHeight() > 4.0f) return;
        double max = LowEndConfig.entityMaxDistance;
        if (entity.squaredDistanceTo(x, y, z) > max * max) {
            cir.setReturnValue(false);
        }
    }
}
