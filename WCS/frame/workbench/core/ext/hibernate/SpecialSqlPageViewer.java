package workbench.core.ext.hibernate;

import javax.sql.DataSource;

import workbench.core.db.SQL;

public class SpecialSqlPageViewer extends SqlPageViewer
{
	int count;
	public SpecialSqlPageViewer(DataSource ds, int count, SQL dataSql)
	{
		super(ds,null,dataSql);
		this.count = count;
	}
	
	public int getTotalCount()
	{
		return count;
	}
}