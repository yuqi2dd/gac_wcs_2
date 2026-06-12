package workbench.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class CSVReader {
	
	
	  /**
	    * field separator character, usually ',' in North America,
	    */
	private  char separator;
	   
	private  File file;
	
	private BufferedReader reader;
	
	private String line;
	
	private char quote ='"';
	
	int fieldNum = 0;
	
	boolean  haveTitle = false;
	public CSVReader(File file,  char separator, boolean haveTitle){
		
 	 this.file=file;
 	 this.separator = separator;
 	 this.haveTitle = haveTitle;
 	 init();
	}
	
	
	public void init(){
		
		//计算每行的字段数
		 try {
	 		 
				reader = new BufferedReader(new FileReader(file));
				
				if(!haveTitle)
				reader.mark(5000);
				
				line = reader.readLine();
				if(line == null){
					return;
				}
					
				int fromIndex = 0;
				while((fromIndex = line.indexOf((int)separator, fromIndex))!= -1 ){
					 fromIndex++;
					 fieldNum++;
				}
				fieldNum++;
				System.out.println("field count:" + fieldNum);
				
				if(!haveTitle)
				reader.reset();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
	}
 	public  String[]  readLine() { 
 		
 		
 	    if(fieldNum == 0)
 	 	    	return null;
 		  
 	    byte[]  array = null;
 	    String []   sArray = null;
 	  
 	    
		sArray = new String[fieldNum];
		
		//init array
		for (int i = 0; i < sArray.length; i++) {
			sArray[i] = "";
		}
			
		int start =0 ,index =0, i =0;
		
		boolean foundQuote = false;
		
	try{
		line = reader.readLine();
		
		if(line == null)
			return null;
		
		array = line.getBytes();
		for(i = 0; i < fieldNum && index < array.length; i++){
		try{
			//开始分号的处理
			if(array[index] ==(byte)quote) {
				foundQuote = true;
				index++;
				start = index;
		
				while(true)	{
					
					while(array[index] !=(byte)quote)	
						index++;
				//分号里的字符有分号
			
					if (index == array.length - 1) break;
				    if( array[index+1] ==(byte)quote)
						//忽略分号
						index +=  2;
					else
					{	
						index++;
						break;
					}
			  
				}// end of while
			}else {//没有分号的处理
				while(array[index] !=(byte)separator && index != array.length - 1)	
					index++;
			}	 
			
			
			if(index != array.length - 1 && array[index]!= (byte)separator) //不是最后
				 throw new Exception("line error:" + line);//需要出错处理
			
			//如果最后的字符是'分割符'就需要去掉
			if(index == array.length - 1 && array[index] != (byte)separator)
				index++;
			
			int length =0;
			
			length =index - start;
			if(foundQuote){
				length--;	
				foundQuote = false;
			}
			
			 sArray[i] =subArray(array, start, length).trim();
			 index++;
 			 start = index; 
 			  
					  
		}catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
	    } 
 	  }// end of for
		
	}catch (IOException e) {
			// TODO Auto-generated catch block
			try {
				reader.close();
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			e.printStackTrace();
	 } 
		
	//处理最后的空行
	   if(sArray != null && sArray[0].trim().length() == 0){
		   
		   return null;
	   }
	   
 		return sArray;
 }
	
 	
 	public void close () {
 		try {
			if (reader != null)
				reader.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
 		
 	}
 	
	private String subArray(byte[] array, int start, int length){
		byte[] bs = new byte[length];
		
		System.arraycopy(array, start, bs, 0, length);
		
		String strTmp =  new String(bs);
		
		if( strTmp.indexOf(quote)>=0){
			byte[] bs1 = new byte[length];
		 	int i =0, j =0;
			  while( i < bs.length){
				    bs1[j]= bs[i];
				    i++; 
				    j++;
				    
				    if(i < bs.length && bs[i] == (byte)quote)
				    	i++;
			}
			 strTmp = new String(bs1);
		}
			
		return strTmp;
	}
	
	 static public void main(String[] args) {
	   
	         File file = new File("C:/t1.csv");
	         CSVReader  reader = new CSVReader(file,',', true);
	         String[]  s = null;
	       
	        while( (s = reader.readLine()) != null)
	        for (int i = 0; i < s.length; i++) {
				System.out.println(s[i]);
		     }
	       
	        reader.close();
	 }
	 
}
