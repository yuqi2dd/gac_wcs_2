package net.atos.wcs.agentcommission.web;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import com.oreilly.servlet.MultipartRequest;

import net.atos.wcs.agentcommission.service.CommissionRateHandler;
import net.atos.wcs.entity.agentcommission.CommissionRate;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.exceptions.global.exceptions.Exceptions;


public class CommissionRateWebAction extends DaoWebAction {
	public Object actQuery(){
		String agentId=request("agentId").stringValue();
		String placType=request("placType").stringValue();
		SQL sql = CommissionRateHandler.getInstance().getCommissionRateList(agentId, placType);
		//setTransientVar("commissionRateList",rsList);
		this.makePagerNew_SQL(sql);
		this.loadDsMeta();
		List agentList = EnumLoader.getInstance().loadByName("List", "agentList").getData();
		setTransientVar("agentId", agentId);
		setTransientVar("placType", placType);
		setTransientVar("agentList", agentList);
		
		return success();
	}
	
	public Object actPreAdd() {
		List agentList = EnumLoader.getInstance().loadByName("List", "agentList").getData();
		setTransientVar("agentList", agentList);
		return finish();
	}
	public Object actDownloadTemp() throws IOException{
		HSSFWorkbook book = CommissionRateHandler.getInstance().getAllRateExcel();
		downLoadFileToPCXEXCEL(book,"CommissionRate.xls");
		return finish();
	}

	public Object actImportTemp() throws IOException{
		
		String path =  AttachmentHandler.getInstance().getAttachmentPath("case");
			
		String fileNameBody = "CommissionRate.xls";
		File atmtFile = null;
		try {
			atmtFile = this.saveUploadFile(path, "file1", fileNameBody);
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		if(atmtFile!=null){
			List errors = new ArrayList();
			List m = CommissionRateHandler.getInstance().parseFile(atmtFile,errors);
			String errorMsg = "";
			if((m==null||m.size()==0)&&errors.isEmpty()){
				errorMsg ="data not exists , please try again!";
				getRequest().setAttribute("error", "Y");
				this.setTransientVar("errorMsg", errorMsg);
			}else if(!errors.isEmpty()){
				//errorMsg ="data errors, please try again!";
				getRequest().setAttribute("error", "Y");
				this.setTransientVar("errors", errors);
				this.setTransientVar("errorMsg", errorMsg);
			}else{
				
				CommissionRateHandler.getInstance().batchSave(m);
				m.clear();
				getRequest().setAttribute("error", "N");
			}
		}
		
		return finish();
	}
	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path,
				maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));	
		File file = multi.getFile(inputName);
		return file;
	}
	private void downLoadFileToPCXEXCEL(HSSFWorkbook in, String fileName) throws IOException{
		
		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);	
		OutputStream out=null;
		
		try {
			out=getResponse().getOutputStream();
			in.write(out);
			out.flush();
		} finally {
			if(out!=null)
				  out.close();
		}
		
	}
    public Object actAdd() {
		String agentId=request("agentId").stringValue();
    	String placType=request("placType").stringValue();
		int overdueMin=request("overdueMin").intValue();
		int overdueMax=request("overdueMax").intValue();
		int repossMin=request("repossMin").intValue();
		int repossMax = request("repossMax").intValue();
		double commissionRate = request("commissionRate").doubleValue();
		if(placType!=null&&!"".equals(placType)){
			try{
				CommissionRate c = new CommissionRate();
				c.setAgentId(agentId);
				c.setPlacType(placType);
				c.setOverdueMin(overdueMin);
				c.setOverdueMax(overdueMax);
				c.setCommissionRate(commissionRate);
				c.setRepossMin(repossMin);
				c.setRepossMax(repossMax);
				c.setInsertDt(new Date());
				CommissionRateHandler.getInstance().addCommissionRate(c);
			}catch(Exception e){
				logger.error("保存失败："+e.getMessage(),e);
			}
		}else{
			logger.info("不能保存CommissionRate：placType不存在。"+placType);
		}
		return actQuery();
	}
    public Object actPreUpdate() {
    	String id=request("id").stringValue();
    	CommissionRate c = CommissionRateHandler.getInstance().getCommissionRateById(id);
    	this.setTransientVar("commissionRate", c);
		setTransientVar("agentId", c.getAgentId());
		List agentList = EnumLoader.getInstance().loadByName("List", "agentList").getData();
		setTransientVar("agentList", agentList);
		return success(); 
	}
  
    public Object actUpdate() {
    	String id=request("id").stringValue();

		String agentId=request("agentId").stringValue();
    	String placType=request("placType").stringValue();
		int overdueMin=request("overdueMin").intValue();
		int overdueMax=request("overdueMax").intValue();
		int repossMin=request("repossMin").intValue();
		int repossMax = request("repossMax").intValue();
		double commissionRate = request("commissionRate").doubleValue();
		if(id!=null&&!"".equals(id)&&placType!=null&&!"".equals(placType)){
			try{
				CommissionRate c = new CommissionRate();
				c.setId(id);
				c.setAgentId(agentId);
				c.setPlacType(placType);
				c.setOverdueMin(overdueMin);
				c.setOverdueMax(overdueMax);
				c.setCommissionRate(commissionRate);
				c.setRepossMin(repossMin);
				c.setRepossMax(repossMax);
				c.setUpdateDt(new Date());
				CommissionRateHandler.getInstance().updateCommissionRate(c);
			}catch(Exception e){
				logger.error("更新失败："+e.getMessage(),e);
			}
		}else{
			logger.info("不能更新CommissionRate：id不存在或者placType不存在。"+id);
		}
		return actQuery();
	}
	
	public Object actDelete() throws Exception  {
		String id=request("id").stringValue();
		try{
			CommissionRateHandler.getInstance().delCommissionRateById(id);
		}catch(Exception e){
			logger.error("删除失败："+e.getMessage(),e);
			throw e;
		}
		return this.actQuery();
	}
	
	
}
