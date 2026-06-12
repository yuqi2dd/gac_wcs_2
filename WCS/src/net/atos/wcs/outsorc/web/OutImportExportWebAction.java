package net.atos.wcs.outsorc.web;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.dom4j.DocumentException;

import com.oreilly.servlet.MultipartRequest;

import net.atos.wcs.outsorc.helper.AgentDataLoadExportHandler;
import net.atos.wcs.outsorc.helper.OutCaseHandler;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.exception.DuplicateFileException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.web.QueryWebAction;

public class OutImportExportWebAction extends QueryWebAction {
	private OutCaseHandler outCaseHandler;
	private static final String[] FILE_TYPE ={".exe",".bat",".jsp",".js",".html",".class",".c",".cpp",".htm",".apk",".sql"};
	
	public Object actView() {
		super.actView();
		String csArea = outCaseHandler.csUserManagerArea(this.getUserId(),this.getPositionId());
		setTransientVar("csArea", csArea);
		
		setTransientVar("userId", this.getUserId());
		setTransientVar("positionId", this.getPositionId());
		return success();
	}
	
	public Object actPreImport(){
		return finish();
	}
	
	public Object actImportCollection()throws IOException{
		String curUserId = this.getUserId();
		String path = 
			AttachmentHandler.getInstance().getAttachmentPath("collection");
		String fileNameBody = "test";
			//AttachmentHandler.getInstance().getAttachmentName("", "", "");
		File atmtFile = null;
		try {
			atmtFile = this.saveUploadFile(path, "file1", fileNameBody);
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}

		String filename = atmtFile.getName();
		if(filename!=null){
			for (String type : FILE_TYPE) {
				if(filename.toLowerCase().endsWith(type)){
					atmtFile.delete();
					getRequest().setAttribute("error", "Y");
					throw Exceptions.code("upload_file_not_allow");
				}
			}
		}

		String errStr = null;
		try {
			errStr = AgentDataLoadExportHandler.getInstance().importCollection(atmtFile);
			if(errStr != null && !"".equals(errStr)){
				errStr = "以下合同号行动记录导入失败,请先下载模板后填入相应数据！"+errStr;
			}else{
				errStr = "导入成功！";
			}
		} catch (Exception e) {
			logger.error("导入异常", e);
			errStr = "导入异常";
		}
		setTransientVar("errStr", errStr);
		return actPreImport();
	}
	
	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path,
				maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));	
		File file = multi.getFile(inputName);
		return file;
	}
	public Object actSmeExportCase() throws Exception{
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		List<String> caseList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				caseList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("OutsourceCase")+".caseId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				caseList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		String[] caseIds = caseList.toArray(new String[caseList.size()]);
		HSSFWorkbook out = AgentDataLoadExportHandler.getInstance().export(caseIds,true);
		//ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		downLoadFileToPCXEXCEL(out, "case_export.xls");
		return success();
	}
	public Object actExportCase() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		List<String> caseList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				caseList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("OutsourceCase")+".caseId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				caseList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		String[] caseIds = caseList.toArray(new String[caseList.size()]);
		HSSFWorkbook out = AgentDataLoadExportHandler.getInstance().export(caseIds,false);
		//ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		downLoadFileToPCXEXCEL(out, "case_export.xls");
		return success();
	}
	
	private void downLoadFileToPCXEXCEL(HSSFWorkbook in, String fileName) throws IOException{
		
		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);	
		OutputStream out=null;
		
		try {
//			byte[]  b=new byte[1024];
//			int cnt =0;
			out=getResponse().getOutputStream();
			in.write(out);
			out.flush();
//			while(true){
//				 cnt = in.read(b);
//				if(cnt == -1) break;
//				out.write(b, 0, cnt);
//			}
		} finally {
			//if(in != null) in.close();
			if(out!=null)
				  out.close();
		}
		
	}
   private void downLoadFileToPC(String inFile, String fileName) throws IOException{
		
		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);	
		OutputStream out=null;
		InputStream in =null;
		try {
			byte[]  b=new byte[1024];
			int cnt =0;
			out=getResponse().getOutputStream();
			in =  new FileInputStream(inFile);
			while(true){
				cnt = in.read(b);
				if(cnt == -1) break;
				out.write(b, 0, cnt);
			}
		} finally {
			//if(in != null) in.close();
			if(out!=null){
				  out.close();
			}
			if(in!=null){
				in.close();
			}
		}
		
	}
	
	public Object actDownloadTemp() throws IOException{
		
		
		
	    java.util.Properties properties = new Properties();
	    String fileName = "outsourcingCollectionReport.xls";
	    String res ="";

	    //TheClazz表示当前方法所在的类。

	    Class clazz = OutImportExportWebAction.class;
	    java.net.URL urls = clazz .getResource("");
	    //str会得到这个函数所在类的路径
	    String str = urls.toString();
	    //截去file：/

	    str = str.substring(6, str.length());
	    //将%20换成空格（这是因为假如文件所在的目录带有空格的话，会在取得的字符串上变成%20）
	    str = str.replaceAll("%20", " ");
	    //查找“classes”在该字符串的位置
	    int num = str.indexOf("classes");
	    str = str.substring(0, num + "classes".length());//tomcat部署的当前项目所有的classes目录所对应的路径
	    str = str+"/resource/dataMigration/outsourcing/collectionImport";
	  
	   downLoadFileToPC(str+File.separator+ fileName,fileName);
	   return success();
	}
	
	public OutCaseHandler getOutCaseHandler() {
		return outCaseHandler;
	}

	public void setOutCaseHandler(OutCaseHandler outCaseHandler) {
		this.outCaseHandler = outCaseHandler;
	}
}
