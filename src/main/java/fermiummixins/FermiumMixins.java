package fermiummixins;

import fermiummixins.handlers.ConfigHandler;
import fermiummixins.handlers.PacketHandler;
import fermiummixins.util.ModLoadedUtil;
import fermiummixins.util.StructureBlockCache;
import fermiummixins.wrapper.RoguelikeDungeonsWrapper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import fermiummixins.proxy.CommonProxy;

@Mod(modid = FermiumMixins.MODID, version = FermiumMixins.VERSION, name = FermiumMixins.NAME, dependencies = "required:fermiumbooter@[1.6.0,)")
public class FermiumMixins {
    
    public static final String MODID = "fermiummixins";
    public static final String VERSION = "1.0.17";
    public static final String NAME = "FermiumMixins";
    public static final Logger LOGGER = LogManager.getLogger();

    @SidedProxy(clientSide = "fermiummixins.proxy.ClientProxy", serverSide = "fermiummixins.proxy.CommonProxy")
    public static CommonProxy PROXY;
	
	@Instance(MODID)
	public static FermiumMixins instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        PacketHandler.init();
        FermiumMixins.PROXY.registerSubscribers();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ConfigHandler.refreshConfigs();
    }

    @Mod.EventHandler
    public void serverAboutToStart(FMLServerAboutToStartEvent event) {
        if(ConfigHandler.ROGUELIKEDUNGEONS_CONFIG.dungeonSettingsLoadingPerformance && ModLoadedUtil.isRoguelikeDungeonsLoaded()) RoguelikeDungeonsWrapper.loadSettings();
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        ConfigHandler.clearBiomeCaches();
        StructureBlockCache.unloadAll();
        RoguelikeDungeonsWrapper.loadedSettings = null;
    }
}