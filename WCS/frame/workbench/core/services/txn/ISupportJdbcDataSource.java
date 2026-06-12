package workbench.core.services.txn;

import javax.sql.DataSource;

public interface ISupportJdbcDataSource {
	public DataSource getJdbcDataSource();
}