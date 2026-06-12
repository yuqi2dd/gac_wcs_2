package workbench.apps.cc.functions.bulk;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.util.Map;

import workbench.core.java.util.WorkbenchConfig;

import com.Ostermiller.util.CSVParser;

/**
 * Passe the content of the cvs by line.
 * 
 */
public class CSVBeanSource extends AbstractIterationSource {
    
    private String fileName;
    private String charset;
    private String projectPath;
    /**
     * 
     */
    private char delimiter;
    private Map keyMapping;
    
    public CSVBeanSource() {
        super();
        charset = "US-ASCII";
        delimiter = ',';
        projectPath=WorkbenchConfig.getWorkbenchPath("import");
    }
    
    public void setFileName(String fileName)
    {	
        this.fileName = projectPath+fileName;
    }
    
    public void setCharset(String charset) {
        this.charset = charset;
    }

    public void setDelimiter(char delimiter) {
        this.delimiter = delimiter;
    }

    public void setKeyMapping(Map keyMapping) {
        this.keyMapping = keyMapping;
    }

    protected void iteration(Map context) throws Exception {
        CSVParser parser = null;
        try
		{
			parser = new CSVParser(new InputStreamReader(new FileInputStream(
					fileName), charset), delimiter);
		}catch(FileNotFoundException e){
			logger.warn("File not found "+fileName);
		} catch (Exception e)
		{
			// TODO: handle exception
			e.printStackTrace();
			System.out.println((new File(".")).getAbsolutePath());
		}
        
        if(parser!=null){
        	String[] line;
        	while ((line = parser.getLine()) != null) {
        		CSVRowBean bean = new CSVRowBean();
        		bean.setKeyMapping(keyMapping);
        		bean.setValues(line);
        		bulkOperationProcess.onSourceRecord(context, bean, line, parser.getLastLineNumber());
        	}
        	parser.close();
        }
    }

	public String getSourceFileName() {
		return this.fileName;
	}
}
