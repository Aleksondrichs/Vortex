package dev.vortex;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

final class HudMove extends Screen {
    final Screen parent;
    HudMove(Screen parent){super(Text.literal("Position HUD"));this.parent=parent;}
    public void close(){client.setScreen(parent);}
    public void render(DrawContext d,int x,int y,float dt){
        d.drawCenteredTextWithShadow(textRenderer,"Drag to place HUD  /  Esc to finish",width/2,height-20,0xffd0aeff);
    }
    public boolean mouseClicked(Click c,boolean dbl){return place(c);}
    public boolean mouseDragged(Click c,double dx,double dy){return place(c);}
    private boolean place(Click c){
        if(c.button()!=0)return false;
        Vortex.p.current().hudX=Math.clamp((int)c.x(),0,Math.max(0,width-140));
        Vortex.p.current().hudY=Math.clamp((int)c.y(),0,Math.max(0,height-Vortex.hudHeight(Vortex.p.current())));
        return true;
    }
}