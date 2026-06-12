package workbench.functions.security;
import java.security.MessageDigest;
public class EncryptPassWord {

	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {
		  System.out.print("admin1 is:");
          System.out.println(EncryptPassWord.EncryptPwd("admin1","admin1"));
          System.out.print("admin  is:");
          System.out.println(EncryptPassWord.EncryptPwd("admin1","admin"));
          System.out.print("apsuser03  is:");
          System.out.println(EncryptPassWord.EncryptPwd("bbb000","aps_user03"));
	}
	public final static String EncryptPwd(String userId,String pwd)
	   {
	     char hexDigits[] = {
	         '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd',
	         'e', 'f'};
	     try {
	    	 if(pwd==null)
	    		 return null;
	      	String password=pwd+userId;
	      	pwd=password;
	       byte[] pwdTemp = pwd.getBytes();
	       MessageDigest mdTemp = MessageDigest.getInstance("MD5");
	       mdTemp.update(pwdTemp);
	       byte[] md = mdTemp.digest();
	       int j = md.length;
	       char str[] = new char[j * 2];
	       int k = 0;
	       for (int i = 0; i < j; i++) {
	         byte byte0 = md[i];
	         str[k++] = hexDigits[byte0 >>> 4 & 0xf];
	         str[k++] = hexDigits[byte0 & 0xf];
	         }
	         return new String(str);
	       }
	       catch (Exception e){
	         return null;
	       }
	    } 

}
