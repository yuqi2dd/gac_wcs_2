package workbench.apps.cc.functions.infmodule.mainframe;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.infmodule.batch.Field;
import workbench.functions.infmodule.batch.IBatchFileFormat;
import workbench.functions.infmodule.batch.InterfaceFile;
import workbench.functions.infmodule.batch.InterfaceFileLoader;
import workbench.utils.DateUtils;
import workbench.utils.IoUtils;
import workbench.utils.StringUtils;

public class CCBatchFileFormat implements IBatchFileFormat{
	static final String SYMBOL_NEW_LINE = new String(new byte[]{0x0D, 0x0A});
	 
//		private String fileDate = null;
//		private String outputPath = null;
//		private String errorOutputPath=null;
//		private FileWriter errorFileWriter=null;//出错文件书写器
		private SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		private String timestampPattern="yyyyMMddHHmmss";
		private Log logger = LogFactory.getLog(CCBatchFileFormat.class);
		

		public boolean write(InterfaceFile file,List  contentList) {
           
			int n=contentList.size();
			FileWriter fileW=null;
			try{
				fileW= this.getWriter(file);
			for(int i=0;i<n;i++)
			{
			      Object[] contents= (Object[])contentList.get(i);
			      this.write(contents,fileW,file.getFieldList(),file.getFieldMap());
			}}catch(IOException e){
				e.printStackTrace();
			}
			finally{
				IoUtils.safeClose(fileW);	
			 }
			return true;
		}
		public boolean write(Object[] contents,FileWriter fileWriter,List fieldList,Map fieldMap) {
			int n=contents.length;
			//String value=null;
			int fLen=fieldList.size();
			try {
			for(int i=0;i<fLen;i++)
			{
				String name=(String)fieldList.get(i);
			    if(i<n)
				  fileWriter.write(formatField(contents[i].toString(),(Field)fieldMap.get(name)));
			    else
			      fileWriter.write(formatField(null,(Field)fieldMap.get(name)));
				//fileWriter.write(SYMBOL_NEW_LINE);
				fileWriter.flush();
			  
			}
			
			 }  catch (IOException e) {
			        
					e.printStackTrace();
					
					throw Exceptions.source(e);
				 }
			
			return true;
		
		}
		public String formatField(String contentStr,Field fld){
			if(contentStr==null){
				contentStr=fld.getDefaultValue();
			}
			int len=fld.getLength()+fld.getPrecision()-contentStr.length();
			if(len>0){
				if(fld.getType().equalsIgnoreCase("N"))
					return StringUtils.getZeroStr(len)+contentStr;
				else if(fld.getFillType().equalsIgnoreCase("R"))
					return contentStr+StringUtils.getSpaceStr(len);
				else
					return StringUtils.getSpaceStr(len)+contentStr;
			}
			return contentStr;
		}

		public FileWriter getWriter(InterfaceFile  fi) throws IOException {
			
				File path = new File(fi.getFilePath());
				if(!path.exists()) path.mkdirs();
			
				File out=new File(path,fi.getId());
				if(!out.exists()){
					out.createNewFile();
				}
				FileWriter fileWriter = new FileWriter(out, false);
		       return fileWriter;
			
		}
		
		public InterfaceFile generateFile(List content,String name,Timestamp ts){
			 InterfaceFile file=InterfaceFileLoader.getInstance().getFileByName(name);
			 file.setFileType(name);
			 file.setCreateDateTime(ts);
			// String timestr=DateUtils.format(ts,timestampPattern);
			 String dateStr=format.format(ts);
			 file.setId(name+"_"+dateStr+"_N");
			 file.setSendDateTime(ts);
			 this.write(file,content);
			 return file;
		 }
		 public InterfaceFile generateFile(String name){
		     InterfaceFile file=InterfaceFileLoader.getInstance().getFileByName(name);
			 return file;
		 }
//		 public static void toBeDel(String args[]){
//			 Timestamp t=new Timestamp(System.currentTimeMillis());
//			 SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
//			 System.out.println(format.format(t));
//		 }
			
}
