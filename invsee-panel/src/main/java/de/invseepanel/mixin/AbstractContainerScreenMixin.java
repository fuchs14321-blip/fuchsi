package de.invseepanel.mixin;

import de.invseepanel.InvseePanelRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Haengt sich ans Ende von AbstractContainerScreen#render, damit das Panel nach dem
 * eigentlichen Container gezeichnet wird. Tooltips werden in 1.21.x ohnehin danach
 * (deferred) gerendert und liegen damit ueber dem Panel.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    // Position/Groesse des Container-Fensters (protected Felder der Vanilla-Klasse)
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;

    @Inject(method = "render", at = @At("TAIL"))
    private void invseepanel$renderPanel(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        InvseePanelRenderer.render(graphics, self, leftPos, topPos, imageWidth, imageHeight);
    }
}
