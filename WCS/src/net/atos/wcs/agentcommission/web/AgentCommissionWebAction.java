package net.atos.wcs.agentcommission.web;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.agentcommission.AgentCommission;

import com.oreilly.servlet.MultipartRequest;

import workbench.app.cc.entities.generated.Agent;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class AgentCommissionWebAction extends DaoWebAction {
	private static final String[] FILE_TYPE ={".zip",".pdf",".jpg",".png",".rar",".docx",".doc",".jpeg",".msg",".mp3",".gif",".xls",".xlsx",".tif",".heic",".wav",".wps"};
	public Object actQuery(){
		super.actQuery();
		this.setTransientVar("currUser", this.getUserId());
		return finish();
	}
	
	public Object actPreAdd() {
		List agentList = EnumLoader.getInstance().loadByName("List", "agentList").getData();
		setTransientVar("agentList", agentList);
		return finish();
	}
	
	public Object actAddCommission()throws IOException{
		String commissionMonth = request("settlementMonth").stringValue();
		String companyId = request("companyId").stringValue();
		Double settlementAmt = new Double(request("settlementAmt").stringValue());
		String curUserId = this.getUserId();
		//临时
		//User user = (User) EntityManager.get(User.class, curUserId);
		//Agent agent = (Agent)  HibernateTemplateEx.getInstance().get(Agent.class, companyId);
		String path = 
			AttachmentHandler.getInstance().getAttachmentPath("agent");
		String fileNameBody = companyId;
			//AttachmentHandler.getInstance().getAttachmentName("", "", "");
		File atmtFile = null;
		try {
			atmtFile = this.saveUploadFile(path, "file1", fileNameBody);
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		String filename = atmtFile.getName();
		if(filename != null){
			boolean allowed = false;
			for (String type : FILE_TYPE) {
				if(filename.toLowerCase().endsWith(type)){
					allowed = true;
					break;
				}
			}
			if(!allowed){
				atmtFile.delete();
				getRequest().setAttribute("error", "Y");
				throw Exceptions.code("upload_file_not_allow");
			}
		}
		AgentCommission agentCommission = new AgentCommission();
		agentCommission.setCreateUser(curUserId);
		agentCommission.setAtmtLocation(path);
		agentCommission.setAtmtName(atmtFile.getName());
		agentCommission.setCreateDt(DateUtils.getSysDate());
		agentCommission.setCompanyId(companyId);
		agentCommission.setSettlementMonth(commissionMonth);
		agentCommission.setSettlementAmt(settlementAmt);
		HibernateTemplateEx.getInstance().save(agentCommission);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}
	
	public Object actDownload() throws IOException {
		String atmtId = request("atmtId").stringValue();
		AgentCommission agentCommission = (AgentCommission) HibernateTemplateEx.getInstance().get(AgentCommission.class, atmtId);
		File atmtFile = new File(agentCommission.getAtmtLocation(), agentCommission.getAtmtName());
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
	
	public Object actDelete() throws IOException {
		String atmtId = request("atmtId").stringValue();
		AgentCommission agentCommission = (AgentCommission) HibernateTemplateEx.getInstance().get(AgentCommission.class, atmtId);
		File atmtFile = new File(agentCommission.getAtmtLocation(), agentCommission.getAtmtName());
		org.apache.commons.io.FileUtils.deleteQuietly(atmtFile);
		HibernateTemplateEx.getInstance().delete(agentCommission);
		return this.actQuery();
	}
	
	
	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path,
				maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));	
		File file = multi.getFile(inputName);
		return file;
	}
}
