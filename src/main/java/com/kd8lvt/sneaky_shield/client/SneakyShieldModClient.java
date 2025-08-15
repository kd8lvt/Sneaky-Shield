package com.kd8lvt.sneaky_shield.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.util.Hand.MAIN_HAND;
import static net.minecraft.util.Hand.OFF_HAND;

public class SneakyShieldModClient implements ClientModInitializer {
    public static boolean wasSneaking = false;
    public static boolean wasBlocking = false;
    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(client->{
            ClientPlayerEntity player = client.player;
            if (player == null) return;
            if (!wasSneaking && player.isSneaking()) {
                wasSneaking=true;
                if (shouldBeBlocking(player)) {
                    player.setCurrentHand(getShieldHand(player));
                    client.options.useKey.setPressed(true);
                    wasBlocking = true;
                }
            } else if (wasSneaking && !player.isSneaking()) {
                wasSneaking=false;
                if (wasBlocking) {
                    if (client.options.useKey.isPressed()) client.options.useKey.setPressed(false);
                    wasBlocking = false;
                }
            }
        });
    }

    public static boolean shouldBeBlocking(ClientPlayerEntity player) {
        return (player != null && player.isSneaking() && getShield(player) instanceof ItemStack);
    }

    public static @Nullable ItemStack getShield(ClientPlayerEntity player) {
        Hand hand = getShieldHand(player);
        if (hand == null) return null;
        return player.getStackInHand(hand);
    }

    public static @Nullable Hand getShieldHand(ClientPlayerEntity player) {
        ItemStack mainhand = player.getStackInHand(MAIN_HAND);
        ItemStack offhand = player.getStackInHand(OFF_HAND);
        if (offhand.getItem() instanceof ShieldItem) return MAIN_HAND;
        if (mainhand.getItem() instanceof ShieldItem) return OFF_HAND;
        return null;
    }
}
