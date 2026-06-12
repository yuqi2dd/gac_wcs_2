package net.atos.wcs.repossession.web;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.accountEvent.web.AccEventCache;
import net.atos.wcs.accountEvent.web.AccEventConstants;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.docexport.SMEContentMapGenerator;
import net.atos.wcs.entity.accountEventCode.AccountEventCode;
import net.atos.wcs.entity.assessestimate.AssessEstimate;
import net.atos.wcs.entity.buyerprice.BuyerPrice;
import net.atos.wcs.entity.carInfo.CarInfoMain;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.gl.GlHead;
import net.atos.wcs.entity.gl.GlView;
import net.atos.wcs.entity.repossessionentry.RedeemRegister;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.repossessionprocess.RepossProcess;
import net.atos.wcs.entity.repossessionput.RepossPut;
import net.atos.wcs.entity.repossmemo.RepossMemo;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.gl.service.GlService;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.task.helper.CaseOperateHandler;
import net.atos.wcs.writeoff.bean.GlSendBean;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class SMERepossWebAction extends DaoWebAction {

	public Object actPreAdd() {
		String caseId = request("caseId").stringValue();
		//String contractNo = request("contractNo").stringValue();
		String taskId = request("taskId").stringValue();
		//SQL conHql = SQL.begin().sql("from ContractSum where contractNo=?",contractNo).end();
		//ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(conHql);
		SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId).end();
		List<ContractSum> contracts =  HibernateTemplateEx.getInstance().findByHQL(hql);
		//this.setTransientVar("caseSum", caseSum);
		//this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("contracts", contracts);
		/*RepossEntry reEntry = (RepossEntry) HibernateTemplateEx.getInstance()
				.get(RepossEntry.class, caseId);
		String Status = "";
		if (reEntry != null) {
			Status = "Y";
		}
		this.setTransientVar("Status", Status);*/
		//this.setTransientVar("contractNo", contractNo);
		
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("taskId", taskId);

		return success();
	}
	public void actHasReposs() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		RepossEntry repossEntry =   RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
				//(RepossEntry)HibernateTemplateEx.getInstance().findOneByHql(hql);
		if(repossEntry!=null){
			setTransientVar("ajaxString","Y");
		}else{
			setTransientVar("ajaxString","N");
		}
		
	}
	
	public void actRefresh() {
		String reload = request("reload").stringValue();
		if ("N".equals(reload)) return;
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String taskId = request("taskId").stringValue();

		SQL conHql = SQL.begin().sql("from ContractSum where contractNo=?",contractNo).end();
		ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(conHql);
		SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId).end();
		List<ContractSum> contracts =  HibernateTemplateEx.getInstance().findByHQL(hql);
		this.setTransientVar("caseSum", caseSum);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("contracts", contracts);
		
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("taskId", taskId);
	}

	public Object actAdd() {

		final String caseId = request("caseId").stringValue();
		final String contractNo = request("contractNo").stringValue();
		final String vehicleRegNbr = request("vehicleRegNbr").stringValue();
		final String vinNbr = request("vinNbr").stringValue().trim();
		final String carStyle = request("carStyle").stringValue();
		final String carEngineNbr = request("carEngineNbr").stringValue();

		String collectionPart = request("collectionPart").stringValue();
		String carSource = request("carSource").stringValue();
		String parkingLocation = request("parkingLocation").stringValue();
		Integer quantityKey = request("quantityKey").intValue();
		if (quantityKey == 0x80000000) {
			quantityKey = null;
		}
		String keyManager = request("keyManager").stringValue();
		final String color = request("color").stringValue();
		String keyManagerPhone = request("keyManagerPhone").stringValue();
		Long kilometer = request("kilometer").longValue();
		if (kilometer == 0x8000000000000000L) {
			kilometer = null;
		}
		String linkMan = request("linkMan").stringValue();
		String carSubmitterNme = request("carSubmitterNme").stringValue();
		String carSubmitterPhone = request("carSubmitterPhone").stringValue();
		String licenceType = request("licenceType").stringValue();
		String handoverWish = request("handoverWish").stringValue();
		Double parkingFee = request("parkingFee").doubleValue();
		if (parkingFee == 0x0.0000000000001P-1022) {
			parkingFee = null;
		}
		final Date repossDate = request("bizDate").dateValue();
		String memo = request("memo").stringValue();
		String isSeal = request("isSeal").stringValue();
		String sealMemo = request("sealMemo").stringValue();
		String isBuyback = request("isBuyback").stringValue();

		Date entryDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		entryDate = DateUtils.getBusinessDate("0001");

		final String userId = this.getUserId();
		final String repossStatus = "Y";
		final RepossEntry reEntry = new RepossEntry();
		/*
		 * RepossEntry reEntry =
		 * (RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class,
		 * caseId); if(reEntry == null){ reEntry = new RepossEntry();
		 * reEntry.setCaseId(caseId); }
		 */
		/*
		 * SQL sqlreposs =
		 * SQL.begin().sql("select o from RepossEntry o where o.caseId = ? "
		 * ,caseId).end(); RepossEntry re =
		 * (RepossEntry)HibernateTemplateEx.getInstance
		 * ().findOneByHql(sqlreposs); if(re==null || re.equals("")){
		 * repossStatus="未收车"; }else{ repossStatus=re.getRepossStatus(); }
		 */
		reEntry.setCollectionPart(collectionPart);
		reEntry.setCarSource(carSource);

		reEntry.setCarSubmitterNme(carSubmitterNme);
		reEntry.setCarSubmitterPhone(carSubmitterPhone);
		reEntry.setCaseId(caseId);
		reEntry.setContractNo(contractNo);
		reEntry.setEntryDate(entryDate);
		reEntry.setHandoverWish(handoverWish);
		reEntry.setIsSeal(isSeal);
		reEntry.setKeliometer(kilometer);
		reEntry.setKeyManager(keyManager);
		reEntry.setKeyManagerPhone(keyManagerPhone);
		reEntry.setLicenceType(licenceType);
		reEntry.setLinkMan(linkMan);
		reEntry.setMemo(memo);
		reEntry.setOperator(userId);
		reEntry.setParkingFee(parkingFee);
		reEntry.setParkingLocation(parkingLocation);
		reEntry.setQuantityKey(quantityKey);
		reEntry.setRepossDate(repossDate);
		reEntry.setRepossStatus(repossStatus);
		reEntry.setSealMemo(sealMemo);
		reEntry.setIsBuyback(isBuyback);
		reEntry.setUpdateDate(entryDate);

		// 获取发动机号
		// 收车表记录车型、车牌、车架、发动机号
		reEntry.setVehicleRegNbr(vehicleRegNbr);
		reEntry.setVinNbr(vinNbr);
		reEntry.setCarStyle(carStyle);
		reEntry.setCarEngineNbr(carEngineNbr);
		reEntry.setColor(color);

		final Double pf = parkingFee == null ? 0 : parkingFee;

		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {

					public Object doInHibernate(Session session)
							throws HibernateException {

						HibernateTemplateEx.getInstance().save(reEntry);
						//CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx .getInstance().get(CaseSumNew.class, caseId);
						CaseSumNew caseMan = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
						ContractSum caseSum = ContractSumHander.getInstance().getContractSumByNo(contractNo);
						caseSum.setRepossDate(repossDate);
						
						if(repossDate==null||"".equals(repossDate.toString())){
							caseSum.setRepossStatus("N");
						}else{
							caseSum.setRepossStatus("Y");
							caseMan.setRepossStatus("Y");
						}
						// 记录车牌号、车型、车架号、发动机号
						caseSum.setAssetModelDsc(carStyle);
						caseSum.setVehicleRegNbr(vehicleRegNbr);
						caseSum.setVinNbr(vinNbr);
						caseSum.setEngineNo(carEngineNbr);

						HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
						HibernateTemplateEx.getInstance().saveOrUpdate(caseMan);
						// 车辆主信息
						CarInfoMain cim = new CarInfoMain(caseSum, color);
						HibernateTemplateEx.getInstance().saveOrUpdate(cim);
						HibernateTemplateEx.getInstance().flush();
						String hql = "from Writeoffs wo where wo.caseId = '"
								+ caseId + "' and contractno = '"+contractNo+"' and wo.writeOffFlag='Y' ";
						List<Writeoffs> woList = HibernateTemplateEx
								.getInstance().find(hql);
						if (woList != null && woList.size() > 0) {
							Writeoffs wf = woList.get(0);
							wf.setParkingFee(pf);
							HibernateTemplateEx.getInstance().saveOrUpdate(wf);
							HibernateTemplateEx.getInstance().flush();
						}
						return null;
					}
				});
		this.setTransientVar("type", "saved");
		return success();
	}

	public Object actQueryList() {

		SqlBuilder sqlBuilder = SQL
				.begin()
				.sql("select distinct t2.CASE_ID,t2.CONTRACT_ID,t2.STATE_NME,t2.CITY_NME, t3.region_name,t4.user_id,"
						+ "t2.BUSINESS_PARTNER_NME,t2.CONTRACT_NO,t2.OVERDUE_DD,t2.RESIDUAL_TOTAL_AMT "
						+ "from  cm_contract_sum t2 ")
				.sql("left join CT_REGION t3 on t2.REGION_CDE=t3.REGION_CODE ")
				.sql("left join BD_REPOSS_PROCESS t4 on t2.contract_no=t4.contract_no ")
				.sql("left join contract_asset ca on ca.contract_id=t2.contract_id ")
				.sql("left join asset_main am on am.asset_id=ca.asset_id ")
				.sql("left join vehicle_information vi on vi.asset_id=ca.asset_id ")
				.sql("left join asset_brand_code abc on abc.asset_brand_cde=vi.asset_brand_cde ");

		// join 关联任务

		sqlBuilder = RepossHelper.getInstance().getSqlBuilder(this.getPositionId(),
				this.getUserId(), sqlBuilder);

		String isBuyBack = request("isBuyBack").stringValue();
		if (isBuyBack != null && !isBuyBack.equals("")) {
			sqlBuilder.sql("and t2.sme_flag='Y' and exists (select * from bd_reposs_entry t1 where t2.contract_no=t1.contract_no and t1.IS_BUYBACK=?) ", isBuyBack);
		} else {
			sqlBuilder.sql("and t2.sme_flag='Y' and exists (select * from bd_reposs_entry t1 where t2.contract_no=t1.contract_no) ");
		}
		

		SQL sql = sqlBuilder.end();
		PageModel pageModel = new PageModel(JdbcTemplateEx.getInstance(),
				sqlBuilder.end());
		int pageNo = request("moveToPage").intValue();
		List repossList = pageModel.fetchPage(pageNo);

		this.setTransientVar("repossList", repossList);
		this.setTransientVar("isBuyBack", isBuyBack);
		this.setTransientVar("pageModel", pageModel);

		return success();
	}

	public Object actUpdate() {
		String vehicleRegNbr = request("vehicleRegNbr").stringValue();
		String carStyle = request("carStyle").stringValue();
		String carEngineNbr = request("carEngineNbr").stringValue();
		String vinNbr = request("VinNbr").stringValue().trim();
		String contractNo = request("contractNo").stringValue();
		String caseId = request("caseId").stringValue();
		String color = request("color").stringValue();
		String carSource = request("carSrc").stringValue();
		String parkingCity = request("parkingCity").stringValue();
		String parkingStationPro = request("parkingStationPro").stringValue();
		String parkingStationInfo = request("parkingStationInfo").stringValue();

		Date signDate = request("signDate").dateValue();
		Long kilometer = request("keliometer").longValue();
		if (kilometer == 0x8000000000000000L) {
			kilometer = null;
		}
		Double carPrice = request("carPrice").doubleValue();
		if (carPrice == 0x0.0000000000001P-1022) {
			carPrice = null;
		}
		String idType = request("idType").stringValue();
		Integer quantityKey = request("quantityKey").intValue();
		if (quantityKey == 0x80000000) {
			quantityKey = null;
		}
		String keyManager = request("keyManager").stringValue();
		String keyManagerPhone = request("keyManagerPhone").stringValue();
		Double parkingFee = request("parkingFees").doubleValue();
		if (parkingFee == 0x0.0000000000001P-1022) {
			parkingFee = 0D;
		}
		String repossPerson = request("repossPerson").stringValue();
		String parkingLocation = request("parkingLocation").stringValue();
		Date repossDate = request("repossDate").dateValue();
		Integer repossDays = request("repossDays").intValue();
		if (repossDays == 0x80000000) {
			repossDays = null;
		}
		String carSituation = request("carSituation").stringValue();
		String custRemainGoods = request("custRemainGoods").stringValue();
		// String userId= this.getUserId();

		RepossEntry re = RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
				//(RepossEntry) HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
		Date entryDate = re.getEntryDate(); // 收车登记时的业务时间
		// Double oldParkingFee = re.getParkingFee();

		Date bizDate = DateUtils.getBusinessDate("0001"); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp

		// 车辆登记表 记录车牌号、车架号、发动机号、车型
		re.setCarEngineNbr(carEngineNbr);
		re.setCarStyle(carStyle);
		re.setVehicleRegNbr(vehicleRegNbr);
		re.setVinNbr(vinNbr);

		re.setCarSource(carSource);
		// re.setCaseId(caseId);
		re.setColor(color);
		re.setKeliometer(kilometer);
		re.setKeyManager(keyManager);
		re.setKeyManagerPhone(keyManagerPhone);
		re.setLicenceType(idType);
		// re.setOperator(userId);
		re.setParkingFee(parkingFee);
		re.setParkingLocation(parkingLocation);
		re.setQuantityKey(quantityKey);
		re.setRepossDate(repossDate);
		re.setCustRemainGoods(custRemainGoods);
		re.setCarSituation(carSituation);
		re.setRepossDays(repossDays);
		re.setRepossPerson(repossPerson);
		re.setCarPrice(carPrice);
		re.setSignDate(signDate);
		re.setUpdateDate(bizDate);
		re.setParkingCity(parkingCity);
		re.setParkingStationPro(parkingStationPro);
		re.setParkingStationInfo(parkingStationInfo);

		//CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance() .get(CaseSumNew.class, caseId);
		ContractSum caseSum = ContractSumHander.getInstance().getContractSumByNo(contractNo);
		CaseSumNew caseMan = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		caseSum.setRepossDate(repossDate);
		if (repossDate == null || "".equals(repossDate)) {
			caseSum.setRepossStatus("N");
		} else {
			caseSum.setRepossStatus("Y");
			caseMan.setRepairStatus("Y");
		}

		// case_sum 记录车牌号、车架号、发动机号、车型
		caseSum.setAssetModelDsc(carStyle);
		caseSum.setVehicleRegNbr(vehicleRegNbr);
		caseSum.setVinNbr(vinNbr);
		caseSum.setEngineNo(carEngineNbr);
		HibernateTemplateEx.getInstance().saveOrUpdate(caseMan);
		// 车辆主信息
		CarInfoMain cim = new CarInfoMain(caseSum, color);
		String carInfoMainId = request("carInfoMainId").stringValue();
		if(!StringUtils.isNullOrEmpty(carInfoMainId)){
			cim.setId(carInfoMainId);
		}
		String strUpdateDate = DateUtils.format(bizDate, "yyyy-MM-dd");
		String strEntryDate = DateUtils.format(entryDate, "yyyy-MM-dd");

		String hql = "from Writeoffs wo where wo.caseId = '" + re.getCaseId()
				+ "' and wo.writeOffFlag='Y' and contractno = '"+re.getContractNo()+"' ";
		List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(hql);
		if (woList != null && woList.size() > 0) {
			Writeoffs wo = woList.get(0);
			if (wo.getParkingFee() == null) {
				wo.setParkingFee(0D);
			}
			if (!strEntryDate.equals(strUpdateDate)
					&& parkingFee.doubleValue() != wo.getParkingFee()
							.doubleValue()) {
				if (wo.getParkingFee().doubleValue() > parkingFee.doubleValue()) {
					// 减免
					GlService gs = new GlService();
					GlView gv = gs.getGlView(wo.getContractId());
					if (gv != null) {
						GlHead gh = gs.getGlHead(bizDate);
						GlSendBean glBean = new GlSendBean();
						glBean.setContractId(wo.getContractId());
						double money = wo.getParkingFee().doubleValue()
								- parkingFee.doubleValue();
						AccountEventCode eveCode = AccEventCache.getInstance()
								.getAccEventCodeCache(
										AccEventConstants.WAIVEFEE_WCS_FEE);
						glBean.setMainEventType(eveCode.getMainEventType());
						glBean.setSubEventType(eveCode.getSubEventType());
						glBean.setAmountCode(eveCode.getAmountCode());
						if (wo.getWcsCharge() - money > 0) {
							wo.setWcsCharge(wo.getWcsCharge() - money);
							glBean.setAccountAmount(money);
						} else {
							glBean.setAccountAmount(wo.getWcsCharge());
							wo.setWcsCharge(0D);
						}
						wo.setParkingFee(parkingFee);
						saveRepossByGl(re, caseSum, cim, wo, gh, glBean, gv);
					}
				} else {
					// 增加
					double d = parkingFee.doubleValue()
							- wo.getParkingFee().doubleValue();
					GlService gs = new GlService();
					GlView gv = gs.getGlView(wo.getContractId());
					if (gv != null) {
						GlHead gh = gs.getGlHead(bizDate);
						GlSendBean glBean = new GlSendBean();
						glBean.setContractId(wo.getContractId());
						AccountEventCode eveCode = AccEventCache.getInstance()
								.getAccEventCodeCache(
										AccEventConstants.WRITEOFF_INFEE_OTHER);
						glBean.setMainEventType(eveCode.getMainEventType());
						glBean.setSubEventType(eveCode.getSubEventType());
						glBean.setAmountCode(eveCode.getAmountCode());
						glBean.setAccountAmount(d);
						wo.setWcsCharge(wo.getWcsCharge() + d);
						wo.setParkingFee(parkingFee);
						saveRepossByGl(re, caseSum, cim, wo, gh, glBean, gv);
					}
				}
			} else {
				wo.setParkingFee(parkingFee);
				saveRepossByGl(re, caseSum, cim, wo, null, null, null);
			}
		} else {
			saveRepossByGl(re, caseSum, cim, null, null, null, null);
		}
		// this.setTransientVar("reposs", re);
		return actTaskHandle();
		// return success();
	}

	public void saveRepossByGl(final RepossEntry re, final ContractSum csn,
			final CarInfoMain cim, final Writeoffs wf, final GlHead gh,
			final GlSendBean glBean, final GlView gv) {
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {
						HibernateTemplateEx.getInstance().update(re);
						HibernateTemplateEx.getInstance().update(csn);
						HibernateTemplateEx.getInstance().update(cim);
						if (wf != null) {
							HibernateTemplateEx.getInstance().update(wf);
						}
						if (gh != null && glBean != null && gv != null) {
							GlService gs = new GlService();
							gs.glInterface(gh, glBean, gv);
						}
						HibernateTemplateEx.getInstance().flush();
						return null;
					}
				});
	}

	// 车连处理信息维护

	public Object actUpdateHandle() {

		final String caseId = request("caseId").stringValue();
		final String contractNo = request("contractNo").stringValue();

		final String collectionPart = request("collectionPart").stringValue();
		final String collectionPartInfo = request("collectionPartInfo")
				.stringValue();

		Double clinchPrice = request("clinchPrice").doubleValue();
		if (clinchPrice == 0x0.0000000000001P-1022) {
			clinchPrice = null;
		}
		Integer sellVehicleDays = request("sellVehicleDays").intValue();
		if (sellVehicleDays == 0x80000000) {
			sellVehicleDays = null;
		}
		Integer daysFromStandardsell = request("daysFromStandardSell")
				.intValue();
		if (daysFromStandardsell == 0x80000000) {
			daysFromStandardsell = null;
		}
		String carHandleMode = request("carHandleMode").stringValue();
		final Date carPutTime = request("carPutTime").dateValue();
		final Date carSellTime = request("carSellTime").dateValue();
		String buyerName = request("buyerName").stringValue();
		String buyerPhone = request("buyerPhone").stringValue();
		String buyerWorkUnit = request("buyerWorkUnit").stringValue();
		String buyerId = request("buyerId").stringValue();
		String signContract = request("signContract").stringValue();
		String dischargeMode = request("dischargeMode").stringValue();
		Double sellDebtAgio = request("sellDebtAgio").doubleValue();
		if (sellDebtAgio == 0x0.0000000000001P-1022) {
			sellDebtAgio = null;
		}
		Double reduceFees = request("reduceFees").doubleValue();
		if (reduceFees == 0x0.0000000000001P-1022) {
			reduceFees = null;
		}
		Double reduceInt = request("reduceInt").doubleValue();
		if (reduceInt == 0x0.0000000000001P-1022) {
			reduceInt = null;
		}
		Double writeOffInt = request("writeOffInt").doubleValue();
		if (writeOffInt == 0x0.0000000000001P-1022) {
			writeOffInt = null;
		}
		Double writeOffBalance = request("writeOffBalance").doubleValue();
		if (writeOffBalance == 0x0.0000000000001P-1022) {
			writeOffBalance = null;
		}
		String debtExpect = request("debtExpect").stringValue();
		String violateRegulationInfo = request("violateRegulationInfo")
				.stringValue();
		final String handoverWish = request("handoverWish").stringValue();
		final String isSeal = request("isSeal").stringValue();
		final String sealPartInfo = request("sealPartInfo").stringValue();
		final String userId = this.getUserId();

		final RepossProcess reposs =RepossHelper.getInstance().getRepossProcessByContractNo(caseId, contractNo);
		// (RepossProcess) HibernateTemplateEx.getInstance().get(RepossProcess.class, caseId);

		if (reposs == null) {
			final RepossProcess repossprocess = new RepossProcess();
			repossprocess.setCaseId(caseId);
			repossprocess.setContractNo(contractNo);
			repossprocess.setBuyerId(buyerId);
			repossprocess.setBuyerName(buyerName);
			repossprocess.setBuyerPhone(buyerPhone);
			repossprocess.setBuyerWorkUnit(buyerWorkUnit);
			repossprocess.setCarHandleMode(carHandleMode);
			repossprocess.setCarPutTime(carPutTime);
			repossprocess.setCarSellTime(carSellTime);
			repossprocess.setClinchPrice(clinchPrice);
			repossprocess.setCollectionPart(collectionPart);
			repossprocess.setCollectionPartInfo(collectionPartInfo);
			repossprocess.setDaysFromStandardsell(daysFromStandardsell);
			repossprocess.setDebtExpect(debtExpect);
			repossprocess.setDischargeMode(dischargeMode);
			repossprocess.setReduceFees(reduceFees);
			repossprocess.setReduceInt(reduceInt);
			repossprocess.setSellDebtAgio(sellDebtAgio);
			// repossprocess.setSellvehicledays(sellVehicleDays);
			repossprocess.setSignContract(signContract);
			repossprocess.setViolateRegulationInfo(violateRegulationInfo);
			repossprocess.setWriteOffBalance(writeOffBalance);
			repossprocess.setWriteOffInt(writeOffInt);
			repossprocess.setUserId(userId);
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {

						public Object doInHibernate(Session session)
								throws HibernateException {

							HibernateTemplateEx.getInstance().save(
									repossprocess);

							CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx .getInstance() .get(CaseSumNew.class, caseId);
							ContractSum contractSum = ContractSumHander.getInstance().getContractSumByNo(contractNo);
							RepossEntry pe =  RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
									//(RepossEntry) HibernateTemplateEx.getInstance().get(RepossEntry.class,caseId);

							Date updateDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
							updateDate = DateUtils.getBusinessDate("0001");

							pe.setHandoverWish(handoverWish);
							pe.setIsSeal(isSeal);
							pe.setSealPartInfo(sealPartInfo);
							pe.setUpdateDate(updateDate);
							pe.setCollectionPart(collectionPart);

							// caseSum.setRepossStatus(repossStatus);
							if (carPutTime != null) {
								
								pe.setRepossStatus("P");
								contractSum.setRepossStatus("P");
								HibernateTemplateEx.getInstance().saveOrUpdate(pe);
								HibernateTemplateEx.getInstance().saveOrUpdate(contractSum);
								
								HibernateTemplateEx.getInstance().flush();
								//客户所有收车的合同都放车了才更新案件的为放车
								if(RepossHelper.getInstance().isAllCarPut(caseId)){
								// 车辆处置完成设置case的状态
									caseSum.setRepossStatus("P");
									HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
									try {
										CaseOperateHandler.updateManWriteOffFlag( caseSum, "P");
									} catch (Exception e) {
										throw Exceptions.code("CASE_NULL").param( "NULL");
									}
								}
							}

							
							return null;
						}
					});
		} else {
			reposs.setBuyerId(buyerId);
			reposs.setBuyerName(buyerName);
			reposs.setBuyerPhone(buyerPhone);
			reposs.setBuyerWorkUnit(buyerWorkUnit);
			reposs.setCarHandleMode(carHandleMode);
			reposs.setCarPutTime(carPutTime);
			reposs.setCarSellTime(carSellTime);
			reposs.setClinchPrice(clinchPrice);
			reposs.setCollectionPart(collectionPart);
			reposs.setDaysFromStandardsell(daysFromStandardsell);
			reposs.setDebtExpect(debtExpect);
			reposs.setDischargeMode(dischargeMode);
			reposs.setReduceFees(reduceFees);
			reposs.setReduceInt(reduceInt);
			reposs.setSellDebtAgio(sellDebtAgio);
			// reposs.setSellvehicledays(sellVehicleDays);
			reposs.setSignContract(signContract);
			reposs.setViolateRegulationInfo(violateRegulationInfo);
			reposs.setWriteOffBalance(writeOffBalance);
			reposs.setWriteOffInt(writeOffInt);
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {

						public Object doInHibernate(Session session)
								throws HibernateException {

							HibernateTemplateEx.getInstance().saveOrUpdate(
									reposs);

							CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx .getInstance() .get(CaseSumNew.class, caseId);
							ContractSum contractSum = ContractSumHander.getInstance().getContractSumByNo(contractNo);
							
							RepossEntry pe =RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
									//(RepossEntry) HibernateTemplateEx.getInstance().get(RepossEntry.class,caseId);
							Date updateDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
							updateDate = DateUtils.getBusinessDate("0001");

							pe.setHandoverWish(handoverWish);
							pe.setIsSeal(isSeal);
							pe.setSealPartInfo(sealPartInfo);
							pe.setUpdateDate(updateDate);
							pe.setCollectionPart(collectionPart);

							// caseSum.setRepossStatus(repossStatus);
							if (carPutTime != null) {
								pe.setRepossStatus("P");
								contractSum.setRepossStatus("P");
								HibernateTemplateEx.getInstance().saveOrUpdate(pe);
								HibernateTemplateEx.getInstance().saveOrUpdate(contractSum);
								
								HibernateTemplateEx.getInstance().flush();//客户所有收车的合同都放车了才更新案件的为放车
								if(RepossHelper.getInstance().isAllCarPut(caseId)){
								// 车辆处置完成设置case的状态
									caseSum.setRepossStatus("P");
									HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
									try {
										CaseOperateHandler.updateManWriteOffFlag( caseSum, "P");
									} catch (Exception e) {
										throw Exceptions.code("CASE_NULL").param( "NULL");
									}
								}

							}
							HibernateTemplateEx.getInstance().saveOrUpdate(pe);
							return null;
						}
					});

		}

		RepossEntry re =  RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
  	    if(re!=null){
  	    	String repossinfooperator = request("repossinfooperator").stringValue();
  	    	re.setOperator(repossinfooperator);
  	    	HibernateTemplateEx.getInstance().update(re);
  	    }
		return actTaskHandle();
	}

	// 放车信息维护
	public Object actUpdatePut() {

		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		String takerName = request("takerName").stringValue();
		String takerId = request("takerId").stringValue();
		String takerPhone = request("takerPhone").stringValue();
		String approver = request("approver").stringValue();
		String stopStation = request("stopStation").stringValue();
		Integer vehicleKeyQuantity = request("vehicleKeyQuantity").intValue();
		if (vehicleKeyQuantity == 0x80000000) {
			vehicleKeyQuantity = null;
		}
		String keyStation = request("keyStation").stringValue();
		String vehicleColor = request("vehicleColor").stringValue();
		Long kilometer = request("kilometer").longValue();
		if (kilometer == 0x8000000000000000L) {
			kilometer = null;
		}
		String vehicleSituation = request("vehicleSituation").stringValue();
		RepossPut put = RepossHelper.getInstance().getRepossPutByContractNo(caseId, contractNo);
		//(RepossPut) HibernateTemplateEx.getInstance().get( RepossPut.class, caseId);
		if (put == null) {
			put = new RepossPut();
			put.setCaseId(caseId);
			put.setContractNo(contractNo);
		}
		put.setApprover(approver);
		put.setKeyStation(keyStation);
		put.setKilometer(kilometer);
		put.setStopStation(stopStation);
		put.setTakerId(takerId);
		put.setTakerName(takerName);
		put.setTakerPhone(takerPhone);
		put.setVehicleColor(vehicleColor);
		put.setVehicleKeyQuantity(vehicleKeyQuantity);
		put.setVehicleSituation(vehicleSituation);
		String putName = this.getUserId();
		Date bizzDate = DateUtils.getBusinessDate("0001");
		java.sql.Date bussinessDate = new java.sql.Date(bizzDate.getTime());
		put.setPutDate(bussinessDate);
		put.setPutName(putName);

		HibernateTemplateEx.getInstance().saveOrUpdate(put);
		return actTaskHandle();

	}
	/**
	 * 
	 * @return frame页面
	 */
	public Object actTaskHandlePortal() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);
		return success();
	}
	public Object actTaskHandle() {

		// 客户基本信息
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		// 根据caseid和合同号查询汇总信息
		SQL hql = SQL.begin().sql("from ContractSum where caseId=?", caseId)
				.sql(" and contractNo=?", contractNo).end();
		ContractSum caseSum = (ContractSum) HibernateTemplateEx.getInstance()
				.findOneByHql(hql);
		String contractId = caseSum.getContractId().toString();
		this.setTransientVar("caseSum", caseSum);

		SQL sqlfee = SQL
				.begin()
				.sql("select t.*,t1.charge_dsc from ctr_charge_receivable t ")
				.sql("left join CHARGE_TYPE_CODE t1 on t.charge_cde=t1.charge_cde ")
				.sql("where t.contract_id=?", contractId).end();

		List feeList = JdbcTemplateEx.getInstance().find(sqlfee);

		Double etFee = 0.0; // 提前还款手续费
		Double collectionFee = 0.0; // 催收工本费
		if (feeList == null || feeList.size() == 0) {
			etFee = 0.0;
			collectionFee = 0.0;
		} else {
			for (int i = 0; i < feeList.size(); i++) {
				Map map2 = (Map) feeList.get(i);

				if (map2.get("charge_cde").toString().equals("00016")) {

					etFee = etFee
							+ ((java.math.BigDecimal) map2.get("charge_amt"))
									.doubleValue();

				}
				if (map2.get("charge_cde").toString().equals("00121")) {
					collectionFee = collectionFee
							+ ((java.math.BigDecimal) map2.get("charge_amt"))
									.doubleValue();
				}

			}
		}

		BigDecimal litiFee = new BigDecimal(0);

		litiFee = (new SMEContentMapGenerator(caseId, contractNo).getLitiFee());

		BigDecimal realCarPrice = new BigDecimal(0);// 车辆价格
		/*SQL sqlcarPrice = SQL
				.begin()
				.sql("select t4.vehicle_amt from contract_asset t1 ")
				.sql("left join vehicle_information t2 on t1.asset_id=t2.asset_id ")
				.sql("left join asset_invoice t4 on t1.asset_id=t4.asset_id  ")
				.sql("where t1.CONTRACT_ID=?", contractId).end();
		List carPriceList = JdbcTemplateEx.getInstance().find(sqlcarPrice);
		if (carPriceList != null && carPriceList.size() != 0) {
			Map map = (Map) carPriceList.get(0);
			realCarPrice = (BigDecimal) map.get("vehicle_amt");
		}*/

		// 收车登记录入的收车信息
//		SQL repossEntryhql = SQL.begin().sql("from RepossEntry where caseId=?",caseId)
//				.sql(" and contractNo=?",contractNo).end();
		RepossEntry repossinfo = RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
				//(RepossEntry)HibernateTemplateEx.getInstance().findOneByHql(repossEntryhql);
		/*RepossEntry repossinfo = (RepossEntry) HibernateTemplateEx
				.getInstance().get(RepossEntry.class, caseId);*/

		CarInfoMain carInfoMain =RepossHelper.getInstance().getCarInfoMainByContractNo(caseId, contractNo);
				//(CarInfoMain) HibernateTemplateEx.getInstance().get(CarInfoMain.class, caseId);

		// 车辆处理信息
		RepossProcess rpinfo = RepossHelper.getInstance().getRepossProcessByContractNo(caseId, contractNo);
		//(RepossProcess) HibernateTemplateEx.getInstance().get(RepossProcess.class, caseId);

		// 放车信息
		RepossPut putinfo = RepossHelper.getInstance().getRepossPutByContractNo(caseId, contractNo);
		//(RepossPut) HibernateTemplateEx.getInstance().get( RepossPut.class, caseId);

		// 评估价信息
		//SQL sqlEstimate = SQL.begin().sql("select o from AssessEstimate o ") .sql("where o.caseId=?", caseId) .sql("and o.assessCompany=?", "Red BooK").end();
		AssessEstimate redbook = RepossHelper.getInstance().getAssessEstimateByContractNo(caseId, contractNo, "Red BooK");
		//(AssessEstimate) HibernateTemplateEx .getInstance().findOneByHql(sqlEstimate);
		Double redBookPrice = 0.0; // Readbook车辆评估价格
		if (redbook == null) {
			redBookPrice = null;
		} else {
			redBookPrice = redbook.getAssessPrice();
		}

		//SQL sqlEs = SQL .begin() .sql("select * from BD_ASSESS_ESTIMATE bae where bae.CASE_ID =?", caseId).end();
		List estimateList =  RepossHelper.getInstance().getAssessEstimateList(caseId, contractNo);//JdbcTemplateEx.getInstance().find(sqlEs);

		Double averageEstimate = 0.0;
		Double totalEstimate = 0.0; // 其他第三方评估公司报价总计

		if (estimateList == null || estimateList.size() == 0) {
			averageEstimate = null;
			totalEstimate = null;
		} else {
			for (int i = 0; i < estimateList.size(); i++) {
				Map map0 = (Map) estimateList.get(i);
				if (map0.get("ASSESS_COMPANY").equals("Red BooK")) {
					continue;
				} else {
					totalEstimate = totalEstimate
							+ ((java.math.BigDecimal) map0.get("ASSESS_PRICE"))
									.doubleValue();

				}
			}
		}

		if (redBookPrice == null) {
			averageEstimate = null;
		} else {
			averageEstimate = (totalEstimate + redBookPrice)
					/ estimateList.size(); // Redbook报价与第三方报价的平均价
		}

		Double distanceAmt = 0.0;
		Double clinchPrice = 0.0;
		if (rpinfo == null) {
			distanceAmt = null;
		} else {
			if (rpinfo.getClinchPrice() != null && averageEstimate != null) {
				distanceAmt = rpinfo.getClinchPrice() - averageEstimate; // 实际成交价格与平均报价的差额
			} else {
				distanceAmt = null;
			}
		}

		Double distancePers = 0.0;
		String distancePersString = null;
		if (distanceAmt == null || averageEstimate == null) {
			distancePers = null;
		} else {
			distancePers = distanceAmt / averageEstimate * 100;
			BigDecimal df = new BigDecimal(distancePers);
			distancePers = df.setScale(2, BigDecimal.ROUND_HALF_UP)
					.doubleValue();
			distancePersString = distancePers.toString() + "%";
		}

		// 第三方评估公司报价
		//SQL sqlList = SQL.begin().sql("select o from AssessEstimate o ") .sql("where o.caseId=?", caseId).end();
		List companyAssess =  RepossHelper.getInstance().getAssessEstimateObjList(caseId, contractNo);
		//HibernateTemplateEx.getInstance().findByHQL( sqlList);

		// 买车人报价
		SQL sqlBuyer = SQL.begin().sql("select o from BuyerPrice o ")
				.sql("where o.caseId=?", caseId)
				.sql("  order by o.buyerPrice DESC")

				.end();
		List BuyerPrice = RepossHelper.getInstance().getBuyerPriceList(caseId, contractNo);//HibernateTemplateEx.getInstance().findByHQL(sqlBuyer);
		BuyerPrice BPrice = RepossHelper.getInstance().getBuyerPriceByContractNo(caseId, contractNo, null);// (BuyerPrice) HibernateTemplateEx.getInstance() .findOneByHql(sqlBuyer);

		Double highestPrice = null; // 最高报价
		if (BPrice == null) {
			highestPrice = null;
		} else {
			if (BPrice.getBuyerPrice() != null) {
				highestPrice = BPrice.getBuyerPrice();
			} else {
				highestPrice = null;
			}
		}
		// 实际买车天数
		Long sellCardays = null;

		if (rpinfo == null) {
			sellCardays = null;
		} else {
			if (rpinfo.getCarSellTime() != null
					&& repossinfo.getRepossDate() != null) {
				sellCardays = getQuot(rpinfo.getCarSellTime(),
						repossinfo.getRepossDate());
			} else {
				sellCardays = null;
			}
		}
		// 距标准卖车时间差距
		Long DaysFromStandardSellDays = null;
		if (sellCardays != null) {
			DaysFromStandardSellDays = 30 - sellCardays;
		}

		// 车辆处置备注
		//SQL sqlMemo = SQL.begin().sql("select * from BD_REPOSS_MEMO t ") .sql("where t.CASE_ID=?", caseId) .sql("  order by t.ADD_TIME DESC").end();
		List repossMemo = RepossHelper.getInstance().getRepossMemoList(caseId, contractNo);//JdbcTemplateEx.getInstance().find(sqlMemo);

		// 车辆处置编辑或者查看权限

		SQL csusersql = SQL
				.begin()
				.sql("select count(1)  from  sm_system_param  ssp,sm_role_position srp where ssp.param_name in  ('SME_REPOSS_ROLE')  and ssp.PARAM_VALUE = srp.role_id   and srp.position_id = ?",
						this.getPositionId()).end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		int count = Integer.valueOf(csuser.get("count(1)").toString());
		String editPower = count > 0 ? "Y" : "N";

		// 发动机号
		String engineNbr = caseSum.getEngineNo();
		this.setTransientVar("repossMemo", repossMemo);
		this.setTransientVar("litiFee", litiFee);
		this.setTransientVar("highestPrice", highestPrice);
		this.setTransientVar("distancePers", distancePersString);
		this.setTransientVar("distanceAmt", distanceAmt);
		this.setTransientVar("averageEstimate", averageEstimate);
		this.setTransientVar("redBookPrice", redBookPrice);
		this.setTransientVar("BuyerPrice", BuyerPrice);
		this.setTransientVar("companyAssess", companyAssess);
		this.setTransientVar("feeList", feeList);
		this.setTransientVar("repossinfo", repossinfo);
		this.setTransientVar("rpinfo", rpinfo);
		this.setTransientVar("putinfo", putinfo);
		this.setTransientVar("collectionFee", collectionFee);
		this.setTransientVar("etFee", etFee);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);
		
		this.setTransientVar("contractId", contractId);
		this.setTransientVar("sellCardays", sellCardays);
		this.setTransientVar("realCarPrice", realCarPrice);
		this.setTransientVar("DaysFromStandardSellDays",
				DaysFromStandardSellDays);
		this.setTransientVar("editPower", editPower);
		this.setTransientVar("carInfoMain", carInfoMain);

		return success();
	}

	// pre添加评估价
	public Object actPreAddEstimate() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		SQL sqlList = SQL.begin().sql("select ac from AssessCompany ac").end();
		List assessCompany = HibernateTemplateEx.getInstance().findByHQL(
				sqlList);

		this.setTransientVar("caseId", caseId);
		this.setTransientVar("assessCompany", assessCompany);
		this.setTransientVar("contractNo", contractNo);

		return success();
	}

	// 添加评估价
	public Object actAddEstimate() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		String assessCompany = request("assessCompany").stringValue();
		Double assessPrice = request("assessPrice").doubleValue();
		if (assessPrice == 0x0.0000000000001P-1022) {
			assessPrice = null;
		}
		Date estimateDate = request("assessTime").dateValue();
		String assessRecord = request("assessRecord").stringValue();
		String assessMode = request("assessMode").stringValue();

		Date addDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		addDate = DateUtils.getBusinessDate("0001");

		String operator = this.getUserId();

		//SQL sqlList = SQL.begin().sql("select o from AssessEstimate o ") .sql("where o.caseId=?", caseId) .sql("and o.assessCompany=?", assessCompany).end();
		AssessEstimate Company =  RepossHelper.getInstance().getAssessEstimateByContractNo(caseId, contractNo, assessCompany);
		//(AssessEstimate) HibernateTemplateEx .getInstance().findOneByHql(sqlList);
		if (Company == null) {
			Company = new AssessEstimate();
			Company.setCaseId(caseId);
			Company.setAssessCompany(assessCompany);
			Company.setContractNo(contractNo);
		}

		Company.setAddTime(addDate);
		Company.setAssessMode(assessMode);
		Company.setAssessPrice(assessPrice);
		Company.setAssessRecord(assessRecord);
		Company.setEstimateDate(estimateDate);
		Company.setOperator(operator);

		HibernateTemplateEx.getInstance().saveOrUpdate(Company);

		this.setTransientVar("type", "saved");
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);

		return success();
	}

	// pre编辑评估价
	public Object actPreUpdateEstimate() {
		String caseId = request("caseId").stringValue();
		String estimateId = request("estimateId").stringValue();

		AssessEstimate ae = (AssessEstimate) HibernateTemplateEx.getInstance()
				.get(AssessEstimate.class, estimateId);
		this.setTransientVar("estimate", ae);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("estimateId", estimateId);

		return success();
	}

	// 编辑评估价
	public Object actUpdateEstimate() {
		String caseId = request("caseId").stringValue();
		String estimateId = request("estimateId").stringValue();

		Double assessPrice = request("assessPrice").doubleValue();
		if (assessPrice == 0x0.0000000000001P-1022) {
			assessPrice = null;
		}
		Date estimateDate = request("assessTime").dateValue();
		String assessRecord = request("assessRecord").stringValue();
		String assessMode = request("assessMode").stringValue();

		Date addDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		addDate = DateUtils.getBusinessDate("0001");

		String operator = this.getUserId();

		AssessEstimate ae = (AssessEstimate) HibernateTemplateEx.getInstance()
				.get(AssessEstimate.class, estimateId);
		ae.setAddTime(addDate);
		ae.setAssessMode(assessMode);
		ae.setAssessPrice(assessPrice);
		ae.setAssessRecord(assessRecord);
		ae.setEstimateDate(estimateDate);
		ae.setOperator(operator);

		HibernateTemplateEx.getInstance().saveOrUpdate(ae);

		this.setTransientVar("type", "saved");
		this.setTransientVar("caseId", caseId);

		return success();
	}

	// 删除评估价
	public Object actRemoveEstimate() {
		String estimateId = request("estimateId").stringValue();
		String caseId = request("caseId").stringValue();

		AssessEstimate ae = (AssessEstimate) HibernateTemplateEx.getInstance()
				.get(AssessEstimate.class, estimateId);
		if (ae != null) {
			HibernateTemplateEx.getInstance().delete(ae);
		}

		return this.actTaskHandle();
	}

	// pre添加买车人报价
	public Object actPreAddBuyerPrice() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("caseId", caseId);
		return success();
	}

	// 添加买车人报价
	public Object actAddBuyerPrice() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		String buyerName = request("buyerName").stringValue();
		Double buyerPrice = request("buyerPrice").doubleValue();
		if (buyerPrice == 0x0.0000000000001P-1022) {
			buyerPrice = null;
		}
		Date buyerPriceDate = request("buyerPriceDate").dateValue();
		String buyerPhone = request("buyerPhone").stringValue();
		String buyerPriceMode = request("buyerPriceMode").stringValue();

		Date addDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		addDate = DateUtils.getBusinessDate("0001");

		String operator = this.getUserId();

		//SQL sqlList = SQL.begin().sql("select o from BuyerPrice o ") .sql("where o.caseId=?", caseId) .sql("and o.buyerName=?", buyerName).end();
		BuyerPrice Buyer = RepossHelper.getInstance().getBuyerPriceByContractNo(caseId, contractNo, buyerName);//(BuyerPrice) HibernateTemplateEx.getInstance()  .findOneByHql(sqlList);
		if (Buyer == null) {
			Buyer = new BuyerPrice();
			Buyer.setCaseId(caseId);
			Buyer.setBuyerName(buyerName);
			Buyer.setContractNo(contractNo);
		}

		Buyer.setAddTime(addDate);
		Buyer.setBuyerPhone(buyerPhone);
		Buyer.setBuyerPrice(buyerPrice);
		Buyer.setBuyerPriceDate(buyerPriceDate);
		Buyer.setBuyerPriceMode(buyerPriceMode);
		Buyer.setOperator(operator);

		HibernateTemplateEx.getInstance().saveOrUpdate(Buyer);

		this.setTransientVar("type", "saved");
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);

		return success();
	}

	// pre编辑买车人报价
	public Object actPreUpdateBuyerPrice() {
		String caseId = request("caseId").stringValue();
		String buyerPriceId = request("buyerPriceId").stringValue();

		BuyerPrice price = (BuyerPrice) HibernateTemplateEx.getInstance().get(
				BuyerPrice.class, buyerPriceId);
		this.setTransientVar("price", price);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("buyerPriceId", buyerPriceId);

		return success();
	}

	// 编辑买车人报价
	public Object actUpdateBuyerPrice() {
		String caseId = request("caseId").stringValue();
		String buyerPriceId = request("buyerPriceId").stringValue();

		Double buyerPrice = request("buyerPrice").doubleValue();
		if (buyerPrice == 0x0.0000000000001P-1022) {
			buyerPrice = null;
		}
		Date buyerPriceDate = request("buyerPriceDate").dateValue();
		String buyerPriceMode = request("buyerPriceMode").stringValue();
		String buyerPhone = request("buyerPhone").stringValue();

		Date addDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		addDate = DateUtils.getBusinessDate("0001");

		String operator = this.getUserId();

		BuyerPrice Buyer = (BuyerPrice) HibernateTemplateEx.getInstance().get(
				BuyerPrice.class, buyerPriceId);
		Buyer.setAddTime(addDate);
		Buyer.setBuyerPhone(buyerPhone);
		Buyer.setBuyerPrice(buyerPrice);
		Buyer.setBuyerPriceMode(buyerPriceMode);
		Buyer.setBuyerPriceDate(buyerPriceDate);
		Buyer.setOperator(operator);

		HibernateTemplateEx.getInstance().saveOrUpdate(Buyer);

		this.setTransientVar("type", "saved");
		this.setTransientVar("caseId", caseId);

		return success();
	}

	// 删除买车人报价
	public Object actRemoveBuyerPrice() {
		String buyerPriceId = request("buyerPriceId").stringValue();
		String caseId = request("caseId").stringValue();

		BuyerPrice bp = (BuyerPrice) HibernateTemplateEx.getInstance().get(
				BuyerPrice.class, buyerPriceId);
		if (bp != null) {
			HibernateTemplateEx.getInstance().delete(bp);
		}

		return this.actTaskHandle();
	}

	// add by YuQi 計算日期之前天數差值 方法
	public static long getQuot(Date date1, Date date2) {
		long quot = 0;
		try {
			quot = date1.getTime() - date2.getTime();
			quot = quot / 1000 / 60 / 60 / 24;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return quot;
	}

	// 预添加车辆处置备注
	public Object actPreAddMemo() {
		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);
		String contractNo = request("contractNo").stringValue();
		this.setTransientVar("contractNo", contractNo);
		
		return success();
	}

	// 添加车辆处置备注
	public Object actAddMemo() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		
		String repossMemo = request("repossMemo").stringValue();
		Date addDate = new java.util.Date(); // 让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		addDate = DateUtils.getBusinessDate("0001");

		String operator = this.getUserId();

		RepossMemo repossM = new RepossMemo();
		repossM.setContractNo(contractNo);
		repossM.setAddTime(addDate);
		repossM.setCaseId(caseId);
		repossM.setRepossMemo(repossMemo);
		repossM.setOperator(operator);
		HibernateTemplateEx.getInstance().save(repossM);
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("type", "saved");
		this.setTransientVar("caseId", caseId);

		return success();
	}

	/**
	 * 
	 * add by 20151026
	 * 
	 * @return
	 */
	public Object actQueryRegistList() {
		String bizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SQL sqlStr = SQL.begin()
				.sql("SELECT PARAM_VALUE FROM SM_SYSTEM_PARAM ")
				.sql(" WHERE PARAM_NAME = ?", "REG_DAY_LIMIT").end();
		Map sqlResultList = JdbcTemplateEx.getInstance().findFirst(sqlStr);
		String paramValue = "";
		if (sqlResultList != null) {
			paramValue = sqlResultList.get("PARAM_VALUE").toString();
		}

		// 只能登记赎回自己登记收车的案件
		SqlBuilder sqlBuilder = SQL
				.begin()
				.sql("select t1.CASE_ID,t2.CONTRACT_ID,t2.STATE_NME,t2.CITY_NME, "
						+ "t2.BUSINESS_PARTNER_NME,t2.CONTRACT_NO,t2.OVERDUE_DD,t2.RESIDUAL_TOTAL_AMT,"
						+ "t1.IS_SEAL,t1.PARKING_LOCATION,(am.asset_dsc||'  '||abc.asset_brand_dsc) as CAR_STYLE,t1.VEHICLE_REG_NBR, t1.HANDOVER_WISH,"
						+ " t1.IS_BUYBACK,t3.region_name,t4.user_id "
						+ "from  bd_reposs_entry t1 ")
				.sql("left join cm_contract_sum t2 on t1.contract_no=t2.contract_no ")
				.sql("left join CT_REGION t3 on t2.REGION_CDE=t3.REGION_CODE ")
				.sql("left join BD_REPOSS_PROCESS t4 on t1.contract_no=t4.contract_no ")
				.sql("left join contract_asset ca on ca.contract_id=t2.contract_id ")
				.sql("left join asset_main am on am.asset_id=ca.asset_id ")
				.sql("left join vehicle_information vi on vi.asset_id=ca.asset_id ")
				.sql("left join asset_brand_code abc on abc.asset_brand_cde=vi.asset_brand_cde ")
				.sql("where (to_date('" + bizDate
						+ "','yyyy-MM-dd') - t1.entry_date) ")
				.sql("<= ? and ", paramValue)
				.sql(" t1.OPERATOR = ?", this.getUserId());

		// join 关联任务

		// sqlBuilder=RepossHelper.getSqlBuilder(this.getPositionId(),
		// this.getUserId(), sqlBuilder);

		String isBuyBack = request("isBuyBack").stringValue();
		if (isBuyBack != null && !isBuyBack.equals("")) {
			sqlBuilder.sql(" and t1.IS_BUYBACK=?", isBuyBack).end();
		}
		sqlBuilder.sql(" order by t1.IS_BUYBACK,t2.contract_no ");

		SQL sql = sqlBuilder.end();
		PageModel pageModel = new PageModel(JdbcTemplateEx.getInstance(),
				sqlBuilder.end());
		int pageNo = request("moveToPage").intValue();
		List repossList = pageModel.fetchPage(pageNo);

		this.setTransientVar("repossList", repossList);
		this.setTransientVar("isBuyBack", isBuyBack);
		this.setTransientVar("pageModel", pageModel);

		return success();
	}

	public Object actToRegBuyback() {

		// 客户基本信息
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		// String contractId = request("contractId").stringValue();
		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
				.get(CaseSumNew.class, caseId);
		String contractId = caseSum.getContractId().toString();
		this.setTransientVar("caseSum", caseSum);

		SQL sqlfee = SQL
				.begin()
				.sql("select t.*,t1.charge_dsc from ctr_charge_receivable t ")
				.sql("left join CHARGE_TYPE_CODE t1 on t.charge_cde=t1.charge_cde ")
				.sql("where t.contract_id=?", contractId).end();

		List feeList = JdbcTemplateEx.getInstance().find(sqlfee);

		Double etFee = 0.0; // 提前还款手续费
		Double collectionFee = 0.0; // 催收工本费
		if (feeList == null || feeList.size() == 0) {
			etFee = 0.0;
			collectionFee = 0.0;
		} else {
			for (int i = 0; i < feeList.size(); i++) {
				Map map2 = (Map) feeList.get(i);

				if (map2.get("charge_cde").toString().equals("00016")) {

					etFee = etFee
							+ ((java.math.BigDecimal) map2.get("charge_amt"))
									.doubleValue();

				}
				if (map2.get("charge_cde").toString().equals("00121")) {
					collectionFee = collectionFee
							+ ((java.math.BigDecimal) map2.get("charge_amt"))
									.doubleValue();
				}

			}
		}

		BigDecimal litiFee = new BigDecimal(0);

		litiFee = (new ContentMapGenerator(caseId).getLitiFee());

		BigDecimal realCarPrice = new BigDecimal(0);// 车辆价格
	/*	SQL sqlcarPrice = SQL
				.begin()
				.sql("select t4.vehicle_amt from contract_asset t1 ")
				.sql("left join vehicle_information t2 on t1.asset_id=t2.asset_id ")
				.sql("left join asset_invoice t4 on t1.asset_id=t4.asset_id  ")
				.sql("where t1.CONTRACT_ID=?", contractId).end();
		List carPriceList = JdbcTemplateEx.getInstance().find(sqlcarPrice);
		if (carPriceList != null && carPriceList.size() != 0) {
			Map map = (Map) carPriceList.get(0);
			realCarPrice = (BigDecimal) map.get("vehicle_amt");
		}*/

		// 收车登记录入的收车信息
		RepossEntry repossinfo = RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
				//(RepossEntry) HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);

		// 车辆处理信息
		RepossProcess rpinfo = (RepossProcess) HibernateTemplateEx
				.getInstance().get(RepossProcess.class, caseId);

		// 放车信息
		RepossPut putinfo =RepossHelper.getInstance().getRepossPutByContractNo(caseId, contractNo);// (RepossPut) HibernateTemplateEx.getInstance().get( RepossPut.class, caseId);

		// 评估价信息
		//SQL sqlEstimate = SQL.begin().sql("select o from AssessEstimate o ") .sql("where o.caseId=?", caseId) .sql("and o.assessCompany=?", "Red BooK").end();
		AssessEstimate redbook = RepossHelper.getInstance().getAssessEstimateByContractNo(caseId, contractNo, "Red BooK");
				//(AssessEstimate) HibernateTemplateEx .getInstance().findOneByHql(sqlEstimate);
		Double redBookPrice = 0.0; // Readbook车辆评估价格
		if (redbook == null) {
			redBookPrice = null;
		} else {
			redBookPrice = redbook.getAssessPrice();
		}

		//SQL sqlEs = SQL .begin() .sql("select * from BD_ASSESS_ESTIMATE bae where bae.CASE_ID =?", caseId).end();
		List estimateList =  RepossHelper.getInstance().getAssessEstimateList(caseId, contractNo);//JdbcTemplateEx.getInstance().find(sqlEs);

		Double averageEstimate = 0.0;
		Double totalEstimate = 0.0; // 其他第三方评估公司报价总计

		if (estimateList == null || estimateList.size() == 0) {
			averageEstimate = null;
			totalEstimate = null;
		} else {
			for (int i = 0; i < estimateList.size(); i++) {
				Map map0 = (Map) estimateList.get(i);
				if (map0.get("ASSESS_COMPANY").equals("Red BooK")) {
					continue;
				} else {
					totalEstimate = totalEstimate
							+ ((java.math.BigDecimal) map0.get("ASSESS_PRICE"))
									.doubleValue();

				}
			}
		}

		if (redBookPrice == null) {
			averageEstimate = null;
		} else {
			averageEstimate = (totalEstimate + redBookPrice)
					/ estimateList.size(); // Redbook报价与第三方报价的平均价
		}

		Double distanceAmt = 0.0;
		Double clinchPrice = 0.0;
		if (rpinfo == null) {
			distanceAmt = null;
		} else {
			if (rpinfo.getClinchPrice() != null && averageEstimate != null) {
				distanceAmt = rpinfo.getClinchPrice() - averageEstimate; // 实际成交价格与平均报价的差额
			} else {
				distanceAmt = null;
			}
		}

		Double distancePers = 0.0;
		String distancePersString = null;
		if (distanceAmt == null || averageEstimate == null) {
			distancePers = null;
		} else {
			distancePers = distanceAmt / averageEstimate * 100;
			BigDecimal df = new BigDecimal(distancePers);
			distancePers = df.setScale(2, BigDecimal.ROUND_HALF_UP)
					.doubleValue();
			distancePersString = distancePers.toString() + "%";
		}

		// 第三方评估公司报价
		//SQL sqlList = SQL.begin().sql("select o from AssessEstimate o ") .sql("where o.caseId=?", caseId).end();
		List companyAssess = RepossHelper.getInstance().getAssessEstimateObjList(caseId, contractNo);
		//HibernateTemplateEx.getInstance().findByHQL( sqlList);

		// 买车人报价
		SQL sqlBuyer = SQL.begin().sql("select o from BuyerPrice o ")
				.sql("where o.caseId=?", caseId)
				.sql("  order by o.buyerPrice DESC")

				.end();
		List BuyerPrice = HibernateTemplateEx.getInstance().findByHQL(sqlBuyer);
		BuyerPrice BPrice = (BuyerPrice) HibernateTemplateEx.getInstance()
				.findOneByHql(sqlBuyer);

		Double highestPrice = null; // 最高报价
		if (BPrice == null) {
			highestPrice = null;
		} else {
			if (BPrice.getBuyerPrice() != null) {
				highestPrice = BPrice.getBuyerPrice();
			} else {
				highestPrice = null;
			}
		}
		// 实际买车天数
		Long sellCardays = null;

		if (rpinfo == null) {
			sellCardays = null;
		} else {
			if (rpinfo.getCarSellTime() != null
					&& repossinfo.getRepossDate() != null) {
				sellCardays = getQuot(rpinfo.getCarSellTime(),
						repossinfo.getRepossDate());
			} else {
				sellCardays = null;
			}
		}
		// 距标准卖车时间差距
		Long DaysFromStandardSellDays = null;
		if (sellCardays != null) {
			DaysFromStandardSellDays = 30 - sellCardays;
		}

		// 车辆处置备注
		SQL sqlMemo = SQL.begin().sql("select * from BD_REPOSS_MEMO t ")
				.sql("where t.CASE_ID=?", caseId)
				.sql("  order by t.ADD_TIME DESC").end();
		List repossMemo = JdbcTemplateEx.getInstance().find(sqlMemo);

		// 车辆处置编辑或者查看权限

		SQL csusersql = SQL
				.begin()
				.sql("select count(1)  from  sm_system_param  ssp,sm_role_position srp where ssp.param_name in  ('REPOSS_ROLE')  and ssp.PARAM_VALUE = srp.role_id   and srp.position_id = ?",
						this.getPositionId()).end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		int count = Integer.valueOf(csuser.get("count(1)").toString());
		String editPower = count > 0 ? "Y" : "N";

		// 发动机号
		String engineNbr = caseSum.getEngineNo();
		this.setTransientVar("repossinfo", repossinfo);
		this.setTransientVar("rpinfo", rpinfo);
		this.setTransientVar("engineNbr", engineNbr);

		return success();
	}

	public Object actBuybackReg() {
		final String caseId = request("caseId").stringValue();
		final RedeemRegister redeemReg = new RedeemRegister();
		final String contractNo = request("contractNo").stringValue();
		redeemReg.setCaseId(caseId);
		redeemReg.setContractNo( contractNo );
		redeemReg.setCarHandleMode(request("carHandleMode").stringValue());
		redeemReg.setCarPutTime(request("carPutTime").dateValue());
		redeemReg.setOptUser(this.getUserId());
		redeemReg
				.setTransactionPrice(request("transactionPrice").doubleValue());
		redeemReg.setOptPosition(this.getPositionId());
		redeemReg.setOptTime(DateUtils.getBusinessDate("0001"));
		// 同步更新车辆处置信息中的信息
		try {
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							HibernateTemplateEx.getInstance().saveOrUpdate(
									redeemReg);
							RepossProcess repossProcess = RepossHelper.getInstance().getRepossProcessByContractNo(caseId, contractNo);
									//(RepossProcess) HibernateTemplateEx .getInstance().get(RepossProcess.class, caseId);
							if (repossProcess == null) {
								repossProcess = new RepossProcess();
								repossProcess.setCaseId(caseId);
							}
							repossProcess.setCarHandleMode(redeemReg
									.getCarHandleMode());
							repossProcess.setCarPutTime(redeemReg
									.getCarPutTime());
							repossProcess.setClinchPrice(redeemReg
									.getTransactionPrice());
							HibernateTemplateEx.getInstance().save(
									repossProcess);
							return null;
						}
					});
		} catch (Exception e) {
			logger.error(e.toString());
			this.setTransientVar("ajaxString", "N");
			return finish();
		}
		this.setTransientVar("ajaxString", "Y");
		return finish();
	}

}
