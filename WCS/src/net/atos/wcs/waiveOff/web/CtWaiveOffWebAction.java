package net.atos.wcs.waiveOff.web;

import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.waiveOff.CtWaiveOff;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class CtWaiveOffWebAction extends DaoWebAction {
	public Object actListCtInfo() {
		return super.actQuery();
	}
	
	@Override
	public Object actAdd(){
		DataSourceMeta dsMeta = loadDsMeta();
		List addableFields = dsMeta.getAddableFieldNames();
		Map vars = requestExistingVars(addableFields);
		
		String caseTypeId = request("caseTypeId").stringValue();
		String userType = request("userType").stringValue();
		String  positionId = request("positionId").stringValue();
		SQL sql = SQL.begin().sql(" from CtWaiveOff ctw where ctw.caseTypeId = ? and ctw.userType = ? and ctw.positionId = ? ",caseTypeId,userType,positionId).end();
		CtWaiveOff cwo = (CtWaiveOff) HibernateTemplateEx.getInstance().findOneByHql(sql);
		if(cwo != null){
			throw Exceptions.code("对应阶段已经配置该处理岗位！");
		}
		
		vars = mapFieldNames(vars);
		vars.put("createDt", DateUtils.getBusinessDate("0001"));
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
		
		return actListCtInfo();
	}
	
	public Object actDelete(){
		String seq = request("seq").stringValue();
		CtWaiveOff cwo = (CtWaiveOff) entityDao.getHibernateTemplateEx().get(CtWaiveOff.class, seq);
		entityDao.deleteEntity(cwo);
		
		if (flushSession)
			entityDao.flushSession();
		return actListCtInfo();
	}
	
}
