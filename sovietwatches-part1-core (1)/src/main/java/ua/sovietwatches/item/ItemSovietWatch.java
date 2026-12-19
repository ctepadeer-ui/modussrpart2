package ua.sovietwatches.item;

import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ua.sovietwatches.SovietWatchesMod;
import ua.sovietwatches.advancement.ModAdvancements;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSovietWatch extends Item {
    private final WatchType watchType;

    public ItemSovietWatch(WatchType type) {
        this.watchType = type;
        setRegistryName(SovietWatchesMod.MODID, type.registryName);
        setUnlocalizedName(SovietWatchesMod.MODID + "." + type.registryName);
        setCreativeTab(SovietWatchesMod.TAB_WATCHES);
        setMaxStackSize(1);
    }

    public WatchType getWatchType() {
        return watchType;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (playerIn.getCooldownTracker().hasCooldown(this)) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }

        if (!worldIn.isRemote && playerIn instanceof EntityPlayerMP) {
            EntityPlayerMP mp = (EntityPlayerMP) playerIn;
            applyWatchAbility(worldIn, mp, stack);
            playerIn.getCooldownTracker().setCooldown(this, watchType.cooldownSeconds * 20);
            worldIn.playSound(null, playerIn.getPosition(), SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.PLAYERS, 0.8F, 1.4F);

            // Track total uses in player persisted NBT for 10x and 50x advancements
            NBTTagCompound data = mp.getEntityData();
            int uses = data.getInteger("sovietwatches_uses") + 1;
            data.setInteger("sovietwatches_uses", uses);

            ModAdvancements.WATCH_EVENT_TRIGGER.trigger(mp, "use_any_watch");
            ModAdvancements.WATCH_EVENT_TRIGGER.trigger(mp, "use_" + watchType.name().toLowerCase());
            if (uses >= 10) ModAdvancements.WATCH_EVENT_TRIGGER.trigger(mp, "use_watch_10");
            if (uses >= 50) ModAdvancements.WATCH_EVENT_TRIGGER.trigger(mp, "use_watch_50");
            if (watchType == WatchType.POLJOT_STURMANSKIE && mp.posY >= 200.0) {
                ModAdvancements.WATCH_EVENT_TRIGGER.trigger(mp, "use_sturmanskie_high_altitude");
            }
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    private void applyWatchAbility(World world, EntityPlayerMP player, ItemStack stack) {
        switch (watchType) {
            case KOMANDIRSKIE:
                player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 30 * 20, 0));
                player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 30 * 20, 0));
                AxisAlignedBB box = player.getEntityBoundingBox().grow(14.0);
                for (EntityWolf wolf : world.getEntitiesWithinAABB(EntityWolf.class, box)) {
                    if (wolf.isTamed()) {
                        wolf.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 30 * 20, 0));
                        wolf.addPotionEffect(new PotionEffect(MobEffects.SPEED, 30 * 20, 0));
                    }
                }
                for (EntityIronGolem golem : world.getEntitiesWithinAABB(EntityIronGolem.class, box)) {
                    golem.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 30 * 20, 0));
                }
                player.sendStatusMessage(new TextComponentString(TextFormatting.GOLD + "[Командирські] " + formatWorldClock(world)), true);
                break;

            case RAKETA_COPERNICUS:
                player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 60 * 20, 0));
                player.addPotionEffect(new PotionEffect(MobEffects.LUCK, 60 * 20, 0));
                BlockPos center = player.getPosition();
                for (BlockPos pos : BlockPos.getAllInBox(center.add(-2, -1, -2), center.add(2, 1, 2))) {
                    IBlockState state = world.getBlockState(pos);
                    if (state.getBlock() instanceof BlockCrops) {
                        BlockCrops crops = (BlockCrops) state.getBlock();
                        if (!crops.isMaxAge(state)) {
                            crops.grow(world, pos, state);
                        }
                    }
                }
                String weather = world.isRaining() ? "Опади" : "Ясно";
                player.sendStatusMessage(new TextComponentString(TextFormatting.AQUA + "[Коперник] Погода: " + weather + " · " + formatWorldClock(world)), true);
                break;

            case SLAVA_TANK:
                player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 25 * 20, 1));
                player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 25 * 20, 0));
                for (ItemStack armor : player.getArmorInventoryList()) {
                    if (!armor.isEmpty() && armor.isItemDamaged()) {
                        armor.setItemDamage(Math.max(0, armor.getItemDamage() - 12));
                    }
                }
                player.sendStatusMessage(new TextComponentString(TextFormatting.YELLOW + "[Слава Танк] Броню укріплено!"), true);
                break;

            case VOSTOK_AMPHIBIA:
                player.addPotionEffect(new PotionEffect(MobEffects.WATER_BREATHING, 90 * 20, 0));
                player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 90 * 20, 0));
                player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 90 * 20, 1));
                player.sendStatusMessage(new TextComponentString(TextFormatting.DARK_AQUA + "[Амфібія 200м] Режим занурення активовано"), true);
                break;

            case POLJOT_STURMANSKIE:
                player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 40 * 20, 1));
                player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 40 * 20, 1));
                player.addPotionEffect(new PotionEffect(MobEffects.HASTE, 40 * 20, 1));
                player.getEntityData().setLong("sovietwatches_safe_fall_until", world.getTotalWorldTime() + 40 * 20);
                player.sendStatusMessage(new TextComponentString(
                    TextFormatting.LIGHT_PURPLE + String.format("[Штурманські] X:%d Y:%d Z:%d", (int) player.posX, (int) player.posY, (int) player.posZ)
                ), true);
                break;
        }
    }

    private static String formatWorldClock(World world) {
        long timeOfDay = (world.getWorldTime() + 6000) % 24000;
        int hours = (int) (timeOfDay / 1000);
        int minutes = (int) ((timeOfDay % 1000) * 60 / 1000);
        long day = world.getWorldTime() / 24000 + 1;
        return String.format("День %d · %02d:%02d", day, hours, minutes);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.GOLD + "СРСР · Калібр " + watchType.caliber + " (" + watchType.year + ")");
        tooltip.add(TextFormatting.GRAY + "Перезарядка: " + watchType.cooldownSeconds + " сек (ПКМ)");
        if (worldIn != null) {
            tooltip.add(TextFormatting.AQUA + formatWorldClock(worldIn));
        }
    }
}
