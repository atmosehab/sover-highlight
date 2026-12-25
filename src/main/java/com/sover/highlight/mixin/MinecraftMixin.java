package com.sover.highlight.mixin;

import com.sover.highlight.Highlighter;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void soverhighlight$tick(CallbackInfo ci) {
        Highlighter.tick((Minecraft) (Object) this);
    }

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void soverhighlight$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Highlighter.colorOf(entity) != null) cir.setReturnValue(true);
    }
}
