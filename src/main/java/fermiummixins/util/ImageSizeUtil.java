package fermiummixins.util;

import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.Dimension;
import java.io.ByteArrayInputStream;
import java.util.Iterator;

public abstract class ImageSizeUtil {
	
	/**
	 * @return the size of the image from its header without decoding it, or null if it could not be read
	 */
	@Nullable
	public static Dimension readSize(byte[] image) {
		try(ImageInputStream input = new MemoryCacheImageInputStream(new ByteArrayInputStream(image))) {
			Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
			if(!readers.hasNext()) return null;
			ImageReader reader = readers.next();
			try {
				reader.setInput(input, true, true);
				return new Dimension(reader.getWidth(0), reader.getHeight(0));
			}
			finally {
				reader.dispose();
			}
		}
		catch(Exception ex) {
			return null;
		}
	}
}
