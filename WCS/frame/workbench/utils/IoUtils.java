package workbench.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Writer;

import workbench.exceptions.global.exceptions.Exceptions;

public class IoUtils {
	public static void safeClose(InputStream is){
		if(is != null){
			try{
				is.close();
			}catch(Exception e){}
		}
	}
	
	public static void safeClose(Writer out){
		if(out != null){
			try{
				out.close();
			}catch(Exception e){}
		}
	}
	
	public static void safeClose(OutputStream out){
		if(out != null){
			try{
				out.close();
			}catch(Exception e){}
		}
	}
	
	public static Object deserialize(byte[] bytes){
		if(bytes == null)
			return null;
		try{
			ObjectInputStream is = new ObjectInputStream(new ByteArrayInputStream(bytes));
			return  is.readObject();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public static byte[] serialize(Object o){
		if(o == null)
			return null;
		
		try{
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			ObjectOutputStream out = new ObjectOutputStream(os);
			out.writeObject(o);
			return os.toByteArray();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public static byte[] getBytes(InputStream is) throws IOException{
		return readAll_r(is,0,4096);
	}
	
	   private static byte[] readAll_r(InputStream inputstream, int i, int j)
       throws IOException
   {
       byte abyte1[] = new byte[j];
       int k = 0;
       byte abyte0[];
       do
       {
           int l = inputstream.read(abyte1, k, j - k);
           if(l < 0)
           {
               int i1 = i + k;
               abyte0 = i1 == 0 ? new byte[0] : new byte[i1];
               break;
           }
           k += l;
           if(k != j)
               continue;
           abyte0 = readAll_r(inputstream, i + k, j * 2);
           break;
       } while(true);
       System.arraycopy(abyte1, 0, abyte0, i, k);
       return abyte0;
   }	
}
