package workbench.apps.cc.functions.infmodule.message;

import java.util.Properties;

import javax.jms.DeliveryMode;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.Queue;
import javax.jms.QueueConnection;
import javax.jms.QueueConnectionFactory;
import javax.jms.QueueSender;
import javax.jms.QueueSession;
import javax.jms.Session;
import javax.jms.TextMessage;
import javax.jms.Topic;
import javax.jms.TopicConnection;
import javax.jms.TopicConnectionFactory;
import javax.jms.TopicPublisher;
import javax.jms.TopicSession;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import org.apache.log4j.Logger;

/**
 * <p>
 * Title: 消息发送帮助类
 * </p>
 * <p>
 * Description:
 * <p>
 * 创建MsgSenderHelper类，并调用其功能方法。
 * <p>
 * 例如：
 * <p>
 * MsgSenderHelper msh = new MsgSenderHelper("myQueue",
 * MsgSenderHelper.QUEUE_TYPE);
 * <p>
 * TextMessage tm = msh.getSession().createTextMessage();
 * <p>
 * ......
 * <p>
 * ......
 * <p>
 * msh.sendMsg(tm);
 * <p>
 * 注意：
 * <p>
 * 若捕获异常，则调用 msh.release()方法，断开连接，重试。
 * <p>
 * Copyright: Copyright (c) 2002
 * </p>
 * <p>
 * Company:
 * </p>
 * 
 * @author
 * @version 1.0
 */
public class MsgSenderHelper {

	private static Logger log = Logger.getLogger(MsgSenderHelper.class);

	private boolean m_isQueue;

	private Queue m_queue;

	private QueueSession qs;

	private static QueueConnection m_queueConnection = null;

	private Topic m_topic;

	private TopicSession ts;

	private static TopicConnection m_topicConnection = null;

	private static String LOCAL_URL = "t3://localhost:7001";

	public final static boolean QUEUE_TYPE = true;// 消息类型：队列（Queue）

	public final static boolean TOPIC_TYPE = false;// 消息类型：主题（Topic）

	/**
	 * 设置WLSERVER的URL
	 * 
	 * @param forUrl
	 *            URL地址
	 */
	public static void setWLUrl(String forUrl) {
		LOCAL_URL = forUrl;
	}

	/**
	 * 取得WLSERVER的上下文
	 * 
	 * @param WLSERVER
	 *            url
	 * @return 上下文
	 * @throws NamingException
	 *             无法取得上下文
	 */
	private static Context getInitialContext(String url) throws NamingException {
		String m_url;
		if (url != null) {
			m_url = url;
		} else {
			m_url = LOCAL_URL;
		}
		// Get an InitialContext
		Properties h = new Properties();
		h.put(Context.INITIAL_CONTEXT_FACTORY,
				"weblogic.jndi.WLInitialContextFactory");
		h.put(Context.PROVIDER_URL, m_url);
		return new InitialContext(h);

	}

	public MsgSenderHelper() {

	}

	/**
	 * @param forServerUrl
	 *            SERVER的URL
	 * @param JndiName
	 *            消息队列或主题的名字
	 * @param jms_type
	 *            消息的类型（Queue或Topic）
	 * @throws NamingException
	 * @throws JMSException
	 */
	public MsgSenderHelper(String forServerUrl, String JndiName,
			boolean jms_type) throws NamingException, JMSException {
		Context ctx = this.getInitialContext(forServerUrl);
		String ConnFactory = "jmsconnfactory";
		m_isQueue = jms_type;
		if (m_isQueue) {
			if (m_queueConnection == null) {
				QueueConnectionFactory cf = (QueueConnectionFactory) ctx
						.lookup(ConnFactory);
				m_queueConnection = cf.createQueueConnection();
			}
			qs = m_queueConnection.createQueueSession(false, // non
					// transacted
					Session.AUTO_ACKNOWLEDGE);
			m_queue = (Queue) ctx.lookup(JndiName);
		} else {
			if (m_topicConnection == null) {
				TopicConnectionFactory cf = (TopicConnectionFactory) ctx
						.lookup(ConnFactory);
				m_topicConnection = cf.createTopicConnection();
			}
			ts = m_topicConnection.createTopicSession(false, // non
					// transacted
					Session.AUTO_ACKNOWLEDGE);
			m_topic = (Topic) ctx.lookup(JndiName);
		}
	}

	/**
	 * @param JndiName
	 *            消息队列或主题的名字
	 * @param jms_type
	 *            消息的类型（Queue或Topic）
	 * @throws NamingException
	 * @throws JMSException
	 */
	public MsgSenderHelper(String JndiName, boolean jms_type)
			throws NamingException, JMSException {
		this(null, JndiName, jms_type);
	}

	/**
	 * 获取Session对象，用于创建消息
	 * 
	 * @return Session 对象
	 */
	public Session getSession() {
		if (m_isQueue)
			return qs;
		else
			return ts;
	}

	/**
	 * 发送持久化的消息
	 * 
	 * @param msg
	 *            发送的消息
	 * @throws NamingException
	 *             命名异常
	 * @throws JMSException
	 *             JMS异常
	 */
	public void sendPersistentMsg(Message msg) throws NamingException,
			JMSException {
		if (m_isQueue) {
			QueueSender qsender = qs.createSender(m_queue);
			qsender.send(msg, DeliveryMode.PERSISTENT, 4, 0);
		} else {
			TopicPublisher sender = ts.createPublisher(m_topic);
			sender.publish(msg, DeliveryMode.PERSISTENT, 4, 0);
		}
	}

	/**
	 * 发送非持久化的消息
	 * 
	 * @param msg
	 *            发送的消息
	 * @throws NamingException
	 *             命名异常
	 * @throws JMSException
	 *             JMS异常
	 */
	public void sendMsg(Message msg) throws NamingException, JMSException {
		if (m_isQueue) {
			QueueSender qsender = qs.createSender(m_queue);
			qsender.send(msg);
		} else {
			TopicPublisher sender = ts.createPublisher(m_topic);
			sender.publish(msg);
		}
	}

	/*
	 * public void sendMsg(Message forMsg,String forUrl,String forJndi,boolean
	 * forType) throws Exception{ }
	 */
	/**
	 * 释放资源，当发生异常时。
	 * 
	 * @throws JMSException
	 */
	public void release() throws JMSException {
		m_queue = null;
		if (qs != null) {
			qs.close();
			qs = null;
		}
		if (m_queueConnection != null) {
			m_queueConnection.close();
			m_queueConnection = null;
		}
		m_topic = null;
		if (ts != null) {
			ts.close();
			ts = null;
		}
		if (m_topicConnection != null) {
			m_topicConnection.close();
			m_topicConnection = null;
		}
	}

	public static void toBeDel(String[] args) {
		// String s = "Test JMS Message";
		try {
			MsgSenderHelper msh = new MsgSenderHelper("myjmsqueue",
					MsgSenderHelper.QUEUE_TYPE);

			TextMessage tm = msh.getSession().createTextMessage();
			tm.setText("hello world!");
			msh.sendMsg(tm);
			msh.sendMsg(tm);
			msh.sendMsg(tm);
			msh.sendMsg(tm);
			msh.sendMsg(tm);
			log.info("msg client has sent a message:" + tm.getText());
			msh.release();
		} catch (Exception e) {
			System.out.println("Exception: " + e.getMessage());
			e.printStackTrace();
		}
	}
}