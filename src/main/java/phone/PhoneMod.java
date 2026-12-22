package phone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PhoneMod implements ClientModInitializer {
    private static boolean isPhone(ItemStack stack) {
        return stack.is(Items.RECOVERY_COMPASS) && stack.getHoverName().getString().equals("Phone");
    }

    @Override
    public void onInitializeClient() {
        // singleplayer: put a phone in your inventory when you join a world
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            var inventory = handler.getPlayer().getInventory();
            if (inventory.contains(PhoneMod::isPhone)) return;
            ItemStack phone = new ItemStack(Items.RECOVERY_COMPASS);
            phone.set(DataComponents.CUSTOM_NAME, Component.literal("Phone"));
            inventory.add(phone);
        }));

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClientSide || !isPhone(player.getItemInHand(hand))) return InteractionResult.PASS;
            Minecraft.getInstance().setScreen(new PhoneScreen());
            return InteractionResult.SUCCESS;
        });
    }
}
