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

public class CollectionFollowInfoQueryWebAction extends DaoWebAction{

	
	
	

	public Object actViewCollectionFollowInfo(){
		this.pageSize=7;
		String contractId=request("contractId").stringValue();
		//根据合同ID查询实地历史信息表
		SQL sql=SQL.begin().sql("select cfd.execution_dte, crc.result_dsc,")
		.sql(" cfd.promise_dte,cfd.review_dte,cfd.inserted_by,cfd.promise_amt,cfd.feild_visit_ind,cfd.feild_visit_dte,cfd.special_case_ind,")
		.sql(" cfd.straw_buyer_ind,cfd.straw_buyer_nme,cfd.straw_buyer_nbr,cfd.collector_comment_txt,cfd.special_note_txt")
		.sql("  from collection_followup_detail cfd,collection_result_code crc where cfd.contract_id=? and  crc.result_cde=cfd.result_cde order by cfd.execution_dte desc",contractId).end();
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


