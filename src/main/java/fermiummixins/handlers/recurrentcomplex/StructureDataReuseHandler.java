package fermiummixins.handlers.recurrentcomplex;

import fermiummixins.util.StructureDataReuse;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class StructureDataReuseHandler {
	
	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if(event.phase == TickEvent.Phase.END) StructureDataReuse.clear();
	}
}