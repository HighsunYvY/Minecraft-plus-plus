package dev.mcplusplus.copper.mixin;

import dev.mcplusplus.copper.Copper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.GrindstoneMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
abstract class GrindMixin {
    @Inject(method="computeResult",at=@At("RETURN"))
    private void mcplus$merge(ItemStack a,ItemStack b,CallbackInfoReturnable<ItemStack> ci) {
        Copper.merge(ci.getReturnValue(),a,b);
    }
}
