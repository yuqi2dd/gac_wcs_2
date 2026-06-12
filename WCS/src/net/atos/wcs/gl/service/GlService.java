package net.atos.wcs.gl.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.accountEvent.web.AccEventConstants;
import net.atos.wcs.entity.gl.GlBody;
import net.atos.wcs.entity.gl.GlHead;
import net.atos.wcs.entity.gl.GlView;
import net.atos.wcs.writeoff.bean.GlSendBean;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.entities.constants.WfConstantsImpl;
import workbench.functions.quartznew.SchedulerService;
import workbench.utils.DateUtils;

/**
 * @author jiahui wang
 *	GL接口调用
 */

public class GlService{
	
	protected WfConstantsImpl wfConstants=WfConstantsImpl.getInstance();
	
	Logger logger = Logger.getLogger(GlService.class);
	
	/*
	 *  GL发送接口方法
	 */
	public void glInterface(GlHead gh,GlSendBean glBean,GlView gv){
	
		GlBody gb = new GlBody();
		gb.setRecordType("02");
		Date bizDate = SchedulerService.getBizDate("0001");
		gb.setTransactionDate(bizDate);
		gb.setTransactionSequence(glBean.getTransactionSequence());
		gb.setContractNumber(gv.getExternalContractNbr());
		gb.setContractStartDate(gv.getContractStartDte());
		gb.setCompanyCode("101");
		gb.setDealerCode(gv.getPmsDealerNbr());
		gb.setFinancialProductCode(gv.getFinancialProductId()+"");
		gb.setAutoCategoryLevelCode(gv.getAssetConditionCde());
		gb.setDuration(gv.getContractTrm()+"");
		gb.setBrandCode(gv.getAssetBrandCde());
		gb.setMainEventType(glBean.getMainEventType());
		gb.setSubEventType(glBean.getSubEventType());
		gb.setAmountcode(glBean.getAmountCode());
		gb.setAccountingCurrency("RMB");
		gb.setAccountingAmount(glBean.getAccountAmount());
		//还款才有账号
		if("88902".equals(glBean.getMainEventType())){
			gb.setBankAccountNumber(gv.getGsafcAccountNbr());
		}
		//撤销设置默认银行账号
		if("88903".equals(glBean.getMainEventType())){
			gb.setBankAccountNumber(AccEventConstants.DEFAULT_BANK_ACCOUNT);
		}
			
		gb.setPaymentMode(glBean.getPaymentMode());
		gb.setOppositeBankAccountNumber(gv.getDdAccountNbr());

		//#TODO 判断状态
		int contractStatus = 3;
		Date contractDate = gv.getContractEndDte();
		if("Y".equals(gv.getRepossStatus())){
			contractStatus = 6;
		}else if("P".equals(gv.getRepossStatus())){
			contractStatus = 7;
		}else if(contractDate!=null){
			Date currentDate = DateUtils.getSysDate();
			int days = daysBetween(contractDate,currentDate);
			if(days<0){
				contractStatus = 4;
			}else if(days==0){
				contractStatus = 5;
			}
		}
		gb.setContractStatus(contractStatus+"");
		gb.setLoanClassification(gv.getLoanClassificationCde());
		if("Y".equals(gv.getJlFlag())){
			double accountingAmount = gb.getAccountingAmount().doubleValue();
			Map jlEventCode = EnumLoader.getInstance().loadByName("jlAccountEventCode").getDataMap();
			String gsafcEventCode = jlEventCode.get(gb.getMainEventType()+"_"+gb.getSubEventType()+"_"+gb.getAmountcode()).toString().split("_")[0];
			String bankEventCode = jlEventCode.get(gb.getMainEventType()+"_"+gb.getSubEventType()+"_"+gb.getAmountcode()).toString().split("_")[1];
			//广汽汇理会计入账
			gb.setAmountcode(gsafcEventCode);
			gb.setAccountingAmount(accountingAmount*(1-gv.getJntFincShrgPcnt().doubleValue()*0.01));
			HibernateTemplateEx.getInstance().save(gb);
			if("null".equals(bankEventCode)){//除了“收款”和“收款撤销”以为，其他的业务场景只需对属于广汽汇理部分的资金进行重新计算并记录，无需记录属于联合贷银行部分的资金
				gh.setTotalLinesCount(gh.getTotalLinesCount()+1);
			}else{
				//合同银行会计入账
				GlBody gb_bank = new GlBody();
				gb_bank.copyFrom(gb);
				gb_bank.setId(null);
				gb_bank.setAmountcode(bankEventCode);
				gb_bank.setAccountingAmount(accountingAmount*gv.getJntFincShrgPcnt().doubleValue()*0.01);
				HibernateTemplateEx.getInstance().save(gb_bank);
				gh.setTotalLinesCount(gh.getTotalLinesCount()+2);
			}
			HibernateTemplateEx.getInstance().saveOrUpdate(gh);
		}else{
			gh.setTotalLinesCount(gh.getTotalLinesCount()+1);
			HibernateTemplateEx.getInstance().saveOrUpdate(gh);
			HibernateTemplateEx.getInstance().save(gb);
		}
	}
	
	public static int daysBetween(Date date1,Date date2){
        long time1 = date1.getTime();
        long time2 = date2.getTime();
        long between_days=(time2-time1)/(1000*3600*24);  
        return Integer.parseInt(String.valueOf(between_days));         
    }    
	
	public GlView getGlView(Long contractId) throws HibernateException{
		String sqlView = "from GlView gv where gv.contractId = "+ contractId +"";
		List<GlView> viewList = HibernateTemplateEx.getInstance().find(sqlView);
		if(viewList!=null && viewList.size()>0){
			return viewList.get(0);
		}
		return null;
	}
	
	public GlHead getGlHead(Date bizDate) throws HibernateException{
		String strDate = DateUtils.format(bizDate, "yyyy-MM-dd");
		String sqlHead = "from GlHead gh WHERE to_char(gh.transactionDate, 'yyyy-mm-dd') ='"+ strDate +"'";
		List<GlHead> headList = HibernateTemplateEx.getInstance().find(sqlHead);
		GlHead gh = null;
		if(headList!=null && headList.size()>0){
			gh = headList.get(0);
		}else{
			gh = new GlHead();
			gh.setRecordType("01");
			gh.setTotalLinesCount(0);
			gh.setTransactionDate(bizDate);
			gh.setFilecode("90");
		}
		return gh;
	}
}
