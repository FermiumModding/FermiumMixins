package fermiummixins.mixin.recurrentcomplex;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiummixins.FermiumMixins;
import fermiummixins.util.CompressedNBT;
import fermiummixins.wrapper.RecurrentComplexWrapper;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.logging.log4j.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.structure.generic.GenericStructure", remap = false, priority = 1001) // 1001 to be valid after worldgen_mixins overwrite
public abstract class GenericStructure_CompressMixin implements RecurrentComplexWrapper.ICompressedStructure {
	
	//Small structures such as trees are generated often and barely use any memory
	@Unique
	private static final int fermiummixins$MINIMUM_SIZE = 32768;
	
	@Shadow(remap = false)
	public NBTTagCompound worldDataCompound;
	
	@Unique
	private byte[] fermiummixins$compressedData = null;
	
	@Unique
	private int[] fermiummixins$size = null;
	
	@Override
	public void fermiummixins$compress() {
		if(this.worldDataCompound == null) return;
		try {
			byte[] compressed = CompressedNBT.compress(this.worldDataCompound, fermiummixins$MINIMUM_SIZE);
			if(compressed == null) return;
			NBTTagCompound blocks = this.worldDataCompound.getCompoundTag("blockCollection");
			this.fermiummixins$size = new int[]{blocks.getInteger("width"), blocks.getInteger("height"), blocks.getInteger("length")};
			this.fermiummixins$compressedData = compressed;
			this.worldDataCompound = null;
		}
		catch(IOException ex) {
			FermiumMixins.LOGGER.log(Level.WARN, "FermiumMixins failed to compress RecurrentComplex structure, leaving it uncompressed", ex);
		}
	}
	
	@Override
	public NBTTagCompound fermiummixins$getWorldData() {
		//Replaced since being compressed
		if(this.worldDataCompound != null || this.fermiummixins$compressedData == null) return this.worldDataCompound;
		try {
			return CompressedNBT.decompress(this.fermiummixins$compressedData);
		}
		catch(IOException ex) {
			throw new IllegalStateException("FermiumMixins failed to decompress RecurrentComplex structure", ex);
		}
	}
	
	@ModifyExpressionValue(
			method = {"constructWorldData", "copy"},
			at = @At(value = "FIELD", target = "Livorius/reccomplex/world/gen/feature/structure/generic/GenericStructure;worldDataCompound:Lnet/minecraft/nbt/NBTTagCompound;", remap = false),
			remap = false
	)
	private NBTTagCompound fermiummixins_recurrentComplexGenericStructure_getWorldData(NBTTagCompound original) {
		return original != null ? original : this.fermiummixins$getWorldData();
	}
	
	@Inject(
			method = "size",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_recurrentComplexGenericStructure_size(CallbackInfoReturnable<int[]> cir) {
		if(this.worldDataCompound == null && this.fermiummixins$size != null) cir.setReturnValue(this.fermiummixins$size.clone());
	}
}