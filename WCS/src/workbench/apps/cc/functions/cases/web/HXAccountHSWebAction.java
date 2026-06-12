package workbench.apps.cc.functions.cases.web;



import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.view.ListPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;


public class HXAccountHSWebAction extends DaoWebAction {
	protected Log logger = LogFactory.getLog(this.getClass());
    //key:case_type_id
	//value:metaName
	public Map metaNameMap=new HashMap(4);
	//key:case_type_id
	//value:hxaccountEntity
	public Map realAccountModelMap=new HashMap(4);
	
	public Map getMetaNameMap() {
		return metaNameMap;
	}
	public void setMetaNameMap(Map metaNameMap) {
		this.metaNameMap = metaNameMap;
	}
	public void afterInit() {
		super.afterInit();
		if (!thisObj.containsKey(DS_META_NAME)) {
			DataSourceMeta dsMeta = DataSourceMeta.loadByName("HXAccountHS");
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
	
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);
		syncItemPos();
		return success();
	}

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
	public Object actQueryHXAccountByCaseId() {
		String caseId=request("caseId").stringValue();
		//get HxAccount Info
		SQL hxSql=SQL.begin().sql("from HxAccountHS o,AccountHS a where o.caseId=? and a.acctEntityId=o.acctEntityId",caseId).end();
		List list=HibernateTemplateEx.getInstance().findByHQL(hxSql);
		
		DataSourceMeta hxMeta=DataSourceMeta.loadByName("HXAccountHS");
		this.setTransientVar("HX_META",hxMeta);
		//get Account Info
		
		ListPageViewer listPageViewer = new ListPageViewer(list);
		Pager pager = new Pager(listPageViewer, 6);
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		return success();

}
	
	
}
