package workbench.apps.cc.functions.outerscore;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang.builder.ToStringStyle;
import org.apache.log4j.Logger;
import org.springframework.util.Assert;

import workbench.exceptions.global.exceptions.CommonException;
import workbench.exceptions.global.exceptions.Exceptions;

public class OutScoreLoader {
	
	private Logger logger = Logger.getLogger(this.getClass());
	
	private File directory=null;
	
	private DataSaver saver=null;
	
	private final static int BATCH_SIZE=1000;// not used.
	
	private Counter parseCounter=null;
	
	private Counter saveCounter = null;
	
	private Counter matchCounter = null;
	
	private static final int RECORD_LENGTH=54+1;// 54 characters + 1 line separator.
	
	private static final String TMP_FILE_SUFFIX=".tmp";
	
	private static final String AUTO_FILE_PREFIX="0";
	
	private static final String MANUAL_FILE_PREFIX="1";
	
	private int[] RECORD_LENGTH_DEFINITION=new int[] {4,20,39,43,51,53};//revise FS TS documents.
	
	private static final String LINE_SEPARATOR="\r\n";//not used, just make sure the same as IOUtils in windows system.

	private static final int MAX_FILE_NUM = 9;
	
	public void init() throws IOException {
		if(!directory.exists())
			directory.mkdirs();
//		if(!directory.isDirectory()) {
//			throw Exceptions.code("FILE_EXCEPTION_EXPECTED_DIRECTORY_BUT_FILE").param(directory);
//		}
//		MultiThreadBatchSqlUpdateSaver outSaver= new MultiThreadBatchSqlUpdateSaver();
		OutScoreBatchInsertSqlupdateSaver outSaver = new OutScoreBatchInsertSqlupdateSaver();
		outSaver.init();
		saver=outSaver;
		saveCounter= new Counter();
		matchCounter= new Counter();
		outSaver.setSaveCounter(saveCounter);
		outSaver.setMatchCounter(matchCounter);
		parseCounter= new Counter();
	}
	
	public void close() throws Exception {
		saver.close();
	}
	
	/**
	 * @param input File
	 * @return actualLines in File;
	 * @throws IOException, Exceptions.code:INVALID_FILE_LENGTH_WITH_REMAIN_BYTES;UNEXPECTED_FILE_RECORD_LINES
	 */
	int validateFile(File file) throws IOException {
		InputStream input = new FileInputStream(file);
		BufferedReader reader = new BufferedReader(new InputStreamReader(input));
		String firstLine=null;
		long fileLength=0;
		try {
			fileLength= file.length();
			firstLine = reader.readLine();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}finally {
			if(reader!=null)
				reader.close();
		}
		long firstLineLength = firstLine.length()+1; //include  "\r\n"  1 character.
		int recordLines = Integer.parseInt(firstLine.trim());
		int actualLines = (int)((fileLength-firstLineLength+1)/RECORD_LENGTH); //no line separater the last line.
		int remain=(int)((fileLength-firstLineLength+1)%RECORD_LENGTH);
		if(remain!=0)
			throw Exceptions.code("INVALID_FILE_LENGTH_WITH_REMAIN_BYTES").param(input).param("remains bytes:"+"["+remain+"]");
		if(actualLines!=recordLines)
			throw Exceptions.code("UNEXPECTED_FILE_RECORD_LINES").param(input).param("actualLines:"+"["+actualLines+"]").param("recordLines:["+recordLines+"]");
		return actualLines;
	}
	
	List parse(File file) throws IOException {
		InputStream input = new FileInputStream(file);
		BufferedReader reader = new BufferedReader(new InputStreamReader(input));
		Map resultMap = new HashMap();
		try {
			String line=reader.readLine();
			int lineCount = Integer.parseInt(line.trim());
			for (int i = 0; i < lineCount; i++) {
				try {
					parseCounter.setSuccess(parseCounter.getSuccess()+1);
					line = reader.readLine();
					RecordBean bean=null;
					bean = parseLine(line);
					validateBean(bean);
					String key = generateKey(bean.getBankNbr(), bean.getCustNbr());
					bean.setKey(key);
					resultMap.put(key, bean);
				} catch (Exception e) {
					parseCounter.setError(parseCounter.getError()+1);
					parseCounter.setSuccess(parseCounter.getSuccess()-1);
					logger.error("Parsing line:["+line+"]", e);
					continue;
				}
			}
		} catch (Exception e) {
			throw Exceptions.code("err_parsing_file").param(file).cause(e);
		}finally {
			reader.close();
		}
		List resultList= new ArrayList();
		for (Iterator iter = resultMap.values().iterator(); iter.hasNext();) {
			RecordBean bean = (RecordBean) iter.next();
			resultList.add(bean);
		}
		return resultList;
	}
	
	void validateBean(RecordBean bean) {
		Assert.isTrue(bean.getBankNbr().trim().length()==4,"The BankNbr is required to be 4 length ");
		Assert.isTrue(isLetterOrDigitAll(bean.getBankNbr().trim()),"The BankNbr is required to be Letter or Digital");
		Assert.isTrue(isLetterOrDigitAll(bean.getCustNbr().trim()),"The CustNbr is required to be Letter or Digital");
		Assert.isTrue(isLetterOrDigitAll(bean.getAction().trim()),"The Action is required to be Letter or Digital");
		Assert.notNull(bean.getScore(),"The Score is required to be Not Null");
	}

	boolean isLetterOrDigitAll(String text) {
		Assert.hasText(text);
		char[] charArray= text.toCharArray();
		for (int i = 0; i < charArray.length; i++) {
			char aChar = charArray[i];
			if(!Character.isLetterOrDigit(aChar)) 
				return false;
		}
		return true;
	}

	String generateKey(String bankNbr, String custNbr) {
		Assert.isTrue(bankNbr.length()==4);
		Assert.notNull(custNbr);
		return bankNbr+"|"+custNbr;
	}
	
	RecordBean parseLine(String line) {
		if(line ==null)
			return null;
		RecordBean bean = new RecordBean();
		bean.setBankNbr(line.substring(0, RECORD_LENGTH_DEFINITION[0]).trim());
		bean.setCustNbr(line.substring(RECORD_LENGTH_DEFINITION[0], RECORD_LENGTH_DEFINITION[1]).trim());
		bean.setCrdAcctNbr(line.substring(RECORD_LENGTH_DEFINITION[1], RECORD_LENGTH_DEFINITION[2]).trim());
		bean.setScore(Integer.valueOf(line.substring(RECORD_LENGTH_DEFINITION[2], RECORD_LENGTH_DEFINITION[3]).trim()));
		bean.setAction(line.substring(RECORD_LENGTH_DEFINITION[3], RECORD_LENGTH_DEFINITION[4]).trim());
		bean.setBeginMonthDate(line.substring(RECORD_LENGTH_DEFINITION[4], RECORD_LENGTH_DEFINITION[5]).trim());
		return bean;
	}
	
	/**
	 * Load the interface data files. 
	 * List the files to be processed.
	 * init the basic customer info from database.
	 * load each file with total  files num and each file size limitation.
	 * @throws IOException
	 */
	public void load() throws IOException {
		File[] fileArray= listFiles();
		if(fileArray==null)
			return;
		Map customerInfo = saver.getCustomerInfo();
		for (int i = 0; i < fileArray.length&&i<MAX_FILE_NUM; i++) {
//			init();
			File file = fileArray[i];
			if(file.length()>100*1024*1024l) {
				logger.error("File Over Size:"+(file.length()/(1024*1024))+"M");
				continue;
			}
			logger.info("Processing file:"+file);
			
//			InputStream input = new FileInputStream(file);
			try {
				int actualLines = validateFile(file);
				parseCounter.setTotal(parseCounter.getTotal()+actualLines);
				List resultList = parse(file);
				save(resultList,customerInfo);
			} catch (CommonException e) {
				logger.error("Error loading file"+file.getName(), e);
			}
		}
		customerInfo.clear();
	}

	/**
	 * List Manual Transferd Files and Auto Transfered Files,
	 * Filtered by prefix and suffix not end with ".tmp"
	 * Combined in one array when non of them are null;
	 * 
	 * @return
	 */
	File[] listFiles() {
		File[] manualFileArray = directory.listFiles(new MyFileNameFilter(MANUAL_FILE_PREFIX,TMP_FILE_SUFFIX));
		if(manualFileArray!=null)
			Arrays.sort(manualFileArray,new Comparator() {
				private int compare(File arg0, File arg1) {
					return arg0.getName().compareTo(arg1.getName());
				}
				public int compare(Object o1, Object o2) {
					return compare((File)o1, (File)o2);
				}
			});
		
		File[] autoFileArray = directory.listFiles(new MyFileNameFilter(AUTO_FILE_PREFIX,TMP_FILE_SUFFIX));
		if(autoFileArray!=null)
			Arrays.sort(autoFileArray,new Comparator() {
				private int compare(File arg0, File arg1) {
					return arg0.getName().compareTo(arg1.getName());
				}
				public int compare(Object o1, Object o2) {
					return compare((File)o1, (File)o2);
				}
			});

		if(manualFileArray==null)
			return autoFileArray;
		if(autoFileArray==null)
			return manualFileArray;
		File[] array3 = new File[manualFileArray.length+autoFileArray.length]; 
		System.arraycopy(manualFileArray, 0, array3, 0, manualFileArray.length);
		System.arraycopy(autoFileArray, 0, array3, manualFileArray.length, autoFileArray.length);
		return array3;
	}
	
	void save(List resultList,Map customerInfo) {
		saver.save(resultList,customerInfo);
		
	}

	public Counter getParseCounter() {
		return parseCounter;
	}

	public File getDirectory() {
		return directory;
	}

	public int[] getRECORD_LENGTH_DEFINITION() {
		return RECORD_LENGTH_DEFINITION;
	}

	public void setParseCounter(Counter counter) {
		this.parseCounter = counter;
	}

	public void setDirectory(File directory) {
		this.directory = directory;
	}
	
	public void setRECORD_LENGTH_DEFINITION(int[] record_length_definition) {
		RECORD_LENGTH_DEFINITION = record_length_definition;
	}

	public static class RecordBean{
		
		private String key;
		private String caseId;
		private String bankNbr;
		private String custNbr;
		private String crdAcctNbr;
		private Integer score;
		private String action;
		private String beginMonthDate;
		public String getAction() {
			return action;
		}
		public String getBankNbr() {
			return bankNbr;
		}
		public String getBeginMonthDate() {
			return beginMonthDate;
		}
		public String getCrdAcctNbr() {
			return crdAcctNbr;
		}
		public String getCustNbr() {
			return custNbr;
		}
		public void setAction(String action) {
			this.action = action;
		}
		public void setBankNbr(String bankNbr) {
			this.bankNbr = bankNbr;
		}
		public void setBeginMonthDate(String beginMonthDate) {
			this.beginMonthDate = beginMonthDate;
		}
		public void setCrdAcctNbr(String crdAcctNbr) {
			this.crdAcctNbr = crdAcctNbr;
		}
		public void setCustNbr(String custNbr) {
			this.custNbr = custNbr;
		}
		public String toString() {
			ToStringBuilder.setDefaultStyle(ToStringStyle.SIMPLE_STYLE);
			return ToStringBuilder.reflectionToString(this);
		}
		public String getKey() {
			return key;
		}
		public void setKey(String key) {
			this.key = key;
		}
		public String getCaseId() {
			return caseId;
		}
		public void setCaseId(String caseId) {
			this.caseId = caseId;
		}
		public void setScore(Integer score) {
			this.score = score;
		}
		public Integer getScore() {
			return score;
		}
	}

	public DataSaver getSaver() {
		return saver;
	}

	public void setSaver(DataSaver saver) {
		this.saver = saver;
	}

	public Counter getMatchCounter() {
		return matchCounter;
	}

	public Counter getSaveCounter() {
		return saveCounter;
	}

	public void setMatchCounter(Counter matchCounter) {
		this.matchCounter = matchCounter;
	}

	public void setSaveCounter(Counter saveCounter) {
		this.saveCounter = saveCounter;
	}

}

class MyFileNameFilter implements FilenameFilter{
	String prefix;
	String notSuffix;
	
	public MyFileNameFilter(String prefix,String notSuffix) {
		// TODO Auto-generated constructor stub
		this.prefix=prefix;
		this.notSuffix=notSuffix;
	}

	public boolean accept(File dir, String name) {
		// TODO Auto-generated method stub
		return name.startsWith(prefix)&&!name.endsWith(notSuffix);
	}
	
}

