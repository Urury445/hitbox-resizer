package ru.example.hitbox.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.example.hitbox.HitboxConfig;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "makeBoundingBox(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;",
            at = @At("RETURN"), cancellable = true)
    private void hitboxResizer$resize(Vec3 position, CallbackInfoReturnable<AABB> cir) {
        Entity self = (Entity) (Object) this;
        float[] s = HitboxConfig.scaleFor(self.getType());
        if (s == null) return;

        AABB box = cir.getReturnValue();
        double halfX = box.getXsize() * s[0] / 2.0;
        double halfZ = box.getZsize() * s[0] / 2.0;
        double height = box.getYsize() * s[1];
        double cx = (box.minX + box.maxX) / 2.0;
        double cz = (box.minZ + box.maxZ) / 2.0;

        // Масштабируем от центра основания: ноги остаются на месте.
        cir.setReturnValue(new AABB(cx - halfX, box.minY, cz - halfZ,
                                    cx + halfX, box.minY + height, cz + halfZ));
    }
}
