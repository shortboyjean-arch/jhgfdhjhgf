package dev.voidmenu.modules;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Every ore gets its own default color, including deepslate and nether variants. */
public enum OreType {
    COAL("Coal", Blocks.COAL_ORE, 0x9E9E9E, false, false),
    DEEPSLATE_COAL("Deepslate coal", Blocks.DEEPSLATE_COAL_ORE, 0x6E6E6E, false, false),
    IRON("Iron", Blocks.IRON_ORE, 0xE8C4A8, true, false),
    DEEPSLATE_IRON("Deepslate iron", Blocks.DEEPSLATE_IRON_ORE, 0xB8957A, true, false),
    COPPER("Copper", Blocks.COPPER_ORE, 0xFF8C5A, false, false),
    DEEPSLATE_COPPER("Deepslate copper", Blocks.DEEPSLATE_COPPER_ORE, 0xC8643C, false, false),
    GOLD("Gold", Blocks.GOLD_ORE, 0xFFE135, true, false),
    DEEPSLATE_GOLD("Deepslate gold", Blocks.DEEPSLATE_GOLD_ORE, 0xD4AF20, true, false),
    REDSTONE("Redstone", Blocks.REDSTONE_ORE, 0xFF2020, true, false),
    DEEPSLATE_REDSTONE("Deepslate redstone", Blocks.DEEPSLATE_REDSTONE_ORE, 0xB81414, true, false),
    LAPIS("Lapis", Blocks.LAPIS_ORE, 0x3F6BFF, true, false),
    DEEPSLATE_LAPIS("Deepslate lapis", Blocks.DEEPSLATE_LAPIS_ORE, 0x2A45B5, true, false),
    DIAMOND("Diamond", Blocks.DIAMOND_ORE, 0x4DF5FF, true, false),
    DEEPSLATE_DIAMOND("Deepslate diamond", Blocks.DEEPSLATE_DIAMOND_ORE, 0x26B8C8, true, false),
    EMERALD("Emerald", Blocks.EMERALD_ORE, 0x2BFF6A, true, false),
    DEEPSLATE_EMERALD("Deepslate emerald", Blocks.DEEPSLATE_EMERALD_ORE, 0x18B84A, true, false),
    NETHER_GOLD("Nether gold", Blocks.NETHER_GOLD_ORE, 0xFFB300, true, true),
    NETHER_QUARTZ("Nether quartz", Blocks.NETHER_QUARTZ_ORE, 0xF4EFE6, false, true),
    ANCIENT_DEBRIS("Ancient debris", Blocks.ANCIENT_DEBRIS, 0xB5651D, true, true);

    private static final Map<Block, OreType> BY_BLOCK = new IdentityHashMap<>();

    static {
        for (OreType t : values()) BY_BLOCK.put(t.block, t);
    }

    public final String displayName;
    public final Block block;
    public final int defaultColor;
    public final boolean defaultOn;
    public final boolean nether;

    OreType(String displayName, Block block, int defaultColor, boolean defaultOn, boolean nether) {
        this.displayName = displayName;
        this.block = block;
        this.defaultColor = defaultColor;
        this.defaultOn = defaultOn;
        this.nether = nether;
    }

    public static OreType byBlock(Block block) {
        return BY_BLOCK.get(block);
    }
}
