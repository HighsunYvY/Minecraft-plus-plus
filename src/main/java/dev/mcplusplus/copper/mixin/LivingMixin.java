package dev.mcplusplus.copper.mixin;

import dev.mcplusplus.copper.Tetanus;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Collection;

@Mixin(LivingEntity.class)
abstract class LivingMixin {
    @Inject(method="onEffectsRemoved",at=@At("HEAD"))
    private void mcplus$removed(Collection<MobEffectInstance> effects, CallbackInfo ci) {
        for (var effect:effects) if (effect.getEffect()==Tetanus.EFFECT) Tetanus.removed((LivingEntity)(Object)this);
    }
    @Inject(method="startUsingItem",at=@At("TAIL"))
    private void mcplus$begin(InteractionHand hand, CallbackInfo ci) {
        var self=(LivingEntity)(Object)this;
        if (self.isUsingItem()) Tetanus.start(self,self.getUseItem());
    }
    @Inject(method="stopUsingItem",at=@At("HEAD"))
    private void mcplus$end(CallbackInfo ci) { Tetanus.finish((LivingEntity)(Object)this); }
}
