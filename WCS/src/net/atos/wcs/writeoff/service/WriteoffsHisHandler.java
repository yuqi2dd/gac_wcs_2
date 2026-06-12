package net.atos.wcs.writeoff.service;

import org.apache.log4j.Logger;

import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.waiveOff.FeeWaiveoff;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoff.WriteoffsHis;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmt;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmtHis;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;

/**
 * @author Challenger
 * @Date 2015-06-25
 */
public class WriteoffsHisHandler {
	private static WriteoffsHisHandler writeoffsHisHandler = null;
	static Logger logger = Logger.getLogger(WriteoffsHisHandler.class);
	public static WriteoffsHisHandler getInstance() {
		if (writeoffsHisHandler == null) {
			writeoffsHisHandler = new WriteoffsHisHandler();
		}
		return writeoffsHisHandler;
	}

	/**
	 * @减免申请审批成功且同步成功后
	 * @保存减免前信息到核销记录历史表中
	 * 
	 * @param waiveOff
	 * @param userId
	 * @return
	 */
	/*public boolean saveWaiveOffWriteoffsHis(FeeWaiveoff waiveOff, String userId) {
		try {
			SQL hql = new SQL("from Writeoffs where caseId = '" + waiveOff.getCaseId() + "'");
			Writeoffs writeoffs = (Writeoffs) HibernateTemplateEx.getInstance().findOneByHql(hql);
			WriteoffsHis writeoffsHis = new WriteoffsHis(writeoffs, userId, "1", waiveOff.getId());

			hql = new SQL("from CaseSumNew where caseId = '" + waiveOff.getCaseId() + "'");
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(hql);
			writeoffsHis.setOverdueDD(caseSum.getOverdueDD());

			EntityManager.getInstance().saveOrUpdate(writeoffsHis);
		} catch (Exception e) {
			logger.error("出现异常："+e.getMessage(),e);
			return false;
		}

		return true;
	}*/

	public boolean saveWaiveOffWriteoffsHis(FeeWaiveoff waiveOff, String userId, String contractno, double packagePrincipal, double packageInterest, double packageCharge,
			double wcsInterest, double wcsCharge, long contractId) {
		try {
			Writeoffs writeoffs = new Writeoffs();
			writeoffs.setCaseId(waiveOff.getCaseId());
			writeoffs.setContractno(contractno);
			writeoffs.setPackagePrincipal(packagePrincipal);
			writeoffs.setPackageInterest(packageInterest);
			writeoffs.setPackageCharge(packageCharge);
			writeoffs.setWcsInterest(wcsInterest);
			writeoffs.setWcsCharge(wcsCharge);
			writeoffs.setContractId(contractId);

			WriteoffsHis writeoffsHis = new WriteoffsHis(writeoffs, userId, "1", waiveOff.getId());

			// 设置逾期日期
			SQL hql = new SQL("from CaseSumNew where caseId = '" + waiveOff.getCaseId() + "'");
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(hql);
			writeoffsHis.setOverdueDD(caseSum.getOverdueDD());
			HibernateTemplateEx.getInstance().saveOrUpdate(writeoffsHis);
			saveRepayWriteoffsAmtHis(writeoffs, writeoffsHis,waiveOff.getCaseId(), userId,waiveOff.getId());
		} catch (Exception e) {
			logger.error("出现异常："+e.getMessage(),e);
			return false;
		}

		return true;
	}

	/**
	 * @入账申请审批成功且同步成功后
	 * @保存入账前信息到核销记录历史表中
	 * 
	 * @param caseId
	 * @param userId
	 * @return
	 */
	/*public boolean saveRepayWriteoffsHis(String caseId, final String userId, final String entryId) {
		
		try {
			SQL hql = new SQL("from Writeoffs where caseId = '" + caseId + "'");
			Writeoffs writeoffs = (Writeoffs) HibernateTemplateEx.getInstance().findOneByHql(hql);

			WriteoffsHis writeoffsHis = new WriteoffsHis(writeoffs, userId, "2", entryId);
			EntityManager.getInstance().saveOrUpdate(writeoffsHis);//保存核销记录历史
			saveRepayWriteoffsAmtHis(writeoffs, writeoffsHis,writeoffs.getCaseId(), userId,entryId);//保存核销金额明细记录历史
		} catch (Exception e) {
			logger.error("出现异常："+e.getMessage(),e);
			return false;
		}

		return true;
	}*/
	
	

	/**
	 * @入账申请审批成功且同步成功后
	 * @保存入账前信息到核销记录历史表中
	 * @param caseId
	 * @param userId
	 * @param entryId
	 * @param writeoffs
	 * @return
	 */
	public boolean saveRepayWriteoffsHis(String caseId, String userId,String entryId, String contractno, double packagePrincipal, double packageInterest, double packageCharge,
			double wcsInterest, double wcsCharge, long contractId) {
		try {
			Writeoffs writeoffs = new Writeoffs();
			writeoffs.setCaseId(caseId);
			writeoffs.setContractno(contractno);
			writeoffs.setPackagePrincipal(packagePrincipal);
			writeoffs.setPackageInterest(packageInterest);
			writeoffs.setPackageCharge(packageCharge);
			writeoffs.setWcsInterest(wcsInterest);
			writeoffs.setWcsCharge(wcsCharge);
			writeoffs.setContractId(contractId);

			WriteoffsHis writeoffsHis = new WriteoffsHis(writeoffs, userId, "2", entryId);

//			SQL hql = new SQL("from CaseSumNew where caseId = '" + writeoffs.getCaseId() + "'");
//			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(hql);
			ContractSum contractSum = ContractSumHander.getInstance().getContractSumByNo(writeoffs.getContractno());
			writeoffsHis.setOverdueDD(contractSum.getOverdueDD());
			HibernateTemplateEx.getInstance().saveOrUpdate(writeoffsHis);
			saveRepayWriteoffsAmtHis(writeoffs, writeoffsHis,writeoffs.getCaseId(), userId,entryId);//保存核销金额明细记录历史
		} catch (Exception e) {
			logger.error("出现异常："+e.getMessage(),e);
			return false;
		}

		return true;
	}
	
	/**
	 * @入账申请审批成功且同步成功后
	 * @保存入账前金额明细信息到核销记录历史表中
	 * 
	 * @param writeoffs	核销表
	 * @param writeoffsHis 核销历史记录
	 * @param caseId  案件号
	 * @param userId  操作人
	 * @param entryId 入账ID
	 * @return
	 */
	public void saveRepayWriteoffsAmtHis(Writeoffs writeoffs,WriteoffsHis writeoffsHis,String caseId, String userId, String entryId) {
		try {
			
			//WriteoffAmt writeoffamt = (WriteoffAmt) HibernateTemplateEx.getInstance().get(WriteoffAmt.class, caseId);

			WriteoffAmt writeoffamt = BatchWrireoffHandler.getInstance().getWriteoffAmtByContractNo(writeoffs.getCaseId(), writeoffs.getContractno());
			WriteoffAmtHis writeoffsAmtHis = new WriteoffAmtHis(writeoffs,writeoffsHis,writeoffamt, userId, "2", entryId);
			HibernateTemplateEx.getInstance().saveOrUpdate(writeoffsAmtHis);
		} catch (Exception e) {
			logger.error("出现异常："+e.getMessage(),e);
		}

	}
	/**
	 * @撤销还款金额明细记录
	 * @param hisIdFinal 核销历史记录ID
	 * @param caseId  案件号
	 * @return
	 */
	public static void gobackRepayWriteoffsAmtHis(String hisIdFinal,String caseId,String contractNo) {
		try {
			//获取核销金额明细历史信息
			WriteoffAmtHis writeoffAmtHis = (WriteoffAmtHis) HibernateTemplateEx.getInstance().get(WriteoffAmtHis.class, hisIdFinal);
			
			WriteoffAmt writeoffsAmt = BatchWrireoffHandler.getInstance().getWriteoffAmtByContractNo(caseId,contractNo);
					//(WriteoffAmt) HibernateTemplateEx.getInstance().get(WriteoffAmt.class, caseId);
			
			writeoffsAmt.setOdCollFeeAmt(writeoffAmtHis.getOdCollFeeAmt());
			writeoffsAmt.setLitiFee(writeoffAmtHis.getLitiFee());
			writeoffsAmt.setOdInterestAmt(writeoffAmtHis.getOdInterestAmt());
			writeoffsAmt.setOdPenaltyAmt(writeoffAmtHis.getOdPenaltyAmt());
			writeoffsAmt.setParkingFee(writeoffAmtHis.getParkingFee());
			writeoffsAmt.setUndueInterestAmt(writeoffAmtHis.getUndueInterestAmt());
			writeoffsAmt.setEtCharge(writeoffAmtHis.getEtCharge());
			writeoffsAmt.setOtherFee(writeoffAmtHis.getOtherFee());
			
			EntityManager.getInstance().saveOrUpdate(writeoffsAmt);
		} catch (Exception e) {
			logger.error("出现异常："+e.getMessage(),e);
		}
	}
	
}
