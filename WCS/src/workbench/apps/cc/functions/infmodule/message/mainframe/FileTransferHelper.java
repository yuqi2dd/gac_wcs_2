package workbench.apps.cc.functions.infmodule.message.mainframe;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.Socket;
import java.util.Properties;

import org.apache.log4j.Logger;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.infmodule.batch.IFileTransfer;
import workbench.functions.infmodule.message.Decoder;
import workbench.functions.infmodule.message.KeyBuilder;
import workbench.utils.PropertiesFileUtil;

public class FileTransferHelper extends Thread implements IFileTransfer {

	public String fileID;

	public String recordCounter;

	public String sessionID;

	public Properties p = new Properties();

	public int maxBufSize = 81920;

	private static FileTransferHelper _instance;

	private static Logger log = Logger.getLogger(FileTransferHelper.class);

	public static FileTransferHelper getInstance() {
		if (_instance == null)
			_instance = new FileTransferHelper();
		return _instance;
	}

	public FileTransferHelper() {
		// sessionID = " 1";// for testing
		try {
			p = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	// Check host file state. if file is ready,return file trace code
	private String checkFileSt(InputStream is, OutputStream os, String fileName,
			long offset) throws Exception {
		StringBuffer sb = new StringBuffer();
		String result, type;
		byte[] out;
		byte[] in;
		sb.append(KeyBuilder.formatStringR(8, "52"));// package length
		sb.append(KeyBuilder.formatStringR(2, "10"));// package catagory
		sb.append(KeyBuilder.formatStringR(10, sessionID));
		sb.append(KeyBuilder.formatStringR(20, fileName));// fileName
		sb.append(KeyBuilder.formatStringR(20, String.valueOf(offset)));
		out = Decoder.stringToByteArray(sb.toString());
		send(os, out);
		in = receive(is, 27);
		result = Decoder.byteArrayToString(in);
		type = result.substring(8, 10).trim();
		if ("99".equals(type))
			return null;
		if ("11".equals(type)) {
			String file_st = result.substring(10, 11);
			if ("0".equals(file_st))
				return null;
			else if ("1".equals(file_st)) {
				// trace code
				fileID = result.substring(11, 17);
				recordCounter = result.substring(17, 27);
				return fileID;
			}
		}
		return null;

	}

	private String checkUploadSt(InputStream is, OutputStream os, String fileName)
			throws Exception {
		StringBuffer sb = new StringBuffer();
		String result, type, up_st = null;
		byte[] b;
		sb.append(KeyBuilder.formatStringR(8, "32"));
		sb.append(KeyBuilder.formatStringR(2, "50"));
		sb.append(KeyBuilder.formatStringR(10, sessionID));
		sb.append(KeyBuilder.formatStringR(20, fileName));
		send(os, Decoder.stringToByteArray(sb.toString()));
		b = receive(is, 17);
		result = Decoder.byteArrayToString(b);
		// for test
		System.out.println("FileTransferHelper checkUpSt Proc receive:"+result);
		// for test
		type = result.substring(8, 10);
		if ("99".equals(type))
			return null;
		if ("51".equals(type))
			up_st = result.substring(10, 11);
		if ("0".equals(up_st))
			return null;
		else if ("1".equals(up_st))
			return result.substring(11, 17);
		return null;

	}

	private boolean getFile(String fileName, String targetDir, long offset,
			String userName, String password) throws Exception {
			Socket s = null;
			InputStream is = null;
			OutputStream os = null;
		try {
			s = new Socket(p.getProperty("mainFrameIP"), Integer.parseInt(p
					.getProperty("mainFrameBachPort")));
		s.setSoTimeout(10000);
			is = new DataInputStream(new BufferedInputStream(s
					.getInputStream()));
			os = new DataOutputStream(new BufferedOutputStream(s
					.getOutputStream()));
			// Sign in
			sessionID = signin(is, os, userName, password);
			if (sessionID == null) {
				throw Exceptions.code("Session invalid");
			}
			// Check file state
			fileID = checkFileSt(is, os, fileName, offset);
			if (fileID == null)
				throw Exceptions.code("File Not Ready").param(fileName);
			// begin to transfer file
			receiveFile(fileName, targetDir, is, os, offset);
			onReceiveOver(os, fileName, true);
			signout(os);
			is.close();
			os.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			if(is!=null)
				is.close();
			if(os!=null)
				os.close();
			if(s!=null)
				s.close();
			e.printStackTrace();
			throw e;
		}
		return true;
	}

	public boolean getFileFromHost(String fileName, String targetDir,
			String userName, String password) throws Exception {
		File f = new File(targetDir + fileName);
		if (f.exists() && (f.length() - 10 > 0)) {
			long off = f.length();
			if (getFile(fileName, targetDir, off - 10, userName, password))
				return true;
		} else if (getFile(fileName, targetDir, 0, userName, password)) {
			return true;
		}
		return false;

	}

	public boolean getFileFromHost(String fileName, String targetDir)
			throws Exception {
		File f = new File(targetDir + fileName);
		if (f.exists() && (f.length() - 10 > 0)) {
			long off = f.length();
			if (getFile(fileName, targetDir, off - 10, p.getProperty("userName"), p.getProperty("password")))
				return true;
		} else if (getFile(fileName, targetDir, 0, p.getProperty("userName"), p.getProperty("password"))) {
			return true;
		}
		return false;

	}

	private void onReceiveOver(OutputStream os, String fileName, boolean flag)
			throws Exception {
		StringBuffer sb = new StringBuffer();
		byte[] b;
		sb.append(KeyBuilder.formatStringR(8, "33"));
		sb.append(KeyBuilder.formatStringR(2, "13"));
		sb.append(KeyBuilder.formatStringR(10, sessionID));
		sb.append(KeyBuilder.formatStringR(20, fileName));
		if (flag)
			sb.append(KeyBuilder.formatStringR(1, "1"));
		else
			sb.append(KeyBuilder.formatStringR(1, "0"));
		b = Decoder.stringToByteArray(sb.toString());
		send(os, b);
		log.info(fileName + ":Total records Number:" + recordCounter);
	}

	private void onUploadComplete(InputStream is) throws Exception {
		receive(is, 31);
	}

	private byte[] receive(InputStream is, int length) throws Exception {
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

	private boolean receiveFile(String fileName, String targetDir,
			InputStream is, OutputStream os, long offset) throws Exception {
		byte[] b;
		String head, type, endflag;
		int package_length;
		RandomAccessFile raf = null;
		File f = new File(targetDir + fileName);
		raf = new RandomAccessFile(f, "rw");
		if (offset == 0)
			raf.write(recordCounter.getBytes());
		else
			raf.skipBytes(((int) offset)+10);
		// int testRecordCount = 0;
		do {
			b = receive(is, 17);
			// head = Decoder.numberE2AbyteArrayToString(b);
			head = Decoder.e2abyteArrayToString(b);
			type = head.substring(8, 10);
			endflag = head.substring(10, 11);
			if ((!"12".equals(type)) || ("99".equals(type)))
				return false;
			package_length = Integer.parseInt((head.substring(0, 8).trim()));
			package_length -= 9;// calculate the length of the data area
			b = receive(is, package_length);
			raf.write(b);
			sleep(2);
			/*
			 * for FileTransferTest testRecordCount += (package_length / 132);
			 * System.out.println(package_length / 132); for FileTransferTest
			 */
		} while (!"1".equals(endflag));
		// System.out.println(testRecordCount);
		raf.close();
		return true;
	}

	// new function send
	private void send(OutputStream os, byte b[]) throws Exception {
		os.write(b);
		os.flush();
	}

	private boolean sendfile(String fileName, String path, long recordLength,
			InputStream is, OutputStream os) throws Exception {
		StringBuffer sb = new StringBuffer();
		int num, package_length;
		byte[] buf;
		Long l = new Long(recordLength);
		byte[] data = new byte[l.intValue()];

		File f = new File(path + fileName);
		RandomAccessFile raf = new RandomAccessFile(f, "r");
		num = raf.read(data);
		while (num != -1) {
			package_length = num + 19;
			sb.append(KeyBuilder.formatStringR(8, String
					.valueOf(package_length)));
			sb.append(KeyBuilder.formatStringR(2, "52"));
			sb.append(KeyBuilder.formatStringR(10, sessionID));
			sb.append(KeyBuilder.formatStringR(1, "0"));
			sb.append(KeyBuilder.formatStringR(6, fileID));
			buf = Decoder.a2eStringtoByteArray(sb.toString());
			send(os, buf);
			os.write(data, 0, num);
			sb.delete(0, sb.length());
			num = raf.read(data);
			os.flush();
//			Thread.sleep(100);
		}
		// os.flush();
		// send file over package
		sb.append(KeyBuilder.formatStringR(8, "19"));
		sb.append(KeyBuilder.formatStringR(2, "52"));
		sb.append(KeyBuilder.formatStringR(10, sessionID));
		sb.append(KeyBuilder.formatStringR(1, "1"));
		sb.append(KeyBuilder.formatStringR(6, fileID));
		// buf = cc.stringToByteArray(sb.toString());
		buf = Decoder.a2eStringtoByteArray(sb.toString());
		send(os, buf);
		raf.close();
		return true;
	}

	/* Sign in to the 400 Server,if success,returns sessionID */
	private String signin(InputStream is, OutputStream os, String userName,
			String password) throws Exception {
		StringBuffer sb = new StringBuffer();
		byte[] out;
		byte[] in;
		sb.append(KeyBuilder.formatStringR(8, "22"));
		sb.append(KeyBuilder.formatStringR(2, "90"));
		sb.append(KeyBuilder.formatStringR(10, userName));
		sb.append(KeyBuilder.formatStringR(10, password));
		out = Decoder.stringToByteArray(sb.toString());
		send(os, out);
		in = receive(is, 20);
		sessionID = Decoder.byteArrayToString(in);
		String type;
		type = sessionID.substring(8, 10).trim();
		sessionID = sessionID.substring(10);
		if ((sessionID != null) && (!("99".equals(type.trim())))
				&& ("91".equals(type)))
			return sessionID;
		return null;
	}

	private void signout(OutputStream os) throws Exception {
		StringBuffer sb = new StringBuffer();
		sb.append(KeyBuilder.formatStringR(8, "12"));
		sb.append(KeyBuilder.formatStringR(2, "92"));
		sb.append(KeyBuilder.formatStringR(10, sessionID));
		send(os, Decoder.stringToByteArray(sb.toString()));
	}

	public boolean transferFile(String fileName, String path, String userName,
			String password, long recordLength) throws Exception {
		Socket s = null;
		InputStream is = null;
		OutputStream os = null;
		try {
			s = new Socket(p.getProperty("mainFrameIP"), Integer.parseInt(p
					.getProperty("mainFrameBachPort")));
			 s.setSoTimeout(10000);
			is = new DataInputStream(
					new BufferedInputStream(s.getInputStream()));
			os = new DataOutputStream(new BufferedOutputStream(s
					.getOutputStream()));
			// Sign in
			sessionID = signin(is, os, userName, password);
			if (sessionID == null) {
				throw Exceptions.code("Unknow user or passwprd");
			}
			Thread.sleep(100);
			fileID = checkUploadSt(is, os, fileName);
			if (fileID == null)
				throw Exceptions.code("host not ready");
			sendfile(fileName, path, recordLength, is, os);
			onUploadComplete(is);
			signout(os);
			is.close();
			os.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			if (s != null)
				s.close();
			if (is != null)
				is.close();
			if (os != null)
				os.close();
			e.printStackTrace();
			throw e;
		}
		return true;
	}

	public boolean transferFile(String fileName, String path, long recordLength)
			throws Exception {
		
		Socket s = new Socket(p.getProperty("mainFrameIP"), Integer.parseInt(p
				.getProperty("mainFrameBachPort")));
		 s.setSoTimeout(10000);
		InputStream is = new DataInputStream(new BufferedInputStream(s
				.getInputStream()));
		OutputStream os = new DataOutputStream(new BufferedOutputStream(s
				.getOutputStream()));
		// Sign in
	
		sessionID = signin(is, os, p.getProperty("userName"), p
				.getProperty("password"));
		if (sessionID == null) {
			throw Exceptions.code("Unknow user or passwprd");
		}
		fileID = checkUploadSt(is, os, fileName);
		if (fileID == null)
			throw Exceptions.code("host not ready");
		sendfile(fileName, path, recordLength, is, os);
		onUploadComplete(is);
		signout(os);
		is.close();
		os.close();
		return true;
	}
	private void closeStream(InputStream is,OutputStream os){
		try{
		if(is!=null){
			is.close();
		}
		if(os!=null){
			os.close();
		}}catch(Exception e){
			e.printStackTrace();
		}
	}
}
