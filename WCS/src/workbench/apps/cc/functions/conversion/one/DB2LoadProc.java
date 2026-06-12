package workbench.apps.cc.functions.conversion.one;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

public class DB2LoadProc implements ConversionConstants {

	private int pos_01_version_number = 1;
	private int pos_02_cursor_statement = 2;
	private int pos_03_load_command = 3;
	private int pos_04_sqlcode = 4;
	private int pos_05_sqlmessage = 5;
	private int pos_06_rows_read = 6;
	private int pos_07_rows_skipped = 7;
	private int pos_08_rows_loaded = 8;
	private int pos_09_rows_rejected = 9;
	private int pos_10_rows_deleted = 10;
	private int pos_11_rows_committed = 11;
	private int pos_12_rows_part_read = 12;
	private int pos_13_rows_part_rejected = 13;
	private int pos_14_rows_part_partitioned = 14;
	private int pos_15_mpp_load_summary = 15;

	private String cursorSQL;
	private String loadSQL;
	private CallableStatement csd;

	public DB2LoadProc(String cursorSQL, String loadSQL) {
		this.cursorSQL = cursorSQL;
		this.loadSQL = loadSQL;
	}

	public void execute(Connection connection, int versionNumber) throws SQLException {

		csd = connection.prepareCall("{CALL SYSPROC.DB2LOAD(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}");
		
		csd.registerOutParameter(pos_01_version_number, Types.INTEGER);
		csd.registerOutParameter(pos_02_cursor_statement, Types.VARCHAR);
		csd.registerOutParameter(pos_03_load_command, Types.VARCHAR);
		csd.registerOutParameter(pos_04_sqlcode, Types.INTEGER);
		csd.registerOutParameter(pos_05_sqlmessage, Types.VARCHAR);
		csd.registerOutParameter(pos_06_rows_read, Types.BIGINT);
		csd.registerOutParameter(pos_07_rows_skipped, Types.BIGINT);
		csd.registerOutParameter(pos_08_rows_loaded, Types.BIGINT);
		csd.registerOutParameter(pos_09_rows_rejected, Types.BIGINT);
		csd.registerOutParameter(pos_10_rows_deleted, Types.BIGINT);
		csd.registerOutParameter(pos_11_rows_committed, Types.BIGINT);
		csd.registerOutParameter(pos_12_rows_part_read, Types.BIGINT);
		csd.registerOutParameter(pos_13_rows_part_rejected, Types.BIGINT);
		csd.registerOutParameter(pos_14_rows_part_partitioned, Types.BIGINT);
		csd.registerOutParameter(pos_15_mpp_load_summary, Types.VARCHAR);

		csd.setInt(pos_01_version_number, versionNumber);
		csd.setString(pos_02_cursor_statement, cursorSQL);
		csd.setString(pos_03_load_command, loadSQL);
		csd.setString(pos_05_sqlmessage, "");
		csd.setString(pos_15_mpp_load_summary, "");

		csd.execute();

	}

	public Map<String, Object> getResultMap() throws SQLException {

		HashMap<String, Object> result = new HashMap<String, Object>();
		
		result.put(LRC_RS_ROWS_READ, csd.getObject(pos_06_rows_read));
		result.put(LRC_RS_ROWS_SKIPPED, csd.getObject(pos_07_rows_skipped));
		result.put(LRC_RS_ROWS_LOADED, csd.getObject(pos_08_rows_loaded));
		result.put(LRC_RS_ROWS_REJECTED, csd.getObject(pos_09_rows_rejected));
		result.put(LRC_RS_ROWS_DELETED, csd.getObject(pos_10_rows_deleted));
		result.put(LRC_RS_ROWS_COMMITTED, csd.getObject(pos_11_rows_committed));
		result.put(LRC_RS_SQLCODE, csd.getObject(pos_04_sqlcode));
		result.put(LRC_RS_SQLMESSAGE, csd.getObject(pos_05_sqlmessage));
		result.put(LRC_RS_ROWS_PART_READ, csd.getObject(pos_12_rows_part_read));
		result.put(LRC_RS_ROWS_PART_REJECTED, csd.getObject(pos_13_rows_part_rejected));
		result.put(LRC_RS_ROWS_PART_PARTITIONED, csd.getObject(pos_14_rows_part_partitioned));
		result.put(LRC_RS_MPP_LOAD_SUMMARY, csd.getObject(pos_15_mpp_load_summary));

		return result;

	}

}
