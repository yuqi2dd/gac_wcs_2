package workbench.apps.cc.functions.channel.batch;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.WebConstants;
import workbench.utils.CSVWriter;

public class RejectLtrMarker implements WebConstants{

	String fileName = "";
	private  CSVWriter writer = null;
	
	
	public RejectLtrMarker (String fileName)
	{
		this.fileName = fileName;
	}
	
	/*
	 * 对客户资料设置退信标志和退信原因
	 * @bean 对应退信文件中的一条记录
	 */

	public void writeln(Map record)
	{		
		if( writer== null)
		{
		   PrintWriter pw = getPrintWriter();		  
		   writer  = new CSVWriter(pw,false, ',', System.getProperty("line.separator") );
		}
		String[] line = new String[]{record.get("cardNo").toString(),
		    		                     record.get("acctNo").toString(),
		    		                     record.get("custNo").toString(),
		    		                     record.get("custId").toString(),
		    		                     record.get("rejectType").toString()};
		   writer.writeln(line);
   
     }
	
	private PrintWriter getPrintWriter()
	{
		PrintWriter pw;
		try {
			pw = new PrintWriter( new FileWriter(fileName));
			return pw;
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
	
/*	private String getFilePath(String fileName)
	{
		return WorkbenchConfig.getWorkbenchPath(REJECT_LETTER_IMPORT) + fileName;
	}*/
	
	public void close()
	{
		if(writer!=null)
		writer.close();
	}
	
}
