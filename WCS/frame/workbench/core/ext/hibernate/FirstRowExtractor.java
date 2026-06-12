package workbench.core.ext.hibernate;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

import workbench.exceptions.Debug;

public class FirstRowExtractor implements ResultSetExtractor{
	RowMapper rowMapper;
	
	public FirstRowExtractor(RowMapper rowMapper){
		Debug.check(rowMapper);
		this.rowMapper = rowMapper;
	}
	
	public FirstRowExtractor(){
		this(new ColumnMapRowMapper());
	}
	
	public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
		if(!rs.next())
			return null;
		return rowMapper.mapRow(rs,1);
	}
	
}
