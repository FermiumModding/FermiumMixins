package fermiummixins.mixin.soundfilters;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import paulscode.sound.Source;

@Pseudo
@Mixin(targets = "com.tmtravlr.soundfilters.SoundTickHandler$DoubleWithTimeout", remap = false)
public interface IDoubleWithTimeoutAccessor {
	
	@Accessor(value = "source", remap = false)
	Source fermiummixins$getSource();
}
