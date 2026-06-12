package workbench.functions.infmodule.message;

import java.math.BigDecimal;

import com.ibm.as400.access.CharConverter;

/**
 * @author = KevinWong
 * 
 */

public class Decoder {
	public static char[] a2e = {
	/*
	 * change crtl-char ( 0x00 - 0x1f) to space (64-0x40) for CUP invalid data
	 * inpute handle
	 */
	/*
	 * 0, 1, 2, 3, 55, 45, 46, 47, 22, 5, 21, 11, 12, 13, 14, 15, 16, 17, 18,
	 * 19, 60, 61, 50, 38, 24, 25, 63, 39, 28, 29, 30, 31,
	 */
	64, 64, 64, 64, 64, 64, 64, 64, 64, 64, 37, 64, 64, 13, 64, 64, 64, 64, 64,
			64, 64, 64, 64, 64, 64, 64, 64, 64, 64, 64, 64, 64, 64, 79, 127,
			123, 91, 108, 80, 125, 77, 93, 92, 78, 107, 96, 75, 97, 240, 241,
			242, 243, 244, 245, 246, 247, 248, 249, 122, 94, 76, 126, 110, 111,
			124, 193, 194, 195, 196, 197, 198, 199, 200, 201, 209, 210, 211,
			212, 213, 214, 215, 216, 217, 226, 227, 228, 229, 230, 231, 232,
			233, 74, 224, 90, 95, 109, 121, 129, 130, 131, 132, 133, 134, 135,
			136, 137, 145, 146, 147, 148, 149, 150, 151, 152, 153, 162, 163,
			164, 165, 166, 167, 168, 169, 192, 106, 208, 161, 7, 32, 33, 34,
			35, 36, 21, 6, 23, 40, 41, 42, 43, 44, 9, 10, 27, 48, 49, 26, 51,
			52, 53, 54, 8, 56, 57, 58, 59, 4, 20, 62, 225, 65, 66, 67, 68, 69,
			70, 71, 72, 73, 81, 82, 83, 84, 85, 86, 87, 88, 89, 98, 99, 100,
			101, 102, 103, 104, 105, 112, 113, 114, 115, 116, 117, 118, 119,
			120, 128, 138, 139, 140, 141, 142, 143, 144, 154, 155, 156, 157,
			158, 159, 160, 170, 171, 172, 173, 174, 175, 176, 177, 178, 179,
			180, 181, 182, 183, 184, 185, 186, 187, 188, 189, 190, 191, 202,
			203, 204, 205, 206, 207, 218, 219, 220, 221, 222, 223, 234, 235,
			236, 237, 238, 239, 250, 251, 252, 253, 254, 255 };

	public static char[] e2a = { 0, 1, 2, 3, 156, 9, 134, 127, 151, 141, 142,
			11, 12, 13, 14, 15, 16, 17, 18, 19, 157, 10, 8, 135, 24, 25, 146,
			143, 28, 29, 30, 31, 128, 129, 130, 131, 132, 10, 23, 27, 136, 137,
			138, 139, 140, 5, 6, 7, 144, 145, 22, 147, 148, 149, 150, 4, 152,
			153, 154, 155, 20, 21, 158, 26, 32, 160, 161, 162, 163, 164, 165,
			166, 167, 168, 91, 46, 60, 40, 43, 124, 38, 169, 170, 171, 172,
			173, 174, 175, 176, 177, 93, 36, 42, 41, 59, 94, 45, 47, 178, 179,
			180, 181, 182, 183, 184, 185, 124, 44, 37, 95, 62, 63, 186, 187,
			188, 189, 190, 191, 192, 193, 194, 96, 58, 35, 64, 39, 61, 34, 195,
			97, 98, 99, 100, 101, 102, 103, 104, 105, 196, 197, 198, 199, 200,
			201, 202, 106, 107, 108, 109, 110, 111, 112, 113, 114, 203, 204,
			205, 206, 207, 208, 209, 126, 115, 116, 117, 118, 119, 120, 121,
			122, 210, 211, 212, 213, 214, 215, 216, 217, 218, 219, 220, 221,
			222, 223, 224, 225, 226, 227, 228, 229, 230, 231, 123, 65, 66, 67,
			68, 69, 70, 71, 72, 73, 232, 233, 234, 235, 236, 237, 125, 74, 75,
			76, 77, 78, 79, 80, 81, 82, 238, 239, 240, 241, 242, 243, 92, 159,
			83, 84, 85, 86, 87, 88, 89, 90, 244, 245, 246, 247, 248, 249, 48,
			49, 50, 51, 52, 53, 54, 55, 56, 57, 250, 251, 252, 253, 254, 255 };

	public static CharConverter cc = new CharConverter();

	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {

	}

	public static String e2abyteArrayToString(byte[] source) {
		char result[] = new char[source.length];
		int cnt;
		for (int i = 0; i < source.length; i++) {
			cnt = source[i] & 0x7F;
			if (source[i] < 0)
				cnt += 128;
			result[i] = e2a[cnt];
		}
		return new String(result);
	}

	public static byte[] a2eStringtoByteArray(String source) {
		byte[] b = source.getBytes();
		byte[] result = new byte[b.length];
		int cnt;
		for (int i = 0; i < b.length; i++) {
			cnt = b[i] & 0x7F;
			if (b[i] < 0)
				cnt += 128;
			result[i] = (byte) a2e[cnt];
		}
		return result;
	}

	/**
	 * if you need to transfer a ASCII byte[] to EBCD byte[],use this method,do
	 * not transfer the byte to String and use the a2eStringtoByteArray method
	 * ,otherwise, you may not have the correct result,see jdk String
	 * constructor( public String(byte[] bytes) )description for futher
	 * information
	 */

	public static byte[] a2eBytetoByteArray(byte[] source) {
		byte[] result = new byte[source.length];
		int cnt;
		for (int i = 0; i < source.length; i++) {
			cnt = source[i] & 0x7F;
			if (source[i] < 0)
				cnt += 128;
			result[i] = (byte) a2e[cnt];
		}
		return result;
	}

	public static String numberE2AbyteArrayToString(byte[] source) {
		byte b;
		for (int i = 0; i < source.length; i++) {
			b = source[i];
			if (b != 0x40) {
				b = (byte) (b - 0xf0);
				source[i] = (byte) (b + 48);
			} else {
				source[i] = 0x20;
			}
		}
		return new String(source);
	}

	public static String byteArrayToString(byte[] source) {
		return cc.byteArrayToString(source);
	}

	public static byte[] stringToByteArray(String str) {
		return cc.stringToByteArray(str);
	}

	/**
	 * @param array:
	 *            EBCD Decimal byte[] (a String from 400 host)
	 * @param decimal:
	 *            precision of this number
	 * @return
	 */
	public static BigDecimal decodeBigDecimal(byte[] array, int decimal) {
		byte lByte = array[array.length - 1];
		array[array.length - 1] = (byte) (array[array.length - 1] | 0xF0);
		// Îª¸ºÊý
		if ((byte) (lByte & 0xF0) == (byte) (0xD0))
			return new BigDecimal(new String(byteArrayToString(array)).trim())
					.movePointLeft(decimal).negate();
		else
			return new BigDecimal(new String(byteArrayToString(array)).trim())
					.movePointLeft(decimal);

	}

	/**
	 * @param array:
	 *            EBCD integer byte[] (a String from 400 host)
	 * @return
	 */
	public static Long decodeInteger(byte[] array) {
		byte lByte = array[array.length - 1];
		array[array.length - 1] = (byte) (array[array.length - 1] | 0xF0);
		if ((byte) (lByte & 0xF0) == (byte) (0xD0))
			return new Long("-" + new String(byteArrayToString(array)).trim());
		else
			return new Long(new String(byteArrayToString(array)).trim());
	}
}
