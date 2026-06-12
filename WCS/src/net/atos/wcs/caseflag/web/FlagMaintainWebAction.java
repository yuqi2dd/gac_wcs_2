package net.atos.wcs.caseflag.web;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.task.helper.TaskHelper;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.caseflag.CaseFlag;
import net.atos.wcs.entity.caseflag.ClientGroupCode;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litbackinfo.Middlelitegation;
import net.atos.wcs.entity.litbackinfo.MiddlelitegationId;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.litiga.helper.LitigaFlagRecordHandler;
import net.atos.wcs.task.helper.TaskQueryHandler;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.WebContext;
import workbench.functions.quartznew.SchedulerService;
import workbench.utils.DateUtils;

public class FlagMaintainWebAction extends WebContext {
	private static final SQL CaseFlag = null;

	public Object actPreSetFlag() {
		List fraudCodeList = EnumLoader.getInstance()
				.loadByName("List", "fraudCodeList").getData();
		setTransientVar("fraudCodeList", fraudCodeList);

		List clientCodeList = EnumLoader.getInstance()
				.loadByName("List", "clientCodeList").getData();
		setTransientVar("clientCodeList", clientCodeList);

		List addrConCode = EnumLoader.getInstance()
				.loadByName("List", "addrConCode").getData();
		setTransientVar("addrConCode", addrConCode);

		List strawbuyerConCode = EnumLoader.getInstance()
				.loadByName("List", "strawbuyerConCode").getData();
		setTransientVar("strawbuyerConCode", strawbuyerConCode);

		List fieldConCode = EnumLoader.getInstance()
				.loadByName("List", "fieldConCode").getData();
		setTransientVar("fieldConCode", fieldConCode);

		List vehicleConCode = EnumLoader.getInstance()
				.loadByName("List", "vehicleConCode").getData();
		setTransientVar("vehicleConCode", vehicleConCode);

		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);

		SQL sqlFlag = SQL.begin().sql("select o from CaseFlag o where o.caseId = ? ", caseId).end();
		CaseFlag caseFlag = (CaseFlag) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag);
		
		SQL sqlFlag1=SQL.begin().sql("select o from CaseSumNew o where o.caseId = ? ", caseId).end();
		CaseSumNew caseSumNew=(CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag1);
		
		SQL wfSql = SQL.begin().sql("select NCA_WRITEOFF_FLAG from BD_WRITEOFFS w where w.WRITE_OFF_FLAG ='Y' and w.case_Id =?",caseId).end();
		List list = JdbcTemplateEx.getInstance().find(wfSql);
		String ncaWriteoffFlag="";
		if(list!=null && list.size()>0){
			Map map = (Map) list.get(0);
			ncaWriteoffFlag = map.get("NCA_WRITEOFF_FLAG")+"";
			this.setTransientVar("ncaWriteoffFlag", ncaWriteoffFlag);
		}
		String fraud_avl =caseSumNew.getFraudCode()==null?"N":"Y";
		String sensitive_avl=caseSumNew.getClientGroupCode()==null?"N":"Y";
		
		// 是否展示诉讼标识
		boolean isDisplay = TaskQueryHandler.isDisplayLitigaFlag(this.getPositionId());
		String editPower = isDisplay == true ? "Y" : "N";
		this.setTransientVar("CaseFlag", caseFlag);
		this.setTransientVar("fraudCode",caseSumNew.getFraudCode());
		this.setTransientVar("clientGroupCode",caseSumNew.getClientGroupCode());
		this.setTransientVar("collectionPauseFlag",caseSumNew.getCollectionPauseFlag());
		this.setTransientVar("fraud_avl", fraud_avl);
		this.setTransientVar("sensitive_avl", sensitive_avl);
		this.setTransientVar("manualRiskFlag", caseSumNew.getManualRiskFlag());
		this.setTransientVar("signJurisdictionFlag", caseSumNew.getSignJurisdictionFlag());
		this.setTransientVar("lostContactFlag", caseSumNew.getLostContactFlag());
		this.setTransientVar("odLBFlag", caseSumNew.getOdLBFlag());
		this.setTransientVar("editPower", editPower);
		this.setTransientVar("outsourceLitigaFlag", caseSumNew.getOutsourceLitigaFlag());
		this.setTransientVar("deathFlag", caseSumNew.getDeathFlag());
		this.setTransientVar("fromPage", request("fromPage").stringValue());
		
		return success();
	}

	public Object actSetFlag() {
		String seqId = request("seqId").stringValue();
		String caseId = request("caseId").stringValue();
		String homeAddr1FlagOn =request("homeaddr1_avl").stringValue()!=null?"Y":"N";
		String homeAddr1Flag = request("ha1").stringValue();
		String homeAddr2FlagOn = request("homeaddr2_avl").stringValue()!=null?"Y":"N";
		String homeAddr2Flag = request("ha2").stringValue();
		String homeAddr3FlagOn = request("homeaddr3_avl").stringValue()!=null?"Y":"N";
		String homeAddr3Flag = request("ha3").stringValue();
		String workAddr1FlagOn = request("workaddr1_avl").stringValue()!=null?"Y":"N";
		String workAddr1Flag = request("wa1").stringValue();
		String workAddr2FlagOn = request("workaddr2_avl").stringValue()!=null?"Y":"N";
		String workAddr2Flag = request("wa2").stringValue();
		String workAddr3FlagOn = request("workaddr3_avl").stringValue()!=null?"Y":"N";
		String workAddr3Flag = request("wa3").stringValue();
		String strawBuyerOn = request("sbcon_avl").stringValue()!=null?"Y":"N";
		String strawBuyer = request("strawbuyercon").stringValue();
		String fieldFlagOn = request("fieldcon_avl").stringValue()!=null?"Y":"N";
		String fieldFlag = request("fieldcon").stringValue();
		String vehicleFlagOn = request("vehicon_avl").stringValue()!=null?"Y":"N";
		String vehicleFlag = request("vehicon").stringValue();
		String gpsFlag = request("GPS").stringValue()!=null?"Y":"N";
		
		String clientGroupCode=request("sensitive_avl").stringValue()==null?null:request("clientcode").stringValue();
		
		
		String[] strArr = this.getRequest().getParameterValues("fraudcode");
		
		StringBuffer sb = new StringBuffer();
		if(strArr != null && strArr.length > 0){
			for(int i=0;i<strArr.length;i++){
				if(i>0){
					sb.append(",");
				}
				sb.append(strArr[i]);
			}
		}
		String fraudcodes = new String(sb);
		String fraudCode=request("fraud_avl").stringValue()==null?null: fraudcodes;
		
		String collectionPauseFlag=request("collectionPauseFlag").stringValue()!=null?"Y":"N";
		String ncaWriteoffFlag=request("ncaWriteoffFlag").stringValue()!=null?"Y":"N";
		String manualRiskFlag=request("manualRiskFlag").stringValue()!=null?"Y":"N";
		String signJurisdictionFlag=request("signJurisdictionFlag").stringValue()!=null?"Y":"N";
		String lostContactFlag=request("lostContactFlag").stringValue()!=null?"Y":"N";
		String outsourceLitigaFlag = request("outsourceLitigaFlag").stringValue()!=null?"Y":"N";
		String deathFlag = request("deathFlag").stringValue()!=null?"Y":"N";
		//String odLBFlag=request("odLBFlag").stringValue()!=null?"W":"N";
		//String odLBFlag=request("odLBFlag").stringValue();
		
		CaseFlag caseFlag = null;
		if (seqId != null && !seqId.equals("")) {
			caseFlag = (CaseFlag) HibernateTemplateEx.getInstance().get(
					CaseFlag.class, seqId);
		} else {
			caseFlag = new CaseFlag();
		}
		CaseSumNew caseSumNew=(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		if(outsourceLitigaFlag.equals(caseSumNew.getOutsourceLitigaFlag())){
			this.setTransientVar("type", "saved");
		}else{
			if("taskview".equals(request("fromPage").stringValue())){
				this.setTransientVar("type", "taskview");//"外包诉讼标识"变更时会触发任务队列的流转，需要重新刷新【任务处理】的任务列表
			}else if("caseview".equals(request("fromPage").stringValue())){
				this.setTransientVar("type", "caseview");//"外包诉讼标识"变更时会触发任务队列的流转，需要重新刷新【专员外包案件处理】的案件列表
			}else{
                this.setTransientVar("type", "saved");
            }

		}
		
		caseFlag.setCaseId(caseId);
		caseFlag.setHomeAddr1FlagOn(homeAddr1FlagOn);
		caseFlag.setHomeAddr1Flag(homeAddr1Flag);
		caseFlag.setHomeAddr2FlagOn(homeAddr2FlagOn);
		caseFlag.setHomeAddr2Flag(homeAddr2Flag);
		caseFlag.setHomeAddr3FlagOn(homeAddr3FlagOn);
		caseFlag.setHomeAddr3Flag(homeAddr3Flag);
		caseFlag.setWorkAddr1FlagOn(workAddr1FlagOn);
		caseFlag.setWorkAddr1Flag(workAddr1Flag);
		caseFlag.setWorkAddr2FlagOn(workAddr2FlagOn);
		caseFlag.setWorkAddr2Flag(workAddr2Flag);
		caseFlag.setWorkAddr3FlagOn(workAddr3FlagOn);
		caseFlag.setWorkAddr3Flag(workAddr3Flag);
		caseFlag.setStrawBuyerOn(strawBuyerOn);
		caseFlag.setStrawBuyer(strawBuyer);
		caseFlag.setFieldFlagOn(fieldFlagOn);
		caseFlag.setFieldFlag(fieldFlag);
		caseFlag.setVehicleFlagOn(vehicleFlagOn);
		caseFlag.setVehicleFlag(vehicleFlag);
		caseFlag.setGpsFlag(gpsFlag);
		
		caseSumNew.setFraudCode(fraudCode);
		caseSumNew.setClientGroupCode(clientGroupCode);
		caseSumNew.setCollectionPauseFlag(collectionPauseFlag);
		
		caseSumNew.setManualRiskFlag(manualRiskFlag);
		caseSumNew.setSignJurisdictionFlag(signJurisdictionFlag);
		caseSumNew.setLostContactFlag(lostContactFlag);
		caseSumNew.setOutsourceLitigaFlag(outsourceLitigaFlag);
		caseSumNew.setDeathFlag(deathFlag);
		if("Y".equals(outsourceLitigaFlag)){
			caseSumNew.setOutsourceLitigaType(CCaseConstants.OUT_LIT_TYPE_USER);
		}else{
			caseSumNew.setOutsourceLitigaType(CCaseConstants.OUT_LIT_TYPE_SYSTEM);
		}
		
		this.updateOdLBFlag(caseSumNew);
		/*
		if(!StringUtils.equalsIgnoreCase(caseSumNew.getOdLBFlag(), "Y")){
			if(StringUtils.isNotBlank(odLBFlag)){
		        caseSumNew.setOdLBFlag("W");
			}
			else{
				caseSumNew.setOdLBFlag("N");
			}
		}
		*/
		String hql = "from Writeoffs wo where wo.caseId = '"+ caseId +"' and wo.writeOffFlag='Y'";
		List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(hql);
		Writeoffs wf =null;
		if(woList!=null && woList.size()>0){
			wf = woList.get(0);
			wf.setNcaWriteoffFlag(ncaWriteoffFlag);
			wf.setNcaWriteoffDate(DateUtils.getBusinessDate("0001"));
			
			caseSumNew.setNcaWriteoffFlag(ncaWriteoffFlag);
		}
		
		updFlag(caseSumNew,caseFlag,wf);
		this.setTransientVar("redirect", this.request("REDIRECT_URL").stringValue());
		return success();
	}
	
	
	public void updFlag(final CaseSumNew csn,final CaseFlag cf,final Writeoffs wf) {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				
				HibernateTemplateEx.getInstance().update(csn);
				
				HibernateTemplateEx.getInstance().saveOrUpdate(cf);
				if(wf!=null){
					HibernateTemplateEx.getInstance().update(wf);
				}
				TaskHelper.reAssignPosition(csn);
				return null;
			}
		});
	}
	
	
	public Object actViewFlag() {
		String workAddr1Flag=null;
		String workAddr2Flag=null;
		String workAddr3Flag=null;
		String homeAddr1Flag=null;
		String homeAddr2Flag=null;
		String homeAddr3Flag=null;
		String fieldFlagIid=null;
		String strawBuyer=null;
		String vehicleFlag=null;
		String gpsFlag=null;
		String caseId = request("caseId").stringValue();
		SQL sqlFlag = SQL.begin().sql("select o from CaseFlag o where o.caseId = ? ", caseId).end();
		CaseFlag caseFlag = (CaseFlag) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag);
		
		if(caseFlag !=null){
			String workAddr1FlagId=caseFlag.getWorkAddr1Flag();
		if(workAddr1FlagId !=null){
			Map workAddr1FlagMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",workAddr1FlagId).end());
			if(workAddr1FlagMap!=null)
				workAddr1Flag=(String) workAddr1FlagMap.get("flag_desc");
		}
		
		String workAddr2FlagId=caseFlag.getWorkAddr2Flag();
		if(workAddr2FlagId !=null){
			Map workAddr2FlagMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",workAddr2FlagId).end());
			if(workAddr2FlagMap!=null)
			workAddr2Flag=(String) workAddr2FlagMap.get("flag_desc");
		}
		
		String workAddr3FlagId=caseFlag.getWorkAddr3Flag();
		if(workAddr3FlagId !=null){
		Map workAddr3FlagMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",workAddr3FlagId).end());
		if(workAddr3FlagMap!=null)
		workAddr3Flag=(String) workAddr3FlagMap.get("flag_desc");
		}
		
		String homeAddr1FlagId=caseFlag.getHomeAddr1Flag();
		if(homeAddr1FlagId !=null){
		Map homeAddr1FlagMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",homeAddr1FlagId).end());
		if(homeAddr1FlagMap!=null)
		homeAddr1Flag=(String) homeAddr1FlagMap.get("flag_desc");
		}
		
		String homeAddr2FlagId=caseFlag.getHomeAddr2Flag();
		if(homeAddr2FlagId !=null){
		Map homeAddr2FlagMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",homeAddr2FlagId).end());
		if(homeAddr2FlagMap!=null)
		homeAddr2Flag=(String) homeAddr2FlagMap.get("flag_desc");
		}
		
		String homeAddr3FlagId=caseFlag.getHomeAddr3Flag();
		if(homeAddr3FlagId !=null){
		Map homeAddr3FlagMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",homeAddr3FlagId).end());
		if(homeAddr3FlagMap!=null)
		homeAddr3Flag=(String) homeAddr3FlagMap.get("flag_desc");
		}
		
		String fieldFlagIidId=caseFlag.getFieldFlag();
		if(fieldFlagIidId !=null){
		Map fieldFlagIidMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",fieldFlagIidId).end());
		if(fieldFlagIidMap!=null)
		fieldFlagIid=(String) fieldFlagIidMap.get("flag_desc");
		}
		
		String strawBuyerId=caseFlag.getStrawBuyer();
		if(strawBuyerId !=null){
			Map strawBuyerMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",strawBuyerId).end());
			if(strawBuyerMap!=null)
				strawBuyer=(String) strawBuyerMap.get("flag_desc");
		}
		
		String vehicleFlagId=caseFlag.getVehicleFlag();
		if(vehicleFlagId !=null){
			Map vehicleFlagMap=JdbcTemplateEx.getInstance().findFirst(SQL.begin().sql("select flag_desc from CT_COLLECTION_FLAG c where c.flag_id=?",vehicleFlagId).end());
			if(vehicleFlagMap!=null)
				vehicleFlag=(String) vehicleFlagMap.get("flag_desc");
		}
		gpsFlag=caseFlag.getGpsFlag();
		}
		
		SQL wfSql = SQL.begin().sql("select NCA_WRITEOFF_FLAG from BD_WRITEOFFS w where w.case_Id =?",caseId).end();
		Map list = JdbcTemplateEx.getInstance().findFirst(wfSql);
		String ncaWriteoffFlag=null;
		if(list!=null)
			ncaWriteoffFlag = (String) list.get("NCA_WRITEOFF_FLAG");
		
		SQL sqlFlag1=SQL.begin().sql("select o from CaseSumNew o where o.caseId = ? ", caseId).end();
		CaseSumNew caseSumNew=(CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag1);
		
		String fraudCode=null;
		if(caseSumNew.getFraudCode() !=null){
			SQL sqlfraud2 = SQL.begin().sql("select FRAUD_NAME from CT_FRAUD where order_id is not null  and  fraud_id in ")
	                .sql(" (select column_value from table ( split (?))) ",caseSumNew.getFraudCode() ) 
	                .end(); 
			List fraudList = JdbcTemplateEx.getInstance().find(sqlfraud2);
			String fraudNames = "";
			if(fraudList != null && fraudList.size() > 0){
				for(int i =0;i<fraudList.size();i++){
					if(i>0){fraudNames+=";";}
					fraudNames+=(String) ((Map) fraudList.get(i)).get("FRAUD_NAME");
				}
			}
//		SQL sqlFlag2=SQL.begin().sql("select o from FraudFlag o where o.fraudId = ? ",caseSumNew.getFraudCode()).end();
//		FraudFlag fraudFlag=(FraudFlag) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag2);
		fraudCode=fraudNames;
		}
		String clientGroupCode=null;
		if(caseSumNew.getClientGroupCode() !=null){
		SQL sqlFlag3=SQL.begin().sql("select o from ClientGroupCode o where o.clientGroupId = ? ",caseSumNew.getClientGroupCode()).end();
		ClientGroupCode clientGroup= (ClientGroupCode) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag3);
		clientGroupCode=clientGroup.getClientGroupName();
		}
		
		this.setTransientVar("workAddr1Flag",workAddr1Flag);
		this.setTransientVar("workAddr2Flag",workAddr2Flag);
		this.setTransientVar("workAddr3Flag",workAddr3Flag);
		this.setTransientVar("homeAddr1Flag",homeAddr1Flag);
		this.setTransientVar("homeAddr2Flag",homeAddr2Flag);
		this.setTransientVar("homeAddr3Flag",homeAddr3Flag);
		this.setTransientVar("fieldFlagIid",fieldFlagIid);
		this.setTransientVar("strawBuyer",strawBuyer);
		this.setTransientVar("vehicleFlag",vehicleFlag);
		this.setTransientVar("fraudCode",fraudCode);
		this.setTransientVar("clientGroupCode",clientGroupCode);
		this.setTransientVar("collectionPauseFlag",caseSumNew.getCollectionPauseFlag());
		this.setTransientVar("manualRiskFlag", caseSumNew.getManualRiskFlag());
		this.setTransientVar("signJurisdictionFlag", caseSumNew.getSignJurisdictionFlag());
		this.setTransientVar("lostContactFlag", caseSumNew.getLostContactFlag());
		this.setTransientVar("gpsFlag",gpsFlag);
		this.setTransientVar("ncaWriteoffFlag", ncaWriteoffFlag);
		this.setTransientVar("litigaFlag", caseSumNew.getOdLBFlag());
		this.setTransientVar("mortageFlag", caseSumNew.getMortageFlag());
		this.setTransientVar("outsourceLitigaFlag", caseSumNew.getOutsourceLitigaFlag());
		this.setTransientVar("deathFlag", caseSumNew.getDeathFlag());
		return success();
	}
	
	/**
	 * 更新诉讼标识
	 */
	private void updateOdLBFlag(CaseSumNew caseSumNew){
		if(!StringUtils.equalsIgnoreCase(caseSumNew.getOdLBFlag(), "Y")){			
			String odLBFlag=request("odLBFlag").stringValue();
			
			if(StringUtils.isNotBlank(odLBFlag)){
				odLBFlag = "W";
			}
			else{
				odLBFlag = "N";
			}
			//记录诉讼维护标识记录
			LitigaFlagRecordHandler.getInstance().saveLitigaRecord(caseSumNew, odLBFlag, getUserId());
			
			if(!StringUtils.equalsIgnoreCase(caseSumNew.getOdLBFlag(), odLBFlag)){
				caseSumNew.setOdLBFlag(odLBFlag);
				
				Date bizDate = SchedulerService.getBizDate("0001");
				 //获取请求日期与时间
				 Date currentTime = new Date();
				 SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
				 SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
				 String currentDateTime=formatterTime.format(currentTime).toString().toLowerCase();
				 
				if(StringUtils.equalsIgnoreCase(caseSumNew.getOdLBFlag(), "W")){
					// 参考CmsLitigationBackAutoJob.run
					Middlelitegation middleLitigation=new Middlelitegation();
					middleLitigation.setCaseId(caseSumNew.getCaseId());
					//获取seq
					SQL sqlSeq = SQL.begin()
					.sql("SELECT SEQ_MIDDLELITEGATION.NEXTVAL FROM dual").end();
					List listSEQ = JdbcTemplateEx.getInstance().find(sqlSeq);
					Map map = (Map) listSEQ.get(0);
					long seq = Long.valueOf(map.get("NEXTVAL").toString());
					
					MiddlelitegationId id=new MiddlelitegationId();
					id.setContractno(caseSumNew.getContractNo());
					id.setSeqno(seq);
					
					middleLitigation.setId(id);
					
					SQL moneySql= SQL.begin().sql("select pld.arbitration_money from pm_litiga_detail pld where pld.case_id= '"+caseSumNew.getCaseId()+"'" ).end();
					List moneyList = JdbcTemplateEx.getInstance().find(moneySql);
					String arbitrationMoney="";
					if(moneyList!=null&&moneyList.size()>0){
							Map moneyMap=(Map) moneyList.get(0);
							arbitrationMoney=moneyMap.get("arbitration_money")+"";
					}
					//判断仲裁标的额是否为空，若为空则取剩余金额总计
					DecimalFormat df = new DecimalFormat("#.00");
					if(arbitrationMoney==null||"".equals(arbitrationMoney)||"null".equals(arbitrationMoney)){
						String residueTotalAmt=caseSumNew.getResidueTotalAmt() +"";
						if(residueTotalAmt==null||"".equals(residueTotalAmt)||"null".equals(residueTotalAmt)){
							middleLitigation.setPetitionamount(0d);
						}else{
							df.format(Double.parseDouble(residueTotalAmt));
							middleLitigation.setPetitionamount(Double.parseDouble(	df.format(Double.parseDouble(residueTotalAmt))));
						}
					}else{
						
						middleLitigation.setPetitionamount(Double.parseDouble(	df.format(Double.parseDouble(arbitrationMoney))));
					}
					middleLitigation.setBprole("00003");
					middleLitigation.setRequesttype("O");
					
					
					//获取当前用户账户
					 String userId="WCS";
					 String userName="WCS";
					 String requestStatus="2";
					 String message="";
					 
					 middleLitigation.setRequestime(currentDateTime);
					 middleLitigation.setRequestdate(formatterDate.format(bizDate).toString());
					 middleLitigation.setRequestuserid(userId);
					 middleLitigation.setReqeustusername(userName);
					 middleLitigation.setRequeststatus(requestStatus);
					 middleLitigation.setMessage(message);
					 //往中间库插入数据
					 String sqlMiddleStr = "insert into BD_MIDDLELITEGATION (SEQNO,CONTRACTNO,BPROLE,PETITIONAMOUNT," +
						"REQUESTTYPE,REQUESTDATE,REQUESTIME,REQUESTUSERID,REQEUSTUSERNAME,REQUESTSTATUS,MESSAGE,SEND_STATUS" +
						") values " +
						"('"+middleLitigation.getId().getSeqno()+"','"+middleLitigation.getId().getContractno()
						+"','"+ middleLitigation.getBprole() +"',"+ middleLitigation.getPetitionamount() +",'"+ middleLitigation.getRequesttype() +"',"
						+ middleLitigation.getRequestdate() +","+ middleLitigation.getRequestime() +",'"+ middleLitigation.getRequestuserid()
						+"','"+ middleLitigation.getReqeustusername() +"','"+ middleLitigation.getRequeststatus() +"','"+ middleLitigation.getMessage()
						+"','N')";
					 JdbcTemplateEx.getInstance().execute(sqlMiddleStr);
				}
				else if(StringUtils.equalsIgnoreCase(caseSumNew.getOdLBFlag(), "N")){					
					String sqlMiddleStr = "delete from BD_MIDDLELITEGATION where CONTRACTNO='"+caseSumNew.getContractNo()
							+ "' and REQUESTDATE='"+formatterDate.format(bizDate).toString() +"'";
					JdbcTemplateEx.getInstance().execute(sqlMiddleStr);
				}
			}			
		}
	}
}
