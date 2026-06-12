package net.atos.wcs.infoRepair.web;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.infoRepairData.InfoRepairAddress;
import net.atos.wcs.entity.infoRepairData.InfoRepairCar;
import net.atos.wcs.entity.infoRepairData.InfoRepairFeedback;
import net.atos.wcs.entity.infoRepairData.InfoRepairOutsoc;
import net.atos.wcs.entity.infoRepairData.InfoRepairPhone;
import net.atos.wcs.entity.infoRepairData.InfoRepairStatus;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.task.helper.TaskQueryHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Message;
import workbench.entities.generated.User;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;

/**信息修复处理tab页web类
 * 
 * @author yuqi
 *
 */
public class InfoRepairProWebAction extends DaoWebAction{
	
	//进入信息处理tab 初始数据查询
	public Object actQuery(){
		String caseId=request("caseId").stringValue();
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		String contractId=caseSum.getContractId().toString();
		String taskId = request("taskId").stringValue();
		SQL sqlCus = SQL.begin().sql("select * from CUSTOMER_VIEW cv where cv.CONTRACT_ID =?",contractId).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(sqlCus);
		String proposalNbr="";
		String businessPartnerNme="";
		String nidNbr="";
	    if (map!=null){
	    	proposalNbr=map.get("PROPOSAL_NBR")+"";
	    	businessPartnerNme=map.get("business_partner_nme")+"";
	    	nidNbr=map.get("nid_nbr")+"";
	    }
	    //发动机号
        String engineNbr=caseSum.getEngineNo();
        //车辆颜色
        RepossEntry repossinfo = RepossHelper.getInstance().getRepossByContractNo(caseId, null);
        	//(RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
        String carColour="";
        if(repossinfo==null||repossinfo.getColor()==null){
    		SQL carRemarkSql = SQL.begin().sql("select car_Color from BD_CAR_INFO where create_Time is not null and case_Id = ? order by create_Time desc",caseId).end();
            Map carInfo=JdbcTemplateEx.getInstance().findFirst(carRemarkSql);
            if(carInfo!=null){
            	carColour=(String) carInfo.get("car_Color");
            }
    	}
        //车辆备注信息
        SQL carRemarkSql = SQL.begin().sql("select * from ct_info_repair_car where case_id=?",caseId).end();
        Map carRemark=JdbcTemplateEx.getInstance().findFirst(carRemarkSql);
        
        //电话栏信息
        SQL phoneSql = SQL.begin().sql("select * from ct_info_repair_phone where case_id=? order by update_time desc",caseId).end();
        List phoneList=JdbcTemplateEx.getInstance().find(phoneSql);
        
        //地址栏信息
        SQL addressSql = SQL.begin().sql("select * from ct_info_repair_address where case_id=? order by update_time desc",caseId).end();
        List addressList=JdbcTemplateEx.getInstance().find(addressSql);
        
        //外包公司信息
        SQL outsocSql = SQL.begin().sql("select * from ct_info_repair_outsoc where case_id=? order by update_time desc",caseId).end();
        List outsocList=JdbcTemplateEx.getInstance().find(outsocSql);
        
        //行政区域信息
        SQL adminAreaSql = SQL.begin().sql(
        		"	select a.seq_id         seq_id,                 "
          				 +"      a.data_type      data_type,                        "
          				 +"      a.town_area      town_area,                        "
          				 +"      a.village_street village_street,                   "
          				 +"      a.data           data,                             "
          				 +"      a.remark         remark,                           "
          				 +"      a.update_time    update_time,                      "
          				 +"      a.update_user    update_user,                      "
          				 +"      b.state_nme      state_nme,                        "
          				 +"      c.city_nme       city_nme                          "
          				 +" from ct_info_repair_data a                              "
          				 +" left join state_code b                                  "
          				 +"   on a.state_name = b.state_cde                         "
          				 +" left join city_code c                                   "
          				 +"   on a.city_name = c.city_cde                           " 
          				 +" where a.data_type='AA' and city_name=?",caseSum.getCityCde()).end();
        List adminAreaList=JdbcTemplateEx.getInstance().find(adminAreaSql);
        
        //省市社保、公积金
        SQL securitySql = SQL.begin().sql("	select a.seq_id         seq_id,                 "
       				 +"      a.data_type      data_type,                        "
       				 +"      a.town_area      town_area,                        "
       				 +"      a.village_street village_street,                   "
       				 +"      a.data           data,                             "
       				 +"      a.remark         remark,                           "
       				 +"      a.update_time    update_time,                      "
       				 +"      a.update_user    update_user,                      "
       				 +"      b.state_nme      state_nme,                        "
       				 +"      c.city_nme       city_nme                          "
       				 +" from ct_info_repair_data a                              "
       				 +" left join state_code b                                  "
       				 +"   on a.state_name = b.state_cde                         "
       				 +" left join city_code c                                   "
       				 +"   on a.city_name = c.city_cde                           " 
       				 +" where a.data_type in ('SS','AF') and a.city_name=?",caseSum.getCityCde()).end();
        List securityList=JdbcTemplateEx.getInstance().find(securitySql);
        //信息修复状态
        SQL statusSql = SQL.begin().sql("select * from ct_info_repair_status where case_id=?",caseId).end();
        Map status=JdbcTemplateEx.getInstance().findFirst(statusSql);
        
        
        
		this.setTransientVar("caseSum",caseSum);
		this.setTransientVar("taskId",taskId);
		this.setTransientVar("carColour",carColour);
		this.setTransientVar("carRemark",carRemark);
		this.setTransientVar("engineNbr",engineNbr);
		this.setTransientVar("phoneList",phoneList);
		this.setTransientVar("addressList",addressList);
		this.setTransientVar("outsocList",outsocList);
		this.setTransientVar("adminAreaList",adminAreaList);
		this.setTransientVar("securityList",securityList);
		this.setTransientVar("status",status);
		return finish();
	}
	
	//预新增电话栏信息
	public Object actPreAddPhone(){
		String caseId=request("caseId").stringValue();
		this.setTransientVar("caseId",caseId);
		return finish();
	}
	//新增电话栏信息
	public Object actAddPhone(){
		String caseId=request("caseId").stringValue();
		String role=request("role").stringValue();
		String bussinessName=request("bussinessName").stringValue();
		String phoneType=request("phoneType").stringValue();
		String phoneNbr=request("phoneNbr").stringValue();
		String source=request("source").stringValue();
		String isValid=request("isValid").stringValue();
		String remark=request("remark").stringValue();
		
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		InfoRepairPhone irp=new InfoRepairPhone();
		irp.setCaseId(caseId);
		irp.setContractNo(caseSum.getContractNo());
		irp.setRole(role);
		irp.setBussinessName(bussinessName);
		irp.setPhoneType(phoneType);
		irp.setPhoneNbr(phoneNbr);
		irp.setSource(source);
		irp.setIsValid(isValid);
		irp.setRemark(remark);
		irp.setUpdateTime(DateUtils.getSysTimestamp());
		irp.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irp);
		
		InfoRepairFeedback irf=new InfoRepairFeedback();
		irf.setCaseId(caseId);
		irf.setContractNo(caseSum.getContractNo());
		irf.setFeedbackId(irp.getId());
		irf.setFeedbackType("P");
		irf.setIsValid(isValid);
		irf.setRemark(remark);
		irf.setUpdateTime(DateUtils.getSysTimestamp());
		irf.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irf);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		
		this.setTransientVar("type","saved");
		return actQuery();
	}
	
	
	//预编辑电话栏信息
	public Object actPreEditPhone(){
		String id=request("id").stringValue();
		InfoRepairPhone irp = (InfoRepairPhone)HibernateTemplateEx.getInstance().get(InfoRepairPhone.class, id);
		this.setTransientVar("irp",irp);
		return finish();
	}
	
	//编辑电话栏信息
	public Object actEditPhone(){
		String id=request("id").stringValue();
		String role=request("role").stringValue();
		String bussinessName=request("bussinessName").stringValue();
		String phoneType=request("phoneType").stringValue();
		String phoneNbr=request("phoneNbr").stringValue();
		String source=request("source").stringValue();
		String isValid=request("isValid").stringValue();
		String remark=request("remark").stringValue();
		
		
		InfoRepairPhone irp = (InfoRepairPhone)HibernateTemplateEx.getInstance().get(InfoRepairPhone.class, id);
		irp.setRole(role);
		irp.setBussinessName(bussinessName);
		irp.setPhoneType(phoneType);
		irp.setPhoneNbr(phoneNbr);
		irp.setSource(source);
		irp.setIsValid(isValid);
		irp.setRemark(remark);
		irp.setUpdateTime(DateUtils.getSysTimestamp());
		irp.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().update(irp);
		
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, irp.getCaseId());
		InfoRepairFeedback irf=new InfoRepairFeedback();
		irf.setCaseId(irp.getCaseId());
		irf.setContractNo(caseSum.getContractNo());
		irf.setFeedbackId(irp.getId());
		irf.setFeedbackType("P");
		irf.setIsValid(isValid);
		irf.setRemark(remark);
		irf.setUpdateTime(DateUtils.getSysTimestamp());
		irf.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irf);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		
		this.setTransientVar("type","saved");
		return actQuery();
	}	
	//预新增地址栏信息
	public Object actPreAddAddress(){
		String caseId=request("caseId").stringValue();
		this.setTransientVar("caseId",caseId);
		return finish();
	}
	
	//新增电话栏信息
	public Object actAddAddress(){
		String caseId=request("caseId").stringValue();
		String role=request("role").stringValue();
		String bussinessName=request("bussinessName").stringValue();
		String addressType=request("addressType").stringValue();
		String addressDetail=request("addressDetail").stringValue();
		String source=request("source").stringValue();
		String isValid=request("isValid").stringValue();
		String remark=request("remark").stringValue();
		
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		InfoRepairAddress ira=new InfoRepairAddress();
		ira.setCaseId(caseId);
		ira.setContractNo(caseSum.getContractNo());
		ira.setRole(role);
		ira.setBussinessName(bussinessName);
		ira.setAddressType(addressType);
		ira.setAddressDetail(addressDetail);
		ira.setSource(source);
		ira.setIsValid(isValid);
		ira.setRemark(remark);
		ira.setUpdateTime(DateUtils.getSysTimestamp());
		ira.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(ira);
		
		InfoRepairFeedback irf=new InfoRepairFeedback();
		irf.setCaseId(caseId);
		irf.setContractNo(caseSum.getContractNo());
		irf.setFeedbackId(ira.getId());
		irf.setFeedbackType("A");
		irf.setIsValid(isValid);
		irf.setRemark(remark);
		irf.setUpdateTime(DateUtils.getSysTimestamp());
		irf.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irf);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		this.setTransientVar("type","saved");
		return actQuery();
	}
	//预编辑地址栏信息
	public Object actPreEditAddress(){
		String id=request("id").stringValue();
		InfoRepairAddress ira = (InfoRepairAddress)HibernateTemplateEx.getInstance().get(InfoRepairAddress.class, id);
		this.setTransientVar("ira",ira);
		return finish();
	}
	public Object actSearchArea(){
		String stateCde=request("stateCde").stringValue();
		String cityCode=request("cityCode").stringValue();
		String townName=request("townName").stringValue();
		String villageStreet=request("villageStreet").stringValue();
		try {
			townName= URLDecoder.decode(townName,"utf-8");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			villageStreet= URLDecoder.decode(villageStreet,"utf-8");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		String json =null;
		if(stateCde!=null&&!"".equals(stateCde)&&cityCode!=null&&!"".equals(cityCode)){
			json =this.initAreaTown(stateCde,cityCode,townName,villageStreet);
		}
		this.setTransientVar("ajaxString", json==null?"[]":json);
		return finish();
		
	}
	private String  initAreaTown(String stateCde, String cityCode,
			String townName, String villageStreet) {
		SqlBuilder sql= SQL.begin().sql( "	select a.seq_id         seq_id,                 "
	          				 +"      a.data_type      data_type,                        "
	          				 +"      a.town_area      town_area,                        "
	          				 +"      a.village_street village_street,                   "
	          				 +"      a.data           data,                             "
	          				 +"      a.remark         remark,                           "
	          				 +"      a.update_time    update_time,                      "
	          				 +"      a.update_user    update_user,                      "
	          				 +"      b.state_nme      state_nme,                        "
	          				 +"      c.city_nme       city_nme                          "
	          				 +" from ct_info_repair_data a                              "
	          				 +" left join state_code b                                  "
	          				 +"   on a.state_name = b.state_cde                         "
	          				 +" left join city_code c                                   "
	          				 +"   on a.city_name = c.city_cde                           " 
	          				 +" where a.data_type='AA' ");
		if(villageStreet!=null&&!"".equals(villageStreet)){
			sql.sql(" and a.village_street  like'%"+villageStreet+"%' ");
		}
		if(townName!=null&&!"".equals(townName)&&!"0".equals(townName)){
			sql.sql(" and a.town_area = ?",townName);
		}
		sql.sql("  and STATE_NAME= ? ",stateCde).sql(" and city_name=? ",cityCode);
		SQL adminAreaSql  = sql.end();
		List adminAreaList=JdbcTemplateEx.getInstance().find(adminAreaSql);
		String json = "[";
		if(adminAreaList!=null&&adminAreaList.size()>0){
			for(int i=0;i<adminAreaList.size();i++){
				Map map=(Map) adminAreaList.get(i);
				if(i == 0){
					json += "{stateName:'"+(map.get("STATE_NME")==null?"":map.get("STATE_NME"))+"',cityName:'"+(map.get("CITY_NME")==null?"":map.get("CITY_NME"))+"',townArea:'"+(map.get("TOWN_AREA")==null?"":map.get("TOWN_AREA"))+"',villageStreet:'"+(map.get("VILLAGE_STREET")==null?"":map.get("VILLAGE_STREET"))+"',data:'"+(map.get("DATA")==null?"":map.get("DATA"))+"'}";  
				}else{
					json += ",{stateName:'"+(map.get("STATE_NME")==null?"":map.get("STATE_NME"))+"',cityName:'"+(map.get("CITY_NME")==null?"":map.get("CITY_NME"))+"',townArea:'"+(map.get("TOWN_AREA")==null?"":map.get("TOWN_AREA"))+"',villageStreet:'"+(map.get("VILLAGE_STREET")==null?"":map.get("VILLAGE_STREET"))+"',data:'"+(map.get("DATA")==null?"":map.get("DATA"))+"'}";  
				}
			}
		}
		json += "]";
		return json;
	}

	/**
	 * 
	 * @return
	 */
	public Object actLoadTown(){
		String stateCde=request("stateCde").stringValue();
		String cityCode=request("cityCode").stringValue();
		String json =null;
		
		if(stateCde!=null&&!"".equals(stateCde)&&cityCode!=null&&!"".equals(cityCode)){
			json =initSelectStateVal(stateCde,cityCode);
		}
		this.setTransientVar("ajaxString", json==null?"[]":json);
		return finish();
	}
	private String initSelectStateVal(String stateCode, String cityCode) {
		SQL citySql = SQL.begin().sql("select TOWN_AREA from ct_info_repair_data cc where cc.DATA_TYPE ='AA' and cc.STATE_NAME= " +stateCode)
				.sql(" and cc.CITY_NAME = "+cityCode).end();
		List cityList = JdbcTemplateEx.getInstance().find(citySql);
		String json = "[";
		if(cityList!=null&&cityList.size()>0){
			for(int i=0;i<cityList.size();i++){
				Map map=(Map) cityList.get(i);
				if(i == 0){
					json += "{selected:'',townName:'"+map.get("TOWN_AREA")+"',townCode:'"+map.get("TOWN_AREA")+"'}";  
				}else{
					json += ",{selected:'',townName:'"+map.get("TOWN_AREA")+"',townCode:'"+map.get("TOWN_AREA")+"'}";
				}
			}
		}
		json += "]";
		return json;
	}

	
	//编辑地址信息
	public Object actEditAddress(){
		String id=request("id").stringValue();
		String role=request("role").stringValue();
		String bussinessName=request("bussinessName").stringValue();
		String addressType=request("addressType").stringValue();
		String addressDetail=request("addressDetail").stringValue();
		String source=request("source").stringValue();
		String isValid=request("isValid").stringValue();
		String remark=request("remark").stringValue();
		
		InfoRepairAddress ira = (InfoRepairAddress)HibernateTemplateEx.getInstance().get(InfoRepairAddress.class, id);
		ira.setCaseId(ira.getCaseId());
		ira.setContractNo(ira.getContractNo());
		ira.setRole(role);
		ira.setBussinessName(bussinessName);
		ira.setAddressType(addressType);
		ira.setAddressDetail(addressDetail);
		ira.setSource(source);
		ira.setIsValid(isValid);
		ira.setRemark(remark);
		ira.setUpdateTime(DateUtils.getSysTimestamp());
		ira.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().update(ira);
		
		InfoRepairFeedback irf=new InfoRepairFeedback();
		irf.setCaseId(ira.getCaseId());
		irf.setContractNo(ira.getContractNo());
		irf.setFeedbackId(ira.getId());
		irf.setFeedbackType("A");
		irf.setIsValid(isValid);
		irf.setRemark(remark);
		irf.setUpdateTime(DateUtils.getSysTimestamp());
		irf.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irf);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		this.setTransientVar("type","saved");
		return actQuery();
	}
	//预新增外包公司信息
	public Object actPreAddOutsoc(){
		String caseId=request("caseId").stringValue();
		this.setTransientVar("caseId",caseId);
		return finish();
	}
	
	
	
	//新增外包公司信息
	public Object actAddOutsoc(){
		String caseId=request("caseId").stringValue();
		String outsocName=request("outsocName").stringValue();
		String isValid=request("isValid").stringValue();
		String remark=request("remark").stringValue();
		
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		InfoRepairOutsoc iro=new InfoRepairOutsoc();
		iro.setCaseId(caseId);
		iro.setContractNo(caseSum.getContractNo());
		iro.setOutsocName(outsocName);
		iro.setIsValid(isValid);
		iro.setRemark(remark);
		iro.setUpdateTime(DateUtils.getSysTimestamp());
		iro.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(iro);
		
		InfoRepairFeedback irf=new InfoRepairFeedback();
		irf.setCaseId(caseId);
		irf.setContractNo(caseSum.getContractNo());
		irf.setFeedbackId(iro.getId());
		irf.setFeedbackType("O");
		irf.setIsValid(isValid);
		irf.setRemark(remark);
		irf.setUpdateTime(DateUtils.getSysTimestamp());
		irf.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irf);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		
		this.setTransientVar("type","saved");
		return actQuery();
	}
	//预编辑外包公司信息
	public Object actPreEditOutsoc(){
		String id=request("id").stringValue();
		InfoRepairOutsoc iro = (InfoRepairOutsoc)HibernateTemplateEx.getInstance().get(InfoRepairOutsoc.class, id);
		this.setTransientVar("iro",iro);
		return finish();
	}
	
	
	
	//新增外包公司信息
	public Object actEditOutsoc(){
		String id=request("id").stringValue();
		String outsocName=request("outsocName").stringValue();
		String isValid=request("isValid").stringValue();
		String remark=request("remark").stringValue();
		
		InfoRepairOutsoc iro = (InfoRepairOutsoc)HibernateTemplateEx.getInstance().get(InfoRepairOutsoc.class, id);
		iro.setOutsocName(outsocName);
		iro.setIsValid(isValid);
		iro.setRemark(remark);
		iro.setUpdateTime(DateUtils.getSysTimestamp());
		iro.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().update(iro);
		
		InfoRepairFeedback irf=new InfoRepairFeedback();
		irf.setCaseId(iro.getCaseId());
		irf.setContractNo(iro.getContractNo());
		irf.setFeedbackId(iro.getId());
		irf.setFeedbackType("O");
		irf.setIsValid(isValid);
		irf.setRemark(remark);
		irf.setUpdateTime(DateUtils.getSysTimestamp());
		irf.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irf);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		
		this.setTransientVar("type","saved");
		return actQuery();
	}
	//预使用反馈
	public Object actPreFeedback(){
		String caseId=request("caseId").stringValue();
		String feedbackId=request("feedbackId").stringValue();
		String feedbackType=request("feedbackType").stringValue();
		
		SQL feedbacksql = SQL.begin().sql("select * from ct_info_repair_feedback where feedback_Id=? and feedback_type=?  order by update_time desc",feedbackId,feedbackType).end();
        List feedbackList=JdbcTemplateEx.getInstance().find(feedbacksql);
        Map feedbackMap=JdbcTemplateEx.getInstance().findFirst(feedbacksql);
        
		this.setTransientVar("caseId",caseId);
		this.setTransientVar("feedbackList",feedbackList);//反馈记录
		this.setTransientVar("feedbackMap",feedbackMap);//最后一条记录
		this.setTransientVar("feedbackId",feedbackId);
		this.setTransientVar("feedbackType",feedbackType);
		return finish();
	}
	
	//保存使用反馈
	public Object actFeedback(){
		String caseId=request("caseId").stringValue();
		String isValid=request("isValid").stringValue();
		String remark=request("remark").stringValue();
		String feedbackId=request("feedbackId").stringValue();
		String feedbackType=request("feedbackType").stringValue();
		
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		if("P".equals(feedbackType)){
			InfoRepairPhone irp = (InfoRepairPhone)HibernateTemplateEx.getInstance().get(InfoRepairPhone.class, feedbackId);
			irp.setIsValid(isValid);
			irp.setRemark(remark);
			HibernateTemplateEx.getInstance().save(irp);
		}
		if("A".equals(feedbackType)){
			InfoRepairAddress ira = (InfoRepairAddress)HibernateTemplateEx.getInstance().get(InfoRepairAddress.class, feedbackId);
			ira.setIsValid(isValid);
			ira.setRemark(remark);
			HibernateTemplateEx.getInstance().save(ira);
		}
		if("O".equals(feedbackType)){
			InfoRepairOutsoc iro = (InfoRepairOutsoc)HibernateTemplateEx.getInstance().get(InfoRepairOutsoc.class, feedbackId);
			iro.setIsValid(isValid);
			iro.setRemark(remark);
			HibernateTemplateEx.getInstance().save(iro);
		}
		InfoRepairFeedback irf=new InfoRepairFeedback();
		irf.setCaseId(caseId);
		irf.setContractNo(caseSum.getContractNo());
		irf.setFeedbackId(feedbackId);
		irf.setFeedbackType(feedbackType);
		irf.setIsValid(isValid);
		irf.setRemark(remark);
		irf.setUpdateTime(DateUtils.getSysTimestamp());
		irf.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(irf);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		this.setTransientVar("type","saved");
		return actPreFeedback();
	}
	
	//修改车辆备注信息
	public Object actAddCarRemark(){
		String caseId=request("caseId").stringValue();
		String remark=request("carRemark").stringValue();
		String contractNo=request("contractNo").stringValue();
		
		InfoRepairCar infoRepairCar=new InfoRepairCar();
		SQL carRemarkSql = SQL.begin().sql("select * from ct_info_repair_car where case_id=?",caseId).end();
	    Map carRemark=JdbcTemplateEx.getInstance().findFirst(carRemarkSql);
	    if(carRemark!=null){
	    	infoRepairCar = (InfoRepairCar)HibernateTemplateEx.getInstance().get(InfoRepairCar.class, caseId);
	    }
	    else{
	    	infoRepairCar.setCaseId(caseId);
	    	infoRepairCar.setContractNo(contractNo);
	    }
		infoRepairCar.setRemark(remark);
		infoRepairCar.setUpdateTime(DateUtils.getSysTimestamp());
		infoRepairCar.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(infoRepairCar);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}
	
	//修改信息修复状态
	public Object actAddStatus(){
		String caseId=request("caseId").stringValue();
		String status=request("status").stringValue();
		String contractNo=request("contractNo").stringValue();
		final String currCategory = request("categoryId").stringValue();
		
		//信息修复状态表 
		InfoRepairStatus infoRepairStatus=new InfoRepairStatus();
		SQL repairStatusSql = SQL.begin().sql("select * from ct_info_repair_status where case_id=?",caseId).end();
	    Map repairStatus=JdbcTemplateEx.getInstance().findFirst(repairStatusSql);
	    if(repairStatus!=null){
	    	infoRepairStatus = (InfoRepairStatus)HibernateTemplateEx.getInstance().get(InfoRepairStatus.class, caseId);
	    }
	    else{
	    	infoRepairStatus.setCaseId(caseId);
	    	infoRepairStatus.setContractNo(contractNo);
	    }
	    infoRepairStatus.setStatus(status);
	    infoRepairStatus.setUpdateTime(DateUtils.getBusinessTimestamp("0001"));
	    infoRepairStatus.setUpdateUser(this.getUserId());
		HibernateTemplateEx.getInstance().save(infoRepairStatus);
		
		//案件信息表保存信息修复状态
		CaseSumNew casesum= (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		casesum.setRepairStatus(status);
		HibernateTemplateEx.getInstance().save(casesum);
//		final String currTaskId = request("taskId").stringValue();
//		RuTask task = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, currTaskId);
//		boolean isOutInfoRepair = TaskQueryHandler.PositionIsBelongTaskCategory(this.getPositionId(), task.getTaskCategoryId(), "SKIP_TRACE");
//		User user = (User) HibernateTemplateEx.getInstance().get(User.class, "SYSTEM");
//		SQL sql2 = SQL.begin().sql("	", caseId, currTaskId).end();
		
//		Map<?, ?> collectionMap = JdbcTemplateEx.getInstance().findFirst(sql2);
//		String[] reviewCodes = {"RR","RRP","RRC","RRO","RRS","RRI","RRN"};
//		List<String> closeCodesList = Arrays.asList(reviewCodes);
//		// 信息修复成功后发送短信至案件负责人
//		if (closeCodesList.contains(collectionMap.get("collectionCodeName"))) {
//			if ("A".equals(status) || "C".equals(status)) {
//				if (isOutInfoRepair) {
//					//1. 根据caseId去th_ru_task查找任务负责人
//					SQL sql = SQL.begin().sql("select user_id,task_id from th_ru_task  where case_id=? and task_category_id <> 'SKIP_TRACE' and closed_time is null and user_id is not null", caseId).end();
//					List<Map> list = JdbcTemplateEx.getInstance().find(sql);
//					Set<String> uniqueReceiverIds = new HashSet();
//					for (Object object : list) {
//						Map<?, ?> map = (Map<?, ?>) object;
//						String userId = map.get("user_id").toString();
//						String taskId = map.get("task_id").toString();
//						uniqueReceiverIds.add(userId);
//						
//						if(!uniqueReceiverIds.isEmpty()){
//							if (map != null) {
//								Message m = new Message();
//								m.setMessageTitle("信息修复提醒");
//								m.setSender(user);
//								m.setMessageBody("合同号："+ contractNo + "，车主姓名：" + casesum.getBusinessPartnerName() + "，日期：" + collectionMap.get("createTime").toString() + "，内容：" + collectionMap.get("userId") + (collectionMap.get("collectionComment")== null ? " " : collectionMap.get("collection_comment")));
//								m.setCreateTime(DateUtils.getSysTimestamp());
//								//adjust.g
//								MessageManager.getInstance().insertMessage("SYSTEM", uniqueReceiverIds,m);
//							}
//						}
//					}
//				}
//			}
			
//		}
		
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}
}
