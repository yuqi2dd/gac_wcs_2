package workbench.functions.quartz;

import java.lang.reflect.Method;
import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.logging.Log;
import org.quartz.impl.jdbcjobstore.oracle.OracleDelegate;

public class WebLogicOracleDelegate extends OracleDelegate
{

    public WebLogicOracleDelegate(Log logger, String tablePrefix, String instanceId)
    {
        super(logger, tablePrefix, instanceId);
    }

    public WebLogicOracleDelegate(Log logger, String tablePrefix, String instanceId, Boolean useProperties)
    {
        super(logger, tablePrefix, instanceId, useProperties);
    }

    protected Blob writeDataToBlob(ResultSet rs, int column, byte data[])
        throws SQLException
    {
        Blob blob = rs.getBlob(column);
        if(blob == null)
            throw new SQLException("Driver's Blob representation is null!");
        if(blob.getClass().getPackage().getName().startsWith("weblogic."))
        {
            try
            {
                Method m = blob.getClass().getMethod("putBytes", new Class[] {
                    Long.TYPE, byte[].class
                });
                m.invoke(blob, new Object[] {
                    new Long(1L), data
                });
            }
            catch(Exception e)
            {
                throw new SQLException("Unable to find putBytes(long,byte[]) method on blob: " + e);
            }
            return blob;
        } else
        {
            return super.writeDataToBlob(rs, column, data);
        }
    }
}

