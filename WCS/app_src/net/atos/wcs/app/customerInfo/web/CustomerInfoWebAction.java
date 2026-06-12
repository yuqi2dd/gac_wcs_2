package net.atos.wcs.app.customerInfo.web;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.StringUtils;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.app.customerInfo.service.CustomerInfoHandler;
import net.atos.wcs.entity.address.CustomerCMSAddress;
import net.atos.wcs.entity.address.CustomerWCSAddress;
import net.atos.wcs.entity.defautlMailingAddress.DefaultMailingAddress;
import net.atos.wcs.entity.defautlSMS.DefaultSMS;
import net.atos.wcs.entity.email.CustomerCMSEmail;
import net.atos.wcs.entity.email.CustomerWCSEmail;
import net.atos.wcs.entity.phone.CustomerCMSPhone;
import net.atos.wcs.entity.phone.CustomerWCSPhone;
import net.atos.wcs.webservice.callBpAlterWebService.BpInfo;
/**
 * 客户信息维护
 *
 */
@SuppressWarnings({"rawtypes","unchecked"})
public class CustomerInfoWebAction extends AppWebAction{
	/**
	 * 查看客户信息页面各联系信息
	 * @return
	 */
	public Object actCustomerInfoView(){

		Map result = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
			SQL sqlStr = SQL.begin().sql("select * from cm_case_sum ccs where ccs.case_id='"+caseId+"'").end();
			String contractId = "";
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			if(listStr!=null&&listStr.size()>0){
				Map map=(Map) listStr.get(0);
				 contractId=map.get("contract_id")+"";
			}
			
			List<CustomerCMSPhone> phoneList = CustomerInfoHandler.getInstance().getCustomerCMSPhoneList(contractId);
		
			List<CustomerCMSAddress> addressList = CustomerInfoHandler.getInstance().getCustomerCMSAddressList(contractId);
			List<CustomerCMSEmail> emailList = CustomerInfoHandler.getInstance().getCustomerCMSEmailList(contractId);
			List<CustomerWCSPhone> wcsPhoneList =CustomerInfoHandler.getInstance().getCustomerWCSPhoneList(contractId);
			List<CustomerWCSAddress>wcsAddressList = CustomerInfoHandler.getInstance().getCustomerWCSAddressList(contractId);
			List<CustomerWCSEmail> wcsEmailList = CustomerInfoHandler.getInstance().getCustomerWCSEmailList(contractId);
			DefaultSMS defaultSMS = CustomerInfoHandler.getInstance().getDefaultSMS(contractId);
			DefaultMailingAddress defaultMailingAddress =CustomerInfoHandler.getInstance().getDefaultMailingAddress(contractId);
			result.put("phoneList", phoneList);
			result.put("addressList", addressList);
			result.put("emailList", emailList);
			result.put("wcsPhoneList", wcsPhoneList);
			result.put("wcsAddressList", wcsAddressList);
			result.put("wcsEmailList", wcsEmailList);
			result.put("defaultSMS", defaultSMS);
			result.put("defaultMailingAddress", defaultMailingAddress);
			result.put("contractId", contractId);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		  
		return success();
	}

	/**
	 * 编辑CMS电话有效性
	 * @return
	 * @throws Exception
	 */
	public Object actCustomerInfoCMSPhoneEdit() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String phoneSeq=request("phoneSeq").stringValue();
			String bpId=request("bpId").stringValue();
			String bpRoleCde=request("bpRoleCde").stringValue();
			String phoneTypeCde=request("phoneTypeCde").stringValue();
				
			CustomerCMSPhone phone =CustomerInfoHandler.getInstance().getCustomerCMSPhone(contractId, bpId, bpRoleCde, phoneTypeCde, phoneSeq);
			Map customerValidDate =CustomerInfoHandler.getInstance().getCMSCustomerValidDate("1",contractId, bpId, bpRoleCde, phoneTypeCde, phoneSeq);
			
			if(customerValidDate!=null&&customerValidDate.get("is_validate")!=null){
				phone.setValidateInfo(customerValidDate.get("is_validate")+"");
				CustomerInfoHandler.getInstance().initSelectVal(result,"","",customerValidDate.get("is_validate")+"","","");
			}else{
				phone.setValidateInfo("");
				CustomerInfoHandler.getInstance().initSelectVal(result,"","","","","");
			}
			result.put("phone", phone);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
		}
		 
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
 
	/**
	 * 编辑CMS地址有效性
	 * @return
	 * @throws Exception
	 */
	public Object actCustomerInfoCMSAddressEdit() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String addressSeq=request("addressSeq").stringValue();
			String bpId=request("bpId").stringValue();
			String bpRoleCde=request("bpRoleCde").stringValue();
			String addressTypeCde=request("addressTypeCde").stringValue();
			 
			CustomerCMSAddress address = CustomerInfoHandler.getInstance().getCustomerCMSAddress(contractId, bpId, bpRoleCde, addressTypeCde, addressSeq);
			Map customerValidDate =CustomerInfoHandler.getInstance().getCMSCustomerValidDate("2",contractId, bpId, bpRoleCde, addressTypeCde, addressSeq);
			
			if(customerValidDate!=null&&customerValidDate.get("is_validate")!=null){
					address.setValidateInfo(customerValidDate.get("is_validate")+"");
					CustomerInfoHandler.getInstance().initSelectVal(result,"","",customerValidDate.get("is_validate")+"","","");
			}else{
				address.setValidateInfo("");
				CustomerInfoHandler.getInstance().initSelectVal(result,"","","","","");
			}
			result.put("address", address);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
		}
		 
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * 编辑CMS邮件地址有效性
	 * @return
	 * @throws Exception
	 */
	public Object actCustomerInfoCMSEmailEdit() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String emailSeq=request("emailSeq").stringValue();
			String bpId=request("bpId").stringValue();
			String bpRoleCde=request("bpRoleCde").stringValue();
			
			CustomerCMSEmail email= CustomerInfoHandler.getInstance().getCustomerCMSEmail(contractId, bpId, bpRoleCde, emailSeq);
			Map customerValidDate =CustomerInfoHandler.getInstance().getCMSCustomerValidDate("3",contractId, bpId, bpRoleCde,null,  emailSeq);
			
			if(customerValidDate!=null&&customerValidDate.get("is_validate")!=null){
				email.setValidateInfo(customerValidDate.get("is_validate")+"");
				CustomerInfoHandler.getInstance().initSelectVal(result,"","",customerValidDate.get("is_validate")+"","","");
			}else{
				email.setValidateInfo("");
				CustomerInfoHandler.getInstance().initSelectVal(result,"","","","","");
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
		
	}
		
	/**
	 * cms邮箱有效性保存
	 * @return
	 * @throws Exception
	 */
	public Object actCustomerInfoCMSEmailEditSave() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String bpId=request("bpId").stringValue();
			String isValid=request("isValid").stringValue();
			String bpRoleCde=request("bpRoleCde").stringValue();
			String emailSeq=request("emailSeq").stringValue();
			CustomerInfoHandler.getInstance().saveCustomerValidDate("3", isValid, contractId, bpId, bpRoleCde, null, emailSeq);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常:"+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
		
	}
	/**
	 * cms电话有效性保存
	 * @return
	 * @throws Exception
	 */
	public Object actCustomerInfoCMSPhoneEditSave() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue(); 
			String bpId=request("bpId").stringValue();
			String isValid=request("isValid").stringValue();
			String bpRoleCde=request("bpRoleCde").stringValue();
			String phoneTypeCde=request("phoneTypeCde").stringValue();
			String phoneSeq=request("phoneSeq").stringValue();
			CustomerInfoHandler.getInstance().saveCustomerValidDate("1", isValid, contractId, bpId, bpRoleCde, phoneTypeCde, phoneSeq);
			
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常:"+e.getMessage());
			logger.error("保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
		
	}
	
	/**
	 * cms地址有效性保存
	 * @return
	 * @throws Exception
	 */
	public Object actCustomerInfoCMSAddressEditSave() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String bpId=request("bpId").stringValue();
			String isValid=request("isValid").stringValue();
			String bpRoleCde=request("bpRoleCde").stringValue();
			String addressTypeCde=request("addressTypeCde").stringValue();
			String addressSeq=request("addressSeq").stringValue();
			CustomerInfoHandler.getInstance().saveCustomerValidDate("2", isValid, contractId, bpId, bpRoleCde, addressTypeCde, addressSeq);
			
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常:"+e.getMessage());
			logger.error("保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
		
	/**
	 * wcs新增电话页面
	 * @return
	 */
	public Object actCustomerInfoPhoneAdd(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			//读取当事人的姓名
			String roleType = "00003";
			String borName = CustomerInfoHandler.getInstance().getBpName("BD_CMS_CUSTOMER_PHONE_INFO", contractId, roleType);
			CustomerInfoHandler.getInstance().initSelectVal(result,"", "","",borName,"");
			result.put("state", "001");
			
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
		
	/**
	 * wcs新增地址页面
	 * @return
	 */
	public Object actCustomerInfoAddressAdd(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			//读取当事人的姓名
			String roleType = "00003";
			String borName = CustomerInfoHandler.getInstance().getBpName("BD_CMS_CUSTOMER_ADDRESS_INFO", contractId, roleType);
			CustomerInfoHandler.getInstance().initSelectVal(result,"", "","",borName,"");
	
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
		
	/**
	 * wcs新增邮箱地址页面
	 * @return
	 */
	public Object actCustomerInfoEmailAdd(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			//读取当事人的姓名
			String roleType = "00003";

			String borName = CustomerInfoHandler.getInstance().getBpName("BD_CMS_CUSTOMER_ADDRESS_INFO", contractId, roleType);
			CustomerInfoHandler.getInstance().initSelectVal(result,"", "","",borName,"");

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 	删除WCS电话信息及其关联信息
	 * @return
	 */
	public Object actCustomerInfoPhoneDel(){
		Map result = new HashMap();
		try{
			String id = request("id").stringValue();
			String phoneTypeCde = request("phoneTypeCde").stringValue();
			CustomerInfoHandler.getInstance().delCustomerInfo("BD_WCS_CUSTOMER_PHONE_INFO",  id, phoneTypeCde);
			result.put("state", "001");
			
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "删除异常:"+e.getMessage());
			logger.error("删除异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
		
	}
		
	/**
	 * 删除WCS地址信息及其关联信息
	 * @return
	 */
	public Object actCustomerInfoAddressDel(){
		Map result = new HashMap();
		try{
			String id = request("id").stringValue();
			String addressTypeCde = request("addressTypeCde").stringValue();
			CustomerInfoHandler.getInstance().delCustomerInfo("BD_WCS_CUSTOMER_ADDRESS_INFO",  id, addressTypeCde);
			result.put("state", "001");

		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "删除异常:"+e.getMessage());
			logger.error("删除异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
		
	/**
	 * 删除WCS邮箱信息及其关联信息
	 * @return
	 */
	public Object actCustomerInfoEmailDel(){
		Map result = new HashMap();
		try{
			String id = request("id").stringValue();
			String emailTypeCde = request("emailTypeCde").stringValue();
			CustomerInfoHandler.getInstance().delCustomerInfo("BD_WCS_CUSTOMER_EMAIL_INFO",  id, emailTypeCde);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "删除异常:"+e.getMessage());
			logger.error("删除异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();	
	}
	
	/**
	 * 编辑WCS地址信息
	 * @return
	 */
	public Object actCustomerInfoWCSAddressEdit(){
		Map result = new HashMap();
		try{
			String id = request("id").stringValue();
			String contractId = request("contractId").stringValue();
			
			CustomerWCSAddress wcsAddress =CustomerInfoHandler.getInstance().getCustomerWCSAddress(id);
			Map customerValidDate =CustomerInfoHandler.getInstance().getWCSCustomerValidDate("2",id,wcsAddress.getAddressType());
			
			if(customerValidDate!=null&&customerValidDate.get("is_validate")!=null){
				wcsAddress.setValidateInfo(customerValidDate.get("is_validate")+"");
				//读取当事人的姓名
				String roleType = "00003";
				String borName =CustomerInfoHandler.getInstance().getBpName("BD_CMS_CUSTOMER_ADDRESS_INFO", contractId, roleType);
				CustomerInfoHandler.getInstance().initSelectVal(result,wcsAddress.getBpRoleCde(),"",wcsAddress.getValidateInfo(),borName,wcsAddress.getAddressTypeCde());
			}else{
				wcsAddress.setValidateInfo("");
				CustomerInfoHandler.getInstance().initSelectVal(result,wcsAddress.getBpRoleCde(),"","",wcsAddress.getBpName(),wcsAddress.getAddressTypeCde());
			}
			
			result.put("wcsAddress", wcsAddress);

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();	
	}

	/**
	 * 编辑WCS地址信息
	 * @return
	 */
	public Object actCustomerInfoWCSEmailEdit(){
		Map result = new HashMap();
		try{
			String id = request("id").stringValue();
			String contractId = request("contractId").stringValue();
			
			CustomerWCSEmail wcsEmail = 	CustomerInfoHandler.getInstance().getCustomerWCSEmail(id);
			Map customerValidDate =CustomerInfoHandler.getInstance().getWCSCustomerValidDate("3",id,wcsEmail.getEmailTypeCde());
			
			if(customerValidDate!=null&&customerValidDate.get("is_validate")!=null){
				wcsEmail.setValidateInfo(customerValidDate.get("is_validate")+"");
				//读取当事人的姓名
				String roleType = "00003";
				String borName =CustomerInfoHandler.getInstance().getBpName("BD_CMS_CUSTOMER_ADDRESS_INFO", contractId, roleType);
				wcsEmail.setValidateInfo(customerValidDate.get("is_validate")+"");
				
				CustomerInfoHandler.getInstance().initSelectVal(result,wcsEmail.getBpRoleCde(),"",wcsEmail.getValidateInfo(),borName,"");
			}else{
				wcsEmail.setValidateInfo("");
				CustomerInfoHandler.getInstance().initSelectVal(result,wcsEmail.getBpRoleCde(),"","",wcsEmail.getBpName(),"");
			}
			result.put("wcsEmail", wcsEmail);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();	
	}
		
	/**
	 * 编辑WCS电话信息
	 * @return
	 */
	public Object actCustomerInfoWCSPhoneEdit(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String id = request("id").stringValue();
			
			CustomerWCSPhone phone= CustomerInfoHandler.getInstance().getCustomerWCSPhone(id);
			Map customerValidDate =CustomerInfoHandler.getInstance().getWCSCustomerValidDate("1",id,phone.getPhoneTypeCde());
			
			if(customerValidDate!=null&&customerValidDate.get("is_validate")!=null){
				phone.setValidateInfo(customerValidDate.get("is_validate")+"");
				String roleType = "00003";
				//读取当事人的姓名
				String borName = CustomerInfoHandler.getInstance().getBpName("BD_CMS_CUSTOMER_PHONE_INFO", contractId, roleType);
				
				CustomerInfoHandler.getInstance().initSelectVal(result,phone.getBpRoleCde(),phone.getPhoneTypeCde(),phone.getValidateInfo(),borName,"");
				
			}else{
				phone.setValidateInfo("");
				CustomerInfoHandler.getInstance().initSelectVal(result,phone.getBpRoleCde(),phone.getPhoneTypeCde(),"",phone.getBpName(),"");
			}
			result.put("wcsPhone", phone);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		
		return success();	
		
	}
	
	/**
	 * 同步WCS电话信息至CMS
	 * @return
	 */
	public Object actCustomerInfoPhoneSyn(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String id = request("id").stringValue();
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			//查询BD_WCS_CUSTOMER_PHONE_INFO相关信息
			CustomerWCSPhone phone= CustomerInfoHandler.getInstance().getCustomerWCSPhone(id);

			Map r = CustomerInfoHandler.getInstance().sysCustomerWCSPhoneToCMS(contractId,userId,phone);
			if(r!=null&&r.get("state")!=null){
				String state = (String) r.get("state");
				if(state.equals("001")){
					BpInfo bpInfo = (BpInfo) r.get("result");
					CustomerInfoHandler.getInstance().saveCustomerInfoSysStat(bpInfo.getContractNo(),bpInfo.getRequestNo());
					CustomerInfoHandler.getInstance().updateWCSCustomerInfoState("BD_WCS_CUSTOMER_PHONE_INFO",phone.getId(),bpInfo);
					if("1".equals(bpInfo.getResult())){
						result.put("state", "001");
					}else{
						result.put("state", "002");
						result.put("msg", bpInfo.getMessage());
					}
					
				}else{
					result.put("state", "000");
					result.put("msg", r.get("msg"));
				}
			}	
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "同步异常："+e.getMessage());
			logger.error( "同步异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();	
			
		
	}
		
	/**
	 * 同步WCS地址信息至CMS
	 * @return
	 */
	public Object actCustomerInfoAddressSyn(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String id = request("id").stringValue();
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			//查询BD_WCS_CUSTOMER_PHONE_INFO相关信息
			CustomerWCSAddress wcsAddress= CustomerInfoHandler.getInstance().getCustomerWCSAddress(id);
			//调用接口同步至CMS
			Map r = CustomerInfoHandler.getInstance().sysCustomerWCSAddressToCMS(contractId,userId,wcsAddress);
			if(r!=null&&r.get("state")!=null){
				String state = (String) r.get("state");
				if(state.equals("001")){
					BpInfo bpInfo = (BpInfo) r.get("result");
					CustomerInfoHandler.getInstance().saveCustomerInfoSysStat(bpInfo.getContractNo(),bpInfo.getRequestNo());
					CustomerInfoHandler.getInstance().updateWCSCustomerInfoState("BD_WCS_CUSTOMER_ADDRESS_INFO",wcsAddress.getId(),bpInfo);
					if("1".equals(bpInfo.getResult())){
						result.put("state", "001");
					}else{
						result.put("state", "002");
						result.put("msg", bpInfo.getMessage());
					}
				}else{
					result.put("state", "000");
					result.put("msg", r.get("msg"));
				}
			}	
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "同步异常："+e.getMessage());
			logger.error( "同步异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();	
	}

	/**
	 * 同步WCS邮箱信息至CMS
	 * @return
	 */
	public Object actCustomerInfoEmailSyn(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			String id = request("id").stringValue();
			
			//查询BD_WCS_CUSTOMER_PHONE_INFO相关信息
			CustomerWCSEmail wcsEmail=CustomerInfoHandler.getInstance().getCustomerWCSEmail(id);
			//调用接口同步至CMS
			Map r = CustomerInfoHandler.getInstance().sysCustomerWCSEmailToCMS(contractId,userId,wcsEmail);
			if(r!=null&&r.get("state")!=null){
				String state = (String) r.get("state");
				if(state.equals("001")){
					BpInfo bpInfo = (BpInfo) r.get("result");
					CustomerInfoHandler.getInstance().saveCustomerInfoSysStat(bpInfo.getContractNo(),bpInfo.getRequestNo());
					CustomerInfoHandler.getInstance().updateWCSCustomerInfoState("BD_WCS_CUSTOMER_EMAIL_INFO",wcsEmail.getId(),bpInfo);
					if("1".equals(bpInfo.getResult())){
						result.put("state", "001");
					}else{
						result.put("state", "002");
						result.put("msg", bpInfo.getMessage());
					}
				}else{
					result.put("state", "000");
					result.put("msg", r.get("msg"));
				}
			}	
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "同步异常："+e.getMessage());
			logger.error( "同步异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	//保存电话编辑或新增数据
	public Object actCustomerInfoPhoneAddSave() throws Exception{
		Map result = new HashMap();
		try{
		
			String contractId = request("contractId").stringValue();
			
			String role=request("role").stringValue();
			String idStr=request("id").stringValue();
			String name=request("name").stringValue();
			String phoneType=request("phoneType").stringValue();
			String areaNo=request("areaNo").stringValue();
			String telphoneNo=request("telphoneNo").stringValue();
			String otherPhoneNo=request("otherPhoneNo").stringValue();
			String isValid=request("isValid").stringValue();
			String roleDsc=request("roleDsc").stringValue();
			roleDsc = roleDsc.trim();
			
			String phoneTypeDsc=request("phoneTypeDsc").stringValue();
			String countryNo=request("countryNo").stringValue();
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String dateTime=dateformat.format(new Date());
			
			//若idStr为空值则新增，若idStr非空则更新
			if(idStr==null||"".equals(idStr)){
				CustomerInfoHandler.getInstance().customerInfoPhoneAddSave(contractId, name, role, roleDsc, phoneTypeDsc, telphoneNo, phoneType, otherPhoneNo, areaNo, countryNo, userId, dateTime, isValid);
			}else{
				CustomerInfoHandler.getInstance().customerInfoPhoneAddUpdate(contractId, idStr, name, role, roleDsc, phoneTypeDsc, telphoneNo, phoneType, otherPhoneNo, areaNo, countryNo, userId, dateTime, isValid);
			}
	
			result.put("state", "001");
		}catch(Exception e){
		
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		
		}
	
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	//保存地址编辑或新增数据
	public Object actCustomerInfoAddressAddSave() throws Exception{
		Map result = new HashMap();
		try{
		
			String contractId = request("contractId").stringValue();
			
			String role=request("role").stringValue();
			String idStr=request("id").stringValue();
			String name=request("name").stringValue();
			String addressDetail=request("addressDetail").stringValue();
			String addressType=request("addressType").stringValue();
			String stateName=request("stateName").stringValue();
			String cityName=request("cityName").stringValue();
			String cityCde=request("cityCde").stringValue();
			String stateCde=request("stateCde").stringValue();
			String postCode=request("postCode").stringValue();
			String isValid=request("isValid").stringValue();
			String roleDsc=request("roleDsc").stringValue();
			String addressTypeDsc=request("addressTypeDsc").stringValue();;
			postCode = StringUtils.replaceNull(postCode);
			if("00003".equals(role)){
				name =CustomerInfoHandler.getInstance().getCaseBpName(contractId);
			}
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String dateTime=dateformat.format(new Date());

			//若idStr为空值则新增，若idStr非空则更新
			if(idStr==null||"".equals(idStr)){
				CustomerInfoHandler.getInstance().customerInfoAddressAddSave(contractId, name, role, roleDsc, addressType, addressTypeDsc, addressDetail, stateCde, stateName, cityCde, cityName, postCode, userId, dateTime, isValid);
			}else{
				
				CustomerInfoHandler.getInstance().customerInfoAddressAddUpdate(contractId, idStr, name, role, roleDsc, addressType, addressTypeDsc, addressDetail, stateCde, stateName, cityCde, cityName, postCode, userId, dateTime, isValid);
				
			}
	
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * 设置默认地址页面
	 * @return
	 */
	public Object actAddrDefaultSet(){
		Map result = new HashMap();
		
		try{
		
			String contractId = request("contractId").stringValue();
			
			//读取当事人的信息
			String roletype = "00003";

			SQL sqlSMS = SQL.begin().sql("select * from BD_CMS_CUSTOMER_ADDRESS_INFO bccai where bccai.CONTRACT_ID='"+contractId+"' and bccai.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"'").end();
			List addressList = JdbcTemplateEx.getInstance().find(sqlSMS);
			String borName="";
			if(addressList==null||addressList.size()==0){
				borName=" ";
			}else{
			Map map=(Map) addressList.get(0);
			borName=map.get("BUSINESS_PARTNER_NAME")+"";
			}

			//读取当事人WCS中维护的信息
			SQL sqlWCS = SQL.begin().sql("select * from BD_WCS_CUSTOMER_ADDRESS_INFO bwcai where bwcai.CONTRACT_ID='"+contractId+"' and bwcai.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' ").end();
			List addressWcs= JdbcTemplateEx.getInstance().find(sqlWCS);
			result.put("addressList", addressList);
			result.put("borName", borName);
			result.put("addressWcs", addressWcs);
			result.put("contractId", contractId);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	//设置默认邮寄地址
	public Object actSMSDefaultSet(){

		Map result = new HashMap();
		
		try{
			String contractId = request("contractId").stringValue();
			
			//读取当事人的信息
			String roletype = "00003";
			String phonetype = "00003";
			SQL sqlSMS = SQL.begin().sql("select * from BD_CMS_CUSTOMER_PHONE_INFO bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' and bccpi.PHONE_TYPE_CDE='"+phonetype+"' ").end();
			List mobileList = JdbcTemplateEx.getInstance().find(sqlSMS);
			String borName="";
			if(mobileList==null||mobileList.size()==0){
				borName=" ";
			}else{
			Map map=(Map) mobileList.get(0);
			borName=map.get("BUSINESS_PARTNER_NAME")+"";
			}

			
			//读取当事人WCS中维护的信息
			SQL sqlWCS = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.CONTRACT_ID='"+contractId+"' and bwcpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' and bwcpi.PHONE_TYPE_CDE='"+phonetype+"' ").end();
			List mobileWcs= JdbcTemplateEx.getInstance().find(sqlWCS);
			result.put("mobileList", mobileList);
			result.put("borName", borName);
			result.put("mobileWcs", mobileWcs);
			result.put("contractId", contractId);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	
	//设置保存默认邮寄地址
		
	public Object actSMSDefaultSetSave(){
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String phoneNo = request("phoneNo").stringValue();
			//读取当事人的信息
			String roletype = "00003";
			String phonetype = "00003";
						
			//导入默认手机号码1.先判断是否已经存在默认手机号码，若存在则更新，若不存在则插入新数据
			SQL defaultSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
					+"' and bccpi.PHONE_TYPE_CDE='"+phonetype+"' and bccpi.IS_SMS_DEFAULT='Y' ").end();
			List mobileDefaultList = JdbcTemplateEx.getInstance().find(defaultSql);
			if(mobileDefaultList!=null&&mobileDefaultList.size()>0){
				//更新
				String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE bccpi set " +
				"bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"',bccpi.CONTRACT_ID='"+contractId+"',bccpi.PHONE_TYPE_CDE='"+phonetype +"',bccpi.DEFAUTL_PHONE_NO='"+phoneNo +
				"' where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
					+"' and bccpi.PHONE_TYPE_CDE='"+phonetype+"' and bccpi.IS_SMS_DEFAULT='Y' " ;

				JdbcTemplateEx.getInstance().execute(sqlStr3);
			}else{
				//导入新数据
				//存储WCS邮箱信息有效性
				String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE " +
				"(BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,PHONE_TYPE_CDE,IS_SMS_DEFAULT,DEFAUTL_PHONE_NO) " +
				"values ('"+roletype+"','"+contractId+"','"+phonetype+"','Y','"+phoneNo+"') ";

				JdbcTemplateEx.getInstance().execute(sqlStr1);
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	//设置保存默认邮寄地址
	public Object actMailingDefaultSetSave() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String addressdefault=request("addressdefault").stringValue();;
			//读取当事人的信息
			String roletype = "00003";
			String addressType = "00001";
			//导入默认邮寄地址1.先判断是否已经存在默认邮寄地址，若存在则更新，若不存在则插入新数据
			SQL defaultSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
					+"' and bccpi.ADDRESS_TYPE_CDE='"+addressType+"' and bccpi.IS_MAILING_DEFAULT='Y' ").end();
			List addressDefaultList = JdbcTemplateEx.getInstance().find(defaultSql);
			if(addressDefaultList!=null&&addressDefaultList.size()>0){
				//更新
				String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE bccpi set " +
				"bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"',bccpi.CONTRACT_ID='"+contractId+"',bccpi.ADDRESS_TYPE_CDE='"+addressType +"',bccpi.DEFAUTL_ADDRESS_DETAIL='"+addressdefault +
				"' where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
					+"' and bccpi.ADDRESS_TYPE_CDE='"+addressType+"' and bccpi.IS_MAILING_DEFAULT='Y' " ;

				JdbcTemplateEx.getInstance().execute(sqlStr3);
			}else{
				//导入新数据
				//存储WCS邮箱信息有效性
				String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE " +
				"(BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,ADDRESS_TYPE_CDE,IS_MAILING_DEFAULT,DEFAUTL_ADDRESS_DETAIL) " +
				"values ('"+roletype+"','"+contractId+"','"+addressType+"','Y','"+addressdefault+"') ";

				JdbcTemplateEx.getInstance().execute(sqlStr1);
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	//保存邮箱编辑或新增数据
	public Object actCustomerInfoEmailAddSave() throws Exception{
		Map result = new HashMap();
		try{
			String contractId = request("contractId").stringValue();
			String role=request("role").stringValue();;
			String idStr=request("id").stringValue();;
			String name=request("name").stringValue();;
			String emailDetail=request("emailDetail").stringValue();;
			
			String isValid=request("isValid").stringValue();;
			String roleDsc=request("roleDsc").stringValue();;
			String emailTypeCde="00001";
			if("00003".equals(role)){
				name =CustomerInfoHandler.getInstance().getCaseBpName(contractId);
			}
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String dateTime=dateformat.format(new Date());
			
			//若idStr为空值则新增，若idStr非空则更新
			if(idStr==null||"".equals(idStr)){
				CustomerInfoHandler.getInstance().customerInfoEmailAddSave(contractId, name, role, roleDsc, emailDetail, emailTypeCde, userId, dateTime, isValid);
			
			}else{
				CustomerInfoHandler.getInstance().customerInfoEmailAddUpdate(contractId, idStr, name, role, roleDsc, emailTypeCde, emailDetail, userId, dateTime, isValid);
				
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	
	public Object actLoadProvince() throws Exception{
		Map result = new HashMap();
		try{
			List json=CustomerInfoHandler.getInstance().initSelectStateVal();

			result.put("provinceList", json);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	public Object actLoadCity() throws Exception{
		Map result = new HashMap();
		try{
		
			String stateCde = request("stateCde").stringValue();
		
			if(!StringUtils.isNullOrEmpty(stateCde)){
			   List json=CustomerInfoHandler.getInstance().initSelectCityVal(stateCde);
			   result.put("cityList", json);
			   result.put("state", "001");
			}else{
				result.put("msg", "mustProvince");
				   
				result.put("state", "000");
			}
			
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "保存异常："+e.getMessage());
			logger.error( "保存异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
}
