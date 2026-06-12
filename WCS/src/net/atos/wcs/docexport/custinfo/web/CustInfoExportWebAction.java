package net.atos.wcs.docexport.custinfo.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.docexport.CustomerInfoDocGenerator;
import net.atos.wcs.docexport.lawsuit.service.LawsuitExportHandler;
import net.lingala.zip4j.core.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.util.Zip4jConstants;

import org.apache.commons.lang.SystemUtils;

import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.DaoWebAction;

public class CustInfoExportWebAction extends DaoWebAction {
	

	private String docType ="CUS_0001";   //客户资料导出模板
	
	public Object actCustExportDoc() throws Exception {
		String contractNos = request("contractNo").stringValue();
		
		List<String> contractNoList=null;
		
		if(contractNos!=null){
			contractNoList=Arrays.asList(contractNos.split(";"));
		}
		
		
		String path = WorkbenchConfig.getWorkbenchPath(LawsuitExportHandler.DOC_FILE_PATH);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyyMMdd");
		
		//新建一个临时目录,用来存放批量文件
		path = path+SystemUtils.FILE_SEPARATOR+"CustomerExport"+sdf.format(Calendar.getInstance().getTime());
		File pathFile= new File(path);
		if (!pathFile.isDirectory() || !pathFile.exists())
			pathFile.mkdirs();
	
		ZipFile zipFile = new ZipFile("客户信息_"+"_"+sdf2.format(Calendar.getInstance().getTime())+".zip"); 
		ArrayList filesToAdd = new ArrayList(); 
		for(String contractNo :contractNoList){
		
		    CustomerInfoDocGenerator generator = new CustomerInfoDocGenerator();
				
			File templateFile = generator.getTemplateFile(docType);
			String fileName = contractNo+".docx";
			File destFile = generator.getDestFile(path, fileName);
			Map<String,Object> params = new HashMap<String, Object>();
			params.put("contractNo", contractNo);
			Map<String, Object> contentMap = generator.generateContents(params);
			generator.generateDocx(templateFile, contentMap, destFile);
			filesToAdd.add(destFile);
		}
		
		ZipParameters parameters = new ZipParameters();

		parameters.setCompressionMethod(Zip4jConstants.COMP_DEFLATE);
		parameters.setCompressionLevel(Zip4jConstants.DEFLATE_LEVEL_NORMAL);
		zipFile.addFiles(filesToAdd, parameters);
		exportDoc(this, zipFile.getFile());
		
		//删除临时文件夹
		if(pathFile != null && pathFile.exists()){
			File[] files = pathFile.listFiles(); 
			try{
				if(files!=null &&files.length>0){
					for (int i = 0; i < files.length; i++) {
						//删除子文件   
						files[i].delete();
					}
				}
				pathFile.delete();
			}catch(Exception ex){
				logger.error(ex);
			}
		}
		
		return success();
	}
	
	public Object actSMECustExportDoc() throws Exception {
		String contractNos = request("contractNo").stringValue();
		
		List<String> contractNoList=null;
		
		if(contractNos!=null){
			contractNoList=Arrays.asList(contractNos.split(";"));
		}
		
		
		String path = WorkbenchConfig.getWorkbenchPath(LawsuitExportHandler.DOC_FILE_PATH);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyyMMdd");
		
		//新建一个临时目录,用来存放批量文件
		path = path+SystemUtils.FILE_SEPARATOR+"CustomerExport"+sdf.format(Calendar.getInstance().getTime());
		File pathFile= new File(path);
		if (!pathFile.isDirectory() || !pathFile.exists())
			pathFile.mkdirs();
	
		ZipFile zipFile = new ZipFile("客户信息_"+"_"+sdf2.format(Calendar.getInstance().getTime())+".zip"); 
		ArrayList filesToAdd = new ArrayList(); 
		for(String contractNo :contractNoList){
		
		    CustomerInfoDocGenerator generator = new CustomerInfoDocGenerator();
				
			File templateFile = generator.getTemplateFile(docType);
			String fileName = contractNo+".docx";
			File destFile = generator.getDestFile(path, fileName);
			Map<String,Object> params = new HashMap<String, Object>();
			params.put("contractNo", contractNo);
			Map<String, Object> contentMap = generator.generateContents(params);
			generator.generateSMEDocx(templateFile, contentMap, destFile);
			filesToAdd.add(destFile);
		}
		
		ZipParameters parameters = new ZipParameters();

		parameters.setCompressionMethod(Zip4jConstants.COMP_DEFLATE);
		parameters.setCompressionLevel(Zip4jConstants.DEFLATE_LEVEL_NORMAL);
		zipFile.addFiles(filesToAdd, parameters);
		exportDoc(this, zipFile.getFile());
		
		//删除临时文件夹
		if(pathFile != null && pathFile.exists()){
			File[] files = pathFile.listFiles(); 
			try{
				if(files!=null &&files.length>0){
					for (int i = 0; i < files.length; i++) {
						//删除子文件   
						files[i].delete();
					}
				}
				pathFile.delete();
			}catch(Exception ex){
				logger.error(ex);
			}
		}
		
		return success();
	}
	
	/**
	 * 单个文件下载
	 * @return
	 * @throws Exception
	 */
	public Object actExportDoc() throws Exception {
        String contractNo = request("contractNo").stringValue();
        
	    CustomerInfoDocGenerator generator = new CustomerInfoDocGenerator();
			
		File templateFile = generator.getTemplateFile(docType);
		String path = WorkbenchConfig.getWorkbenchPath(LawsuitExportHandler.DOC_FILE_PATH);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String fileName = contractNo+sdf.format(Calendar.getInstance().getTime())+".docx";
		
		File destFile = generator.getDestFile(path, fileName);
		Map<String,Object> params = new HashMap<String, Object>();
		params.put("contractNo", contractNo);
		Map<String, Object> contentMap = generator.generateContents(params);
		generator.generateDocx(templateFile, contentMap, destFile);

		exportDoc(this, destFile);
		
		return success();
	}

	/**
	 * 单个文件下载
	 * @return
	 * @throws Exception
	 */
	public Object actExportSMEDoc() throws Exception {
        String contractNo = request("contractNo").stringValue();
        
	    CustomerInfoDocGenerator generator = new CustomerInfoDocGenerator();
			
		File templateFile = generator.getTemplateFile(docType);
		String path = WorkbenchConfig.getWorkbenchPath(LawsuitExportHandler.DOC_FILE_PATH);
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String fileName = contractNo+sdf.format(Calendar.getInstance().getTime())+".docx";
		
		File destFile = generator.getDestFile(path, fileName);
		Map<String,Object> params = new HashMap<String, Object>();
		params.put("contractNo", contractNo);
		Map<String, Object> contentMap = generator.generateContents(params);
		generator.generateSMEDocx(templateFile, contentMap, destFile);

		exportDoc(this, destFile);
		
		return success();
	}
	
	public static synchronized void exportDoc(CustInfoExportWebAction webAction, File destFile) throws Exception{
		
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
	
	public static void downloadToPC(CustInfoExportWebAction webAction,File caseFile) throws Exception{
		webAction.setContentType("text/plain;charset=GBK");
		webAction.setHeader("Content-disposition", "attachment;filename=" + new String(caseFile.getName().getBytes("gb2312"), "ISO8859-1" ));	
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