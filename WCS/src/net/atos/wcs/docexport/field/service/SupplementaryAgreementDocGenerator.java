package net.atos.wcs.docexport.field.service;

import java.util.HashMap;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;

import net.atos.wcs.docexport.BasicDocGenerator;
import net.atos.wcs.entity.cases.CaseSumNew;

public class SupplementaryAgreementDocGenerator extends BasicDocGenerator {
	@Override
	public Map<String, Object> generateContents(Map<String, Object> params)
			throws Exception {
		Map<String, Object> rsMap = new HashMap<String, Object>();

		String caseId = (String) params.get("caseId");
		CaseSumNew caseSumNew = (CaseSumNew) EntityManager.getInstance().get(
				CaseSumNew.class.getName(), caseId);
		Long contractId = caseSumNew.getContractId();
		
		rsMap.put("ProposalNo", caseSumNew.getContract().getProposalNbr());//BR合同号
		rsMap.put("RegistrationNo", caseSumNew.getVehicleRegNbr()==null?"______":caseSumNew.getVehicleRegNbr());//车牌号

		String sql="select bp.business_partner_nme bpname, bccpi.phone_nbr phone "
				+"from bp_main bp inner join bp_role br "
				+"on bp.business_partner_id=br.business_partner_id inner join contract_bp cb "
				+"on bp.business_partner_id=cb.business_partner_id inner join bd_cms_customer_phone_info bccpi "
				+"on bp.business_partner_id=bccpi.business_partner_id "
				+"where cb.contract_id="+contractId
				+" and bccpi.phone_type='手机 Mobile Phone'"
				+" and br.role_cde=?";
		//借款人
		SQL sqlBorrower=SQL
				.begin()
				.sql(sql,"00003").end();
		Map<String, Object> bfm = JdbcTemplateEx.getInstance().findFirst(sqlBorrower);
		rsMap.put("Borrower", bfm.get("bpname"));
		rsMap.put("BorrowerMPhone", bfm.get("phone"));
		//共同借款人
		SQL sqlCoBorrower=SQL
				.begin()
				.sql(sql,"00004").end();
		Map<String, Object> cbfm = JdbcTemplateEx.getInstance().findFirst(sqlCoBorrower);
		rsMap.put("CoBorrower", cbfm!=null?cbfm.get("bpname"):"");
		rsMap.put("CoBorrowerMPhone", cbfm!=null?cbfm.get("phone"):"");
		//担保人
		SQL sqlGuarantor=SQL
				.begin()
				.sql(sql,"00005").end();
		Map<String, Object> gfm = JdbcTemplateEx.getInstance().findFirst(sqlGuarantor);
		rsMap.put("Guarantor", gfm!=null?gfm.get("bpname"):"");
		rsMap.put("GuarantorMPhone", gfm!=null?gfm.get("phone"):"");
	
		return rsMap;
	}
}
