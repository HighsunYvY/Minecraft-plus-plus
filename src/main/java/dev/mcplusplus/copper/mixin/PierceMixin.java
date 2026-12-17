package dev.mcplusplus.copper.mixin;

import dev.mcplusplus.copper.Tetanus;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.component.PiercingWeapon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiercingWeapon.class)
abstract class PierceMixin {
    @Inject(method="attack",at=@At("HEAD"))
    private void mcplus$start(LivingEntity user,EquipmentSlot slot,CallbackInfo ci) {
        Tetanus.start(user,user.getItemBySlot(slot));
    }
    @Inject(method="attack",at=@At("RETURN"))
    private void mcplus$end(LivingEntity user,EquipmentSlot slot,CallbackInfo ci) { Tetanus.finish(user); }
}
