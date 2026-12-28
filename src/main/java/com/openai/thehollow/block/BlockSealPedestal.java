package com.openai.thehollow.block;

import com.openai.thehollow.TheHollow;
import com.openai.thehollow.item.ModItems;
import com.openai.thehollow.world.HorrorWorldData;
import com.openai.thehollow.world.ModSounds;
import com.openai.thehollow.entity.EntityStalker;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class BlockSealPedestal extends Block {
    public BlockSealPedestal() {
        super(Material.ROCK);
        setRegistryName(TheHollow.MODID, "seal_pedestal");
        setUnlocalizedName(TheHollow.MODID + ".seal_pedestal");
        setHardness(3.0F);
        setResistance(15.0F);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.DECORATIONS);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, net.minecraft.block.state.IBlockState state,
                                    EntityPlayer player, EnumHand hand, EnumFacing facing,
                                    float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty() || held.getItem() != ModItems.SEAL_TABLET) {
            if (world.isRemote) {
                player.sendStatusMessage(new TextComponentString("§7Пьедестал ждёт печать из глубин. Нужна §5Печать Пустоты§7."), true);
            }
            return true;
        }
        if (!world.isRemote) {
            HorrorWorldData data = HorrorWorldData.get(world);
            if (!data.isActive()) {
                player.sendMessage(new TextComponentString("§aПустота уже запечатана. Тишина вернулась."));
                return true;
            }
            data.setActive(false);
            if (!player.capabilities.isCreativeMode) held.shrink(1);
            world.playSound(null, pos, ModSounds.SEAL, SoundCategory.BLOCKS, 1.0F, 0.75F);
            for (EntityStalker stalker : world.getEntitiesWithinAABB(EntityStalker.class,
                    new AxisAlignedBB(pos).grow(256.0D))) {
                stalker.setDead();
            }
            world.getMinecraftServer().getPlayerList().sendMessage(
                    new TextComponentString("§6[THE HOLLOW] §fПечать сомкнулась. Шёпот стих. Эта история закончена."));
            player.sendMessage(new TextComponentString("§aТы запечатал Пустоту. Хоррор-события этого мира отключены."));
        }
        return true;
    }
}
