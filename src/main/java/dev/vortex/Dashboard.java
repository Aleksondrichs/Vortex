package dev.vortex;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
import net.minecraft.registry.Registries;
import java.nio.file.*;
import java.util.List;
import java.util.Locale;
import java.util.function.*;
import java.util.concurrent.*;
import java.io.*;

final class Dashboard extends Screen {
    private static final String[] TABS={"Slots","Hands","Colors","HUD","PvP","Style"};
    private int tab,x,y;
    private boolean off;
    private String status="";
    private Profiles.Slot s;
    private long due;
    Dashboard(){this(0);}
    Dashboard(int page){super(Text.literal("Vortex"));tab=page;}
    private void save(){
        try{Vortex.p.save();due=0;}
        catch(IOException e){status="Could not save. Check disk permissions.";due=0;}
    }
    private void changed(){due=System.currentTimeMillis()+400;}
    public void tick(){if(due!=0&&System.currentTimeMillis()>=due)save();}
    private void apply(){
        save();
        Textures.apply(client,msg->status=msg);
    }
    public void removed(){apply();}
    public boolean shouldPause(){return false;}
    private void btn(int a,int b,int w,String label,Runnable fn){
        addDrawableChild(ButtonWidget.builder(Text.literal(label),button->fn.run()).dimensions(x+a,y+b,w,18).build());
    }
    private TextFieldWidget field(int a,int b,int w,String value,Consumer<String> listener){
        var box=new TextFieldWidget(textRenderer,x+a,y+b,w,17,Text.literal(value));
        box.setMaxLength(64);box.setText(value);box.setChangedListener(listener);
        return addDrawableChild(box);
    }
    private void toggle(int a,int b,String label,boolean state,Runnable action){
        btn(a,b,144,label+(state?"   ON":"   OFF"),()->{action.run();changed();clearAndInit();});
    }
    private void number(int row,String name,float value,float step,float min,float max,Consumer<Float> set){
        int top=tab==3 ? 89+(row-3)*20 : tab==1 ? 45+row*18 : 48+row*19;
        btn(0,top,148,name+"   "+String.format(Locale.ROOT,"%.2f",value),()->{set.accept(Math.clamp(name.equals("Size")?1f:0f,min,max));changed();clearAndInit();});
        btn(150,top,22,"-",()->{set.accept(Math.max(min,value-step));changed();clearAndInit();});
        btn(174,top,22,"+",()->{set.accept(Math.min(max,value+step));changed();clearAndInit();});
        field(203,top,87,Float.toString(value),v->{
            try{float n=Float.parseFloat(v);if(Float.isFinite(n)&&n>=min&&n<=max){set.accept(n);changed();}}
            catch(NumberFormatException ignored){}
        });
    }
    private String held(){
        if(client.player==null)return "minecraft:air";
        var stack=off?client.player.getOffHandStack():client.player.getMainHandStack();
        return Registries.ITEM.getId(stack.getItem()).toString();
    }
    protected void init(){
        x=width/2-145;y=height/2-106;
        s=Vortex.p.current();
        for(int i=0;i<TABS.length;i++){
            int t=i;
            btn(48*i,22,47,(tab==i?"• ":"")+TABS[i],()->{tab=t;status="";clearAndInit();});
        }
        switch(tab){
            case 0 -> profiles();
            case 1 -> hands();
            case 2 -> colors();
            case 3 -> hud();
            case 4 -> pvp();
            case 5 -> style();
        }
        if(tab==0&&client.getServer()!=null&&!client.getServer().isRemote())btn(0,191,113,"Host LAN world",()->client.setScreen(new net.minecraft.client.gui.screen.OpenToLanScreen(this)));
        btn(215,191,75,"Done",this::close);
    }
    private void profiles(){
        for(int i=0;i<5;i++){
            int n=i,b=49+i*26;
            var slot=Vortex.p.slots[i];
            btn(0,b,60,(s==slot?"◆ ":"")+ (i+1),()->{
                if(Textures.busy){status="Wait for texture processing";return;}
                Vortex.p.active=n;apply();clearAndInit();
            });
            field(66,b,222,slot.name,v->{if(!v.isBlank()){slot.name=v.strip();changed();}}).setMaxLength(26);
        }
    }
    private void hands(){
        String id=held(),key=(off?"off/":"main/")+id;
        toggle(0,44,"Offhand",off,()->off=!off);
        toggle(146,44,"Per item",s.overrides.containsKey(key),()->{
            if(s.overrides.containsKey(key))s.overrides.remove(key);
            else s.overrides.put(key,Profiles.JSON.fromJson(Profiles.JSON.toJson(off?s.off:s.main),Profiles.Hand.class));
        });
        var h=s.hand(off,id);
        number(1,"X",h.x,.05f,-3,3,v->h.x=v);
        number(2,"Y",h.y,.05f,-3,3,v->h.y=v);
        number(3,"Z",h.z,.05f,-3,3,v->h.z=v);
        number(4,"Size",h.scale,.05f,.05f,4,v->h.scale=v);
        number(5,"Pitch",h.pitch,5,-180,180,v->h.pitch=v);
        number(6,"Yaw",h.yaw,5,-180,180,v->h.yaw=v);
        number(7,"Roll",h.roll,5,-180,180,v->h.roll=v);
        status=textRenderer.trimToWidth(id,190);
    }
    private void hex(int b,int color,IntConsumer change){
        field(155,b,133,String.format(Locale.ROOT,"%06X",color),v->{
            if(v.matches("#?[0-9a-fA-F]{6}")){change.accept(Integer.parseInt(v.replace("#",""),16));changed();}
        });
    }
    private void colors(){
        toggle(0,48,"Damage tint",s.damage,()->s.damage=!s.damage);hex(48,s.tint,v->s.tint=v);
        number(1,"Tint %",s.opacity,5,0,100,v->s.opacity=v.intValue());
        toggle(0,92,"Glint",s.glint,()->s.glint=!s.glint);hex(92,s.shine,v->s.shine=v);
        number(4,"Shine %",s.strength,5,0,100,v->s.strength=v.intValue());
        toggle(0,145,"Reticle",s.reticle,()->s.reticle=!s.reticle);hex(145,s.cross,v->s.cross=v);
        btn(0,168,290,"Apply colors and reload changed textures",this::apply);
    }
    private void hud(){
        toggle(0,46,"FPS",s.fps,()->s.fps=!s.fps);
        toggle(146,46,"CPS",s.clicks,()->s.clicks=!s.clicks);
        toggle(0,66,"XYZ",s.coords,()->s.coords=!s.coords);
        toggle(146,66,"Armor",s.armor,()->s.armor=!s.armor);
        number(3,"HUD X",s.hudX,4,0,width,v->s.hudX=v.intValue());
        number(4,"HUD Y",s.hudY,4,0,height,v->s.hudY=v.intValue());
        number(5,"Reticle gap",s.gap,1,0,20,v->s.gap=v.intValue());
        btn(0,169,290,"Move HUD   /   click or drag",()->client.setScreen(new HudMove(this)));
        number(6,"Line size",s.length,1,1,35,v->s.length=v.intValue());
    }
    private void style(){
        btn(0,47,145,"Accent RGB",()->{s.accent=0x42d8fa;changed();clearAndInit();});
        hex(47,s.accent,v->s.accent=v);
        btn(0,68,145,"Panel RGB",()->{s.panel=0x111926;changed();clearAndInit();});
        hex(68,s.panel,v->s.panel=v);
        number(3,"Panel opacity",s.opacityUI,5,0,100,v->s.opacityUI=v.intValue());
        number(4,"HUD opacity",s.opacityHUD,5,0,100,v->s.opacityHUD=v.intValue());
        btn(0,147,94,"Ocean",()->theme(0x42d8fa,0x111926));
        btn(98,147,94,"Violet",()->theme(0xc08fff,0x21182e));
        btn(196,147,94,"Emerald",()->theme(0x7effaf,0x0b201e));
        btn(0,168,290,"Reset appearance",()->{s.opacityUI=94;s.opacityHUD=75;theme(0x42d8fa,0x111926);});
    }
    private void theme(int accent,int panel){
        s.accent=accent;s.panel=panel;changed();clearAndInit();
    }
    private void pvp(){
        toggle(0,46,"Armor HUD",s.armor,()->s.armor=!s.armor);
        btn(146,46,144,s.percent?"Precision: "+s.digits+" decimals":"Remaining / max",()->{
            if(!s.percent){s.percent=true;s.digits=0;}
            else if(s.digits==3)s.percent=false;
            else s.digits++;
            changed();clearAndInit();
        });
        toggle(0,68,"Held tools",s.tools,()->s.tools=!s.tools);
        toggle(146,68,"Wear alert",s.alert,()->s.alert=!s.alert);
        toggle(0,90,"Keystrokes",s.keys,()->s.keys=!s.keys);
        toggle(146,90,"Ping",s.ping,()->s.ping=!s.ping);
        toggle(0,112,"Sprint state",s.sprint,()->s.sprint=!s.sprint);
        toggle(146,112,"Session",s.timer,()->s.timer=!s.timer);
        toggle(0,134,"Center dot",s.dot,()->s.dot=!s.dot);
        toggle(146,134,"Outline",s.outline,()->s.outline=!s.outline);
        number(6,"Warn below %",s.warn,5,5,50,v->s.warn=v.intValue());
    }
    public void render(DrawContext ctx,int mx,int my,float delta){
        ctx.fill(x-8,y-5,x+298,y+215,(s.opacityUI*255/100<<24)|s.panel);
        ctx.fill(x-8,y-5,x+298,y-3,0xff000000|s.accent);
        ctx.drawTextWithShadow(textRenderer,"VORTEX   /   "+textRenderer.trimToWidth(s.name,174),x,y+5,0xff000000|s.accent);
        if(tab==4)label(ctx,181,"Dot and outline use the Colors tab reticle.");
        if(tab!=0||client.getServer()==null||client.getServer().isRemote())label(ctx,196,textRenderer.trimToWidth(Textures.busy?"Reloading resources...":status,208));
        super.render(ctx,mx,my,delta);
    }
    private void label(DrawContext c,int b,String text){c.drawTextWithShadow(textRenderer,text,x,y+b,0xffd9e8f7);}
}
