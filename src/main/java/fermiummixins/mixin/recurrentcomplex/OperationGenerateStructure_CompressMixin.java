package fermiummixins.mixin.recurrentcomplex;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiummixins.wrapper.RecurrentComplexWrapper;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.operation.OperationGenerateStructure", remap = false)
public abstract class OperationGenerateStructure_CompressMixin {
	
	@WrapOperation(
			method = "writeToNBT",
			at = @At(value = "FIELD", target = "Livorius/reccomplex/world/gen/feature/structure/generic/GenericStructure;worldDataCompound:Lnet/minecraft/nbt/NBTTagCompound;", opcode = 180, remap = false),
			remap = false
	)
	private NBTTagCompound fermiummixins_recurrentComplexOperationGenerateStructure_writeToNBT(@Coerce Object structure, Operation<NBTTagCompound> original) {
		NBTTagCompound worldData = original.call(structure);
		return worldData != null ? worldData : ((RecurrentComplexWrapper.ICompressedStructure)structure).fermiummixins$getWorldData();
	}
}