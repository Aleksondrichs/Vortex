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
    private static void verifyLayout(net.minecraft.client.gui.screen.Screen screen){
        var controls=screen.children().stream()
            .filter(net.minecraft.client.gui.widget.ClickableWidget.class::isInstance)
            .map(net.minecraft.client.gui.widget.ClickableWidget.class::cast).toList();
        if(controls.size()<4)throw new IllegalStateException("Missing screen controls");
        for(int i=0;i<controls.size();i++)for(int k=0;k<i;k++){
            var a=controls.get(i);
            var b=controls.get(k);
            if(a.getX()<b.getX()+b.getWidth()&&a.getX()+a.getWidth()>b.getX()
                &&a.getY()<b.getY()+b.getHeight()&&a.getY()+a.getHeight()>b.getY())
                throw new IllegalStateException("Overlapping Vortex controls: "+a.getMessage().getString()+" and "+b.getMessage().getString());
        }
        System.out.println("VORTEX_LAYOUT "+screen.getClass().getName()+" "+controls.size());
    }
    public void onInitializeClient(){
        try{p=Profiles.load(folder.resolve("profiles.json"));}
        catch(IOException e){e.printStackTrace();return;}
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(mc->{
            try{
                Files.createDirectories(folder);
                var rows=FabricLoader.getInstance().getAllMods().stream().map(m->{
                    var meta=m.getMetadata();
                    return meta.getId()+" | "+meta.getVersion().getFriendlyString()+" | "+meta.getName();
                }).sorted().toList();
                Files.write(folder.resolve("loaded-mods.txt"),rows);
                if(SMOKE)rows.forEach(row->System.out.println("VORTEX_MOD "+row));
            }catch(IOException error){error.printStackTrace();}
        });
        ScreenEvents.AFTER_INIT.register((mc,screen,w,h)->{
            if(screen instanceof net.minecraft.client.gui.screen.option.OptionsScreen)
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Item PNGs"),
                    b->mc.setScreen(new ItemFolders(screen))).dimensions(4,3,74,18).build());
            if(screen instanceof TitleScreen) Screens.getButtons(screen).add(ButtonWidget.builder(
                Text.literal("Vortex Friends"),b->mc.setScreen(new Friends(screen))).dimensions(6,6,104,20).build());
        });
        var key=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.vortex.menu",344,KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(c->{
            long cut=System.nanoTime()-1000000000L;
            while(!left.isEmpty()&&left.peek()<cut)left.remove();
            while(!right.isEmpty()&&right.peek()<cut)right.remove();
            if(SMOKE && c.getOverlay()==null && c.currentScreen!=null && ++frames>30){
                if(frames==49||frames==69){
                    try{
                        var win=c.getWindow();
                        var screenshot=new java.awt.Robot().createScreenCapture(new java.awt.Rectangle(win.getX(),win.getY(),win.getWidth(),win.getHeight()));
                        javax.imageio.ImageIO.write(screenshot,"png",new java.io.File("vortex-screen-"+frames+".png"));
                    }catch(Exception e){e.printStackTrace();}
                }
                if(frames<=70){
                    if((frames-31)%5==0){
                        int page=(frames-31)/5;
                        c.setScreen(page==7?new Gallery(new ItemFolders(c.currentScreen),null):page==6?new ItemFolders(c.currentScreen):new Dashboard(page));
                        verifyLayout(c.currentScreen);
                    }
                    return;
                }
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
    private static final long since=System.nanoTime();
    static int hudHeight(Profiles.Slot s){
        int rows=(s.fps?1:0)+(s.clicks?1:0)+(s.coords?1:0)+(s.ping?1:0)+(s.sprint?1:0)+(s.timer?1:0)+(s.keys?1:0);
        return rows*13+(s.armor?72:0)+(s.tools?36:0)+2;
    }
    static int equipment(DrawContext ctx,MinecraftClient c,net.minecraft.item.ItemStack stack,int x,int y){
        if(stack.isEmpty())return y;
        var s=p.current();
        ctx.fill(x,y,x+114,y+17,0xcc101927);
        ctx.drawItem(stack,x+1,y);
        if(!stack.isDamageable()){
            ctx.drawTextWithShadow(c.textRenderer,"x"+stack.getCount(),x+22,y+4,0xffdddddd);
            return y+18;
        }
        int max=stack.getMaxDamage(),damage=stack.getDamage(),left=Math.max(0,max-damage);
        if(max<=0)return y+18;
        double pct=Wear.percent(left,max);
        boolean low=s.alert&&pct<=s.warn;
        int color=low?0xffff6969:pct<40?0xffffc457:0xff60efd0;
        String label=s.percent?Wear.label(pct,s.digits):left+"/"+max;
        ctx.drawTextWithShadow(c.textRenderer,label+(low?" !":""),x+21,y+2,color);
        String loss="-"+damage;
        if(damage>0 && c.textRenderer.getWidth(loss)+c.textRenderer.getWidth(label+(low?" !":""))<86)
            ctx.drawTextWithShadow(c.textRenderer,loss,x+110-c.textRenderer.getWidth(loss),y+2,0xffd5deeb);
        ctx.fill(x+21,y+12,x+110,y+15,0xff374759);
        ctx.fill(x+21,y+12,x+21+(int)Math.round(89*pct/100),y+15,color);
        return y+18;
    }
    private static void stroke(DrawContext ctx,int a,int b,int g,int l,int k,int r,boolean dot){
        ctx.fill(a-g-l-r,b-r,a-g+r,b+1+r,k);ctx.fill(a+g+1-r,b-r,a+g+l+1+r,b+1+r,k);
        ctx.fill(a-r,b-g-l-r,a+1+r,b-g+r,k);ctx.fill(a-r,b+g+1-r,a+1+r,b+g+l+1+r,k);
        if(dot)ctx.fill(a-r,b-r,a+1+r,b+1+r,k);
    }
    static void draw(DrawContext ctx,MinecraftClient c){
        if(c.player==null||c.options.hudHidden)return;
        var s=p.current();
        int x=Math.clamp(s.hudX,0,Math.max(0,ctx.getScaledWindowWidth()-140));
        int y=Math.clamp(s.hudY,0,Math.max(0,ctx.getScaledWindowHeight()-hudHeight(s)));
        if(s.fps){line(ctx,c,x,y,c.getCurrentFps()+" FPS");y+=13;}
        if(s.clicks){line(ctx,c,x,y,left.size()+" | "+right.size()+" CPS");y+=13;}
        if(s.coords){var b=c.player.getBlockPos();line(ctx,c,x,y,b.getX()+"  "+b.getY()+"  "+b.getZ());y+=13;}
        if(s.keys){
            var o=c.options;
            line(ctx,c,x,y,(o.forwardKey.isPressed()?"W":"·")+" "+(o.leftKey.isPressed()?"A":"·")+" "+(o.backKey.isPressed()?"S":"·")+" "+(o.rightKey.isPressed()?"D":"·")+(o.jumpKey.isPressed()?"  JUMP":""));y+=13;
        }
        if(s.sprint){line(ctx,c,x,y,c.player.isSprinting()?"Sprint":c.player.isSneaking()?"Sneak":"Walk");y+=13;}
        if(s.ping){
            var entry=c.player.networkHandler.getPlayerListEntry(c.player.getUuid());
            line(ctx,c,x,y,entry==null?"Ping —":entry.getLatency()+" ms");y+=13;
        }
        if(s.timer){
            long sec=(System.nanoTime()-since)/1000000000L;
            line(ctx,c,x,y,"Session "+sec/60+":"+(sec%60<10?"0":"")+sec%60);y+=13;
        }
        if(s.armor)for(var slot:ARMOR)y=equipment(ctx,c,c.player.getEquippedStack(slot),x,y);
        if(s.tools){
            y=equipment(ctx,c,c.player.getMainHandStack(),x,y);
            equipment(ctx,c,c.player.getOffHandStack(),x,y);
        }
        if(customCrosshair()){
            int a=ctx.getScaledWindowWidth()/2,b=ctx.getScaledWindowHeight()/2,g=s.gap,l=s.length,k=0xff000000|s.cross;
            if(s.outline)stroke(ctx,a,b,g,l,0xdd000000,1,s.dot);
            stroke(ctx,a,b,g,l,k,0,s.dot);
        }
    }
    static void line(DrawContext ctx,MinecraftClient c,int x,int y,String text){
        ctx.fill(x,y,x+c.textRenderer.getWidth(text)+10,y+12,(p.current().opacityHUD*255/100<<24)|p.current().panel);
        ctx.fill(x,y,x+2,y+12,0xff000000|p.current().accent);
        ctx.drawTextWithShadow(c.textRenderer,text,x+5,y+2,0xfff6f1ff);
    }
}
