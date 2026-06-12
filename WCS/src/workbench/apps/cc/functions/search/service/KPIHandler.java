package workbench.apps.cc.functions.search.service;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
/**
 * changed from CodeTableDao to CCSearchCaseTaskHandler
 * @author CN01350
 *
 */
public class KPIHandler extends EntityDao
{

	private static final long serialVersionUID = -7066898989486769034L;
	
	public static KPIHandler getInstance(){
		if(BeanLoader.containsBean(KPIHandler.class))
    		return (KPIHandler)BeanLoader.getBean(KPIHandler.class);
    	else
    		return new KPIHandler();
	}

	public  List exec_SQL_title(SQL sql,String title){
		// TODO Auto-generated method stub
		 if(sql==null)
			  return null;		 	   
		List res = new ArrayList();
		try {         
			//logger.info("SQL:");
			
			String sqlstr=SQL.SQLToString(sql);
			logger.info("SQL:" + sqlstr);
			if(sqlstr==null)
				return null;
			//List list=this.getJdbcTemplate().queryForList(sql.getText(),sql.getParamsArray());
			List list= getJdbcTemplateEx().queryForList(sqlstr);
			if(list.size()==0)
			{
				String[] ss = new String[3];
				ss[0]=title;
				ss[1]="Y";
				ss[2]="0";
				res.add(ss);
			}
			for(int i=0;i<list.size();i++){
				Map map = (Map)list.get(i);
			    String[] ss = new String[map.keySet().size()+3];
			    ss[0]=title;//该指标的ID
			    if(i==0)
			    	ss[1]="Y";//第一条记录
			    else
			        ss[1]="N";
			    ss[2]=String.valueOf(ss.length-3);
				Iterator it = map.values().iterator();	
				for(int j=3;j<ss.length;j++){
					Object temp=it.next();
					if(temp!=null)
					ss[j] = temp.toString();
					else
				     ss[j]="";
				}			
				  res.add(ss);
			 }
		     return res;	
		 } catch (Exception e) {
			e.printStackTrace();
			return null;
		 } 
		
	}
	
	public  List exec_SQL_title(SQL sql,Map title){
		// TODO Auto-generated method stub
		 if(sql==null)
			  return null;		 	   
		List res = new ArrayList();
		try {         
			logger.info("SQL:");
			if(sql==null)
				return null;
			List list=this.getJdbcTemplate().queryForList(sql.getText(),sql.getParamsArray());
			//List list= getJdbcTemplate().queryForList(sql);
			   String[] strKPI=new String[1];
			   strKPI[0]=(String)title.get("KPIName");
			   res.add(strKPI);
			for(int i=0;i<list.size();i++){
				Map map = (Map)list.get(i);
			    String[] ss = new String[map.keySet().size()];
				Iterator it = map.values().iterator();	
				for(int j=0;j<ss.length;j++){
					Object temp=it.next();
					if(temp!=null)
					ss[j] = temp.toString();
					else
				     ss[j]="";
				}
			 if(i!=0)
				{
				   res.add(ss);				
				}
			 else
			 {//加上表头
				  String[] strTle=new String[ss.length];
				
				  Iterator ti=map.keySet().iterator();
				  for(int k=0;k<strTle.length;k++)
				  {
					  String strTMP=(String)ti.next();
					  strTMP=strTMP.toLowerCase();
					  strTle[k]=(String)title.get(strTMP);
				  }
				  res.add(strTle);
				  res.add(ss);
			 }
			}
			return res;
			
		 } catch (Exception e) {
			e.printStackTrace();
			return null;
		 } 
		
	}
	public static Map getTitleMap(String[]userKPIs)
	{
		int len=userKPIs.length;
		Map kpiTitle=new HashMap();
		
		//构造表头
		for(int i=0;i<len;i++)
		{
		   List ttList=new ArrayList();
		   
		   if("case_kpi_avg_days".equals(userKPIs[i]))
		   {//案件平均时长
			   ttList.add("task_type_id");
			   ttList.add("task_type_name");
			   ttList.add("avg_pjsc");
			 
			
		   }
		   else if("case_kpi_satisfy".equals(userKPIs[i]))
		   {//案件满意比率
			   ttList.add("task_type_id");
			   ttList.add("task_type_name");
			   ttList.add("satisfy_rate");
			  
		   }
		   else if("case_kpi_payment".equals(userKPIs[i]))
			{//案件回款率
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
			    ttList.add("payment_rate");
			 
			}
		   else if("case_kpi_pending".equals(userKPIs[i]))
			{//案件等待比率
			   ttList.add("task_type_id");
			   ttList.add("task_type_name");
			   ttList.add("pending_rate");
			}
		   else if("user_kpi_activeAct".equals(userKPIs[i]))
			{//用户每日有效工作时间
			   ttList.add("user_id");
			   ttList.add("user_name");
			   ttList.add("working_length");
			}
		   else if("user_kpi_actionlength".equals(userKPIs[i]))
			{//用户平均处理时长
			   ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			   ttList.add("task_type_name");
			   
			   ttList.add("case_length");
			}
		   else if("user_kpi_success".equals(userKPIs[i]))
			{//催收成功率
			    ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
			    ttList.add("success_rate");
			}
		   else if("user_kpi_payment".equals(userKPIs[i]))
			{//催收回款率
			    ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
				ttList.add("us_pym_rte");
			}
		   else if("user_kpi_actionType".equals(userKPIs[i]))
			{//行动分类统计
			    ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
				ttList.add("performance_id");
				ttList.add("action_amount");
			}
			else if("user_kpi_actionRate".equals(userKPIs[i]))
			{//有效/无效行动占比
			    ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
				ttList.add("performance_id");;
				 ttList.add("action_rate");	
			}
			else if("user_kpi_effectiveCase".equals(userKPIs[i]))
			{//有效案件比率
			    ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
				ttList.add("effective_rate");
			}
			else if("user_kpi_avgAction".equals(userKPIs[i]))
			{//平均行动数
			    ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
				ttList.add("manual_rate");
			}
			else if("user_kpi_effectiveAction".equals(userKPIs[i]))
			{//案件有效满意比率
			    ttList.add("user_id");
			    ttList.add("user_name");
			    ttList.add("task_type_id");
			    ttList.add("task_type_name");
				ttList.add("ptpSatisfyRate");
				ttList.add("ptpBrokenRate");
				
			}
		   ttList.add("record_date");
		   kpiTitle.put(userKPIs[i],ttList);//将一个kpi指标的相关表头加入到kpiTitle Map中
		}
	  return kpiTitle;
	}
	/*
	public static Map getTitle(String tablename)
	{//表和字段的对应关系
		//Map title=new HashMap();
	        
		
		WorkbenchBaseAction.getSourceMeta("kpi").getViewableFields_Map();
		if("case_kpi_avg_days".equals(tablename))
		{//案件平均时长
			title.put("KPIName","案件平均时长");
			title.put("task_type_id","任务队列编号");
			title.put("kpi_value","案件平均时长");
			title.put("record_date","记录日期");
			title.put("task_type_name","任务队列名称");
		}
		else if("case_kpi_satisfy".equals(tablename))
		{//案件满意比率
			title.put("task_type_id","任务队列编号");
			title.put("satisfy_rate","案件满意比率");
			title.put("record_date","记录日期");
			title.put("KPIName","案件满意比率");
			title.put("task_type_name","任务队列名称");
		}
		else if("case_kpi_payment".equals(tablename))
		{//案件回款率
			title.put("task_type_id","任务队列编号");
			title.put("payment_rate","案件回款率");
			title.put("record_date","记录日期");
			title.put("KPIName","案件回款率");
			title.put("task_type_name","任务队列名称");
		}
		else if("case_kpi_pending".equals(tablename))
		{//案件等待比率
			title.put("task_type_id","任务队列编号");
			title.put("pending_rate","案件等待比率");
			title.put("record_date","记录日期");
			title.put("KPIName","案件等待比率");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_activeAct".equals(tablename))
		{//用户每日有效工作时间
			title.put("action_user","用户/用户组ID");
			title.put("working_length","用户每日有效工作时间");
			title.put("record_date","记录日期");
			title.put("KPIName","用户每日有效工作时间");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_actionlength".equals(tablename))
		{//用户平均处理时长
			title.put("user_id","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("case_length","用户平均处理时长");
			title.put("record_date","记录日期");
			title.put("KPIName","用户平均处理时长");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_success".equals(tablename))
		{//催收成功率
			title.put("user_id","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("success_rate","催收成功率");
			title.put("record_date","记录日期");
			title.put("KPIName","催收成功率");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_payment".equals(tablename))
		{//催收回款率
			title.put("user_id","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("payment_rate","催收回款率");
			title.put("record_date","记录日期");
			title.put("KPIName","催收回款率");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_actionType".equals(tablename))
		{//行动分类统计
			title.put("user_id","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("performance_id","行动类别");
			title.put("action_amount","行动数量");
			title.put("record_date","记录日期");
			title.put("KPIName","行动分类统计");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_actionRate".equals(tablename))
		{//有效/无效行动占比
			title.put("action_user","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("performance_id","行动类别");
			title.put("action_rate","行动比率");
			title.put("record_date","记录日期");
			title.put("KPIName","有效/无效行动占比");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_effectiveCase".equals(tablename))
		{//有效案件比率
			title.put("user_id","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("effective_rate","有效案件比率");
			title.put("record_date","记录日期");
			title.put("KPIName","有效案件比率");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_avgAction".equals(tablename))
		{//平均行动数
			title.put("user_id","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("manual_rate","平均行动数");
			title.put("record_date","记录日期");
			title.put("KPIName","平均行动数");
			title.put("task_type_name","任务队列名称");
		}
		else if("user_kpi_effectiveAction".equals(tablename))
		{//案件有效满意比率
			title.put("user_id","用户/用户组ID");
			title.put("task_type_id","任务队列编号");
			title.put("ptpResultRate","案件有效满意比率");
			title.put("record_date","记录日期");
			title.put("KPIName","案件有效满意比率");
			title.put("task_type_name","任务队列名称");
		}
		else
		  return null;
	  return title;
	}*/
}

