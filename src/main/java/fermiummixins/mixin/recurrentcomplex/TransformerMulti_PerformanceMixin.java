package fermiummixins.mixin.recurrentcomplex;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * This is checked for every block of a structure, so the stream is replaced with a loop
 */
@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.structure.generic.transformers.TransformerMulti", remap = false)
public abstract class TransformerMulti_PerformanceMixin {
	
	@Redirect(
			method = "skipGeneration(Livorius/reccomplex/world/gen/feature/structure/generic/transformers/TransformerMulti$InstanceData;Livorius/reccomplex/world/gen/feature/structure/context/StructureLiveContext;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Livorius/ivtoolkit/tools/IvWorldData;Lnet/minecraft/util/math/BlockPos;)Z",
			at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;"),
			remap = false
	)
	private Stream<Object> fermiummixins_recurrentComplexTransformerMulti_skipGeneration_stream(List<Object> transformers, @Share("transformers") LocalRef<List<Object>> transformersRef) {
		transformersRef.set(transformers);
		return null;
	}
	
	@Redirect(
			method = "skipGeneration(Livorius/reccomplex/world/gen/feature/structure/generic/transformers/TransformerMulti$InstanceData;Livorius/reccomplex/world/gen/feature/structure/context/StructureLiveContext;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Livorius/ivtoolkit/tools/IvWorldData;Lnet/minecraft/util/math/BlockPos;)Z",
			at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;anyMatch(Ljava/util/function/Predicate;)Z"),
			remap = false
	)
	private boolean fermiummixins_recurrentComplexTransformerMulti_skipGeneration_anyMatch(Stream<Object> stream, Predicate<Object> skips, @Share("transformers") LocalRef<List<Object>> transformersRef) {
		List<Object> transformers = transformersRef.get();
		for(int i = 0; i < transformers.size(); i++) {
			if(skips.test(transformers.get(i))) return true;
		}
		return false;
	}
}