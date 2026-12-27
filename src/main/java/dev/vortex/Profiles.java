package dev.vortex;

import com.google.gson.*;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import static java.nio.file.StandardCopyOption.*;

final class Profiles {
    static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    static class Hand {
        float x,y,z,pitch,yaw,roll,scale=1;
    }
    static class Slot {
        String name;
        Hand main=new Hand(), off=new Hand();
        Map<String,Hand> overrides=new TreeMap<>();
        Map<String,String> textures=new TreeMap<>();
        boolean fps=true, coords=true, clicks=true, armor=true, reticle, damage, glint;
        boolean percent=true,tools,alert=true,keys,ping,sprint,timer,dot,outline;
        int accent=0x42d8fa,panel=0x111926,opacityUI=94,opacityHUD=75;
        int digits=2, warn=15;
        int hudX=8,hudY=8, tint=0xff4242, opacity=30, shine=0xac70ff, strength=70;
        int cross=0x9cffef, gap=3, length=5;
        Hand hand(boolean left,String id) {
            return overrides.getOrDefault((left?"off/":"main/")+id,left?off:main);
        }
    }
    int schema=1, active=0;
    Slot[] slots=new Slot[5];
    transient Path file;
    transient boolean recovered;
    Profiles(){
        for(int i=0;i<5;i++){
            slots[i]=new Slot();
            slots[i].name="Profile "+(i+1);
        }
    }
    Slot current(){return slots[active];}
    void duplicate(int to){
        Slot copy=JSON.fromJson(JSON.toJson(current()),Slot.class);
        copy.name=slots[to].name;
        slots[to]=copy;
    }
    static Profiles load(Path path) throws IOException {
        Path backup=path.resolveSibling("profiles.bak");
        for(Path candidate:List.of(path,backup)){
            if(!Files.exists(candidate))continue;
            try {
                String raw=Files.readString(candidate);
                JsonObject tree=JsonParser.parseString(raw).getAsJsonObject();
                if(tree.get("schema").getAsInt()!=1)throw new IOException("Unknown Vortex schema");
                if(!tree.has("slots"))continue;
                Profiles p=JSON.fromJson(tree,Profiles.class);
                if(p.active<0||p.active>=5||p.slots.length!=5)continue;
                for(Slot slot:p.slots){
                    Objects.requireNonNull(slot.name);
                    Objects.requireNonNull(slot.main);
                    Objects.requireNonNull(slot.off);
                    Objects.requireNonNull(slot.textures);
                    Objects.requireNonNull(slot.overrides);
                }
                p.file=path;
                p.recovered=!candidate.equals(path);
                return p;
            }catch(RuntimeException invalid){ /* try the previous snapshot */ }
        }
        if(Files.exists(path)||Files.exists(backup))throw new IOException("Both Vortex saves are damaged");
        Profiles p=new Profiles();p.file=path;return p;
    }
    void save() throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp=Files.createTempFile(file.getParent(),"profiles",".tmp");
        try {
            Files.writeString(tmp,JSON.toJson(this));
            if(!recovered && Files.exists(file))Files.copy(file,file.resolveSibling("profiles.bak"),REPLACE_EXISTING);
            try {Files.move(tmp,file,ATOMIC_MOVE,REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException unsupported){Files.move(tmp,file,REPLACE_EXISTING);}
            recovered=false;
        } finally {Files.deleteIfExists(tmp);}
    }
}
