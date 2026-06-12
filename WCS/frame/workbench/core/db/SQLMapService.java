/*
 * Created on 20059る30ら
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.core.db;


import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.TaskType;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.ListUtils;
/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class SQLMapService {

	
	private String filePath=null;//xml文件存放目录
//	private SAXReader saxReader = new SAXReader();
//	private static String appName="workbench";//项目的名称
//	private static String userPath = System.getProperty("user.dir");
//	private static  String rootPath = getRootPath();
	private static Map SQLMap=new HashMap();
	private static Map FunctionMap=new HashMap();
	private static Map HQLMap=new HashMap();
	private static String fetchStr=null;
	private static String DBName=null;
	private static Map orderbyTemplate=new HashMap();
	public  String getDBName()
	{
		return DBName;
	}
	public void setFilePath(String filepath)
	{
		this.filePath=filepath;
		Element node = Dom4jUtils.loadFromClassPath(filepath);
		InitializeMap(node);
		
	}
	private void InitializeMap(Element node)
	{
	    String DBname=node.attributeValue("DBType");
	    DBName=DBname;
	    if(DBname!=null)
	       {
	    	SQLMap.put("DBType",DBname);
	    	FunctionMap.put("DBType",DBname);
	    	HQLMap.put("DBType",DBname);
	       }
	      //Initiaze Map
	    //Initialize fetchStr
	      initialFetchStr(node,DBname);
	       initializeFunctionMap(node,DBname);
	       initializeSQLMap(node,DBname);
	}
	private void initialFetchStr(Element node,String DBName)
	{
		Element fetchRoot=node.element("DBFetch");
		String str="fetch first N rows only";
		if(fetchRoot==null)
		{
			setFetchStr(str);
			return ;
		}
		Element fetchElm=fetchRoot.element(DBName);
		if(fetchElm==null)
		{
			setFetchStr(str);
			return ;
		}
		setFetchStr(fetchElm.getText());
	}
	private void setFetchStr(String str)
	{
		fetchStr=str;
	}
	public  String getFetchStr()
	{
		return fetchStr;
	}
	private boolean initializeFunctionMap(Element node,String DBType)
	{
		Element funcRoot=node.element("DBFunction");
		//Element currentDBElemnt=funcRoot.element(DBType);
		//if(currentDBElemnt==null)
			//return false;
       // List DBFuncsList=currentDBElemnt.elements();//只是取得当前有效的function
       
		 List DBFuncsList=funcRoot.elements();
        Iterator it=DBFuncsList.iterator();
       
        while(it.hasNext())
         {
        	 Element DBFunc=(Element)it.next();
        	 Element DBFunc1=DBFunc.element(DBType);//特定的数据库函数
        	 String DBName=DBFunc.attributeValue("name");
        	// String parasNum=DBFunc.attributeValue("paras");
        	 String DBFunction=DBFunc1.getText();
        	 if(DBName==null||DBFunction==null)
        	    return false;
        	 else
        	 {
        	
        		 FunctionMap.put(DBName,DBFunction);	 
        	 }
         }
         return true;
	} 
	private boolean initializeSQLMap(Element node,String DBType)
	{
		Element sqlRoot=node.element("SQLClause");
		if(sqlRoot==null)
			return false;
        List SQLsList=sqlRoot.elements();
        if(SQLsList==null)
        	return false;
        Iterator it=SQLsList.iterator();
        boolean result=true;
         while(it.hasNext())
         {
        	 Element SQL_e=(Element)it.next();
        	 String SQLType=SQL_e.attributeValue("DBType");
        	 String hql=SQL_e.attributeValue("SQLType");
        	 
        	 if("All".equals(SQLType)||DBType.equals(SQLType))
        	 {
        		 String SQLText=SQL_e.getText();	 
            	 //Generalize SQL
        		 SQLText=generalizeStr(SQLText);
        		 //
        		 String SQLName=SQL_e.attributeValue("name");
        		 if("HQL".equals(hql))
            	 {
            		 HQLMap.put(SQLName,SQLText);
            	 }
        		 else
        		     SQLMap.put(SQLName,SQLText);
            	 if(result)
            		result=false; 
        	 }
        	    	 
         }
         return !result;
	}
   public static String getFunctionByName(String function_name)
   {
	   if(function_name==null)
		   return null;
	   return (String)FunctionMap.get(function_name);
   }
   public static String getSQLByName(String sql_name)
   {
	   if(sql_name==null)
		   return null;
	  final String sql=(String)SQLMap.get(sql_name);
	   if(sql==null)
		   return (String)HQLMap.get(sql_name);
	   return (String)SQLMap.get(sql_name);
   }
  /*private static Map getSQLMap()
   {
	   return SQLMap;
   }*/
   private static Map getFunctionMap()
   {
	   return FunctionMap;
   }
   public static SQL getSQL(String sqlname,List params)
   {
	   String sqltext=(String)SQLMap.get(sqlname);
	   if(sqltext==null)
		   sqltext=(String)HQLMap.get(sqlname);
	   SQL sql=new SQL(sqltext,params);
	   return sql;
   }
   public static SQL getSQL(String sqlname,List params,Map paras)
   {
	   String sqltext=(String)SQLMap.get(sqlname);
	   if(sqltext==null)
		   sqltext=(String)HQLMap.get(sqlname);
	   SQL sql=new SQL(sqltext,params);
	   if(paras!=null&&!paras.isEmpty())
	     setParameterList(sql,paras);
	   return sql;
   }
   /*
	* 求一个函数最外层的)的index号
	*
	*/
	private static int getKouIndex(String str,String funcName)
	{
		 int len=str.length();
		 int start=str.indexOf(funcName+"(");
		 if(start==-1)
		   return -1;
		 int num=1;
		 //System.out.println(str);
		 char[] strchar=str.toCharArray();
		 for(int i=start+1+funcName.length();i<len;i++)
		  {
		  	  char check=strchar[i];
		  	  if(check=='(')
		  	      num++;
		  	  else if(check==')')
		  	      num--;
		  	  if(num==0)
		  	      return i;		  	     
		  }
		 return -1;
	}
	private static  int getStartIndex(String res,String funName)
	{
		return res.indexOf(funName+"(");
	}
	public static String getRealFunction(String functionName,List paras)
	{
		
		String functionStyle=getFunctionByName(functionName);
		if(functionStyle==null)
			throw Exceptions.code("SQLMapService.function_not_found").param(functionName);
		String paraStr=getParaStr(functionStyle,functionName);
	
		String realFunName=null;
		List parasList=null;
		if(paraStr!=null)
			//org.springframework.util.StringUtils
		{
			int tmp=functionStyle.indexOf('(');
			if(tmp!=-1)
			   realFunName=functionStyle.substring(0,tmp);
			else
				{
				   realFunName=functionStyle;
				   return realFunName;
				}
			  parasList=getPara(paraStr);
			
			return realFunName+"("+copyPara(paras,parasList)+")";//copyPara 
		}
		else
			return functionStyle;
	}
	private static String copyPara(List values,List paras)
	{
		String result="";
		int j=0;
		for(int i=0;i<paras.size();i++)
		{
			if(((String)paras.get(i)).startsWith("#"))
				result=result+","+(String)values.get(j++);
			else 
			    result=result+","+(String)paras.get(i);
		}
		if(result.length()!=0)
			result=result.substring(1);
		return result;
	}
	private static List getPara(String str)
	{
		List res=new ArrayList();
		if(str.indexOf(',')==-1)
			{
			  res.add(str);
			  return res;
			}
		
		char[] strA=str.toCharArray(); 
		String result=null;
		
		boolean open=false;
		int start=0;
		for(int i=0;i<strA.length;i++)
		{
			if(strA[i]==','&&open)
			{
				result=str.substring(start,i);
				start=i+1;
				res.add(result.trim());
		     }
			if(strA[i]=='\''&&!open)
				open=true;
			else if(strA[i]=='\''&&open)
				open=false;
		   
		}
		if(start!=0&&!open)
		{
			res.add(str.substring(start).trim());
		}
		return res;
		
	}
	//获得函数表达式
	/*
	 * 如果函数没有参数，返回函数名如sysdate
	 * 如果函数带空参数，返回函数名（）如char（）
	 * 
	 */
	public static  String getFunctStr(String res,String funName)
	{         
		 int startIndex=getStartIndex(res,funName);
		 if(startIndex==-1)
		    {
			  startIndex=res.indexOf(funName);
			  if(startIndex!=-1)
				   return res.substring(startIndex,startIndex+funName.length());
			  return null;
		    }
		 int KouIndex=getKouIndex(res,funName);
		// System.out.println("is:"+res.substring(startIndex,KouIndex+1));
		 return res.substring(startIndex,KouIndex+1);
	}
	//获得参数字符串
	/*
	 * 在字符串funstr中，抽取出funstr中的函数参数。
	 * 例子：
	 *   funstr: cast(A as date) 则返回：A as date
	 *   funstr：to_char(A,'yyyy--mm-dd') 则返回： A,'yyyy-mm-dd'
	 * 返回：如果函数没有参数，返回null，即sysdate 或者char()都会返回null
	 */
	private static String getParaStr(String funstr,String funName)
	{
		  if(funstr==null)
		     return null;
		  int len_fn=funName.length();
		  int len_fs=funstr.length();
		  if(len_fn>=len_fs)
			  return null;
		  return funstr.substring(len_fn+1,len_fs-1);
	}

	private static void getDouIndex(String res,List paras)
	{
		 if(res==null||res.length()==0)
		   return;
		int kou=0;
		int dou=0;
		boolean first=true;
		
		char[]strchar=res.toCharArray();
		int len=res.length();
	  int startIndex=0;
	  boolean find=false;
		for(int i=0;i<len;i++)
		   {
		   	 switch(strchar[i])
		   	 {
		   	 	case '(':
		   	        kou++;
		   	        break;
		   	 case ')':
		   	        kou--;
		   	        break;
		   	 case '\'':
		   	       // System.out.println('0');
		   	       	if(first)
		   	       	   dou++;
		   	       	else
		   	       	   dou--;
		   	       	first=!first;
		   	        break;
		   	 case ',':
		   	        if(kou==0&&dou==0)
		   	           {
		   	           	
		   	           	 String paraStr=res.substring(startIndex,i);
		   	           //	 System.out.println(paraStr);
		   	           	 if(paraStr!=null)
		   	           	   paras.add(paraStr);
		   	           	 startIndex=i+1;
		   	           	 if(!find)
		   	           	   find=true;
		   	           }
		   	 }	   	 
		   }
		   //System.out.println(res.substring(startIndex,len));
		 if(!find&&res!=null)
		    paras.add(res);
		 else if(res!=null)
		    paras.add(res.substring(startIndex,len));	    
	}
    //特殊化sql语句，即将本系统中的sql函数进行解析成相应的数据库函数
    public static String generalizeStr(String res)
    {
    	Map funMap=getFunctionMap();
	    if(funMap==null||funMap.isEmpty())
		 return res;
       Iterator it=funMap.keySet().iterator();
      while(it.hasNext())
      {
	   String funName=(String)it.next();
	   res=replaceStrByname(res,funName);	   
       }
	   return res;
    }
	//将res中的函数name替换成正确的函数
	private static   String replaceStrByname(String res,String name)
	{
		 int index=res.indexOf(name);
		 if(index==-1)
			 return res;
		 List li=new ArrayList(); 
		 while(index!=-1)
		 {
		 	    String funstr=getFunctStr(res,name);
		 	    //int funIndex=res.indexOf(name);
		 	    
		 	    String paraStr=getParaStr(funstr,name);
		 	   // System.out.println("funstr:"+funstr);
		 	   // System.out.println("paraStr:"+paraStr);
		 	    if(paraStr!=null&&paraStr.length()!=0)
		 	       {
		 	           getDouIndex(paraStr,li);
		 	           if(li.size()!=0)
		 	             {
		 	               	 String realFun=formRealFun(name,li,funstr);
		 	               	 //System.out.println("realfun:"+realFun);
		 	               	 
		 	               	  String result=res.substring(0,index)+realFun+res.substring(index+funstr.length());
		 	               	  res=result;
		 	               	  //System.out.println("res:"+res);
		 	     	 	  }
		 	           else
		 	           {
		 	               String regex=getFuncRegex(name);
		 	        	   String funcname=formRealFun_01(name);
		 	        	   res=res.replaceAll(regex,funcname);
		 	        	   res=res.replace('\n',' ');
		 	           }
		 	     	 
		         }
		 	    else
		 	    {
		 	    	   String regex=getFuncRegex(name);
	 	        	   String funcname=formRealFun_01(name);
	 	        	   res=res.replaceAll(regex,funcname);
	 	        	  res=res.replace('\n',' ');
		 	    }
		   index=res.indexOf(name);
		   li.clear();
		 }
		// System.out.println(res);
		 return res;
	}
	
	private static String getFuncRegex(String name)
	{
		if(name.indexOf("[[")==-1)
			 return name;
		int len=name.length();
		name="\\[\\["+name.substring(2,len-2)+"\\]\\]";
		/*
		if(name.indexOf('(')!=-1)
		{
			name=name.replaceAll("\\(","\\(");
		}
		if(name.indexOf(')')!=-1)
		{
			name=name.replaceAll("\\)","\\)");
		}
		if(name.indexOf('*')!=-1)
		{
			name=name.replaceAll("\\*","\\*");
		}
		if(name.indexOf('[')!=-1)
		{
			name=name.replaceAll("\\[","\\[");
		}
		if(name.indexOf(']')!=-1)
		{
			name=name.replaceAll("\\]","\\]");
		}if(name.indexOf('{')!=-1)
		{
			name=name.replaceAll("\\{","\\{");
		}if(name.indexOf('}')!=-1)
		{
			name=name.replaceAll("\\}","\\}");
		}
		if(name.indexOf('?')!=-1)
		{
			name=name.replaceAll("\\?","\\?");
		}
		if(name.indexOf('\\')!=-1)
		{
			name=name.replaceAll("\\","\\");
		}*/
		return name;
	}
	
	private static String formRealFun_01(String name)
	{
		return getFunctionByName(name);
	}
	private static String formRealFun(String name,List li,String funstr)
	{
		 int size=li.size();
		 String funcname=getFunctionByName(name);
		 if(funcname.indexOf("&va_riable_")==-1)
		 {
			   String regex=getFuncRegex(name);
			 return  funstr.replaceAll(regex,funcname);
		 }
		 name=getFunctionByName(name);
		 for(int i=0;i<size;i++)
		   {
			
		   	String para=(String)li.get(i);
		   	String realpara="&va_riable_"+String.valueOf(i+1);
		   	if(name.indexOf(realpara)!=-1)
		   	 {
		   		name=name.replaceFirst(realpara,para);
		   		name=name+",";
		   	 }
		   	 
		   }
		 if(size!=0)
		    {
		    	size=name.length();
		    	name=name.substring(0,size-1);
		    }
		 //else
		   //name=name+")";
		 return name;
	}
	/*
	public List queryBySQLName_list(String name,Object[]paras)
	{
		String sql=(String)this.SQLMap.get(name);
		boolean isSQL=true;
        if(sql==null)
        {
        	sql=(String)this.HQLMap.get(name);
        	isSQL=false;
        	if(sql==null)
        		return null;
        }
        return queryBySQL_List(sql,paras,isSQL);
	}
	
	public Map queryBySQLName_Map(String name,Object[]paras)
	{
		String sql=(String)this.SQLMap.get(name);
		boolean isSQL=true;
		if(sql==null)
	    {
		  sql=(String)this.HQLMap.get(name);
		  isSQL=false;
		  if(sql==null)
			  return null;
		}
	  return queryBySQL_Map(sql,paras,isSQL);			
	}
    public  List queryBySQL_List(String sql,Object[]paras,boolean isSQL)
    {
    	if(isSQL)
    	{
    	   if(paras!=null)
    	      return getJdbcTemplate().queryForList(sql,paras);
    	   else
    		 return getJdbcTemplate().queryForList(sql);
    	}
    	else
    	{
    		
     	   if(paras!=null)
     	      return getHibernateTemplateEx().find(sql,paras);
     		   //return this.findByHQL(sql,paras);
     	   else
     		  return getHibernateTemplateEx().find(sql);
     		  // return findByHQL(sql);
    	}
    }*/
	/*
    public Map queryBySQL_Map(String sql,Object[]paras,boolean isSQL)
    {
    	if(isSQL)
    	{
    		if(paras!=null)
    	    	  return getJdbcTemplate().queryForMap(sql,paras);
    	    	else
    	    	   return getJdbcTemplate().queryForMap(sql);
    	}
    	else
    	{
    	
    		System.out.println("queryBySQL_Map does not support HQL");
    		return null;
    	}
    	
    }*/
 public static SQL setParameterList(SQL sql,Map listParas)
 {
	 String sqlStr=sql.getText();
	 Iterator it=listParas.keySet().iterator();
	 String inStr="";
	 //boolean Empty_flag=true;
	 while(it.hasNext())
	 {
		 String key=(String)it.next();
		 String[] value=(String[])listParas.get(key);
		 inStr="";
		 for(int i=0;i<value.length;i++)
		    inStr=inStr+"'"+value[i]+"',";
		 if(sqlStr.indexOf(":"+key)!=-1)
		 {
			int len=inStr.lastIndexOf(",");
	        if(len!=-1)
	        	inStr=inStr.substring(0,len);
			sqlStr=sqlStr.replaceAll(":"+key,inStr);
		 }
	 }
	 sql.setText(sqlStr);
	 return sql;
 }

 public static SQL getSQLClassByName(String name)
 {
	 
	String sql=(String)SQLMap.get(name);
	if(sql==null)
	return null; 
	return new SQL(sql);
 }
 public static SQL getSQLClassByName(String name,List paras)
 {
	String sql=(String)SQLMap.get(name);
	if(sql==null)
	return null; 
	return new SQL(sql,paras);
 }
 
 /**
  * 请逐步迁移用到该方法的程序到新方法public static String getDynSqlByName(String name, Map paramMap, List paramValueList) 下
  * @deprecated
  * @see SQLMapService.getDynSqlByName
 * @param name
 * @param paraMap
 * @return
 */
public static SQL getSQLClassByName(String name,Map paraMap)
 {
	 String sql=(String)SQLMap.get(name);
	 if(sql==null||sql.length()<=0)
		 return null;
	 Iterator it=paraMap.entrySet().iterator();
	 while(it.hasNext())
	 {
		 Map.Entry entry=(Map.Entry)it.next();
		 String key=(String)entry.getKey();
		 Object value=entry.getValue();
		 if(value instanceof String||value instanceof java.sql.Timestamp||value instanceof java.util.Date)
		 {
			 sql=sql.replaceAll(":"+key,"'"+value.toString()+"'");
		 }
		 else if(value instanceof List)
		 {
			 String strValue=getStrFromList((List)value);
			 sql=sql.replaceAll(":"+key,strValue);
		 }
		 else if(value instanceof Object[]){
			 String strValue=getStrFromArray((Object[])value);
			 sql=sql.replaceAll(":"+key,strValue);
		 }
		 else
			 sql=sql.replaceAll(":"+key,value.toString());
			
			 
	 }
	 return new SQL(sql);
 }
 private static String getStrFromArray(Object[]arrs){
	 if(arrs==null)
		 return null;
	 String result="";
	 for(int i=0;i<arrs.length;i++){
		   if(arrs[i] instanceof String ||arrs[i] instanceof java.sql.Timestamp||arrs[i] instanceof java.util.Date)
	    		result=result+",'"+arrs[i].toString()+"'";	
	    	else 
	    		result=result+","+arrs[i].toString();
	 }
	 if(result.length()>0)
	      result=result.substring(1);
		return  result;
 }
 
 /**
  * 返回一个字符串，以","分隔值
  * @param list
  * @return
  */
 private static String getStrFromList(List list)
 {
	 String result="";
	 if(list==null||list.size()<=0)
		 return "";
    Iterator it=list.iterator();
    while(it.hasNext())
    {
    	Object obj=it.next();
    	 if(obj instanceof String ||obj instanceof java.sql.Timestamp||obj instanceof java.util.Date)
    		result=result+",'"+obj.toString()+"'";
    	else
    		result=result+","+obj.toString();
    }
    if(result.length()>0)
      result=result.substring(1);
	return  result;
 }
 /*
  * return int:
  *       1:  .sql("
  *       2:  .in(
  *       3:  .subquery(
  *       4.  .sql(SQL
  */
 public static SQL getSQLFromString(String sql)
 {
	 if(sql.indexOf("SQL.begin().sql(")==-1)
		 return null;
	 sql=sql.substring(11);//即以.sql(开始
	
	 SqlBuilder sb=new SqlBuilder();
	 int type=isTrueFormat(sql);//分辨到底是
	 int next=-1;
	 String para1="";
	 while(type!=-1)
	 {
		switch(type)
		{
		   case 1:
		           sql=sql.substring(5);//start with "
		          
		           next=findClause(sql,'(',')');
		           String text=sql.substring(1,next);//括号内的东西,不包括"
		           int dnext=findClause(text,'\"','\"');
		           para1=text.substring(1,dnext);
		           if(next==dnext+1) //即.sql("****")形式
		           {
		        	   sb.sql(para1);
		        	   break;
		           }
		           break;
		   case 2:break;
		   default:;
		}
		if(sql.length()<=next+1)
		  sql=sql.substring(next+1);
		type=isTrueFormat(sql);
	 }
	
	 
	 
	 
		 
           
	 //SQL temp=new SQL("e");

	 return null;
 }
 /*
  * return int:
  *       1:  .sql("
  *       2:  .in(
  *       3:  .subquery(
  *       4.  .sql(SQL
  */
 public static int isTrueFormat(String sql)
 {//1:.sql("
	 if(sql==null)
		 return -1;
	 if(sql.indexOf(".sql(\"")==0)
		 return 1;
	 else if(sql.indexOf(".in(")==0)
		 return 2;
	 else if(sql.indexOf(".subquery(")==0)
		 return 3;
	 else if(sql.indexOf(".sql(")==0)
		 return 4;
	 else 
		 return -1;
 }
 /*
  * beginsignal :开始标志符；endsignal:结束标志符
  * 例子：beginsignal:(,",[,{
  *      endsignal  :),",],}
  * parameters clause:输入的。
  */
 private static int findClause(String clause,char beginsignal,char endsignal)
 {
	 if(clause==null)
		 return -1;
	 int len=clause.length();
	 int test=1;
	 for(int i=0;i<len;i++)
		 {
		   char tchar=clause.charAt(i);
		   if(tchar==endsignal)
			   test--;
		   else if(tchar==beginsignal)
			   test++;
		   if(test==0)
			   return i;//返回')'的位置
		 }			
	 return -1;//出错
 }
 public static void formatSQL(SQL sql)
 {
	String sqlText=sql.getText();
	sqlText=generalizeStr(sqlText);
	sql.setText(sqlText);  
 }
/**
 * 获得long型的sequence，
 * @param seq_name
 * @return
 */
 public long findLong(String seq_name)
 {
	 String sql=getSQLByName(seq_name);
	 if(sql==null)
		 throw Exceptions.code("sqlMapService can not find by matched SQL with its name:").param(seq_name);
	 return JdbcTemplateEx.getInstance().findLong(new SQL(sql));
	
 }
 
 public static void removeOrderbyTemplate(String templateId)
 {
	 if(templateId==null){
		 return ;
	 }
	 if(orderbyTemplate.containsKey(templateId)){
		 synchronized(orderbyTemplate){
			 orderbyTemplate.remove(templateId);
		 }
	 }
	 
 }
 public static SQL getTaskListSort(TaskType tt,Map Table_Name_ALias_map)
 {
	 if(tt==null)
	     return null;
	// String contentId=tt.getSortTemplateId();
	 //if(contentId==null)
	 //{
		// throw Exceptions.code("contentTemplateId_is_null");
	 //}
	// ContentTemplate ct=(ContentTemplate)EntityManager.get(ContentTemplate.class,contentId);
	 
	 ContentTemplate ct=tt.getContentTemplate();
	 if(ct==null)
	 {
		// throw Exceptions.code("ContentTemplate_entity_not_found_with_taskTypeId").param(tt.getTaskTypeID());
		 return null;
	 }
	 Element root=Dom4jUtils.load(ct.getContentTemplateDocument());
	 String orderby=parseSortTemplate(root,Table_Name_ALias_map);
	 return new SQL(orderby);
 }
 public static String parseSortTemplate(Element orderBy,Map Table_Name_ALias_map )
	{
		// TODO Auto-generated method stub
		Map map = new HashMap();
		StringBuffer buffer = new StringBuffer();
		try
		{
			//Document doc = DocumentHelper.parseText(xml);
			//Element orderBy = doc.getRootElement();
			List list = orderBy.elements("table");
			for (Iterator it = list.iterator(); it.hasNext();)
			{
				Element table = (Element) it.next();
				String tableName = table.attributeValue("name");
				tableName=tableName.toLowerCase();
				String tableAlias = (String) Table_Name_ALias_map
						.get(tableName);
				if(tableAlias==null)
				{
					tableAlias=tableName;
				}
				List temp = table.elements("field");
				for (Iterator itb = temp.iterator(); itb.hasNext();)
				{
					Element field = (Element) itb.next();
					String name = field.attributeValue("name");
					String asc = field.attributeValue("asc");
					asc = "asc".equals(asc) ? " asc" : " desc";
					buffer.setLength(0);// clear
					buffer.append(tableAlias).append(".").append(name).append(
							asc);
					String seqStr = field.attributeValue("sequence");
					Integer sequence = Integer.valueOf(seqStr);
					map.put(sequence, buffer.toString());
				}
			}
			buffer.setLength(0);
			//for (int i = 1; i <= map.size(); i++)
			//Colin modify this to support TIME_STATUS with index 0.
			for (int i = 0; i <= map.size(); i++)
			{
				String fragment = (String) map.get(new Integer(i));
				if(fragment!=null){
					buffer.append(fragment).append(",");
				}
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return " order by " + buffer.substring(0, buffer.length() - 1);
	}
 public static String addFetchStr(String sql,int N)
 {
	String realFetchStr=fetchStr.replaceFirst("\\$N",String.valueOf(N));
    if("DB2".equals(DBName)||"Oracle".equals(DBName)||"MYSQL".equals(DBName))
      return sql+" "+realFetchStr;
    else if("MSSQL".equals(DBName)||"INFORMIX".equals(DBName))
    	return sql.replaceFirst("select","select "+realFetchStr);
    else 
    	return sql;
 }
 public static SQL addFetchStr(SQL sql,int N)
 {
	String sqlstr=sql.getText();
	String realFetchStr=fetchStr.replaceFirst("\\$N",String.valueOf(N));
    if("DB2".equals(DBName)||"Oracle".equals(DBName)||"MYSQL".equals(DBName))
    {
    	sqlstr=sqlstr+" "+realFetchStr;
    	return new SQL(sqlstr,sql.getParams());
    	//return sqlstr+" "+realFetchStr;
    }
    else if("MSSQL".equals(DBName)||"INFORMIX".equals(DBName))
    	{
    	 sqlstr=sqlstr.replaceFirst("select","select "+realFetchStr);
    	 return new SQL(sqlstr,sql.getParams());
    	 //return sql.replaceFirst("select","select "+realFetchStr);
    	}
    else 
    	{
    	   return sql;
    	}
 }
 
 	/**
 	 * 获得动态sql并通过修改传入List返回按sql顺序排序的参数list
 	 * @Kevin
 	 * @param name
 	 * @param paramMap
 	 * @param paramValueList 必须不为null 否者会抛出空指针异常
 	 * @return
 	 */
 	public static SQL getDynSqlByName(String name, Map paramMap, List paramValueList) {
 		SQL tmpSql = getSQLClassByName(name);
 		String sql = tmpSql.getText();
 		sql = replaceSql(sql, paramMap, paramValueList);
 		SQL rs = new SQL(sql);
 		rs.setParams(paramValueList);
		return rs;
	}
 
	/**
	 * 替换sqlmap中以:paramName形式存在的参数
	 * @param orginSql
	 * @param paramMap
	 * @param paramValueList 必须不为null 否者会抛出空指针异常
	 * @return
	 */
	public static String replaceSql(String orginSql, Map paramMap, List paramValueList) {
		String paramName = null;
		while ((paramName = getNextParamName(orginSql, paramMap)) != null) {
			Object value = paramMap.get(paramName);
			if (value instanceof Collection) {
				orginSql = replaceCollectionParams(orginSql, (Collection) value, paramName, paramValueList);
			} else if (value instanceof Object[]) {
				List list = ListUtils.getListFromArray((Object[])value);
				orginSql = replaceCollectionParams(orginSql, list, paramName, paramValueList);
			} else {
				orginSql = orginSql.replaceFirst(":" + paramName, " ? ");
				paramValueList.add(paramMap.get(paramName));
			}
		}
		return orginSql;
	}
	
	/**
	 * 获取下一个需要替换的参数
	 * @Kevin
	 * @param sql
	 * @param paramMap
	 * @return
	 */
	public static String getNextParamName(String sql, Map paramMap) {
		int index = Integer.MAX_VALUE;
		String nextParamName = null;
		Iterator it = paramMap.keySet().iterator();
		while (it.hasNext()) {
			String paramName = (String) it.next();
			String token = ":" + paramName;
			int paramFirstIndex = sql.indexOf(token);
			if(paramFirstIndex != -1 && index >= paramFirstIndex) {
				index = paramFirstIndex;
				nextParamName = paramName;
			}
		}
		return nextParamName;
	}
	
	/**
	 * @param sql
	 * @param collectionParam replaceSql方法中paramMap内的value 为空抛出异常
	 * @param paramName
	 * @param paramValueList
	 * @return
	 */
	public static String replaceCollectionParams(String sql, Collection collectionParam, String paramName, List paramValueList) {
		if(collectionParam == null || collectionParam.size() == 0) {
			throw Exceptions.code("SQLERROR.NullCollection");
		}
		Iterator it = collectionParam.iterator();
		String paramStr = "";
		while (it.hasNext()) {
			Object param = (Object) it.next();
			paramValueList.add(param);
			paramStr+=" ?, ";
		}
		paramStr = paramStr.substring(0, paramStr.length() -2);
		sql = sql.replaceFirst(":"+paramName, paramStr);
		return sql;
	}
  /*public static void main(String [] args)
  {
	 // SQL.begin().sql("select * from cm_task")
	  String testS="SQL.begin().sql(\"select task_type_id as taskTypeId,task_type_name as taskTypeName from ct_task_type\").sql(\" where task_type_id <>?\", taskTypeId).end()";
	 SQL s=SQLMapService.getSQLFromString(testS);
	 System.out.println(testS);
  }*/
}
