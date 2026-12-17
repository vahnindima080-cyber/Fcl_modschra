package dev.rosezero.client;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;
public final class RoseZeroScreen extends Screen {
    private static final int PANEL_W=620, PANEL_H=390;
    private static final List<String> CATEGORIES=List.of("Combat","Render","HUD","Utility","NoRender","Misc","Config");
    private static final List<String> RENDER=List.of("Target ESP","Fullbright","Tracers","Nametags","Glow","Chams","HitColor","Trail");
    private static final List<String> COMBAT=List.of("TriggerBot","Jump Reset","WTap","ReachSwap");
    private String category="Combat", selected="";
    private int panelX,panelY,dragX,dragY;
    private boolean dragging;
    public RoseZeroScreen(){ super(Text.literal("ROSE / ZERO")); }
    @Override protected void init(){ panelX=(width-Math.min(PANEL_W,width-16))/2; panelY=(height-Math.min(PANEL_H,height-16))/2; }
    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
        ctx.fill(0,0,width,height,0x66090010);
        int w=Math.min(PANEL_W,width-16),h=Math.min(PANEL_H,height-16);
        int x=Math.max(8,Math.min(panelX,width-w-8)),y=Math.max(8,Math.min(panelY,height-h-8)); panelX=x;panelY=y;
        ctx.fill(x-3,y-3,x+w+3,y+h+3,0x44F2A9CC); ctx.fill(x,y,x+w,y+h,0xE817171E); ctx.fill(x,y,x+w,y+42,0xEE211D27); ctx.fill(x,y,x+w,y+1,0x99F1C9DD);
        ctx.drawText(textRenderer,"✿  ROSE / ZERO",x+16,y+14,0xFFF7EAF1,false);
        ctx.drawText(textRenderer,"VISUAL CLIENT  ·  0.1.0",x+150,y+15,0xFFBBAAB7,false);
        ctx.drawText(textRenderer,"⌕     ⚙     —     ×",x+w-112,y+14,0xFFF0DCE7,false);
        int sideW=Math.min(148,w/3); ctx.fill(x+8,y+50,x+sideW,y+h-12,0x663B303D);
        int cy=y+62;
        for(String cat:CATEGORIES){ boolean active=cat.equals(category); if(active){ctx.fill(x+13,cy-5,x+sideW-5,cy+19,0x88D58BAF);ctx.fill(x+13,cy-5,x+16,cy+19,0xFFFFD8E9);} ctx.drawText(textRenderer,cat,x+25,cy+2,active?0xFFEAC6D9:0xFFBDB4BF,false); cy+=34; }
        int contentX=x+sideW+12,contentW=w-sideW-24;
        ctx.drawText(textRenderer,category,contentX+4,y+57,0xFFFFF3F8,false);
        ctx.drawText(textRenderer,"Modules  ·  tap a card to select",contentX+4,y+72,0xFFB7AAB5,false);
        List<String> modules=modulesFor(category); int cardW=(contentW-16)/2,rowH=62,my=y+96;
        for(int i=0;i<modules.size();i++){int col=i%2,row=i/2,cx=contentX+col*(cardW+8),top=my+row*rowH;boolean active=modules.get(i).equals(selected);
            ctx.fill(cx,top,cx+cardW,top+54,active?0xCC473747:0xAA292630);ctx.fill(cx,top,cx+2,top+54,active?0xFFE8B6CF:0x665E5360);
            ctx.drawText(textRenderer,modules.get(i),cx+12,top+11,0xFFF8F1F6,false);ctx.drawText(textRenderer,"Tap to configure",cx+12,top+29,0xFFB8ABB6,false);
            ctx.fill(cx+cardW-34,top+18,cx+cardW-12,top+31,0xFF5A505C);ctx.fill(cx+cardW-29,top+20,cx+cardW-21,top+29,0xFFE9DCE5);
        }
        int fy=y+h-30;ctx.fill(contentX,fy-5,x+w-12,fy+18,0x662D2731);ctx.drawText(textRenderer,"RIGHT SHIFT  ·  CLOSE",contentX+10,fy+2,0xFFBFB1BD,false);ctx.drawText(textRenderer,"ROSE / ZERO",x+15,fy+2,0xFFEAC6D9,false);
        super.render(ctx,mouseX,mouseY,delta);
    }
    private List<String> modulesFor(String c){return switch(c){
        case "Combat"->COMBAT; case "Render"->RENDER;
        case "HUD"->List.of("Watermark","ArrayList","Coordinates","TargetHUD","Armor HUD","FPS / Ping");
        case "Utility"->List.of("AutoEat","AutoTotem","AutoSprint","AutoRespawn","AutoTool");
        case "NoRender"->List.of("Fire Overlay","Hurt Camera","Particles","Rain / Snow","Fog","Explosion Flash","Underwater Overlay");
        case "Misc"->List.of("ClickGUI","Profiles","Keybinds"); default->List.of("Save Config","Load Config","Reset Config");
    };}
    @Override public boolean mouseClicked(double mx,double my,int button){
        int w=Math.min(PANEL_W,width-16),h=Math.min(PANEL_H,height-16),x=panelX,y=panelY;
        if(button==0&&my>=y&&my<=y+42&&mx>=x&&mx<=x+w){dragging=true;dragX=(int)mx-x;dragY=(int)my-y;return true;}
        int sw=Math.min(148,w/3);
        if(button==0&&mx>=x+8&&mx<=x+sw&&my>=y+55&&my<=y+h-35){int i=Math.max(0,Math.min(CATEGORIES.size()-1,((int)my-(y+57))/34));category=CATEGORIES.get(i);selected="";return true;}
        if(button==0){int cx=x+sw+12,cw=w-sw-24,cardW=(cw-16)/2,col=((int)mx-cx)/(cardW+8),row=((int)my-(y+96))/62,idx=row*2+col;List<String> mods=modulesFor(category);
            if(col>=0&&col<2&&row>=0&&idx>=0&&idx<mods.size()){selected=mods.get(idx);return true;}}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){if(dragging&&button==0){panelX=(int)mx-dragX;panelY=(int)my-dragY;return true;}return super.mouseDragged(mx,my,button,dx,dy);}
    @Override public boolean mouseReleased(double mx,double my,int button){if(button==0)dragging=false;return super.mouseReleased(mx,my,button);}
    @Override public boolean shouldPause(){return false;}
}
