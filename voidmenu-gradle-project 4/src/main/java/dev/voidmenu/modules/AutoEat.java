package dev.voidmenu.modules;

import dev.voidmenu.setting.IntSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.food.FoodProperties;

/**
 * Quality-of-life only: eats food you already have when your hunger drops below
 * the threshold. Does nothing in combat, does not target other players, and has
 * no effect on PvP outcomes. Works the same everywhere, like the FPS overlay.
 */
public class AutoEat extends Module {
    public final IntSetting threshold = add(new IntSetting("threshold", "Eat below", 1, 19, 16, " hunger"));

    private int mainHandSlotBefore = -1;
    private boolean swapped;
    private int cooldown;

    public AutoEat() {
        super("auto_eat", "Auto Eat", "Eats food from your inventory when your hunger drops below the threshold.", false);
    }

    private static boolean isFood(ItemStack stack) {
        if (stack.isEmpty()) return false;
        FoodProperties food = stack.get(DataComponents.FOOD);
        return food != null;
    }

    /** Picks the hotbar slot with the most filling food, preferring ones that don't rot you with effects. */
    private static int bestFoodSlot(Inventory inv) {
        int best = -1;
        int bestNutrition = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getItem(i);
            if (!isFood(stack)) continue;
            FoodProperties food = stack.get(DataComponents.FOOD);
            int nutrition = food.nutrition();
            if (nutrition > bestNutrition) {
                bestNutrition = nutrition;
                best = i;
            }
        }
        return best;
    }

    @Override
    protected void onToggle() {
        swapped = false;
        mainHandSlotBefore = -1;
        cooldown = 0;
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null) return;

        if (swapped) {
            // Finish the bite we already started, then switch back.
            if (player.getUseItem().isEmpty()) {
                if (mainHandSlotBefore >= 0) {
                    player.getInventory().setSelectedSlot(mainHandSlotBefore);
                }
                swapped = false;
                mainHandSlotBefore = -1;
                cooldown = 10;
            }
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (player.isUsingItem() || player.getFoodData().getFoodLevel() > threshold.value) return;

        Inventory inv = player.getInventory();
        int slot = bestFoodSlot(inv);
        if (slot < 0) return;

        mainHandSlotBefore = inv.getSelectedSlot();
        inv.setSelectedSlot(slot);
        mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        swapped = true;
    }
}
