package com.pvpclient;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Menu opened with P. Press P again (or click Resume) to close - no Esc needed. */
public class ClientMenuScreen extends Screen {
    private static final int W = 200, H = 20, GAP = 24;

    public ClientMenuScreen() {
        super(Text.literal("PvP Client"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - W / 2;
        int y = this.height / 2 - 120;

        addDrawableChild(ButtonWidget.builder(Text.literal("Resume (P)"), b -> close())
                .dimensions(x, y, W, H).build());
        y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("Boost FPS (one click)"), b -> {
            FpsBoost.apply(this.client);
            b.setMessage(Text.literal("FPS settings applied!"));
        }).dimensions(x, y, W, H).build());
        y += GAP;

        addToggle(x, y, "FPS counter", () -> Config.showFps, v -> Config.showFps = v); y += GAP;
        addToggle(x, y, "CPS counter", () -> Config.showCps, v -> Config.showCps = v); y += GAP;
        addToggle(x, y, "Ping", () -> Config.showPing, v -> Config.showPing = v); y += GAP;
        addToggle(x, y, "Armor durability", () -> Config.showArmor, v -> Config.showArmor = v); y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("Video Settings"),
                b -> this.client.setScreen(new VideoOptionsScreen(this, this.client, this.client.options)))
                .dimensions(x, y, W, H).build());
        y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("Options"),
                b -> this.client.setScreen(new OptionsScreen(this, this.client.options)))
                .dimensions(x, y, W, H).build());
        y += GAP;

        // Vanilla pause menu has Disconnect / Save & Quit. P closes it too (see PvpClient).
        addDrawableChild(ButtonWidget.builder(Text.literal("Disconnect / Save & Quit..."),
                b -> this.client.setScreen(new GameMenuScreen(true)))
                .dimensions(x, y, W, H).build());
    }

    private void addToggle(int x, int y, String label, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(text(label, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(text(label, get.getAsBoolean()));
        }).dimensions(x, y, W, H).build());
    }

    private static Text text(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_P) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 140, 0xFFFFFF);
    }
}
