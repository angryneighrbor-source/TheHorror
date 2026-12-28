package com.openai.thehollow.world;

import com.openai.thehollow.entity.EntityStalker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class HorrorEvents {
    private static final String BOOK_GIVEN = "thehollow_book_given";
    private static final String NEXT_HAUNT = "thehollow_next_haunt";

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        EntityPlayer player = event.player;
        if (player.world.isRemote) return;
        NBTTagCompound persistent = player.getEntityData();
        if (!persistent.getBoolean(BOOK_GIVEN)) {
            ItemStack journal = makeJournal();
            if (!player.inventory.addItemStackToInventory(journal)) player.dropItem(journal, false);
            persistent.setBoolean(BOOK_GIVEN, true);
            player.sendMessage(new TextComponentString("§4[THE HOLLOW] §cВнимание: в этом мире есть хоррор-события. Они нарастают со временем. Прочитай найденный дневник."));
        }
    }

    private ItemStack makeJournal() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList pages = new NBTTagList();
        pages.appendTag(new NBTTagString("{\"text\":\"ДНЕВНИК ШАХТЁРА\\n\\nЕсли ты читаешь это, значит, оно уже заметило тебя. Сначала будут только шорохи. Потом — стук там, где никого нет. Не пытайся найти источник каждого звука.\\n\\nХоррор нарастает постепенно.\"}"));
        pages.appendTag(new NBTTagString("{\"text\":\"КАК ОСТАНОВИТЬ ЭТО\\n\\n1. Ищи руду Пустоты глубоко под землёй: примерно Y 5–26. Переплавь необработанный осколок в слиток Пустоты.\\n\\n2. Ещё глубже, ниже Y 13, встречается редкая Эхо-руда. Добудь кристаллы Эха. Для обеих руд нужна железная кирка или лучше.\"}"));
        pages.appendTag(new NBTTagString("{\"text\":\"3. На верстаке собери Ядро ритуала из 4 слитков Пустоты и 4 кристаллов Эха.\\n\\n4. Затем создай Печать Пустоты: Ядро ритуала, Звезда Незера, 4 алмаза и 3 слитка Пустоты.\\n\\n5. Сделай Каменный пьедестал из 6 каменных кирпичей и 1 золотого слитка. Поставь его, возьми Печать в руку и нажми ПКМ по пьедесталу. Печать будет израсходована, а хоррор-события этого мира прекратятся.\"}"));
        pages.appendTag(new NBTTagString("{\"text\":\"ПОСЛЕДНЯЯ ЗАПИСЬ\\n\\nНе путай тишину с безопасностью. Если туман стал густым, значит, оно рядом. Не стой в пещере без выхода. И помни: обычные факелы не запечатывают то, что пришло из глубины.\"}"));
        tag.setTag("pages", pages);
        tag.setString("title", "Дневник из глубины");
        tag.setString("author", "Неизвестный шахтёр");
        book.setTagCompound(tag);
        return book;
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote || event.world.provider.getDimension() != 0) return;
        HorrorWorldData.get(event.world).advance();
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        EntityPlayer player = event.player;
        World world = player.world;
        HorrorWorldData data = HorrorWorldData.get(world);
        if (!data.isActive()) return;

        long elapsed = data.getElapsedTicks();
        int stage = elapsed < 6000L ? 0 : elapsed < 15000L ? 1 : elapsed < 26000L ? 2 : elapsed < 42000L ? 3 : 4;
        if (stage == 0) return;

        NBTTagCompound persistent = player.getEntityData();
        long next = persistent.getLong(NEXT_HAUNT);
        if (world.getTotalWorldTime() < next) return;

        int delay;
        if (stage == 1) delay = 2600 + world.rand.nextInt(2200);
        else if (stage == 2) delay = 1900 + world.rand.nextInt(1700);
        else if (stage == 3) delay = 1300 + world.rand.nextInt(1500);
        else delay = 900 + world.rand.nextInt(1100);
        persistent.setLong(NEXT_HAUNT, world.getTotalWorldTime() + delay);

        if (stage == 1) {
            player.sendMessage(new TextComponentString("§8Кажется, где-то далеко прошептали твоё имя..."));
            world.playSound(null, player.getPosition(), ModSounds.WHISPER, SoundCategory.AMBIENT, 0.42F, 0.85F + world.rand.nextFloat() * 0.25F);
            return;
        }
        if (stage == 2) {
            if (world.rand.nextBoolean()) {
                player.sendMessage(new TextComponentString("§7Тук... тук... §8Но рядом нет ни двери, ни дома."));
                world.playSound(null, player.getPosition().offset(EnumFacing.NORTH, 5), ModSounds.KNOCK, SoundCategory.AMBIENT, 0.7F, 0.8F);
            } else {
                world.playSound(null, player.getPosition(), ModSounds.WHISPER, SoundCategory.AMBIENT, 0.65F, 0.7F);
            }
            return;
        }

        if (stage >= 3 && !world.isDaytime() && !hasNearbyStalker(world, player)) {
            spawnStalker(world, player);
            player.sendMessage(new TextComponentString("§4Не оборачивайся. §8Ты слышишь шаги позади."));
            if (world.rand.nextInt(stage == 3 ? 5 : 3) == 0) {
                world.playSound(null, player.getPosition(), ModSounds.SCREAM, SoundCategory.AMBIENT, 0.85F, 0.9F);
            } else {
                world.playSound(null, player.getPosition(), ModSounds.KNOCK, SoundCategory.AMBIENT, 0.8F, 0.65F);
            }
        } else {
            world.playSound(null, player.getPosition(), ModSounds.WHISPER, SoundCategory.AMBIENT, 0.8F, 0.62F);
            if (stage == 4 && world.rand.nextInt(4) == 0) {
                player.sendMessage(new TextComponentString("§4[?] §8Я вижу свет твоих факелов."));
            }
        }
    }

    private boolean hasNearbyStalker(World world, EntityPlayer player) {
        return !world.getEntitiesWithinAABB(EntityStalker.class, player.getEntityBoundingBox().grow(48.0D)).isEmpty();
    }

    private void spawnStalker(World world, EntityPlayer player) {
        double angle = world.rand.nextDouble() * Math.PI * 2.0D;
        int distance = 17 + world.rand.nextInt(9);
        int x = (int) Math.floor(player.posX + Math.cos(angle) * distance);
        int z = (int) Math.floor(player.posZ + Math.sin(angle) * distance);
        BlockPos base = new BlockPos(x, MathHelper.floor(player.posY), z);
        BlockPos spawnPos = null;
        // Search near the player's current vertical level, so caves are haunted too.
        for (int dy = 0; dy <= 10 && spawnPos == null; dy++) {
            BlockPos down = base.down(dy);
            BlockPos up = base.up(dy);
            if (isSafeSpawnSpot(world, down)) spawnPos = down;
            else if (dy > 0 && isSafeSpawnSpot(world, up)) spawnPos = up;
        }
        if (spawnPos == null) return;
        EntityStalker stalker = new EntityStalker(world);
        stalker.setLocationAndAngles(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                world.rand.nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(stalker);
    }

    private boolean isSafeSpawnSpot(World world, BlockPos pos) {
        if (!world.isBlockLoaded(pos) || !world.isAirBlock(pos) || !world.isAirBlock(pos.up())) return false;
        net.minecraft.block.state.IBlockState floor = world.getBlockState(pos.down());
        return !floor.getMaterial().isLiquid() && floor.isSideSolid(world, pos.down(), EnumFacing.UP);
    }
}
