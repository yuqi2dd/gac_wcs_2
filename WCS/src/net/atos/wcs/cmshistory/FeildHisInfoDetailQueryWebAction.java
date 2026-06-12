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

public class FeildHisInfoDetailQueryWebAction extends DaoWebAction{

	
	
	public Object actViewFeildHisInfo(){
		this.pageSize=7;
		String contractId=request("contractId").stringValue();
		//根据合同ID查询实地历史信息表
		SQL sql=SQL.begin().sql("select (select bm.business_partner_nme from bp_main bm where bm.business_partner_id=cfv.business_partner_id) as business_partner_nme,(select brc.role_dsc from bp_role_code brc where brc.role_cde=cfv.role_cde) as role_dsc,cfv.appointment_dte,cfv.priority_ind,cfv.comment_txt from COLLECTION_FEILD_VISIT cfv where cfv.contract_id=?",contractId).end();
			SQL sqlHearLitInfo=SQL.begin().sql(sql).end();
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


