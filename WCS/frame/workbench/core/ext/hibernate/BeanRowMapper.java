package workbench.core.ext.hibernate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;

import workbench.core.java.util.GenericBean;
import workbench.exceptions.Debug;

public class BeanRowMapper implements RowMapper{
	List names;
	GenericBean bean;
	
	public BeanRowMapper(List names,Class clazz) {
		Debug.check(names);
		Debug.check(clazz);
		this.names = names;
		this.bean = new GenericBean(clazz);
	}

	public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
		int i,n=names.size();
		Object ret = bean.newInstance();
		bean.setWrappedInstance(ret);
		for(i=0;i<n;i++){
			Object o = rs.getObject(i+1);
			String name = (String)names.get(i);
			bean.setPropertyValue(name,o);
		}
		return bean.getWrappedInstance();
	}

}
