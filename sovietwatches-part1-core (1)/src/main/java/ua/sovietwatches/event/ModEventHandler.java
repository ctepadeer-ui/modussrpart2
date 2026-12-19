package ua.sovietwatches.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import ua.sovietwatches.SovietWatchesMod;
import ua.sovietwatches.init.ModItems;

@Mod.EventBusSubscriber(modid = SovietWatchesMod.MODID)
public class ModEventHandler {
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.isInWater() && hasWatch(player, ModItems.WATCH_VOSTOK_AMPHIBIA)) {
            event.setNewSpeed(event.getNewSpeed() * 3.2F);
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            long safeUntil = player.getEntityData().getLong("sovietwatches_safe_fall_until");
            if (player.world.getTotalWorldTime() <= safeUntil) {
                event.setCanceled(true);
            }
        }
    }

    private static boolean hasWatch(EntityPlayer player, net.minecraft.item.Item watchItem) {
        for (ItemStack stack : player.inventory.mainInventory) {
            if (!stack.isEmpty() && stack.getItem() == watchItem) {
                return true;
            }
        }
        return player.getHeldItemOffhand().getItem() == watchItem;
    }
}
