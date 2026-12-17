package dev.mcplusplus.copper.mixin;

import dev.mcplusplus.copper.Copper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RepairItemRecipe.class)
abstract class RepairMixin {
    @Inject(method="assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",at=@At("RETURN"))
    private void mcplus$merge(CraftingInput input,CallbackInfoReturnable<ItemStack> ci) {
        if (!Copper.supported(ci.getReturnValue())) return;
        ItemStack first=ItemStack.EMPTY;
        for (var s:input.items()) if (!s.isEmpty()) {
            if (first.isEmpty()) first=s;
            else { Copper.merge(ci.getReturnValue(),first,s); break; }
        }
    }
}
