package fermiummixins.wrapper;

public interface IInventorySyncPlayer {
	
	/**
	 * @param compared if the result of the click gets compared with what the client expects, which resends the inventory if it is different
	 */
	void fermiummixins$onSlotClick(boolean compared);
	
	boolean fermiummixins$isHandlingClickPacket();
	
	void fermiummixins$setHandlingClickPacket(boolean handling);
}
