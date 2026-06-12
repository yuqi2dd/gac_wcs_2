package net.atos.wcs.app.customerInfo.service;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.address.CustomerCMSAddress;
import net.atos.wcs.entity.address.CustomerWCSAddress;
import net.atos.wcs.entity.defautlMailingAddress.DefaultMailingAddress;
import net.atos.wcs.entity.defautlSMS.DefaultSMS;
import net.atos.wcs.entity.email.CustomerCMSEmail;
import net.atos.wcs.entity.email.CustomerWCSEmail;
import net.atos.wcs.entity.phone.CustomerCMSPhone;
import net.atos.wcs.entity.phone.CustomerWCSPhone;
import net.atos.wcs.webservice.callBpAlterWebService.BpInfo;
import net.atos.wcs.webservice.callBpAlterWebService.CallBpAlterWebService;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.SchedulerService;
import workbench.utils.StringUtils;

@SuppressWarnings({"rawtypes","unchecked"})
public class CustomerInfoHandler extends EntityDao {
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static CustomerInfoHandler _inst = null;
	private static Object _obj = new Object();
	
	public static CustomerInfoHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new CustomerInfoHandler();
			}
		}
		return _inst;
	}

	/**
	 * 获取与合同相关的电话信息
	 * @param contractId
	 * @return
	 */
	public List<CustomerCMSPhone> getCustomerCMSPhoneList(String contractId){
		List<CustomerCMSPhone> phoneList=new ArrayList<CustomerCMSPhone>();
		if(contractId!=null&&!"".equals(contractId)){
			SQL sqlStr1 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_PHONE_INFO bccp where bccp.contract_id='"+contractId+"'").end();
			List listStr1 = JdbcTemplateEx.getInstance().find(sqlStr1);
			if(listStr1!=null&&listStr1.size()>0){
				
				for(int i=0;i<listStr1.size();i++){
					Map map=(Map) listStr1.get(i);
					CustomerCMSPhone phone=new CustomerCMSPhone();
					phone.setContractId(map.get("contract_id")+"");
					phone.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
					phone.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
					phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
					phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
					phone.setPhoneType(map.get("PHONE_TYPE")+"");
					phone.setPhoneNo(map.get("PHONE_NBR")+"");
					phone.setMsgSource(map.get("MSG_SOURCE")+"");
					phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
					phone.setPhoneSeq(map.get("PHONE_SEQ")+"");

					Map m=getCMSCustomerValidDate("1",contractId,phone.getBpId(),phone.getBpRoleCde(),phone.getPhoneTypeCde(),phone.getPhoneSeq() );
					
					if(m!=null&&m.get("is_validate")!=null){
						 phone.setValidateInfo(m.get("is_validate")+"");
					}else{
						phone.setValidateInfo("");
					}
					phoneList.add(phone);
				}
			}
		}
		return phoneList;
	}
	/**
	 * 获取用户联系电话信息
	 * @param contractId
	 * @param bpId
	 * @param bpRoleCde
	 * @param phoneTypeCde
	 * @param phoneSeq
	 * @return
	 */
	public CustomerCMSPhone getCustomerCMSPhone(String contractId,String bpId,String bpRoleCde,String phoneTypeCde,String phoneSeq){
		CustomerCMSPhone phone=new CustomerCMSPhone();
		
		SQL sqlStr1 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_PHONE_INFO bccp where bccp.contract_id='"
				+contractId+"' and bccp.business_partner_id='"
				+bpId+"' and bccp.business_partner_role_cde='"+bpRoleCde
				+"' and bccp.phone_type_cde='"+phoneTypeCde+"' and bccp.phone_seq='"+phoneSeq+"'").end();
		List listStr1 = JdbcTemplateEx.getInstance().find(sqlStr1);
		if(listStr1!=null&&listStr1.size()>0){
			Map map=(Map) listStr1.get(0);
			phone.setContractId(map.get("contract_id")+"");
			phone.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
			phone.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			phone.setPhoneType(map.get("PHONE_TYPE")+"");
			phone.setPhoneNo(map.get("PHONE_NBR")+"");
			phone.setMsgSource(map.get("MSG_SOURCE")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setPhoneSeq(map.get("PHONE_SEQ")+"");
		}
		return phone;
	}
	/**
	 * 获取合同相关地址信息
	 * @param contractId
	 * @return
	 */
	public List<CustomerCMSAddress> getCustomerCMSAddressList(String contractId){
		List<CustomerCMSAddress> addressList=new ArrayList<CustomerCMSAddress>();
		if(contractId!=null&&!"".equals(contractId)){
			SQL sqlStr2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_ADDRESS_INFO bcca where bcca.contract_id='"+contractId+"'").end();
			List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
			if(listStr2!=null&&listStr2.size()>0){
				for(int i=0;i<listStr2.size();i++){
				Map map=(Map) listStr2.get(i);
				CustomerCMSAddress address=new CustomerCMSAddress();
				address.setContractId(map.get("contract_id")+"");
				address.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
				address.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
				address.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
				address.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
				address.setAddressType(map.get("ADDRESS_TYPE")+"");
				address.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
				address.setMsgSource(map.get("MSG_SOURCE")+"");
				address.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
				address.setAddressSeq(map.get("ADDRESS_SEQ")+"");
				
				Map m=getCMSCustomerValidDate("2",contractId,address.getBpId(),address.getBpRoleCde(),address.getAddressTypeCde() ,address.getAddressSeq());
				
				if(m!=null&&m.get("is_validate")!=null){
					address.setValidateInfo(m.get("is_validate")+"");
				}else{
					address.setValidateInfo("");
				}
				addressList.add(address);
				}
			}
		}
		return addressList;
	}
	/**
	 * 地址详情
	 * @param contractId
	 * @param bpId
	 * @param bpRoleCde
	 * @param addressTypeCde
	 * @param addressSeq
	 * @return
	 */
	public CustomerCMSAddress getCustomerCMSAddress(String contractId,String bpId,String bpRoleCde,String addressTypeCde,String addressSeq){
		CustomerCMSAddress address=new CustomerCMSAddress();
		SQL sqlStr1 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_ADDRESS_INFO bccp where bccp.contract_id='"
				+contractId+"' and bccp.business_partner_id='"
				+bpId+"' and bccp.business_partner_role_cde='"+bpRoleCde
				+"' and bccp.address_type_cde='"+addressTypeCde+"' and bccp.address_seq='"+addressSeq+"'").end();
		List listStr1 = JdbcTemplateEx.getInstance().find(sqlStr1);
		if(listStr1!=null&&listStr1.size()>0){
			Map map=(Map) listStr1.get(0);
			address.setContractId(map.get("CONTRACT_ID")+"");
			address.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
			address.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			address.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			address.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			address.setAddressType(map.get("ADDRESS_TYPE")+"");
			address.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
			address.setPostCode(map.get("POST_CDE")+"");
			address.setMsgSource(map.get("MSG_SOURCE")+"");
			address.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
			address.setCityCde(map.get("CITY_CDE")+"");
			address.setCityDsc(map.get("CITY_DSC")+"");
			address.setStateCde(map.get("STATE_CDE")+"");
			address.setStateDsc(map.get("STATE_DSC")+"");
			address.setAddressSeq(map.get("ADDRESS_SEQ")+"");
		}
		return address;
	}
	
	/**
	 * 获取合同相关邮件信息
	 * @param contractId
	 * @return
	 */
	public List<CustomerCMSEmail> getCustomerCMSEmailList(String contractId){
		List<CustomerCMSEmail> emailList=new ArrayList<CustomerCMSEmail>();
		if(contractId!=null&&!"".equals(contractId)){
			SQL sqlStr3 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_EMAIL_INFO bcce where bcce.contract_id='"+contractId+"'").end();
			List listStr3 = JdbcTemplateEx.getInstance().find(sqlStr3);
			if(listStr3!=null&&listStr3.size()>0){
				for(int i=0;i<listStr3.size();i++){
					Map map=(Map) listStr3.get(i);
					CustomerCMSEmail email=new CustomerCMSEmail();
					email.setContractId(map.get("contract_id")+"");
					email.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
					email.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
					email.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
					email.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
					email.setEmailAddress(map.get("EMAIL_ADDRESS")+"");
					email.setMsgSource(map.get("MSG_SOURCE")+"");
					email.setEmailSeq(map.get("EMAIL_SEQ")+"");

					Map m=getCMSCustomerValidDate("3",contractId,email.getBpId(),email.getBpRoleCde(),null ,email.getEmailSeq());
					if(m!=null&&m.get("is_validate")!=null){
						email.setValidateInfo(m.get("is_validate")+"");
					}else{
						email.setValidateInfo("");
					}
					emailList.add(email);
				}
			}
		}
		return emailList;
	}
	public CustomerCMSEmail getCustomerCMSEmail(String contractId,String bpId,String bpRoleCde, String emailSeq){
		CustomerCMSEmail email=new CustomerCMSEmail();
		SQL sqlStr1 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_EMAIL_INFO bccp where bccp.contract_id='"
				+contractId+"' and bccp.business_partner_id='"
				+bpId+"' and bccp.business_partner_role_cde='"+bpRoleCde
			     +"' and bccp.email_seq='"+emailSeq+"'").end();
		List listStr1 = JdbcTemplateEx.getInstance().find(sqlStr1);
		
		if(listStr1!=null&&listStr1.size()>0){
			Map map=(Map) listStr1.get(0);
			email.setContractId(map.get("contract_id")+"");
			email.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
			email.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			email.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			email.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			email.setEmailAddress(map.get("EMAIL_ADDRESS")+"");
			email.setMsgSource(map.get("MSG_SOURCE")+"");
			email.setEmailSeq(map.get("EMAIL_SEQ")+"");
		}

		return email;
	}
	/**
	 * 获取WCS与合同相关电话信息
	 * @param contractId
	 * @return
	 */
	public List<CustomerWCSPhone> getCustomerWCSPhoneList(String contractId){
		List<CustomerWCSPhone> wcsPhoneList=new ArrayList<CustomerWCSPhone>();
		if(contractId!=null&&!"".equals(contractId)){
			SQL sqlStr4 = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.contract_id='"+contractId+"'").end();
			List listStr4 = JdbcTemplateEx.getInstance().find(sqlStr4);
			if(listStr4!=null&&listStr4.size()>0){
				for(int i=0;i<listStr4.size();i++){
				Map map=(Map) listStr4.get(i);
				CustomerWCSPhone phone=new CustomerWCSPhone();
				phone.setId(map.get("id")+"");
				phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
				phone.setContractId(map.get("contract_id")+"");
				phone.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
				phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
				phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
				phone.setPhoneType(map.get("PHONE_TYPE")+"");
				phone.setPhoneNo(map.get("PHONE_NBR")+"");
				if("".equals(map.get("STATUS")+"")||map.get("STATUS")==null){
					phone.setStatus("0");
				}else{
					phone.setStatus(map.get("STATUS")+"");
				}
				
				phone.setMsgSource("WCS");
				SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+phone.getId()
						+"' and bccpv.PHONE_TYPE_CDE='"+phone.getPhoneTypeCde()+"'").end();
				List list2 = JdbcTemplateEx.getInstance().find(sql2);
				if(list2!=null&&list2.size()>0){
					for(int j=0;j<list2.size();j++){
						Map map2=(Map) list2.get(j);
						if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
							phone.setValidateInfo("");
						}else{
							phone.setValidateInfo(map2.get("is_validate")+"");
						}
					}
				}else{
					phone.setValidateInfo("");
				}
				wcsPhoneList.add(phone);
				}
			}
		}
		return wcsPhoneList;
	}
	
	/**
	 * 获取WCS与合同相关地址信息
	 * @param contractId
	 * @return
	 */
	public List<CustomerWCSAddress> getCustomerWCSAddressList(String contractId){
		 List<CustomerWCSAddress>  wcsAddressList=new ArrayList<CustomerWCSAddress>();
		 if(contractId!=null&&!"".equals(contractId)){
			 SQL sqlStr5 = SQL.begin().sql("select * from BD_WCS_CUSTOMER_ADDRESS_INFO bwcpi where bwcpi.contract_id='"+contractId+"'").end();
				List listStr5 = JdbcTemplateEx.getInstance().find(sqlStr5);
				if(listStr5!=null&&listStr5.size()>0){
					for(int i=0;i<listStr5.size();i++){
					Map map=(Map) listStr5.get(i);
					CustomerWCSAddress wcsAddress=new CustomerWCSAddress();
					wcsAddress.setId(map.get("id")+"");
					wcsAddress.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
					wcsAddress.setContractId(map.get("contract_id")+"");
					wcsAddress.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
					wcsAddress.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
					wcsAddress.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
					wcsAddress.setCityCde(map.get("CITY_CDE")+"");
					wcsAddress.setCityDsc(map.get("CITY_DSC")+"");
					wcsAddress.setStateCde(map.get("STATE_CDE")+"");
					wcsAddress.setStateDsc(map.get("STATE_DSC")+"");
					wcsAddress.setAddressType(map.get("ADDRESS_TYPE")+"");
					wcsAddress.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
					if("".equals(map.get("STATUS")+"")||map.get("STATUS")==null){
						wcsAddress.setStatus("0");
					}else{
						wcsAddress.setStatus(map.get("STATUS")+"");
					}
					wcsAddress.setMsgSource("WCS");
					SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsAddress.getId()
							+"' and bccpv.ADDRESS_TYPE_CDE='"+wcsAddress.getAddressTypeCde()+"'").end();
					List list2 = JdbcTemplateEx.getInstance().find(sql2);
					if(list2!=null&&list2.size()>0){
						for(int j=0;j<list2.size();j++){
							Map map2=(Map) list2.get(j);
							if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
								wcsAddress.setValidateInfo("");
							}else{
								wcsAddress.setValidateInfo(map2.get("is_validate")+"");
							}
						}
					}else{
						wcsAddress.setValidateInfo("");
					}
					wcsAddressList.add(wcsAddress);
					}
				}
		 }
		 return wcsAddressList;
	}
	/**
	 * 获取WCS与合同相关邮寄地址信息
	 * @param contractId
	 * @return
	 */
	public List<CustomerWCSEmail> getCustomerWCSEmailList(String contractId){
		List<CustomerWCSEmail> wcsEmailList=new ArrayList<CustomerWCSEmail>();
		if(contractId!=null&&!"".equals(contractId)){
			SQL sqlStr6 = SQL.begin().sql("select * from BD_WCS_CUSTOMER_EMAIL_INFO bwcpi where bwcpi.contract_id='"+contractId+"'").end();
			List listStr6 = JdbcTemplateEx.getInstance().find(sqlStr6);
			if(listStr6!=null&&listStr6.size()>0){
				for(int i=0;i<listStr6.size();i++){
				Map map=(Map) listStr6.get(i);
				CustomerWCSEmail wcsEmail=new CustomerWCSEmail();
				wcsEmail.setId(map.get("id")+"");
				wcsEmail.setEmailTypeCde(map.get("EMAIL_TYPE_CDE")+"");
				wcsEmail.setContractId(map.get("contract_id")+"");
				wcsEmail.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
				wcsEmail.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
				wcsEmail.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
				wcsEmail.setEmailDetail(map.get("EMAIL_DETAIL")+"");
				if("".equals(map.get("STATUS")+"")||map.get("STATUS")==null){
					wcsEmail.setStatus("0");
				}else{
					wcsEmail.setStatus(map.get("STATUS")+"");
				}
				wcsEmail.setMsgSource("WCS");
				SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsEmail.getId()
						+"' and bccpv.EMAIL_TYPE_CDE='"+wcsEmail.getEmailTypeCde()+"'").end();
				List list2 = JdbcTemplateEx.getInstance().find(sql2);
				if(list2!=null&&list2.size()>0){
					for(int j=0;j<list2.size();j++){
						Map map2=(Map) list2.get(j);
						if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
							wcsEmail.setValidateInfo("");
						}else{
							wcsEmail.setValidateInfo(map2.get("is_validate")+"");
						}
					}
				}else{
					wcsEmail.setValidateInfo("");
				}
				wcsEmailList.add(wcsEmail);
				}
			}
		}
		return wcsEmailList;
	}
	
	/**
	 * 获取与合同相关默认短信号码信息
	 * @param contractId
	 * @return
	 */
	public DefaultSMS getDefaultSMS(String contractId){
		DefaultSMS defaultSMS=new DefaultSMS();
		if(contractId!=null&&!"".equals(contractId)){
			SQL defaultSMSSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+
					"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='00003' and bccpi.PHONE_TYPE_CDE='00003'  and bccpi.IS_SMS_DEFAULT='Y' ").end();
			List mobileDefaultList = JdbcTemplateEx.getInstance().find(defaultSMSSql);
			//读取当事人的姓名
			String roletype = "00003";
			String borName = getBpName( "BD_CMS_CUSTOMER_PHONE_INFO",contractId, roletype);;
			if(borName ==null ){
				borName = "";
			}
			defaultSMS.setContractId(contractId);
			defaultSMS.setBpName(borName);
			defaultSMS.setBpRoleCde("00003");
			defaultSMS.setBpRole("borrower");
			defaultSMS.setDefaultTypeCde("00003");
			if(mobileDefaultList!=null&&mobileDefaultList.size()>0){
				for(int i=0;i<mobileDefaultList.size();i++){
					Map map=(Map) mobileDefaultList.get(i);
					defaultSMS.setIsDefault(map.get("IS_SMS_DEFAULT")+"");
					defaultSMS.setDefaultPhoneNo(map.get("DEFAUTL_PHONE_NO")+"");
				}
			}else{
				defaultSMS.setDefaultPhoneNo("");
				defaultSMS.setIsDefault("");
			}
		}
		return defaultSMS;
	}
	/**
	 * 获取与合同相关默认短信号码信息
	 * @param contractId
	 * @return
	 */
	public DefaultMailingAddress getDefaultMailingAddress(String contractId){
		DefaultMailingAddress defaultMailingAddress=new DefaultMailingAddress();
		if(contractId!=null&&!"".equals(contractId)){
			SQL defaultAddressSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+
					"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='00003' and bccpi.ADDRESS_TYPE_CDE='00001'  and bccpi.IS_MAILING_DEFAULT='Y' ").end();
			List addressDefaultList = JdbcTemplateEx.getInstance().find(defaultAddressSql);
			//读取当事人的姓名
			String roletype = "00003";
			String borName = getBpName( "BD_CMS_CUSTOMER_PHONE_INFO",contractId, roletype);;
			if(borName ==null ){
				borName = "";
			}
			defaultMailingAddress.setContractId(contractId);
			defaultMailingAddress.setBpName(borName);
			defaultMailingAddress.setBpRoleCde("00003");
			defaultMailingAddress.setBpRole("borrower");
			defaultMailingAddress.setDefaultTypeCde("00003");
			if(addressDefaultList!=null&&addressDefaultList.size()>0){
				for(int i=0;i<addressDefaultList.size();i++){
					Map map=(Map) addressDefaultList.get(i);
					defaultMailingAddress.setIsMailingDefault(map.get("IS_MAILING_DEFAULT")+"");
					defaultMailingAddress.setDefaultAddressDetail(map.get("DEFAUTL_ADDRESS_DETAIL")+"");
				}
			}else{
				defaultMailingAddress.setIsMailingDefault("");
				defaultMailingAddress.setDefaultAddressDetail("");
			}
		}
		return defaultMailingAddress;
	}

	public Map getWCSCustomerValidDate(String type,String id,String typeCode){
		Map m = null;
		if(type!=null&&!"".equals(type)){
			SqlBuilder sql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+id+"' ");
					
			if(type.equals("1")){
				sql.sql(" and bccpv.PHONE_TYPE_CDE='"+typeCode+"'");
			}else if(type.equals("2")){
				sql.sql("and bccpv.ADDRESS_TYPE_CDE='"+typeCode+"'");
			}else if(type.equals("3")){
				sql.sql(" and bccpv.EMAIL_TYPE_CDE = '"+typeCode+"'");
			}
					 
			List list2 = JdbcTemplateEx.getInstance().find(sql.end());
			if(list2!=null&&list2.size()>0){
				m =(Map) list2.get(0);
			}
			
		}
		return m;
	}
	/**
	 * 获取cms记录有效相关信息
	 * @param type  1：电话   2：地址    3：邮箱
	 * @param contractId
	 * @param bpId
	 * @param bpRoleCde
	 * @param typeCde
	 * @param seq
	 * @return
	 */
	public Map getCMSCustomerValidDate(String type,String contractId,String bpId,String bpRoleCde,String typeCde,String seq){
		Map m = null;
		if(type!=null&&!"".equals(type)){
			SqlBuilder sql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
					+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
					+"'");
		
			if(type.equals("1")){//电话
				sql.sql(" and bccpv.phone_type_cde='"+typeCde+"' and bccpv.phone_seq='"+seq+"'");
			}else if(type.equals("2")){//地址
				sql.sql(" and bccpv.address_type_cde='"+typeCde+"' and bccpv.address_seq='"+seq+"'");
			}else if(type.equals("3")){//邮箱
				sql.sql("  and bccpv.email_seq='"+seq+"'");
			}else{
				return m;
			}
			List listStr2 = JdbcTemplateEx.getInstance().find(sql.end());
		
			if(listStr2!=null&&listStr2.size()>0){
				m=(Map) listStr2.get(0);
			} 
		}
		return m;
	}
	/**
	 * 保存cms记录有效相关信息
	 * @param type  1：电话   2：地址    3：邮箱
	 * @param contractId
	 * @param bpId
	 * @param bpRoleCde
	 * @param typeCde
	 * @param seq
	 * @return
	 */
	public void saveCustomerValidDate(String type,String isValid,String contractId,String bpId,String bpRoleCde,String typeCde,String seq){
		if(type!=null&&!"".equals(type)){
			Map customerValidDate =CustomerInfoHandler.getInstance().getCMSCustomerValidDate(type,contractId, bpId, bpRoleCde,typeCde, seq);
			if(customerValidDate!=null){
				String sql1 = "update  BD_CMS_CUSTOMER_VALIDATE bccpv set  IS_VALIDATE ='"+isValid+"' where bccpv.contract_id='"
							+contractId+"' and bccpv.business_partner_id='"+bpId+"'  and bccpv.business_partner_role_cde='"+bpRoleCde+"' ";

				if(type.equals("1")){
					sql1 =sql1+" and bccpv.phone_seq='"+seq +"' and bccpv.phone_type_cde='"+typeCde+"'";
				}else if(type.equals("2")){
					sql1= sql1+"and bccpv.address_seq='"+seq +"' and bccpv.address_type_cde='"+typeCde+"'";
				}else if(type.equals("3")){
					sql1 = sql1 +" and bccpv.email_seq='"+seq +"'";
				}else{
					return;
				}
				JdbcTemplateEx.getInstance().execute(sql1);
			}else{
				String value1 ="";
				String value2 ="";
				if(type.equals("1")){
					value1 = "(CONTRACT_ID,BUSINESS_PARTNER_ID,BUSINESS_PARTNER_ROLE_CDE,phone_type_cde,IS_VALIDATE,PHONE_SEQ) ";
					value2 = "('"+contractId+"','"+bpId+"','"+bpRoleCde+"','"+typeCde+"','"+isValid+"','"+seq+"') ";
				}else if(type.equals("2")){
					value1 = "(CONTRACT_ID,BUSINESS_PARTNER_ID,BUSINESS_PARTNER_ROLE_CDE,address_type_cde,IS_VALIDATE,address_SEQ )";
					value2 = "('"+contractId+"','"+bpId+"','"+bpRoleCde+"','"+typeCde+"','"+isValid+"','"+seq+"') ";
				}else if(type.equals("3")){
					value1 = "(CONTRACT_ID,BUSINESS_PARTNER_ID,BUSINESS_PARTNER_ROLE_CDE,IS_VALIDATE,email_SEQ) ";
					value2 = " ('"+contractId+"','"+bpId+"','"+bpRoleCde+"','"+isValid+"','"+seq+"') ";
				}else{
					return ;
				}
				String sql2 = "insert into  BD_CMS_CUSTOMER_VALIDATE  "+value1+" values "+value2;
				JdbcTemplateEx.getInstance().execute(sql2);
			}
		}
	
	}

	/**
	 * 删除wcs联系信息
	 * @param infoTable
	 * @param validTable
	 * @param id
	 * @param typeCode
	 */
	public void delCustomerInfo(final String infoTable ,final String id,final String typeCode){
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				 String sql1="delete from "+infoTable+" t where t.id='"+id+"'";
				//删除其有效性关联信息
				 String sql2="delete from BD_CMS_CUSTOMER_VALIDATE t where t.id='"+id+"'";
				if(infoTable.equalsIgnoreCase("BD_WCS_CUSTOMER_PHONE_INFO")){
					sql2=sql2+" and t.PHONE_TYPE_CDE='"+typeCode+"'";
				}else if(infoTable.equalsIgnoreCase("BD_WCS_CUSTOMER_ADDRESS_INFO")){
					sql2 =sql2 +" and t.ADDRESS_TYPE_CDE='"+typeCode+"'";
				}else if(infoTable.equalsIgnoreCase("BD_WCS_CUSTOMER_EMAIL_INFO")){
					sql2 = sql2+" and t.EMAIL_TYPE_CDE='"+typeCode+"'";
				}else{
					return null;
				}
				JdbcTemplateEx.getInstance().execute(sql2);	
				JdbcTemplateEx.getInstance().execute(sql1);
				return null;
			}

		});
		
	}

	/**
	 * 根据id获取CustomerWCSEmail
	 * @param id
	 * @return CustomerWCSEmail
	 */
	public CustomerWCSEmail getCustomerWCSEmail( String id){
		CustomerWCSEmail wcsEmail=new CustomerWCSEmail();
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_EMAIL_INFO bwcpi where bwcpi.id='"+id+"'").end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		//读取当事人的姓名
		if(listStr!=null&&listStr.size()>0){
			Map map=(Map) listStr.get(0);
			wcsEmail.setId(map.get("id")+"");
			wcsEmail.setEmailTypeCde(map.get("EMAIL_TYPE_CDE")+"");
			wcsEmail.setContractId(map.get("contract_id")+"");
			wcsEmail.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			wcsEmail.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			wcsEmail.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			wcsEmail.setEmailDetail(map.get("EMAIL_DETAIL")+"");
			wcsEmail.setMsgSource("WCS");
		} 
		return wcsEmail;
	}
	/**
	 * 根据id获取CustomerWCSAddress
	 * @param id
	 * @return CustomerWCSAddress
	 */
	public CustomerWCSAddress getCustomerWCSAddress(String id){
		CustomerWCSAddress wcsAddress=new CustomerWCSAddress();
		if(id!=null&&!"".equals(id)){
		
			SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_ADDRESS_INFO bwcpi where bwcpi.id='"+id+"'").end();
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			if(listStr!=null&&listStr.size()>0){
				Map map=(Map) listStr.get(0);
				wcsAddress.setId(map.get("id")+"");
				wcsAddress.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
				wcsAddress.setContractId(map.get("contract_id")+"");
				wcsAddress.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
				wcsAddress.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
				wcsAddress.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
				wcsAddress.setAddressType(map.get("ADDRESS_TYPE")+"");
				wcsAddress.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
				wcsAddress.setCityCde(map.get("CITY_CDE")+"");
				wcsAddress.setStateCde(map.get("STATE_CDE")+"");
				wcsAddress.setCityDsc(map.get("STATE_DSC")+"");
				wcsAddress.setStateDsc(map.get("CITY_DSC")+"");
				wcsAddress.setPostCode(map.get("POST_CDE")+"");
				wcsAddress.setMsgSource("WCS");
				
			}
		}
		return wcsAddress;
	}
	
	/**
	 * 根据id获取CustomerWCSPhone
	 * @param id
	 * @return CustomerWCSPhone
	 */
	public CustomerWCSPhone getCustomerWCSPhone(String id){
		CustomerWCSPhone phone=new CustomerWCSPhone();
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.id='"+id+"'").end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		if(listStr!=null&&listStr.size()>0){
			Map map=(Map) listStr.get(0);
			phone.setId(map.get("id")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setContractId(map.get("contract_id")+"");
			phone.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setPhoneType(map.get("PHONE_TYPE")+"");
			phone.setCountryCode((String)map.get("COUNTRY_CODE"));
			phone.setAreaCode((String)map.get("AREA_CODE"));
			phone.setOtherPhoneNbr((String)map.get("OTHER_PHONE_NBR"));
			phone.setPhoneNo(map.get("PHONE_NBR")+"");
			phone.setMsgSource("WCS");
		}
		
		return phone;
	}
	
	
	public void initSelectVal(Map m,String role ,String phoneType,String isValid,String borName,String addressType){
		if(m==null){
			m = new HashMap();
		}
		List roleMapList=new ArrayList();		
		//PBOC 贷款人角色录入
		Map roleMap = new HashMap();
		roleMap.put("id", "00003");
		roleMap.put("value","Borrower"+" "+borName);
			
		if("00003".equals(role)){
			roleMap.put("selected","selected");
		}else{
		roleMap.put("selected","");
		}
		roleMapList.add(roleMap);
		Map roleMap1 = new HashMap();
		roleMap1.put("id", "00004");
		roleMap1.put("value","Co.Borrower");
		if("00004".equals(role)){
			roleMap1.put("selected","selected");
		}else{
			roleMap1.put("selected","");
		}
		roleMapList.add(roleMap1);
		Map roleMap2 = new HashMap();
		roleMap2.put("id", "00005");
		roleMap2.put("value","Guarantor");
		if("00005".equals(role)){
			roleMap2.put("selected","selected");
		}else{
			roleMap2.put("selected","");
		}
		roleMapList.add(roleMap2);
		
		Map roleMap3 = new HashMap();
		roleMap3.put("id", "00000");
		roleMap3.put("value","others");
		if("00000".equals(role)){
			roleMap3.put("selected","selected");
		}else{
			roleMap3.put("selected","");
		}
		roleMapList.add(roleMap3);
		m.put("roleList", roleMapList);

		//电话类型录入
		List idTypeMapList=new ArrayList();
		Map idTypeMap = new HashMap();
		idTypeMap.put("id", "00001");
		idTypeMap.put("value","单位电话 Office Phone");
		if("00001".equals(phoneType)){
			idTypeMap.put("selected","selected");
		}else{
			idTypeMap.put("selected","");
		}
		idTypeMapList.add(idTypeMap);
		Map idTypeMap1 = new HashMap();
		idTypeMap1.put("id", "00002");
		idTypeMap1.put("value","家庭电话 Family Phone");
		if("00002".equals(phoneType)){
			idTypeMap1.put("selected","selected");
		}else{
			idTypeMap1.put("selected","");
		}
		idTypeMapList.add(idTypeMap1);
		Map idTypeMap2 = new HashMap();
		idTypeMap2.put("id", "00003");
		idTypeMap2.put("value","手机 Mobile Phone");
		if("00003".equals(phoneType)){
			idTypeMap2.put("selected","selected");
		}else{
			idTypeMap2.put("selected","");
		}
		idTypeMapList.add(idTypeMap2);
		Map idTypeMap3 = new HashMap();
		idTypeMap3.put("id", "00004");
		idTypeMap3.put("value","传真 Fax");
		if("00004".equals(phoneType)){
			idTypeMap3.put("selected","selected");
		}else{
			idTypeMap3.put("selected","");
		}
		idTypeMapList.add(idTypeMap3);
		Map idTypeMap4 = new HashMap();
		idTypeMap4.put("id", "00005");
		idTypeMap4.put("value","白天电话 Day Time Phone");
		if("00005".equals(phoneType)){
			idTypeMap4.put("selected","selected");
		}else{
			idTypeMap4.put("selected","");
		}
		idTypeMapList.add(idTypeMap4);
		Map idTypeMap5 = new HashMap();
		idTypeMap5.put("id", "00007");
		idTypeMap5.put("value","传真 Fax (Settlements)");
		if("00007".equals(phoneType)){
			idTypeMap5.put("selected","selected");
		}else{
			idTypeMap5.put("selected","");
		}
		
		Map idTypeMap6 = new HashMap();
		idTypeMap6.put("id", "00008");
		idTypeMap6.put("value","Collection");
		if("00008".equals(phoneType)){
			idTypeMap6.put("selected","selected");
		}else{
			idTypeMap6.put("selected","");
		}
		
		idTypeMapList.add(idTypeMap6);
		Map idTypeMap7 = new HashMap();
		idTypeMap7.put("id", "00009");
		idTypeMap7.put("value","其他联系电话 Other Phone");
		if("00009".equals(phoneType)){
			idTypeMap7.put("selected","selected");
		}else{
			idTypeMap7.put("selected","");
		}
		idTypeMapList.add(idTypeMap7);
		m.put("phoneTypeList", idTypeMapList);

		//地址类型录入
		List addressTypeMapList=new ArrayList();
		Map addressTypeMap = new HashMap();
		addressTypeMap.put("id", "00001");
		addressTypeMap.put("value","邮寄地址 Mailing");
		if("00001".equals(addressType)){
			addressTypeMap.put("selected","selected");
		}else{
			addressTypeMap.put("selected","");
		}
		addressTypeMapList.add(addressTypeMap);
		Map addressTypeMap1 = new HashMap();
		addressTypeMap1.put("id", "00002");
		addressTypeMap1.put("value","家庭地址 Home");
		if("00002".equals(addressType)){
			addressTypeMap1.put("selected","selected");
		}else{
			addressTypeMap1.put("selected","");
		}
		addressTypeMapList.add(addressTypeMap1);
		Map addressTypeMap2 = new HashMap();
		addressTypeMap2.put("id", "00003");
		addressTypeMap2.put("value","办公室地址 Office");
		if("00003".equals(addressType)){
			addressTypeMap2.put("selected","selected");
		}else{
			addressTypeMap2.put("selected","");
		}
		addressTypeMapList.add(addressTypeMap2);
		Map addressTypeMap3 = new HashMap();
		addressTypeMap3.put("id", "00004");
		addressTypeMap3.put("value","会计师地址 Account Address");
		if("00004".equals(addressType)){
			addressTypeMap3.put("selected","selected");
		}else{
			addressTypeMap3.put("selected","");
		}
		addressTypeMapList.add(addressTypeMap3);
		Map addressTypeMap4 = new HashMap();
		addressTypeMap4.put("id", "00005");
		addressTypeMap4.put("value","电传地址 SWIFT");
		if("00005".equals(addressType)){
			addressTypeMap4.put("selected","selected");
		}else{
			addressTypeMap4.put("selected","");
		}
		addressTypeMapList.add(addressTypeMap4);
		Map addressTypeMap5 = new HashMap();
		addressTypeMap5.put("id", "00006");
		addressTypeMap5.put("value","户口地址 Hukou");
		if("00006".equals(addressType)){
			addressTypeMap5.put("selected","selected");
		}else{
			addressTypeMap5.put("selected","");
		}
		addressTypeMapList.add(addressTypeMap5);
		Map addressTypeMap6 = new HashMap();
		addressTypeMap6.put("id", "00007");
		addressTypeMap6.put("value","其他 Other");
		if("00007".equals(addressType)){
			addressTypeMap6.put("selected","selected");
		}else{
			addressTypeMap6.put("selected","");
		}
		addressTypeMapList.add(addressTypeMap6);

		m.put("addressTypeList", addressTypeMapList);
		
		//信息有效类型录入
		List validList=new ArrayList();
		Map validTypeMap = new HashMap();
		validTypeMap.put("id", "Y");
		validTypeMap.put("value","Y");
		if("Y".equals(isValid)){
			validTypeMap.put("selected","selected");
		}else{
			validTypeMap.put("selected","");
		}
		validList.add(validTypeMap);
		Map validTypeMap1 = new HashMap();
		validTypeMap1.put("id", "N");
		validTypeMap1.put("value","N");
		if("N".equals(isValid)){
			validTypeMap1.put("selected","selected");
		}else{
			validTypeMap1.put("selected","");
		}
		validList.add(validTypeMap1);

		m.put("validList", validList);
		
	}
	
	
	public String getBpName(String tableName,String contractId,String roleType){
		SQL sqlbp = SQL.begin().sql("select * from ").sql(tableName).sql(
				"  bccpi where bccpi.CONTRACT_ID='").sql(contractId).sql("' and bccpi.BUSINESS_PARTNER_ROLE_CDE='")
				.sql(roleType).sql("' ").end();
		List bpList = JdbcTemplateEx.getInstance().find(sqlbp);
		String borName="";
		if(bpList==null||bpList.size()==0){
			borName=" ";
			
		}else{
			Map map=(Map) bpList.get(0);
			borName=map.get("BUSINESS_PARTNER_NAME")+"";
		}
		return borName;
	}
	
	/**
	 * 同步wsc邮箱信息到cms
	 * @param contractId
	 * @param userId
	 * @param wcsEmail
	 * @return
	 */
	public Map sysCustomerWCSEmailToCMS(String contractId,String userId,CustomerWCSEmail wcsEmail){
		String contractNo = this.getContractNo(contractId);
		int seqNo = this.getSeqNo(contractNo);
		
		String note="contact email modification";
		Date currentTime = new Date();
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		Date bizDate = SchedulerService.getBizDate("0001");
		/*
		BpInfo bpInfo=new BpInfo(seqNo+"",contractNo,note,wcsEmail.getBpRoleCde(),
				wcsEmail.getBpName(),"3","","",
				"","","","","",
				"","","",wcsEmail.getEmailDetail(),userId,userId,
				formatterDate.format(bizDate).toString(), formatterTime.format(currentTime).toLowerCase(), 
				wcsEmail.getComment());
		*/		
		//封装BpInfo
		BpInfo bpInfo = new BpInfo();
		bpInfo.setRequestNo(Integer.toString(seqNo));
		bpInfo.setContractNo(contractNo);
		bpInfo.setNote(note);
		bpInfo.setBpRole(wcsEmail.getBpRoleCde());
		bpInfo.setBpName(wcsEmail.getBpName());
		bpInfo.setOperationType("3");
		//
		bpInfo.setPhoneType("");
		bpInfo.setAreacode("");
		bpInfo.setPhoneNumber("");
		bpInfo.setCountryCode("");
		bpInfo.setAddress("");
		bpInfo.setStateCode("");
		bpInfo.setCityCode("");
		bpInfo.setPostcode("");
		bpInfo.setAddressType("");
		bpInfo.setAddressDefault("");
		//
		bpInfo.setEmailAddress(StringUtils.replaceNull(wcsEmail.getEmailDetail()));
		bpInfo.setRequestUser(userId);
		bpInfo.setRequestUserID(userId);
		bpInfo.setRequestDate(formatterDate.format(bizDate).toString());
		bpInfo.setRequestTime(formatterTime.format(currentTime).toLowerCase());
		bpInfo.setComment(StringUtils.replaceNull(wcsEmail.getComment()));
		Map result =sysToCMS(bpInfo);
		return  result;
	}
	
	/**
	 * 同步wcs地址信息到cms
	 * @param contractId
	 * @param userId
	 * @param wcsAddress
	 * @return
	 */
	public Map sysCustomerWCSAddressToCMS(String contractId,String userId,CustomerWCSAddress wcsAddress  ){
		String contractNo = this.getContractNo(contractId);
		int seqNo = this.getSeqNo(contractNo);
		
		Date bizDate = SchedulerService.getBizDate("0001");
		String note="contact address modification";
		Date currentTime = new Date();
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		/*
		BpInfo bpInfo=new BpInfo(seqNo+"",contractNo,note,wcsAddress.getBpRoleCde(),
				wcsAddress.getBpName(),"2","","",
				"","",wcsAddress.getAddressDetail(),wcsAddress.getStateCde(),wcsAddress.getCityCde(),
				wcsAddress.getPostCode(),wcsAddress.getAddressTypeCde(),"1","",userId,userId,
				formatterDate.format(bizDate).toString(), formatterTime.format(currentTime).toLowerCase(), 
				wcsAddress.getComment());
		*/		
		//封装BpInfo
		BpInfo bpInfo = new BpInfo();
		bpInfo.setRequestNo(Integer.toString(seqNo));
		bpInfo.setContractNo(contractNo);
		bpInfo.setNote(note);
		bpInfo.setBpRole(wcsAddress.getBpRoleCde());
		bpInfo.setBpName(wcsAddress.getBpName());
		bpInfo.setOperationType("2");
		//
		bpInfo.setPhoneType("");
		bpInfo.setAreacode("");
		bpInfo.setPhoneNumber("");
		bpInfo.setCountryCode("");
		//
		bpInfo.setAddress(wcsAddress.getAddressDetail());
		bpInfo.setStateCode(wcsAddress.getStateCde());
		bpInfo.setCityCode(wcsAddress.getCityCde());
		bpInfo.setPostcode(StringUtils.replaceNull(wcsAddress.getPostCode()));
		bpInfo.setAddressType(wcsAddress.getAddressTypeCde());
		bpInfo.setAddressDefault("1");
		bpInfo.setEmailAddress("");
		bpInfo.setRequestUser(userId);
		bpInfo.setRequestUserID(userId);
		bpInfo.setRequestDate(formatterDate.format(bizDate).toString());
		bpInfo.setRequestTime(formatterTime.format(currentTime).toLowerCase());
		bpInfo.setComment(StringUtils.replaceNull(wcsAddress.getComment()));

		Map result =sysToCMS(bpInfo);
		
		return  result;
	}
	
	/**
	 * 同步wcs电话信息至cms
	 * @param contractId
	 * @param userId
	 * @param phone
	 * @return
	 */
	public Map sysCustomerWCSPhoneToCMS(String contractId,String userId,  CustomerWCSPhone phone){
		String contractNo = this.getContractNo(contractId);
		int seqNo = this.getSeqNo(contractNo);
		String note="contact telephone modification";
		Date currentTime = new Date();
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		Date bizDate = SchedulerService.getBizDate("0001");
		/*
		BpInfo bpInfo=new BpInfo(seqNo+"",contractNo,note,phone.getBpRoleCde(),
				phone.getBpName(),"1",phone.getPhoneTypeCde(),phone.getAreaCode(),
				phone.getPhoneNo(),phone.getCountryCode(),"","","","","","","",userId,userId,
				formatterDate.format(bizDate).toString(), formatterTime.format(currentTime).toLowerCase(), phone.getComment());
		*/
		
		BpInfo bpInfo = new BpInfo();
		bpInfo.setRequestNo(Integer.toString(seqNo));
		bpInfo.setContractNo(contractNo);
		bpInfo.setNote(note);
		bpInfo.setBpRole(phone.getBpRoleCde());
		bpInfo.setBpName(phone.getBpName());
		bpInfo.setOperationType("1");
		bpInfo.setPhoneType(phone.getPhoneTypeCde());
		bpInfo.setAreacode(StringUtils.replaceNull(phone.getAreaCode()));
		bpInfo.setPhoneNumber(phone.getPhoneNo());
		bpInfo.setCountryCode(StringUtils.replaceNull(phone.getCountryCode()));
		//
		bpInfo.setAddress("");
		bpInfo.setStateCode("");
		bpInfo.setCityCode("");
		bpInfo.setPostcode("");
		bpInfo.setAddressType("");
		bpInfo.setAddressDefault("");
		bpInfo.setEmailAddress("");
		//
		bpInfo.setRequestUser(userId);
		bpInfo.setRequestUserID(userId);
		bpInfo.setRequestDate(formatterDate.format(bizDate).toString());
		bpInfo.setRequestTime(formatterTime.format(currentTime).toLowerCase());
		bpInfo.setComment(StringUtils.replaceNull(phone.getComment()));
		Map result =sysToCMS(bpInfo);
		
		return  result;
	}
	
	/**
	 * 调用同步接口将封装的bpInfo发送
	 * @param bpInfo
	 * @return
	 */
	public Map sysToCMS(BpInfo bpInfo ){
		//调用接口同步至CMS
		HashMap result = new HashMap();
		CallBpAlterWebService callInterface=new CallBpAlterWebService();
		try {
			bpInfo=	callInterface.callInterface(bpInfo);
			result.put("state", "001");
			result.put("result", bpInfo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			result.put("state", "000");
			result.put("msg", "同步失败："+e.getMessage());
			logger.error( "同步失败："+e.getMessage(),e);
			//setTransientVar("returnInfo", new BpInfo());
			//setTransientVar("returnBack", e);
		}
	//	bpInfo.setResult("1");//测试数据
		
		return result;
	
	}
	
	/**
	 * 更新BD_CUSTOMERINFO_SYS_STAT的REQUEST_NO
	 * @param contractNo
	 * @param seqNo
	 * @param listTotal
	 */
	public void saveCustomerInfoSysStat(String contractNo,String seqNo){
		//其合同请求次数加1
		if(seqNo==null||seqNo.equals("1")){
			String sqlStr2 = "insert into  BD_CUSTOMERINFO_SYS_STAT (CONTRACT_ID,REQUEST_NO) values ('"+contractNo+"','1') ";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);
		}else{
			String sqlStr2 = "update  BD_CUSTOMERINFO_SYS_STAT set  REQUEST_NO ='"+seqNo+"' where CONTRACT_ID ='"+contractNo+"'";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);	
		}
	}
	
	/**
	 * 更新cms信息表的status
	 * 更新其同步状态
	 * @param infoTable
	 * @param id
	 * @param bpInfo
	 */
	public void updateWCSCustomerInfoState(String infoTable, String id ,BpInfo bpInfo){
		//更新其同步状态
		if("1".equals(bpInfo.getResult())){
			 String sqlStatus = "update  "+infoTable+" bccpv set  bccpv.status ='2' where bccpv.id="+id;
			 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}else{
			 String sqlStatus = "update  "+infoTable+"  bccpv set  bccpv.status ='1' where bccpv.id="+id;
			 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}
	}
	/**
	 * 获取合同号
	 * @param contractId
	 * @return
	 */
	public String getContractNo(String contractId){
		SQL sqlContract= SQL.begin().sql("select bps.external_contract_nbr from contract bps where bps.CONTRACT_ID="+contractId).end();
		List listContract = JdbcTemplateEx.getInstance().find(sqlContract);
		String contractNo="";
		if(listContract!=null&listContract.size()>0){
			Map map=(Map) listContract.get(0);
			contractNo=map.get("external_contract_nbr")+"";	
		}
		
		return contractNo;
	}
	/**
	 * 获取seqNo
	 * @param contractNo
	 * @return
	 */
	public int  getSeqNo(String contractNo){
		SQL sqlTotal = SQL.begin().sql("select bps.REQUEST_NO from BD_CUSTOMERINFO_SYS_STAT bps where bps.CONTRACT_ID='"+contractNo+"'").end();
	
		List listTotal = JdbcTemplateEx.getInstance().find(sqlTotal);
		String requestNo;
		if(listTotal==null||listTotal.size()==0){
			requestNo="0";
		}else{
			Map map=(Map) listTotal.get(0);
			requestNo=map.get("REQUEST_NO")+"";	
		}	
		int seqNo=Integer.parseInt(requestNo)+1;

		return seqNo;
	}
	/**
	 * wcs保存BD_WCS_CUSTOMER_PHONE_INFO
	 * @param contractId
	 * @param name
	 * @param role
	 * @param roleDsc
	 * @param phoneTypeDsc
	 * @param telphoneNo
	 * @param phoneType
	 * @param otherPhoneNo
	 * @param areaNo
	 * @param countryNo
	 * @param userId
	 * @param dateTime
	 * @param isValid
	 */
	public void customerInfoPhoneAddSave(String contractId,String name,String role,String roleDsc,String phoneTypeDsc,String telphoneNo,String phoneType,String otherPhoneNo,String areaNo,String countryNo,String userId,String dateTime,String isValid){
		int i=roleDsc.indexOf(" ");
		if(i>0){
			roleDsc=roleDsc.substring(0,i);
		}

		String sqlStr = "insert into  BD_WCS_CUSTOMER_PHONE_INFO " +
				"(id,BUSINESS_PARTNER_NAME,BUSINESS_PARTNER_ROLE_CDE,BUSINESS_PARTNER_ROLE,CONTRACT_ID," +
				"PHONE_TYPE,PHONE_NBR,PHONE_TYPE_CDE,OTHER_PHONE_NBR,AREA_CODE,COUNTRY_CODE,UPDATED_BY,UPDATE_TIME) " +
				"values (SEQ_BD_WCS_CUSTOMER_PHONE_INFO.nextval,'"+name+"','"+role+"','"+roleDsc+"','"+contractId+"','"+
				phoneTypeDsc+"','"+telphoneNo+"','"+phoneType+"','"+otherPhoneNo+"','"+areaNo+"','"+countryNo+"','"+userId+"','"+dateTime+"') ";
		
		JdbcTemplateEx.getInstance().execute(sqlStr);
		this.saveWCSCustomerValidDate("1", contractId, role, phoneType, isValid);
	}
	
	public void customerInfoAddressAddSave(String contractId,String name,String role,String roleDsc,String addressType,String addressTypeDsc,String addressDetail,String stateCde,String stateName,String cityCde,String cityName,String postCode,String userId,String dateTime,String isValid){
		int i=roleDsc.indexOf(" ");
		if(i>0){
			roleDsc=roleDsc.substring(0,i);
		}
		String sqlStr = "insert into  BD_WCS_CUSTOMER_ADDRESS_INFO " +
				"(id,BUSINESS_PARTNER_NAME,BUSINESS_PARTNER_ROLE_CDE,BUSINESS_PARTNER_ROLE,CONTRACT_ID," +
				"ADDRESS_TYPE,ADDRESS_DETAIL,ADDRESS_TYPE_CDE,STATE_DSC,CITY_DSC,POST_CDE,UPDATED_BY,UPDATE_TIME,STATE_CDE,CITY_CDE) " +
				"values (SEQ_WCS_CUSTOMER_ADDRESS_INFO.nextval,'"+name+"','"+role+"','"+roleDsc+"','"+contractId+"','"+
				addressTypeDsc+"','"+addressDetail+"','"+addressType+"','"+stateName+"','"+cityName+"','"+postCode+"','"+userId+"','"+dateTime+"','"+stateCde+"','"+cityCde+"') ";
		
		JdbcTemplateEx.getInstance().execute(sqlStr);
		this.saveWCSCustomerValidDate("2", contractId, role, addressType, isValid);
		
	}
	public void customerInfoEmailAddSave(String contractId,String name,String role,String roleDsc,String emailDetail,String emailTypeCde,String userId,String dateTime,String isValid){
		int i=roleDsc.indexOf(" ");
		if(i>0){
			roleDsc=roleDsc.substring(0,i);
		}
		
		String sqlStr = "insert into  BD_WCS_CUSTOMER_EMAIL_INFO " +
				"(id,BUSINESS_PARTNER_NAME,BUSINESS_PARTNER_ROLE_CDE,BUSINESS_PARTNER_ROLE,CONTRACT_ID," +
				"EMAIL_DETAIL,EMAIL_TYPE_CDE,UPDATED_BY,UPDATE_TIME) " +
				"values (SEQ_WCS_CUSTOMER_EMAIL_INFO.nextval,'"+name+"','"+role+"','"+roleDsc+"','"+contractId+
				"','"+emailDetail+"','"+emailTypeCde+"','"+userId+"','"+dateTime+"') ";
		
		JdbcTemplateEx.getInstance().execute(sqlStr);
		this.saveWCSCustomerValidDate("3", contractId, role, emailTypeCde, isValid);
		
	}
	/**
	 * 更新BD_WCS_CUSTOMER_PHONE_INFO
	 * @param contractId
	 * @param idStr
	 * @param name
	 * @param role
	 * @param roleDsc
	 * @param phoneTypeDsc
	 * @param telphoneNo
	 * @param phoneType
	 * @param otherPhoneNo
	 * @param areaNo
	 * @param countryNo
	 * @param userId
	 * @param dateTime
	 * @param isValid
	 * @throws UnsupportedEncodingException
	 */
	public void customerInfoPhoneAddUpdate(String contractId,String idStr,String name,String role,String roleDsc,String phoneTypeDsc,String telphoneNo,String phoneType,String otherPhoneNo,String areaNo,String countryNo,String userId,String dateTime,String isValid) throws UnsupportedEncodingException{
		idStr=URLDecoder.decode(idStr,"utf8"); 
		int i=roleDsc.indexOf(" ");
		if(i>0){
			roleDsc=roleDsc.substring(0,i);
		}

		String sqlStr = "update BD_WCS_CUSTOMER_PHONE_INFO set " +
				"BUSINESS_PARTNER_NAME='"+name+"',BUSINESS_PARTNER_ROLE_CDE='"+role+"',BUSINESS_PARTNER_ROLE='"+roleDsc+"',CONTRACT_ID='"+contractId+"'," +
				"PHONE_TYPE='"+phoneTypeDsc+"',PHONE_NBR='"+telphoneNo+"',PHONE_TYPE_CDE='"+phoneType+"',OTHER_PHONE_NBR='"+otherPhoneNo+"',AREA_CODE='"+areaNo+"',COUNTRY_CODE='"+countryNo+"',UPDATED_BY='"+userId+"',UPDATE_TIME='"+dateTime+"' " +
				" where id="+idStr;
		
		JdbcTemplateEx.getInstance().execute(sqlStr);
		this.updateWCSCustomerValidDate("1", contractId, idStr, "PHONE_TYPE_CDE", role, isValid);
	}
	
	public void customerInfoAddressAddUpdate(String contractId,String idStr,String name,String role,String roleDsc,String addressType,String addressTypeDsc,String addressDetail,String stateCde,String stateName,String cityCde,String cityName,String postCode,String userId,String dateTime,String isValid) throws UnsupportedEncodingException{
		idStr=URLDecoder.decode(idStr,"utf8"); 
		int i=roleDsc.indexOf(" ");
		if(i>0){
			roleDsc=roleDsc.substring(0,i);
		}
		String sqlStr = "update BD_WCS_CUSTOMER_ADDRESS_INFO set " +
				"BUSINESS_PARTNER_NAME='"+name+"',BUSINESS_PARTNER_ROLE_CDE='"+role+"',BUSINESS_PARTNER_ROLE='"+roleDsc+"',CONTRACT_ID='"+contractId+"'," +
				"ADDRESS_TYPE='"+addressTypeDsc+"',ADDRESS_DETAIL='"+addressDetail+"',ADDRESS_TYPE_CDE='"+addressType+"',POST_CDE='"
				+postCode+"',STATE_DSC='"+stateName+"',STATE_CDE='"+stateCde+"',CITY_DSC='"+cityName+"',CITY_CDE='"+cityCde+"',UPDATED_BY='"+userId+"',UPDATE_TIME='"+dateTime+"' " +
				" where id="+idStr;
		
		JdbcTemplateEx.getInstance().execute(sqlStr);
		this.updateWCSCustomerValidDate("2", contractId, idStr, "ADDRESS_TYPE_CDE", role, isValid);
	}
	public void customerInfoEmailAddUpdate(String contractId,String idStr,String name,String role,String roleDsc,String emailTypeCde,String emailDetail,String userId,String dateTime,String isValid) throws UnsupportedEncodingException{
		idStr=URLDecoder.decode(idStr,"utf8"); 
		int i=roleDsc.indexOf(" ");
		if(i>0){
			roleDsc=roleDsc.substring(0,i);
		}

		String sqlStr = "update BD_WCS_CUSTOMER_EMAIL_INFO set " +
				"BUSINESS_PARTNER_NAME='"+name+"',BUSINESS_PARTNER_ROLE_CDE='"+role+"',BUSINESS_PARTNER_ROLE='"+roleDsc+"',CONTRACT_ID='"+contractId+"'," +
				"EMAIL_TYPE_CDE='"+emailTypeCde+"',EMAIL_DETAIL='"+emailDetail+"',UPDATED_BY='"+userId+"',UPDATE_TIME='"+dateTime+"' " +
				" where id="+idStr;
		
		JdbcTemplateEx.getInstance().execute(sqlStr);
		this.updateWCSCustomerValidDate("3", contractId, idStr, "EMAIL_TYPE_CDE", role, isValid);
		
	}
	/**
	 * wcs  保存WCSCustomerValidDat
	 * @param type
	 * @param contractId
	 * @param role
	 * @param pbType
	 * @param isValid
	 */
	public void saveWCSCustomerValidDate(String type ,String contractId,String role,String pbType,String isValid){
		if(type!=null&&!"".equals(type)){
			String tab = "";
			if(type.equals("1")){
				tab = "BD_WCS_CUSTOMER_PHONE_INFO";
			}else if(type.equals("2")){
				tab = "BD_WCS_CUSTOMER_ADDRESS_INFO";
			}else if(type.equals("3")){
				tab = "BD_WCS_CUSTOMER_EMAIL_INFO";
			}else{
				return;
			}
			//获取WCS与合同相关电话信息
			SQL sqlStr4 = SQL.begin().sql("select max(bwcpi.id) as id from "+tab+" bwcpi where bwcpi.contract_id='"+contractId+"'").end();
			String id="";
			List listStr4 = JdbcTemplateEx.getInstance().find(sqlStr4);
			if(listStr4!=null&&listStr4.size()>0){
				Map map=(Map) listStr4.get(0);
				id=(map.get("id")+"");
			}
			//存储WCS电话信息有效性
			String fieldString  = "";
			String valueString  ="";
			if(type.equals("1")){
					
				 fieldString =	"(id,BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,PHONE_TYPE_CDE,IS_VALIDATE) ";
				 valueString =	"('"+id+"','"+role+"','"+contractId+"','"+pbType+"','"+isValid+"') ";
			}else if(type.equals("2")){
				fieldString ="(id,BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,ADDRESS_TYPE_CDE,IS_VALIDATE) " ;
				valueString=		" ('"+id+"','"+role+"','"+contractId+"','"+pbType+"','"+isValid+"') ";

			}else if(type.equals("3")){
				fieldString ="(id,BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,EMAIL_TYPE_CDE,IS_VALIDATE) " ;
				valueString=		" ('"+id+"','"+role+"','"+contractId+"','"+pbType+"','"+isValid+"') ";

			}else{
				return;
			}
			String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE "+ fieldString +" values  "+valueString;
			JdbcTemplateEx.getInstance().execute(sqlStr1);
		}
	}
	
	/**
	 * wcs 更新WCSCustomerValidDat
	 * @param type
	 * @param contractId
	 * @param idStr
	 * @param typeCodeString
	 * @param role
	 * @param isValid
	 */
	public void updateWCSCustomerValidDate(String type,String contractId,String idStr,String typeCodeString,String role,String isValid){
		if(type!=null&&!"".equals(type)){
			String typeCode ="";
			String tab = "";
			if(type.equals("1")){
				tab = "BD_WCS_CUSTOMER_PHONE_INFO";
			}else if(type.equals("2")){
				tab = "BD_WCS_CUSTOMER_ADDRESS_INFO";
			}else if(type.equals("3")){
				tab = "BD_WCS_CUSTOMER_EMAIL_INFO";
			}else{
				return;
			}
			SQL sqlStr2 = SQL.begin().sql("select "+typeCodeString+" typeCode  from "+tab+" bwcpi where bwcpi.id="+idStr).end();
			List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
			if(listStr2!=null&&listStr2.size()>0){
				Map map=(Map) listStr2.get(0);
				typeCode=(map.get("typeCode")+"");
			
			}
			//存储WCS电话信息有效性
			String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE set " +
			"BUSINESS_PARTNER_ROLE_CDE='"+role+"',CONTRACT_ID='"+contractId+"',IS_VALIDATE='"+isValid+"' " +
			" where id= "+idStr ;

			if(type.equals("1")){
				sqlStr3 =sqlStr3 +" and PHONE_TYPE_CDE='"+typeCode+"'";
			}else if(type.equals("2")){
				sqlStr3 =sqlStr3 +" and ADDRESS_TYPE_CDE='"+typeCode+"'" ;
			}else if(type.equals("3")){
				sqlStr3 =sqlStr3+" and EMAIL_TYPE_CDE='"+typeCode+"'";
				
			}else{
				return;
			}
			JdbcTemplateEx.getInstance().execute(sqlStr3);
		}
	}
	
	/**
	 * 获取case_sum中 的business_partner_nme 客户名字
	 * @param contractId
	 * @return
	 */
	public String getCaseBpName(String contractId){
		String name ="";
		SQL sqlCase = SQL.begin().sql("select ccs.business_partner_nme from cm_case_sum ccs where ccs.contract_id='"+contractId+"'").end();
		List caseList = JdbcTemplateEx.getInstance().find(sqlCase);
		if(caseList==null||caseList.size()==0){
			name=" ";
		}else{
			Map map=(Map) caseList.get(0);
			name=map.get("business_partner_nme")+"";
		}
		return name;
	}

	public List initSelectStateVal() {
		SQL stateSql = SQL.begin().sql("select state_cde,state_nme,f_getFirstOrFullSpell(state_nme) PY from state_code order by f_getFirstOrFullSpell(state_nme) ").end();
		List stateList = JdbcTemplateEx.getInstance().find(stateSql);
		return stateList;
	}

	public List initSelectCityVal(String stateCde) {
		SQL citySql = SQL.begin().sql("select city_cde, city_nme,f_getFirstOrFullSpell(city_nme) PY from city_code cc where cc.state_cde= "+stateCde).end();
		List cityList = JdbcTemplateEx.getInstance().find(citySql);
		return cityList;
	}
}
