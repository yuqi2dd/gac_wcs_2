package workbench.apps.cc.functions.infmodule.fileserver;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.Socket;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.java.util.WorkbenchConfig;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.infmodule.FileServerManager;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.security.ActionController;
import workbench.utils.DateUtils;
import workbench.utils.PropertiesFileUtil;

/**
 * @author = KevinWong
 * 
 */

public class CRFServerThread extends Thread {

	private static Logger logger = Logger.getLogger(CRFServerThread.class);
	/**
	 * @param args
	 */
	Socket s = null;
	
	String bizDate;

	public Properties intefaceProperties = new Properties();

	private Map nullMap = new HashMap(0);
	
	private final static String TMP_SUFFIX=".tmp";
	
	private final static String AUTO_TRANSFER_FILE_SUFFIX="0";
	
	private final static String MANUAL_TRANSFER_FILE_SUFFIX="1";
	
	private static final int RECORD_LENGTH=54+1;// 54 characters + 1 line separator.


	FileServerManager fsm = null;//FileServerManager.getInstance();

	private MessageHeader msh = null;//fsm.getMessageHeadByName("_0001_", nullMap);

	String TraceCode, tcOld, msgType, userName, password, fileName,
			sendDate;

	private long fileLength;

	boolean isInvalid = false;

	private Map paras;

	private int msgLength;

	public CRFServerThread() {
		super();
		intefaceProperties = PropertiesFileUtil.loadProperties("Interface.properties", 5);
	}

	public CRFServerThread(Socket socket) {
		this.s = socket;
		intefaceProperties = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		Date date = DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE);
		this.bizDate=DateUtils.format(date, "yyyyMMdd");
	}

	public void invalidResponse(OutputStream os) throws IOException {
		// TODO
		paras.clear();
		Map para = new HashMap();
		para.put("LengthOfField", String.valueOf(msh.getLength()));
		para.put("MessageType", "7");
		para.put("TraceCode", TraceCode);
		para.put("SendDate", sendDate);
		MessageHeader head = fsm.getMessageHeadByName("_0001_", para);
		if(logger.isDebugEnabled()) {
			logger.debug("Invalid response");
			logger.debug(para);
		}
		fsm.getIresponse().doResponse(head, null, os);
	}

	private void onFailToWriteFile(OutputStream os) throws IOException {
		MessageHeader head = fsm.getMessageHeadByName("_0001_", paras);
		MessageHeader body = fsm.getBodyByName("CR02", nullMap);
		fsm.getMLoader().setHeaderMetaValue("ResultStat", "2", body);
		fsm.getIresponse().doResponse(head, body, os);
		if (logger.isDebugEnabled()) {
			logger.debug("On fail to write file");
			logger.debug("Head:");
			logger.debug(head);
			logger.debug("Body");
			logger.debug(body);
		}
	}

	public void mkdir(String path) {
		path=WorkbenchConfig.getWorkbenchPath(path);
		File directory = new File(path);
		if (!directory.isDirectory())
			directory.mkdir();
	}

	private void onReceiveData(InputStream is, OutputStream os)
			throws Exception {
		File tempFile = createTempFile();
		RandomAccessFile tempRAFile = new RandomAccessFile(tempFile, "rw");
		byte[] data;
		readHeader(is);
		if ((!msgType.equals("01")) || (!tcOld.equals(TraceCode))) {
			invalidResponse(os);
			tempRAFile.close();
			return;
		}
		while (msgType.equals("01")) {
			paras.clear();
			data = receive(is, msgLength);
			tempRAFile.write(data);
			readHeader(is);
		}
		tempRAFile.close();
		if (!msgType.equals("99")) {
			invalidResponse(os);
			return;
		}
		if(logger.isDebugEnabled()) {
			logger.debug("before on receive over");
			logger.debug("paras:"+paras);
		}
		onReceiveOver(os, tempFile);
	}

	File createTempFile() {
		mkdir(intefaceProperties.getProperty("CRFFilePath"));
		mkdir(intefaceProperties.getProperty("CRFFilePath") + bizDate);
		mkdir(intefaceProperties.getProperty("CRFFilePathTemp"));
		mkdir(intefaceProperties.getProperty("CRFFilePathTemp") + bizDate);
		File tempFile=null;
		if(fileName!=null&&fileName.startsWith(AUTO_TRANSFER_FILE_SUFFIX)) {
			tempFile = new File(WorkbenchConfig.getWorkbenchPath(intefaceProperties.getProperty("CRFFilePath") + bizDate), fileName+TMP_SUFFIX);
		}
		else if(fileName!=null&&fileName.startsWith(MANUAL_TRANSFER_FILE_SUFFIX)) {
			tempFile = new File(WorkbenchConfig.getWorkbenchPath(intefaceProperties.getProperty("CRFFilePathTemp")) + bizDate, fileName+TMP_SUFFIX);
		}
		else {
			throw Exceptions.code("INVALID_FILE_NAME");
		}
		
		if (tempFile.exists()) {
			// raf.skipBytes((int) f.length());
			try {
				FileUtils.forceDelete(tempFile);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				logger.error("",e);
			}
		}
		if (logger.isDebugEnabled()) {
			logger.debug("Create Temp File");
			logger.debug(tempFile);
		}
		
		return tempFile;
	}

	private void onReceiveOver(OutputStream os, File tempFile) throws IOException {
		MessageHeader head = fsm.getMessageHeadByName("_0001_", paras);
		MessageHeader body = fsm.getBodyByName("CR02", nullMap);
		fsm.getMLoader().setHeaderMetaValue("LengthOfField",
				String.valueOf(body.getLength()), head);

		if (tempFile.length() != fileLength) {
			fsm.getMLoader().setHeaderMetaValue("ResultStat", "2", body);
			logger.debug("enter set error Rs :2 fileLength error");
		}else if(!validateFile(tempFile)){
			fsm.getMLoader().setHeaderMetaValue("ResultStat", "2", body);
			logger.debug("enter set error Rs :2 file validate fail");
		}else if(isJobRunning()){
			fsm.getMLoader().setHeaderMetaValue("ResultStat", "2", body);
			logger.debug("enter set error Rs :2 job running");
		}else{
			fsm.getMLoader().setHeaderMetaValue("ResultStat", "0", body);
			logger.debug("enter set correct Rs £º0");
			renameTempFile(tempFile);
		}
		
		if (logger.isDebugEnabled()) {
			logger.debug("On Receive Over");
			logger.debug("Head:");
			logger.debug(head);
			logger.debug("Body:");
			logger.debug(body);
		}
		
		fsm.getIresponse().doResponse(head, body, os);
//		copyToDestFile(tempFile);
//		renameTempFile(tempFile);
	}

	/**
	 * @return There are jobs running, batch has started and not finished.
	 */
	boolean isJobRunning() {
		return ActionController.getInstance().isJobRunning()!=null;
	}

	/**
	 * @param file
	 * @return
	 * @throws IOException
	 */
	boolean validateFile(File file) throws IOException {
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
		try {
			long firstLineLength = firstLine.length()+1; //include  "\r\n"  1 character.
			int recordLines = Integer.parseInt(firstLine.trim());
			int actualLines = (int)((fileLength-firstLineLength+1)/RECORD_LENGTH); //no line separater the last line.
			int remain=(int)((fileLength-firstLineLength+1)%RECORD_LENGTH);
			if(remain!=0)
				throw Exceptions.code("INVALID_FILE_LENGTH_WITH_REMAIN_BYTES").param(input).param("remains bytes:"+"["+remain+"]");
			if(actualLines!=recordLines)
				throw Exceptions.code("UNEXPECTED_FILE_RECORD_LINES").param(input).param("actualLines:"+"["+actualLines+"]").param("recordLines:["+recordLines+"]");
		} catch (Exception e) {
			logger.error("File Validation failed", e);
			return false;
		}
		logger.debug("File Validation sucess");
		return true;
	}

	File renameTempFile(File tempFile) {
		String fileName = tempFile.getAbsolutePath().substring(0,tempFile.getAbsolutePath().lastIndexOf(TMP_SUFFIX));
		File destFile = new File(fileName);
		if(destFile.exists()) {
			try {
				FileUtils.forceDelete(destFile);
			} catch (IOException e) {
				logger.error("Error delete file:"+destFile, e);
			}
		}
		tempFile.renameTo(destFile);
		if (logger.isDebugEnabled()) {
			logger.debug("Rename Temp File");
			logger.debug(tempFile);
		}
		return destFile;
	}

/*	private void copyToDestFile(File tempFile) throws IOException {
		mkdir(intefaceProperties.getProperty("CRFFilePath"));
		mkdir(intefaceProperties.getProperty("CRFFilePath") + bizDate);
		File destFile;
		destFile = new File(intefaceProperties.getProperty("CRFFilePath") + bizDate, fileName);
		if (destFile.exists()) {
			destFile.delete();
		}
		FileUtils.copyFile(tempFile, destFile);
		FileUtils.forceDelete(tempFile);
	}
*/	
	
	// The first package
	private boolean onReceiveRequest(InputStream is) {
		byte[] pack = null;
		try {
			readHeader(is);
			if (!msgType.equals("00")) {
				isInvalid = true;
				return false;
			}
			pack = receive(is, msgLength);
			MessageHeader body = fsm.getBodyByName("CR00", nullMap);
			paras.putAll(fsm.getMLoader().fillParasMapRec(pack, body));
			userName = (String) paras.get("UserName");
			password = (String) paras.get("Password");
			/*
			    if (!userName.equals(intefaceProperties.getProperty("CRFuserName"))
					|| !password.equals(intefaceProperties.getProperty("CRFpassword")))
				return false;
			*/
			
			fileLength = Long.parseLong((String) paras.get("FileLength"));
			fileName = (String) paras.get("FileName");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error("Failed receive request",e);
		}
		return true;
	}

	private void readHeader(InputStream is) {
		byte[] pack = null;
		try {
			pack = receive(is, msh.getLength());
			paras = fsm.getMLoader().fillParasMapRec(pack, msh);
			tcOld = TraceCode;
			TraceCode = (String) paras.get("TraceCode");
			msgLength = Integer.parseInt((String) paras.get("LengthOfField"));
			msgType = (String) paras.get("MessageType");
			sendDate = (String) paras.get("SendDate");
			if (logger.isDebugEnabled()) {
				logger.debug("Reading header");
				logger.debug(paras);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error("Failed read header",e);
		}
	}

	private void ReadyResponse(OutputStream os, boolean switcher)
			throws IOException {
		MessageHeader head = fsm.getMessageHeadByName("_0001_", paras);
		MessageHeader body = fsm.getBodyByName("CR01", nullMap);
		fsm.getMLoader().setHeaderMetaValue("LengthOfField",
				String.valueOf(body.getLength()), head);
		if (switcher) {
			fsm.getMLoader().setHeaderMetaValue("RequestStat", "0", head);
		} else {
			fsm.getMLoader().setHeaderMetaValue("RequestStat", "3", head);
		}
		if(logger.isDebugEnabled()) {
			logger.debug("Ready response");
			logger.debug("Paras:");
			logger.debug(paras);
			logger.debug("Header:");
			logger.debug(head);
			logger.debug("Body:");
			logger.debug(body);
		}
		fsm.getIresponse().doResponse(head, body, os);
		paras.clear();
	}

	public byte[] receive(InputStream is, int length) throws Exception {
		byte[] b = new byte[length];
		int ReceivedLength = 0;
		int l = length;
		int tmp = 0;
		while (l != 0 && tmp != -1) {
			tmp = (is.read(b, ReceivedLength, l));
			ReceivedLength += tmp;
			l -= tmp;
		}
		return b;
	}

	public void run() {
		logger.info("CRF Server Start Up");
		fsm=FileServerManager.getInstance();
		msh=fsm.getMessageHeadByName("_0001_", nullMap);
		InputStream is = null;
		OutputStream os = null;
		try {
			is = new DataInputStream(
					new BufferedInputStream(s.getInputStream()));
			os = new DataOutputStream(new BufferedOutputStream(s
					.getOutputStream()));
			if (onReceiveRequest(is) && (!isInvalid))
				ReadyResponse(os, true);
			else if (!isInvalid) {
				ReadyResponse(os, false);
				return;
			} else {
				invalidResponse(os);
				isInvalid = false;
			}
			try {
				// System.out.println("In receive proc");
				onReceiveData(is, os);
			} catch (IOException e1) {
				logger.error("",e1);
				onFailToWriteFile(os);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error("Error communicate with client",e);
			try {
				invalidResponse(os);
			} catch (IOException e1) {
				logger.error("",e1);
			}
		}finally {
			if (s!=null) {
				try {
					s.close();
				} catch (IOException e) {
					logger.error("Unhandled socket exception",e);
				}
			}
		}
	}
}
