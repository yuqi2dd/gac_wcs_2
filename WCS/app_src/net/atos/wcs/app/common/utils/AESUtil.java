package net.atos.wcs.app.common.utils;


import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;


public class AESUtil {

	
	private static String sKey="com.worldline.wc";
	private static String ivParameter="0102030405060708";
	private static final String AESTYPE = "AES/CBC/PKCS5Padding";//"算法/模式/补码方式"
	private static final String ALGORITHM = "AES";
	private static final String CHARSET ="utf-8";
	
	public static boolean isAES(String msg){
		boolean result = false;
		try{
			encrypt(msg);
			result= true;
		}catch (Exception e){
			
		}
		return result;
	}
	/**
	 * 加密
	 * @param sSrc
	 * @return
	 * @throws Exception
	 */
	public static String encrypt(String sSrc) throws Exception {
		
		//Security.addProvider(new  BouncyCastleProvider());
		Cipher cipher = Cipher.getInstance(AESTYPE);
		byte[] raw = sKey.getBytes();
		SecretKeySpec skeySpec = new SecretKeySpec(raw, ALGORITHM);
		IvParameterSpec iv = new IvParameterSpec(ivParameter.getBytes());//使用CBC模式，需要一个向量iv，可增加加密算法的强度
		cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);
		byte[] encrypted = cipher.doFinal(sSrc.getBytes(CHARSET));
		return new BASE64Encoder().encode(encrypted).replace("\r", "").replace("\n", "");//此处使用BASE64做转码。
	}

	/**
	 * 解密
	 * @param sSrc
	 * @return
	 * @throws Exception
	 */
	public static String decrypt(String sSrc) throws Exception {

		try {
			byte[] raw = sKey.getBytes();
			//Security.addProvider(new  BouncyCastleProvider());
			SecretKeySpec skeySpec = new SecretKeySpec(raw,ALGORITHM);
			Cipher cipher = Cipher.getInstance(AESTYPE);
			IvParameterSpec iv = new IvParameterSpec(ivParameter.getBytes());
			cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
			byte[] encrypted1 = new BASE64Decoder().decodeBuffer(sSrc);//先用base64解密
			byte[] original = cipher.doFinal(encrypted1);
			String originalString = new String(original,CHARSET);
			return originalString;
		} catch (Exception ex) {
			throw ex;
		}
	}

	/**
	 * 解密 --专用于登录模块对用户名和密码进行解密
	 * @param source
	 * @return
	 * @throws Exception
	 */
	public static String decryptLogin(String source) throws Exception {
		//key和iv的值要和index.jsp中加密的对应
		String key = "com.worldline.wc";
		String iv = "0102030405060708";
		byte[] encrypted1 = new Base64().decode(source);

		Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
		SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
		IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());

		cipher.init(Cipher.DECRYPT_MODE, keyspec, ivspec);

		byte[] original = cipher.doFinal(encrypted1);
		String originalString = new String(original);
		return originalString.trim();
	}

	/**
	 * 注意：该main方法用作运维人员生成数据库加密密码的工具，不能动
	 * @param args
	 * @throws Exception
	 */
    public static void main(String args[]) throws Exception {  

   		String str = args[0];
        str =AESUtil.encrypt(str);
        System.out.println("password:"+str);
//		System.out.println("enc2:"+AESUtil.decrypt(str));
		// 等待用户输入任意键
		System.out.println("程序执行完毕。10秒后自动关闭...");
		try {
			Thread.sleep(10000); // 10秒等待时间
		} catch (Exception e) {
			e.printStackTrace();
		}
    }  
}
