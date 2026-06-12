package net.atos.wcs.memo.web;

import net.atos.wcs.entity.memo.CaseMemo;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.runtime.TaskEngineFactory;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.WebContext;
import workbench.utils.DateUtils;

import java.util.Date;

import org.hibernate.HibernateException;
import org.hibernate.Session;

public class CaseMemoWebAction extends WebContext{
	
	public Object actPreAdd(){
		String caseId = request("caseId").stringValue();
		String taskId = request("taskId").stringValue();
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("type", "preAdd");
		this.setTransientVar("taskId", taskId);
		return finish();
	}
	public Object actSave()throws Exception{
		String memoContent = request("memo").stringValue();
		String caseId = request("caseId").stringValue();
		final String userId = this.getUserId();

		final CaseMemo caseMemo = new CaseMemo();
		caseMemo.setCaseId(caseId);
		
		Date Crdate = new java.util.Date(); //让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		Crdate =DateUtils.getBusinessDate("0001");
		caseMemo.setCreateTime(Crdate);
		caseMemo.setMemoContent(memoContent);
		caseMemo.setUserId(this.getUserId());
		
		HibernateTemplateEx.getInstance().save(caseMemo);
		HibernateTemplateEx.getInstance().flush();
		
		this.setTransientVar("type", "saved");
		return finish();
	}

}
