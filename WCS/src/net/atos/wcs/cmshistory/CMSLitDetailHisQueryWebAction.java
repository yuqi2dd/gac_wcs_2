package net.atos.wcs.cmshistory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.task.TaskCategory;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVWriter;
import workbench.utils.ResourceBundleUtil;
import workbench.utils.StringUtils;

public class CMSLitDetailHisQueryWebAction extends DaoWebAction{

	
	
	public Object actViewCMSDetailLitHis(){
		
		this.pageSize=7;
		String contractId=request("contractId").stringValue();
		// 诉讼案件开庭信息
			String sql="select ld.litigation_id,ld.bp_court_id,ld.case_nbr,ld.case_file_dte,ld.petition_amt,ld.case_sts,ld.claim_sent_dte " +
					" from  litigation_detail ld  " +
					"where ld.litigation_id in " +
					"(select t.litigation_id from litigated_contract_section t where t.contract_id=? )";
			SQL sqlHearLitInfo=SQL.begin().sql(sql,contractId).end();
			this.makePager_SQL(sqlHearLitInfo);
			this.loadDsMeta();
		
		return success();
	}

	
	/**
	 * 复写翻页获取页数查询，如果在select中的字段中有?,则会截取
	 */
	protected void makePager_SQL(SQL cond)
	{
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond)
				.sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao()
				.getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	
}


