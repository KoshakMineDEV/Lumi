package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockChiseledSoulshale extends BlockSolid {

    @Override
    public int getId() {
        return CHISELED_SOULSHALE;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.CHISELED_SOULSHALE;
    }

    @Override
    public String getName() {
        return "Chiseled Soulshale";
    }

    @Override
    public double getHardness() {
        return 2;
    }

    @Override
    public double getResistance() {
        return 6;
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_PICKAXE;
    }

    @Override
    public BlockColor getColor() {
        return BlockColor.DEEPSLATE_BLOCK_COLOR;
    }
}
