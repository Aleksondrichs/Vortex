package dev.vortex;
import dev.vortex.mixin.OverlayAccess;

import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.entity.EquipmentSlot;
import java.nio.file.*;
import java.util.ArrayDeque;
import java.io.IOException;

public final class Vortex implements ClientModInitializer {
    static Profiles p=new Profiles();
    static final Path folder=FabricLoader.getInstance().getConfigDir().resolve("vortex");
    static final Path images=folder.resolve("textures");
    static final ArrayDeque<Long> left=new ArrayDeque<>(),right=new ArrayDeque<>();
    private static int original,applied;
    private static Object last;
    private static boolean started;
    private static final boolean SMOKE="1".equals(System.getenv("VORTEX_SMOKE")) && FabricLoader.getInstance().isDevelopmentEnvironment();
    private int frames;
    public static void click(int b){
        if(b==0||b==1)(b==0?left:right).add(System.nanoTime());
    }
    public static void transform(MatrixStack m,boolean off,String id){
        var h=p.current().hand(off,id);
        m.translate(h.x,h.y,h.z);
        if(h.pitch!=0)m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(h.pitch));
        if(h.yaw!=0)m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(h.yaw));
        if(h.roll!=0)m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(h.roll));
        if(h.scale!=1)m.scale(h.scale,h.scale,h.scale);
    }
    private static void tint(MinecraftClient c){
        var s=p.current();
        var tex=((OverlayAccess)(Object)c.gameRenderer.getOverlayTexture()).vortexTexture();
        var img=tex.getImage();
        if(img==null)return;
        if(last!=tex){last=tex;applied=original=img.getColorArgb(0,0);}
        int argb=s.damage?(((100-s.opacity)*255/100)<<24)|(s.tint&0xffffff):original;
        if(argb==applied)return;
        for(int y=0;y<8;y++)for(int x=0;x<16;x++)img.setColorArgb(x,y,argb);
        tex.upload();applied=argb;
    }
    public void onInitializeClient(){
        try{p=Profiles.load(folder.resolve("profiles.json"));}
        catch(IOException e){e.printStackTrace();return;}
        ScreenEvents.AFTER_INIT.register((mc,screen,w,h)->{
            if(screen instanceof TitleScreen) Screens.getButtons(screen).add(ButtonWidget.builder(
                Text.literal("Vortex Friends"),b->mc.setScreen(new Friends(screen))).dimensions(6,6,104,20).build());
        });
        var key=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.vortex.menu",344,KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(c->{
            long cut=System.nanoTime()-1000000000L;
            while(!left.isEmpty()&&left.peek()<cut)left.remove();
            while(!right.isEmpty()&&right.peek()<cut)right.remove();
            if(SMOKE && c.getOverlay()==null && c.currentScreen!=null && ++frames>30){
                tint(c);
                System.out.println("VORTEX_READY "+c.currentScreen.getClass().getName());
                c.scheduleStop();
                return;
            }
            if(c.player==null)return;
            if(!started){started=true;Textures.apply(c,System.out::println);}
            tint(c);
            while(key.wasPressed())if(c.currentScreen==null)c.setScreen(new Dashboard());
        });
        HudRenderCallback.EVENT.register((ctx,t)->draw(ctx,MinecraftClient.getInstance()));
    }
    private static final EquipmentSlot[] ARMOR={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    public static boolean customCrosshair(){
        return p.current().reticle && MinecraftClient.getInstance().options.getPerspective().isFirstPerson();
    }
    static void draw(DrawContext ctx,MinecraftClient c){
        if(c.player==null||c.options.hudHidden)return;
        var s=p.current();
        int x=Math.clamp(s.hudX,0,Math.max(0,ctx.getScaledWindowWidth()-100));
        int y=Math.clamp(s.hudY,0,Math.max(0,ctx.getScaledWindowHeight()-50));
        if(s.fps){line(ctx,c,x,y,c.getCurrentFps()+" FPS");y+=13;}
        if(s.clicks){line(ctx,c,x,y,left.size()+" | "+right.size()+" CPS");y+=13;}
        if(s.coords){var b=c.player.getBlockPos();line(ctx,c,x,y,b.getX()+"  "+b.getY()+"  "+b.getZ());y+=13;}
        if(s.armor)for(var slot:ARMOR){ctx.drawItem(c.player.getEquippedStack(slot),x,y);x+=18;}
        if(customCrosshair()){
            int a=ctx.getScaledWindowWidth()/2,b=ctx.getScaledWindowHeight()/2,g=s.gap,l=s.length,k=0xff000000|s.cross;
            ctx.fill(a-g-l,b,a-g,b+1,k);ctx.fill(a+g+1,b,a+g+l+1,b+1,k);
            ctx.fill(a,b-g-l,a+1,b-g,k);ctx.fill(a,b+g+1,a+1,b+g+l+1,k);
        }
    }
    static void line(DrawContext ctx,MinecraftClient c,int x,int y,String text){
        ctx.fill(x,y,x+c.textRenderer.getWidth(text)+10,y+12,0xbe141322);
        ctx.fill(x,y,x+2,y+12,0xffa680ff);
        ctx.drawTextWithShadow(c.textRenderer,text,x+5,y+2,0xfff6f1ff);
    }
}
