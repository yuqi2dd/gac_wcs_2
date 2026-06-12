package net.atos.wcs.accountEvent.web;
/**
 * 会计事件缓存单例
 */
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.accountEventCode.AccountEventCode;
import net.atos.wcs.entity.gl.GlBody;
import net.atos.wcs.entity.gl.GlHead;
import net.atos.wcs.entity.gl.GlView;
import net.atos.wcs.mandatoryColl.helper.MandatoryCollManaHandler;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.SchedulerService;
import workbench.utils.DateUtils;

public class AccEventCodeService implements java.io.Serializable{
	Logger logger = Logger.getLogger(AccEventCodeService.class);
	private static AccEventCodeService _inst;
	private static Object _obj = new Object();
	public static AccEventCodeService getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new AccEventCodeService();
			}
		}
		return _inst;
	}
	
	/**
	 * 从数据库中读取数据 
	 */
	public static Map getAccEventCodeDb()
	{
		Map map = new HashMap();
//		SQL eventCode = SQL.begin().sql("select o from AccountEventCode o").end();
// 		List spList = HibernateTemplateEx.getInstance().findByHQL(eventCode);
// 		if(spList!=null && spList.size()>0){
// 			for(int i=0;i<spList.size();i++){
// 				AccountEventCode ac = (AccountEventCode)spList.get(i);
// 		 		map.put(ac.getEventKey(), ac);
// 			}
// 		}
		SQL sql = SQL.begin().sql("select * from SM_ACCOUNT_EVENT_CODE").end();
		List spList = JdbcTemplateEx.getInstance().find(sql);
		if(spList!=null && spList.size()>0){
			for(int i=0;i<spList.size();i++){
				Map spMap = (Map) spList.get(i);
				AccountEventCode ac = new AccountEventCode();
				ac.setEventKey(spMap.get("EVENT_KEY").toString());
				ac.setAmountCode(spMap.get("AMOUNT_CODE").toString());
				ac.setAmountDec(spMap.get("AMOUNT_DEC").toString());
				ac.setMainEventType(spMap.get("MAIN_EVENT_TYPE").toString());
				ac.setMainEventDec(spMap.get("MAIN_EVENT_DEC").toString());
				ac.setSubEventDec(spMap.get("SUB_EVENT_DEC").toString());
				ac.setSubEventType(spMap.get("SUB_EVENT_TYPE").toString());
				map.put(spMap.get("EVENT_KEY").toString(), ac);
			}
		}
 		
 		return map;
	}
	
    /**
     *  产生会计事件
     * @param contractId   合同ID
     * @param currentDateTime  获取GlHead 
     * @param TransactionSequence  无可填空
     * @param accountAmount
     * @param eventkey    功能码   AccountEventCode 主键
     * @param paymentMode  无可填空
     */
	public  void glInterface(Long contractId,Date currentDateTime,String TransactionSequence,Double accountAmount,
			String eventkey,String paymentMode){
		GlView gv =  this.getGlView(contractId);
		AccountEventCode eventCode = AccEventCache.getInstance().getAccEventCodeCache(eventkey);
		if(gv!=null){
			GlHead gh = this.getGlHead(currentDateTime);
			GlBody gb = new GlBody();
			gb.setRecordType("02");
			Date bizDate = SchedulerService.getBizDate("0001");
			gb.setTransactionDate(bizDate);
			gb.setTransactionSequence(TransactionSequence);
			gb.setContractNumber(gv.getExternalContractNbr());
			gb.setContractStartDate(gv.getContractStartDte());
			gb.setCompanyCode("101");
			gb.setDealerCode(gv.getPmsDealerNbr());
			gb.setFinancialProductCode(gv.getFinancialProductId()+"");
			gb.setAutoCategoryLevelCode(gv.getAssetConditionCde());
			gb.setDuration(gv.getContractTrm()+"");
			gb.setBrandCode(gv.getAssetBrandCde());
			gb.setMainEventType(eventCode.getMainEventType());
			gb.setSubEventType(eventCode.getSubEventType());
			gb.setAmountcode(eventCode.getAmountCode());
			gb.setAccountingCurrency("RMB");
			gb.setAccountingAmount(accountAmount);
			//还款才有账号
			if("88902".equals(eventCode.getMainEventType())){
				gb.setBankAccountNumber(gv.getGsafcAccountNbr());
			}
			//撤销设置默认银行账号
			if("88903".equals(eventCode.getMainEventType())){
				gb.setBankAccountNumber(AccEventConstants.DEFAULT_BANK_ACCOUNT);
			}
			gb.setPaymentMode(paymentMode);
			gb.setOppositeBankAccountNumber(gv.getDdAccountNbr());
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
			gh.setTotalLinesCount(gh.getTotalLinesCount()+1);
			HibernateTemplateEx.getInstance().saveOrUpdate(gh);
			HibernateTemplateEx.getInstance().save(gb);
		}
	}
	
	
	/**
     *  批量中 --生成会计事件
     * @param contractId   合同ID
     * @param currentDateTime  获取GlHead 
     * @param TransactionSequence  无可填空
     * @param accountAmount
     * @param AccountEventCode    会计事件类
     * @param accountingAmount  金额
     * @param paymentMode  无可填空
     */
	public  void glInterfaceOfBatch(Long contractId,Date currentDateTime,String TransactionSequence,Double accountAmount,
			AccountEventCode eventCode,String paymentMode){
		GlView gv =  this.getGlView(contractId);
		if(gv!=null){
			GlHead gh = this.getGlHead(currentDateTime);
			GlBody gb = new GlBody();
			gb.setRecordType("02");
			Date bizDate = SchedulerService.getBizDate("0001");
			gb.setTransactionDate(bizDate);
			gb.setTransactionSequence(TransactionSequence);
			gb.setContractNumber(gv.getExternalContractNbr());
			gb.setContractStartDate(gv.getContractStartDte());
			gb.setCompanyCode("101");
			gb.setDealerCode(gv.getPmsDealerNbr());
			gb.setFinancialProductCode(gv.getFinancialProductId()+"");
			gb.setAutoCategoryLevelCode(gv.getAssetConditionCde());
			gb.setDuration(gv.getContractTrm()+"");
			gb.setBrandCode(gv.getAssetBrandCde());
			gb.setMainEventType(eventCode.getMainEventType());
			gb.setSubEventType(eventCode.getSubEventType());
			gb.setAmountcode(eventCode.getAmountCode());
			gb.setAccountingCurrency("RMB");
			gb.setAccountingAmount(accountAmount);
			//还款才有账号
			if("88902".equals(eventCode.getMainEventType())){
				gb.setBankAccountNumber(gv.getGsafcAccountNbr());
			}
			//撤销设置默认银行账号
			if("88903".equals(eventCode.getMainEventType())){
				gb.setBankAccountNumber(AccEventConstants.DEFAULT_BANK_ACCOUNT);
			}
			gb.setPaymentMode(paymentMode);
			gb.setOppositeBankAccountNumber(gv.getDdAccountNbr());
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
	
	public  GlView getGlView(Long contractId) throws HibernateException{
		String sqlView = "from GlView gv where gv.contractId = "+ contractId +"";
		List<GlView> viewList = HibernateTemplateEx.getInstance().find(sqlView);
		if(viewList!=null && viewList.size()>0){
			return viewList.get(0);
		}
		return null;
	}
	
	public  GlHead getGlHead(Date bizDate) throws HibernateException{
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
