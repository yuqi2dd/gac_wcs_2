package workbench.apps.cc.functions.cases.services;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.entities.constants.WfConstantsImpl;
import workbench.functions.sys.SysParamHandler;

public class CollectionCaseATransHandler extends EntityDao
{
	 /**
	 * 
	 */
	private static final long serialVersionUID = -8904639228692171620L;
	private static String localCurrency=null ;
	public static CollectionCaseATransHandler getInstance(){
		   if(BeanLoader.containsBean(CollectionCaseATransHandler.class)){
				return (CollectionCaseATransHandler)BeanLoader.getBean(CollectionCaseATransHandler.class);
		   }else{
				return new CollectionCaseATransHandler();
			}
	   }
	public static String getLocalCurrency(){
		if(localCurrency==null){
			localCurrency=SysParamHandler.getInstance().getLocalCurrencyCode();
			if(localCurrency==null){
				localCurrency="156";
			}
		}
		return localCurrency;
	}
	/**
	 * 以交易日
	 */
	public double getTransInAmount(Timestamp createTime,Timestamp commitDate,String caseID){
		SQL hql=SQL.begin().sql("select sum(t.corgcuramt*ce.exchangeRate) from Transaction t,CurrencyExchange ce where " ).
		sql("  t.account.caseId=?",caseID).
		sql(" and ce.fromCurrency=t.corgcurcde  and  ce.toCurrency='"+getLocalCurrency()+"'").
		sql(" and t.txnttxncde ").in(WfConstantsImpl.getProperty(CCaseConstants.PAYMENT_TRANSCODE).split(",")).
		sql(" and t.txnttxndte between ? and  ? ",createTime,commitDate).end();
	return	this.getHibernateTemplateEx().findDouble(hql,0);
//		SqlBuilder sqlBuilder = SQL.begin();
//
//		SQL sql = sqlBuilder
//				.sql(
//						"select sum(TXNTXNAMT) as amount from cm_trans t,c where TRANS_CODE_ID =?",
//						WfConstantsImpl.getProperty(CCaseConstants.PAYMENT_TRANSCODE)).sql(
//						" and TXNTPSTDTE between ?", createTime).sql(" and ?",
//						commitDate).sql(" and case_id =?", caseID).end();
//		Map map = getJdbcTemplate().queryForMap(sql.getText(),
//				sql.getParamsArray());
//		logger.info((Number) (map.get("AMOUNT")));
//		if (map.get("AMOUNT") != null) {
//			float f = ((Number) (map.get("AMOUNT"))).floatValue();
//			return f;
//		}
//		return 0;
		
	}
	/**
	 * 以入帐日
	 * @param createTime
	 * @param commitDate
	 * @param caseID
	 * @return
	 */
	public double getTransInAmountByPostAmt(Timestamp createTime,Timestamp commitDate,String caseID){
		/*SQL hql=SQL.begin().sql("select sum(t.txntxnamt*ce.exchangeRate) from Transaction t,CurrencyExchange ce where ").		
		sql(" t.account.caseId=?",caseID).
		sql(" and t.txnttxncde ").in(WfConstantsImpl.getProperty(CCaseConstants.PAYMENT_TRANSCODE).split(",")).
		sql(" and (t.txntpstdte between ? and  ? )",createTime,commitDate).
		sql(" and ce.fromCurrency=t.txntxncur and  ce.toCurrency='"+getLocalCurrency()+"' ").end();*/

		/*change by jayce
		 * 2010-7-19
		 * 交易信息中一些字段不再使用
		 * txntpstdte（入账日期）替换为txnttxndte（交易日期）
		 * txntxncur（入账货币）替换为account.acctcurr（账户上的货币）
		 */ 
		SQL hql=SQL.begin().sql("select sum(t.txntxnamt*ce.exchangeRate) from Transaction t,CurrencyExchange ce where ").		
		sql(" t.account.caseId=?",caseID).
		sql(" and t.txnttxncde ").in(WfConstantsImpl.getProperty(CCaseConstants.PAYMENT_TRANSCODE).split(",")).
		sql(" and (t.txnttxndte between ? and  ? )",createTime,commitDate).
		sql(" and ce.fromCurrency=t.account.acctcurr and ce.toCurrency='"+getLocalCurrency()+"' ").end();
		return	this.getHibernateTemplateEx().findDouble(hql,0);
	}

}
