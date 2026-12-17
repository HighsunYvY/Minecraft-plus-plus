package dev.mcplusplus.copper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.mcplusplus.copper.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerMixin {
    @Unique private boolean mcplus$charged;
    @Inject(method="attack",at=@At("HEAD"))
    private void mcplus$charge(Entity target,CallbackInfo ci) {
        mcplus$charged=((Player)(Object)this).getAttackStrengthScale(.5f)>=.9f;
    }
    @ModifyReturnValue(method="getDestroySpeed",at=@At("RETURN"))
    private float mcplus$speed(float original) {
        var stack=((Player)(Object)this).getMainHandItem();
        int stage=Copper.stage(stack);
        return stage==0 || !Copper.tool(stack) ? original : original * (CareNetwork.rules().speed()[stage]/100f);
    }
    @WrapOperation(method="attack",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean mcplus$attack(Entity victim,DamageSource source,float amount,Operation<Boolean> original) {
        return mcplus$hit(victim,source,amount,original,((Player)(Object)this).getMainHandItem(),mcplus$charged);
    }
    @WrapOperation(method="stabAttack",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean mcplus$stab(Entity victim,DamageSource source,float amount,Operation<Boolean> original,
                                  @Local(argsOnly=true) EquipmentSlot slot) {
        return mcplus$hit(victim,source,amount,original,((Player)(Object)this).getItemBySlot(slot),false);
    }
    @Unique private boolean mcplus$hit(Entity victim,DamageSource source,float amount,Operation<Boolean> original,
                                      ItemStack stack,boolean charged) {
        if (!((Object)this instanceof ServerPlayer attacker) || !(victim instanceof LivingEntity living))
            return original.call(victim,source,amount);
        float before=living.getHealth()+living.getAbsorptionAmount();
        boolean success=original.call(victim,source,amount);
        if (success && living.getHealth()+living.getAbsorptionAmount()<before)
            Tetanus.hit(attacker,stack,living,charged);
        return success;
    }
}
