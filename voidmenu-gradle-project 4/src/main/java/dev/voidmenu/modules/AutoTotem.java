package dev.voidmenu.modules;

import dev.voidmenu.net.ServerGate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Solo-world-only convenience: keeps a Totem of Undying in your offhand by
 * swapping one in from your inventory whenever the offhand slot is empty.
 * Locked by ServerGate.soloOnly(): it never does anything while connected to
 * a remote server, opted in or not, and switches itself off the moment your
 * world is opened to LAN, since another real player could then be present.
 */
public class AutoTotem extends Module {
    private static final int OFFHAND_SWAP_BUTTON = 40;
    private int cooldown;

    public AutoTotem() {
        super("auto_totem", "Auto Totem (solo worlds only)",
                "Keeps a Totem of Undying in your offhand automatically. Only runs in a solo world that is not open to LAN.",
                false);
    }

    @Override
    protected void onToggle() {
        cooldown = 0;
    }

    private static int firstTotemSlot(Inventory inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }

    @Override
    public void tick(Minecraft mc) {
        if (!ServerGate.soloOnly()) return;
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null) return;

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(Items.TOTEM_OF_UNDYING)) return;

        Inventory inv = player.getInventory();
        int slot = firstTotemSlot(inv);
        if (slot < 0) return;

        // Same click the vanilla "swap item to offhand" key sends, just aimed
        // at the slot holding a totem instead of whatever you're hovering.
        mc.gameMode.handleInventoryMouseClick(
                player.inventoryMenu.containerId, slot, OFFHAND_SWAP_BUTTON, ClickType.SWAP, player);
        cooldown = 5;
    }
}
