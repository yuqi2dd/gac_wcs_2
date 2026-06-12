package workbench.apps.cc.functions.bulk;

import java.io.File;
import java.sql.Timestamp;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import ognl.Ognl;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.exceptions.global.exceptions.OperationExecutionException;
import workbench.utils.DateUtils;

public class BulkOperationProcess implements ServiceOperationProcess {
    Log logger = LogFactory.getLog(getClass());

    private BulkOperationSource source;
    private BulkOperationLogger bulkOperationLogger;
    private String reportMessage;
    private boolean continueOnException;
    private List ruleDefinitions;
    private List rules;
    
    private String renameFileName;

    private long batchStartTime;
    private long successCount;
    private long errorCount;
    
    public BulkOperationProcess() {
        super();
        continueOnException = true;
    }
    
    public BulkOperationSource getSource() {
        return source;
    }

    public void setContinueOnException(boolean continueOnException) {
        this.continueOnException = continueOnException;
    }

    public void setRuleDefinitions(List ruleDefinitions) {
        this.ruleDefinitions = ruleDefinitions;
    }

    public void setSource(BulkOperationSource source) {
        this.source = source;
    }

    public void setBulkOperationLogger(BulkOperationLogger bulkOperationLogger) {
        this.bulkOperationLogger = bulkOperationLogger;
    }

    public void setReportMessage(String reportMessage) {
        this.reportMessage = reportMessage;
    }
    
    public void execute(Map context) throws OperationExecutionException {
        getSource().setBulkOperationProcess(this);
        getSource().startIteration(context);
    }

    public void onSourceStart(Map context) throws OperationExecutionException
    {
        try
        {
            logger.debug("BulkOperationProcess.onSourceStart() Started");
            
            batchStartTime = System.currentTimeMillis();
            successCount = 0;
            errorCount = 0;
            
            rules = new LinkedList();
            for (int i=0; i < ruleDefinitions.size(); i++)
            {
                Map ruleConfigurations = (Map) ruleDefinitions.get(i);
                Map ruleLogic = new Hashtable();
//                String ognlExpression;                
                
                //Preparing Condition Expressions
                if (ruleConfigurations.containsKey("actionList"))
                {
                    String conditionExpression = (String) ruleConfigurations.get("condition");
                    Object condition = Ognl.parseExpression(conditionExpression);
                    ruleLogic.put("condition",condition);  
                    
                    String serialNumberExpression = (String) ruleConfigurations.get("serialNumber");
                    Object serialNumber = Ognl.parseExpression(serialNumberExpression);
                    ruleLogic.put("serialNumber",serialNumber);  
                    
                    String acctEntityIdExpression = (String) ruleConfigurations.get("acctEntityId");
                    Object acctEntityId = Ognl.parseExpression(acctEntityIdExpression);
                    ruleLogic.put("acctEntityId",acctEntityId);  
                }
                
                //Execute the list of ognl expressions at the start of a bulk operation
                if (ruleConfigurations.containsKey("startActions"))
                {
                    List startActions = (List) ruleConfigurations.get("startActions");
                    for (int j=0; j < startActions.size(); j++)
                    {
                        try
                        {
                            Ognl.getValue((String) startActions.get(j), context);
                        }
                        // Ignore any OGNL parsing exceptions
                        catch (Exception exception){}
                    }
                }
                
                //Prepare the list of ognl expressions for execution at the end of a bulk operation
                if (ruleConfigurations.containsKey("endActions"))
                {
                    List endActions = (List) ruleConfigurations.get("endActions");
                    ruleLogic.put("endActions", endActions);
                }
                
                if (ruleConfigurations.containsKey("actionList"))
                {
                    List actionList = (List) ruleConfigurations.get("actionList");
                    for (int j=0; j < actionList.size(); j++)
                    {
                        if (actionList.get(j) instanceof BulkOperationListener)
                        {
                            BulkOperationListener listener = (BulkOperationListener) actionList.get(j);
                            listener.onSourceStart(context);
                        }
                    }
                    ruleLogic.put("actionList", actionList);
                }

                rules.add(ruleLogic);
            }
            logger.debug("BulkOperationProcess.onSourceStart() Ended (Elapsed:" + getElapsedTime() + ")");
        }
        catch (Exception exception)
        {
            throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    
    public void onSourceRecord(Map context, Object recordBean, Object raw, int recordNumber) throws OperationExecutionException
    {
        try
        {
            logger.debug("BulkOperationProcess.onSourceRecord() Started");
            boolean noTrueStatement = true;
            Iterator iterator = rules.iterator();
            while (iterator.hasNext() && noTrueStatement)
            {
                Map ruleLogic = (Map) iterator.next();
                Object condition = ruleLogic.get("condition");
                Object acctEntityId = ruleLogic.get("acctEntityId");//add by renjh 2007-04-19 get accont entity id
                Object serialNumber = ruleLogic.get("serialNumber");//add by renjh 2007-03-13 For generating the serialNumber
                if (((Boolean) Ognl.getValue(condition, context, recordBean)).booleanValue())
                {
                    noTrueStatement = false;
                    List actionList = (List) ruleLogic.get("actionList");
                    for (int i=0; i < actionList.size(); i++)
                    {
                        if (actionList.get(i) instanceof BulkOperationListener)
                        {
                            BulkOperationListener listener = (BulkOperationListener) actionList.get(i);
                            listener.onSourceRecord(context, recordBean, raw, recordNumber,acctEntityId,serialNumber);
                        }
                    }
                }
            }
            successCount++;
            logger.debug("BulkOperationProcess.onSourceRecord() Ended (Elapsed:" + getElapsedTime() + ")");
        }
        catch(Exception exception)
        {
            errorCount++;
            logRedo(raw, exception);
            
            if (!continueOnException)
                throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    
    public void onSourceEnd(Map context)
    {
        try
        {
            logger.debug("BulkOperationProcess.onSourceEnd() Started");
            for (int i=0; i < ruleDefinitions.size(); i++)
            {
                Map ruleConfigurations = (Map) ruleDefinitions.get(i);
                
                List actionList = (List) ruleConfigurations.get("actionList");
                for (int j=0; j < actionList.size(); j++)
                {
                    if (actionList.get(j) instanceof BulkOperationListener)
                    {
                        BulkOperationListener listener = (BulkOperationListener) actionList.get(j);
                        listener.onSourceEnd(context);
                    }
                }
                
                //Execute the list of ognl expressions at the start of a bulk operation
                if (ruleConfigurations.containsKey("endActions"))
                {
                    List endActions = (List) ruleConfigurations.get("endActions");
                    for (int j=0; j < endActions.size(); j++)
                    {
                        try
                        {
                            Ognl.getValue((String) endActions.get(j), context);
                        }
                        // Ignore any OGNL parsing exceptions
                        catch (Exception exception){}
                    }
                }
            }
            generateReport();
            if(renameFileName==null||"true".equals(renameFileName))
            	renameProcessedFile();
            logger.debug("BulkOperationProcess.onSourceEnd() Ended (Elapsed:" + getElapsedTime() + ")");
        }
        catch (Exception exception)
        {
        	exception.printStackTrace();
            onSourceError(context, exception);
        }
    }
    
    public void onSourceError(Map context, Exception exception)
    {
        logException(exception);
        generateReport();
    }
    
    private void generateReport()
    {
        if (reportMessage != null)
        {
            reportMessage = reportMessage.replaceAll("%time%", getElapsedTime() + "");
            reportMessage = reportMessage.replaceAll("%success%", successCount + "");
            reportMessage = reportMessage.replaceAll("%error%", errorCount + "");
            reportMessage = reportMessage.replaceAll("%total%", (successCount+errorCount) + "");
            logInfo(reportMessage);
        }        
    }
    
    private long getElapsedTime()
    {

        return (System.currentTimeMillis() - batchStartTime)/1000;
    }
    
    private void logInfo(String message)
    {
        if (bulkOperationLogger == null)
            logger.info(message);
        else
            bulkOperationLogger.logInfo(message);
    }

    private void logRedo(Object raw, Exception exception)
    {
        if (bulkOperationLogger == null)
            logger.warn(raw);
        else
            bulkOperationLogger.logRedo(raw, exception);
        logger.error(exception.getMessage(), exception);
    }
    
    private void logException(Exception exception)
    {
        logger.error(exception.getMessage(), exception);
        if (bulkOperationLogger != null)
            bulkOperationLogger.logException(exception);
    }
    
    private void renameProcessedFile(){
    	File file = new File(this.getSource().getSourceFileName());
    	logger.debug("the processed file name:"+file.getName());
    	if(file.exists()){
    		//Timestamp timestamp = new Timestamp(System.currentTimeMillis());
    		Timestamp timestamp = DateUtils.getSysTimestamp();
    		String newFileName= file.getParent()+File.separator+formatTimestamp(timestamp)+file.getName();
    		logger.debug("the file will be renamed:" +newFileName);
    		System.out.println(" the rename result is: "+file.renameTo(new File(newFileName)));
    		logger.debug("filename is now:"+file.getName());
    	}
    }
    private String formatTimestamp(Timestamp timestamp){
		String timeStr = timestamp.toString();
		timeStr=timeStr.replace(' ','_').replaceAll(":","");
		return timeStr.substring(0,timeStr.indexOf("."));
	}

	public String getRenameFileName() {
		return renameFileName;
	}

	public void setRenameFileName(String renameFileName) {
		this.renameFileName = renameFileName;
	}

}
