package net.atos.wcs.field.web;

import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.fieldcity.FieldCity;
import net.atos.wcs.entity.fieldcity.FieldCityId;

import workbench.apps.css.entities.generated.CityInfo;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class FieldCityWebAction extends DaoWebAction{
	public Object actQueryAll(){
		String type = request("type").stringValue();
		SQL sql = SQL.begin().sql("select o.city_cde CDE, o.city_name NME,o.position_id POSID,p.position_name POSNAME,o.power POWER from ct_field_city o, sm_position p where o.is_controller=? and o.position_id=p.position_id",type).end();
		this.makePager_SQL(sql);
		//List<?> positionList = JdbcTemplateEx.getInstance().find(sql);
		//this.setTransientVar("positionList", positionList);
		
		return finish();
	}
	public Object actQueryCity(){
		SQL sqlState = new SQL("select state_cde CODE,state_nme NAME from state_code order by CODE");
		List<?> stateList = JdbcTemplateEx.getInstance().find(sqlState);
		this.setTransientVar("stateList", stateList);
		
		SQL sql = new SQL("select state_cde STATECDE, city_cde CODE,city_nme NAME from city_code order by STATECDE,CODE");
		List<?> cityList = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("cityList", cityList);
		
		return finish();
	}
	
	public Object actQuery(){
		String cityCode = request("cityCode").stringValue();
		SQL sql = SQL.begin().sql("select o.position_id POSID,p.position_name POSNAME,o.power POWER from ct_field_city o, sm_position p where o.is_controller=? and o.position_id=p.position_id and o.city_cde=?","N",cityCode).end();
		List<?> positionList = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("positionList", positionList);
		this.setTransientVar("cityCode", cityCode);
		
		String sqlString2 = "select state_cde STATECDE, city_cde CODE,city_nme NAME from city_code where city_cde=?";
		SQL sql2 = SQL.begin().sql(sqlString2,cityCode).end();
		List<?> cityList = JdbcTemplateEx.getInstance().find(sql2);
		this.setTransientVar("city", cityList.get(0));
		return finish();
	}
	
	public Object actPreAdd(){
		String cityCode=request("cityCode").stringValue();
		String sql="from Position";
		SQL sql2 = SQL.begin().sql("select city_nme NAME from city_code where city_cde='"+cityCode+"'").end();
		List<Position> plist=HibernateTemplateEx.getInstance().find(sql);
		List<?> cityName= JdbcTemplateEx.getInstance().find(sql2);
		if(cityName.size()==1){
			this.setTransientVar("cityName", cityName.get(0));
		}
		this.setTransientVar("cityCode", cityCode);
		this.setTransientVar("plist", plist);
		return success();
	}
	public Object actAdd(){
		String cityCode=request("cityCode").stringValue();
		int power=request("power").intValue();
		String positionId=request("positionId").stringValue();
		String sql2="from CityInfo where cityCode=?";
		List<CityInfo> cityInfos=HibernateTemplateEx.getInstance().find(sql2, cityCode);
		CityInfo cityinfo=new CityInfo();
		if(cityInfos.size()==1){
			cityinfo=cityInfos.get(0);
		}
		FieldCity fc=new FieldCity();
		FieldCityId fci=new FieldCityId();
		fci.setPositionId(positionId);
		fci.setCityCde(cityCode);
		fc.setId(fci);
		fc.setCityName(cityinfo.getCityName());
		fc.setPower(power);
		fc.setUpdateBy(this.getUserId());
		fc.setUpdateTime(DateUtils.getSysTimestamp());
		fc.setIsController("N");
		try{
		HibernateTemplateEx.getInstance().save(fc);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		}catch(org.springframework.dao.DataIntegrityViolationException e){
			SQL sqlStr = SQL.begin().sql("select cfc.IS_CONTROLLER from CT_FIELD_CITY cfc where cfc.POSITION_ID='"+fci.getPositionId()+"' and cfc.CITY_CDE='"+fci.getCityCde()+"'").end();
			String isController = "";
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			if(listStr!=null&&listStr.size()>0){
				Map map=(Map) listStr.get(0);
				isController=map.get("IS_CONTROLLER")+"";
			}
			if("Y".equals(isController)){
				this.setTransientVar("IS_CONTROLLER", "Y");
			}else{
				this.setTransientVar("IS_CONTROLLER", "N");
			}
		}
		return actQuery();
	}
	public Object actRemove(){
		String positionId=request("positionId").stringValue();
		String cityCode=request("cityCode").stringValue();
		String sql="delete  ct_field_city where position_id='"+positionId+"' and city_cde='"+cityCode+"'";
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("cityCode", cityCode);
		return actQuery();
	}
	public Object actView(){
		String positionId=request("positionId").stringValue();
		String cityCode=request("cityCode").stringValue();
		SQL sql2 = SQL.begin().sql("select o.position_id POSID,power POWER from ct_field_city o where position_id='"+positionId+"' and city_cde='"+cityCode+"'").end();
		List<FieldCity> fcs = JdbcTemplateEx.getInstance().find(sql2);
		if(fcs.size()==1){
			this.setTransientVar("fc", fcs.get(0));
		}
		this.setTransientVar("cityCode", cityCode);
		return success();
	}
	public Object actUpdate(){
		String cityCode=request("cityCode").stringValue();
		int power=request("power").intValue();
		String positionId=request("positionId").stringValue();
		String sql="update ct_field_city o set o.power='"+power+"' where o.position_id='"+positionId+"' and o.city_cde='"+cityCode+"'";
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("cityCode", cityCode);
		return actQuery();
	}
	
	public Object actQueryController(){
		String cityCode = request("cityCode").stringValue();
		SQL sql = SQL.begin().sql("select o.position_id POSID,p.position_name POSNAME,o.power POWER from ct_field_city o, sm_position p where o.is_controller=? and o.position_id=p.position_id and o.city_cde=?","Y",cityCode).end();
		List<?> positionList = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("positionList", positionList);
		this.setTransientVar("cityCode", cityCode);
		
		String sqlString2 = "select state_cde STATECDE, city_cde CODE,city_nme NAME from city_code where city_cde=?";
		SQL sql2 = SQL.begin().sql(sqlString2,cityCode).end();
		List<?> cityList = JdbcTemplateEx.getInstance().find(sql2);
		this.setTransientVar("city", cityList.get(0));
		return finish();
	}
	
	public Object actAddController(){
		String cityCode=request("cityCode").stringValue();
		int power=request("power").intValue();
		String positionId=request("positionId").stringValue();
		String sql2="from CityInfo where cityCode=?";
		List<CityInfo> cityInfos=HibernateTemplateEx.getInstance().find(sql2, cityCode);
		CityInfo cityinfo=new CityInfo();
		if(cityInfos.size()==1){
			cityinfo=cityInfos.get(0);
		}
		FieldCity fc=new FieldCity();
		FieldCityId fci=new FieldCityId();
		fci.setPositionId(positionId);
		fci.setCityCde(cityCode);
		fc.setId(fci);
		fc.setCityName(cityinfo.getCityName());
		fc.setPower(power);
		fc.setUpdateBy(this.getUserId());
		fc.setUpdateTime(DateUtils.getSysTimestamp());
		fc.setIsController("Y");
		try{
			HibernateTemplateEx.getInstance().save(fc);
			HibernateTemplateEx.getInstance().flush();
			HibernateTemplateEx.getInstance().clear();
		}catch(org.springframework.dao.DataIntegrityViolationException e){
			SQL sqlStr = SQL.begin().sql("select cfc.IS_CONTROLLER from CT_FIELD_CITY cfc where cfc.POSITION_ID='"+fci.getPositionId()+"' and cfc.CITY_CDE='"+fci.getCityCde()+"'").end();
			String isController = "";
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			if(listStr!=null&&listStr.size()>0){
				Map map=(Map) listStr.get(0);
				isController=map.get("IS_CONTROLLER")+"";
			}
			if("Y".equals(isController)){
				this.setTransientVar("IS_CONTROLLER", "Y");
			}else{
				this.setTransientVar("IS_CONTROLLER", "N");
			}
		}
		
		return actQueryController();
	}
	public Object actRemoveController(){
		String positionId=request("positionId").stringValue();
		String cityCode=request("cityCode").stringValue();
		String sql="delete  ct_field_city where position_id='"+positionId+"' and city_cde='"+cityCode+"'";
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("cityCode", cityCode);
		return actQueryController();
	}
	
	public Object actUpdateController(){
		String cityCode=request("cityCode").stringValue();
		int power=request("power").intValue();
		String positionId=request("positionId").stringValue();
		String sql="update ct_field_city o set o.power='"+power+"' where o.position_id='"+positionId+"' and o.city_cde='"+cityCode+"'";
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("cityCode", cityCode);
		return actQueryController();
	}
	
}
