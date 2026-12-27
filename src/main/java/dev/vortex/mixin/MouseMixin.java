package dev.vortex.mixin;
import dev.vortex.Vortex;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
abstract class MouseMixin {
    @Inject(method="onMouseButton",at=@At("HEAD"))
    private void count(long window,MouseInput input,int action,CallbackInfo ci){
        if(action==1)Vortex.click(input.button());
    }
}