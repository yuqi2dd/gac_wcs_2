package net.atos.wcs.docexport;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litiga.LitigaDetail;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmt;
import net.atos.wcs.task.helper.TaskHelper;
import net.atos.wcs.writeoff.service.BatchWrireoffHandler;

public class ContentMapGenerator {

	private static final String BORROWER = "00003";
	private static final String COBORROWER = "00004";
	private static final String GUARANTOR = "00005";
	private static final String NAME = "name";
	private static final String ID = "id";
	private static final String GENDER = "gender";
	private static final String DOB = "dob";

	private String caseId;
	private CaseSumNew caseSum;
	private Writeoffs wf;
	private WriteoffAmt wa;
	private String contractId;
	private boolean isWriteoff;
	private boolean isBeforeUat2;//是否在UAT2上线前发起的核销
	private LitigaDetail litigaDetail;
	private Map<String, Object> basicContentMap1;
	private Map<String, Object> basicContentMap2;
	private Map<String, Object> basicContentMap3;

	public ContentMapGenerator(String caseId) {
		this.caseId = caseId;
		this.caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(
				CaseSumNew.class, caseId);
		String writeoffHql = "from Writeoffs wo where wo.caseId=?";
		List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(writeoffHql,caseId);
		if(woList!=null && woList.size()>0){
			this.wf = woList.get(0);
		}
		this.wa=BatchWrireoffHandler.getInstance().getWriteoffAmtByContractNo(caseId, null);
				//(WriteoffAmt) HibernateTemplateEx.getInstance().get(WriteoffAmt.class, caseId);
		this.contractId = caseSum.getContractId().toString();
		/*if(caseSum.getRequestStatusCde()!=null&&caseSum.getWriteOffFlag()!=null){
			this.showZero = (!caseSum.getWriteOffFlag().equals("Y"))
				&&((caseSum.getRequestStatusCde().equals("25"))
				||(caseSum.getRequestStatusCde().equals("24")));
		}
		else {
			this.showZero =false;
		}*/
		if(caseSum.getWriteOffFlag()!=null&&caseSum.getWriteOffFlag().equals("Y")){
			this.isWriteoff = true;
			this.isBeforeUat2=getIsbeforeuat2(this.wf);
			System.out.println(this.isBeforeUat2);
		}
		else {
			this.isWriteoff =false;
		}
		
		
	}
	public static boolean getIsbeforeuat2(Writeoffs wf){
		//核销申请日期
		Date writeoffApproveDate=wf.getApprovedDate();
		boolean isBeforeUat2=false;
		SQL uat2OnlineTimeSql = SQL.begin().sql("select PARAM_VALUE  from  sm_system_param  ssp where param_name ='UAT2_ONLINE_TIME'").end();
		Map uat2OnlineTimeMap = JdbcTemplateEx.getInstance().findFirst(uat2OnlineTimeSql);
		String  uat2OnlineTimeString=(String) uat2OnlineTimeMap.get("PARAM_VALUE");
		SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");//小写的mm表示的是分钟  
		Date uat2OnlineTime=null;
		try {
			uat2OnlineTime = sdf.parse(uat2OnlineTimeString);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}  
		
		
		if(writeoffApproveDate.getTime()<uat2OnlineTime.getTime()){
			isBeforeUat2=true;
		}
		else{
			isBeforeUat2=false;
		}
		
		return isBeforeUat2;
	}

	public Map<String, Object> getContentMapByDocType(String docType) {
		Map<String, Object> contentMap = new HashMap<String, Object>();
		PlaceHolder[] holderArray = DocExportHelper
				.getHolderArrayByDocType(docType);
		for (PlaceHolder holder : holderArray)
			contentMap.put(holder.getPlaceHolder(), getContentByHolder(holder));
		return contentMap;
	}

	public Object getContentByHolder(PlaceHolder holder) {

		switch (holder) {

		case BORROWER_NAME:
			return caseSum.getBusinessPartnerName();

		case BORROWER_ID:
			return caseSum.getBpMain().getBusinessPartnerNbr();

		case BORROWER_GENDER:
			if (basicContentMap1 == null)
				basicContentMap1 = this.getBasicInfo(BORROWER);
			return basicContentMap1.get(GENDER);

		case BORROWER_DOB:
			if (basicContentMap1 == null)
				basicContentMap1 = this.getBasicInfo(BORROWER);
			return basicContentMap1.get(DOB);

		case BORROWER_HOME_ADDR:
			if (basicContentMap1 == null)
				basicContentMap1 = this.getBasicInfo(BORROWER);
			return this.getAdress(BORROWER);

		case BORROWER_PHONE:
			if (basicContentMap1 == null)
				basicContentMap1 = this.getBasicInfo(BORROWER);
			return this.getPhone(BORROWER);

		case COBORROWER_NAME:
			if (basicContentMap2 == null)
				basicContentMap2 = this.getBasicInfo(COBORROWER);
			if(basicContentMap2.get(NAME)==null){
				return "______________";
			}
			return basicContentMap2.get(NAME);

		case COBORROWER_ID:
			if (basicContentMap2 == null)
				basicContentMap2 = this.getBasicInfo(COBORROWER);
			if(basicContentMap2.get(ID)==null){
				return "________________________";
			}
			return basicContentMap2.get(ID);

		case COBORROWER_GENDER:
			if (basicContentMap2 == null)
				basicContentMap2 = this.getBasicInfo(COBORROWER);
			if(basicContentMap2.get(GENDER)==null){
				return "_______";
			}
			return basicContentMap2.get(GENDER);

		case COBORROWER_DOB:
			if (basicContentMap2 == null)
				basicContentMap2 = this.getBasicInfo(COBORROWER);
			if(basicContentMap2.get(DOB)==null){
				return "_____________";
			}
			return basicContentMap2.get(DOB);

		case COBORROWER_HOME_ADDR:
			if (basicContentMap2 == null)
				basicContentMap2 = this.getBasicInfo(COBORROWER);
			return this.getAdress(COBORROWER);

		case COBORROWER_PHONE:
			if (basicContentMap2 == null)
				basicContentMap2 = this.getBasicInfo(COBORROWER);
			return this.getPhone(COBORROWER);

		case GUARANTOR_NAME:
			if (basicContentMap3 == null)
				basicContentMap3 = this.getBasicInfo(GUARANTOR);
			return basicContentMap3.get(NAME);

		case GUARANTOR_ID:
			if (basicContentMap3 == null)
				basicContentMap3 = this.getBasicInfo(GUARANTOR);
			return basicContentMap3.get(ID);

		case GUARANTOR_GENDER:
			if (basicContentMap3 == null)
				basicContentMap3 = this.getBasicInfo(GUARANTOR);
			return basicContentMap3.get(GENDER);

		case GUARANTOR_DOB:
			if (basicContentMap3 == null)
				basicContentMap3 = this.getBasicInfo(GUARANTOR);
			return basicContentMap3.get(DOB);

		case GUARANTOR_HOME_ADDR:
			if (basicContentMap3 == null)
				basicContentMap3 = this.getBasicInfo(GUARANTOR);
			return this.getAdress(GUARANTOR);

		case GUARANTOR_PHONE:
			if (basicContentMap3 == null)
				basicContentMap3 = this.getBasicInfo(GUARANTOR);
			return this.getPhone(GUARANTOR);

		case FINANCIAL_AMT: //贷款金额
			return caseSum.getFinancedAmt();

		case RESI_PRI_AMT: //剩余贷款本金
			return isWriteoff ? wf.getPackagePrincipal() : caseSum.getResiduePrincipalAmt();

		case OD_INTEREST_AMT:  //到期利息
			return isWriteoff ? wa.getOdInterestAmt() : caseSum.getOdInterestAmt();

		case RECE_INT_AMT:  //应收利息
			return isWriteoff ? wa.getUndueInterestAmt() : this.getReceInt();
			
		case RE_TOT_INT_AMT: //尙欠利息 
			return isWriteoff ? wa.getOdInterestAmt().add(wa.getUndueInterestAmt()) : caseSum.getResidueInterestAmt();
			
		case RESI_INT_AMT:  //到期利息+应收利息
			return isWriteoff ? wa.getOdInterestAmt().add(wa.getUndueInterestAmt()) : this.getResiInt();
			
		case OD_PENALTY_AMT: //逾期利息（罚息）
			return isWriteoff ? wa.getOdPenaltyAmt().add(new BigDecimal(wf.getWcsInterest().toString())) : caseSum.getOdPenaltyAmt();

		case TOTAL_INT_AMT: //到期利息+应收利息+逾期利息
			return isWriteoff ? wa.getOdInterestAmt().add(wa.getUndueInterestAmt()).add(wa.getOdPenaltyAmt()).add(new BigDecimal(wf.getWcsInterest().toString())) : this.getTotalInt();

		case ET_CHARGE_AMT: //提前还款手续费
			return isWriteoff ?
					isBeforeUat2?
							0
							: wa.getEtCharge() 
							: this.getETCharge();

		case COLLEC_CHARGE_AMT: //催收工本费
			return isWriteoff ? wa.getOdCollFeeAmt() : caseSum.getOdCollFeeAmt();
			
		case COLLEC_CHARGE_AMT_WRITEOFF: //催收工本费for核销（包含了核销后催收工本费+核销后收车费+核销后诉讼费）
			return isWriteoff ? wf.getWcsCharge() : caseSum.getOdCollFeeAmt();
			
		case ROPO_CHARGE_AMT:  //车辆控制违约金
			return isWriteoff ?isBeforeUat2?
					wf.getCmsPackageCharge()+wf.getWcsCharge()-this.getLitiFeeForWriteoff().doubleValue()
					: wa.getParkingFee()
					:caseSum.getRespossFeeAmt();

		case PENALTY_CHARGE_AMT: //催收违约金=催收工本费+催收工本费for核销+车辆控制违约金
			
			return isWriteoff ? 
					isBeforeUat2?
							wf.getCmsPackageCharge()+wf.getWcsCharge()-this.getLitiFeeForWriteoff().doubleValue()
							:wa.getOdCollFeeAmt().add(new BigDecimal(wf.getWcsCharge().toString())).add(wa.getParkingFee())
							: this.getPenaltyCharge();
							
		case OTHER_CHARGE_AMT: //其他费用
			
			return isWriteoff ? 
					isBeforeUat2?
							this.getLitiFeeForWriteoff().doubleValue()
							:wa.getOtherFee()
							:caseSum.getOdChargeAmt().subtract(caseSum.getOdCollFeeAmt()).subtract(caseSum.getRespossFeeAmt());
			
			
		case TOTAL_CHARGE: //提前还款手续费+催收工本费+催收工本费for核销+车辆控制违约金+其他费用
			return isWriteoff ? isBeforeUat2? 
					wf.getCmsPackageCharge()+wf.getWcsCharge()
					:wa.getEtCharge().add(wa.getOdCollFeeAmt()).add(new BigDecimal(wf.getWcsCharge().toString())).add(wa.getParkingFee())
					: this.getTotalCharge();
			
		case TOTAL_AMT_LITI: //剩余贷款本金+到期利息+应收利息+逾期利息
			return isWriteoff ? new BigDecimal(wf.getPackagePrincipal().toString()).add(wa.getOdInterestAmt()).add(wa.getUndueInterestAmt()).
					add(wa.getOdPenaltyAmt()).add(new BigDecimal(wf.getWcsInterest().toString()))  : this.getLitiTotal();

		case TOTAL_AMT: //当前结清金额  
			return isWriteoff ? isBeforeUat2?wf.getPackagePrincipal()+wf.getPackageInterest()+wf.getPackageCharge()+wf.getWcsInterest()+wf.getWcsCharge()
					: new BigDecimal(wf.getPackagePrincipal().toString()).add(wa.getOdInterestAmt()).add(wa.getUndueInterestAmt()).
					add(wa.getOdPenaltyAmt()).add(new BigDecimal(wf.getWcsInterest().toString())).
					add(wa.getEtCharge()).add(wa.getOdCollFeeAmt()).add(new BigDecimal(wf.getWcsCharge().toString())).add(wa.getParkingFee())
					: this.getTotal();

		case CURRENT_DATE: //当前日期
			return this.getCurrentDate();

		case CURRENT_DATE2: //当前日期下一天
			return this.getNextDate();

		case CONTRACT_SIGN_DATE: //合同签署日
			return this.format(caseSum.getContract().getContractSignDte());

		case CONTRACT_START_DATE:  //合同起始日
			return this.format(caseSum.getContract().getContractStartDte());

		case CONTRACT_END_DATE: // 合同终止日
			return this.format(caseSum.getContract().getContractEndDte());

		case REGISTRATION_NO: //车牌号
			return this.getRegistrationNo();

		case BRAND: //车品牌
			return this.getBrand();

		case ENGINE_NO: //发动机号
			return this.getEngineNo();

		case PROPOSAL_NO: //BR合同号
			return caseSum.getContract().getProposalNbr();

		case CONTRACT_NO: //合同号
			return caseSum.getContractNo();
			
		case OVERDUE_DD: //逾期天数
			return caseSum.getOverdueDD();

		case PAYMENT_DAY: //付款日
			return caseSum.getPaymentDD();
			
		case MONTH_RATE: //月利率
			return this.getMonthRate();

		case LOAN_TERM: //贷款期数
			return caseSum.getRentalTerms();

		case FILE_NO_FST: //一审案号
			return this.getFstFileNo();

		case FILE_NO:  //当前案号
			return this.getCurrentFileNo();

		case PRE_LITI_FEE: //预缴诉讼费
			return this.getPreLitiFee();

		case JUDGE_CONTENT: //判决内容
			return this.getJudgeContent();
			
		case DEALER_NME:   //经销商
			return caseSum.getDealerNme();

		case RJL_BANK_NAME: //联合贷合同的合作银行名称
			return this.getRJLBankName();
		}
		return null;
	}

	private Map<String, Object> getBasicInfo(String roleCode) {
		Map<String, Object> infoMap = new HashMap<String, Object>();
		SQL sql = SQL
				.begin()
				.sql("SELECT bm.business_partner_nme name,bm.business_partner_nbr id,bi.gender_sts gender,bi.dob_dte dob,cb.role_cde ")
				.sql("FROM bp_main bm,contract_bp cb,bp_individual bi ")
				.sql("WHERE cb.business_partner_id=bm.business_partner_id ")
				.sql("and cb.business_partner_id=bi.business_partner_id ")
				.sql("and cb.role_cde = ?", roleCode)
				.sql("and cb.contract_id = ?", contractId).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(sql);
		if (map != null) {
			infoMap.put(NAME, map.get("name"));
			infoMap.put(ID, map.get("id"));
			infoMap.put(GENDER, ((String) map.get("gender")).equals("M") ? "男"
					: "女");
			infoMap.put(DOB, format((Date) map.get("dob")));
		} else {
			infoMap.put(NAME, null);
			infoMap.put(ID, null);
			infoMap.put(GENDER, null);
			infoMap.put(DOB, null);
		}
		return infoMap;
	}

	public String getAdress(String roleCode) {
		SQL sql = SQL.begin().sql(" SELECT address.address_detail addr")
				.sql(" FROM bd_cms_customer_address_info address")
				.sql(" WHERE address.address_type_cde ='00002'")
				.sql(" and address.business_partner_role_cde=?", roleCode)
				.sql(" and address.contract_id=?", contractId).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(sql);
		if (map != null) {
			return (String) map.get("addr");
		} else
			return null;
	}

	public String getPhone(String roleCode) {
		SQL sql = SQL.begin().sql(" SELECT phone.phone_nbr phone")
				.sql(" FROM bd_cms_customer_phone_info phone")
				.sql(" WHERE phone.phone_type_cde='00003'")
				.sql(" and phone.business_partner_role_cde=?", roleCode)
				.sql(" and phone.contract_id=?", contractId).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(sql);
		if (map != null) {
			return (String) map.get("phone");
		} else
			return null;
	}

	public BigDecimal getReceInt() {
		BigDecimal receInt = new BigDecimal(0);
		String businessDate = DateUtils.getBusinessDate("dd","0001");
		if(caseSum.getCurrRentalId()!=null){
			SQL sql = SQL
				.begin()
				.sql("select ras.INTEREST_AMT intAmt from RENTAL_AMORTIZATION_SCHEDULE ras ")
				.sql("where ras.contract_id=?", contractId)
				.sql("and ras.rental_id=?", caseSum.getCurrRentalId()).end();
			if(StringUtils.isNotBlank(caseSum.getPaymentDD()) && Integer.parseInt(businessDate)==Integer.parseInt(caseSum.getPaymentDD())){
				sql = SQL
						.begin()
						.sql("select ras.INTEREST_AMT intAmt from RENTAL_AMORTIZATION_SCHEDULE ras ")
						.sql("where ras.contract_id=?", contractId)
						.sql("and ras.rental_id=?", caseSum.getCurrRentalId()+1).end();
			}
			Map receIntMap = JdbcTemplateEx.getInstance().findFirst(sql);
		
			if (receIntMap != null)
				receInt = (BigDecimal) receIntMap.get("intAmt");
		}
		return receInt;
	}

	public BigDecimal getResiInt() {
		return caseSum.getOdInterestAmt().add(this.getReceInt());
	}

	public BigDecimal getTotalInt() {
		return this.getResiInt().add(caseSum.getOdPenaltyAmt());
	}

	public BigDecimal getETCharge() {
		BigDecimal eTCharge = TaskHelper.getEtCharge(caseSum);
		return eTCharge;
	}

//	public BigDecimal getRepossFee() {
//		return caseSum.getRespossFeeAmt();
//	}

	public BigDecimal getPenaltyCharge() {
		if(caseSum.getRespossFeeAmt() !=null)
			return caseSum.getRespossFeeAmt().add(caseSum.getOdCollFeeAmt());
		else
			return caseSum.getOdCollFeeAmt();
	}

	public BigDecimal getTotalCharge() {
		return this.getETCharge().add(this.getPenaltyCharge());
	}
	
	//剩余贷款本金+到期利息+应收利息+逾期利息
	public BigDecimal getLitiTotal() {
		return caseSum.getResiduePrincipalAmt().add(this.getTotalInt());
	}
	
	//剩余贷款本金+到期利息+应收利息+逾期利息+
	public BigDecimal getTotal() {
		return this.getLitiTotal().add(this.getTotalCharge());
	}

	public String getCurrentDate() {
		Calendar calendar = DateUtils.getBusinessCalendar("0001");
		return this.format(calendar.getTime());
	}

	public String getNextDate() {
		Calendar calendar = DateUtils.getBusinessCalendar("0001");
		calendar.add(Calendar.DAY_OF_MONTH, 1);
		return this.format(calendar.getTime());
	}

	public String getCurrentFileNo() {
		if (litigaDetail == null)
			litigaDetail = (LitigaDetail) HibernateTemplateEx.getInstance()
					.get(LitigaDetail.class, caseId);
		String fileNo = "";
		if(litigaDetail==null){
			return fileNo;
		}
		if (litigaDetail.getCaseNbrRetrial() != null)
			fileNo = litigaDetail.getCaseNbrRetrial();
		else if (litigaDetail.getCaseNbrSec() != null)
			fileNo = litigaDetail.getCaseNbrSec();
		else if (litigaDetail.getCaseNbrFst() != null)
			fileNo = litigaDetail.getCaseNbrFst();
		return fileNo;
	}

	public String getFstFileNo() {
		if (litigaDetail == null)
			litigaDetail = (LitigaDetail) HibernateTemplateEx.getInstance()
					.get(LitigaDetail.class, caseId);
		if(litigaDetail==null){
			return null;
		}
		return litigaDetail.getCaseNbrFst();
	}

	public BigDecimal getPreLitiFee() {
		SQL sql = SQL.begin()
				.sql("select plf.fee_amount fee , plf.fee_type feeType ")
				.sql("from PM_LITIGA_FEE plf where plf.case_id=?", caseId)
				.end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		Iterator it = list.iterator();

		BigDecimal ppLitiFeeFst = new BigDecimal(0);// 一审预交诉讼费
		BigDecimal ppLitiFeeSnd = new BigDecimal(0);// 二审预交诉讼费
		BigDecimal ppLitiFee = new BigDecimal(0);// 预交诉讼费
		while (it.hasNext()) {
			Map map = (Map) it.next();
			String feeType = (String) map.get("feeType");
			BigDecimal fee = (BigDecimal) map.get("fee");

			if (feeType.equals("F3")) {
				ppLitiFeeFst = ppLitiFeeFst.add(fee);
			} else if (feeType.equals("F11")) {
				ppLitiFeeSnd = ppLitiFeeSnd.add(fee);
			}
		}
		ppLitiFee = ppLitiFeeSnd.equals(new BigDecimal(0)) ? ppLitiFeeFst
				: ppLitiFeeSnd;
		return ppLitiFee;
	}

	public String getJudgeContent() {
		if (litigaDetail == null)
			litigaDetail = (LitigaDetail) HibernateTemplateEx.getInstance()
					.get(LitigaDetail.class, caseId);

		String judgeContent = "";
		if(litigaDetail==null){
			return judgeContent;
		}
		if (litigaDetail.getArbitrationResultRetrial() != null)
			judgeContent = litigaDetail.getArbitrationResultRetrial();
		else if (litigaDetail.getArbitrationResultSec() != null)
			judgeContent = litigaDetail.getArbitrationResultSec();
		else if (litigaDetail.getArbitrationResultFst() != null)
			judgeContent = litigaDetail.getArbitrationResultFst();

		return judgeContent;
	}

	public String getEngineNo() {

		
		String engineNo=caseSum.getEngineNo();
		if(engineNo==null&&engineNo=="")
			engineNo = "__________";
		return engineNo;
	}

	public String getBrand() {

		String brand = "__________";
		SQL sql = SQL
				.begin()
				.sql("select abc.asset_brand_dsc brand from contract_asset ca ")
				.sql("inner join vehicle_information vi on ca.asset_id=vi.asset_id ")
				.sql("inner join asset_brand_code abc on vi.asset_brand_cde=abc.asset_brand_cde ")
				.sql("where ca.contract_id=?", caseSum.getContractId()).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(sql);
		if (map != null)
			brand = (String) map.get("brand");
		return brand;
	}

	public BigDecimal getMonthRate() {
		SQL sql = SQL.begin()
				.sql("select interest_rte ir from FINANCIAL_AGREEMENT ")
				.sql("where contract_id=?", caseSum.getContractId()).end();
		Map<String, Object> map = JdbcTemplateEx.getInstance().findFirst(sql);
		if (map != null){
			double rate=((BigDecimal)map.get("ir")).doubleValue()/1.2;
			BigDecimal bigRate = new BigDecimal(rate);
			return bigRate.setScale(2, BigDecimal.ROUND_HALF_UP);
		}
		return new BigDecimal(0);
	}
	
	public BigDecimal getLitiFee(){
		
		SQL sql = SQL
				.begin()
				.sql("select plf.fee_amount fee , plf.fee_type feeType from PM_LITIGA_FEE plf where plf.case_id=?",
						caseId).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		Iterator it = list.iterator();
		
		BigDecimal litiFee = new BigDecimal(0);// 诉讼费

		while (it.hasNext()) {
			Map map = (Map) it.next();
			String feeType = (String)map.get("feeType");
			BigDecimal fee = (BigDecimal)map.get("fee");
			if (feeType.equals("F1") || feeType.equals("F2")
					|| feeType.equals("F10")||feeType.equals("F13")) {
				litiFee = litiFee.add(fee);
			}
		}
		return litiFee;
	}
	
	//获取核销后的诉讼费
	public BigDecimal getLitiFeeForWriteoff(){
		
		SQL sql = SQL
				.begin()
				.sql("select sum(plf.fee_amount)as fee_amount ,plf.case_id, plf.fee_type " +
						" from   PM_LITIGA_FEE  plf,bd_writeoffs bw " +
						"where plf.case_id=bw.case_id and plf.fee_date>=bw.approved_date and bw.case_id=? group by plf.case_id,plf.fee_type",
						caseId).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		Iterator it = list.iterator();
		
		BigDecimal litiFee = new BigDecimal(0);// 诉讼费

		while (it.hasNext()) {
			Map map = (Map) it.next();
			String feeType = (String)map.get("fee_type");
			BigDecimal fee = (BigDecimal)map.get("fee_amount");
			if (feeType.equals("F1") || feeType.equals("F2")
					|| feeType.equals("F10")||feeType.equals("F13")) {
				litiFee = litiFee.add(fee);
			}
		}
		return litiFee;
	}
	
	public String getRegistrationNo(){
		String no=caseSum.getVehicleRegNbr();
		if(no!=null)
			no=no.trim();
		return "__________";
	}
	
	private String format(Date date) {
		return DateUtils.format(date, DateUtils.DATE_CHINESE_PATTERN);
	}

	private String getRJLBankName(){
		if("Y".equals(caseSum.getJlFlag())){
			SQL sqlAsset = SQL.begin().sql("SELECT BUSINESS_PARTNER_NME FROM BP_MAIN WHERE BUSINESS_PARTNER_ID = ?",caseSum.getContract().getJntFncrBpId()).end();
			Map resultMap =JdbcTemplateEx.getInstance().findFirst(sqlAsset);
			return resultMap.get("BUSINESS_PARTNER_NME")+"";
		}else{
			return "";
		}
	}
	
}