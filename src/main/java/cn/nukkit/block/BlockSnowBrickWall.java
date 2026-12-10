package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;

public class BlockSnowBrickWall extends BlockWall {

    public BlockSnowBrickWall() {
        this(0);
    }

    public BlockSnowBrickWall(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return SNOW_BRICK_WALL;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.SNOW_BRICK_WALL;
    }

    @Override
    public String getName() {
        return "Snow Brick Wall";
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
    public BlockColor getColor() {
        return BlockColor.SNOW_BLOCK_COLOR;
    }
}
