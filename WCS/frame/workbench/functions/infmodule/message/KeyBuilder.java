package workbench.functions.infmodule.message;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import workbench.utils.StringUtils;

public class KeyBuilder {
	public KeyBuilder() {

	}

	/*
	 * argument "length" describe the final length of arg,this function will
	 * fill white space in front of the arg string to reach the length. Please
	 * make sure u have send in the right length and arg!
	 */
	public static final String formatStringCHL(int length, String arg) {
		if (arg == null || arg.length() == 0) {
			return StringUtils.getSpaceStr(length);
		}

		StringBuffer sb = new StringBuffer();
		int charcount = arg.length();
		for (int i = 0; i < arg.length(); i++) {
			String tmp = arg.substring(i, i + 1);
			byte[] b = tmp.getBytes();
			if (b.length == 2)
				charcount++;
		}
		for (int i = 0; i < length - charcount; i++)
			sb.append(" ");
		sb.append(arg);
		return sb.toString();
	}

	/*
	 * See function specification above, this function fill spaces at the end of
	 * argument "arg"
	 */
	public static final String formatStringCHR(int length, String arg) {
		if (arg == null || arg.length() == 0) {
			return StringUtils.getSpaceStr(length);
		}

		StringBuffer sb = new StringBuffer();
		sb.append(arg);
		int charcount = arg.length();
		for (int i = 0; i < arg.length(); i++) {
			String tmp = arg.substring(i, i + 1);
			byte[] b = tmp.getBytes();
			if (b.length == 2)
				charcount++;
		}
		for (int i = 0; i < length - charcount; i++)
			sb.append(" ");
		return sb.toString();
	}

	/*
	 * The following two method do the same thing as methods above,but it can't
	 * handle with Chinese Strings,Otherwise ,the result won't be correct.Anyway
	 * we have some performance improve in this situation
	 */
	public static final String formatStringL(int length, String arg) {

		if (arg == null || arg.length() == 0) {
			return StringUtils.getSpaceStr(length);

		}
		int len = length - arg.length();
		if (len == 0)
			return arg;
		else if (len < 0)
			return arg.substring(0, length - 1);
		else
			return StringUtils.getSpaceStr(length - arg.length()) + arg;

		// String formatString = "%1$" + String.valueOf(length) + "s";
		//		
		// return String.format(formatString, arg);
	}

	public static final String formatStringR(int length, String arg) {

		if (arg == null || arg.length() == 0) {
			return StringUtils.getSpaceStr(length);

		}
		int len = length - arg.length();
		if (len == 0)
			return arg;
		else if (len < 0)
			return arg.substring(0, length - 1);
		else
			return arg + StringUtils.getSpaceStr(length - arg.length());

		// String formatString = "%1$-" + String.valueOf(length) + "s";
		// return String.format(formatString, arg);
	}

	// this api is abandon ,not courage to use,plz use formatNumberL(int length,
	// String arg)instead
	public static final String formatNumberL(int length, int arg) {
		String argStr = String.valueOf(arg);
		int len = length - argStr.length();
		if (len == 0)
			return argStr;
		else
			return (StringUtils.getZeroStr(len) + argStr);
		//		
		// String formatString = "%1$" + "0" + String.valueOf(length) + "d";
		//
		// return String.format(formatString, arg);
	}

	public static final String formatNumberL(int length, String arg) {
		if (arg == null || arg.length() == 0) {
			return StringUtils.getZeroStr(length);
		}
		int len = length - arg.length();
		if (len == 0)
			return arg;
		else if (len < 0)
			return arg.substring(0, length - 1);
		else
			return StringUtils.getZeroStr(length - arg.length()) + arg;
	}

	/*
	 * fill EBCD whitespace byte 0x40 at the end of the bytearray Make sure the
	 * source is EBCD bytes
	 */
	public static final byte[] formatEbcdStringByteArrayR(int length,
			byte[] source) {
		if (source == null || source.length == 0) {
			return getEbcdSpacebytes(length);
		}
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		int len = length - source.length;
		if (len == 0)
			return source;
		else if (len < 0) {
			bos.write(source, 0, length);
			return bos.toByteArray();
		} else {
			try {
				bos.write(source);
				bos.write(getEbcdSpacebytes(len));
				return bos.toByteArray();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return null;
	}

	// add EBCD "0" 0XF0 in front of the souce
	public static final byte[] formatEbcdNuberArrayL(int length, byte[] source) {
		if (source == null || source.length == 0) {
			return getEbcdZerobytes(length);
		}
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		int len = length - source.length;
		if (len == 0)
			return source;
		else if (len < 0) {
			bos.write(source, 0, length);
			return bos.toByteArray();
		} else {
			try {
				bos.write(getEbcdZerobytes(len));
				bos.write(source);
				return bos.toByteArray();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return null;
	}

	public static final byte[] getEbcdSpacebytes(int length) {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		for (int i = 0; i < length; i++) {
			bos.write(0x40);
		}
		return bos.toByteArray();

	}

	public static final byte[] getEbcdZerobytes(int length) {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		for (int i = 0; i < length; i++) {
			bos.write(0xF0);
		}
		return bos.toByteArray();

	}

}
