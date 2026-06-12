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

public class CMSHisQueryWebAction extends DaoWebAction{

	public Object actViewCMSHis(){
		String caseId=request("caseId").stringValue();
		SQL sqlStr = SQL.begin().sql("select * from cm_case_sum ccs where ccs.case_id='"+caseId+"'").end();
		String contractId = "";
		String contractNo="";
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		if(listStr!=null&&listStr.size()>0){
			Map map=(Map) listStr.get(0);
			 contractId=map.get("contract_id")+"";
			 contractNo=map.get("contract_no")+"";
		}
		this.setTransientVar("contractId", contractId);
		this.setTransientVar("contractNo", contractNo);
		//根据合同ID查询催收历史信息
		/*SQL sql=SQL.begin().sql("select crc.result_dsc,")
				.sql(" cfd.promise_dte,cfd.review_dte,cfd.promise_amt,cfd.feild_visit_ind,cfd.feild_visit_dte,cfd.special_case_ind,")
				.sql(" cfd.straw_buyer_ind,cfd.straw_buyer_nme,cfd.straw_buyer_nbr,cfd.collector_comment_txt,cfd.special_note_txt")
				.sql("  from collection_followup_detail cfd,collection_result_code crc where cfd.contract_id=? and  crc.result_cde=cfd.result_cde",contractId).end();
		
		List<Map<String, Object>> collectionHisList=JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("collectionHisList", collectionHisList);*/
		return success();
	}
	
	public Object actViewCMSLitHis(){
		this.pageSize=7;
		String contractId=request("contractId").stringValue();
		// 诉讼案件开庭信息
			String sql="select lhd.litigation_id,lhd.hearing_dte,lhd.next_hearing_dte,lhd.hearing_dsc " +
					"from litigation_hearing_detail lhd   " +
					" where lhd.litigation_id in " +
					" (select t.litigation_id from litigated_contract_section t where t.contract_id=? )";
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
	
	
	public Object actViewLitCMSMemo(){
		String contractId=request("contractId").stringValue();
		SQL sqlStr = SQL.begin().sql("select t.DIARY_COMMENT_TXT,t.INSERTED_BY,t.EXECUTION_DTE from DIARY_MANAGER t,CONTRACT_DIARY t1 where t.DIARY_ID=t1.DIARY_ID and t1.contract_id='"+contractId+"' order by t.EXECUTION_DTE desc").end();
		this.pageSize=7;
//		List memoCMS = JdbcTemplateEx.getInstance().find(sqlStr);
//		
//		this.setTransientVar("memoCMS", memoCMS);
		this.makePager_SQL(sqlStr);
		return success();
	}
}


