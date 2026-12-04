package com.arcanedomination.core.client.codex;
import com.arcanedomination.core.common.codex.CodexRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class CodexScreen extends Screen {
    private record Loaded(CodexRegistry.Entry entry, CodexRegistry.Chapter chapter) {}
    private final List<Loaded> chapters = CodexRegistry.entries().stream().map(e -> new Loaded(e,CodexRegistry.load(e))).toList();
    private int chapter=-1,page=0,indexPage=0,left,top,w,h;
    private static final int INK=0xff332d28;
    private CodexScreen() { super(Component.translatable("item.arcane_core.codex_arcana")); }
    public static void open() { Minecraft.getInstance().gui.setScreen(new CodexScreen()); }
    @Override public boolean isPauseScreen() { return false; }
    @Override protected void init() {
        w=Math.min(320,width-12); h=Math.min(240,height-12); left=(width-w)/2; top=(height-h)/2;
        rebuild();
    }
    private void button(String text,int x,int y,int width,Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text),b->action.run()).bounds(x,y,width,20).build());
    }
    private int perIndex() { return Math.max(1,(h-76)/24); }
    private void rebuild() {
        clearWidgets();
        int bottom=top+h-26;
        button("Close",left+w-52,bottom,46,this::onClose);
        if(chapter<0) {
            for(int i=indexPage*perIndex();i<Math.min(chapters.size(),(indexPage+1)*perIndex());i++) {
                final int selected=i;
                button(Component.translatable(chapters.get(i).chapter().title()).getString(),left+16,top+36+(i-indexPage*perIndex())*24,w-32,()->{chapter=selected;page=0;rebuild();});
            }
            if(indexPage>0) button("<",left+8,bottom,24,()->{indexPage--;rebuild();});
            if((indexPage+1)*perIndex()<chapters.size()) button(">",left+36,bottom,24,()->{indexPage++;rebuild();});
        } else {
            button("Index",left+8,bottom,48,()->{chapter=-1;rebuild();});
            if(page>0) button("<",left+62,bottom,24,()->{page--;rebuild();});
            if(page+1<chapters.get(chapter).chapter().pages().size()) button(">",left+90,bottom,24,()->{page++;rebuild();});
        }
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt) {
        g.fill(0,0,width,height,0x99000000);
        g.fill(left,top,left+w,top+h,0xff655443);
        g.fill(left+3,top+3,left+w-3,top+h-3,0xffe6d9bb);
        if(chapter<0) {
            g.text(font,title,left+12,top+12,INK,false);
            if(chapters.isEmpty()) g.text(font,"No chapters installed.",left+12,top+36,INK,false);
        } else {
            Loaded loaded=chapters.get(chapter);
            CodexRegistry.Page p=loaded.chapter().pages().get(page);
            Map<String,String> values;
            try { values=loaded.entry().values().get(); } catch(RuntimeException e) { values=Map.of(); }
            g.text(font,Component.translatable(p.title()),left+12,top+12,INK,false);
            g.text(font,(page+1)+"/"+loaded.chapter().pages().size(),left+w-42,top+12,INK,false);
            g.fill(left+10,top+26,left+w-10,top+27,0xffaa9778);
            int y=top+34;
            if(p.icons()!=null) for(var icon:p.icons()) {
                String id=CodexRegistry.resolve(icon.item(),values);
                String amount=CodexRegistry.resolve(icon.count(),values);
                var key=Identifier.tryParse(id);
                if(key!=null && BuiltInRegistries.ITEM.containsKey(key)) {
                    var item=BuiltInRegistries.ITEM.getValue(key);
                    if(item!=null) {
                        ItemStack stack=new ItemStack(item);
                        g.item(stack,left+12,y);
                        g.text(font,amount+" x "+stack.getHoverName().getString(),left+34,y+4,INK,false);
                        if(mx>=left+12 && mx<left+28 && my>=y && my<y+16) g.setTooltipForNextFrame(font,stack,mx,my);
                    }
                } else g.text(font,amount+" x "+id,left+12,y+4,INK,false);
                y+=20;
            }
            if(p.paragraphs()!=null) for(String text:p.paragraphs()) {
                String resolved=CodexRegistry.resolve(Component.translatable(text).getString(),values);
                for(var line:font.split(Component.literal(resolved),w-24)) {
                    if(y>=top+h-34) break;
                    g.text(font,line,left+12,y,INK,false); y+=font.lineHeight+2;
                }
                y+=4;
            }
        }
        super.extractRenderState(g,mx,my,dt);
    }
}
