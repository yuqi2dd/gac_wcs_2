package net.atos.wcs.app.operation.web;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.oreilly.servlet.MultipartRequest;

import workbench.apps.css.entities.generated.Attachment;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.exception.DuplicateFileException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.app.operation.service.SignInHandler;

public class SignInWebAction extends AppWebAction{

	/**
	 * app用户签入、签到
	 * 保存签入时间，签入地点（gps，中文地址），签入备注（如果签入时间不在设置的时间），附件
	 * 签入时，新增一个行程，设置行程的起点id为签到id
	 * 签到时，先更新上一个行程的结束id为签到id，计算里程，然后新增一个行程，设置行程的起点id为签到id
	 * @return
	 */
	public Object actCheckIn(){
		Map result = new HashMap();
		try{
		
			final String userId = this.getUserId();
			if(userId!=null&&!"".equals(userId)){
				double longitude = requestDaoWeb("longitude").doubleValue();
				double latitude = requestDaoWeb("latitude").doubleValue();
				String signAddress=  new String(getRequest().getParameter("signAddress").toString().getBytes("8859_1"), "UTF-8");
				String memoContent= new String(getRequest().getParameter("memoContent").toString().getBytes("8859_1"), "UTF-8");
				String flag = requestDaoWeb("flag").stringValue();
				String type  =requestDaoWeb("type").stringValue();
				String taskLineId  =requestDaoWeb("taskLineId").stringValue();//当前正在处理的计划
				String currRouteId = requestDaoWeb("currRouteId").stringValue();
				Double currDistance = requestDaoWeb("currDistance").doubleValue();
				String caseId = requestDaoWeb("caseId").stringValue();
				
				if(SignInHandler.getInstance().TYPE_SIGNIN.equals(type)&&caseId != null){
					String realName = new String(getRequest().getParameter("realName").toString().getBytes("8859_1"), "UTF-8");
					uploadFile(caseId,realName);
				}
				Map m =SignInHandler.getInstance().singin(userId,currRouteId, type,taskLineId,longitude,latitude,signAddress,memoContent,currDistance,flag);
				result.put("state", "001");
				result.put("msg", "签入成功！");
				result.put("data", m);
			}else{
				result.put("state", "002");
				result.put("msg", "没有找到用户，请先登陆！");
			}
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "签入异常,请重试！");
			logger.error("签入异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}

	private void uploadFile(String caseId,String realName) throws IOException{
		//String realName = requestDaoWeb("realName").stringValue();
		String curUserId = this.getUserId();
		String curPositionId = this.getPositionId();
		
		String path = 
			AttachmentHandler.getInstance().getAttachmentPath("case");
		String fileNameBody = 
			AttachmentHandler.getInstance().getAttachmentName(caseId, "0001", curPositionId);
		
		File atmtFile = null;
		try {
			atmtFile = saveUploadFile(path, "file1", fileNameBody);
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		
		Attachment atmt = new Attachment();
		atmt.setAtmtType("0001");
		atmt.setUploadTime(DateUtils.getSysCalendar().getTime());
		atmt.setUploadPosition(curPositionId);
		atmt.setUploadUserId(curUserId);
		atmt.setRealName( realName );
		atmt.setFileLocation(path);
		atmt.setFileName(atmtFile.getName());
		atmt.setCaseId(caseId);
		HibernateTemplateEx.getInstance().save(atmt);
	}
	/**
	 * app用户签出
	 * 保存签出时间，签出地点（gps，中文地址），签出备注（如果签出时间不在设置的时间）
	 * 签到时，先更新上一个行程的结束id为签到id。计算里程
	 * @return
	 */
	public Object actCheckOut(){
		Map result = new HashMap();
		try{
		
			final String userId = this.getUserId();
			if(userId!=null&&!"".equals(userId)){
				double longitude = request("longitude").doubleValue();
				double latitude = request("latitude").doubleValue();
				String signAddress = request("signAddress").stringValue();
				String memoContent = request("memoContent").stringValue();
				String taskLineId  =request("taskLineId").stringValue();//当前正在处理的计划
				String currRouteId = request("currRouteId").stringValue();
				String flag = request("flag").stringValue();
				double currDistance = request("currDistance").doubleValue();
				SignInHandler.getInstance().checkOut(userId, currRouteId, taskLineId, longitude, latitude, signAddress, memoContent,currDistance,flag);
				result.put("state", "001");
				result.put("msg", "签出成功！");
			}else{
				result.put("state", "002");
				result.put("msg", "没有找到用户，请先登陆！");
			}
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "签出异常,请重试！");
			logger.error("签出异常："+e.getMessage(),e);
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
}
