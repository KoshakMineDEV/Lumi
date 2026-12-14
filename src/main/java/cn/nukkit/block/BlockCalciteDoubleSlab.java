package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBlock;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockCalciteDoubleSlab extends BlockSolidMeta {

    public BlockCalciteDoubleSlab() {
        this(0);
    }

    public BlockCalciteDoubleSlab(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return CALCITE_DOUBLE_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.CALCITE_DOUBLE_SLAB;
    }

    @Override
    public String getName() {
        return "Double Calcite Slab";
    }

    @Override
    public double getHardness() {
        return 0.75;
    }

    @Override
    public double getResistance() {
        return 0.75;
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_PICKAXE;
    }

    @Override
    public int getToolTier() {
        return ItemTool.TIER_WOODEN;
    }

    @Override
    public boolean canHarvestWithHand() {
        return false;
    }

    @Override
    public BlockColor getColor() {
        return BlockColor.QUARTZ_BLOCK_COLOR;
    }

    protected int getSingleSlabId() {
        return CALCITE_SLAB;
    }

    @Override
    public Item toItem() {
        return new ItemBlock(Block.get(this.getSingleSlabId()));
    }

    @Override
    public Item[] getDrops(Item item) {
        return this.canHarvest(item) ? new Item[]{new ItemBlock(Block.get(this.getSingleSlabId()), 0, 2)}
                : Item.EMPTY_ARRAY;
    }
}
