package workbench.apps.cc.functions.cases.web;



import java.util.LinkedList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.view.ListPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;


public class AccountHSWebAction extends DaoWebAction {
	protected Log logger = LogFactory.getLog(this.getClass());

	public void afterInit() {
		super.afterInit();
		if (!thisObj.containsKey(DS_META_NAME)) {
			DataSourceMeta dsMeta = DataSourceMeta.loadByName("AccountHS");
			thisObj.put(DS_META_NAME, dsMeta);
		}
	}
	public void reloadDsMeta(String dsMetaName){
		if (!thisObj.containsKey(DS_META_NAME)) {
			DataSourceMeta dsMeta = DataSourceMeta.loadByName(dsMetaName);
			thisObj.put(DS_META_NAME, dsMeta);
		}
	}
	public Object actViewDetail() {
		String pkValue = requestPkValue();
		Object entity = getEntityDao().getEntity(pkValue);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}
		//setAdditionalField((Account)entity);
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);
		syncItemPos();
		return success();
	}
  /*  private void setAdditionalField(Account act){
    	HttpSession hs=this.getHttpSession();
    	String custlname=(String)hs.getAttribute("custlname");
    	String custename=(String)hs.getAttribute("custename");
    	String custidnbr=(String)hs.getAttribute("custidnbr");
    	if(act!=null){
    		if(act.getCustlname()==null)
    		   act.setCustlname(custlname);
    		if(act.getCustename()==null){
    			 act.setCustename(custename);
    		}
    		if(act.getCustidnbr()==null)
    		   act.setCustidnbr(custidnbr);
    	}
    }*/
	public Object actQueryAccountByCaseId() {
			String queryField = request(QUERY_FIELD_NAME).stripedStringValue();
			String queryValue = request(QUERY_VALUE_NAME).stripedStringValue();
			
			DataSourceMeta dsMeta=(DataSourceMeta)thisObj.get(DS_META_NAME);
			List visibleList=new LinkedList();
			 visibleList.add(dsMeta.getPkField());
			 visibleList.addAll(dsMeta.getVisibleListableFieldsName());
		    String whereStr="o."+queryField+"=?";
		    String sql=SQL.getSqlStrWithColumnList(visibleList,"AccountHS",whereStr);
		    SQL hql=SQL.begin().sql(sql,queryValue).end();
		    List list=HibernateTemplateEx.getInstance().findByHQL(hql);
			ListPageViewer listPageViewer = new ListPageViewer(list);
			Pager pager = new Pager(listPageViewer, 3);
			pager.setName(PAGER_NAME);
			thisObj.put(PAGER_NAME, pager);
			return success();

	}
	
	
}
