package net.atos.wcs.collectioncode.web;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.collectioncode.handler.CollectionHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.collectioncode.PtpCollection;
import net.atos.wcs.entity.task.RuTask;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.DataSourceMeta;

import workbench.core.model.ds.EntityRelation;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.FieldMeta;
import workbench.core.web.CodeTableWebAction;
import workbench.core.web.DaoWebAction;
import workbench.core.web.WebContext;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class CollectionCodeWebAction extends CodeTableWebAction{
	
	public Object actAdd(){
		
		DataSourceMeta dsMeta = loadDsMeta();
		List addableFields = dsMeta.getAddableFieldNames();
		Map vars = requestExistingVars(addableFields);
		vars = mapFieldNames(vars);
		if (vars.get("appointmentDay")==null|| vars.get("appointmentDay").toString().length()==0){
			vars.put("appointmentDay", 0);
		}
		Timestamp modifyDatetime =DateUtils.getBusinessTimestamp("0001");
		
		String modifyUser=this.getUserId();

		Object entity = entityDao.newEntity();
		vars.put("modifyUser", modifyUser);
		vars.put("modifyDatetime", modifyDatetime);
		this.setCaseTypeInfo(vars);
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

		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);
		
		return finish();
	}
	
public Object actUpdate(){
		

		DataSourceMeta dsMeta = loadDsMeta();
		List updatableFields = dsMeta.getUpdatableFieldNames();
		Map vars = requestExistingVars(updatableFields);
		vars = mapFieldNames(vars);
		if (vars.get("appointmentDay")==null|| vars.get("appointmentDay").toString().length()==0){
			vars.put("appointmentDay", 0);
		}
		String pkValue = requestPkValue();
		Timestamp modifyDatetime =DateUtils.getBusinessTimestamp("0001");
		
		String modifyUser=this.getUserId();
		
		vars.put("modifyUser", modifyUser);
		vars.put("modifyDatetime", modifyDatetime);
		this.setCaseTypeInfo(vars);
		
		Object entity = entityDao.getEntity(pkValue);
		if (entity == null)
			throw Exceptions.code("web.err_missing_entity").param(
					getEntityName()).param(requestPkValue());

		GenericBean gb = new GenericBean(entity);

		Object input = entityDao.newEntity();
		if (entityDao.isDynamicMap()) {
			GenericBean bean = wrapBean(input);
			vars = bean.convertValues(vars, entityDao.getPropClasses());
			((Map) entity).putAll(vars);
		} else {
			GenericBean bean = wrapBean(input);
			bean.setPropertyValues(vars);
			bean.copyPropertiesTo(entity, vars.keySet());
		}
		entityDao.updateEntity(entity);
		if (flushSession)
			entityDao.flushSession();

		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);

		
		return finish();
	}

	private void setCaseTypeInfo(Map vars){
		vars.put("blPhoneColl", request("blPhoneColl").stringValue());
		vars.put("blFieldColl", request("blFieldColl").stringValue());
		vars.put("blOutsrColl", request("blOutsrColl").stringValue());
		vars.put("blLitigColl", request("blLitigColl").stringValue());
		vars.put("blPreWrtoff", request("blPreWrtoff").stringValue());
		vars.put("blOtherBowl", request("blOtherBowl").stringValue());
		vars.put("blRepossCol", request("blRepossCol").stringValue());
		vars.put("blInfRepair", request("blInfRepair").stringValue());
	}

}
