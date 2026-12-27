package org.infernalstudios.questlog.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** Focus handling for nested Questlog fields on 26.1.2. */
public final class TextInputFocus {
    private TextInputFocus() {}

    // Give up the old field before starting the new one. Even a redundant
    // setFocused(false) on a vanilla multiline field stops global text input.
    public static void select(@Nullable GuiEventListener previous, @Nullable GuiEventListener next) {
        if (previous != null && previous != next && previous.isFocused()) previous.setFocused(false);
        if (next != null) {
            boolean gained = !next.isFocused();
            next.setFocused(true);
            if (gained && next instanceof MultiLineEditBox) requestIme();
        }
    }

    // Vanilla remembers IME state only while an editor is active. Request it
    // once on focus, leaving later language switches up to the player.
    static void requestIme() {
        Minecraft client = Minecraft.getInstance();
        long window = client.getWindow().handle();
        if (GLFW.glfwGetInputMode(window, GLFW.GLFW_IME) != GLFW.GLFW_TRUE) {
            GLFW.glfwSetInputMode(window, GLFW.GLFW_IME, GLFW.GLFW_TRUE);
            client.textInputManager().notifyIMEChanged();
        }
    }
}
