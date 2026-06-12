package workbench.core.ext.hibernate;

import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.hibernate.SessionFactory;
import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.RowMapper;

import workbench.core.db.SQL;
import workbench.core.model.view.IPageViewer;
import workbench.exceptions.Debug;

public class SqlPageViewer extends AbstractHibernateDao implements IPageViewer{
	private static final long serialVersionUID = -6662255022688165502L;
	
	SQL countSql;
	SQL dataSql;
	Map mapping;
	RowMapper rowMapper;
	
	public SqlPageViewer(SessionFactory sessionFactory, SQL countSql, SQL dataSql,Map mapping){
		setSessionFactory(sessionFactory);
		Debug.check(sessionFactory);
		Debug.check(countSql);
		Debug.check(dataSql);
		
		this.countSql = countSql;
		this.dataSql = dataSql;
		this.mapping = mapping;
	}
	
	public SqlPageViewer(SessionFactory sessionFactory, SQL countSql, SQL dataSql)
	{
		this(sessionFactory, countSql,dataSql,null);
	}
	
	public SqlPageViewer(DataSource dataSource, SQL countSql, SQL dataSql){
		Debug.check(dataSource);
		setDataSource(dataSource);
		this.countSql = countSql;
		this.dataSql = dataSql;
	}
	
	public void setRowMapper(RowMapper rowMapper){
		this.rowMapper = rowMapper;
	}

	public List getAll() {
		return getJdbcTemplate().find(dataSql);
	}

	public int getTotalCount() {
	 return getJdbcTemplate().findInt(countSql);
	}

	public List listPage(int startPos, int maxCount) {
		RowMapper mapper = this.rowMapper == null ? new ColumnMapRowMapper(): this.rowMapper;
		return (List)getJdbcTemplate().queryPart(dataSql,new PageExtractor(startPos,maxCount,mapper));
	}
	public List listPage(int startPos, int maxCount,boolean readOnly) {
		RowMapper mapper = this.rowMapper == null ? new ColumnMapRowMapper(): this.rowMapper;
		return (List)getJdbcTemplate().queryPart(dataSql,new PageExtractor(startPos,maxCount,mapper));
	}
	public Object getOne(int pos){
		List ret = listPage(pos,1);
		if(ret == null || ret.isEmpty())
			return null;
		return ret.get(0);
	}
	public JdbcTemplateEx getJdbcTemplate()
	{
		if(jdbcTemplate==null)
			setJdbcTemplate(JdbcTemplateEx.getInstance());
		return jdbcTemplate;
	}
}
