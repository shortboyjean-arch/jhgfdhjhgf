package dev.voidmenu.modules;

import dev.voidmenu.net.ServerGate;
import dev.voidmenu.setting.IntSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Uses the potion placed in a configured hotbar slot when health is low.
 * The feature is available only in single-player or on a server that has
 * explicitly opted in through VOID Menu's server permission handshake.
 * Put a healing potion in the configured slot before enabling this module.
 */
public class AutoPot extends Module {
    public final IntSetting healthThreshold = add(
            new IntSetting("health_threshold", "Use below", 1, 20, 10, " HP"));
    public final IntSetting hotbarSlot = add(
            new IntSetting("hotbar_slot", "Potion slot", 1, 9, 9, ""));

    private int cooldown;
    private int previousSlot = -1;
    private boolean waitingForUseToFinish;

    public AutoPot() {
        super("auto_pot", "Auto Pot", "Uses the potion in your selected hotbar slot when health is low. Requires a solo world or server permission.", false);
    }

    @Override
    protected void onToggle() {
        cooldown = 0;
        previousSlot = -1;
        waitingForUseToFinish = false;
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || !ServerGate.espAllowed()) return;

        Inventory inventory = player.getInventory();
        if (waitingForUseToFinish) {
            if (!player.isUsingItem()) {
                if (previousSlot >= 0) inventory.setSelectedSlot(previousSlot);
                previousSlot = -1;
                waitingForUseToFinish = false;
                cooldown = 12;
            }
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (player.isUsingItem() || player.getHealth() > healthThreshold.value) return;

        int slot = hotbarSlot.value - 1;
        ItemStack stack = inventory.getItem(slot);
        if (stack.isEmpty() || !(stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION))) return;

        previousSlot = inventory.getSelectedSlot();
        inventory.setSelectedSlot(slot);
        mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);

        // Drinking potions remain in use for several ticks. Splash/lingering
        // potions finish immediately, so restore their previous slot next tick.
        waitingForUseToFinish = true;
    }
}
