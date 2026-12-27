package dev.vortex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class UpgradeTest {
    @Test void wear(){
        assertEquals(100,Wear.percent(400,400));
        assertEquals(99.75,Wear.percent(399,400));
        assertEquals(15,Wear.percent(60,400));
        assertEquals(0.25,Wear.percent(1,400));
        assertEquals(0,Wear.percent(0,400));
        assertTrue(Double.isNaN(Wear.percent(0,0)));
        assertEquals("97.57%",Wear.label(Wear.percent(1523,1561),2));
        assertEquals("0.001%",Wear.label(Wear.percent(1,100000),3));
        assertEquals("100%",Wear.label(99.9,0));
    }
    @Test void pvpSettings(@TempDir Path temp)throws Exception{
        var path=temp.resolve("profiles.json");
        var p=Profiles.load(path);
        p.current().keys=true;
        p.current().warn=30;
        p.save();
        var copy=Profiles.load(path);
        assertTrue(copy.current().keys);
        assertFalse(copy.slots[2].keys);
        assertEquals(30,copy.current().warn);
    }
    @Test void oneImage(@TempDir Path temp)throws Exception{
        Files.createFile(temp.resolve("readme.txt"));
        assertThrows(IOException.class,()->ItemFolders.singlePng(temp));
        var png=Files.createFile(temp.resolve("test.PNG"));
        assertEquals(png,ItemFolders.singlePng(temp));
        Files.createFile(temp.resolve("extra.png"));
        assertThrows(IOException.class,()->ItemFolders.singlePng(temp));
    }
}
