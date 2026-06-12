package workbench.core.ext.hibernate;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class FirstColumnRowMapper implements RowMapper{
	public static final FirstColumnRowMapper SINGLETON = new FirstColumnRowMapper();
	
	public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
		return rs.getObject(1);
	}

}
