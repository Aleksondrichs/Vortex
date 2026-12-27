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
    private static final String[] TABS={"Slots","Hands","Colors","HUD","Textures"};
    private int tab,x,y;
    private boolean off,importing;
    private String status="",item;
    private Profiles.Slot s;
    private TextFieldWidget itemField;
    private long due;
    Dashboard(){super(Text.literal("Vortex"));}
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
        int top=48+row*19;
        btn(0,top,148,name+"   "+String.format(Locale.ROOT,"%.2f",value),()->{set.accept(Math.clamp(0f,min,max));changed();clearAndInit();});
        btn(150,top,22,"-",()->{set.accept(Math.max(min,value-step));changed();clearAndInit();});
        btn(174,top,22,"+",()->{set.accept(Math.min(max,value+step));changed();clearAndInit();});
        field(203,top,87,Float.toString(value),v->{
            try{float n=Float.parseFloat(v);if(Float.isFinite(n)&&n>=min&&n<=max){set.accept(n);changed();}}
            catch(NumberFormatException ignored){}
        });
    }
    private String held(){
        var stack=off?client.player.getOffHandStack():client.player.getMainHandStack();
        return Registries.ITEM.getId(stack.getItem()).toString();
    }
    protected void init(){
        x=width/2-145;y=height/2-106;
        s=Vortex.p.current();
        for(int i=0;i<5;i++){
            int t=i;
            btn(58*i,22,57,(tab==i?"• ":"")+TABS[i],()->{tab=t;status="";clearAndInit();});
        }
        switch(tab){
            case 0 -> profiles();
            case 1 -> hands();
            case 2 -> colors();
            case 3 -> hud();
            case 4 -> texturePanel();
        }
        if(tab==0&&client.getServer()!=null&&!client.getServer().isRemote())btn(0,191,113,"Host LAN world",()->client.setScreen(new net.minecraft.client.gui.screen.OpenToLanScreen(this)));
        btn(215,191,75,"Done",this::close);
    }
    private void profiles(){
        for(int i=0;i<5;i++){
            int n=i,b=49+i*26;
            var slot=Vortex.p.slots[i];
            btn(0,b,60,(s==slot?"◆ ":"")+ (i+1),()->{
                if(Textures.busy||importing){status="Wait for texture processing";return;}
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
        btn(0,169,290,"Drag HUD into position",()->client.setScreen(new HudMove(this)));
        number(6,"Line size",s.length,1,1,35,v->s.length=v.intValue());
    }
    private void texturePanel(){
        if(item==null)item=held().replace("minecraft:","");
        if(item.equals("air"))item="diamond_sword";
        itemField=field(0,72,290,item,v->item=v);
        btn(0,99,144,"Main hand",()->itemField.setText(held().replace("minecraft:","")));
        btn(146,99,144,"Reset item",()->{s.textures.remove(item);apply();});
        btn(0,152,290,"Apply saved mappings",this::apply);
    }
    public void onFilesDropped(List<Path> files){
        if(tab!=4||files.size()!=1||Textures.busy||importing)return;
        String id=item;
        if(!id.matches("[a-z0-9_]+")||id.equals("air")||!Registries.ITEM.containsId(net.minecraft.util.Identifier.ofVanilla(id))){
            status="Enter a vanilla item ID";return;
        }
        importing=true;status="Reading PNG...";
        var slot=s;
        var mc=client;
        CompletableFuture.supplyAsync(()->{
            try{return Textures.importPng(files.getFirst(),Vortex.images);}
            catch(IOException e){throw new UncheckedIOException(e);}
        }).whenCompleteAsync((name,error)->{
            importing=false;
            if(error!=null){status="Check PNG size and format";return;}
            slot.textures.put(id,name);save();
            if(slot==Vortex.p.current())Textures.apply(mc,msg->status=msg);
        },mc);
    }
    public void render(DrawContext ctx,int mx,int my,float delta){
        ctx.fill(x-8,y-5,x+298,y+215,0xee12101f);
        ctx.fill(x-8,y-5,x+298,y-3,0xffac84ff);
        ctx.drawTextWithShadow(textRenderer,"VORTEX   /   "+textRenderer.trimToWidth(s.name,174),x,y+5,0xffc7acff);
        if(tab==4){
            label(ctx,51,"Vanilla item texture ID, e.g. diamond_sword");
            label(ctx,124,"Drop one square PNG here. 16–1024 pixels.");
            label(ctx,137,"Saved overrides: "+s.textures.size());
        }
        if(tab!=0||client.getServer()==null||client.getServer().isRemote())label(ctx,196,textRenderer.trimToWidth(Textures.busy?"Reloading resources...":status,208));
        super.render(ctx,mx,my,delta);
    }
    private void label(DrawContext c,int b,String text){c.drawTextWithShadow(textRenderer,text,x,y+b,0xffded8ed);}
}
