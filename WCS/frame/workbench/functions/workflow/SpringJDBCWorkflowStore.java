package workbench.functions.workflow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.jdbc.datasource.DataSourceUtils;

import workbench.core.services.BeanLoader;

import com.opensymphony.workflow.StoreException;
import com.opensymphony.workflow.spi.SimpleStep;
import com.opensymphony.workflow.spi.SimpleWorkflowEntry;
import com.opensymphony.workflow.spi.Step;
import com.opensymphony.workflow.spi.WorkflowEntry;
import com.opensymphony.workflow.spi.jdbc.JDBCWorkflowStore;

public class SpringJDBCWorkflowStore extends JDBCWorkflowStore{
	private static Log logger = LogFactory.getLog(SpringJDBCWorkflowStore.class);
	boolean recordPrevStep = false;
	
    protected Connection getConnection() throws SQLException {
        closeConnWhenDone = true;
        
        if(ds == null){
        	ds = (DataSource)BeanLoader.getBean(DataSource.class);
        }

        return DataSourceUtils.getConnection(ds);
    }
    
    protected void cleanup(Connection connection, Statement statement, ResultSet result) {
        if (result != null) {
            try {
                result.close();
            } catch (SQLException ex) {
                logger.error("Error closing resultset", ex);
            }
        }

        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException ex) {
                logger.error("Error closing statement", ex);
            }
        }

        if ((connection != null) && closeConnWhenDone) {
            DataSourceUtils.releaseConnection(connection,ds);
        }
    }    
    
    static long _id = -1;
    
    protected long getNextStepSequence(Connection c) throws SQLException {
//        if (logger.isDebugEnabled()) {
//            logger.debug("Executing SQL statement: " + stepSequence);
//        }
//        if(false){
//        	long ret = _id --;
//        	if(ret == -16){
//        		long debug = 1;
//        		debug ++;
//        	}
//        	return ret;
//        }
//
//        PreparedStatement stmt = null;
//        ResultSet rset = null;
//
//        try {
//            stmt = c.prepareStatement(stepSequence);
//            rset = stmt.executeQuery();
//            rset.next();
//
//            long id = rset.getLong(1);
//
//            return id;
//        } finally {
//            cleanup(null, stmt, rset);
//        }
    	return StepIDGenerator.generate();
    }    
    

    protected long getNextEntrySequence(Connection c) throws SQLException {

    	return WFIDGenerator.generate();
    }
    
    
    
    
    public void moveToHistory(Step step) throws StoreException {
    	if(step.getId() == -16){
    		long debug = 1;
    		debug ++;
    	}
    	
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = getConnection();

            String sql = "INSERT INTO " + historyTable + " (" + stepId + "," + stepEntryId + ", " + stepStepId + ", " + stepActionId + ", " + stepOwner + ", " + stepStartDate + ", " + stepFinishDate + ", " + stepStatus + ", " + stepCaller + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            if (logger.isDebugEnabled()) {
                logger.debug("Executing SQL statement: " + sql);
            }

            if(recordPrevStep){
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, step.getId());
            stmt.setLong(2, step.getEntryId());
            stmt.setInt(3, step.getStepId());
            stmt.setInt(4, step.getActionId());
            stmt.setString(5, step.getOwner());
            stmt.setTimestamp(6, new Timestamp(step.getStartDate().getTime()));

            if (step.getFinishDate() != null) {
                stmt.setTimestamp(7, new Timestamp(step.getFinishDate().getTime()));
            } else {
                stmt.setNull(7, Types.TIMESTAMP);
            }

            stmt.setString(8, step.getStatus());
            stmt.setString(9, step.getCaller());
            stmt.executeUpdate();

            long[] previousIds = step.getPreviousStepIds();

            if ((previousIds != null) && (previousIds.length > 0)) {
                sql = "INSERT INTO " + historyPrevTable + " (" + stepId + ", " + stepPreviousId + ") VALUES (?, ?)";
                logger.debug("Executing SQL statement: " + sql);
                cleanup(null, stmt, null);
                stmt = conn.prepareStatement(sql);

                for (int i = 0; i < previousIds.length; i++) {
                    long previousId = previousIds[i];
                    stmt.setLong(1, step.getId());
                    stmt.setLong(2, previousId);
                    stmt.executeUpdate();
                }
            }
            }

            //modified by Ivan
//            sql = "DELETE FROM " + currentPrevTable + " WHERE " + stepId + " = ?";
//
//            if (logger.isDebugEnabled()) {
//                logger.debug("Executing SQL statement: " + sql);
//            }
//
//            cleanup(null, stmt, null);
//            stmt = conn.prepareStatement(sql);
//            stmt.setLong(1, step.getId());
//            stmt.executeUpdate();
            
            sql = "DELETE FROM " + currentTable + " WHERE " + stepId + " = ?";

            if (logger.isDebugEnabled()) {
                logger.debug("Executing SQL statement: " + sql);
            }

            cleanup(null, stmt, null);
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, step.getId());
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            throw new StoreException("Unable to move current step to history step for #" + step.getEntryId()+",step.id"+step.getId()+",step.stepId="+step.getStepId(), e);
        } finally {
            cleanup(conn, stmt, null);
        }
    }
    
    protected void addPreviousSteps(Connection conn, long id, long[] previousIds) throws SQLException {
    	if(!recordPrevStep)
    		return;
        if ((previousIds != null) && (previousIds.length > 0)) {
            if (!((previousIds.length == 1) && (previousIds[0] == 0))) {
                String sql = "INSERT INTO " + currentPrevTable + " (" + stepId + ", " + stepPreviousId + ") VALUES (?, ?)";
                logger.debug("Executing SQL statement: " + sql);

                PreparedStatement stmt = conn.prepareStatement(sql);

                for (int i = 0; i < previousIds.length; i++) {
                    long previousId = previousIds[i];
                    stmt.setLong(1, id);
                    stmt.setLong(2, previousId);
                    stmt.executeUpdate();
                }

                cleanup(null, stmt, null);
            }
        }
    }   
    public WorkflowEntry createEntry(String workflowName) throws StoreException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = getConnection();
            
            String sql = "INSERT INTO OS_WFENTRY(ID,NAME,STATE) VALUES (?,?,?)";

            if (logger.isDebugEnabled()) {
                logger.debug("Executing SQL statement: " + sql);
            }

            stmt = conn.prepareStatement(sql);

            long id = getNextEntrySequence(conn);
            stmt.setLong(1, id);
            stmt.setString(2, workflowName);
            stmt.setInt(3, WorkflowEntry.CREATED);
            stmt.executeUpdate();
            cleanup(null, stmt, null);
            return new SimpleWorkflowEntry(id, workflowName, WorkflowEntry.CREATED);
        } catch (SQLException e) {
            throw new StoreException("Error creating new workflow instance", e);
        } finally {
            cleanup(conn, stmt, null);
        }
    }

    public List findCurrentSteps(long entryId) throws StoreException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rset = null;
//        PreparedStatement stmt2 = null;

        try {
            conn = getConnection();

            String sql = "SELECT " + stepId + ", " + stepStepId + ", " + stepActionId + ", " + stepOwner + ", " + stepStartDate + ", " + stepDueDate + ", " + stepFinishDate + ", " + stepStatus + ", " + stepCaller + " FROM " + currentTable + " WHERE " + stepEntryId + " = ?";
//            String sql2 = "SELECT " + stepPreviousId + " FROM " + currentPrevTable + " WHERE " + stepId + " = ?";

            if (logger.isDebugEnabled()) {
            	logger.debug("Executing SQL statement: " + sql);
            }

            stmt = conn.prepareStatement(sql);

//            if (logger.isDebugEnabled()) {
//            	logger.debug("Executing SQL statement: " + sql2);
//            }

//            stmt2 = conn.prepareStatement(sql2);
            stmt.setLong(1, entryId);

            rset = stmt.executeQuery();

            ArrayList currentSteps = new ArrayList();

            while (rset.next()) {
                long id = rset.getLong(1);
                int stepId = rset.getInt(2);
                int actionId = rset.getInt(3);
                String owner = rset.getString(4);
                Date startDate = rset.getTimestamp(5);
                Date dueDate = rset.getTimestamp(6);
                Date finishDate = rset.getTimestamp(7);
                String status = rset.getString(8);
                String caller = rset.getString(9);

                ArrayList prevIdsList = new ArrayList();
//                stmt2.setLong(1, id);
//
//                ResultSet rs = stmt2.executeQuery();
//
//                while (rs.next()) {
//                    long prevId = rs.getLong(1);
//                    prevIdsList.add(new Long(prevId));
//                }

                long[] prevIds = new long[prevIdsList.size()];
                int i = 0;

                for (Iterator iterator = prevIdsList.iterator();
                        iterator.hasNext();) {
                    Long aLong = (Long) iterator.next();
                    prevIds[i] = aLong.longValue();
                    i++;
                }

                SimpleStep step = new SimpleStep(id, entryId, stepId, actionId, owner, startDate, dueDate, finishDate, status, prevIds, caller);
                currentSteps.add(step);
            }

            return currentSteps;
        } catch (SQLException e) {
            throw new StoreException("Unable to locate current steps for workflow instance #" + entryId, e);
        } finally {
//            cleanup(null, stmt2, null);
            cleanup(conn, stmt, rset);
        }
    }
}
