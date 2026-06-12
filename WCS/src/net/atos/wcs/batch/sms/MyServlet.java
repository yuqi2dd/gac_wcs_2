package net.atos.wcs.batch.sms;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * 
 * @author wjh
 * 
 */
public class MyServlet extends HttpServlet {

	private static final Log logger = LogFactory.getLog(MyServlet.class);
	private static final long serialVersionUID = 1L;
	private SmsAutoSendThread smsAutoSendThread;

	public MyServlet() {
	}

	public void init() {
		if (smsAutoSendThread == null) {
			logger.info("servlet加载线程开始");
			smsAutoSendThread = new SmsAutoSendThread();
			smsAutoSendThread.start();
		}
	}

	public void doGet(HttpServletRequest httpservletrequest,
			HttpServletResponse httpservletresponse) throws ServletException,
			IOException {
	}

	public void destory() {
		try {
			logger.info("servlet加载线程结束");
			if (smsAutoSendThread != null) {
				smsAutoSendThread.setLive(false);
				smsAutoSendThread.join();
			}
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}