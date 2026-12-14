package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.ItemNamespaceId;

public class BlockPackedIceBrickWall extends BlockWall {

    public BlockPackedIceBrickWall() {
        this(0);
    }

    public BlockPackedIceBrickWall(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return PACKED_ICE_BRICK_WALL;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.PACKED_ICE_BRICK_WALL;
    }

    @Override
    public String getName() {
        return "Packed Ice Brick Wall";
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
    public BlockColor getColor() {
        return BlockColor.ICE_BLOCK_COLOR;
    }
}
