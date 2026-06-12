package net.atos.wcs.outsorc.web;

import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;

public class SMEOutsourcingInfoWebAction extends DaoWebAction {
	public Object actViewInfo(){
		String caseId=request("caseId").stringValue();
		
		SQL sql=SQL.begin().sql("select poc.contract_no contractNo,bai.agent_name currentOutsourcingCompany,")
				.sql("(case poc.plac_type when 'A' then '收全款' when 'O' then '收逾期款' else '收车' end) commitment,poc.hand currentHand,")
				.sql("poc.plac_date placDate,poc.due_date dueDate, poc.plac_amount placAmount,")
				.sql("bai.contact_person outsourcingRepresentative,bai.phone ContactPhone ")
				.sql(",poc.assign_overdue_dd AssignOverdueDD,poc.Assign_Person AssignPerson ")
				.sql("from pm_outsource_case poc,bd_agent_infomation bai ")
				.sql("where poc.position_id=bai.position_id and poc.status='A' and poc.case_id=?",caseId).end();
		
		Map<String, Object> outsource=JdbcTemplateEx.getInstance().findFirst(sql);
		this.setTransientVar("outsource", outsource);
		
		Position p =(Position)HibernateTemplateEx.getInstance().get(Position.class, getPositionId());
		if(!"Y".equals(p.getIsOutsource())){
			SQL sql1=SQL.begin().sql("select poch.contract_no contractNo,bai.agent_name company,")
					.sql("(case poch.plac_type when 'A' then '收全款' when 'O' then '收逾期款' else '收车' end) commitment,")
					.sql("poch.hand hand,")
					.sql("poch.plac_date placDate,poch.due_date dueDate,poch.plac_Amount placAmount,")
					.sql("bai.contact_person outsourcingRepresentative,bai.phone ContactPhone ")
					.sql(",poch.assign_overdue_dd AssignOverdueDD,poch.Assign_Person AssignPerson ")
					.sql("from pm_outsource_case_hs poch,bd_agent_infomation bai ")
					.sql("where poch.position_id=bai.position_id and poch.case_id=?  order by poch.plac_date asc",caseId).end();
			
			List<Map<String, Object>> outsourceHis=JdbcTemplateEx.getInstance().find(sql1);
			this.setTransientVar("outsourceHis", outsourceHis);
			this.setTransientVar("Power", "Y");
		}
		return success();
	}
}
