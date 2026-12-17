package dev.mcplusplus.copper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mcplusplus.copper.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class WearMixin {
    @ModifyReturnValue(method="processDurabilityChange",at=@At("RETURN"))
    private int mcplus$wear(int actual,int requested,ServerLevel level,ServerPlayer player) {
        ItemStack stack=(ItemStack)(Object)this;
        if (requested<=0 || player==null || player.hasInfiniteMaterials() || !stack.isDamageableItem()
                || !Copper.supported(stack)) return actual;
        // Wax counts the original action even when Unbreaking cancels its durability cost.
        Copper.consumeWax(stack,player);
        return CopperRules.wear(actual,CopperConfig.WEAR[Copper.stage(stack)],player.getRandom()::nextDouble);
    }
}
