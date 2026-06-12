package net.atos.wcs.cityinfo.web;

import java.sql.Timestamp;
import java.util.Date;

import workbench.apps.css.entities.generated.CityInfo;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;

public class CityInfoWebAction extends DaoWebAction{
	
	public Object actAdd(){
		String cityCode=request("cityCode").stringValue();
		String cityName=request("cityName").stringValue();
		String regionCode=request("regionCode").stringValue();
		String curUserId = this.getUserId();
		Timestamp curSysDate=DateUtils.getSysTimestamp();
		CityInfo cityinfo=new CityInfo();
		cityinfo.setCityCode(cityCode);
		cityinfo.setCityName(cityName);
		cityinfo.setModifyDatetime(curSysDate);
		cityinfo.setModifyUser(curUserId);
		cityinfo.setRegionCode(regionCode);
		Object pkValue = (String) HibernateTemplateEx.getInstance().save(cityinfo);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, cityinfo);
		return super.actQuery();
	}
	
}
