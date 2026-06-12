package workbench.core.ext.hibernate;

import java.util.List;

import org.hibernate.ScrollableResults;
import org.hibernate.Session;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import workbench.exceptions.global.exceptions.Exceptions;

public class HibernateScrollRowSet {
	List headers;
	ScrollableResults results;
	final BeanWrapper bean = new BeanWrapperImpl();
	Session session;
	
	public List getHeaders(){
		return headers;
	}
	
	public Object getRow(){
		Object[] row = results.get();
		if(row == null)
			return null;
		return row[0];
	}
	
	BeanWrapper getBean(){
		Object row = getRow();
		if(row == null)
			throw Exceptions.code("ds.CAN_err_null_row");
		bean.setWrappedInstance(row);
		return bean;
	}
	
	public Object getField(String name){
		return getBean().getPropertyValue(name);
	}
	
	public void setField(String name, Object value){
		getBean().setPropertyValue(name,value);
	}
	
	public Object getField(int i){
		// getObject starts from 1
		String name = (String)headers.get(i-1);
		return getField(name);
	}
	
	public void setField(int i, Object value){
		String name = (String)headers.get(i-1);
		setField(name,value);
	}
	
	public boolean next(){
		return results.next();
	}
	
	public void insertRow(){
		throw Exceptions.notAllowed();
	}
	
	public void deleteRow(){
		if(session == null)
			throw Exceptions.notAllowed();
		session.delete(getRow());
	}
	
	public void updateRow(){
		if(session != null)
			session.update(getRow());
	}
	
	public void close(){
		results.close();
	}
	
	public boolean last(){
		return results.last();
	}
	
}
