package dev.vortex;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.zip.ZipFile;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class TextureTest {
    @TempDir Path temp;
    @Test void packIsIndependentOfSource() throws Exception {
        Path png=temp.resolve("sample.png");
        var image=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        image.setRGB(7,7,0xff12abcd);
        ImageIO.write(image,"png",png.toFile());
        var slot=new Profiles.Slot();
        slot.textures.put("diamond_sword",Textures.importPng(png,temp));
        Files.delete(png);
        slot.glint=true;
        Textures.generate(slot,temp,temp);
        try(var zip=new ZipFile(temp.resolve("Vortex-Local-Overrides.zip").toFile())){
            var entry=zip.getEntry("assets/minecraft/textures/item/diamond_sword.png");
            assertEquals(0xff12abcd,ImageIO.read(zip.getInputStream(entry)).getRGB(7,7));
            assertNotNull(zip.getEntry("assets/minecraft/textures/misc/enchanted_glint_item.png"));
            assertNotNull(zip.getEntry("assets/minecraft/textures/misc/enchanted_glint_entity.png"));
        }
    }
    @Test void rejectMalformedInput() throws Exception {
        Path file=Files.writeString(temp.resolve("bad.png"),"invalid");
        assertThrows(IOException.class,()->Textures.importPng(file,temp));
        var slot=new Profiles.Slot();
        slot.textures.put("../outside","bad");
        assertThrows(IOException.class,()->Textures.generate(slot,temp,temp));
    }
}
