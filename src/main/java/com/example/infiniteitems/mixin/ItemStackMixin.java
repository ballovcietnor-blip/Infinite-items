package com.example.infiniteitems.mixin;

import com.example.infiniteitems.InfiniteItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "consume", at = @At("HEAD"), cancellable = true)
    private void infiniteitems$keepStackFull(int amount, LivingEntity user, CallbackInfo ci) {
        if (user instanceof Player player && InfiniteItems.isEnabled(player.getUUID())) {
            ci.cancel();
        }
    }
}
