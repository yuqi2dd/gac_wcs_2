package workbench.core.ext.hibernate;

import javax.sql.DataSource;

import workbench.core.db.SQL;

public class SpecialSqlPageViewer2 extends SqlPageViewer
{
	public SpecialSqlPageViewer2(DataSource ds, SQL dataSql)
	{
		super(ds,null,dataSql);
		String s = dataSql.getText().toLowerCase().replaceAll("select[^from]+from",
				"select count(distinct a1.case_id) from");
		super.countSql = new SQL(s);
	}
	
}
