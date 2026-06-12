package net.atos.wcs.outsorc.web;

import java.util.List;

import net.atos.wcs.entity.outsource.OutsourceCity;
import net.atos.wcs.entity.outsource.OutsourceCityId;

import workbench.apps.css.entities.generated.CityInfo;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class OutsourceCityWebAction extends DaoWebAction{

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
		SQL sql = SQL.begin().sql("select o.position_id POSID,p.position_name POSNAME,power_one ONE,power_two TWO,power_thr THR,power_four FOUR,power_five FIVE,power_six SIX,power_seven SEVEN,power_eight EIGHT from ct_outsource_city o, sm_position p where o.position_id=p.position_id and o.city_cde=?",cityCode).end();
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
		SQL sql2 = SQL.begin().sql("select city_nme NAME from city_code where city_cde='"+cityCode+"'").end();
		List<?> cityName= JdbcTemplateEx.getInstance().find(sql2);
		if(cityName.size()==1){
			this.setTransientVar("cityName", cityName.get(0));
		}
		String sqlStr="select o from Position o where o.positionId not in (select c.id.positionId from OutsourceCity c where c.id.cityCde=?)";
		SQL sql = SQL.begin().sql(sqlStr,cityCode).end();
		List<Position> plist=HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("cityCode", cityCode);
		this.setTransientVar("plist", plist);
		return success();
	}
	public Object actAdd(){
		String cityCode=request("cityCode").stringValue();
		int powerOne=request("powerOne").intValue();
		int powerTwo=request("powerTwo").intValue();
		int powerThr=request("powerThr").intValue();
		int powerFour = request("powerFour").intValue();
		int powerFive = request("powerFive").intValue();
		int powerSix = request("powerSix").intValue();
		int powerSeven = request("powerSeven").intValue();
		int powerEight = request("powerEight").intValue();
		String positionId=request("positionId").stringValue();
		String sql2="from CityInfo where cityCode=?";
		List<CityInfo> cityInfos=HibernateTemplateEx.getInstance().find(sql2, cityCode);
		CityInfo cityinfo=new CityInfo();
		if(cityInfos.size()==1){
			cityinfo=cityInfos.get(0);
		}
		OutsourceCity osc=new OutsourceCity();
		OutsourceCityId osci=new OutsourceCityId();
		osci.setPositionId(positionId);
		osci.setCityCde(cityCode);
		osc.setCityName(cityinfo.getCityName());
		osc.setId(osci);
		osc.setPowerOne(powerOne);
		osc.setPowerTwo(powerTwo);
		osc.setPowerThr(powerThr);
		osc.setPowerFour(powerFour);
		osc.setPowerFive(powerFive);
		osc.setPowerSix(powerSix);
		osc.setPowerSeven(powerSeven);
		osc.setPowerEight(powerEight);
		osc.setUpdateBy(this.getUserId());
		osc.setUpdateTime(DateUtils.getSysTimestamp());
		HibernateTemplateEx.getInstance().save(osc);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}
	public Object actRemove(){
		String positionId=request("positionId").stringValue();
		String cityCode=request("cityCode").stringValue();
		String sql="delete  ct_outsource_city where position_id='"+positionId+"' and city_cde='"+cityCode+"'";
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("cityCode", cityCode);
		return actQuery();
	}
	public Object actView(){
		String positionId=request("positionId").stringValue();
		String cityCode=request("cityCode").stringValue();
		SQL sql2 = SQL.begin().sql("select o.position_id POSID,power_one ONE,power_two TWO,power_thr THR from ct_outsource_city o where position_id=? and city_cde=?",positionId,cityCode).end();
		List<OutsourceCity> oscs = JdbcTemplateEx.getInstance().find(sql2);
		if(oscs.size()==1){
			this.setTransientVar("osc", oscs.get(0));
		}
		this.setTransientVar("cityCode", cityCode);
		return success();
	}
	public Object actUpdate(){
		String cityCode=request("cityCode").stringValue();
		int powerOne=request("powerOne").intValue();
		int powerTwo=request("powerTwo").intValue();
		int powerThr=request("powerThr").intValue();
		String positionId=request("positionId").stringValue();
		int powerFour = request("powerFour").intValue();
		int powerFive = request("powerFive").intValue();
		int powerSix = request("powerSix").intValue();
		int powerSeven = request("powerSeven").intValue();
		int powerEight = request("powerEight").intValue();
		
		
		OutsourceCityId osci=new OutsourceCityId();
		osci.setPositionId(positionId);
		osci.setCityCde(cityCode);
		
		OutsourceCity osc= (OutsourceCity)HibernateTemplateEx.getInstance().get(OutsourceCity.class, osci);
		osc.setPowerOne(powerOne);
		osc.setPowerTwo(powerTwo);
		osc.setPowerThr(powerThr);
		osc.setPowerFour(powerFour);
		osc.setPowerFive(powerFive);
		osc.setPowerSix(powerSix);
		osc.setPowerSeven(powerSeven);
		osc.setPowerEight(powerEight);
		osc.setUpdateBy(this.getUserId());
		osc.setUpdateTime(DateUtils.getSysTimestamp());
		HibernateTemplateEx.getInstance().update(osc);
		HibernateTemplateEx.getInstance().flush();
		this.setTransientVar("cityCode", cityCode);
		return actQuery();
	}
//	public Object actCheckPositionId(){
//		String cityCode=request("cityCode").stringValue();
//		String positionId=request("positionId").stringValue();
//		SQL sql2 = SQL.begin().sql("select * from th_task_category_position where position_id='"+positionId+"' and task_category_id='"+taskCategoryId+"'").end();
//		
//		return actQuery();
//	}
}
