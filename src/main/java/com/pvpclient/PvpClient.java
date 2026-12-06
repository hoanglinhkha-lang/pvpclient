package com.pvpclient;

import java.util.ArrayDeque;
import java.util.Deque;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class PvpClient implements ClientModInitializer {
    private static KeyBinding menuKey;

    // click timestamps for CPS (read-only counting of YOUR own physical clicks; no automation)
    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();
    private boolean leftWasDown, rightWasDown;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvpclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "category.pvpclient"));

        // P opens the menu while playing (no screen open)
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                if (mc.currentScreen == null && mc.player != null) {
                    mc.setScreen(new ClientMenuScreen());
                }
            }
        });

        // P also closes the vanilla pause / options / video screens (Esc replacement)
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof GameMenuScreen || screen instanceof OptionsScreen || screen instanceof VideoOptionsScreen) {
                ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scancode, modifiers) -> {
                    if (key == GLFW.GLFW_KEY_P) {
                        s.close();
                        return false;
                    }
                    return true;
                });
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void pollClicks(MinecraftClient mc) {
        long window = mc.getWindow().getHandle();
        long now = System.currentTimeMillis();
        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (l && !leftWasDown) leftClicks.addLast(now);
        if (r && !rightWasDown) rightClicks.addLast(now);
        leftWasDown = l;
        rightWasDown = r;
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000) leftClicks.pollFirst();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000) rightClicks.pollFirst();
    }

    private void renderHud(DrawContext ctx, net.minecraft.client.render.RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        pollClicks(mc);

        TextRenderer tr = mc.textRenderer;
        int y = 4;

        if (Config.showFps) {
            ctx.drawTextWithShadow(tr, mc.getCurrentFps() + " FPS", 4, y, 0xFFFFFF);
            y += 10;
        }
        if (Config.showCps) {
            ctx.drawTextWithShadow(tr, leftClicks.size() + " | " + rightClicks.size() + " CPS", 4, y, 0xFFFFFF);
            y += 10;
        }
        if (Config.showPing && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) {
                ctx.drawTextWithShadow(tr, e.getLatency() + " ms", 4, y, 0xFFFFFF);
                y += 10;
            }
        }
        if (Config.showArmor) {
            y += 4;
            EquipmentSlot[] slots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
            for (EquipmentSlot slot : slots) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isEmpty() || !s.isDamageable()) continue;
                int left = s.getMaxDamage() - s.getDamage();
                float pct = (float) left / s.getMaxDamage();
                int color = pct > 0.5f ? 0x55FF55 : pct > 0.2f ? 0xFFFF55 : 0xFF5555;
                ctx.drawItem(s, 4, y);
                ctx.drawTextWithShadow(tr, String.valueOf(left), 24, y + 4, color);
                y += 18;
            }
        }
    }
}
