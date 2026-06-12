package net.atos.wcs.docexport;

public final class DocExportHelper {

	public static PlaceHolder[] getHolderArrayByDocType(String docType) {
		
		if (docType.equals("GEC_0001") || docType.equals("GEC_0002")
				|| docType.equals("GEC_0003") || docType.equals("GEC_0004")
				|| docType.equals("GEC_0005") || docType.equals("GEC_0006")
				|| docType.equals("GEF_0001") || docType.equals("GEF_0002")
				|| docType.equals("GEF_0003") || docType.equals("GEF_0004")
				|| docType.equals("GEF_0005") || docType.equals("GEF_0006")
				//免抵押
				|| docType.equals("GEC_1001") || docType.equals("GEC_1002")
				|| docType.equals("GEC_1003") || docType.equals("GEC_1004")
				|| docType.equals("GEC_1005") || docType.equals("GEC_1006")
				|| docType.equals("GEF_1001") || docType.equals("GEF_1002")
				|| docType.equals("GEF_1003") || docType.equals("GEF_1004")
				|| docType.equals("GEF_1005") || docType.equals("GEF_1006")
				|| docType.equals("RJL_0001") )
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.BORROWER_ID,
					PlaceHolder.BORROWER_GENDER,
					PlaceHolder.BORROWER_DOB,
					PlaceHolder.BORROWER_HOME_ADDR,
					PlaceHolder.BORROWER_PHONE,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.COBORROWER_ID,
					PlaceHolder.COBORROWER_GENDER,
					PlaceHolder.COBORROWER_DOB,
					PlaceHolder.COBORROWER_HOME_ADDR,
					PlaceHolder.COBORROWER_PHONE,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.GUARANTOR_ID,
					PlaceHolder.GUARANTOR_GENDER,
					PlaceHolder.GUARANTOR_DOB,
					PlaceHolder.GUARANTOR_HOME_ADDR,
					PlaceHolder.GUARANTOR_PHONE,
					PlaceHolder.FINANCIAL_AMT,
					PlaceHolder.RESI_PRI_AMT,
					PlaceHolder.TOTAL_INT_AMT,
					PlaceHolder.OD_INTEREST_AMT,
					PlaceHolder.RECE_INT_AMT,
					PlaceHolder.RESI_INT_AMT,
					PlaceHolder.OD_PENALTY_AMT,
					PlaceHolder.ET_CHARGE_AMT,
					PlaceHolder.COLLEC_CHARGE_AMT,
					PlaceHolder.ROPO_CHARGE_AMT,
					PlaceHolder.PENALTY_CHARGE_AMT,
					PlaceHolder.TOTAL_AMT_LITI,
					PlaceHolder.TOTAL_AMT,
					PlaceHolder.CURRENT_DATE,
					PlaceHolder.CURRENT_DATE2,
					PlaceHolder.CONTRACT_SIGN_DATE,
					PlaceHolder.CONTRACT_START_DATE,
					PlaceHolder.CONTRACT_END_DATE,
					PlaceHolder.REGISTRATION_NO,
					PlaceHolder.BRAND,
					PlaceHolder.PROPOSAL_NO,
					PlaceHolder.MONTH_RATE,
					PlaceHolder.LOAN_TERM,
					PlaceHolder.RJL_BANK_NAME,};
		
		else if (docType.equals("PGP_0001"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
				PlaceHolder.BORROWER_ID,
				PlaceHolder.BORROWER_GENDER,
				PlaceHolder.BORROWER_HOME_ADDR,
				PlaceHolder.FINANCIAL_AMT,
				PlaceHolder.RESI_PRI_AMT,
				PlaceHolder.TOTAL_INT_AMT,
				PlaceHolder.OD_INTEREST_AMT,
				PlaceHolder.RECE_INT_AMT,
				PlaceHolder.OD_PENALTY_AMT,
				PlaceHolder.ET_CHARGE_AMT,
				PlaceHolder.COLLEC_CHARGE_AMT,
				PlaceHolder.ROPO_CHARGE_AMT,
				PlaceHolder.PENALTY_CHARGE_AMT,
				PlaceHolder.TOTAL_AMT,
				PlaceHolder.CURRENT_DATE,
				PlaceHolder.CONTRACT_SIGN_DATE,
				PlaceHolder.CONTRACT_START_DATE,
				PlaceHolder.REGISTRATION_NO,
				PlaceHolder.PROPOSAL_NO,};
		
		else if (docType.equals("PPG_0001") || docType.equals("PRL_0001")|| docType.equals("PRL_1001"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME };
		
		else if (docType.equals("PPA_0001") || docType.equals("PPA_0002"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.BORROWER_ID,
					PlaceHolder.BORROWER_GENDER,
					PlaceHolder.BORROWER_DOB,
					PlaceHolder.BORROWER_HOME_ADDR,
					PlaceHolder.BORROWER_PHONE,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.COBORROWER_ID,
					PlaceHolder.COBORROWER_GENDER,
					PlaceHolder.COBORROWER_DOB,
					PlaceHolder.COBORROWER_HOME_ADDR,
					PlaceHolder.COBORROWER_PHONE,
					PlaceHolder.FINANCIAL_AMT,
					PlaceHolder.CURRENT_DATE,
					PlaceHolder.CONTRACT_SIGN_DATE,
					PlaceHolder.CONTRACT_START_DATE,
					PlaceHolder.REGISTRATION_NO,
					PlaceHolder.PROPOSAL_NO,
					PlaceHolder.ENGINE_NO, };
		
		else if (docType.equals("NPA_0001"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.RESI_PRI_AMT,
					PlaceHolder.TOTAL_INT_AMT,
					PlaceHolder.OD_INTEREST_AMT,
					PlaceHolder.RECE_INT_AMT,
					PlaceHolder.OD_PENALTY_AMT,
					PlaceHolder.ET_CHARGE_AMT,
					PlaceHolder.COLLEC_CHARGE_AMT,
					PlaceHolder.ROPO_CHARGE_AMT,
					PlaceHolder.PENALTY_CHARGE_AMT,
					PlaceHolder.TOTAL_AMT,
					PlaceHolder.CURRENT_DATE,
					PlaceHolder.CONTRACT_SIGN_DATE,
					PlaceHolder.CONTRACT_START_DATE,
					PlaceHolder.FILE_NO, };
		
		else if (docType.equals("LOA_0001")
				||docType.equals("LOA_0002")
				||docType.equals("LOA_0003")
				||docType.equals("LOA_0004")
				||docType.equals("LOA_0005")
				||docType.equals("LOA_0006"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.REGISTRATION_NO, };
		
		else if (docType.equals("RPA_0001") || docType.equals("RPA_0002"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.REGISTRATION_NO,
					PlaceHolder.FILE_NO_FST,
					PlaceHolder.PRE_LITI_FEE, };
		
		else if (docType.equals("AOE_0001") || docType.equals("AOE_0002")
				|| docType.equals("AOE_0003")
				//免抵押
				||docType.equals("AOE_1001") || docType.equals("AOE_1002")
				|| docType.equals("AOE_1003"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.BORROWER_ID,
					PlaceHolder.BORROWER_GENDER,
					PlaceHolder.BORROWER_DOB,
					PlaceHolder.BORROWER_HOME_ADDR,
					PlaceHolder.BORROWER_PHONE,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.COBORROWER_ID,
					PlaceHolder.COBORROWER_GENDER,
					PlaceHolder.COBORROWER_DOB,
					PlaceHolder.COBORROWER_HOME_ADDR,
					PlaceHolder.COBORROWER_PHONE,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.GUARANTOR_ID,
					PlaceHolder.GUARANTOR_GENDER,
					PlaceHolder.GUARANTOR_DOB,
					PlaceHolder.GUARANTOR_HOME_ADDR,
					PlaceHolder.GUARANTOR_PHONE,
					PlaceHolder.REGISTRATION_NO,
					PlaceHolder.FILE_NO,
					PlaceHolder.JUDGE_CONTENT,
					PlaceHolder.PRE_LITI_FEE, };
		
		else if (docType.equals("AOC_0001"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.FILE_NO, };
		
		else if (docType.equals("AFA_0001") || docType.equals("AFA_0002")
				|| docType.equals("AFA_0003") || docType.equals("AFA_0004")
				|| docType.equals("AFA_0005") || docType.equals("AFA_0006")
				//免抵押
				||docType.equals("AFA_1001") || docType.equals("AFA_1002")
				|| docType.equals("AFA_1003") || docType.equals("AFA_1004")
				|| docType.equals("AFA_1005") || docType.equals("AFA_1006"))
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
					PlaceHolder.BORROWER_NAME,
					PlaceHolder.BORROWER_ID,
					PlaceHolder.BORROWER_GENDER,
					PlaceHolder.BORROWER_DOB,
					PlaceHolder.BORROWER_HOME_ADDR,
					PlaceHolder.BORROWER_PHONE,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.COBORROWER_ID,
					PlaceHolder.COBORROWER_GENDER,
					PlaceHolder.COBORROWER_DOB,
					PlaceHolder.COBORROWER_HOME_ADDR,
					PlaceHolder.COBORROWER_PHONE,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.GUARANTOR_ID,
					PlaceHolder.GUARANTOR_GENDER,
					PlaceHolder.GUARANTOR_DOB,
					PlaceHolder.GUARANTOR_HOME_ADDR,
					PlaceHolder.GUARANTOR_PHONE,
					PlaceHolder.FINANCIAL_AMT,
					PlaceHolder.RESI_PRI_AMT,
					PlaceHolder.TOTAL_INT_AMT,
					PlaceHolder.OD_INTEREST_AMT,
					PlaceHolder.RECE_INT_AMT,
					PlaceHolder.OD_PENALTY_AMT,
					PlaceHolder.ET_CHARGE_AMT,
					PlaceHolder.COLLEC_CHARGE_AMT,
					PlaceHolder.ROPO_CHARGE_AMT,
					PlaceHolder.PENALTY_CHARGE_AMT,
					PlaceHolder.TOTAL_AMT,
					PlaceHolder.CURRENT_DATE,
					PlaceHolder.CURRENT_DATE2,
					PlaceHolder.CONTRACT_SIGN_DATE,
					PlaceHolder.CONTRACT_START_DATE,
					PlaceHolder.CONTRACT_END_DATE,
					PlaceHolder.REGISTRATION_NO,
					PlaceHolder.BRAND, 
					PlaceHolder.PROPOSAL_NO,
					PlaceHolder.MONTH_RATE,
					PlaceHolder.LOAN_TERM, };
		
		else if (docType.equals("UPD_0001"))
			return new PlaceHolder[] { 
					PlaceHolder.BORROWER_NAME,
					PlaceHolder.BORROWER_ID,
					PlaceHolder.FINANCIAL_AMT,
					PlaceHolder.RESI_PRI_AMT,
					PlaceHolder.RESI_INT_AMT,
					PlaceHolder.OD_PENALTY_AMT,
					PlaceHolder.ET_CHARGE_AMT,
					PlaceHolder.OTHER_CHARGE_AMT,
					PlaceHolder.PENALTY_CHARGE_AMT,
					PlaceHolder.TOTAL_CHARGE,
					PlaceHolder.TOTAL_AMT_LITI,
					PlaceHolder.TOTAL_AMT,
					PlaceHolder.CURRENT_DATE,
					PlaceHolder.CONTRACT_START_DATE,
					PlaceHolder.PROPOSAL_NO,
					PlaceHolder.CONTRACT_NO,
					PlaceHolder.PAYMENT_DAY,
					PlaceHolder.LOAN_TERM,};
		
		else if (docType.equals("WOA_0001"))
			return new PlaceHolder[]{
					PlaceHolder.BORROWER_NAME,
					PlaceHolder.FINANCIAL_AMT,
					PlaceHolder.RESI_PRI_AMT,
					PlaceHolder.RESI_INT_AMT,
					PlaceHolder.OD_PENALTY_AMT,
					PlaceHolder.ET_CHARGE_AMT,
					PlaceHolder.RE_TOT_INT_AMT,
					PlaceHolder.COLLEC_CHARGE_AMT,
					PlaceHolder.PENALTY_CHARGE_AMT,
					PlaceHolder.CURRENT_DATE,
					PlaceHolder.CONTRACT_START_DATE,
					PlaceHolder.CONTRACT_SIGN_DATE,
					PlaceHolder.CONTRACT_NO,
					PlaceHolder.LOAN_TERM,
					PlaceHolder.OVERDUE_DD,
					PlaceHolder.BRAND,
					PlaceHolder.COLLEC_CHARGE_AMT_WRITEOFF};
		
		else if (docType.equals("SUA_0001"))
			return new PlaceHolder[]{
					PlaceHolder.BORROWER_NAME,
					PlaceHolder.COBORROWER_NAME,
					PlaceHolder.GUARANTOR_NAME,
					PlaceHolder.BORROWER_PHONE,
					PlaceHolder.COBORROWER_PHONE,
					PlaceHolder.GUARANTOR_PHONE,
					PlaceHolder.PROPOSAL_NO,
					PlaceHolder.REGISTRATION_NO};
		
		else if (docType.equals("PBC_0001"))  //关于返还（姓名）抵押车辆或拍卖、变卖价款优先受偿申请书
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
				PlaceHolder.BORROWER_ID,
				PlaceHolder.BORROWER_GENDER,
				PlaceHolder.BORROWER_HOME_ADDR,
				PlaceHolder.FINANCIAL_AMT,
				PlaceHolder.RESI_PRI_AMT,
				PlaceHolder.RESI_INT_AMT,
				PlaceHolder.OD_INTEREST_AMT,
				PlaceHolder.RECE_INT_AMT,
				PlaceHolder.OD_PENALTY_AMT,
				PlaceHolder.ET_CHARGE_AMT,
				PlaceHolder.COLLEC_CHARGE_AMT,
				PlaceHolder.ROPO_CHARGE_AMT,
				PlaceHolder.PENALTY_CHARGE_AMT,
				PlaceHolder.TOTAL_AMT,
				PlaceHolder.CURRENT_DATE,
				PlaceHolder.CONTRACT_SIGN_DATE,
				PlaceHolder.CONTRACT_START_DATE,
				PlaceHolder.REGISTRATION_NO,
				PlaceHolder.PROPOSAL_NO};   
		else if (docType.equals("TRC_0001")||docType.equals("TRC_1001"))  //报案书1
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
				PlaceHolder.FINANCIAL_AMT,
				PlaceHolder.DEALER_NME,
				PlaceHolder.OD_PENALTY_AMT,
				PlaceHolder.RESI_INT_AMT,
				PlaceHolder.RESI_PRI_AMT,
				PlaceHolder.TOTAL_AMT,
				PlaceHolder.CURRENT_DATE,
				PlaceHolder.CONTRACT_SIGN_DATE,
				PlaceHolder.PROPOSAL_NO,
				PlaceHolder.OD_PENALTY_AMT,
				PlaceHolder.COLLEC_CHARGE_AMT,
				PlaceHolder.ROPO_CHARGE_AMT,
				PlaceHolder.ET_CHARGE_AMT,
				PlaceHolder.CONTRACT_START_DATE};   
		else if (docType.equals("TRC_0002")||docType.equals("TRC_1002"))  //报案书2  报案书_20141124_clean.doc
			return new PlaceHolder[] { PlaceHolder.BORROWER_NAME,
				PlaceHolder.FINANCIAL_AMT,
				PlaceHolder.DEALER_NME,
				PlaceHolder.OD_PENALTY_AMT,
				PlaceHolder.RESI_INT_AMT,
				PlaceHolder.RESI_PRI_AMT,
				PlaceHolder.TOTAL_AMT,
				PlaceHolder.CURRENT_DATE,
				PlaceHolder.CONTRACT_SIGN_DATE,
				PlaceHolder.PROPOSAL_NO,
				PlaceHolder.COLLEC_CHARGE_AMT,
				PlaceHolder.ROPO_CHARGE_AMT,
				PlaceHolder.ET_CHARGE_AMT,
				PlaceHolder.CONTRACT_START_DATE};    
		
		return null;
	}
}
