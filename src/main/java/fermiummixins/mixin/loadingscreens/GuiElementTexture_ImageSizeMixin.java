package fermiummixins.mixin.loadingscreens;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiummixins.util.ImageSizeUtil;
import org.apache.commons.io.IOUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

@Pseudo
@Mixin(targets = "com.bloodnbonesgaming.loadingscreens.client.gui.GuiElementTexture", remap = false)
public abstract class GuiElementTexture_ImageSizeMixin {
	
	/**
	 * The image is only used for its size here, the actual texture is loaded separately once it is rendered
	 */
	@WrapOperation(
			method = "<init>(Lcom/bloodnbonesgaming/loadingscreens/client/gui/EnumGuiLocation;Lnet/minecraft/util/ResourceLocation;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureUtil;readBufferedImage(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;", remap = true),
			remap = false
	)
	private BufferedImage fermiummixins_loadingScreensGuiElementTexture_init(InputStream stream, Operation<BufferedImage> original) throws IOException {
		byte[] image;
		try {
			image = IOUtils.toByteArray(stream);
		}
		finally {
			IOUtils.closeQuietly(stream);
		}
		Dimension size = ImageSizeUtil.readSize(image);
		if(size == null) return original.call(new ByteArrayInputStream(image));
		//One bit per pixel, blank
		return new BufferedImage(size.width, size.height, BufferedImage.TYPE_BYTE_BINARY);
	}
}
