package workbench.apps.cc.functions.cases.web;



import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;


public class CardWebAction extends DaoWebAction {
	protected Log logger = LogFactory.getLog(this.getClass());

	public void afterInit() {
		super.afterInit();
		if (!thisObj.containsKey(DS_META_NAME)) {
			DataSourceMeta dsMeta = DataSourceMeta.loadByName("Card");
			thisObj.put(DS_META_NAME, dsMeta);
		}
	}
	public void reloadDsMeta(String dsMetaName){
		if (!thisObj.containsKey(DS_META_NAME)) {
			DataSourceMeta dsMeta = DataSourceMeta.loadByName(dsMetaName);
			thisObj.put(DS_META_NAME, dsMeta);
		}
	}


	public Object actQueryCardByCaseId() {
			boolean noRequery = request("noRequery").booleanValue(false);
			if (noRequery) {
				Pager pager = getPager();
				if (pager != null) {
					pager.refresh();
					return finish();
				}
			}
			String queryField = request(QUERY_FIELD_NAME).stripedStringValue();
			String queryValue = request(QUERY_VALUE_NAME).stripedStringValue();
			SQL cond = null;

			if (queryField != null) {
			       cond = EntityDao.eq(mapFieldName(queryField), queryValue);
		}
			makePager(cond, true);
			return success();

	}
	
}
