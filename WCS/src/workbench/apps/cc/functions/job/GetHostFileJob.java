/**
 * 
 */
package workbench.apps.cc.functions.job;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.functions.infmodule.message.mainframe.FileTransferHelper;
import workbench.core.java.util.WorkbenchConfig;
import workbench.exceptions.global.exceptions.CommonException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

/**
 * @author linhai
 * 
 */
public class GetHostFileJob extends JobTask {

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */

	static Logger logger = Logger.getLogger(GetHostFileJob.class);

	// 催收持卡人文件结构
	public static final String GDBWCUSP = "GDBWCUSP";

	public static final int GDBWCUSP_LEN = 1119;

	// 催收户口文件结构
	public static final String GDBWACCP = "GDBWACCP";

	public static final int GDBWACCP_LEN = 663;

	// 催收卡片文件结构
	public static final String GDBWCRDP = "GDBWCRDP";

	public static final int GDBWCRDP_LEN = 164;

	// 催收户口交易文件结构
	public static final String GDBWCTDP = "GDBWCTDP";

	public static final int GDBWCTDP_LEN = 132;

	// User Name
	public static final String UserName = "SCPROD";

	// passWord
	public static final String PassWord = "PASSWORD";

	// monitor list
	public List fileNameList = new ArrayList();

	public void init() throws FileNotFoundException {
		fileNameList.clear();
		fileNameList.add(GDBWCUSP);
		fileNameList.add(GDBWACCP);
		fileNameList.add(GDBWCRDP);
		fileNameList.add(GDBWCTDP);
		String bizDateStr = DateUtils.format(getBizDate(), "yyyyMMdd");
		String filePath = WorkbenchConfig.getWorkbenchPath("/INCOMING/"
				+ bizDateStr + "/");
		File trRecord = new File(filePath);
		try {
			initCheck(trRecord);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void run(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		// try {
		FileTransferHelper tr = null;
		String filePath;
		String bizDateStr = DateUtils.format(getBizDate(), "yyyyMMdd");
		filePath = WorkbenchConfig.getWorkbenchPath("/INCOMING/" + bizDateStr
				+ "/");
		File fp = null;
		try {
			tr = new FileTransferHelper();

			fp = new File(filePath);

			if (!fp.isDirectory())
				fp.mkdirs();
			init();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			addMessage(e.toString());
		}
		String fileName;
		int maxTryTime = 0;
		while (fileNameList.size() != 0 && maxTryTime < 3) {
			Iterator it = fileNameList.listIterator();
			while (it.hasNext()) {
				fileName = (String) it.next();
				try {
					if (tr.getFileFromHost(fileName, filePath, UserName,
							PassWord))
						it.remove();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					String msg = null;
					if (e instanceof CommonException)
						msg = ((CommonException) e).getErrorCode();
					else
						msg = e.getMessage();
					if ("host not ready".equals(msg)
							|| "File Not Ready".equals(msg)) {
						try {
							checkRecordNumber(fp);
							return;
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							addMessage(msg + "waiting for retry");
							e1.printStackTrace();
							Thread.sleep(60000);
						}
					} else {
						addMessage(msg);
						Thread.sleep(1000);
						maxTryTime++;
						if(maxTryTime>3)
							break;
					}
					logger.error(e);
					e.printStackTrace();
				}
			}
			if (maxTryTime >= 3) {
				addMessage("Reach Max Retry Time, Job Terminate");
			}
		}
		checkRecordNumber(fp);
	}

	public void initCheck(File dic) throws IOException {

		File[] files = dic.listFiles();
		List fileList = new ArrayList();
		for (int i = 0; i < files.length; i++) {
			File file = files[i];
			fileList.add(file);
		}
		if (files.length == 0) {
			throw Exceptions.code("dic is empty!").param(dic);
		}

		int len = 0;
		Iterator it = fileList.listIterator();
		while (it.hasNext()) {
			File file = (File) it.next();
			if (!file.isFile())
				continue;
			// size = size.divide(new BigDecimal(1024), 2,
			// BigDecimal.ROUND_HALF_UP);
			String fileName = file.getName();
			RandomAccessFile raf = null;
			try {
				raf = new RandomAccessFile(file, "r");
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			byte[] b = new byte[10];
			raf.read(b);
			raf.close();
			String records = new String(b);
			long recordnum;
			try {
				recordnum = Long.parseLong(records.trim());
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				break;
			}
			if (fileName.equals(GDBWCUSP)) {
				len = GDBWCUSP_LEN;
			} else if (fileName.equals(GDBWACCP)) {
				len = GDBWACCP_LEN;
			} else if (fileName.equals(GDBWCRDP)) {
				len = GDBWCRDP_LEN;
			} else if (fileName.equals(GDBWCTDP)) {
				len = GDBWCTDP_LEN;
			} else {
				throw Exceptions.code("found not known file!").param(
						file.getName());
			}
			if ((file.length() - 10) == recordnum * len) {
				Iterator itr = fileNameList.listIterator();
				while (itr.hasNext()) {
					String fn = (String) itr.next();
					if (fn.equals(file.getName()))
						itr.remove();
				}
			}
		}
	}

	public void checkRecordNumber(File dic) {

		File[] files = dic.listFiles();
		if (files.length == 0) {
			throw Exceptions.code("dic is empty!").param(dic);
		}

		int len = 0;
		boolean loadOK = true;
		List fileList = new ArrayList();
		for (int i = 0; i < files.length; i++) {
			File file = files[i];
			fileList.add(file);
		}
		if (files.length == 0) {
			throw Exceptions.code("dic is empty!").param(dic);
		}
		Iterator it = fileList.listIterator();
		while (it.hasNext()) {
			File file = (File) it.next();
			if (!file.isFile())
				continue;
			RandomAccessFile raf = null;
			try {
				raf = new RandomAccessFile(file, "r");
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			byte[] b = new byte[10];
			try {
				raf.read(b);
				raf.close();
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			String records = new String(b);
			long recordnum;
			try {
				recordnum = Long.parseLong(records.trim());
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				break;
			}
			// size = size.divide(new BigDecimal(1024), 2,
			// BigDecimal.ROUND_HALF_UP);
			String fileName = file.getName();
			if (fileName.equals(GDBWCUSP)) {
				len = GDBWCUSP_LEN;
			} else if (fileName.equals(GDBWACCP)) {
				len = GDBWACCP_LEN;
			} else if (fileName.equals(GDBWCRDP)) {
				len = GDBWCRDP_LEN;
			} else if (fileName.equals(GDBWCTDP)) {
				len = GDBWCTDP_LEN;
			} else {
				throw Exceptions.code("found not known file!").param(fileName);
			}

			if ((file.length() - 10) != recordnum * len) {
				addMessage("file:" + fileName + " length error ! file Length: "
						+ file.length());
				loadOK = false;
			} else {
				// record = (int) ((file.length() - 10) / len);
				addMessage(file.getName() + " total:" + recordnum);
			}
		}
		if (files.length < 4){
			try {
				init();
				Iterator iter = fileNameList.iterator();
				while (iter.hasNext()) {
					String fileName = (String) iter.next();
					addMessage(fileName+" is not ready");
				}
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			addMessage("4 Files are needed, only " + files.length
					+ " have been downloaded");
		}
		if(!loadOK){
			throw Exceptions.code("File Transfer Error");
		}
		return;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

}
