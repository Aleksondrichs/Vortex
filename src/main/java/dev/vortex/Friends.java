package dev.vortex;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.*;
import net.minecraft.client.network.*;
import net.minecraft.text.Text;
import java.nio.file.*;
import java.util.*;
import java.io.*;

final class Friends extends Screen {
    private final Screen parent;
    private final Properties entries=new Properties();
    private final Path file=Vortex.folder.resolve("friends.properties");
    private int page;
    private String status="Local address book  /  direct connection";
    private boolean readOnly;
    Friends(Screen parent){
        super(Text.literal("Local friends"));
        this.parent=parent;
        if(Files.exists(file))try(var input=Files.newInputStream(file)){
            entries.load(input);
        }catch(Exception e){readOnly=true;status="Cannot read friends. File preserved.";}
    }
    public void close(){client.setScreen(parent);}
    private void save(String name,String value){
        if(readOnly)return;
        Properties next=new Properties();
        next.putAll(entries);
        if(value==null)next.remove(name);else next.setProperty(name,value);
        try{
            Files.createDirectories(file.getParent());
            Path tmp=Files.createTempFile(file.getParent(),"friends",".tmp");
            try(var out=Files.newOutputStream(tmp)){next.store(out,"Vortex local friends");}
            Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
            entries.clear();entries.putAll(next);
            status=value==null?"Removed":"Saved locally";
            clearAndInit();
        }catch(IOException e){status="Could not save address book";}
    }
    private void button(int a,int b,int w,String text,Runnable action){
        addDrawableChild(ButtonWidget.builder(Text.literal(text),v->action.run()).dimensions(width/2-145+a,height/2-100+b,w,18).build());
    }
    protected void init(){
        int x=width/2-145,y=height/2-100;
        var name=addDrawableChild(new TextFieldWidget(textRenderer,x,y+34,88,18,Text.literal("Name")));
        name.setMaxLength(16);
        var address=addDrawableChild(new TextFieldWidget(textRenderer,x+94,y+34,141,18,Text.literal("Address")));
        address.setMaxLength(255);
        button(241,34,49,"Save",()->{
            String n=name.getText().strip(),a=address.getText().strip();
            if(n.isBlank()||!ServerAddress.isValid(a)||a.isEmpty()){status="Enter a name and a valid host:port";return;}
            save(n,a);
        });
        var list=entries.stringPropertyNames().stream().sorted().toList();
        page=Math.min(page,Math.max(0,(list.size()-1)/5));
        for(int i=page*5;i<Math.min(list.size(),page*5+5);i++){
            int b=60+22*(i%5);
            String n=list.get(i),a=entries.getProperty(n);
            button(0,b,175,textRenderer.trimToWidth(n+" / "+a,167),()->{name.setText(n);address.setText(a);});
            button(178,b,55,"Join",()->ConnectScreen.connect(this,client,ServerAddress.parse(a),new ServerInfo(n,a,ServerInfo.ServerType.OTHER),false,null));
            button(236,b,54,"Forget",()->save(n,null));
        }
        if(page>0)button(0,181,65,"Previous",()->{page--;clearAndInit();});
        if((page+1)*5<list.size())button(68,181,60,"Next",()->{page++;clearAndInit();});
        button(218,181,72,"Back",this::close);
    }
    public void render(DrawContext ctx,int mx,int my,float delta){
        int x=width/2-145,y=height/2-100;
        ctx.fill(x-7,y-6,x+297,y+205,0xee13121f);
        ctx.drawTextWithShadow(textRenderer,"VORTEX   /   FRIENDS       "+(page+1),x,y,0xffbd9aff);
        ctx.drawTextWithShadow(textRenderer,"Nickname                 Host or IP:port",x,y+20,0xffeeeeff);
        ctx.drawTextWithShadow(textRenderer,status,x,y+169,0xffddd6ff);
        super.render(ctx,mx,my,delta);
    }
}