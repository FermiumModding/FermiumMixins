package fermiummixins.util;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

public abstract class CompressedNBT {
	
	/**
	 * @return the compressed compound, or null if its uncompressed size is below the minimum
	 */
	@Nullable
	public static byte[] compress(NBTTagCompound compound, int minimumSize) throws IOException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		DataOutputStream output = new DataOutputStream(new BufferedOutputStream(new DeflaterOutputStream(bytes), 32768));
		try {
			CompressedStreamTools.write(compound, output);
		}
		finally {
			output.close();
		}
		return output.size() < minimumSize ? null : bytes.toByteArray();
	}
	
	public static NBTTagCompound decompress(byte[] bytes) throws IOException {
		try(DataInputStream input = new DataInputStream(new BufferedInputStream(new InflaterInputStream(new ByteArrayInputStream(bytes)), 32768))) {
			return CompressedStreamTools.read(input, NBTSizeTracker.INFINITE);
		}
	}
}