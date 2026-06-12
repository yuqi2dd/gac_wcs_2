package workbench.apps.cc.functions.infmodule.message;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.log4j.Logger;

import workbench.functions.infmodule.message.Decoder;
import workbench.functions.infmodule.message.KeyBuilder;
import workbench.utils.PropertiesFileUtil;

import com.ibm.as400.access.CharConverter;

/**
 * @author = KevinWong
 * 
 */

public class SocketHelper {
	private static Socket s = null;

	protected final static Log logger = LogFactory.getLog(SocketHelper.class);

	private static InputStream is = null;

	private static OutputStream os = null;

	public static long length = 0;

	private static SocketHelper instance = null;

	private static Properties p;

	private static int connectMax = 3;

	public static boolean isConnected = false;

	public boolean debug = false;

	private void init() {

		p = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		if (p == null) {

			return;
		}

		reload();

	}

	public synchronized void reload() {
		int i = 0;
		while (i < connectMax) {
			disconnect();
			if (connect()) {
				isConnected = true;
				new Receiver(is).start();
				return;
			}
			i++;
		}
		isConnected = false;

	}

	private static void disconnect() {
		try {
			if (s != null)
				s.close();
			if (is != null)
				is.close();
			if (os != null)
				os.close();
			QueryWorkingArea.msgMap.clear();
			QueryWorkingArea.packMap.clear();
			QueryWorkingArea.resMap.clear();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			logger.error(e);
		}
		s = null;
		is = null;
		os = null;
	}

	private static boolean connect() {
		try {
			if (s == null) {
				s = new Socket(p.getProperty("mainFrameIP"), Integer.parseInt(p
						.getProperty("mainFrameQueryPort")));
			}
			if (is == null) {
				is = new DataInputStream(new BufferedInputStream(s
						.getInputStream()));
			}
			if (os == null) {
				os = new DataOutputStream(new BufferedOutputStream(s
						.getOutputStream()));
			}
		} catch (Exception e) {
			isConnected = false;
			e.printStackTrace();
			logger.error(e);
			return false;
		}
		return true;
	}

	public static SocketHelper getInstance() throws Exception {
		synchronized (SocketHelper.class) {
			if (instance == null)
				instance = new SocketHelper();
			if (!isConnected) {
				instance.reload();
			}
			return instance;
		}
	}

	public static InputStream getIs() throws Exception {
		return is;
	}

	public static OutputStream getOs() throws Exception {
		return os;
	}

	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {
		// TODO Auto-generated method stub

	}

	public synchronized boolean send(byte[] b) throws Exception {
		if (!isConnected) {
			reload();
		}
		if (os != null) {
			os.write(b);
			os.flush();
			// for test
			if (debug)
				System.out.println("msg sended:|"
						+ Decoder.byteArrayToString(b) + "|");
			logger.info("msg sended:|" + Decoder.byteArrayToString(b) + "|");
			// System.out.println("msg Length:" + b.length);
			// for test
			return true;
		} else
			return false;
	}

	public synchronized boolean sendWithLen(byte[] b) throws Exception {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		String len = String.valueOf(b.length);

		bos.write(Decoder.stringToByteArray(KeyBuilder.formatNumberL(8, Integer
				.parseInt(len))));
		bos.write(b);
		return send(bos.toByteArray());

	}

	private SocketHelper() throws Exception {
		init();
	}
}

class Receiver extends Thread {
	private static Logger log = Logger.getLogger(Receiver.class);

	public static int countTime = 0;

	public boolean debug = false;

	InputStream is;

	CharConverter cc;

	public Receiver(InputStream is) {
		this.is = is;
		try {
			cc = new CharConverter(1388);
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public byte[] receive(InputStream is, int length) throws Exception {
		byte[] b = new byte[length];
		int ReceivedLength = 0;
		int l = length;
		int tmp;
		while (l != 0) {
			tmp = (is.read(b, ReceivedLength, l));
			ReceivedLength += tmp;
			l -= tmp;
			countTime++;
			if (countTime > 60) {
				break;
			}
		}
		if (countTime > 60) {
			countTime = 0;
			return null;
		}
		countTime = 0;
		return b;
	}

	public void run() {
		String TraceNum, strHead, curPackNum, responseCode = null;
		byte[] m_head;
		int m_dl = 0;// additional data length
		String m_total;// total packs in one query.
		log.info("Receiver start up");
		System.out.println("Receiver start up");
		while (true) {
			try {
				// BytesMessage bm = msh.getSession().createBytesMessage();
				m_head = receive(is, 96);// get pacak without additional data
				strHead = Decoder.e2abyteArrayToString(m_head);
				// for test
				if (debug) {
					System.out.println("Received head:|" + strHead + "|");
				}
				// for test
				m_dl = Integer.parseInt(strHead.substring(0, 8)) - 88;
				strHead = strHead.substring(8, strHead.length());
				TraceNum = strHead.substring(34, 50);
				curPackNum = strHead.substring(86, 88);
				m_total = strHead.substring(84, 86);
				responseCode = strHead.substring(10, 12);
				// for test
				if (debug) {
					System.out.println("TraceNumber:|" + TraceNum + "|");
				}
				log.info("Received head:|" + strHead + "|"
						+ "     TraceNumber:|" + TraceNum + "|"
						+ "     ResCode:|" + responseCode + "|");
				// for test
				byte[] data;
				data = receive(is, m_dl);
				if ((Integer.parseInt(m_total) == 1)
						&& "00".equals(responseCode.trim())) {
					// System.out.println("put " + TraceNum + "into
					// responseCode");
					QueryWorkingArea.msgMap.put(TraceNum, data);
					QueryWorkingArea.resMap.put(TraceNum, responseCode);
					// System.out.println("msgMap size: "
					// + QueryWorkingArea.msgMap.size());
				}// else multi-packages query
				else if (Integer.parseInt(m_total) > 1
						&& "00".equals(responseCode.trim())) {
					List packList = (ArrayList) QueryWorkingArea.packMap
							.get(TraceNum);
					// it must be the first pack of the query return
					if (packList == null) {
						if (Integer.parseInt(curPackNum) != 1) {
							log.info("Query Error in Hashmap tow");
							// QueryWorkingArea.packMap.remove(TraceNum);
							// Something wrong in this query, abandon it.
							continue;
						}
						packList = new ArrayList();
						packList.add(data);
						QueryWorkingArea.packMap.put(TraceNum, packList);
					}
					// else it's the follow package of the query return
					else {
						packList.add(data);
						if ((packList.size()) == Integer.parseInt(m_total))
							new OnPackageReady(packList, TraceNum).start();
						QueryWorkingArea.resMap.put(TraceNum, responseCode);
					}
				} else if (!"00".equals(responseCode.trim())) {
					QueryWorkingArea.msgMap.put(TraceNum, data);
					QueryWorkingArea.resMap.put(TraceNum, responseCode);
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				log.error(e);
				e.printStackTrace();
				try {
					is.close();
					SocketHelper.getInstance().reload();
					return;
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					log.error(e);
					e.printStackTrace();
				}
			}
		}
	}
}

class OnPackageReady extends Thread {
	List packList;

	String TraceNum;

	public void run() {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		Iterator it = packList.iterator();
		while (it.hasNext()) {
			byte[] data = (byte[]) it.next();
			try {
				bos.write(data);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		QueryWorkingArea.msgMap.put(TraceNum, bos.toByteArray());
		QueryWorkingArea.packMap.remove(TraceNum);
	}

	public OnPackageReady(List packList, String tracNum) {
		super();
		this.packList = packList;
		TraceNum = tracNum;
	}
}
