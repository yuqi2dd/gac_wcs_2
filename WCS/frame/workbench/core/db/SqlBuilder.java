package workbench.core.db;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.log4j.Logger;

public class SqlBuilder {
	StringBuffer buf = new StringBuffer();
	List params = new ArrayList();
	private Logger logger = Logger.getLogger(getClass());
	public SqlBuilder(){
	}
	
	public SqlBuilder(String text, List params){
		if(text != null)
			buf.append(text);
		if(params != null)
			this.params.addAll(params);
	}
	
	public SqlBuilder sql(String text){
		buf.append(text);
		return this;
	}
	
	public SqlBuilder sql(String text, Object ...theParams){
		buf.append(text);
		for(Object param:theParams){
		   params.add(param);
		}
		return this;
	}
	
	public SqlBuilder sql(String text, Object param){
		buf.append(text);
		params.add(param);
		return this;
	}
	
	public SqlBuilder sql(String text, Object param1, Object param2){
		buf.append(text);
		params.add(param1);
		params.add(param2);
		return this;
	}

	public SqlBuilder sql(String text, Object param1, Object param2, Object param3){
		buf.append(text);
		params.add(param1);
		params.add(param2);
		params.add(param3);
		return this;
	}
	public SqlBuilder sql(String text, Object param1, Object param2, Object param3,Object param4){
		buf.append(text);
		params.add(param1);
		params.add(param2);
		params.add(param3);
		params.add(param4);
		return this;
	}
	public SqlBuilder sql(String text, Object param1, Object param2, Object param3,Object param4,Object param5){
		buf.append(text);
		params.add(param1);
		params.add(param2);
		params.add(param3);
		params.add(param4);
		params.add(param5);
		return this;
	}
	public SqlBuilder sql(String text, Object param1, Object param2, Object param3,Object param4,Object param5,Object param6){
		buf.append(text);
		params.add(param1);
		params.add(param2);
		params.add(param3);
		params.add(param4);
		params.add(param5);
		params.add(param6);
		return this;
	}
	public SqlBuilder sql(String text, Object param1, Object param2, Object param3,Object param4,Object param5,Object param6,Object param7){
		buf.append(text);
		params.add(param1);
		params.add(param2);
		params.add(param3);
		params.add(param4);
		params.add(param5);
		params.add(param6);
		params.add(param7);
		return this;
	}
	public SqlBuilder sql(String text, Object param1, Object param2, Object param3,Object param4,Object param5,Object param6,Object param7,Object param8){
		buf.append(text);
		params.add(param1);
		params.add(param2);
		params.add(param3);
		params.add(param4);
		params.add(param5);
		params.add(param6);
		params.add(param7);
		params.add(param8);
		return this;
	}
	
	public SqlBuilder sql(SQL sql){
		buf.append(sql.getText());
		List params = sql.getParams();
		if(params != null)
			this.params.addAll(params);
		return this;
	}
	
	public SqlBuilder subquery(SQL sql){
		buf.append(" (");
		sql(sql);
		buf.append(") ");
		return this;
	}
	
	/**
	 * Try to handle empty collection while using [in] sub query.
	 * @param ary
	 * @return
	 */
	public SqlBuilder in(Object[] ary){
		if(ary.length<=0) {
			ary=new Object[] {""};//TODO May cause type mismatch, such as integer.
			logger.warn("Empty Collection for building [in] query, substited with [\"\"]");
		}
		sql(" in (");
		int i,n=ary.length;
		for(i=0;i<n;i++){
			sql("?",ary[i]);
			if(i != n-1)
				sql(",");
		}
		sql(")");
		return this;
	}
	public SqlBuilder values(Object[] ary){
		sql(" values (");
		int i,n=ary.length;
		for(i=0;i<n;i++){
			sql("?",ary[i]);
			if(i != n-1)
				sql(",");
		}
		sql(")");
		return this;
	}
	public SqlBuilder values(Collection ary){
		return values(ary.toArray());
	}
	public SqlBuilder in(Collection ary){
		return in(ary.toArray());

//		sql(" in (");
//		int i,n=ary.size();
//		for(i=0;i<n;i++){
//			sql("?",ary.get(i));
//			if(i != n-1)
//				sql(",");
//		}
//		sql(")");
//		return this;
	}
	
	public SqlBuilder multiEqual(String field,Collection col) {
		Object[] ary = col.toArray();
		if(ary.length<=0) {
			ary=new Object[] {""};//TODO May cause type mismatch, such as integer.
			logger.warn("Empty Collection for building [multiEquals] query, substitued with [\"\"]");
		}
		sql(" ( ");
		int i,n=ary.length;
		for(i=0;i<n;i++){
			sql(field+"= ?",ary[i]);
			if(i != n-1)
				sql(" or ");
		}
		sql(" )");
		return this;
	}
	
	public SQL end(){
		return new SQL(buf.toString(),params);
	}
}