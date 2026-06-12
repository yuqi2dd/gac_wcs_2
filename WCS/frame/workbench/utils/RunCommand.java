package workbench.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class RunCommand {
	/**
	 * 执行一条命令
	 * 
	 * @param execStr
	 *            String 命令字符串
	 * @return String 执行命令错误时的信息。
	 */
	public static String runUnix(String runStr){
		Runtime runtime=Runtime.getRuntime();
		String outInfo="";
		try{
			 String[] args = new String[] {"sh", "-c", runStr};// 执行linux下的命令
			 Process proc = runtime.exec(args);
			 InputStream in = proc.getErrorStream();
			 BufferedReader br = new BufferedReader(new InputStreamReader(in)); 
			 String line = ""; 
			 while ((line=br.readLine())!=null){
				 outInfo=outInfo+line+"\n";
				// System.out.println(outInfo);
			 }
			 if(outInfo.length()!=0){
				 System.out.println(outInfo);
			 }
			 try{
				 if (proc.waitFor() != 0){
			         System.err.println("exit value = " + proc.exitValue()); 
			      } 
			 }catch(InterruptedException e){
				 System.err.println(e);
				 e.printStackTrace();
			 }
		}catch(Exception e){
			 System.err.println(e);
			 e.printStackTrace();
		}
		return outInfo;
	}
	/**
	 * 执行一条命令
	 * 
	 * @param execStr
	 *            String 命令字符串
	 * @return String 执行命令错误时的信息。
	 */
	public static String runWindow(String runStr){
		Runtime runtime=Runtime.getRuntime();
		String outInfo="";
		try{
			String[] args = new String[] {"cmd", "/c", runStr};
			 Process proc = runtime.exec(args);
			 InputStream in = proc.getErrorStream();
			 BufferedReader br = new BufferedReader(new InputStreamReader(in)); 
			 String line = ""; 
			 while ((line=br.readLine())!=null){
				 if(outInfo.length()==0){
					 outInfo="Error:";
				 }
				 outInfo=outInfo+line+"\n";
			 }
			 if(outInfo.length()!=0){
				 System.out.println(outInfo);
			 }
			 
			 try{
				 if (proc.waitFor() != 0){
			        System.err.println("exit value = " + proc.exitValue()); 
			      } 
			 }catch(InterruptedException e){
				 //System.err.println(e.getMessage());
				 e.printStackTrace();
			 }
		}catch(IOException e){
			 //System.err.println(e);
			 e.printStackTrace();
		}
       return outInfo;
		
	}
	public static void toBeDel(String args[]){
		String is="start /MIN db2cmd D:\\backup\\bak\\uatsql\\runstat.bat";
		String result=RunCommand.runWindow(is);
	    System.out.println(result);
	}
}
	
