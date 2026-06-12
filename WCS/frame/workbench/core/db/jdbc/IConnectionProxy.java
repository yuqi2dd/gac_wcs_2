package workbench.core.db.jdbc;

import java.sql.Connection;

public interface IConnectionProxy {
	public Connection getTargetConnection();
}
