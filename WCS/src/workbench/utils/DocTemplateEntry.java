package workbench.utils;

import java.io.File;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;

public class DocTemplateEntry implements GacBatchConstants{
	protected static String path="/docTemplate/";
	//public static String TEMPLATE_PATH = "doc_template";
	
	public static String CHARGE_OFF_TEMP = "chargeoff_temp.docx";
	
	public static File getTemplateFile(String fileType) throws Exception{
		String filePath;
		if(CommonUtils.isWebApp()){
	        filePath = workbench.core.java.util.WorkbenchConfig.getResourcePath(path);
		}
		else{
		    filePath=DOC_TEMPLATE_PATH;
		}
		System.out.println(filePath);
		File pathFile = new File(filePath);
		if(!pathFile.isDirectory() || !pathFile.exists())
			throw new Exception("template path does not exists");
		else{
			File tempFile = new File(pathFile,fileType);
			if(!tempFile.exists())
				throw new Exception("template file does not exists:"+fileType);
			else
				return tempFile;
		}
	}

}
