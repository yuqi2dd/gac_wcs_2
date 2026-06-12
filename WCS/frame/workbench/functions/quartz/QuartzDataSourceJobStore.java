package workbench.functions.quartz;

import java.sql.Connection;
import java.sql.SQLException;

import org.quartz.JobPersistenceException;
import org.quartz.utils.DBConnectionManager;
import org.springframework.scheduling.quartz.LocalDataSourceJobStore;

/**
 * hacking of Spring and Quartz code
 * 
 * useDBLocks arg is set to true rudely in JobStoreCMT
 * 
 * @author Canonical
 */
public class QuartzDataSourceJobStore extends LocalDataSourceJobStore{
	boolean useDBLocks;
	boolean useDBLocksEx = true;
	
	public void setUseDBLocksEx(boolean useDBLocksEx){
		this.useDBLocksEx = useDBLocksEx;
	}

	public boolean getUseDBLocks(){
		if(!useDBLocksEx)
			return false;
		return super.getUseDBLocks();
	}
	
	protected Connection getNonManagedTXConnection()
	    throws JobPersistenceException {
		try {
		    Connection conn = DBConnectionManager.getInstance().getConnection(
		            getNonManagedTXDataSource());
		
		    if (conn == null) { 
		    	throw new SQLException(
		            "Could not get connection from DataSource '"
		                    + getNonManagedTXDataSource() + "'"); 
		    }
		
			try{
				if (!isDontSetNonManagedTXConnectionAutoCommitFalse())
		            conn.setAutoCommit(false);
		
				conn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
			}catch(Exception e){
				e.printStackTrace();
			}
		    return conn;
		} catch (SQLException sqle) {
		    throw new JobPersistenceException(
		            "Failed to obtain DB connection from data source '"
		                    + getNonManagedTXDataSource() + "': "
		                    + sqle.toString(), sqle);
		} catch (Exception e) {
		    throw new JobPersistenceException(
		            "Failed to obtain DB connection from data source '"
		                    + getNonManagedTXDataSource() + "': "
		                    + e.toString(), e,
		            JobPersistenceException.ERR_PERSISTENCE_CRITICAL_FAILURE);
		}
	}	
}
