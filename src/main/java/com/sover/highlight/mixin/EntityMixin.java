package com.sover.highlight.mixin;

import com.sover.highlight.Highlighter;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void soverhighlight$color(CallbackInfoReturnable<Integer> cir) {
        Integer color = Highlighter.colorOf((Entity) (Object) this);
        if (color != null) cir.setReturnValue(color);
    }
}
