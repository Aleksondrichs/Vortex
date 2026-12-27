package dev.vortex.mixin;
import dev.vortex.Vortex;

import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
abstract class HandMixin {
    @Inject(method="renderFirstPersonItem",at=@At("HEAD"))
    private void begin(AbstractClientPlayerEntity player,float tick,float pitch,Hand hand,float swing,
        ItemStack stack,float equip,MatrixStack matrices,OrderedRenderCommandQueue queue,int light,CallbackInfo ci){
        matrices.push();
        Vortex.transform(matrices,hand==Hand.OFF_HAND,Registries.ITEM.getId(stack.getItem()).toString());
    }
    @Inject(method="renderFirstPersonItem",at=@At("RETURN"))
    private void end(AbstractClientPlayerEntity player,float tick,float pitch,Hand hand,float swing,
        ItemStack stack,float equip,MatrixStack matrices,OrderedRenderCommandQueue queue,int light,CallbackInfo ci){
        matrices.pop();
    }
}
