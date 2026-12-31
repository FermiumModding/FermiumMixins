package fermiummixins.mixin.openterraingenerator;

import com.pg85.otg.common.BlockContainer;
import com.pg85.otg.common.LocalMaterialData;
import com.pg85.otg.util.bo3.Rotation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Rotated objects rotate the material of each block again for every attempt to spawn, but there is only a single container for each material
 */
@Mixin(BlockContainer.WithoutTag.class)
public abstract class BlockContainerWithoutTag_PerformanceMixin extends BlockContainer {
	
	protected BlockContainerWithoutTag_PerformanceMixin(LocalMaterialData material) {
		super(material);
	}
	
	@Shadow(remap = false)
	public static BlockContainer of(LocalMaterialData material) {
		throw new AssertionError();
	}
	
	@Unique
	private BlockContainer[] fermiummixins$rotated;
	
	/**
	 * @author fonnymunkey
	 * @reason remember the rotated containers
	 */
	@Overwrite(remap = false)
	public BlockContainer rotate(Rotation rotation) {
		BlockContainer[] rotated = this.fermiummixins$rotated;
		if(rotated == null) {
			rotated = new BlockContainer[4];
			this.fermiummixins$rotated = rotated;
		}
		int id = rotation.getRotationId();
		BlockContainer container = rotated[id];
		if(container == null) {
			LocalMaterialData rotatedMaterial = this.material.rotate(rotation);
			container = rotatedMaterial == this.material ? this : of(rotatedMaterial);
			rotated[id] = container;
		}
		return container;
	}
}
