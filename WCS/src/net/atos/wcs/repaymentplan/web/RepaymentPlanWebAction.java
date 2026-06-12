package net.atos.wcs.repaymentplan.web;

import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.web.DaoWebAction;

public class RepaymentPlanWebAction extends DaoWebAction {
	public Object actViewPlan(){
		String caseId=request("caseId").stringValue();
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class,caseId);
		
		SQL sql=SQL.begin()
				.sql("SELECT rp.rental_id,rp.due_dte,ras.principal_amt,ras.interest_amt,ras.monthly_interest_amt,")
				.sql("ras.compound_interest_amt,rp.rental_amt,rp.settle_amt,ras.principal_outstanding_amt, ")
				.sql("(SELECT max(ro.execution_dte) FROM rental_trans ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as payDate,")
				.sql("(SELECT sum(ro.overdue_dd) FROM rental_overdue ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as overdue_dd ")
				.sql("FROM repayment_plan rp ")
				.sql("left join rental_amortization_schedule ras on (rp.contract_id=ras.contract_id and rp.rental_id=ras.rental_id) ")
				.sql("WHERE rp.contract_id=?",caseSum.getContractId())
				.sql(" order by rp.rental_id")
				.end();
		
		List<Map<String, Object>> planList=JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("planList", planList);

		return success();
	}
}
