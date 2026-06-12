package workbench.apps.cc.functions.triad;

import java.io.IOException;
import java.io.InputStream;

import com.Ostermiller.util.ExcelCSVParser;

public class CSVReaderNew {

	private int currentLineNum;
	private String[] currLine;
	private String[] header;
	private ExcelCSVParser csvParser;

	public CSVReaderNew(InputStream is) {
		csvParser = new ExcelCSVParser(is);
		currentLineNum = csvParser.getLastLineNumber();
	}

	public CSVReaderNew(InputStream is, boolean withHeader) throws IOException {
		csvParser = new ExcelCSVParser(is);
		if (withHeader)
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

}