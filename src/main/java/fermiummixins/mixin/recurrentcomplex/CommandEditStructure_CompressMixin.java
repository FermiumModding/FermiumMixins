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
@Mixin(targets = "ivorius.reccomplex.commands.structure.CommandEditStructure", remap = false)
public abstract class CommandEditStructure_CompressMixin {
	
	@WrapOperation(
			method = {"execute", "func_184881_a"},
			at = @At(value = "FIELD", target = "Livorius/reccomplex/world/gen/feature/structure/generic/GenericStructure;worldDataCompound:Lnet/minecraft/nbt/NBTTagCompound;", opcode = 180, remap = false),
			remap = false
	)
	private NBTTagCompound fermiummixins_recurrentComplexCommandEditStructure_execute(@Coerce Object structure, Operation<NBTTagCompound> original) {
		NBTTagCompound worldData = original.call(structure);
		return worldData != null ? worldData : ((RecurrentComplexWrapper.ICompressedStructure)structure).fermiummixins$getWorldData();
	}
}