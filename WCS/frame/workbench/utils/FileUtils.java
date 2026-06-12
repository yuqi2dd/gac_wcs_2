package workbench.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintStream;
import java.util.Properties;

import workbench.exceptions.global.exceptions.Exceptions;

public class FileUtils {
	public static Object loadObject(File file){
		if (!file.exists() || !file.isFile()){
			throw Exceptions.code("utils.err_missing_file").param(file);
		}

		Object obj = null;

		FileInputStream fis = null;
		ObjectInputStream ois = null;

		try
		{
			fis = new FileInputStream(file);
			ois = new ObjectInputStream(fis);
			obj = ois.readObject();
		}
		catch (Exception e){
			throw Exceptions.source(e);
		}
		finally
		{
			IoUtils.safeClose(fis);

			IoUtils.safeClose(ois);
		}

		return obj;
	}
	
	public static boolean saveObject(File file, Object o){
		if(o == null){
			file.delete();
			return true;
		}
		File par = file.getParentFile();
		if(par != null)
			par.mkdirs();
		
		ObjectOutputStream out = null;
		try{
			out = new ObjectOutputStream(new FileOutputStream(file));
			out.writeObject(o);
		}catch(Exception e){
			throw Exceptions.source(e);
		}finally{
			IoUtils.safeClose(out);
		}
		return true;
	}
	
	public static void saveText(File file, String text){
		FileWriter out = null;
		try{
			out = new FileWriter(file);
			out.write(text);
		}catch(Exception e){
			throw Exceptions.source(e);
		}finally{
			IoUtils.safeClose(out);
		}
	}
	
	public static void storePropertiesToFile(Properties p,String outputfileName){
        String fileName=outputfileName!=null?outputfileName:"D:\\output.properties";
    	if(p==null){
    		return ;
    	}
    	File file=new File(fileName);
    	FileOutputStream out=null;
    	 if(!file.exists()){
    		 try{
    			 file.createNewFile();
    		 }catch(Exception e){
    			 e.printStackTrace();
    		 }
    	 }
    	 
    		 try{
    	        out=new FileOutputStream(file);
    	     }
    		 catch(Exception e){
    			 e.printStackTrace();
    		 }
    	//PrintWriter outto=new PrintWriter(out);
    	PrintStream outto=new PrintStream(out);
    	p.list(outto);
    	outto.flush();
    	outto.close(); 	
    }
	
   public static File copyFileto(File sourceFile,String fileName,String path){
	   File outFile=null;
	   FileInputStream in=null;
	   FileOutputStream outPut=null;
	 try{  in=new FileInputStream(sourceFile);
	 
	   if(path==null){
		   outFile=new File(sourceFile.getParent(),fileName);
	   }else{
		   outFile=new File(path,fileName);
	   }
	   
	  outPut=new FileOutputStream(outFile);
	   FileUtil.copyContents(in,outPut);
	   in.close();
	   outPut.close();
	   }catch(Exception e){
		   try{
		   if(in!=null) in.close();
		   if(outPut!=null) outPut.close();
		   }catch(Exception e1){};
		   e.printStackTrace();
	   }
	   return outFile;
   }
   public static File appendFileto(File sourceFile,String fileName,String path){
	   File outFile=null;
	 try{  FileInputStream in=new FileInputStream(sourceFile);
	 
	   if(path==null){
		   outFile=new File(sourceFile.getParent(),fileName);
	   }else{
		   outFile=new File(path,fileName);
	   }
	   FileOutputStream outPut=new FileOutputStream(outFile,true);
	   FileUtil.copyContents(in,outPut);
	   in.close();
	   outPut.close();
	   }catch(Exception e){

		   e.printStackTrace();
	   }
	   
	   return outFile;
   }
	public static void rename(File sourceFile, String destFileName) {
		String path = sourceFile.getParent();
		File destFile = new File(path, destFileName);
	
		try {
			
			if (destFile.exists()) {
				destFile.delete();
			}
			sourceFile.renameTo(destFile);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static int countFileLines(File file) throws IOException {
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new FileReader(file));
			int count = 0;
			while (reader.readLine() != null)
				count++;
			return count;
		} catch (IOException e) {
			throw e;
		} finally {
			if (reader != null)
				reader.close();
		}
	}
   
}
