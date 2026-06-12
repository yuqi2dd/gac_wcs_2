/*
 * Created on 200510る8ら
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.apps.cc.functions.mainleader.web;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.search.service.KPIHandler;
import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.ListBean;
import workbench.functions.common.Perspective;
import workbench.utils.DateUtils;
/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class KPIWebAction extends DaoWebAction {
	public Object actgetKPI()
	{
		Perspective perspective=(Perspective)getHttpSession().getAttribute("perspective");
		if (perspective == null) {
			logger.warn("no perspective");
			return this.forward("/index.jsp");
			//return mapping.findForward("home");
		}
		
		//get parmemter from  web site and put the param to attribute
		String userKPIs=request("userKPIs").stringValue();
	    String caseKPIs=request("caseKPIs").stringValue();
		//String searchType=(String)request.getParameter("radiobutton");
		String operation=request("operation").stringValue();
		String KPIType=request("KPIType").stringValue();
		setTransientVar("KPIType",KPIType);
		if(userKPIs!=null)
			setTransientVar("userKPIs",userKPIs);
		if(caseKPIs!=null)
			setTransientVar("caseKPIs",caseKPIs);
		String tts=request("tts").stringValue();
		String users=request("users").stringValue();
		String pos=request("pos").stringValue();
		String userOrPos=request("userOrPos").stringValue();
		int uOrp="pos".equals(userOrPos)?0:1;
		System.out.println("pos is:"+pos);
		if(operation==null)
		{
			 String startYear=request("year").stringValue();
		
		     String startMonth=request("month").stringValue();
		     String startDay=request("day").stringValue();
		
		      String endYear=request("yearEnd").stringValue();
		     String endMonth=request("monthEnd").stringValue();
		      String endDay=request("dayEnd").stringValue();
		       if(startDay.length()==1)
		    	   startDay="0"+startDay;
		        if(endDay.length()==1)
		    	   endDay="0"+endDay;
	             String startDate=startYear+"-"+startMonth+"-"+startDay;
	            String endDate=endYear+"-"+endMonth+"-"+endDay;
	            
	            String[] caseKPI=null;
	            if(caseKPIs!=null)
	            	caseKPI=caseKPIs.split(";");
	            String[] userKPI=null;
	            if(userKPIs!=null)
	              userKPI=userKPIs.split(";");
	            String[] userArray=null;
	            if(users!=null)
	            {
	            	userArray=users.split(";");
	            }
	            String[] ttArray=null;
	            if(tts!=null)
	            {
	            	ttArray=tts.split(";");
	            }
	           
	            List res=null;
	            if("User_KPI".equals(KPIType))
	              {
	            	res=this.getUserKPI(userKPI,"oldtime",startDate,endDate,userArray,ttArray,uOrp);
	            	setTransientVar("kpiMeta",KPIHandler.getTitleMap(userKPI));
	              }
	            else
	            {
	            	res=this.getCaseKPI(caseKPI,"oldtime",startDate,endDate,ttArray);
	            	setTransientVar("kpiMeta",KPIHandler.getTitleMap(caseKPI));
	            }
	            ListBean listbean=new ListBean(res,25,true,null);
	            
	            setTransientVar("rangeDate","["+startDate+"]-["+endDate+"]");
	            getHttpSession().setAttribute("listBean",listbean);
	            setTransientVar("kpiAMeta",DataSourceMeta.loadByName("KPI").getViewableFields_Map());
	            return success();
	           // return new ActionForward("/WEB-INF/jsp/struts/CCMainLeader/KPIListBean.jsp",false);
		}
		else 
		{
			
		   ListBean listbean=(ListBean)getHttpSession().getAttribute("listBean");
		   
			if (operation.equalsIgnoreCase("nextPage"))		
		     {
			   listbean.nextPage();
			  } 
		    else if (operation.equalsIgnoreCase("previousPage"))
		     {
			    listbean.previousPage();
		     }
		    else if (operation.equalsIgnoreCase("gotoPage"))
		     {
			     String pageNum = request("pageNum").stringValue();
			        if (pageNum != null)
			          {
				       try
				        {
					      int page = Integer.parseInt(pageNum);
					      listbean.setCurrentPage(page);
				        } 
				       catch (NumberFormatException numberFormatException)
				        {
				    	   throw Exceptions.code("Page number not set, cannot change page.");
					    // return throwError(numberFormatException.getMessage(), mapping, request);
				        }
			           }//if (pageNum != null)
			        else
			          {
			        	throw Exceptions.code("Page number not set, cannot change page.");
				       //return throwError("Page number not set, cannot change page.", mapping, request);
			          }
		     }//if (operation.equalsIgnoreCase("gotoPage"))
			
		
		}
		 if("User_KPI".equals(KPIType))
			 {
			  String[]userKPI=userKPIs.split(";");
			  setTransientVar("kpiMeta",KPIHandler.getTitleMap(userKPI));
			  
			 }
		 else
			 {
			 String[]caseKPI=caseKPIs.split(";");
			 setTransientVar("kpiMeta",KPIHandler.getTitleMap(caseKPI));
			 }
		 setTransientVar("rangeDate",request("rangeDate").stringValue());
		 setTransientVar("kpiAMeta",DataSourceMeta.loadByName("KPI").getViewableFields_Map());
		 //return new ActionForward("/WEB-INF/jsp/struts/CCMainLeader/KPIListBean.jsp",false);
		return success();
	}
	public Object actGetKPIDate() {
		String search = request("search").stringValue();
		setTransientVar("search", search);
		//Calendar cd = Calendar.getInstance();
		Calendar cd = DateUtils.getBusinessCalendar(CCaseConstants.BUSINESS_TIME_ID);
		String today = String.valueOf(cd.get(Calendar.YEAR)) + "-"
				+ String.valueOf(cd.get(Calendar.MONTH)) + "-"
				+ String.valueOf(cd.get(Calendar.DAY_OF_MONTH));
		setTransientVar("today", today);
		setTransientVar("kpiMeta",DataSourceMeta.loadByName("KPI"));
		return success();
	}

	public List getCaseKPI(String[]usrKPIs,String stype,String startDate,String endDate,String[]ttArr)
	{
		
		int len=usrKPIs.length;

		SQL[] sql=new SQL[len];
		
		
		if("oldtime".equals(stype))
		   {//历史查询
			  if(startDate.equals(endDate))//查询某天的
			  {	  
				  HashMap paras_map=new HashMap();
				  if(ttArr!=null&&ttArr.length!=0)
				   paras_map.put("tt_name",ttArr);
				  List paras=new ArrayList();
				  paras.add(startDate);
				  for(int i=0;i<len;i++)
				   {
				  if(usrKPIs[i].equals("case_kpi_avg_days"))//案件平均时长
			          {
					   List paras2=new ArrayList();
					   paras2.add(startDate);
					   paras2.add(startDate);
					   sql[i]=SQLMapService.getSQL("1.kpi.ajpjsc",paras2,paras_map);
			          }
			       else if(usrKPIs[i].equals("case_kpi_satisfy"))//案件满意比率
			    	   sql[i]=SQLMapService.getSQL("1.kpi.ajmybl",paras,paras_map);
				   else if(usrKPIs[i].equals("case_kpi_payment"))//案件回款率 
				      sql[i]=SQLMapService.getSQL("1.kpi.ajhkl",paras,paras_map);
				   else if(usrKPIs[i].equals("case_kpi_pending"))//案件等待比率
				      sql[i]=SQLMapService.getSQL("1.kpi.ajddpl",paras,paras_map);
				   else 
				      sql[i]=null;
				   }
			  }
			  else 
			  {//查询一个历史时期的
				  HashMap paras_map=new HashMap();
				  if(ttArr!=null&&ttArr.length!=0)
				   paras_map.put("tt_name",ttArr);
				  for(int i=0;i<len;i++)
				  {   
					  //paras.clear();
					  if(usrKPIs[i].equals("case_kpi_avg_days"))//案件平均时长
					  {
						   List paras=new ArrayList();
						   paras.add(startDate);
						   paras.add(endDate);
						   paras.add(startDate);
						   paras.add(endDate);
						  sql[i]=SQLMapService.getSQL("2.kpi.ajpjsc",paras,paras_map);
					  }
					   else if(usrKPIs[i].equals("case_kpi_satisfy"))//案件满意比率
					   {
						   List paras=new ArrayList();
						   paras.add(startDate);
						   paras.add(endDate);
						   paras.add(startDate);
						   paras.add(endDate);
						   sql[i]=SQLMapService.getSQL("2.kpi.ajmybl",paras,paras_map);
					   }
					   else if(usrKPIs[i].equals("case_kpi_payment"))//案件回款率 
					      {
						   List paras=new ArrayList();
						   paras.add(endDate);
						   paras.add(startDate);
						   paras.add(endDate);
						   sql[i]=SQLMapService.getSQL("2.kpi.ajhkl",paras,paras_map);
					      }
					   else if(usrKPIs[i].equals("case_kpi_pending"))//案件等待比率
					      {
						    List paras=new ArrayList();
							   paras.add(startDate);
							   paras.add(endDate);
							   paras.add(startDate);
							   paras.add(endDate);
						    sql[i]=SQLMapService.getSQL("2.kpi.ajddpl",paras,paras_map);
					      }
					   else 
					      sql[i]=null;
			
				  }
				  
			  }
		   }
		return this.getKPIs(usrKPIs,sql);
	}
	public List getUserKPI(String[]usrKPIs,String stype,String startDate,String endDate,String[]userArr,String[] ttArr,int userOrpos)
	{
		//CodeTableDAO codeTableDAO=(CodeTableDAO)this.getBean("codeTableDAO");
		int len=usrKPIs.length;
		//String[] sql=new String[len];
		SQL[] sql=new SQL[len];
		if("oldtime".equals(stype))
		   {//历史查询
			  
			  
			  if(startDate.equals(endDate))//查询某天的
			  {	  
				 // List paras=new ArrayList();
				  HashMap paras_map=new HashMap();
				  if(userArr!=null&&userArr.length!=0)
				   paras_map.put("uid",userArr);//oldvalue:userID
				  if(ttArr!=null&&ttArr.length!=0)
				   paras_map.put("tt_name",ttArr);
				 // paras.add(startDate);
				 if(userArr!=null&&userArr.length!=0)
				 {
					
				 }
				  for(int i=0;i<len;i++)
				   {
				  if(usrKPIs[i].equals("user_kpi_activeAct"))//用户每日有效工作时间比率
					 {    
					      List paras=new ArrayList();
					      paras.add(startDate);
					      sql[i]=SQLMapService.getSQL("1.kpi.yhmryxgzxj",paras,paras_map);
					 }
			        else if(usrKPIs[i].equals("user_kpi_actionlength"))//用户平均处理时长
			        {
			        	  List paras=new ArrayList();
			        	  paras.add(new Integer(userOrpos));
					      paras.add(startDate);
			        	  paras.add(new Integer(userOrpos));
					      paras.add(startDate);
			        	sql[i]=SQLMapService.getSQL("1.kpi.yhpjclsc",paras,paras_map);
			        }
				 else if(usrKPIs[i].equals("user_kpi_success"))//催收成功率
				 {
					 List paras=new ArrayList();
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
					 sql[i]=SQLMapService.getSQL("1.kpi.yhcscgl",paras,paras_map);
				 }
				 else if(usrKPIs[i].equals("user_kpi_payment"))//催收回款率
				 {
					 List paras=new ArrayList();
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
					 sql[i]=SQLMapService.getSQL("1.kpi.yhcshkl",paras,paras_map);
				 }
				 else if(usrKPIs[i].equals("user_kpi_actionType"))//行动分类统计 
				 {
					 List paras=new ArrayList();
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
					 sql[i]=SQLMapService.getSQL("1.kpi.yhxdfltj",paras,paras_map);
				 }
				 else if(usrKPIs[i].equals("user_kpi_actionRate"))//有效/无效行动占比
				 {
					 List paras=new ArrayList();
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
					 sql[i]=SQLMapService.getSQL("1.kpi.yhyxwxxdzb",paras,paras_map);
				 }
				 else if(usrKPIs[i].equals("user_kpi_effectiveCase"))//有效案件比率 
				 {
					 List paras=new ArrayList();
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
					 sql[i]=SQLMapService.getSQL("1.kpi.yhyxajbl",paras,paras_map);
				 }
				 else if(usrKPIs[i].equals("user_kpi_avgAction"))//平均行动数
				 {
					 List paras=new ArrayList();
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
					 sql[i]=SQLMapService.getSQL("1.kpi.yhpjxds",paras,paras_map);
				 }
				 else if(usrKPIs[i].equals("user_kpi_effectiveAction"))//案件有效满意比率
				 {
					 List paras=new ArrayList();
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
		        	  paras.add(new Integer(userOrpos));
				      paras.add(startDate);
					 sql[i]=SQLMapService.getSQL("1.kpi.yhanyxmlbl",paras,paras_map);
				 }
		         else
		             {
		                	 sql[i]=null;
		             }
				   }
			  }
			  else 
			  {//查询一个历史时期的
				  HashMap paras_map=new HashMap();
				  if(userArr!=null&&userArr.length!=0)
				   paras_map.put("uid",userArr);
				  if(ttArr!=null&&ttArr.length!=0)
				   paras_map.put("tt_name",ttArr);
				  for(int i=0;i<len;i++)
				  {
					  
					  if(usrKPIs[i].equals("user_kpi_activeAct"))//用户每日有效工作时间比率
				          {
						  List paras=new ArrayList();
						  paras.add(startDate);
						  paras.add(endDate);
						  paras.add(startDate);
						  paras.add(endDate);
						   sql[i]=SQLMapService.getSQL("2.kpi.yhmryxgzxj",paras,paras_map);
				          }
				        else if(usrKPIs[i].equals("user_kpi_actionlength"))//用户平均处理时长
					   {
				        	List paras=new ArrayList();
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
							
				        	sql[i]=SQLMapService.getSQL("2.kpi.yhpjclsc",paras,paras_map);
					   }
					 else if(usrKPIs[i].equals("user_kpi_success"))//催收成功率
					 {
						 List paras=new ArrayList();
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
						  sql[i]=SQLMapService.getSQL("2.kpi.yhcscgl",paras,paras_map);
					 }
					 else if(usrKPIs[i].equals("user_kpi_payment"))//催收回款率
					 {
						 List paras=new ArrayList();
						 	paras.add(endDate);
				        	paras.add(new Integer(userOrpos));
				        	paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							paras.add(endDate);
				        	paras.add(new Integer(userOrpos));
				        	paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
						 sql[i]=SQLMapService.getSQL("2.kpi.yhcshkl",paras,paras_map);
					 }
					 else if(usrKPIs[i].equals("user_kpi_actionType"))//行动分类统计 
					 {
						 List paras=new ArrayList();
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
						 sql[i]=SQLMapService.getSQL("2.kpi.yhxdfltj",paras,paras_map);
					 }
					 else if(usrKPIs[i].equals("user_kpi_actionRate"))//有效/无效行动占比
					 {
						  List paras=new ArrayList();
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
						 sql[i]=SQLMapService.getSQL("2.kpi.yhyxwxxdzb",paras,paras_map);
					 }
					 else if(usrKPIs[i].equals("user_kpi_effectiveCase"))//有效案件比率 
					 {
						 List paras=new ArrayList();
						  //paras.add(endDate);
						  //paras.add(startDate);
						  //paras.add(endDate);
						  
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
							
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
						 sql[i]=SQLMapService.getSQL("2.kpi.yhyxajbl",paras,paras_map);
					 }
					 else if(usrKPIs[i].equals("user_kpi_avgAction"))//平均行动数
					 {
						 List paras=new ArrayList();
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
						 sql[i]=SQLMapService.getSQL("2.kpi.yhpjxds",paras,paras_map);
					 }
					 else if(usrKPIs[i].equals("user_kpi_effectiveAction"))//案件有效满意比率
					 {
						 List paras=new ArrayList();
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
							
				        	paras.add(new Integer(userOrpos));
				        	paras.add(startDate);
							paras.add(endDate);
					        paras.add(new Integer(userOrpos));
					        paras.add(startDate);
							paras.add(endDate);
						
						 sql[i]=SQLMapService.getSQL("2.kpi.yhanyxmlbl",paras,paras_map);
					 }
				  }
				  
			  }
		   }
		return this.getKPIs(usrKPIs,sql);
	}

public List getKPIs(String[] userKPI,SQL[]sql){
    int len=userKPI.length;
    List result=new ArrayList();
    KPIHandler kpiHandler =KPIHandler.getInstance();
    for(int i=0;i<len;i++)
    {
        List list=kpiHandler.exec_SQL_title(sql[i],userKPI[i]);
        this.mergeList(result,list);   
    }
	return result;
	
}

public void mergeList(List result,List input)
{
	if(input==null)
		return;
	Iterator it=input.iterator();
	while(it.hasNext())
	{
		String[] ss=(String[])it.next();
		result.add(ss);
	}
}

//***************** end********************************  
}

