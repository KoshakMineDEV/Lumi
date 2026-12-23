package cn.nukkit.block;

import cn.nukkit.item.*;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.item.enchantment.EnchantmentEfficiency;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LeavesBreakTimeTest {
    private Block[] leaves() {
        return new Block[]{new BlockLeaves(0), new BlockLeaves(1), new BlockLeaves(2), new BlockLeaves(3),
                new BlockLeaves2(0), new BlockLeaves2(1), new BlockAzaleaLeaves(), new BlockAzaleaLeavesFlowered(),
                new BlockLeavesMangrove(), new BlockCherryLeaves(), new BlockLeavesPaleOak()};
    }

    @Test
    void hoesUseTheirTierSpeedOnLeaves() {
        Item[] hoes = {new ItemHoeWood(), new ItemHoeStone(), new ItemHoeCopper(), new ItemHoeIron(),
                new ItemHoeDiamond(), new ItemHoeNetherite(), new ItemHoeGold()};
        double[] speeds = {2, 4, 5, 6, 8, 9, 12};
        for (Block leaf : leaves()) {
            for (int i = 0; i < hoes.length; i++) {
                assertEquals(0.3 / speeds[i], leaf.calculateBreakTime(hoes[i]), 1e-9,
                        leaf.getName() + " with " + hoes[i].getName());
            }
        }
    }

    @Test
    void efficiencySpeedsUpHoesOnLeaves() {
        Item hoe = new ItemHoeDiamond() {
            @Override
            public Enchantment getEnchantment(int id) {
                return id == Enchantment.ID_EFFICIENCY ? new EnchantmentEfficiency().setLevel(3) : null;
            }
        };
        for (Block leaf : leaves()) {
            assertEquals(0.3 / 18, leaf.calculateBreakTime(hoe), 1e-9, leaf.getName());
        }
    }

    @Test
    void shearsAndHandsKeepTheirLeafSpeeds() {
        for (Block leaf : leaves()) {
            assertEquals(0.3 / 5, leaf.calculateBreakTime(new ItemShears()), 1e-9, leaf.getName());
            assertEquals(0.3, leaf.calculateBreakTime(new Item(Item.AIR)), 1e-9, leaf.getName());
        }
    }

    @Test
    void unrelatedBlocksKeepTheirToolSpeeds() {
        assertEquals(0.5 * 1.5 / 8, new BlockHayBale().calculateBreakTime(new ItemHoeDiamond()), 1e-9);
        assertEquals(1.5 * 5, new BlockStone().calculateBreakTime(new ItemHoeDiamond()), 1e-9);
        assertEquals(1.5 * 1.5 / 8, new BlockStone().calculateBreakTime(new ItemPickaxeDiamond()), 1e-9);
        assertEquals(4 * 1.5 / 15, new BlockCobweb().calculateBreakTime(new ItemShears()), 1e-9);
    }
}
