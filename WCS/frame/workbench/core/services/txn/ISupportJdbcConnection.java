package workbench.core.services.txn;

import java.sql.Connection;

public interface ISupportJdbcConnection {
	public Connection getJdbcConnection();
}
