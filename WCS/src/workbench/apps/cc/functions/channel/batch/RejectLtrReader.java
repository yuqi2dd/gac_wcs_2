package workbench.apps.cc.functions.channel.batch;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.Ostermiller.util.CSVParser;

public class RejectLtrReader {

	protected static Log logger = LogFactory.getLog(RejectLtrReader.class);
	public  CSVParser  parser = null;
	private String fileName="D:/workbench/rejectLtr_Import/RejectLtr.csv";
	private String charset ="US-ASCII";
	
	private char delimiter = ',';

	
	public RejectLtrReader(String charset, char delimiter, String fileName)
	{
		this.setCharset(charset);
		this.setDelimiter(delimiter);
		this.setFileName(fileName);
	}

	public RejectLtrReader(String fileName)
	{
		setFileName(fileName);
	}
	
	public RejectLtrReader()
	{}
	
	public Map readLine() throws Exception
	{
		//ÎÄ¼þ¶ÁÈ¡
		  try
			{
			    if(parser == null)
			    	parser = new CSVParser(new InputStreamReader(new FileInputStream(fileName), charset), delimiter);
				
			}catch(FileNotFoundException e){
				logger.warn("File not found "+fileName);
				
			} catch (Exception e)
			{
				e.printStackTrace();
				System.out.println((new File(".")).getAbsolutePath());
				
			}
			
			if(parser!=null){
		        String[] line = parser.getLine();
		        if(line!= null) {
		        	Map record = this.setMapping(line);
		        	return record;
		        }else
		        	parser.close();
			}
			return null;
	}
		
	

	public String getCharset() {
		return charset;
	}


	public void setCharset(String charset) {
		this.charset = charset;
	}


	public char getDelimiter() {
		return delimiter;
	}


	public void setDelimiter(char delimiter) {
		this.delimiter = delimiter;
	}


	public String getFileName() {
		return fileName;
	}


	public void setFileName(String fileName) {
			this.fileName = fileName;
	}


    private Map setMapping(String[] line)
    {
    	if (line==null)
    		return null;
    	Map  record = new HashMap();
    	record.put("cardNo",line[0]);
    	record.put("acctNo",line[1]);
    	record.put("custNo",line[2]);
    	record.put("custId",line[3]);
    	record.put("rejectType",line[4]);
    	return record;
    }
    
    public void close()
    {
    	try {
			parser.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    
    public static void toBeDel(String[] args)
    {
    	RejectLtrReader reader = new RejectLtrReader();
    	try {
			Map record = reader.readLine();
			System.out.println(record);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	
    }
	
}
