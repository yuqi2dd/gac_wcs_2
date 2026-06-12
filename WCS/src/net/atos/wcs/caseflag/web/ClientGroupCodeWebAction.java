package net.atos.wcs.caseflag.web;

import java.util.List;
import java.util.Map;

import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.web.CodeTableWebAction;
import workbench.utils.DateUtils;

public class ClientGroupCodeWebAction extends CodeTableWebAction{
	public Object actAdd() {
		DataSourceMeta dsMeta = loadDsMeta();
		List addableFields = dsMeta.getAddableFieldNames();
		Map vars = requestExistingVars(addableFields);
		vars = mapFieldNames(vars);
		vars.put("updateUserId", getHttpSession().getAttribute("username"));
		vars.put("updateDt", DateUtils.getSysTimestamp());
		Object entity = entityDao.newEntity();
		if (entityDao.isDynamicMap()) {
			GenericBean bean = wrapBean(entity);
			vars = bean.convertValues(vars, entityDao.getPropClasses());
			((Map) entity).putAll(vars);
		} else {
			GenericBean bean = wrapBean(entity);
			bean.setPropertyValues(vars);
		}
		Object pkValue = entityDao.saveEntity(entity);
		if (flushSession)
			entityDao.flushSession();

		syncItemPos();
		return actViewDetail();
	}


}
