package net.atos.wcs.docexport.field.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import net.atos.wcs.docexport.field.service.FieldExportHandler;
import net.atos.wcs.docexport.IDocumentGenerator;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.DaoWebAction;


public class FieldExportWebAction extends DaoWebAction {
	
	public Object actDocList(){
		this.setTransientVar("docTypeList", FieldExportHandler.getDocType());
		return success();
	}
	
	public Object actExportDoc() throws Exception {
		String caseId = request("caseId").stringValue();
		String docType = request("type").stringValue();
		
		IDocumentGenerator generator = FieldExportHandler.getDocGenerator(docType);
		File templateFile = generator.getTemplateFile(docType);
		
		String path = WorkbenchConfig.getWorkbenchPath(FieldExportHandler.DOC_FILE_PATH);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String fileName = "_"+sdf.format(Calendar.getInstance().getTime())+".docx";
		
		File destFile = generator.getDestFile(path, fileName);
		Map<String,Object> params = new HashMap<String, Object>();
		params.put("caseId", caseId);
		params.put("docType", docType);
		Map<String, Object> contentMap = generator.generateContents(params);
		generator.generateDocx(templateFile, contentMap, destFile);
		
		exportDoc(this, destFile);
		return success();
	}
	
	public static synchronized void exportDoc(FieldExportWebAction webAction, File destFile) throws Exception{
		
		try{
			downloadToPC(webAction,destFile);
		}catch(Exception e){
			logger.error(e);
			throw e;
		}finally{
			if(destFile != null && destFile.exists()){
				try{
					destFile.delete();
				}catch(Exception ex){
					logger.error(ex);
				}
			}
		}
	}
	
	public static void downloadToPC(FieldExportWebAction webAction,File caseFile) throws Exception{
		webAction.setContentType("text/plain;charset=GBK");
		webAction.setHeader("Content-disposition", "attachment;filename=" + caseFile.getName());	
		FileInputStream in = null;
		OutputStream out=null;
		try {
			in = new FileInputStream(caseFile);
			byte[]  b=new byte[1024];
			int cnt =0;
			out=webAction.getResponse().getOutputStream();
			while(true){
				cnt = in.read(b);
				if(cnt == -1) break;
				out.write(b,0,cnt);
			}
		} finally {
			if(in != null) in.close();
			if(out!=null)
				out.close();
		}
	}
}
