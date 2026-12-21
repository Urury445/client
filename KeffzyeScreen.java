package gg.keffzye.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.HashMap;
import java.util.Map;

public final class KeffzyeScreen extends Screen {
    private static final int PURPLE=0xFFB78CFF;
    private final Map<String,Button> moduleButtons=new HashMap<>();
    public KeffzyeScreen(){super(Component.literal("Keffzye Client"));}

    @Override protected void init() {
        moduleButtons.clear();
        int left=(width-420)/2, top=Math.max(35,(height-300)/2);
        int index=0;
        for (FeatureModule module:ModuleRegistry.all()) {
            int col=index%2, row=index/2;
            int x=left+12+col*202, y=top+66+row*34;
            Button button=makeButton(module,x,y);
            moduleButtons.put(module.id(),button);
            addRenderableWidget(button);
            index++;
        }
    }

    private Button makeButton(FeatureModule module,int x,int y) {
        return Button.builder(label(module), button -> {
            module.toggle();
            button.setMessage(label(module));
        }).bounds(x,y,194,28).build();
    }

    private Component label(FeatureModule module) {
        String state=module.enabled()?"ON":(module.permitted()?"OFF":"LOCKED");
        return Component.literal(module.category()+"  /  "+module.id()+"  ["+state+"]");
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics,int mouseX,int mouseY,float delta) {
        super.extractBackground(graphics,mouseX,mouseY,delta);
        graphics.fill(0,0,width,height,0x99000000);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics,int mouseX,int mouseY,float delta) {
        moduleButtons.forEach((id,button) -> {
            FeatureModule module=ModuleRegistry.get(id);
            if(module!=null) button.setMessage(label(module));
        });
        int left=(width-420)/2, top=Math.max(35,(height-300)/2);
        graphics.fill(left,top,left+420,top+315,0xF0181722);
        graphics.fill(left,top,left+420,top+48,0xFF251B36);
        graphics.text(font,Component.literal("KEFFZYE CLIENT"),left+16,top+16,PURPLE,false);
        graphics.text(font,Component.literal("FABRIC 26.3  •  PRIVATE SERVER"),left+210,top+18,0xFFB8ADC8,false);
        graphics.text(font,Component.literal(PermissionState.synced()?"PERMISSIONS SYNCHRONIZED":"WAITING FOR SERVER PERMISSIONS"),
            left+16,top+54,0xFFB8ADC8,false);
        super.extractRenderState(graphics,mouseX,mouseY,delta);
    }

    @Override public boolean isPauseScreen(){return false;}
}
