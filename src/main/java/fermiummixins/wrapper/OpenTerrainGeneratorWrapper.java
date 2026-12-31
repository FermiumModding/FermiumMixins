package fermiummixins.wrapper;

public abstract class OpenTerrainGeneratorWrapper {
	
	public interface IStructureBlocks {
		
		void fermiummixins$allowUnloading();
		
		void fermiummixins$unloadBlocks();
	}
}