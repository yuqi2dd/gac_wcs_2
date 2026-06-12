package workbench.apps.cc.functions.search.service;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.OperationExecutionException;
/**
 * changed from CodeTableDao to CCSearchCaseTaskHandler
 * @author CN01350
 *
 */
public class CCSearchCaseTaskHandler extends EntityDao
{

	private static final long serialVersionUID = 3984442109506011849L;
	
	public static CCSearchCaseTaskHandler getInstance(){
		if(BeanLoader.containsBean(CCSearchCaseTaskHandler.class))
    		return (CCSearchCaseTaskHandler)BeanLoader.getBean(CCSearchCaseTaskHandler.class);
    	else
    		return new CCSearchCaseTaskHandler();
	}
	
	public List getCodeTable(String tablename,String [] columns,String where) throws OperationExecutionException
	{
		  if(tablename==null||tablename.equals(""))
			  return null;	
		  List codes = new ArrayList();
		  String sql=new String("select ");
		  int len=0;
		  if(columns!=null)
		       len=columns.length;			   
		try {
			if(len>1)
	          for(int i=0;i<len-1;i++)		
			     sql = sql+columns[i]+",";
			if(where!=null&&!where.trim().equals("")&&!where.trim().equals(" "))
			{
				if(len>=1)
 				  sql = sql+columns[len-1]+" from "+tablename+" where "+where;
				else
				  sql=sql+"* from "+tablename+" where "+where;	
			}
		   else 
			  {
			    if(len>=1)
			    {
			    	sql = sql+columns[len-1]+" from "+tablename;
			    }
			    else
			    	sql=sql+" * from "+tablename;	             
			  }
			//logger.info("SQL:"+sql);
			List temp = getJdbcTemplateEx().queryForList(sql);
			for(int i=0;i<temp.size();i++){
				Map map = (Map) temp.get(i);
				String[] ss = new String[map.keySet().size()];
				Iterator it = map.values().iterator();	
				for(int j=0;j<ss.length;j++){
					ss[j] = (String)it.next();
				}
				codes.add(ss);	
			}
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return codes;
	}
	public  List executeSQL(String sql) throws OperationExecutionException {
		 if(sql==null)
			  return null;	
		  sql=formatSQL(sql);
		  List codes = new ArrayList();
		 	   
		try {         
			//logger.info("SQL:"+sql);
			List temp = getJdbcTemplateEx().queryForList(sql);
			for(int i=0;i<temp.size();i++){
				Map map = (Map) temp.get(i);
				String[] ss = new String[map.keySet().size()];
				Iterator it = map.values().iterator();	
				for(int j=0;j<ss.length;j++){
					Object testObj=it.next();
					if(testObj==null)
                          ss[j]="";
					else
					  ss[j] =testObj.toString();
				}
				codes.add(ss);	
			}
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return codes;
		
	}
	public  List executeSQL_List(SQL sql) throws OperationExecutionException {

		 if(sql==null)
			  return null;	

		  List codes = new ArrayList();
		  String returnArray[]=null;
		 	   
		try {         
			
			List temp = getJdbcTemplateEx().queryForList(sql.getText(),sql.getParamsArray());

			if(temp!=null&&temp.size()>0)
				returnArray=new String[temp.size()];
			for(int i=0;i<temp.size();i++){
				Map map = (Map) temp.get(i);
				String[] ss = new String[map.keySet().size()];
				Iterator it = map.values().iterator();	
				for(int j=0;j<ss.length;j++){
					Object testObj=it.next();
					if(testObj==null)
                          ss[j]="";
					else
					  ss[j] =testObj.toString();
						returnArray[i]=testObj.toString();
				}
				
				codes.add(ss);	
			
			}
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return codes;
		
	}
	public  List executeSQL_Array(SQL sql) throws OperationExecutionException {
	
		 if(sql==null)
			  return null;	
		  List codes = new ArrayList();
		  String returnArray[]=null;
		 	   
		try {         
			logger.info("SQL:"+sql.getText());
			List temp = getJdbcTemplateEx().queryForList(sql.getText(),sql.getParamsArray());
			if(temp!=null&&temp.size()>0)
				returnArray=new String[temp.size()];
			for(int i=0;i<temp.size();i++){
				Map map = (Map) temp.get(i);
				String[] ss = new String[map.keySet().size()];
				Iterator it = map.values().iterator();	
				for(int j=0;j<ss.length;j++){
					Object testObj=it.next();
					if(testObj==null)
                          ss[j]="";
					else
					  ss[j] =testObj.toString();
						returnArray[i]=testObj.toString();
				}
			}
			codes.add(returnArray);	
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return codes;
		
	}
	public  List executeSQLForCase(String sql,String history) throws OperationExecutionException {
		 if(sql==null)
			  return null;	
		  List codes = new ArrayList();		 	   
		try {         
			logger.info("SQL:"+sql);
			sql=formatSQL(sql);
			List temp = getJdbcTemplateEx().queryForList(sql);
			for(int i=0;i<temp.size();i++){
				Map map = (Map) temp.get(i);
				String[] ss = new String[map.keySet().size()+1];
				Iterator it = map.values().iterator();
				for(int j=0;j<ss.length-1;j++){
					Object testObj=it.next();
					if(testObj==null)
                          ss[j]="";
					else
					  ss[j] =testObj.toString();
				}
				ss[ss.length-1]=history;
				codes.add(ss);	
			}
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return codes;
		
	}
	public  Map executeSQL_Map(String sql,String key) throws OperationExecutionException {
		 if(sql==null)
			  return null;		 	   
		try {         
			//logger.info("SQL:"+sql);
			List list= getJdbcTemplateEx().queryForList(sql);
			HashMap resultMap=new HashMap();
			if(list==null)
				return null;
			int len=list.size();
			//logger.info("DAO list size ="+len);
			for(int i=0;i<len;i++){
				Map map = (Map) list.get(i);
			    resultMap.put(map.get(key),map);
			}
			return resultMap;
			
		 } catch (Exception e) {
			e.printStackTrace();
			return null;
		 } 
		
	}
	public  Map executeSQL_Map(SQL sql,String key) throws OperationExecutionException {
		 if(sql==null)
			  return null;	
		 formatSQL(sql);
		try {         
			//logger.info("SQL:"+sql);
			List list= getJdbcTemplateEx().find(sql);
			HashMap resultMap=new HashMap();
			if(list==null)
				return null;
			int len=list.size();
			//logger.info("DAO list size ="+len);
			for(int i=0;i<len;i++){
				Map map = (Map) list.get(i);
			    resultMap.put(map.get(key),map);
			}
			return resultMap;
			
		 } catch (Exception e) {
			e.printStackTrace();
			return null;
		 } 
		
	}
	public  List exec_SQL_title(SQL sql,String title){
		 if(sql==null)
			  return null;		 	   
		List res = new ArrayList();
		try {         
			//logger.info("SQL:");
			String sqlstr=SQL.SQLToString(sql);
			//logger.info("SQL:" + sqlstr);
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
	public  List executeNameQueryList(String namequery) throws OperationExecutionException {
		 if(namequery==null)
			  return null;		 	   
		try {         
			//logger.info("SQL:"+namequery);
			List list=this.getHibernateTemplateEx().findByNamedQuery(namequery);
			List resultList=new ArrayList();
			if(list==null)
				return null;
			int len=list.size();
			//logger.info("DAO list size ="+len);
			for(int i=0;i<len;i++){
				Map map = (Map) list.get(i);
			    resultList.add(map);
			}
			
			return resultList;
			
		 } catch (Exception e) {
			e.printStackTrace();
			return null;
		 } 
		
	}
	public  Map executeNameQueryMap(String namequery,String key) throws OperationExecutionException {
		 if(namequery==null)
			  return null;		 	   
		try {         
			//logger.info("SQL:"+namequery);
			List list=this.getHibernateTemplateEx().findByNamedQuery(namequery);
			Map resultMap=new HashMap();
			if(list==null)
				return null;
			int len=list.size();
			//logger.info("DAO list size ="+len);
			for(int i=0;i<len;i++){
				String temp=list.get(i).toString();
				
			    resultMap.put(temp,temp);
			}
			return resultMap;
			
		 } catch (Exception e) {
			e.printStackTrace();
			return null;
		 } 
		
	}
	
	public  List exec_SQL_title(SQL sql,Map title){
		 if(sql==null)
			  return null;		 	   
		List res = new ArrayList();
		try {         
			//logger.info("SQL:");
			if(sql==null)
				return null;
			List list=this.getJdbcTemplateEx().queryForList(sql.getText(),sql.getParamsArray());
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
	
	public boolean checkID(String entityClassName,Object id)
	{
		SQL checkSQL=SQL.begin().sql("select count(*) from "+entityClassName+" entityAlias where entityAlias.id=?",id).end();
        List list=this.getHibernateTemplateEx().find(checkSQL.getText(),checkSQL.getParamsArray());
        if(list.size()==0)
        	return true;
        Integer ob=(Integer)list.get(0);
        int result=ob.intValue();
        if(result==0)
        	return true;
        else
            return false;
	}
	public static void formatSQL(SQL sql)
	{
		SQLMapService.formatSQL(sql);
	}
	public static String formatSQL(String sql)
	{
		return SQLMapService.generalizeStr(sql);
	}
}
