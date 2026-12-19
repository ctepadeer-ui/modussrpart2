package ua.sovietwatches.init;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ua.sovietwatches.SovietWatchesMod;
import ua.sovietwatches.item.ItemSovietWatch;
import ua.sovietwatches.item.WatchType;

@Mod.EventBusSubscriber(modid = SovietWatchesMod.MODID)
public class ModItems {
    public static final Item WATCH_KOMANDIRSKIE = new ItemSovietWatch(WatchType.KOMANDIRSKIE);
    public static final Item WATCH_RAKETA_COPERNICUS = new ItemSovietWatch(WatchType.RAKETA_COPERNICUS);
    public static final Item WATCH_SLAVA_TANK = new ItemSovietWatch(WatchType.SLAVA_TANK);
    public static final Item WATCH_VOSTOK_AMPHIBIA = new ItemSovietWatch(WatchType.VOSTOK_AMPHIBIA);
    public static final Item WATCH_POLJOT_STURMANSKIE = new ItemSovietWatch(WatchType.POLJOT_STURMANSKIE);

    public static final Item[] ALL_WATCHES = new Item[] {
        WATCH_KOMANDIRSKIE,
        WATCH_RAKETA_COPERNICUS,
        WATCH_SLAVA_TANK,
        WATCH_VOSTOK_AMPHIBIA,
        WATCH_POLJOT_STURMANSKIE
    };

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(ALL_WATCHES);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Item item : ALL_WATCHES) {
            if (item.getRegistryName() != null) {
                ModelLoader.setCustomModelResourceLocation(
                    item,
                    0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory")
                );
            }
        }
    }
}
