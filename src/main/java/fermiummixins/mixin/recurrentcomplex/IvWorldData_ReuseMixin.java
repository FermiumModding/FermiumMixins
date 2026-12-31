package fermiummixins.mixin.recurrentcomplex;

import fermiummixins.wrapper.RecurrentComplexWrapper;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

@Pseudo
@Mixin(targets = "ivorius.ivtoolkit.tools.IvWorldData", remap = false)
public abstract class IvWorldData_ReuseMixin implements RecurrentComplexWrapper.IReusableWorldData {
	
	@Shadow(remap = false)
	public List<NBTTagCompound> tileEntities;
	
	@Shadow(remap = false)
	public List<NBTTagCompound> entities;
	
	@Unique
	private List<NBTTagCompound> fermiummixins$originalTileEntities = null;
	
	@Unique
	private List<NBTTagCompound> fermiummixins$originalEntities = null;
	
	@Override
	public void fermiummixins$rememberEntities() {
		this.fermiummixins$originalTileEntities = fermiummixins$copy(this.tileEntities);
		this.fermiummixins$originalEntities = fermiummixins$copy(this.entities);
	}
	
	@Override
	public void fermiummixins$restoreEntities() {
		this.tileEntities = fermiummixins$copy(this.fermiummixins$originalTileEntities);
		this.entities = fermiummixins$copy(this.fermiummixins$originalEntities);
	}
	
	@Unique
	private static List<NBTTagCompound> fermiummixins$copy(List<NBTTagCompound> compounds) {
		List<NBTTagCompound> copies = new ArrayList<>(compounds.size());
		for(NBTTagCompound compound : compounds) {
			copies.add(compound.copy());
		}
		return copies;
	}
}