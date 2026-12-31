package fermiummixins.handlers.openterraingenerator;

import fermiummixins.util.StructureBlockCache;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class StructureBlockUnloadHandler {
	
	private static int tickCounter = 0;
	
	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if(event.phase != TickEvent.Phase.END) return;
		if(++tickCounter < 100) return;
		tickCounter = 0;
		StructureBlockCache.unloadIdle();
	}
}
