 package workbench.functions.content.services;


import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.util.Calendar;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.exceptions.global.exceptions.OperationExecutionException;
import workbench.utils.DateUtils;

public class LetterService  {
	protected Log logger = LogFactory.getLog(LetterService.class);
    private File printDirectory;
    private HTMLPrintService htmlPrintService;
    private int schedulePrintingHour;
    
    public LetterService() {
        super();
    }
    public static LetterService getInstance(){
    	if(BeanLoader.containsBean(LetterService.class))
    		return (LetterService)BeanLoader.getBean(LetterService.class);
    		return new LetterService();
    }
    public void setPrintPath(String printPath)
    {
        printDirectory = new File(printPath);
        if (!printDirectory.exists())
        {
            //printDirectory.mkdirs();
        }
    }
    
    public HTMLPrintService getHtmlPrintService() {
        return htmlPrintService;
    }

    public void setHtmlPrintService(HTMLPrintService htmlPrintService) {
        this.htmlPrintService = htmlPrintService;
    }

    public int getSchedulePrintingHour() {
        return schedulePrintingHour;
    }

    public void setSchedulePrintingHour(int schedulePrintingHour) {
        this.schedulePrintingHour = schedulePrintingHour;
    }
    /**
     * @param content only content,then the address and zipcode should be included,what's the content format, 
     * how address and zipcode will be printed,TODO
     *  
     * @throws OperationExecutionException
     */
    public void send(String content) 
    {
    	if(content==null||"".equals(content)){
    		logger.error("Letter content is empty");
    		return;
    	}
    	
        try
        {
            //String filename = formatTimestamp(new Timestamp(System.currentTimeMillis()));
        	String filename = formatTimestamp(DateUtils.getSysTimestamp());
            File file = new File(printDirectory, filename + ".html");
            logger.info("--=== Auto Collection Letter ===--" + file.getAbsolutePath());
            PrintWriter fileWriter = new PrintWriter(new FileWriter(file));
            fileWriter.print(content);
            fileWriter.flush();
            fileWriter.close();
            
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(DateUtils.getSysDate());
            
            int hour = calendar.get(Calendar.HOUR);
            if (hour > schedulePrintingHour)
                calendar.add(Calendar.DATE, 1);
            calendar.set(Calendar.HOUR, schedulePrintingHour);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            logger.info("Letter '" + filename + "' Printing Scheduled for:" + calendar.getTime().toString());           
             if (HTMLPrintService.isInit()){
           	 htmlPrintService.printHTMLFileWithSchedule(file.getAbsolutePath(), calendar.getTime());
//           htmlPrintService.printHTMLFile(file.getAbsolutePath());
//           file.delete();	 
             }
        }
        catch (Exception exception)
        {
            throw Exceptions.code(exception.getMessage());
        	//throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    
    private String formatTimestamp(Timestamp timestamp){
		String timeStr = timestamp.toString();
		timeStr=timeStr.replace(' ','_').replaceAll(":","");
		return timeStr.substring(0,timeStr.indexOf("."));
	}
}
