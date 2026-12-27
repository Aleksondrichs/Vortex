package dev.vortex;

import net.minecraft.client.MinecraftClient;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.util.zip.*;
import java.nio.file.*;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.concurrent.CompletableFuture;
import java.nio.charset.StandardCharsets;

final class Textures {
    private static final String ZIP="Vortex-Local-Overrides.zip";
    private static final String ID="file/"+ZIP;
    private static final String ROOT="assets/minecraft/textures/";
    static boolean busy;
    static String signature="";
    static String importPng(Path source,Path dir) throws IOException {
        if(Files.size(source)>8388608)throw new IOException("Maximum PNG size is 8 MiB");
        Files.createDirectories(dir);
        try(var stream=ImageIO.createImageInputStream(source.toFile())){
            if(stream==null)throw new IOException("Cannot open image");
            var decoder=ImageIO.getImageReadersByFormatName("png").next();
            try{
                decoder.setInput(stream);
                int n=decoder.getWidth(0);
                if(n!=decoder.getHeight(0)||n<16||n>1024||Integer.bitCount(n)!=1)
                    throw new IOException("Use square PNGs, 16 to 1024, power of two");
                String name=UUID.randomUUID()+".png";
                ImageIO.write(decoder.read(0),"png",dir.resolve(name).toFile());
                return name;
            }finally{decoder.dispose();}
        }
    }
    private static void entry(ZipOutputStream zip,String path,byte[] bytes)throws IOException{
        zip.putNextEntry(new ZipEntry(path));zip.write(bytes);zip.closeEntry();
    }
    static void generate(Profiles.Slot slot,Path images,Path packs)throws IOException{
        Files.createDirectories(packs);
        Path output=packs.resolve(ZIP);
        if(Files.exists(output)){
            try(var old=new ZipFile(output.toFile())){
                if(old.getEntry("vortex.marker")==null)throw new IOException("Pack name in use");
            }
        }
        Path tmp=Files.createTempFile(packs,"vortex",".tmp");
        try {
            try(var zip=new ZipOutputStream(Files.newOutputStream(tmp))){
                entry(zip,"vortex.marker",new byte[0]);
                entry(zip,"pack.mcmeta", """
                    {"pack":{"description":"Vortex local textures","min_format":[75,0],"max_format":[75,0]}}
                    """.getBytes(StandardCharsets.UTF_8));
                for(var mapping:slot.textures.entrySet()){
                    if(!mapping.getKey().matches("[a-z0-9_]+")||!mapping.getValue().matches("[a-f0-9-]{36}\\.png"))
                        throw new IOException("Invalid item mapping");
                    entry(zip,ROOT+"item/"+mapping.getKey()+".png",Files.readAllBytes(images.resolve(mapping.getValue())));
                }
                if(slot.glint){
                    BufferedImage img=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);
                    for(int y=0;y<128;y++)for(int x=0;x<128;x++){
                        double phase=Math.PI*(x+y)/16;
                        float weight=(float)((.55+.45*Math.sin(phase+.5*Math.sin(Math.PI*y/16)))*slot.strength/100);
                        int c=slot.shine;
                        img.setRGB(x,y,0xff000000|((int)((c>>16&255)*weight)<<16)|((int)((c>>8&255)*weight)<<8)|(int)((c&255)*weight));
                    }
                    var bytes=new ByteArrayOutputStream();
                    ImageIO.write(img,"png",bytes);
                    for(String type:new String[]{"item","entity"})
                        entry(zip,ROOT+"misc/enchanted_glint_"+type+".png",bytes.toByteArray());
                }
            }
            Files.move(tmp,output,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);}
    }
    static void apply(MinecraftClient client,Consumer<String> status){
        if(busy)return;
        var slot=Vortex.p.current();
        boolean needed=slot.glint||!slot.textures.isEmpty();
        var manager=client.getResourcePackManager();
        String key=slot.textures+"/"+slot.glint+"/"+slot.shine+"/"+slot.strength;
        if(key.equals(signature)&&manager.getEnabledIds().contains(ID)==needed)return;
        if(!needed&&!manager.getEnabledIds().contains(ID)){signature=key;return;}
        busy=true;
        var snapshot=Profiles.JSON.fromJson(Profiles.JSON.toJson(slot),Profiles.Slot.class);
        Path packs=client.getResourcePackDir();
        CompletableFuture.runAsync(()->{
            if(needed)try{generate(snapshot,Vortex.images,packs);}catch(IOException e){throw new UncheckedIOException(e);}
        }).thenComposeAsync(ignored->{
            manager.scanPacks();
            manager.disable(ID);
            if(needed&&!manager.enable(ID))throw new IllegalStateException("Cannot enable local textures");
            return client.reloadResources();
        },client).whenCompleteAsync((ignored,error)->{
            busy=false;
            if(error==null){signature=key;status.accept("Textures applied");}
            else {status.accept("Texture reload failed. Check log.");error.printStackTrace();}
        },client);
    }
}
