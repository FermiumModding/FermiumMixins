package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.pg85.otg.configuration.io.FileSettingsReaderOTGPlus;
import com.pg85.otg.customobjects.bo4.BO4Config;
import com.pg85.otg.customobjects.bo4.bo4function.BO4BlockFunction;
import com.pg85.otg.customobjects.bo4.bo4function.BO4RandomBlockFunction;
import fermiummixins.FermiumMixins;
import fermiummixins.util.StructureBlockCache;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;
import org.apache.logging.log4j.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.io.File;
import java.lang.reflect.Field;

@Mixin(BO4Config.class)
public abstract class BO4Config_BlockUnloadMixin implements OpenTerrainGeneratorWrapper.IStructureBlocks {
	
	@Shadow(remap = false)
	public boolean isBO4Data;
	
	@Unique
	private boolean fermiummixins$canUnload = false;
	
	@Unique
	private int fermiummixins$blockCount = 0;
	
	@Unique
	private int fermiummixins$blockBytes = 0;
	
	@ModifyExpressionValue(
			method = {
					"getBlocks(Z)[Lcom/pg85/otg/customobjects/bo4/bo4function/BO4BlockFunction;",
					"getSmoothingHeightMap(Lcom/pg85/otg/customobjects/bo4/BO4;Z)[[Lcom/pg85/otg/customobjects/bo4/bo4function/BO4BlockFunction;"
			},
			at = @At(value = "FIELD", target = "Lcom/pg85/otg/customobjects/bo4/BO4Config;blocks:[Lcom/pg85/otg/customobjects/bo4/bo4function/BO4BlockFunction;"),
			remap = false
	)
	private BO4BlockFunction[] fermiummixins_openTerrainGeneratorBO4Config_getBlocks(BO4BlockFunction[] blocks) {
		if(!this.fermiummixins$canUnload) return blocks;
		if(blocks == null) blocks = this.fermiummixins$reloadBlocks();
		StructureBlockCache.onUsed(this, this.fermiummixins$blockBytes);
		return blocks;
	}
	
	@Override
	public void fermiummixins$allowUnloading() {
		//BO4Data already does not keep its blocks loaded
		if(this.fermiummixins$canUnload || this.isBO4Data || fermiummixins$blocksField == null) return;
		//OTG may rename the file after loading it
		if(!((BO4Config)(Object)this).getFile().isFile()) return;
		
		try {
			BO4BlockFunction[] blocks = (BO4BlockFunction[])fermiummixins$blocksField.get(this);
			if(blocks == null) return;
			this.fermiummixins$blockCount = blocks.length;
			this.fermiummixins$blockBytes = fermiummixins$estimateBytes(blocks);
		}
		catch(ReflectiveOperationException ex) {
			return;
		}
		this.fermiummixins$canUnload = true;
		StructureBlockCache.onUsed(this, this.fermiummixins$blockBytes);
	}
	
	@Override
	public void fermiummixins$unloadBlocks() {
		this.fermiummixins$setBlocks(null);
	}
	
	@Unique
	private BO4BlockFunction[] fermiummixins$reloadBlocks() {
		String name = ((BO4Config)(Object)this).getName();
		File file = ((BO4Config)(Object)this).getFile();
		BO4BlockFunction[] blocks = null;
		try {
			//Only take the blocks from the reloaded config, this config keeps state such as how often it has spawned
			if(file.isFile()) blocks = new BO4Config(new FileSettingsReaderOTGPlus(name, file), true).getBlocks();
		}
		catch(Exception ex) {
			FermiumMixins.LOGGER.log(Level.WARN, "FermiumMixins failed to reload blocks of OTG structure " + name, ex);
		}
		
		if(blocks == null) blocks = new BO4BlockFunction[0];
		if(blocks.length != this.fermiummixins$blockCount) {
			FermiumMixins.LOGGER.log(Level.WARN, "FermiumMixins reloaded OTG structure " + name + " with " + blocks.length + " blocks instead of " + this.fermiummixins$blockCount + ", was its file changed?");
			this.fermiummixins$blockCount = blocks.length;
		}
		this.fermiummixins$blockBytes = fermiummixins$estimateBytes(blocks);
		this.fermiummixins$setBlocks(blocks);
		return blocks;
	}
	
	@Unique
	private void fermiummixins$setBlocks(BO4BlockFunction[] blocks) {
		try {
			fermiummixins$blocksField.set(this, blocks);
		}
		catch(ReflectiveOperationException ignored) { }
	}
	
	@Unique
	private static int fermiummixins$estimateBytes(BO4BlockFunction[] blocks) {
		int bytes = 0;
		for(BO4BlockFunction block : blocks) {
			bytes += block instanceof BO4RandomBlockFunction ? 112 : 28;
		}
		return bytes;
	}
	
	//Older versions such as 9.5 store blocks in a different format, don't unload anything there
	@Unique
	private static final Field fermiummixins$blocksField = fermiummixins$findBlocksField();
	
	@Unique
	private static Field fermiummixins$findBlocksField() {
		try {
			Field field = BO4Config.class.getDeclaredField("blocks");
			if(field.getType() != BO4BlockFunction[].class) return null;
			field.setAccessible(true);
			return field;
		}
		catch(ReflectiveOperationException ex) {
			return null;
		}
	}
}
