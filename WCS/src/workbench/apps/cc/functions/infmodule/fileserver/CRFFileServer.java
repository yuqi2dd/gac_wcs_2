package workbench.apps.cc.functions.infmodule.fileserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.functions.infmodule.fileserver.IFileServer;
import workbench.utils.PropertiesFileUtil;

/**
 * @author = KevinWong
 * @author WangTao
 */


public class CRFFileServer extends Thread implements IFileServer {

	protected final Log logger = LogFactory.getLog(getClass());
	
	private static final String CONFIG_FILE = "Interface.properties";
	private static final String PORT = "CRFPort";
	private static final int RETRY_NUM =5;
	
	public Properties properties = new Properties();

	private static final long SLEEP_TIME = 20000;
	
	private static final int MAX_WORKERTHREAD = 5;

	private List workerThreadList = new ArrayList();
	
	private ServerSocket serverSocket;

	public CRFFileServer() {
		properties = PropertiesFileUtil.loadProperties(CONFIG_FILE, 5);
	}

	
	/** 
	 * @see workbench.functions.infmodule.fileserver.IFileServer#restartServer()
	 */
	public boolean restartServer() {
		// TODO Auto-generated method stub
		try {
			stopServer();
		} catch (Exception e1) {
			// TODO Auto-generated catch block
			logger.error("Failed stop server",e1);
			e1.printStackTrace();
			return false;
		}
		reCreateScoketServer(RETRY_NUM);
		return true;
	}

	public void stopServer() throws Exception {
		// TODO Auto-generated method stub
		if (serverSocket != null) {
			serverSocket.close();
			serverSocket = null;
		}
	}
	
	/** This method start the thread, can be invoked once only.
	 * @see workbench.functions.infmodule.fileserver.IFileServer#startServer()
	 */
	public void startServer() {
		this.start();
	}
	
	void createSocketServer(){
		reCreateScoketServer(RETRY_NUM);
	}

	public void run() {
		logger.info("CRFFile Server Starting Up");
		try {
			createSocketServer();
			logger.info("CRFFile Server started");
			handleRequest();
		} catch (Exception e) {
			logger.fatal("Fatal Error, File server down!!! Failed to restart server with retried times:"+RETRY_NUM,e);
		}
	}

	private void reCreateScoketServer(int retryNum) {
		try {
			serverSocket = new ServerSocket(Integer.parseInt(properties.getProperty(PORT)));
		} catch (NumberFormatException e) {
			// TODO Auto-generated catch block
			logger.error("",e);
		} catch (IOException e) {
			logger.error("Error create socketServer",e);
			int errorCount =0;
			if(serverSocket!=null) {
				try {
					serverSocket.close();
				} catch (IOException e1) {
					// TODO Auto-generated catch block
					logger.error("", e);
				}
			}
			while(errorCount<retryNum) {
				logger.info("Retrying start CRFFile server");
				errorCount++;
				try {
					this.sleep(1000);
				} catch (InterruptedException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
				try {
					serverSocket = new ServerSocket(Integer.parseInt(properties.getProperty(PORT)));
					return;
				} catch (NumberFormatException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				} catch (IOException e1) {
					e=e1;// TODO Auto-generated catch block
					e1.printStackTrace();
					logger.error("", e);
				}
			}
			throw new RuntimeException(e);
		}
	}

	private void handleRequest() {
		while (true) {
			try {
				Socket socket = serverSocket.accept();
				checkWorkerThread();
				if(workerThreadList.size()>MAX_WORKERTHREAD) {
					//TODO ignore the socket request.
					socket.close();
					continue;
				}
				Thread workerThread = new CRFServerThread(socket);
				workerThreadList.add(workerThread);
				workerThread.start();
			} catch (IOException e) {
				reCreateScoketServer(RETRY_NUM);
			}
		}
	}

	void checkWorkerThread() {
		List aliveWorkerThreads = new ArrayList();
		for (Iterator iter = workerThreadList.iterator(); iter.hasNext();) {
			Thread workerThread = (Thread) iter.next();
			if(workerThread.isAlive()) {
				aliveWorkerThreads.add(workerThread);
			}
		}
		workerThreadList=aliveWorkerThreads;
	}
}
