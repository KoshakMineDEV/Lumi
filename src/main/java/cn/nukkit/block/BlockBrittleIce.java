package cn.nukkit.block;

import cn.nukkit.block.data.BlockColor;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBlock;
import cn.nukkit.item.ItemNamespaceId;
import cn.nukkit.item.ItemTool;
import cn.nukkit.item.enchantment.Enchantment;

public class BlockBrittleIce extends BlockSolidMeta {

    public BlockBrittleIce() {
        this(0);
    }

    public BlockBrittleIce(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return BRITTLE_ICE;
    }

    @Override
    public String getIdentifier() {
        return ItemNamespaceId.BRITTLE_ICE;
    }

    @Override
    public String getName() {
        return "Brittle Ice";
    }

    public int getAge() {
        return this.getDamage();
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
    public double getFrictionFactor() {
        return 0.98;
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_PICKAXE;
    }

    @Override
    public boolean canSilkTouch() {
        return true;
    }

    @Override
    public Item toItem() {
        return new ItemBlock(Block.get(BRITTLE_ICE));
    }

    @Override
    public Item[] getDrops(Item item) {
        return item.hasEnchantment(Enchantment.ID_SILK_TOUCH) ? new Item[]{this.toItem()} : Item.EMPTY_ARRAY;
    }

    @Override
    public BlockColor getColor() {
        return BlockColor.ICE_BLOCK_COLOR;
    }
}
