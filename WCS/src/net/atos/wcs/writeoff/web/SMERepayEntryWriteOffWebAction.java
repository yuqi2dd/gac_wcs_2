package net.atos.wcs.writeoff.web;

import java.util.Date;
import java.util.List;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryWriteOff;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.DateUtils;

public class SMERepayEntryWriteOffWebAction extends DaoWebAction{
	
	//查询需复核的还款记录
	public Object actQueryReview(){
		
		SqlBuilder sb = SQL.begin();
		sb.sql("select rwo,csn.contractNo,csn.businessPartnerName from RepayEntryWriteOff rwo,CaseSumNew csn where rwo.caseId=csn.caseId");
		sb.sql(" and rwo.checkUser=?", this.getUserId());
		sb.sql(" and rwo.entryFlag = ?","N");
		sb.sql(" and csn.smeFlag = ?","Y");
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
			for (int i = 0; i < ids.length; i++) {
				RepayEntryWriteOff rwo = (RepayEntryWriteOff)HibernateTemplateEx.getInstance().get(RepayEntryWriteOff.class, ids[i]);
				if(rwo!=null && !"".equals(rwo)){
					rwo.setCheckTime(date);
					rwo.setEntryFlag("P");
					HibernateTemplateEx.getInstance().update(rwo);
				}
			}
		}
		return success();
	}
	
	public Object actPreAdd(){
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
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
		String userId= this.getUserId();
		Date repayEntryTime =  request("repayEntryTime").dateValue();
		if(caseId!=null && !"".equals(caseId)){
			//根据caseid和合同号查询汇总信息
			SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId)
					.sql(" and contractNo=?",contractNo).end();
			ContractSum cs = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
			if("Y".equals(cs.getWriteOffFlag())){
				RepayEntryWriteOff rewo = new RepayEntryWriteOff();
				Date Crdate = DateUtils.getBusinessDate("0001");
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

}
