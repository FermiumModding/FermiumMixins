package fermiummixins.mixin.recurrentcomplex;

import ivorius.ivtoolkit.maze.components.MazeComponentConnector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.CancellationException;

/**
 * Recurrent Complex interrupts the thread of a maze once it times out, but nothing ever checks for that
 */
@Mixin(value = MazeComponentConnector.class, remap = false)
public abstract class MazeComponentConnector_TimeoutMixin {
	
	@Inject(
			method = "connectMulti",
			at = {
					@At(value = "INVOKE", target = "Ljava/util/LinkedList;size()I"),
					@At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z")
			},
			remap = false
	)
	private static void fermiummixins_ivToolkitMazeComponentConnector_connectMulti(CallbackInfoReturnable<List<?>> cir) {
		//The result is not used anymore at this point, and neither is the exception
		if(Thread.currentThread().isInterrupted()) throw new CancellationException("Maze generation timed out");
	}
}
