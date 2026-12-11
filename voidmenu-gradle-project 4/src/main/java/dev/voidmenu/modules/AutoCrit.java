package dev.voidmenu.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Automatically calculates the critical-hit timing window and jumps/attacks locally.
 * The normal attack key must be held. No VOID Menu server-permission handshake is used.
 */
public class AutoCrit extends Module {
    private boolean jumpedForAttack;
    private boolean attackedThisJump;

    public AutoCrit() {
        super("auto_crit", "Auto Crit",
                "Calculates jump/fall timing and attacks during the critical-hit window. Hold attack.",
                false);
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || !mc.options.keyAttack.isDown()) {
            reset();
            return;
        }

        if (!(mc.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !target.isAlive()) {
            reset();
            return;
        }

        // Critical hits cannot occur while sprinting. Stop sprinting before the jump.
        if (player.isSprinting()) {
            player.setSprinting(false);
        }

        // Start one jump for each attack. The next attack is armed after landing.
        if (player.onGround()) {
            attackedThisJump = false;
            jumpedForAttack = false;
            if (player.getAttackStrengthScale(0.5F) >= 0.9F) {
                player.jumpFromGround();
                jumpedForAttack = true;
            }
            return;
        }

        // Wait until the player is actually descending; attacking while rising is not a crit.
        if (!jumpedForAttack || attackedThisJump || player.fallDistance <= 0.0F) return;
        if (player.isInWater() || player.onClimbable() || player.isPassenger()
                || player.isFallFlying() || player.isSprinting()) return;
        if (player.getAttackStrengthScale(0.5F) < 0.9F) return;

        mc.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);
        attackedThisJump = true;
    }

    @Override
    protected void onToggle() {
        reset();
    }

    private void reset() {
        jumpedForAttack = false;
        attackedThisJump = false;
    }
}
