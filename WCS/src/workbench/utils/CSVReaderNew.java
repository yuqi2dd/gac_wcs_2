package workbench.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import com.Ostermiller.util.CSVParse;
import com.Ostermiller.util.CSVParser;

/**
 * @author kevinwong
 *CSV读取工具
 */
public class CSVReaderNew {
	private int currentLineNum;
	private String[] currLine;
	private String[] header;
	private CSVParse csvParser;
	public CSVReaderNew(InputStream is) {
		csvParser = new CSVParser(is);
		currentLineNum = csvParser.getLastLineNumber();
	}
	public CSVReaderNew(InputStream is,boolean withHeader) throws IOException{
		csvParser = new CSVParser(is);
		if(withHeader)
			header = csvParser.getLine();
		currentLineNum = csvParser.getLastLineNumber();
	}
	
	public String[] readLine() throws IOException {
		currLine = csvParser.getLine();
		setCurrentLineNum(csvParser.getLastLineNumber());
		return currLine;
	}
		
	public String[] getCurrLine() {
		return currLine;
	}

	public void setCurrLine(String[] currLine) {
		this.currLine = currLine;
	}

	public int getCurrentLineNum() {
		return currentLineNum;
	}

	public void setCurrentLineNum(int lineNum) {
		this.currentLineNum = lineNum;
	}
	
	public void close() throws IOException {
		csvParser.close();
	}
	
	
	public String[] getHeader() {
		return header;
	}
	public void setHeader(String[] header) {
		this.header = header;
	}
	/**
	 *使用示例 
	 * @param args
	 * @throws IOException 
	 */
	public static void main(String[] args) throws IOException {
		CSVReaderNew cr = null;
		try{
			cr = new CSVReaderNew(new FileInputStream(new File("C:\\Users\\kevinwong\\Desktop\\广州地区案例.csv")));
			while(cr.readLine()!= null) {
				printLine(cr.getCurrLine());
			}
		}catch(Exception ex){
			//FIXME
			//throw ex;
		}finally{
			if(cr != null){
				try{
					cr.close();
				}catch(IOException iex){
					iex.printStackTrace();
				}
			}
		}
		// with header
		CSVReaderNew cr2 = null;
		try{
			cr2 = new CSVReaderNew(new FileInputStream(new File("C:\\Users\\kevinwong\\Desktop\\广州地区案例.csv")),true);
			while(cr2.readLine()!= null) {
				printLine(cr2.getHeader());
				printLine(cr2.getCurrLine());
			}
		}catch(Exception ex){
			//FIXME
			//throw ex;
		}finally{
			if(cr2 != null){
				try{
					cr2.close();
				}catch(IOException iex){
					iex.printStackTrace();
				}
			}
		}
	}
	
	public static void printLine(String[] line) {
		for(int i =0; i< line.length; i++) {
			System.out.print(line[i] + "    |");
		}
		System.out.println();
	}
}
