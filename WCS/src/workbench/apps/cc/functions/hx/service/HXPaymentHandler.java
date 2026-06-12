package workbench.apps.cc.functions.hx.service;


import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import workbench.app.cc.entities.hx.HXPaymentPriSetting;
import workbench.apps.cc.functions.hx.HxConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class HXPaymentHandler extends EntityDao implements HxConstants{
	/**
	 * 
	 */
	private static final long serialVersionUID = -2522282647936372313L;

	public static HXPaymentHandler getInstance() {
		if (BeanLoader.containsBean(HXPaymentHandler.class))
			return (HXPaymentHandler) BeanLoader
					.getBean(HXPaymentHandler.class);
		else
			return new HXPaymentHandler();
	}

	/*
	 * 取得所有核销还款交易
	 */
	public List getAllPaymentTrans(Date bizDate) {
		SQL sql = SQL.begin().sql("select a.acct_entity_id as acctEntityId,sum(TXNTXNAMT) as payAmount from cm_transaction a,cm_hx_account hx")
							.sql(" where a.create_date = ?",bizDate)
							.sql(" and a.TXNTTXNCDE in('8200','8400','8600','8800') ")//没有消费
							.sql(" and hx.acct_entity_id=a.acct_entity_id")
							.sql(" group by a.acct_entity_id")
							.end();
		List payments = this.getJdbcTemplate().find(sql);
		return payments;
	}


	public void saveHxAccountToTempTable(String bizDate){
	
	
		long time1 = System.currentTimeMillis();
		
		SQL sql = SQL.begin().sql("delete from cm_hx_account_temp").end();
		JdbcTemplateEx.getInstance().update(sql);
		
		String sqls = "insert into cm_hx_account_temp " +
		"select HX_SEQ, ACCT_ENTITY_ID,  HX_PRINCIPAL " +
		" , HX_BEGIN_INTEREST, HX_BEGIN_FEE, HX_AFTER_INTEREST, HX_AFTER_FEE  , LAWER_FEE, '" + bizDate +
		"' from  CM_HX_ACCOUNT " +
		" where acct_entity_id in (" +
		" select hx.acct_entity_id  from cm_hx_account hx , cm_transaction tx " +
		" where tx.create_date = '" + bizDate + "' " +
		" and hx.acct_entity_id = tx.acct_entity_id) ";
		logger.debug(sqls);
		JdbcTemplateEx.getInstance().execute(sqls);
		
		logger.debug(" insert cost time:" + (System.currentTimeMillis() - time1));
	}
	
	public void recoverHxAccount(String bizDate){
	    long name = System.currentTimeMillis();
		String recoverHxAccount = "update cm_hx_account a set (HX_PRINCIPAL, HX_BEGIN_INTEREST, HX_BEGIN_FEE, HX_AFTER_INTEREST, HX_AFTER_FEE, LAWER_FEE) " +
		             " = ( select HX_PRINCIPAL, HX_BEGIN_INTEREST, HX_BEGIN_FEE, HX_AFTER_INTEREST, HX_AFTER_FEE, LAWER_FEE " +
		             "from  cm_hx_account_temp b where a.hx_seq = b.hx_seq  and b.create_date ='" +bizDate + "') " +
		             "where  hx_seq in (select hx_seq from cm_hx_account_temp temp where temp.create_date = '" + bizDate + "') ";
		logger.debug(recoverHxAccount);
		JdbcTemplateEx.getInstance().execute(recoverHxAccount);
		logger.debug("update cost time:" + (System.currentTimeMillis() - name));
	}
	
	/*
	 * 获取冲账优先级
	 */
	public Map getPaymentPri() {
		String sql = "from HXPaymentPriSetting o ";
		SQL hql = SQL.begin().sql(sql).end();
		HXPaymentPriSetting hp = (HXPaymentPriSetting) this
				.getHibernateTemplateEx().findOneByHql(hql);
		
		Map map = new TreeMap();
		map.put(hp.getHxPrincipal(),HxConstants.PAY_PRINCIPAL);
		map.put(hp.getHxBeginFee(),HxConstants.PAY_BEGIN_FEE);
		map.put(hp.getHxAfterFee(),HxConstants.PAY_AFTER_FEE);
		map.put(hp.getHxBeginInterest(),HxConstants.PAY_BEGIN_INTEREST);
		map.put(hp.getHxAfterInterest(),HxConstants.PAY_AFTER_INTEREST);
		
		
		return map;
	}

	/*
	 * 遍历还款交易，进行冲账
	 */
//	public void doPaymentAction(Date bizDate) {
//		// 所有还款交易
//		List allTrans = this.getAllPaymentTrans(bizDate);
//		// 获取冲账优先级
//		HXPaymentPriSetting hXPaymentPriSetting = this.getPaymentPri();
//		List sortList = new ArrayList();
//		sortList.add(String.valueOf(hXPaymentPriSetting.getHxPrincipal())
//				.toString()
//				+ HXConstants.PAY_PRINCIPAL);
//		sortList.add(String.valueOf(hXPaymentPriSetting.getHxBeginInterest())
//				.toString()
//				+ HXConstants.PAY_BEGIN_INTEREST);
//		sortList.add(String.valueOf(hXPaymentPriSetting.getHxBeginFee())
//				.toString()
//				+ HXConstants.PAY_BEGIN_FEE);
//		sortList.add(String.valueOf(hXPaymentPriSetting.getHxAfterInterest())
//				.toString()
//				+ HXConstants.PAY_AFTER_INTEREST);
//		sortList.add(String.valueOf(hXPaymentPriSetting.getHxAfterFee())
//				.toString()
//				+ HXConstants.PAY_AFTER_FEE);
//		Collections.sort(sortList);
//
//		BigDecimal zeroBigDecimal = new BigDecimal("0.00");
//		if (allTrans != null && allTrans.size() != 0) {
//			for (Iterator iter = allTrans.iterator(); iter.hasNext();) {
//				Map item = (Map) iter.next();
//				BigDecimal payAccAmt = (BigDecimal) item.get("TXNTXNAMT");
//				if (item.get("ACCT_ENTITY_ID") != null) {
//					/*
//					 * String sql = " from " + HxAccount.class.getName() + " o
//					 * where o.acctEntityId='" +
//					 * item.get("ACCT_ENTITY_ID").toString() + "'"; SQL hql =
//					 * SQL.begin().sql(sql).end(); HxAccount hxAccount =
//					 * (HxAccount) this
//					 * .getHibernateTemplateEx().findOneByHql(hql);
//					 */
//					HxAccount hxAccount = HXEntityHandler.getInstance()
//							.getHxAccountByAccountEntityID(
//									item.get("ACCT_ENTITY_ID").toString());
//					HxAccount oldHxAccount = new HxAccount();
//					oldHxAccount = hxAccount.clone(hxAccount);
//
//					for (int i = 0; i < sortList.size(); i++) {
//						String strTmp = sortList.get(i).toString();
//						if (strTmp.substring(1, 3).equals(
//								HXConstants.PAY_PRINCIPAL)) {
//							if (payAccAmt.subtract(hxAccount.getHxPrincipal())
//									.compareTo(zeroBigDecimal) == 1) {
//								hxAccount.setHxPrincipal(zeroBigDecimal);
//								payAccAmt = payAccAmt.subtract(hxAccount
//										.getHxPrincipal());
//							} else {
//								hxAccount.setHxPrincipal(hxAccount
//										.getHxPrincipal().subtract(payAccAmt));
//								break;
//							}
//
//						} else if (strTmp.substring(1, 3).equals(
//								HXConstants.PAY_BEGIN_INTEREST)) {
//							if (payAccAmt.subtract(
//									hxAccount.getHxBeginInterest()).compareTo(
//									zeroBigDecimal) == 1) {
//								hxAccount.setHxBeginInterest(zeroBigDecimal);
//								payAccAmt = payAccAmt.subtract(hxAccount
//										.getHxBeginInterest());
//							} else {
//								hxAccount.setHxBeginInterest(hxAccount
//										.getHxBeginInterest().subtract(
//												payAccAmt));
//								break;
//							}
//
//						} else if (strTmp.substring(1, 3).equals(
//								HXConstants.PAY_BEGIN_FEE)) {
//							if (payAccAmt.subtract(hxAccount.getHxBeginFee())
//									.compareTo(zeroBigDecimal) == 1) {
//								hxAccount.setHxBeginFee(zeroBigDecimal);
//								payAccAmt = payAccAmt.subtract(hxAccount
//										.getHxBeginFee());
//							} else {
//								hxAccount.setHxBeginFee(hxAccount
//										.getHxBeginFee().subtract(payAccAmt));
//								break;
//							}
//
//						} else if (strTmp.substring(1, 3).equals(
//								HXConstants.PAY_AFTER_INTEREST)) {
//							if (payAccAmt.subtract(
//									hxAccount.getHxAfterInterest()).compareTo(
//									zeroBigDecimal) == 1) {
//								hxAccount.setHxAfterInterest(zeroBigDecimal);
//								payAccAmt = payAccAmt.subtract(hxAccount
//										.getHxAfterInterest());
//							} else {
//								hxAccount.setHxAfterInterest(hxAccount
//										.getHxAfterInterest().subtract(
//												payAccAmt));
//								break;
//							}
//
//						} else if (strTmp.substring(1, 3).equals(
//								HXConstants.PAY_AFTER_FEE)) {
//							if (payAccAmt.subtract(hxAccount.getHxAfterFee())
//									.compareTo(zeroBigDecimal) == 1) {
//								hxAccount.setHxAfterFee(zeroBigDecimal);
//								payAccAmt = payAccAmt.subtract(hxAccount
//										.getHxAfterFee());
//							} else {
//								hxAccount.setHxAfterFee(hxAccount
//										.getHxAfterFee().subtract(payAccAmt));
//								break;
//							}
//
//						}
//					}// for
//					// Trace modified value
//					try {
//						HXEntityHandler.getInstance()
//								.traceModifyEntity(oldHxAccount, hxAccount,
//										"HxPaymentJob",
//										HXConstants.Transaction_Payment,
//										"HxPaymentJob");
//					} catch (Exception ex) {
//
//					}
//
//				}
//			}
//		}
//
//	}

	
}
