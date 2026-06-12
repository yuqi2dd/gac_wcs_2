package workbench.functions.workingday.services;

import java.sql.Timestamp;

import workbench.core.db.SQL;

public class WorkingDaySqls {
	static SQL notWorkingUserFromSpecial(Timestamp startTime, Timestamp endTime){
		SQL sql = SQL.begin().sql("SELECT distinct USER_ID FROM CM_WORKINGDAY_USER ")
		 .sql("WHERE FLAG=?", "N")
		 .sql(" AND STARTTIME<=? ", startTime)
		 .sql(" AND ENDTIME>=? ", endTime)
		 .end();		
		return sql;
	}
	
	static SQL notWorkingUserFromOrg(Timestamp startTime, Timestamp endTime){
		SQL sql = SQL.begin().sql("SELECT u.USER_ID FROM CM_WORKINGDAY d , SM_USERINFO u ")
		          .sql("where u.ORG_ID = d.ORG_ID ")
		 .sql("AND d.FLAG=?", "N")
		 .sql(" AND d.STARTTIME<=?", startTime)
		 .sql(" AND d.ENDTIME>=? ", endTime)
		 .end();		
		return sql;
	}
	
	static SQL allNotWorkingUser(Timestamp startTime, Timestamp endTime){
		return SQL.begin()
					//.sql("(")
					.sql(notWorkingUserFromSpecial(startTime,endTime))
		             .sql(" union ")
		             .sql(notWorkingUserFromOrg(startTime,endTime))
		              //    .sql(")")
		           .end();
	}
	
	static SQL allWorkingUser(Timestamp startTime, Timestamp endTime){
		SQL sql = SQL.begin().sql("SELECT distinct USER_ID FROM CM_WORKINGDAY_USER ")
		 					 .sql("WHERE FLAG=?", "Y")
		 					 .sql(" AND STARTTIME<=? ", startTime)
		 					 .sql(" AND ENDTIME>=? ", endTime)
		 					 .end().dump();		
		return sql;
	}
}
