package net.atos.wcs.app.approve.web;

import java.util.HashMap;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.entity.cases.CaseSumNew;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class ApproveInfoWebAction extends AppWebAction {

	public Object actViewApproveInfo() {
		Map result = new HashMap();
		try {
			String caseId = request("caseId").stringValue();
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
//			this.setTransientVar("caseSum", caseSum);
//			this.setTransientVar("caseId", caseId);

			// 案件信息
			if (caseSum != null) {
				String sql = "select wpi.contract_no, wpi.title, wpi.apply_man,wnd.node_def_name_cn, wpi.create_date, wpi.status, wpi.current_user, wpi.last_approve_date, wpi.memo from" +
						" WF_PROC_INST wpi,wf_node_def wnd where wpi.case_id=? and wpi.curr_node_def_key=wnd.node_def_key ";
				SQL sqlApproveInfo = SQL.begin()
						.sql(sql, caseId)
						.end();
				JsonPager pager = pager(sqlApproveInfo);
				result.put("pager", pager);
				result.put("state", "001");
				// this.makePager_SQL(sqlApproveInfo);
				// this.loadDsMeta();
				result.put("borrow", caseSum.getBusinessPartnerName());
			}
		} catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);	
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
}
