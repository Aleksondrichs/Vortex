package dev.vortex;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.CompletableFuture;
import java.util.Locale;

final class ItemFolders extends Screen {
    private final Screen parent;
    private String item="diamond_sword",message="Choose an item or browse its PNGs.";
    private boolean importing;
    private int x,y;
    ItemFolders(Screen parent){
        super(Text.literal("Vortex item textures"));
        this.parent=parent;
    }
    public void close(){client.setScreen(parent);}
    private void button(int a,int b,int w,String name,Runnable action){
        addDrawableChild(ButtonWidget.builder(Text.literal(name),btn->action.run()).dimensions(x+a,y+b,w,20).build());
    }
    protected void init(){
        x=width/2-145;y=height/2-94;
        var field=addDrawableChild(new TextFieldWidget(textRenderer,x,y+47,197,18,Text.literal("Item ID")));
        field.setMaxLength(80);
        field.setText(item);
        field.setChangedListener(v->item=v.trim().toLowerCase(Locale.ROOT).replaceFirst("^minecraft:",""));
        button(202,46,88,"Held item",()->{
            if(client.player==null||client.player.getMainHandStack().isEmpty()){message="Hold an item while in a world.";return;}
            field.setText(Registries.ITEM.getId(client.player.getMainHandStack().getItem()).getPath());
        });
        button(0,76,290,"1   Open this item's PNG folder",()->{
            if(!valid())return;
            try{Util.getOperatingSystem().open(Files.createDirectories(folder()));message="Drop a PNG into the folder, then browse PNGs.";}
            catch(Exception e){message="Could not open folder.";}
        });
        button(0,102,142,"2   Browse PNGs",()->{if(valid())client.setScreen(new Gallery(this,folder()));});
        button(0,17,290,"Browse items",()->client.setScreen(new Gallery(this,null)));
        button(148,102,142,"Restore default",()->{
            if(!valid()||importing||Textures.busy)return;
            update(item,null);
        });
        button(0,165,290,"Done",this::close);
    }
    private Path folder(){
        return Vortex.folder.resolve("items").resolve("slot-"+(Vortex.p.active+1)).resolve(item);
    }
    private boolean valid(){
        boolean ok=item.matches("[a-z0-9_]+")&&!item.equals("air")&&Registries.ITEM.containsId(Identifier.ofVanilla(item));
        if(!ok)message="Enter a valid vanilla ID, e.g. diamond_sword.";
        return ok;
    }
    static java.util.List<Path> pngs(Path dir)throws IOException{
        try(var files=Files.list(dir)){
            var entries=files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)
                &&p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")).sorted().toList();
            return entries;
        }
    }
    private void update(String id,String name){
        var slot=Vortex.p.current();
        String old=slot.textures.remove(id);
        if(name!=null)slot.textures.put(id,name);
        try{Vortex.p.save();}
        catch(IOException e){
            slot.textures.remove(id);
            if(old!=null)slot.textures.put(id,old);
            message="Could not save your profile.";return;
        }
        message=name==null?"Restored. Source file kept.":"Saved "+id;
        Textures.apply(client,msg->message=msg);
    }
    void select(String id){item=id;client.setScreen(this);}
    void apply(Path file){
        client.setScreen(this);
        if(!valid()||importing||Textures.busy)return;
        String id=item;
        Path dir=folder();
        var mc=client;
        int target=Vortex.p.active;
        importing=true;message="Reading image...";
        CompletableFuture.supplyAsync(()->{
            try{return Textures.importPng(file,Vortex.images);}
            catch(IOException e){throw new UncheckedIOException(e);}
        }).whenCompleteAsync((name,error)->{
            importing=false;
            if(error!=null){message="Use a square PNG, 16–1024 px, up to 8 MiB.";return;}
            if(target==Vortex.p.active&&!Textures.busy)update(id,name);
            else message="Profile changed or busy. Apply again.";
        },mc);
    }
    public void render(DrawContext ctx,int mx,int my,float delta){
        ctx.fill(x-10,y-10,x+300,y+195,0xf5101926);
        ctx.fill(x-10,y-10,x+300,y-8,0xff46d9ff);
        ctx.drawTextWithShadow(textRenderer,"ITEM PNGs   /   "+textRenderer.trimToWidth(Vortex.p.current().name,170),x,y,0xff78defc);
        ctx.drawTextWithShadow(textRenderer,"Item ID   /   standard flat textures",x,y+37,0xffd5e8ff);
        ctx.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(Textures.busy?"Reloading resources...":message,288),x,y+132,0xffc7e9ff);
        ctx.drawTextWithShadow(textRenderer,textRenderer.trimToWidth("items/slot-"+(Vortex.p.active+1)+"/"+item,288),x,y+146,0xff91a8c2);
        super.render(ctx,mx,my,delta);
    }
}
