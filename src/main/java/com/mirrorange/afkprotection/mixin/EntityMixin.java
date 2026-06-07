package com.mirrorange.afkprotection.mixin;

import com.mirrorange.afkprotection.ProtectionHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void afkprotection$cancelProtectedPlayerPush(Entity entity, CallbackInfo callback) {
        if (ProtectionHooks.shouldCancelPush((Entity)(Object)this, entity)) {
            callback.cancel();
        }
    }
}
