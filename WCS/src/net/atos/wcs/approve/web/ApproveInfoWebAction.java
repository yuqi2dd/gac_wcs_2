package net.atos.wcs.approve.web;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litiga.LitigaCourt;
import net.atos.wcs.entity.litiga.LitigaDetail;
import net.atos.wcs.entity.litiga.LitigaEstimate;
import net.atos.wcs.entity.litiga.LitigaFee;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.litiga.helper.LitigaDetailHelper;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.SystemParam;
import workbench.entities.generated.User;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

public class ApproveInfoWebAction extends DaoWebAction
{
	public int pageSize = 100;

	public Object actNone()
	{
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

	/**
	 * 诉讼案件维护/查看
	 * 
	 * @return 视图对象
	 */
	public Object actViewApproveInfo()
	{
		String caseId = request("caseId").stringValue();
		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
				.get(CaseSumNew.class, caseId);
		this.setTransientVar("caseSum", caseSum);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("borrower", caseSum.getBusinessPartnerName());
		this.pageSize=7;
		
		// 案件信息
		if (caseSum != null)
		{
			String sql="select * from WF_PROC_INST wpi,wf_node_def wnd where wpi.case_id=? and wpi.curr_node_def_key=wnd.node_def_key ";
			SQL sqlApproveInfo=SQL.begin().sql(sql,caseId).end();
			this.makePager_SQL(sqlApproveInfo);
			this.loadDsMeta();
		}
		return success();
	}



	public int getPageSize()
	{
		return pageSize;
	}

	public void setPageSize(int pageSize)
	{
		this.pageSize = pageSize;
	}
}
