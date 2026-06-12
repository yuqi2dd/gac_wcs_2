package workbench.app.cc.entities.generated;

import java.sql.Timestamp;

public class CallingStatQueryLog {
	private Integer id;
	private String dbUserId;
	private Timestamp queryTime;
	private String querySQL;
	private String queryResult;
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getDbUserId() {
		return dbUserId;
	}
	public void setDbUserId(String dbUserId) {
		this.dbUserId = dbUserId;
	}
	public Timestamp getQueryTime() {
		return queryTime;
	}
	public void setQueryTime(Timestamp queryTime) {
		this.queryTime = queryTime;
	}
	public String getQuerySQL() {
		return querySQL;
	}
	public void setQuerySQL(String querySQL) {
		this.querySQL = querySQL;
	}
	public String getQueryResult() {
		return queryResult;
	}
	public void setQueryResult(String queryResult) {
		this.queryResult = queryResult;
	}
	

}
