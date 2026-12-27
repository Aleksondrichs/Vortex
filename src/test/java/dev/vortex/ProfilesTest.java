package dev.vortex;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ProfilesTest {
    @TempDir Path dir;
    @Test void allSlotsPersist() throws Exception {
        Path path=dir.resolve("profiles.json");
        Profiles p=Profiles.load(path);
        for(int i=0;i<5;i++){
            p.active=i;
            var slot=p.current();
            slot.name="Sword "+i;
            slot.off.scale=i+1;
            slot.textures.put("diamond_sword","texture"+i);
            p.save();
        }
        p=Profiles.load(path);
        assertEquals(4,p.active);
        for(int i=0;i<5;i++){
            assertEquals("Sword "+i,p.slots[i].name);
            assertEquals(i+1,p.slots[i].off.scale);
            assertEquals(1f,p.slots[i].main.scale);
            assertEquals("texture"+i,p.slots[i].textures.get("diamond_sword"));
        }
    }
    @Test void independentCopies(){
        Profiles p=new Profiles();
        p.current().overrides.put("off/stick",new Profiles.Hand());
        p.duplicate(2);
        p.current().overrides.get("off/stick").x=4;
        assertEquals(0f,p.slots[2].hand(true,"stick").x);
        assertEquals("Profile 3",p.slots[2].name);
    }
    @Test void recovery() throws Exception {
        Path path=dir.resolve("profiles.json");
        Profiles p=Profiles.load(path);
        p.current().name="Safe";p.save();p.active=3;p.save();
        Files.writeString(path,"{");
        Profiles restored=Profiles.load(path);
        assertEquals("Safe",restored.current().name);
        restored.save();
        assertEquals("Safe",Profiles.load(path).current().name);
    }
}
