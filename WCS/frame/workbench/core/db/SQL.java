package workbench.core.db;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.springframework.util.StringUtils;

import workbench.exceptions.Debug;

/**
 *  SQL sqlPositionsOfTaskType = 
 *  SQL.begin().sql(" select xx from type t where t.id=?",xx)
 *             .sql(" and t.name = ? ", xx)
 *      .end(); 
 *  
 *  SQL.begin().sql("select xx from ")
 *             .sql("where position_id in").subquery(sqlPositionOfTaskType)
 *             .end();
 *           
 *  @author Canonical <canonical.cqh@gmail.com>
 */
public class SQL implements Serializable{
	private static final long serialVersionUID = 3799229263962062430L;
	
	String text;
	List params;
	int resultSetType = ResultSet.TYPE_FORWARD_ONLY;
	int resultSetConcurrency = ResultSet.CONCUR_READ_ONLY;
	
	Map namedParams;
	
	public SQL(String text, List params){
		Debug.check(text);
		this.text = text;
		this.params = params;
	}
	
	public SQL(String text){
		this(text,null);
	}
	
	public SQL(SQL sql){
		this(sql.getText(),sql.getParams());
	}
	
	public boolean isEmpty(){
		return text == null || text.length() <= 0;
	}
	
	public String getText(){
		return text;
	}
	
	public void setText(String text){
		this.text = text;
	}
	
	public List getParams(){
		return params;
	}
	
	public void setParams(List params){
		this.params = params;
	}
	
	public Map getNamedParams(){
		return namedParams;
	}
	
	public void setNamedParams(Map namedParams){
		this.namedParams = namedParams;
	}
	
	public SQL addNamedParams(Map params){
		if(this.namedParams == null)
			this.namedParams = new HashMap();
		this.namedParams.putAll(params);
		return this;
	}	
	public void setParam(int index,Object value){
		if(params!=null){
			params.set(index,value);
		}
	}
	public void setParam(String paramName,Object value){
		if(namedParams!=null){
			namedParams.put(paramName,value);
		}
	}
	public SQL addParam(String name, Object value){
		if(this.namedParams == null)
			this.namedParams = new HashMap();
		this.namedParams.put(name,value);
		return this;
	}
	
	public Object[] getParamsArray(){
		if(params == null)
			return new Object[0];
		return params.toArray();
	}
	
	public static SqlBuilder begin(){
		return new SqlBuilder();
	}
	
	public SqlBuilder extend(){
		return new SqlBuilder(text,params);
	}
	
	public SQL extend(SQL other){
		if(other == null || other.isEmpty())
			return this;
		return extend().sql(other).end();
	}
	
	public SQL copy(){
		return new SQL(getText(),getParams());
	}
	
	public int getResultSetType(){
		return resultSetType;
	}
	
	public void setResultSetType(int resultSetType){
		this.resultSetType = resultSetType;
	}
	
	public int getResultSetConcurrency(){
		return resultSetConcurrency;
	}
	
	public void setResultSetConcurrency(int resultSetConcurrency){
		this.resultSetConcurrency = resultSetConcurrency;
	}
	
	public PreparedStatement toStatement(Connection conn) throws SQLException{
		PreparedStatement stm = conn.prepareStatement(getText(),getResultSetType(),getResultSetConcurrency());
		if(params != null){
			int i,n=params.size();
			for(i=0;i<n;i++){
				Object o = params.get(i);
				if(o == null)
					o = "";
				if(o.getClass() == java.util.Date.class)
					o = new Timestamp(((java.util.Date)o).getTime());
				stm.setObject(i+1,o);
			}
		}
		return stm;
	}
	
	public int execute(Connection conn)throws SQLException{
		PreparedStatement stm = toStatement(conn);
		try{
			stm.execute();
			return stm.getUpdateCount();
		}finally{
			stm.close();
		}
	}
	
	
	public SQL dump(){
		String s = text;
		Iterator it = params.iterator();
		while (it.hasNext()){
			String sParam = it.next().toString();
			s = s.substring(0, s.indexOf("?")) + sParam +
					  s.substring(s.indexOf("?")+1, s.length());
		}
		s = StringUtils.replace(s," from ","\r\n from ");
		s = StringUtils.replace(s," where ","\r\n where ");
		s = StringUtils.replace(s," order ","\r\n order ");
		s = StringUtils.replace(s," group ","\r\n group ");
		System.out.println(s);
		
		//s = StringUtils.re
		return this;
	}
	
	public String toString() {
		String s = text;
		Iterator it = params.iterator();
		while (it.hasNext()){
			String sParam = it.next().toString();
			s = s.substring(0, s.indexOf("?")) + sParam +
					  s.substring(s.indexOf("?")+1, s.length());
		}
		s = StringUtils.replace(s," from ","\r\n from ");
		s = StringUtils.replace(s," where ","\r\n where ");
		s = StringUtils.replace(s," order ","\r\n order ");
		s = StringUtils.replace(s," group ","\r\n group ");
		return s;
	}
	
	
	public static SQL getCount_HQL(SQL sql)
	{
		//String from ="";
		
		String sqltext=" "+sql.getText();
		
		sqltext=sqltext.toLowerCase();
		String result="";
		sqltext=sqltext.replaceAll("\r\n","  ");
		sqltext=sqltext.replaceAll("\n"," ");
		//sqltext=sqltext.replaceAll("  "," ");
		int in_s=sqltext.indexOf(" select ");
		int fr_s=sqltext.indexOf(" from ");
		
		if(in_s==-1&&fr_s==-1)
			return null;
		else if(in_s==-1&&fr_s==1)
		{
			result="select count(*) "+sql.getText();
		}
		else if(in_s==0&&fr_s!=-1)
		{
			result="select count(*) "+sql.getText().substring(fr_s);
		}
		else 
		  return null;
		return new SQL(result,sql.getParams());
	}
	public static SQL getCount_SQL(SQL sql)
	{
		//String from ="";
		
		
		
		String sqltext=sql.getText();
		if(sqltext.indexOf("order by ")!=-1){
			sqltext=sqltext.substring(0,sqltext.indexOf("order by "));
		}
		
		String result="";
		sqltext=sqltext.replaceAll("\r\n","  ");
		sqltext=sqltext.replaceAll("\n"," ");
		sqltext=" "+StringUtils.trimLeadingWhitespace(sqltext);
		//sqltext=sqltext.replaceAll("  "," ");
		int in_s=sqltext.indexOf(" select ");
		if(in_s == -1)
			in_s=sqltext.indexOf(" SELECT ");
		int fr_s=sqltext.indexOf(" from ");
		if(fr_s == -1)
			fr_s=sqltext.indexOf(" FROM ");
		
		if(in_s==-1&&fr_s==-1)
			return null;
		else if(in_s==-1&&fr_s==1)
		{
			result="select count(1) "+sql.getText();
		}
		else if(in_s==0&&fr_s!=-1)
		{
			result="select count(1) "+sqltext.substring(fr_s);
		}
		else 
		  return null;
		return new SQL(result,sql.getParams());
	}
	public static String getFromClause_SQL(SQL sql)
	{
		//String from ="";
		String sqltext=" "+sql.getText();
		sqltext=sqltext.toLowerCase();
		int in_s=sqltext.indexOf(" select ");
		int fr_s=sqltext.indexOf(" from ");
		if(in_s==-1&&fr_s==-1)
			return null;
		else if(in_s==-1&&fr_s==0)
		    return "select count('1') "+sql.getText();
		else if(in_s==0&&fr_s!=-1)
		   return "select count('1') "+sql.getText().substring(fr_s-1);
		else 
		  return null;
	}
	public static String getFromClauseInSQL(SQL sql,boolean ishql)
	{
		//String from ="";
		String sqltext=" "+sql.getText();
		if(!ishql)
		  sqltext=sqltext.toLowerCase();
		int in_s=sqltext.indexOf(" select ");
		int fr_s=sqltext.indexOf(" from ");
		if(in_s==-1&&fr_s==-1)
			return null;
		else if(in_s==-1&&fr_s==0)
		    return sql.getText();
		else if(in_s==0&&fr_s!=-1)
		   return sql.getText().substring(fr_s-1);
		else 
		  return null;
	}
	public static Map getTableAlias(String sqltext)
	{
        String sql=sqltext;
		if(sql==null)
			return null;
		Map tableAlias=new HashMap();
       
		sql=sql.replaceAll("\n"," ").trim();
        sql=sql.replaceAll("  "," ");
        sql=sql.toLowerCase();
		int fromIndex=sql.indexOf(" from ");
		if(fromIndex==-1)
			{
			   return null;
			}
		sql=sql.substring(fromIndex+1);
		
		//System.out.println(sql);
		fromIndex=0;
		String tableName="";
		String alias="";
		int curIndex=0;
		int whereIndex=sql.indexOf(" where ",fromIndex);
		if(whereIndex==-1)
			{
			  whereIndex=sql.indexOf(" order by ");
			  if(whereIndex==-1)
				  whereIndex=sql.indexOf(" group by ");
			}
//		if(whereIndex==-1)
//			whereIndex=sql.length()-1;
		if(whereIndex==-1&&sql.endsWith(" "))
			whereIndex=sql.length()-1;
		else if(whereIndex==-1)
			whereIndex=sql.length();
		//System.out.println("whereIndex"+sql.substring(whereIndex));
		sql=sql.substring(fromIndex,whereIndex).trim();
        StringUtils.trimLeadingWhitespace(sql); 
        StringUtils.trimTrailingWhitespace(sql);
		for(int i=fromIndex;i<sql.length();i++)
			{
			   if(sql.charAt(i)=='\"')
			   {
				   int j=sql.indexOf('\"',i);
				   tableName=sql.substring(i+1,j);
				   int douIndex=sql.indexOf(',',j);
				   alias=sql.substring(j+1,douIndex);
				   alias=alias.trim();
				   StringUtils.trimLeadingWhitespace(alias);  
				   i=douIndex+1;
				   curIndex=i;
				   tableAlias.put(tableName,alias);
			   }
			   else if(sql.charAt(i)==' ')
			   {
				    tableName=sql.substring(curIndex,i);
				    curIndex=i+1;
			   }
			   else if(sql.charAt(i)==',')
			   {
				   alias=sql.substring(curIndex,i);
				   curIndex=i+1;
				   tableAlias.put(tableName,alias);
			   }
			   else if(i==(sql.length()-1))
			   {
				   alias=sql.substring(curIndex);
				   tableAlias.put(tableName,alias);   
			   }
			}
		
		return tableAlias;
	}
	public static Map getTableAliasHql(String sqltext)
	{
        String sql=sqltext;
		if(sql==null)
			return null;
		Map tableAlias=new HashMap();
       
		sql=sql.replaceAll("\n"," ").trim();
        sql=sql.replaceAll("  "," ");
       // sql=sql.toLowerCase();
		int fromIndex=sql.indexOf(" from ");
		
		if(fromIndex==-1)
			{
			  fromIndex=sql.indexOf("from ");
			  sql=sql.substring(fromIndex);
			  if(fromIndex==-1)
			    return null;
			}
		else
			sql=sql.substring(fromIndex+1);
		
		//System.out.println(sql);
		fromIndex=0;
		String tableName="";
		String alias="";
		int curIndex=0;
		int whereIndex=sql.indexOf(" where ",fromIndex);
		if(whereIndex==-1)
			{
			  whereIndex=sql.indexOf(" order by ");
			  if(whereIndex==-1)
				  whereIndex=sql.indexOf(" group by ");
			}
		if(whereIndex==-1&&sql.endsWith(" "))
			whereIndex=sql.length()-1;
		else if(whereIndex==-1)
			whereIndex=sql.length();
		//System.out.println("whereIndex"+sql.substring(whereIndex));
		sql=sql.substring(fromIndex,whereIndex).trim();
        StringUtils.trimLeadingWhitespace(sql); 
        StringUtils.trimTrailingWhitespace(sql);
		for(int i=fromIndex;i<sql.length();i++)
			{
			   if(sql.charAt(i)=='\"')
			   {
				   int j=sql.indexOf('\"',i);
				   tableName=sql.substring(i+1,j);
				   int douIndex=sql.indexOf(',',j);
				   alias=sql.substring(j+1,douIndex);
				   alias=alias.trim();
				   StringUtils.trimLeadingWhitespace(alias);  
				   i=douIndex+1;
				   curIndex=i;
				   tableAlias.put(tableName,alias);
			   }
			   else if(sql.charAt(i)==' ')
			   {
				    tableName=sql.substring(curIndex,i);
				    curIndex=i+1;
			   }
			   else if(sql.charAt(i)==',')
			   {
				   alias=sql.substring(curIndex,i);
				   curIndex=i+1;
				   tableAlias.put(tableName,alias);
			   }
			   else if(i==(sql.length()-1))
			   {
				   alias=sql.substring(curIndex);
				   tableAlias.put(tableName,alias);   
			   }
			}
		
		return tableAlias;
	}
	public static String SQLToString(SQL sql)
	{
		if(sql==null)
			return null;
		//String sqlStr=null;
		String text=sql.getText();
		List paras=sql.getParams();
		int count=-1;
		String value="";
		//boolean  addtion=true;
		if(paras==null)
			return text;
		for(int i=0;i<paras.size();i++)
		{
			 Object tmp=paras.get(i);
			 boolean strOrnot=tmp instanceof String;
			 value=tmp.toString();
			//String tmp=(String)paras.get(i);
			count=text.indexOf('?');
			if(count!=-1)
			{
				if(strOrnot)
					value="'"+value+"'";
				  text=text.substring(0,count)+value+text.substring(count+1);
			}
		}
		return text;
	}
	public static void main(String[]args)
	{
		 
		    String sql="select t.ApsCase.nameCh from Task t,Task2 t2 where tt order by t2";
		   //   List list= HibernateTemplateEx.getInstance().find(sql);
		     // for(int i=0;i<list.size();i++)
		      //{
		    	//  System.out.println(list.get(i));
		      //}
		      //BeanLoader.getBean("entityDao");
		       // SQLMapService.;
		       Map map=SQL.getTableAliasHql(sql);
		      System.out.println("map:"+map.toString());
		       sql="select t.ApsCase.nameCh from Task t,Task2 t2";
		       map=SQL.getTableAlias(sql);
		      System.out.println("map:"+map.toString());
	}
	public static  String getSqlStrWithColumnList(List columnList,String className,String whereList){
    	
		Iterator it=columnList.iterator();
		String result="";
		while(it.hasNext()){
			String columnStr=(String)it.next();
			result=result+",o."+columnStr;
		}
		if(result.startsWith(",")){
			result=result.substring(1);
		}
	   String sqlstr="select "+result+" from "+className+" o ";
	   if(whereList!=null)
		   sqlstr=sqlstr+" where "+whereList;
	  return sqlstr;
	}
}
