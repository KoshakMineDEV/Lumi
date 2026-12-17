package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBlock;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockSnowBrickDoubleSlab extends BlockSolidMeta {

    public BlockSnowBrickDoubleSlab() {
        this(0);
    }

    public BlockSnowBrickDoubleSlab(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return SNOW_BRICK_DOUBLE_SLAB;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.SNOW_BRICK_DOUBLE_SLAB;
    }

    @Override
    public String getName() {
        return "Double Snow Brick Slab";
    }

    @Override
    public double getHardness() {
        return 0.5;
    }

    @Override
    public double getResistance() {
        return 0.5;
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_SHOVEL;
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
        return BlockColor.SNOW_BLOCK_COLOR;
    }

    @Override
    public Item toItem() {
        return new ItemBlock(Block.get(SNOW_BRICK_SLAB));
    }

    @Override
    public Item[] getDrops(Item item) {
        return this.canHarvest(item) ? new Item[]{new ItemBlock(Block.get(SNOW_BRICK_SLAB), 0, 2)}
                : Item.EMPTY_ARRAY;
    }
}
