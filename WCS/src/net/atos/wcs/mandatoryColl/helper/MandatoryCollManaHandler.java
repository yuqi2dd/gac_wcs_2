package net.atos.wcs.mandatoryColl.helper;

import java.util.List;

import net.atos.wcs.entity.mandatoryColl.BdMandatoryContract;
import net.atos.wcs.entity.mandatoryColl.BdMandatoryOp;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.utils.DateUtils;

public class MandatoryCollManaHandler extends EntityDao {
	
	private static MandatoryCollManaHandler _inst;
	private static Object _obj = new Object();
	
	public static MandatoryCollManaHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new MandatoryCollManaHandler();
			}
		}
		return _inst;
	}
	/**
	 * 设置入催标识
	 * @param contractList
	 * @param userId
	 * @param mcTag
	 */
	public void batchContractMandatoryColl(final List contractList, final String userId,
			final String mcTag) {
		for(int i = 0;i<contractList.size();i++){
			final String contractNo = (String) contractList.get(i);
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							try{
								
								BdMandatoryContract mdContract = new BdMandatoryContract();
								mdContract.setContractNo(contractNo);
								mdContract.setStageTag(mcTag);
								mdContract.setInTime(DateUtils.getBusinessDate("0001"));
								mdContract.setUpdateUser(userId);
								mdContract.setUpdateTime(DateUtils.getBusinessDate("0001"));
								mdContract.setInTime(DateUtils.getBusinessDate("0001"));
								BdMandatoryOp mdOp = new BdMandatoryOp();
								mdOp.setContractNo(contractNo);
								mdOp.setOpTime(DateUtils.getBusinessDate("0001"));
								mdOp.setOpUser(userId);
								mdOp.setTagCode(mcTag);
								mdOp.setOpType("C");//C为新创建，U为更新，O为出催，R为重新入催
								EntityManager.getInstance().save(mdContract);
								EntityManager.getInstance().save(mdOp);
							}catch (Exception e) {
								//抛出异常
							}
							return null;
						}
					});
		}
		SQL updateMainSql = SQL.begin().sql("update BD_MANDATORY_CONTRACT bmc set BMC.CONTRACT_ID = ")
												.sql("(select CT.CONTRACT_ID from contract ct where CT.EXTERNAL_CONTRACT_NBR = BMC.CONTRACT_NO and bmc.CONTRACT_ID is null)")
												.sql("where exists ")
												.sql("(select 1 from contract ct where CT.EXTERNAL_CONTRACT_NBR = BMC.CONTRACT_NO and bmc.CONTRACT_ID is null)").end();
		JdbcTemplateEx.getInstance().update(updateMainSql);
		
		SQL updateSubSql = SQL.begin().sql("update BD_MANDATORY_OP bmo set BMO.CONTRACT_ID = ")
													.sql("(select BMC.CONTRACT_ID from BD_MANDATORY_CONTRACT bmc where BMO.CONTRACT_NO = BMC.CONTRACT_NO and BMO.CONTRACT_ID is null) ")
													.sql("where exists ")
													.sql("(select 1 from BD_MANDATORY_CONTRACT bmc where BMO.CONTRACT_NO = BMC.CONTRACT_NO and BMO.CONTRACT_ID is null)").end();
		JdbcTemplateEx.getInstance().update(updateSubSql);
	}
	/**
	 * 设置入催标识
	 * @param unionCertificateList
	 * @param userId
	 * @param mcTag
	 */
	public void SMEbatchContractMandatoryColl(final List unionCertificateList, final String userId,
			final String mcTag) {
		for(int i = 0;i<unionCertificateList.size();i++){
			final String unionCertificate = (String) unionCertificateList.get(i);
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							try{
								//FIXME SME客户不适用合同号
								BdMandatoryContract mdContract = new BdMandatoryContract();
								//mdContract.setContractNo(contractNo);
								mdContract.setUnionCertificate(unionCertificate);
								mdContract.setStageTag(mcTag);
								mdContract.setInTime(DateUtils.getBusinessDate("0001"));
								mdContract.setUpdateUser(userId);
								mdContract.setUpdateTime(DateUtils.getBusinessDate("0001"));
								mdContract.setInTime(DateUtils.getBusinessDate("0001"));
								BdMandatoryOp mdOp = new BdMandatoryOp();
								//mdOp.setContractNo(contractNo);
								mdOp.setOpTime(DateUtils.getBusinessDate("0001"));
								mdOp.setOpUser(userId);
								mdOp.setTagCode(mcTag);
								mdOp.setOpType("C");//C为新创建，U为更新，O为出催，R为重新入催
								mdOp.setUnionCertificate(unionCertificate);
								EntityManager.getInstance().save(mdContract);
								EntityManager.getInstance().save(mdOp);
							}catch (Exception e) {
								//抛出异常
							}
							return null;
						}
					});
		}
//		SQL updateMainSql = SQL.begin().sql("update BD_MANDATORY_CONTRACT bmc set BMC.CONTRACT_ID = ")
//				.sql("(select CT.CONTRACT_ID from contract ct where CT.EXTERNAL_CONTRACT_NBR = BMC.CONTRACT_NO and bmc.CONTRACT_ID is null)")
//				.sql("where exists ")
//				.sql("(select 1 from contract ct where CT.EXTERNAL_CONTRACT_NBR = BMC.CONTRACT_NO and bmc.CONTRACT_ID is null)").end();
//		JdbcTemplateEx.getInstance().update(updateMainSql);
//		
//		SQL updateSubSql = SQL.begin().sql("update BD_MANDATORY_OP bmo set BMO.CONTRACT_ID = ")
//				.sql("(select BMC.CONTRACT_ID from BD_MANDATORY_CONTRACT bmc where BMO.CONTRACT_NO = BMC.CONTRACT_NO and BMO.CONTRACT_ID is null) ")
//				.sql("where exists ")
//				.sql("(select 1 from BD_MANDATORY_CONTRACT bmc where BMO.CONTRACT_NO = BMC.CONTRACT_NO and BMO.CONTRACT_ID is null)").end();
//		JdbcTemplateEx.getInstance().update(updateSubSql);
	}
	
	public List getContractList(){
		SQL sqlStr = SQL.begin().sql(" SELECT DISTINCT ct.EXTERNAL_CONTRACT_NBR,ct.CONTRACT_ID,bm.BUSINESS_PARTNER_NME,rsc.REQUEST_STATUS_DSC,")
				.sql("  fp.FINANCIAL_PRODUCT_NME,BMC.STAGE_TAG,BMC.OUT_TAG,BMC.IN_CASE,BMC.IN_TIME,BMC.UPDATE_TIME,BMC.UPDATE_USER  ")
				.sql(" FROM FINANCIAL_PRODUCT fp,REQUEST_STATUS_CODE rsc,BP_MAIN bm,")
				.sql(" CONTRACT_BP cb,CONTRACT ct,BD_MANDATORY_CONTRACT bmc   WHERE  cb.CONTRACT_ID = ct.CONTRACT_ID ")
				.sql(" AND bm.BUSINESS_PARTNER_ID = cb.BUSINESS_PARTNER_ID  AND cb.ROLE_CDE = '00003'")
				.sql(" AND fp.FINANCIAL_PRODUCT_ID = ct.FINANCIAL_PRODUCT_ID  AND rsc.REQUEST_STATUS_CDE = ct.REQUEST_STATUS_CDE ")
				.sql("  AND BMC.CONTRACT_NO = CT.EXTERNAL_CONTRACT_NBR ORDER BY  bmc.UPDATE_TIME ASC").end();
				List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
				return sqlResultList;
	}
	
	public SQL getContractListSql(){
		SQL sqlStr = SQL.begin().sql(" SELECT DISTINCT ct.EXTERNAL_CONTRACT_NBR,ct.CONTRACT_ID,bm.BUSINESS_PARTNER_NME,rsc.REQUEST_STATUS_DSC,")
				.sql("  fp.FINANCIAL_PRODUCT_NME,BMC.STAGE_TAG,BMC.OUT_TAG,BMC.IN_CASE,BMC.IN_TIME,BMC.UPDATE_TIME,BMC.UPDATE_USER  ")
				.sql(" FROM FINANCIAL_PRODUCT fp,REQUEST_STATUS_CODE rsc,BP_MAIN bm,")
				.sql(" CONTRACT_BP cb,CONTRACT ct,BD_MANDATORY_CONTRACT bmc   WHERE  cb.CONTRACT_ID = ct.CONTRACT_ID ")
				.sql(" AND bm.BUSINESS_PARTNER_ID = cb.BUSINESS_PARTNER_ID  AND cb.ROLE_CDE = '00003'")
				.sql(" AND fp.FINANCIAL_PRODUCT_ID = ct.FINANCIAL_PRODUCT_ID  AND rsc.REQUEST_STATUS_CDE = ct.REQUEST_STATUS_CDE ")
				.sql("  AND BMC.CONTRACT_NO = CT.EXTERNAL_CONTRACT_NBR ORDER BY  bmc.UPDATE_TIME ASC").end();
				//List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
				return sqlStr;
	}
	
	/**
	 * 取消入催
	 */
	public void cancelColl(List contractList,final String currUserId){
		for(int i = 0;i<contractList.size();i++){
			final String contractNo = (String) contractList.get(i);
			//final BdMandatoryContract mandatoryContract =  (BdMandatoryContract) EntityManager.getInstance().get(BdMandatoryContract.class.getName(), contractNo);
			SQL hql = SQL.begin().sql("from BdMandatoryContract where contractNo=?",contractNo).end();
			final BdMandatoryContract mandatoryContract = (BdMandatoryContract)HibernateTemplateEx.getInstance().findOneByHql(hql);
			
			if("Y".equals( mandatoryContract.getOutTag()))//如果已经出催不重新设置出催
				continue;
			
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							try{
								mandatoryContract.setUpdateUser(currUserId);
								mandatoryContract.setUpdateTime(DateUtils.getBusinessDate("0001"));
								mandatoryContract.setOutTag("Y");
								mandatoryContract.setOutTime(DateUtils.getBusinessDate("0001"));
								EntityManager.getInstance().saveOrUpdate(mandatoryContract);
								BdMandatoryOp mdOp = new BdMandatoryOp();
								mdOp.setContractNo(contractNo);
								mdOp.setContractId(mandatoryContract.getContractId());
								mdOp.setOpTime(DateUtils.getBusinessDate("0001"));
								mdOp.setOpUser(currUserId);
								mdOp.setOpType("O");//C为新创建，U为更新，O为出催，R为重新入催
								EntityManager.getInstance().save(mdOp);
							}catch (Exception e) {
								//抛出异常
							}
							return null;
						}
					});
		}
	}
	/**
	 * 取消入催
	 */
	public void SMEcancelColl(List unionCertificateList,final String currUserId){
		for(int i = 0;i<unionCertificateList.size();i++){
			final String unionCertificate = (String) unionCertificateList.get(i);
			SQL hql = SQL.begin().sql("from BdMandatoryContract where unionCertificate=?",unionCertificate).end();
			final BdMandatoryContract mandatoryContract = (BdMandatoryContract)HibernateTemplateEx.getInstance().findOneByHql(hql);
			//final BdMandatoryContract mandatoryContract =  (BdMandatoryContract) EntityManager.getInstance().get(BdMandatoryContract.class.getName(), contractNo);
			
			if("Y".equals( mandatoryContract.getOutTag()))//如果已经出催不重新设置出催
				continue;
			
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							try{
								mandatoryContract.setUpdateUser(currUserId);
								mandatoryContract.setUpdateTime(DateUtils.getBusinessDate("0001"));
								mandatoryContract.setOutTag("Y");
								mandatoryContract.setOutTime(DateUtils.getBusinessDate("0001"));
								EntityManager.getInstance().saveOrUpdate(mandatoryContract);
								BdMandatoryOp mdOp = new BdMandatoryOp();
								mdOp.setUnionCertificate(unionCertificate);
								//mdOp.setContractNo(contractNo);
								mdOp.setContractId(mandatoryContract.getContractId());
								mdOp.setOpTime(DateUtils.getBusinessDate("0001"));
								mdOp.setOpUser(currUserId);
								mdOp.setOpType("O");//C为新创建，U为更新，O为出催，R为重新入催
								EntityManager.getInstance().save(mdOp);
							}catch (Exception e) {
								//抛出异常
							}
							return null;
						}
					});
		}
	}
	
	/**
	 * 更新入催标识，只有未生成案件才能更新
	 * @param contractNo
	 * @param stageTag
	 * @param currUserId
	 */
	public void updateStageTag(List contractList,final String stageTag,final String currUserId){
		
		for(int i = 0;i<contractList.size();i++){
			final String contractNo = (String) contractList.get(i);
			
			//final BdMandatoryContract mandatoryContract =  (BdMandatoryContract) EntityManager.getInstance().get(BdMandatoryContract.class.getName(), contractNo);
			SQL hql = SQL.begin().sql("from BdMandatoryContract where contractNo=?",contractNo).end();
			final BdMandatoryContract mandatoryContract = (BdMandatoryContract)HibernateTemplateEx.getInstance().findOneByHql(hql);
			
			if("Y".equals( mandatoryContract.getOutTag()) || "Y".equals(mandatoryContract.getInCase()))//如果已经出催或者已产生案件不能重新设置入催标识
				continue;
			
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							try{
								mandatoryContract.setUpdateUser(currUserId);
								mandatoryContract.setUpdateTime(DateUtils.getBusinessDate("0001"));
								mandatoryContract.setStageTag(stageTag);
								EntityManager.getInstance().saveOrUpdate(mandatoryContract);
								BdMandatoryOp mdOp = new BdMandatoryOp();
								mdOp.setContractNo(mandatoryContract.getContractNo());
								mdOp.setContractId(mandatoryContract.getContractId());
								mdOp.setOpTime(DateUtils.getBusinessDate("0001"));
								mdOp.setOpUser(currUserId);
								mdOp.setOpType("U");//C为新创建，U为更新，O为出催，R为重新入催
								mdOp.setTagCode(stageTag);
								EntityManager.getInstance().save(mdOp);
							}catch (Exception e) {
								//抛出异常
							}
							return null;
						}
					});
		}
	}
	/**
	 * 更新入催标识，只有未生成案件才能更新
	 * @param contractNo
	 * @param stageTag
	 * @param currUserId
	 */
	public void SMEupdateStageTag(List unionCertificateList,final String stageTag,final String currUserId){
		
		for(int i = 0;i<unionCertificateList.size();i++){
			final String unionCertificate = (String) unionCertificateList.get(i);
			SQL hql = SQL.begin().sql("from BdMandatoryContract where unionCertificate=?",unionCertificate).end();
			final BdMandatoryContract mandatoryContract = (BdMandatoryContract)HibernateTemplateEx.getInstance().findOneByHql(hql);
			
			if("Y".equals( mandatoryContract.getOutTag()) || "Y".equals(mandatoryContract.getInCase()))//如果已经出催或者已产生案件不能重新设置入催标识
				continue;
			
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							try{
								mandatoryContract.setUpdateUser(currUserId);
								mandatoryContract.setUpdateTime(DateUtils.getBusinessDate("0001"));
								mandatoryContract.setStageTag(stageTag);
								EntityManager.getInstance().saveOrUpdate(mandatoryContract);
								BdMandatoryOp mdOp = new BdMandatoryOp();
								mdOp.setUnionCertificate(unionCertificate);
								mdOp.setContractNo(mandatoryContract.getContractNo());
								mdOp.setContractId(mandatoryContract.getContractId());
								mdOp.setOpTime(DateUtils.getBusinessDate("0001"));
								mdOp.setOpUser(currUserId);
								mdOp.setOpType("U");//C为新创建，U为更新，O为出催，R为重新入催
								mdOp.setTagCode(stageTag);
								EntityManager.getInstance().save(mdOp);
							}catch (Exception e) {
								//抛出异常
							}
							return null;
						}
					});
		}
	}
	/**
	 * 获取强制入催合同的操作记录
	 * @param contractNo
	 * @return
	 */
	public List getMCContractOp(String contractNo){
		SQL sqlStr = SQL.begin().sql("SELECT contract_id,contract_no,op_type,tag_code,op_user,op_time FROM BD_MANDATORY_OP where contract_no = ?",contractNo).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}
	/**
	 * 获取SME强制入催合同的操作记录
	 * @param contractNo
	 * @return
	 */
	public List getSMEMCContractOp(String unionCertificate){
		SQL sqlStr = SQL.begin().sql("SELECT union_certificate,op_type,tag_code,op_user,op_time FROM BD_MANDATORY_OP where union_Certificate = ?",unionCertificate)
				                .sql(" order by op_time desc").end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}
}
