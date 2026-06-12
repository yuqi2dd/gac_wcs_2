package workbench.apps.css.csshx.web;

import java.util.List;

import workbench.apps.css.entities.generated.CreditRate;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class CreditRateWebAction extends DaoWebAction{

	public Object actQuery() {
		SQL sql = SQL.begin().sql("select o from CreditRate o order by o.creditYear asc").end();
		List rateList = HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("rateList", rateList);
		return success();
	}
	public Object actPreAdd(){
		return success();
	}
	public Object actAdd(){
		String yearStr = request("creditYear").stripedStringValue();
		String rateStr = request("creditRate").stripedStringValue();
		try{
			CreditRate creditRate = new CreditRate();
			creditRate.setCreditRate(Float.parseFloat(rateStr));
			creditRate.setCreditYear(new Integer(yearStr));
			creditRate.setModifyTime(DateUtils.getBusinessTimestamp("0001"));
			creditRate.setOperateUserId(this.getUserId());
			
			HibernateTemplateEx.getInstance().save(creditRate);
			HibernateTemplateEx.getInstance().flush();
			this.setTransientVar("creditRate", creditRate);
			return success();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.code("CreditSaving_Error").param(yearStr).param(rateStr);
		}
	}
	public Object actRemove(){
		String configId = request("configId").stringValue();
		
		CreditRate creditRate = (CreditRate)HibernateTemplateEx.getInstance().get(CreditRate.class, configId);
		if(creditRate !=null ){
			HibernateTemplateEx.getInstance().delete(creditRate);
			HibernateTemplateEx.getInstance().flush();
		}
		return actQuery();
	}
	//ViewDetail
	public Object actViewDetail(){
        String configId = request("configId").stringValue();
		CreditRate creditRate = (CreditRate)HibernateTemplateEx.getInstance().get(CreditRate.class, configId);
		this.setTransientVar("creditRate", creditRate);
		return success();
	}
}
