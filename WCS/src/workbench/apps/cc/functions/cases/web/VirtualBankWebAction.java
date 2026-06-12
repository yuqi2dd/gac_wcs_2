package workbench.apps.cc.functions.cases.web;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
/** 
 * @author SongChaoqun
 */
public class VirtualBankWebAction extends DaoWebAction {
	String keyWord;
	String selectField;
	public Object actQuery() {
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
		keyWord = request("keyWord").stripedStringValue();
		selectField = request("selectField").stripedStringValue();

		SQL cond = null;
		if (selectField != null && keyWord != null) {
			if (selectField.equals("virtualBankNbr")) {
				cond = SQL.begin().sql(" o.").sql(selectField).sql(" like ? ",
						"%" + keyWord + "%").end();
			} else {
				cond = SQL.begin().sql(" o.id.").sql(selectField).sql(
						" like ? ", "%" + keyWord + "%").end();
			}
			makePager(cond, true);
			return success();
		}
		/**
		 * ½áÊø
		 */
		if (queryField != null) {
			cond = EntityDao.eq(mapFieldName(queryField), queryValue);
		}
		if (selectField != null && keyWord != null) {
			cond = EntityDao.like(selectField, keyWord);
		}
		makePager(cond, true);
		return success();
	}
}
