package workbench.functions.cityRegion.web;

import java.util.List;

import workbench.apps.css.entities.generated.CityInfo;
import workbench.apps.css.entities.generated.CityRegion;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.CodeTableWebAction;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;

public class CityRegionWebAction extends CodeTableWebAction{
	
	public Object actRemove(){
		String regionCode = requestPkValue();
		System.out.println("pkValue:"+regionCode);
		String result="";
		result=validate(regionCode);
		System.out.println(result);
		if(result.equals("Y")){
			CityRegion cityRegion=(CityRegion)HibernateTemplateEx.getInstance().get(CityRegion.class, regionCode);
			HibernateTemplateEx.getInstance().delete(cityRegion);
		}
		return success();
	 }
	public synchronized static String validate(String regionCode)	
	{
		SQL sql = new SqlBuilder().sql(" from CityInfo where regionCode= ? ",regionCode)
		.end();
		String result="Y";
		List<CityInfo> regionList = HibernateTemplateEx.getInstance().findByHQL(sql);
		System.out.println(regionList);
		if (regionList.size() > 0){
			result="N";
			throw new RuntimeException("请先删除该区域下的城市区域映射!");			
		}
		return result;
	}
}
