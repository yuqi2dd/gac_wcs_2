package workbench.core.ext.hibernate;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import net.atos.wcs.CommonUtils;

import org.springframework.beans.factory.BeanNameAware;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterDisposer;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.SqlProvider;
import org.springframework.jdbc.core.SqlTypeValue;
import org.springframework.jdbc.core.StatementCreatorUtils;
import org.springframework.jdbc.core.support.AbstractLobCreatingPreparedStatementCallback;
import org.springframework.jdbc.core.support.AbstractLobStreamingResultSetExtractor;
import org.springframework.jdbc.support.lob.DefaultLobHandler;
import org.springframework.jdbc.support.lob.LobCreator;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.util.FileCopyUtils;

import com.atos.batch.ApplicationInstance;

import workbench.core.db.SQL;
import workbench.core.services.BeanLoader;
import workbench.exceptions.Debug;

/**
 * extension of spring JdbcTemplate utiltity 
 * 
 * @author Canonical <canonical.cqh@gmail.com>
 *
 */
public class JdbcTemplateEx extends JdbcTemplate implements BeanNameAware{
	static final LobHandler DEFAULT_LOB_HANDLER = new DefaultLobHandler();
	String beanName;
	
	public JdbcTemplateEx(){}
	
	public JdbcTemplateEx(DataSource dataSource){
		super(dataSource);
	}

	public static JdbcTemplateEx getInstance() {
		if (CommonUtils.isWebApp()) {
			if (BeanLoader.containsBean(JdbcTemplateEx.class)) {
				return (JdbcTemplateEx) BeanLoader.getBean(JdbcTemplateEx.class);
			} else if (BeanLoader.containsBean(JdbcTemplate.class)) {
				return (JdbcTemplateEx) BeanLoader.getBean(JdbcTemplate.class);
			} else {
				return new JdbcTemplateEx((DataSource) BeanLoader.getBean(DataSource.class));
			}
		} else {
			ApplicationContext ctx = ApplicationInstance.getApplicationContextInstance();
			JdbcTemplateEx jdbcTemplate = (JdbcTemplateEx) ctx.getBean("jdbcTemplateEx");
			return jdbcTemplate;
		}
	}	
	
	public static JdbcTemplateEx getInstance4SecondDB() {
		if (CommonUtils.isWebApp()) {
			return (JdbcTemplateEx) BeanLoader.getBean("secondJdbcTemplate");
		}else {
			return (JdbcTemplateEx) ApplicationInstance.getApplicationContextInstance().getBean("secondJdbcTemplate");
		}
	}

	public static JdbcTemplateEx getInstanceWcsMd() {
		if (CommonUtils.isWebApp()) {
			return (JdbcTemplateEx) BeanLoader.getBean("wcsMdJdbcTemplate");
		}else {
			return (JdbcTemplateEx) ApplicationInstance.getApplicationContextInstance().getBean("wcsMdJdbcTemplate");
		}
	}

	public static JdbcTemplateEx getInstanceWcsMdBackup() {
		if (CommonUtils.isWebApp()) {
			return (JdbcTemplateEx) BeanLoader.getBean("wcsMdBackupJdbcTemplate");
		}else {
			return (JdbcTemplateEx) ApplicationInstance.getApplicationContextInstance().getBean("wcsMdBackupJdbcTemplate");
		}
	}
	
	public static DataSource getDataSourceSecondDB() {
		if (CommonUtils.isWebApp()) {
			return (DataSource) BeanLoader.getBean("backupDataSource");
		}else {
			return (DataSource) ApplicationInstance.getApplicationContextInstance().getBean("backupDataSource");
		}
	}
	
	private LobHandler lobHandler = DEFAULT_LOB_HANDLER;
	
	public void setLobHandler(LobHandler lobHandler){
		Debug.check(lobHandler);
		this.lobHandler = lobHandler;
	}
	
	public LobHandler getLobHandler(){
		return lobHandler;
	}
	
	public String getBeanName() {
		return beanName;
	}

	public void setBeanName(String beanName) {
		this.beanName = beanName;
	}

	public Object query(
			PreparedStatementCreator psc, final PreparedStatementSetter pss, final ResultSetExtractor rse)
			throws DataAccessException {
		return super.query(psc,pss,rse);
	}
	
	public void callProc(String procName, Object[] params){
		StringBuffer buf = new StringBuffer();
		buf.append("{call ").append(procName);
		if(params != null && params.length > 0){
			buf.append("(");
			int i,n=params.length;
			for(i=0;i<n;i++){
				buf.append("?");
				if(i != n-1)
					buf.append(",");
			}
			buf.append(")");
		}
		buf.append(" }");
		if(params != null){
			this.update(buf.toString(), params);
		}else{
			this.update(buf.toString());
		}
	}
	
	public int update(SQL sql){
		return this.update(sql.getText(),sql.getParamsArray());
	}
	
	public boolean exists(SQL sql){
		return findFirst(sql) != null;
	}
	
	public List find(SQL sql){
		return queryForList(sql.getText(),sql.getParamsArray());
	}
	
	public int findInt(SQL sql){
		return queryForInt(sql.getText(),sql.getParamsArray());
	}
	public long findLong(SQL sql){
		return queryForLong(sql.getText(),sql.getParamsArray());
		
	}
	public Map findFirst(SQL sql){
		return (Map)query(new MaxRowsPreparedStatementCreator(sql.getText(),1), new ArgPreparedStatementSetter(sql.getParamsArray()),new FirstRowExtractor());
	}
	
	public List findScalar(SQL sql){
		return query(sql.getText(),sql.getParamsArray(),FirstColumnRowMapper.SINGLETON);
	}
	
	public Object queryPart(SQL sql, ResultSetExtractor extractor){
		return query(new ScrollablePreparedStatementCreator(sql.getText()),
				new ArgPreparedStatementSetter(sql.getParamsArray()),extractor);
	}	
	
	public void outputBlob(SQL sql, final OutputStream os){
		query(sql.getText(), sql.getParamsArray(),
		new AbstractLobStreamingResultSetExtractor() {
			public void streamData(ResultSet rs) throws SQLException, IOException {
				InputStream is = lobHandler.getBlobAsBinaryStream(rs, 1);
				if (is != null) {
					FileCopyUtils.copy(is, os);
				}
			}
		});		
	}
	
	public byte[] getBlobBytes(SQL sql){
		return (byte[])query(sql.getText(),sql.getParamsArray(),
				new ResultSetExtractor() {
			public Object extractData(ResultSet rs) throws SQLException {
				if(!rs.next())
					return null;
				return lobHandler.getBlobAsBytes(rs, 1);
			}
		});
	}
	
	public String getClobString(SQL sql){
		return (String)query(sql.getText(),sql.getParamsArray(),
				new ResultSetExtractor() {
			public Object extractData(ResultSet rs) throws SQLException {
				if(!rs.next())
					return null;
				return getLobHandler().getClobAsString(rs, 1);
			}
		});
	}
	
	public void outputClob(SQL sql, final Writer out){
		query(sql.getText(), sql.getParamsArray(),
		new AbstractLobStreamingResultSetExtractor() {
			public void streamData(ResultSet rs) throws SQLException, IOException {
				Reader is = lobHandler.getClobAsCharacterStream(rs, 1);
				if (is != null) {
					FileCopyUtils.copy(is, out);
				}
			}
		});			
	}
	
	public int updateWithLob(final SQL sql){
		Number ret = 
		 (Number)execute(
				sql.getText(),
				new AbstractLobCreatingPreparedStatementCallback(this.lobHandler) {
					protected void setValues(PreparedStatement ps, LobCreator lobCreator) throws SQLException {
						setParameterValues(ps,sql.getParamsArray(),lobCreator);
					}
				}
		);
		return ret.intValue();
	}
	
	void setParameterValues(PreparedStatement ps, Object[] params, LobCreator lobCreator) throws SQLException{
		int i,n=params.length;
		for(i=0;i<n;i++){
			Object param = params[i];
			if(param instanceof ClobHolder){
				ClobHolder clob = (ClobHolder)param;
				lobCreator.setClobAsString(ps,i+1,clob.getString());
			}else if(param instanceof BlobHolder){
				BlobHolder blob = (BlobHolder)param;
				lobCreator.setBlobAsBytes(ps,i+1,blob.getBytes());
			}else{
				if(param == null)
					param = "";
				StatementCreatorUtils.setParameterValue(ps, i + 1, SqlTypeValue.TYPE_UNKNOWN, null, param);				
			}
		}
	}
	
//	============================ local class =============================================	
	protected static class ArgPreparedStatementSetter implements PreparedStatementSetter, ParameterDisposer {

		private final Object[] args;

		public ArgPreparedStatementSetter(Object[] args) {
			this.args = args;
		}

		public void setValues(PreparedStatement ps) throws SQLException {
			if (this.args != null) {
				for (int i = 0; i < this.args.length; i++) {
					StatementCreatorUtils.setParameterValue(ps, i + 1, SqlTypeValue.TYPE_UNKNOWN, null, this.args[i]);
				}
			}
			
		}

		public void cleanupParameters() {
			StatementCreatorUtils.cleanupParameters(this.args);
		}
	}	
	
	protected static class ScrollablePreparedStatementCreator
		implements PreparedStatementCreator, SqlProvider {
	
	private final String sql;
	
	public ScrollablePreparedStatementCreator(String sql) {
		this.sql = sql;
	}
	
	public PreparedStatement createPreparedStatement(Connection con) throws SQLException {
		return con.prepareStatement(this.sql,ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY);
	}
	
	public String getSql() {
		return sql;
	}
	}
	
	protected static class MaxRowsPreparedStatementCreator
		implements PreparedStatementCreator, SqlProvider {
	
	private final String sql;
	private int maxRows;
	
	public MaxRowsPreparedStatementCreator(String sql, int maxRows) {
		this.sql = sql;
		this.maxRows = maxRows;
	}
	
	public PreparedStatement createPreparedStatement(Connection con) throws SQLException {
		PreparedStatement stm = con.prepareStatement(this.sql);
		stm.setMaxRows(maxRows);
		return stm;
	}
	
	public String getSql() {
		return sql;
	}
	}	
}
