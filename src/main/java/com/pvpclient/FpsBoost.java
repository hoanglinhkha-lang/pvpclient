package com.pvpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.SimpleOption;

/** Applies normal, in-game video settings that trade looks for FPS. Nothing here affects gameplay or other players. */
public final class FpsBoost {
    private FpsBoost() {}

    public static void apply(MinecraftClient mc) {
        GameOptions o = mc.options;
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        setLastEnum(o.getParticles()); // last value = minimal particles
        o.getEntityDistanceScaling().setValue(0.75);
        o.getBiomeBlendRadius().setValue(0);
        o.getEntityShadows().setValue(false);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260); // 260 = "unlimited" in the slider
        if (o.getViewDistance().getValue() > 10) {
            o.getViewDistance().setValue(10);
        }
        o.write();
        if (mc.worldRenderer != null) {
            mc.worldRenderer.reload();
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setLastEnum(SimpleOption opt) {
        Enum current = (Enum) opt.getValue();
        Object[] values = current.getDeclaringClass().getEnumConstants();
        opt.setValue(values[values.length - 1]);
    }
}
