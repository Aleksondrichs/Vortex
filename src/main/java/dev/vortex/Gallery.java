package dev.vortex;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.*;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;

final class Gallery extends Screen {
    final ItemFolders parent;
    final Path dir;
    int x,y,page,frame,generation;
    String filter="",note="";
    List<String> all=List.of();
    final List<RunnableIcon> icons=new ArrayList<>();
    final Map<String,int[]> thumbnails=new HashMap<>();
    interface RunnableIcon {void draw(DrawContext c);}
    Gallery(ItemFolders parent,Path dir){
        super(Text.literal(dir==null?"Items":"Textures"));this.parent=parent;this.dir=dir;
    }
    public void close(){client.setScreen(parent);}
    void btn(int a,int b,int w,String name,Runnable action){
        addDrawableChild(ButtonWidget.builder(Text.literal(name),v->action.run()).dimensions(x+a,y+b,w,20).build());
    }
    protected void init(){
        x=width/2-150;y=height/2-102;
        if(dir==null)all=Registries.ITEM.getIds().stream().filter(i->i.getNamespace().equals("minecraft"))
            .map(i->i.getPath()).filter(id->!id.equals("air")).sorted().toList();
        else scan();
        build();
    }
    private void scan(){
        try{
            var files=ItemFolders.pngs(Files.createDirectories(dir)).stream().map(p->p.getFileName().toString()).toList();
            if(!files.equals(all)){all=files;page=0;build();}
        }catch(Exception e){note="Folder unavailable";}
    }
    boolean refresh;
    public void tick(){
        if(refresh){refresh=false;page=0;build();}
        if(dir!=null&&++frame%20==0)scan();
    }
    void build(){
        clearChildren();icons.clear();thumbnails.clear();
        int stamp=++generation;
        var field=addDrawableChild(new TextFieldWidget(textRenderer,x,y+19,300,18,Text.literal("Search")));
        field.setMaxLength(100);field.setText(filter);field.setChangedListener(v->{filter=v;refresh=true;});
        setInitialFocus(field);
        var matches=all.stream().filter(n->n.toLowerCase(Locale.ROOT).replace('_',' ').contains(filter.toLowerCase(Locale.ROOT).replace('_',' '))).toList();
        int limit=Math.max(0,(matches.size()-1)/10);
        page=Math.min(limit,page);
        for(int i=page*10;i<Math.min(matches.size(),page*10+10);i++){
            String n=matches.get(i);
            int a=(i%2)*152,b=44+i%10/2*25;
            btn(a+22,b,126,textRenderer.trimToWidth(n,117),()->{if(dir==null)parent.select(n);else parent.apply(dir.resolve(n));});
            int u=x+a+2,v=y+b+2;
            if(dir==null){
                var stack=new ItemStack(Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(n)));
                icons.add(c->c.drawItem(stack,u,v));
            }else{
                CompletableFuture.supplyAsync(()->preview(dir.resolve(n))).thenAcceptAsync(pixels->{if(generation==stamp)thumbnails.put(n,pixels);},client);
                icons.add(c->{
                    int[] pixels=thumbnails.get(n);
                    if(pixels==null)return;
                    for(int k=0;k<pixels.length;k++){
                        int px=u+k%16,py=v+k/16;
                        if((pixels[k]>>>24)!=0)c.fill(px,py,px+1,py+1,pixels[k]);
                    }
                });
            }
        }
        note=matches.size()+" results    /    "+(page+1)+" of "+(limit+1);
        if(page>0)btn(0,184,68,"Previous",()->{page--;build();});
        if(page<limit)btn(72,184,68,"Next",()->{page++;build();});
        btn(144,184,75,"Refresh",this::build);
        btn(223,184,77,"Back",this::close);
    }
    static int[] preview(Path file){
        try{
            if(Files.size(file)>8388608)return null;
            try(var in=ImageIO.createImageInputStream(file.toFile())){
                var reader=ImageIO.getImageReadersByFormatName("png").next();
                try{
                    reader.setInput(in);int n=reader.getWidth(0);
                    if(n!=reader.getHeight(0)||n<16||n>1024||Integer.bitCount(n)!=1)return null;
                    var param=reader.getDefaultReadParam();
                    param.setSourceSubsampling(n/16,n/16,0,0);
                    return reader.read(0,param).getRGB(0,0,16,16,null,0,16);
                }finally{reader.dispose();}
            }
        }catch(Exception e){return null;}
    }
    public void removed(){generation++;thumbnails.clear();}
    public void render(DrawContext c,int mx,int my,float delta){
        c.fill(x-7,y-7,x+307,y+211,0xf5101926);
        c.drawTextWithShadow(textRenderer,dir==null?"SEARCH ITEMS":"SELECT A PNG TO APPLY",x,y+3,0xff51d9ef);
        c.drawTextWithShadow(textRenderer,note,x,y+169,0xffd5ecff);
        super.render(c,mx,my,delta);
        for(var icon:icons)icon.draw(c);
    }
}
