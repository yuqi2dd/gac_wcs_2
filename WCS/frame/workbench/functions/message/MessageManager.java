package workbench.functions.message;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.log4j.Logger;
import org.springframework.context.ApplicationContext;

import com.atos.batch.ApplicationInstance;
import net.atos.wcs.CommonUtils;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.entities.generated.MessageReceiver;
import workbench.exceptions.global.exceptions.OperationExecutionException;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.DateUtils;

public class MessageManager {
	private static PositionHandler positionHandler;

	private static MessageHandler messageHandler;
	
	private static Logger logger = Logger.getLogger(MessageManager.class);
	

	Map<String,Set<MessageReceiver>> usersMessages = new HashMap<String,Set<MessageReceiver>>();

//	Hashtable positionsMessages = new Hashtable();

	Hashtable readerInfos = new Hashtable();

	Hashtable usersAndPositions = new Hashtable();

	boolean loaded = false;

	public static MessageManager getInstance() {
		if (CommonUtils.isWebApp()) {
			if (BeanLoader.containsBean(MessageManager.class)) {
				return (MessageManager) BeanLoader.getBean(MessageManager.class);
			} else {
				return new MessageManager();
			}
		}
		else{
			ApplicationContext ctx = ApplicationInstance
					.getApplicationContextInstance();
			return (MessageManager) ctx.getBean("messageManager");
		}
	}

	public static MessageHandler getMessageHandler() {
		if (messageHandler == null) {
			messageHandler = (MessageHandler) BeanLoader
					.getBean("messageHandler");
		}
		return messageHandler;
	}

	public void loadMessages() {
		if (loaded)
			return;
		// 找到所有未读的消息
		List unreadMessageReceivers = messageHandler.findAllUnread();
		for (Object unread : unreadMessageReceivers) {
			addMessage((MessageReceiver)unread);
		}
		loaded = true;
	}

	List getPositionIds(User user) {
		if (usersAndPositions.containsKey(user.getUserId())) {
			return (List) usersAndPositions.get(user.getUserId());
		} else {
			Set positions = user.getPositions();
			List positionIds = new LinkedList();
			for (Iterator it = positions.iterator(); it.hasNext();) {
				Position position = (Position) it.next();
				positionIds.add(position.getPositionId());
			}
			usersAndPositions.put(user.getUserId(), positionIds);
			return positionIds;
		}
	}

	// 客户端定时轮询，返回当前用户的消息数量
	public int getUnreadMessageCount(User user) {
		String userId = user.getUserId();
		if (usersMessages.containsKey(userId)) {
			return ((Set<MessageReceiver>) usersMessages.get(userId)).size();	
		}
		else return 0;

	}

	// 将未读消息从内存中删除,并修改标记mRead
	public void retrieveUnreadMessages(User user) {
		String userId = user.getUserId();
		
		if(usersMessages.containsKey(userId)){
			Set<MessageReceiver> msgReceivers = usersMessages.get(userId);
			for(MessageReceiver msgReceiver: msgReceivers){
				msgReceiver.setMsgRead(CaseConstants.READ_YES);
				try {
					EntityManager.getInstance().saveOrUpdate(msgReceiver);
				} catch (OperationExecutionException e) {
					e.printStackTrace();
				}
			}
		}
		
		usersMessages.remove(userId);
	}

	// 列出所有消息
	public Collection getAllMessagesForUser(User user) {
		retrieveUnreadMessages(user);
		return messageHandler.findForUser(user);
	}

	/**
	 * 新加一条消息和发送记录，即: 
	 * 		1.将消息插入SM_MESSAGE，将发送记录插入SM_MESSAGE_USER
	 * 		2.调用addMessages()
	 * modified by likun 2010-09-01
	 * @param msg
	 */
	public void insertMessage(String senderId, Set<String> receiverIds,Message msg) {
		/**
		try {
			EntityManager.getInstance().save(msg);
		} catch (OperationExecutionException e) {

			e.printStackTrace();
			return;
		}
		*/
		for(String receiverId : receiverIds){
			
			MessageReceiver msgReceiver = new MessageReceiver();
			//msgReceiver.setSender((User) EntityManager.get(User.class, senderId));
			msgReceiver.setReceiver((User) EntityManager.get(User.class, receiverId));
			msgReceiver.setMsg(msg);
			msgReceiver.setMsgRead(CaseConstants.READ_NO);
			try {
				EntityManager.getInstance().save(msgReceiver);
			} catch (OperationExecutionException e) {
				logger.error("",e);
				return;
			}
			addMessage(msgReceiver);
		}
		MessageReceiver self = new MessageReceiver();
		self.setReceiver((User) EntityManager.get(User.class, senderId));
		self.setMsg(msg);
		self.setIsSender("Y");
		try {
			EntityManager.getInstance().save(self);
		} catch (OperationExecutionException e) {
			logger.error("",e);
			return;
		}
		addMessage(self);
	}

	/**
	 * 往内存中加入一条消息,不写数据库!!
	 * 
	 * @param msg
	 */
	public void addMessage(MessageReceiver msgReceiver) {
		String receiverId = msgReceiver.getReceiver().getUserId();
	
			if (usersMessages.containsKey(receiverId)) {
				Set<MessageReceiver> msgReceivers = usersMessages.get(receiverId);
				msgReceivers.add(msgReceiver);
			} else {
				Set<MessageReceiver> msgReceivers = new HashSet<MessageReceiver>();
				msgReceivers.add(msgReceiver);
				usersMessages.put(receiverId, msgReceivers);
				
			}
		

	}

	/**
	 * 保存消息
	 * @param sendUserId
	 * @param title
	 * @param body
	 * @param consumerType
	 * @param positionIds
	 * @param receiverIds
	 */
	public int saveMessage(String sendUserId,String title,String body,String consumerType,String[] positionIds,String[] receiverIds) {
		
		if (consumerType.equals(CaseConstants.TYPE_TO_POSITION)){
			String[] selectedPositionIds = positionIds;
			Set selectedPositions = new HashSet();
			for(String positionId: selectedPositionIds){
				Position position = (Position) EntityManager.get(Position.class, positionId);
				selectedPositions.add(position);
			}
			Set users = getManagedUsers(selectedPositions);
			
			String[]userIds = new String[users.size()];
			int i=0;
			for(Object u: users){
				userIds[i++]=((User)u).getUserId();
			}
			receiverIds = userIds;
		}
		
		Set<String> uniqueReceiverIds = new HashSet<String>();
		for(String receiverId : receiverIds)
			uniqueReceiverIds.add(receiverId);

		User user = (User) EntityManager.get(User.class, sendUserId);
		Message m = new Message();
		m.setMessageTitle(title);
		m.setSender(user);
		m.setMessageBody(body);
		m.setCreateTime(DateUtils.getSysTimestamp());
		
		MessageManager.getInstance().insertMessage(sendUserId, uniqueReceiverIds,m);
		
		return m.getMessageId();
	}
	
	//根据系统参数获取短信发送岗位
	public String[] getSendPositions(String paramName){
		String[] sendPositions = null;
		SQL sql = SQL.begin().sql("select param_value from sm_system_param where isvalid = 'Y' and param_name = ? ",paramName).end();
		Map positionsMap = JdbcTemplateEx.getInstance().findFirst(sql);
		if(positionsMap != null){
			sendPositions =  positionsMap.get("param_value").toString().split(",");
		}
		
		
		return sendPositions;
	}
	
	public Set getManagedUsers(Collection positions) {
		Set users = new HashSet();
		for (Iterator it = positions.iterator(); it.hasNext();) {
			Position p = (Position) it.next();
			users.addAll(p.getUsers());
		}
		return users;
	}
	
	//////////////////////////////////////to be modified
	
	/**
	public void removeMessage(Message msg) {
		// check(msg);
		String consumer = msg.getConsumer();
		if (isToUser(msg)) {
			if (usersMessages.containsKey(consumer)) {
				Hashtable messages = (Hashtable) usersMessages.get(consumer);
				messages.remove(msg.getMessageId());
			}
		} else {
			if (positionsMessages.containsKey(consumer)) {
				Hashtable messages = (Hashtable) positionsMessages
						.get(consumer);
				messages.remove(msg.getMessageId());
				readerInfos.remove(msg.getMessageId());
			}
		}
	}
	
	*/

	public PositionHandler getPositionHandler() {
		return positionHandler;
	}

	public void setPositionHandler(PositionHandler position_Handler) {
		positionHandler = position_Handler;
	}

	/*boolean isToUser(Message msg) {
		if (CaseConstants.TYPE_TO_USER.equals(msg.getMtype())) {
			return true;
		} else if (CaseConstants.TYPE_TO_POSITION.equals(msg.getMtype())) {
			return false;
		} else
			throw new RuntimeException("the type has not been set.");
	}*/

	public void setMessageHandler(MessageHandler message_Handler) {
		messageHandler = message_Handler;
	}

	
	/**
	public void saveMessage(String procedureName, Exception ex) {

		String contentId = Long.toString(System.currentTimeMillis());
		String title = procedureName + " batch  error! Please check.";
		String body = ex.getMessage();
		String consumerType = "user";
		Message m = new Message();
		m.setContentId(contentId);
		m.setTitle(title);
		m.setBody(body);
		m.setMtype(consumerType);
		m.setConsumer("admin");
		// m.setCreateTime(new Timestamp(System.currentTimeMillis()));
		m.setCreateTime(DateUtils.getSysTimestamp());
		m.setSender(CaseConstants.SENDER_SYSTEM);
		addMessage(m);
		/*
		 * Connection conn = null; Statement stmt = null; try { DataSource
		 * datasource = (DataSource) BeanLoader .getBean(DataSource.class); conn =
		 * datasource.getConnection(); stmt = conn.createStatement(); String sql =
		 * "insert into
		 * cm_message(message_id,content_id,title,body,create_time,consumer,mtype,mread,expired,sender) " +
		 * "values('" + m.getMessageId() + "','" + m.getContentId() + "','" +
		 * m.getTitle() + "','" + m.getBody() + "',current TIMESTAMP,'" +
		 * m.getConsumer() + "','" + m.getConsumerType() + "','" + m.getRead() +
		 * "','" + m.getExpired() + "','" + m.getSender() + "' )";
		 * stmt.executeUpdate(sql); } catch (Exception e) { e.printStackTrace(); }
		 * finally { try { if (stmt != null) stmt.close(); if (conn != null)
		 * conn.close(); } catch (Exception e) { e.printStackTrace(); } }
		 */
	

//        }
	
	

}
