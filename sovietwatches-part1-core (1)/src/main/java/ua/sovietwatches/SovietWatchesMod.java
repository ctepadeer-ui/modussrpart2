package ua.sovietwatches;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import ua.sovietwatches.advancement.ModAdvancements;
import ua.sovietwatches.init.ModItems;

@Mod(
    modid = SovietWatchesMod.MODID,
    name = SovietWatchesMod.NAME,
    version = SovietWatchesMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]"
)
public class SovietWatchesMod {
    public static final String MODID = "sovietwatches";
    public static final String NAME = "Soviet Watches";
    public static final String VERSION = "1.0.0";

    public static final CreativeTabs TAB_WATCHES = new CreativeTabs(MODID) {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(ModItems.WATCH_KOMANDIRSKIE);
        }
    };

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModAdvancements.registerTriggers();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        // Recipes & Advancements are loaded automatically from JSON assets
    }
}
