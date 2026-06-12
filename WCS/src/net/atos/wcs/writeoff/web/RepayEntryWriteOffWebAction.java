package net.atos.wcs.writeoff.web;

import net.atos.wcs.writeoff.service.WriteoffSynService;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.core.web.DaoWebAction;
import workbench.functions.user.services.PositionHandler;

import java.util.Date;
import java.util.List;



import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryWriteOff;

public class RepayEntryWriteOffWebAction extends DaoWebAction{
	
	//查询需复核的还款记录
	public Object actQueryReview(){
//		boolean noRequery = request("noRequery").booleanValue(false);
//
//		if (noRequery) {
//			Pager pager = getPager();
//			if (pager != null) {
//				pager.refresh();
//				return finish();
//			}
//		}
//		
//		String express_user = "o.checkUser = ?";
//		String express_flag = " and o.entryFlag = ?";
//		String express_postion = " and o.positionId = ?";
//		SQL condition = SQL.begin().sql(express_user,this.getUserId()).sql(express_flag,"N").sql(express_postion,getPositionId()).end();
//		
//		//解决无记录时取不到模板类型的bug
//		String ctype = request("ctype").stringValue();
//		if (ctype != null) {
//			setTransientVar("ctype",ctype);
//		}
//		makePager(condition, true);
		
		SqlBuilder sb = SQL.begin();
		sb.sql("select rwo,csn.contractNo,csn.businessPartnerName from RepayEntryWriteOff rwo,CaseSumNew csn where rwo.caseId=csn.caseId");
		sb.sql(" and rwo.checkUser=?", this.getUserId());
		sb.sql(" and rwo.entryFlag = ?","N");
		sb.sql(" and rwo.positionId = ?",this.getPositionId());
		this.makePager(sb.end());
		this.loadDsMeta();
		return success();
	}
	
	//复核还款记录
	public Object actUpdRepay(){
		String entryId = request("entryId").stringValue();
		if(entryId!=null && !"".equals(entryId)){
			String []ids = entryId.split(",");
			Date date = DateUtils.getBusinessDate("0001");
			
			String str="";//待核销的entry_id
			for(int i = 0; i < ids.length; i++) {
				str=str+(i==0?"'"+ids[i]+"'":",'"+ids[i]+"'");
			}
			//查询待核销案件是否已费用减免审批
			SQL s=SQL.begin().sql(" SELECT COUNT ( bfw.CASE_ID) "
					+ " FROM BD_FEE_WAIVEOFF bfw,bd_repay_entry bre "
					+ " WHERE bfw.case_id = bre.case_id "
					+ " and bre.entry_id IN ("+str+") "
					+ " AND (bfw.IS_SYN != 'Y' or bfw.IS_SYN is null) "
					+ " AND NOT exists (SELECT 1 FROM BD_FEE_WAIVEOFF B WHERE B.ID= BFW.ID AND B.is_Approve ='1')"
					+ "AND bfw.CANCEL_STATUS is null "
					+ "AND bfw.waive_Amt>0 ").end();
			int num=JdbcTemplateEx.getInstance().findInt(s);
			
			//返回结果大于0说明该案件有未审批的费用减免
			if(num>0){
				this.setTransientVar("mes","mes");
				return actQueryReview();
			}

			WriteoffSynService writeoffSynService = new WriteoffSynService();
			for (int i = 0; i < ids.length; i++) {
				RepayEntryWriteOff rwo = (RepayEntryWriteOff)HibernateTemplateEx.getInstance().get(RepayEntryWriteOff.class, ids[i]);
				if(rwo!=null && !"".equals(rwo)){
					rwo.setCheckTime(date);
					rwo.setEntryFlag("P");
					HibernateTemplateEx.getInstance().update(rwo);
					writeoffSynService.synToRJL(rwo);
				}
			}
		}
		return success();
	}
	
	public Object actPreAdd(){
		String caseId = request("caseId").stringValue();
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		String contractNo = caseSum.getContractNo();
		List userList = PositionHandler.getInstance().findUsersByPosition(getPositionId());
		this.setTransientVar("userList", userList);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("type", "preAdd");
		return finish();
	}
	public Object actSave(){
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		Double repaymentAmt = request("repaymentAmt").doubleValue();
		String repaymentPnme = request("repaymentPnme").stringValue();
		String checkUser = request("checkUser").stringValue();
		String repaymenttype = request("repaymenttype").stringValue();
		String repaymentaccount = request("repaymentaccount").stringValue();
		String remark = request("remark").stringValue();
		remark = remark.replace("\n", "").replace("\r", "");
		String userId= this.getUserId();
		Date repayEntryTime =  request("repayEntryTime").dateValue();
		if(caseId!=null && !"".equals(caseId)){
			CaseSumNew cs = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			if("Y".equals(cs.getWriteOffFlag())){
				RepayEntryWriteOff rewo = new RepayEntryWriteOff();
				Date Crdate = new java.util.Date(); //让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
				Crdate =DateUtils.getBusinessDate("0001");
				rewo.setEntryTime(Crdate);
				rewo.setCaseId(caseId);
				rewo.setContractNo(contractNo);
				rewo.setUserId(userId);
				rewo.setCheckUser(checkUser);
				rewo.setRepaymentAmt(repaymentAmt);
				rewo.setRepaymentPnme(repaymentPnme);
				rewo.setRepaymenttype(repaymenttype);
				rewo.setRepaymentaccount(repaymentaccount);
				rewo.setEntryFlag("N");
				rewo.setPositionId(getPositionId());
				rewo.setRemark(remark);
				rewo.setRepayEntryTime(repayEntryTime);
				rewo.setIsSyn("N");
				HibernateTemplateEx.getInstance().save(rewo);
				HibernateTemplateEx.getInstance().flush();
				this.setTransientVar("caseId", caseId);
				this.setTransientVar("contractNo", contractNo);
				this.setTransientVar("type", "saved");
			}
		}
		return finish();
	}

	public Object actSingleSyn() {
		String id = request("id").stringValue();
		RepayEntryWriteOff rwo = (RepayEntryWriteOff)HibernateTemplateEx.getInstance().get(RepayEntryWriteOff.class, id);
		if(rwo != null){
			WriteoffSynService writeoffSynService = new WriteoffSynService();
			writeoffSynService.synToRJL(rwo);
			this.setTransientVar("ajaxString", rwo.getIsSyn());
		}

		return finish();
	}
}
