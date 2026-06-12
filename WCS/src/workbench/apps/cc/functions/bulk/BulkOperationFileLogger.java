package workbench.apps.cc.functions.bulk;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.java.util.WorkbenchConfig;
import workbench.utils.DateUtils;

public class BulkOperationFileLogger implements BulkOperationLogger {
    Log logger = LogFactory.getLog(getClass());

    private String redoFileName;
    private String infoFileName;
    private String exceptionFileName;
    private String charset;
    private boolean includeErrorMessage;
    private String pattern;
    private String projectPath;
    
    private SimpleDateFormat format;
    
    public BulkOperationFileLogger() {
        super();
        charset = "US-ASCII";
        includeErrorMessage = false;
        pattern = "yyMMddHHmm";
//        pattern = "yyyyMMdd";
        format = new SimpleDateFormat();
        format.applyPattern(pattern);
        projectPath=WorkbenchConfig.getWorkbenchPath("log");
    }
    
    public void setIncludeErrorMessage(boolean includeErrorMessage) {
        this.includeErrorMessage = includeErrorMessage;
    }

    public void setExceptionFileName(String exceptionFileName) {
    	
        this.exceptionFileName = projectPath+exceptionFileName;
    }

    public void setInfoFileName(String infoFileName) {
    	
        this.infoFileName = projectPath+infoFileName;
    }

    public void setRedoFileName(String redoFileName) {
    	
        this.redoFileName = projectPath+redoFileName;
    }

    public void setCharset(String charset) {
        this.charset = charset;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
        format.applyPattern(pattern);
    }

    public void logRedo(Object raw, Exception logException) {
        try
        {
            if (includeErrorMessage)
                logMessage(formatObject(raw) + "," + logException.getMessage(), redoFileName);
            else
                logMessage(formatObject(raw), redoFileName);
        }
        catch (Exception exception)
        {
            logger.error(exception.getMessage(), exception);
        }
    }

    public void logException(Exception logException) {
        try
        {
            logMessage(logException.getMessage(), exceptionFileName);
        }
        catch (Exception exception)
        {
            logger.error(exception.getMessage(), exception);
        }        
    }

    public void logInfo(String message) {
        try
        {
            logMessage(message, infoFileName);
        }
        catch (Exception exception)
        {
            logger.error(exception.getMessage(), exception);
        }                
    }

    private String formatObject(Object raw)
    {
        if (raw instanceof String)
            return (String) raw;
        else if (raw instanceof String[])
        {
        	String result="";
    		for(int i =0;i<((String[])raw).length;i++){
    			result=result+((String[])raw)[i]+",";
    		}
    		if(result.length()>=2){
    			result=result.substring(0,result.length()-2);
    		}
//            String arrayString = Arrays.asList((String[]) raw).toString();
//            return arrayString.substring(1, arrayString.length() - 1);
    		return result;
        }
        else
            return raw.toString();
    }
    
    private void logMessage(String message, String logFileName)
    {
        try
        {
            if (logFileName != null)
            {
                String updatedLogFileName = logFileName.replaceAll("%date%",format.format(DateUtils.getSysDate()));
                File logFile = new File(updatedLogFileName);
                
                // create the log file if it does not exist
                if (!logFile.exists())
                {
                    logFile.getParentFile().mkdirs();
                }
                if(message!=null){
                	BufferedWriter logWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(logFile, true), charset));
                	logWriter.write(message);
                	logWriter.newLine();
                	logWriter.close();
                }
            }
        }
        catch (Exception exception)
        {
            logger.error(exception.getMessage(), exception);
        }        
    }
}
