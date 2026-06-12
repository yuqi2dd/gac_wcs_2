package workbench.core.ext.hibernate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

public class PageExtractor implements ResultSetExtractor{
	int startPos;
	int maxCount;
	RowMapper mapper;
	
	public PageExtractor(int startPos, int maxCount, RowMapper mapper){
		this.startPos = startPos;
		this.maxCount = maxCount;
		this.mapper = mapper;
	}
	
	public PageExtractor(int startPos, int maxCount){
		this(startPos, maxCount, new ColumnMapRowMapper());
	}
	
	public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
		if(!rs.absolute(startPos))
			return null;
		List result = new ArrayList();
		int i = 0;
		do{
			Object o = mapper.mapRow(rs,startPos+i);
			result.add(o);
			i ++;
		}while(rs.next() && (i < maxCount));
		return result;
	}

}
