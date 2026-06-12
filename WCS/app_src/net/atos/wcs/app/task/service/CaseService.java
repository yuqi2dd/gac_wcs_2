package net.atos.wcs.app.task.service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;


public class CaseService {
	private static CaseService _inst = null;
	private static Object _obj = new Object();
	
	public static CaseService getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new CaseService();
			}
		}
		return _inst;
	}
	public int daysBetween(Date smdate,Date bdate) throws ParseException     
    {     
        SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");   
        smdate=sdf.parse(sdf.format(smdate));   
        bdate=sdf.parse(sdf.format(bdate));   
        Calendar cal = Calendar.getInstance();     
        cal.setTime(smdate);     
        long time1 = cal.getTimeInMillis();                  
        cal.setTime(bdate);     
        long time2 = cal.getTimeInMillis();          
        long between_days=(time2-time1)/(1000*3600*24);   
            
       return Integer.parseInt(String.valueOf(between_days));            
    } 

	public String getOutsourceFlag(String caseId){
		String flag = "N";
		SQL sql =SQL.begin().sql("select count(*) from OutsourceCase where status = 'A' and caseId =?" ,caseId).end();
		int i= HibernateTemplateEx.getInstance().findInt(sql, 0);
		flag = i==0?"N":"Y";
		return flag;
	}
}
