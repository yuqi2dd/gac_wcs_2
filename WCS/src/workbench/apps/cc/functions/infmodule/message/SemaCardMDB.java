package workbench.apps.cc.functions.infmodule.message;

import java.io.ByteArrayOutputStream;

import javax.ejb.EJBException;
import javax.ejb.MessageDrivenBean;
import javax.ejb.MessageDrivenContext;
import javax.jms.BytesMessage;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;

import org.apache.log4j.Logger;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.infmodule.message.Decoder;
import workbench.functions.infmodule.message.KeyBuilder;

/**
 * XDoclet-based Message Driven entity bean.
 * 
 * To generate EJB related classes using XDoclet: - Add Standard EJB module to
 * XDoclet project properties - Customize XDoclet configuration - Run XDoclet
 * 
 * Below are the xdoclet-related tags needed for this EJB.
 * 
 * @ejb.bean name="SemaCardMDB" display-name="Name for SemaCardMDB"
 *           description="Description for SemaCardMDB"
 *           destination-type="javax.jms.Queue"
 *           acknowledge-mode="Auto-acknowledge"
 */
public class SemaCardMDB implements MessageDrivenBean, MessageListener {
	private Logger log = Logger.getLogger(this.getClass());

	/** The MessageDrivenContext */
	private MessageDrivenContext context;

	public SemaCardMDB() {
		super();
		// TODO Auto-generated constructor stub
	}

	/**
	 * Set the associated context. The container calls this method after the
	 * instance creation. <br>
	 * 
	 * The enterprise bean instance should store the reference to the context
	 * object in an instance variable. <br>
	 * 
	 * This method is called with no transaction context.
	 * 
	 * @param newContext
	 *            A MessageDrivenContext interface for the instance.
	 * 
	 * @throws EJBException
	 *             Thrown by the method to indicate a failure caused by a
	 *             system-level error.
	 */
	public void setMessageDrivenContext(MessageDrivenContext newContext)
			throws EJBException {
		context = newContext;
	}

	public void ejbRemove() throws EJBException {
		// TODO Auto-generated method stub

	}

	public void onMessage(Message arg0) {
		// TODO Auto-generated method stub
		String msgText = "";
		// double msgKey = 0.0;
		byte[] data = null;
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		/**
		 * 可以借用一个MDB实现收发，通过在Msg中增加分类属性可以方便的区分该消息是发送给SemaCard还是从SemaCard返回的
		 * 或者，用两个MDB来分别实现收发，分别监听两个JMS Destination
		 */

		/**
		 * 如果用第一种方式的话： if
		 * (arg0.getIntProperty("ToSemaCard")==1)//代表本条消息是发送给SemaCard的 { //do
		 * the send to semacard logic, generate a key to name a msg //Call
		 * socketConn.toSemaCard(); } else//从SemaCard返回的消息 { //do the receive
		 * logic, use the unique key to recognize the client session handler and
		 * return back to client. //需要再仔细考虑一下对返回消息的处理，是否可以做成同步的？？？
		 * 异步的更具体的实现方式？？？？ }
		 */

		try {
			if (arg0 instanceof TextMessage) {
				msgText = ((TextMessage) arg0).getText();
			} else if (arg0 instanceof BytesMessage) {
				msgText = arg0.toString();
				// BytesMessage bm = (BytesMessage) arg0;
				// bodylength = bm.getBodyLength();
				// data = new byte[(int) bodylength];
				// for FileTransferTest
				// System.out.println(bodylength);
				BytesMessage bm = (BytesMessage) arg0;
				byte[] b = new byte[4096];
				int l;
				while ((l = (bm.readBytes(b))) != -1) {
					bos.write(b, 0, l);
					log.info("current package length" + String.valueOf(l));
				}
				data = bos.toByteArray();
			}
			// msgKey = arg0.getDoubleProperty("msgkey");
			if ((arg0.getIntProperty("ToSemaCard")) == 1) {
				// socketConn.toSemaCard();向SemaCard发送请求报文
				// TestSemaCardReturn.msgKey=arg0.getDoubleProperty("msgkey");
				// log.info("TestSemaCardReturn.msgKey=" +
				// TestSemaCardReturn.msgKey);
				byte[] netPackage = new byte[bos.size() + 8];
				//add package length at the begining of the bytearray
				System.arraycopy(Decoder.a2eStringtoByteArray(KeyBuilder
						.formatNumberL(8, data.length)), 0, netPackage, 0, 8);
				System.arraycopy(data, 0, netPackage, 8, data.length);
				if(!SocketHelper.getInstance().send(netPackage))
					throw Exceptions.code("socketHelper_is_unavailable");
			} else// 返回报文
			{
				// 发送WCS前台
				if (arg0 instanceof BytesMessage) {
					String s = ((BytesMessage) arg0)
							.getStringProperty("msgkey");
					QueryWorkingArea.msgMap.put(s.trim(), data);
				} else if (arg0 instanceof TextMessage) {
					String s = ((TextMessage) arg0).getStringProperty("msgkey");
					QueryWorkingArea.msgMap.put(s.trim(), msgText);
				}
				// for FileTransferTest
				log.info(String.valueOf(data.length));
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		// log.info("SemaCardMDB has recerived a msg: msgKey=" + msgKey
		// + ",msgbody=" + msgText);

	}

	/**
	 * An ejbCreate method as required by the EJB specification.
	 * 
	 * The container calls the instance?s <code>ejbCreate</code> method
	 * immediately after instantiation.
	 * 
	 * @ejb.create-method
	 */
	public void ejbCreate() {
	}

}
