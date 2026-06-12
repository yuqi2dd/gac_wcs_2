package net.atos.wcs.app.attachment.web;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.oreilly.servlet.MultipartRequest;

import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import workbench.apps.css.entities.generated.Attachment;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.exception.DuplicateFileException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class AttachmentWebAction extends AppWebAction{
	
	
	public Object actPreUpload(){
		Map result = new HashMap();
		try{
			List atmttyplist = EnumLoader.getInstance().loadByName("List", "atmttyplist").getData();
			result.put("data", atmttyplist);
			result.put("state", "001");
			
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "异常：" + e.getMessage());
			logger.error("异常：" + e.getMessage(), e);
	
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/*
	 * 查询催收附件列表
	 */	
	public Object actAttachment(){
		
		Map result = new HashMap();
		try{
		
			String caseIdStr = request("caseId").stringValue();
			String caseId = StringUtils.isNotEmpty(caseIdStr) ? caseIdStr.trim() : null;

			SQL sqlColl = AttachmentHandler.getInstance().getAttachmentSQL(caseId);
			
			JsonPager pager = pager(sqlColl);
			result.put("pager", pager);
			
			result.put("state", "001");
	
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "异常：" + e.getMessage());
			logger.error("异常：" + e.getMessage(), e);
	
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
		
	public Object actDelete() throws IOException {

		Map result = new HashMap();
		try{
			String atmtId = request("atmtId").stringValue();
			Attachment a = 
				(Attachment)HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);
			a.getFileName();
			File aFile = new File(a.getFileLocation(), a.getFileName());
			org.apache.commons.io.FileUtils.deleteQuietly(aFile);
			HibernateTemplateEx.getInstance().delete(a);
			HibernateTemplateEx.getInstance().flush();
			result.put("state", "001");
			
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "异常：" + e.getMessage());
			logger.error("异常：" + e.getMessage(), e);
	
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 
	 * 上传附件*/
	public Object actUpload() throws IOException{
		Map result = new HashMap();
		try{
			String atmtType = super.requestDaoWeb("atmtType").stringValue();
			//request("atmtType").stringValue();
			String caseId = requestDaoWeb("caseId").stringValue();
//			String realName = requestDaoWeb("realName").stringValue();
			String realName = new String(getRequest().getParameter("realName").toString().getBytes("8859_1"), "UTF-8");
//			String signAddress=  new String(getRequest().getParameter("signAddress").toString().getBytes("8859_1"), "UTF-8");
			String curUserId = this.getUserId();
			String curPositionId = this.getPositionId();
			
			String path = 
				AttachmentHandler.getInstance().getAttachmentPath("case");
			String fileNameBody = 
				AttachmentHandler.getInstance().getAttachmentName(caseId, atmtType, curPositionId);
			
			File atmtFile = null;
			try {
				atmtFile = this.saveUploadFile(path, "file1", fileNameBody);
			} catch (DuplicateFileException e) {
				getRequest().setAttribute("error", "Y");
				throw Exceptions.code("duplicated_upload_file_name");
			}
			
			Attachment atmt = new Attachment();
			atmt.setAtmtType(atmtType);
			atmt.setUploadTime(DateUtils.getSysCalendar().getTime());
			atmt.setUploadPosition(curPositionId);
			atmt.setUploadUserId(curUserId);
			atmt.setRealName( realName);
			atmt.setFileLocation(path);
			atmt.setFileName(atmtFile.getName());
			atmt.setCaseId(caseId);
			HibernateTemplateEx.getInstance().save(atmt);
			result.put("state", "001");
		} catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "异常：" + e.getMessage());
			logger.error("异常：" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path,
				maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));	
		File file = multi.getFile(inputName);
		return file;
	}
	
	public Object actDownload() throws IOException {
		String atmtId = request("atmtId").stringValue();
		Attachment a = 
			(Attachment)HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);
		
		File atmtFile = new File(a.getFileLocation(), a.getFileName());
		
		boolean isInline = false; // 是否允许直接在浏览器内打开(如果浏览器能够预览此文件内容,
		if (atmtFile.exists() && atmtFile.canRead()) {
			String mimetype = null;
			mimetype = "application/octet-stream;charset=ISO8859-1";
			getResponse().setContentType(mimetype);
			String ua = getRequest().getHeader("User-Agent"); // 获取终端类型
			if (ua == null)
				ua = "User-Agent: Mozilla/4.0 (compatible; MSIE 6.0;)";
			String downFileName = new String(atmtFile.getName().getBytes(),
					"ISO8859-1");
			String inlineType = isInline ? "inline" : "attachment"; // 是否内联附件
			getResponse().setHeader("Content-Disposition",
					inlineType + ";filename=" + downFileName);
			getResponse().setContentLength((int) atmtFile.length()); // 设置下载内容大小
			byte[] buffer = new byte[40960]; // 缓冲区
			BufferedOutputStream output = null;
			BufferedInputStream input = null;
			try {
				output = new BufferedOutputStream(getResponse()
						.getOutputStream());
				input = new BufferedInputStream(new FileInputStream(atmtFile));

				int n = (-1);
				while ((n = input.read(buffer, 0, 40960)) > -1) {
					output.write(buffer, 0, n);
				}
				getResponse().flushBuffer();
			} catch (Exception e) {
				logger.error("Download log file error",e);
			} // 用户可能取消了下载
			finally {
				if (input != null)
					input.close();
				if (output != null)
					output.close();
			}

		}
		return success();
	}
	
}
