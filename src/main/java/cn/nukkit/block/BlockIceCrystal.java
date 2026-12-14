package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.level.Level;

public class BlockIceCrystal extends BlockAmethystBud {

    public BlockIceCrystal() {
        this(0);
    }

    public BlockIceCrystal(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return ICE_CRYSTAL;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.ICE_CRYSTAL;
    }

    @Override
    public String getName() {
        return "Ice Crystal";
    }

    @Override
    protected String getSizeName() {
        return "Ice Crystal";
    }

    @Override
    protected int getCrystalHeight() {
        return 7;
    }

    @Override
    protected int getCrystalOffset() {
        return 3;
    }

    @Override
    public int getLightLevel() {
        return 4;
    }

    @Override
    public BlockColor getColor() {
        return BlockColor.ICE_BLOCK_COLOR;
    }

    @Override
    public Item[] getDrops(Item item) {
        return new Item[]{this.toItem()};
    }

    @Override
    public int onUpdate(int type) {
        if (type == Level.BLOCK_UPDATE_NORMAL && !Block.canConnectToFullSolid(this.getSide(this.getBlockFace().getOpposite()))) {
            this.getLevel().useBreakOn(this);
            return type;
        }
        return super.onUpdate(type);
    }
}
