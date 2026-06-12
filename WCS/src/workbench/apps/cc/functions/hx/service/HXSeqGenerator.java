package workbench.apps.cc.functions.hx.service;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.hibernate.Session;

public class HXSeqGenerator {

	public synchronized static String getCaseId(Session session) throws SQLException{
		
		Statement stm = null;
		ResultSet rs = null;
		String str = null;
		Connection conn = session.connection();
		
		try {
			stm = conn.createStatement();
			rs = stm.executeQuery("values nextval for AGT_CASE_ID_SEQUENCE");
			rs.next();
			str = rs.getString(1);
		} finally {
			if(stm != null) stm.close();
			if(rs != null) rs.close();
		}

		while(true){
			if(str.length() >= 5) break;
			str = "0" + str;
		}

		return str;
	}

}
