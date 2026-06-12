package workbench.functions.message.web;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.atos.wcs.app.common.utils.PushMessageUtil;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.Message;
import workbench.entities.generated.MessageReply;
import workbench.entities.generated.Position;
import workbench.entities.generated.RoleModel;
import workbench.entities.generated.User;
import workbench.entities.generated.MessageReceiver;
import workbench.entities.generated.UserPosition;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.message.MessageManager;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

/**
 * 消息系统的Web接口 operation可以是 peek - 简单的得到当前unread消息数, retrieve - 取消息, listall -
 * 查看所有消息
 * 
 * @author Tao Rong
 * 
 */

public class MessageWebAction extends DaoWebAction {

	// final UserService userInfoService =
	// (UserService) getBean("userInfoService");
	private MessageManager messageManager = null;
	private static final String SHIELD_MEG_POS = "SHIELD_MEG_POS";

	public Object actDelete() {
		List delMsgList = request("messageID").listValue();
		if (delMsgList == null)
			return finish();
		SQL sql = SQL.begin().sql("delete from SM_MESSAGE_RECEIVER where RECEIVER_ID='"+this.getUserId()+"'").sql("and MSG_ID").in(delMsgList).end();
		JdbcTemplateEx.getInstance().update(sql);
		
		
		for(Object delMsgId : delMsgList){
			sql = SQL.begin().sql("select count(*) from SM_MESSAGE_RECEIVER where MSG_ID="+Integer.parseInt((String)delMsgId)).end();
			int count = JdbcTemplateEx.getInstance().findInt(sql);
			if(count<=0){
				sql = SQL.begin().sql("delete from SM_MESSAGE where MESSAGE_ID="+Integer.parseInt((String)delMsgId)).end();
				JdbcTemplateEx.getInstance().update(sql);
			}
		}
//		SQL hql = SQL.begin().sql("delete from MessageReceiver where receiver.userId=?",this.getUserId()).end();
//		HibernateTemplateEx.getInstance().executeUpdate(hql);
		return actMessage();
	}

	public MessageManager getMessageManager() {
		messageManager = (MessageManager) BeanLoader.getBean("messageManager");
		return messageManager;
	}

	public void loadMessage() {
		messageManager.loadMessages();
	}

	public Object actMessage() {
		getMessageManager();
		loadMessage();
		String operation = request("operation").stripedStringValue();
		if (operation == null)
			operation = "peek";
		setTransientVar("operation", operation);
		User user = null;
		try {
			user = (User) EntityManager.get(User.class, getUserId());
		} catch (Exception e) {
			// 这里可能是session失效了还在连接
			// 简单的处理是返回stop的信号让浏览器不再连接
			setTransientVar("count", "0");
			return success();
		}
		if ("peek".equals(operation)) {
			int count = messageManager.getUnreadMessageCount(user);
			setTransientVar("count", new Integer(count));

		} else if ("listall".equals(operation) || "retrieve".equals(operation)) {
			Collection msgReceivers = messageManager.getAllMessagesForUser(user);
			List msgReceiversList = new ArrayList(msgReceivers);
			if (msgReceiversList != null && msgReceiversList.size() > 1)
				Collections.sort(msgReceiversList, new Comparator() {
					public int compare(Object o1, Object o2) {
						MessageReceiver m1 = (MessageReceiver) o1;
						MessageReceiver m2 = (MessageReceiver) o2;
						return m2.getMsg().getCreateTime().compareTo(m1.getMsg().getCreateTime());
					}
				});
			setTransientVar("messages", msgReceivers);

		}
		// return forward("/base/general/message/MessageList.jsp");
		return success();
	}
	//Query
	public Object actQuerySend(){
		String sender = getUserId();
		String yes="Y";
		SQL sql = SQL.begin().sql("select o from MessageReceiver o where o.receiver = ? and o.isSender = ? ",sender,yes).sql(" order by o.msg desc").end();
		this.makePager(sql);
		return success();
	}

	public Object actQueryReceive(){
		String receiver=getUserId();
		SQL sql = SQL.begin().sql("select o from MessageReceiver o where o.receiver = ? and o.isSender = null ",receiver).sql(" order by o.msg desc").end();
		this.makePager(sql);
		return success();
	}
	//QueryNewMessage
	public Object actQueryNewMessage(){
		String receiver=getUserId();
		String sql="from MessageReceiver where receiver = ? and isSender = null and msgRead = 'N'";
		List<MessageReceiver> newmes=HibernateTemplateEx.getInstance().find(sql, receiver);
		int size=newmes.size();
		//System.out.println(size);
		this.setTransientVar("ajaxString", size);
		return success();
	}
	//ReplyAdd
	public Object actReplyAdd(){
		Integer messageId=request("messageId").intValue();
		String  replyBody=request("replyBody").stringValue();
		Message message=(Message)EntityManager.get(Message.class, messageId);
		MessageReply messageReply = new MessageReply();
		messageReply.setMessage(message);
		messageReply.setReplier((User)EntityManager.get(User.class, getUserId()));
		messageReply.setReplyBody(replyBody);
		messageReply.setReplyTime(DateUtils.getSysTimestamp());
		HibernateTemplateEx.getInstance().save(messageReply);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewDetail();
	}
	//
	/*public Object actQueryNewReplyAdd(){
		String userId=getUserId();
		
	}*/
	//ViewDetail
	public Object actViewDetail(){
		Integer messageId=request("messageId").intValue();
		Integer receiveId=request("receiId").intValue();
		Message message = (Message)EntityManager.get(Message.class, messageId);
		//修复漏洞：张三登录后可查看任何人的消息，改为只能查看有发给自己的消息	by wusj 2024-6
		Set<MessageReceiver> receivers = message.getReceivers();
		boolean illegal = true;
		for(Iterator it=receivers.iterator();it.hasNext();){
			MessageReceiver tempRec = (MessageReceiver)it.next();
			if(getUserId().equals(tempRec.getReceiver().getUserId())){
				illegal = false;
			}
		}
		if(illegal){
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[消息]</font></b>");
				throw Exceptions.code("越权访问-[消息]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}

		if(receiveId != null){
			MessageReceiver receive=(MessageReceiver) EntityManager.get(MessageReceiver.class,receiveId);
			if(receive != null )
				if(receive.getMsgRead().equals("N")){
					receive.setMsgRead("Y");
					HibernateTemplateEx.getInstance().update(receive);}
		}
		
		// 如果该消息是此用户创建，设置回复的消息为已读
		SQL sqlUpdateReply= SQL.begin().sql("update SM_MESSAGE_REPLY set mread='Y' where message_id=? and exists (select message_id from SM_MESSAGE where message_id=? and sender_id=?)",messageId, messageId, this.getUserId()).end();
		JdbcTemplateEx.getInstance().update(sqlUpdateReply);

		SQL sql = SQL.begin().sql("select o from MessageReply o where o.message = ? ",message).sql(" order by o.replyTime ").end();
		this.makePager(sql);
		this.setTransientVar("messages", message);
		
		return success();
	}
	//SendRemove
	public Object actRemoveSend(){
		Integer messageId=request("messageId").intValue();
		Message message = (Message)EntityManager.get(Message.class, messageId);
		if(!this.getUserId().equals(message.getSender().getUserId())){
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[消息]</font></b>");
				throw Exceptions.code("越权访问-[消息]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}
		List<MessageReceiver> Mlist0 =HibernateTemplateEx.getInstance().find("from MessageReceiver where msg = ? and isSender = 'Y' ", message);
		HibernateTemplateEx.getInstance().delete(Mlist0.get(0));
		List<MessageReceiver> Mlist1 =HibernateTemplateEx.getInstance().find("from MessageReceiver where msg = ?", message);
		if(Mlist1.size() == 0){
			List<MessageReply> Mlist2 = HibernateTemplateEx.getInstance().find("from MessageReply where message = ?", message);
			HibernateTemplateEx.getInstance().deleteAll(Mlist2);
			HibernateTemplateEx.getInstance().delete(message);
		}
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actQuerySend();
	}
	//RemoveReply
	public Object actRemoveReply(){
		Integer replyId=request("replyId").intValue();
		Integer messageId=request("messageId").intValue();
		Message message = (Message)EntityManager.get(Message.class, messageId);
		MessageReply reply = (MessageReply)EntityManager.get(MessageReply.class, replyId);
		if(!this.getUserId().equals(reply.getReplier().getUserId()) && !this.getUserId().equals(message.getSender().getUserId())){
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[消息]</font></b>");
				throw Exceptions.code("越权访问-[消息]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}
		HibernateTemplateEx.getInstance().delete(reply);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actViewDetail();
	}
	//RemoveReceiv
	public Object actRemoveReceiv(){
		Integer messageId=request("messageId").intValue();
		Integer receiveId=request("receiveId").intValue();
		this.delReceiv(messageId, receiveId);
		return this.actQueryReceive();
	}

	public Object actBatchRemoveReceiv(){
		String mrIds = request("mrIds").stringValue();
		for(String mrId : mrIds.split(",")){
			MessageReceiver receive=(MessageReceiver) EntityManager.get(MessageReceiver.class, Integer.parseInt(mrId));
			this.delReceiv(receive.getMsg().getMessageId(), Integer.parseInt(mrId));
		}

		return this.actQueryReceive();
	}

	private void delReceiv(Integer messageId, Integer mrId){
		Message message = (Message)EntityManager.get(Message.class, messageId);

		MessageReceiver receive=(MessageReceiver) EntityManager.get(MessageReceiver.class, mrId);
		if(!this.getUserId().equals(receive.getReceiver().getUserId())){
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[消息]</font></b>");
				throw Exceptions.code("越权访问-[消息]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}
		HibernateTemplateEx.getInstance().delete(receive);
		List<MessageReceiver> Mlist1 =HibernateTemplateEx.getInstance().find("from MessageReceiver where msg = ?", message);
		if(Mlist1.size() == 0){
			List<MessageReply> Mlist2 = HibernateTemplateEx.getInstance().find("from MessageReply where message = ?", message);
			HibernateTemplateEx.getInstance().deleteAll(Mlist2);
			HibernateTemplateEx.getInstance().delete(message);
		}

		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
	}

	private void saveMessage() {
		// TODO Auto-generated method stub
		String userId = getUserId();
		String title = request("title").stripedStringValue();
		String body = request("body").stripedStringValue();
		String consumerType = request("consumerType").stripedStringValue();
		String[] receiverIds = new String[0];
		
		String isPushMessage=request("isPushMessage").stripedStringValue();//是否推送消息的标识
		
		if (consumerType.equals(CaseConstants.TYPE_TO_POSITION)){
			String[] selectedPositionIds = request("positions").stringArrayValue();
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
		else
			receiverIds = request("users").stringArrayValue();
		
		Set<String> uniqueReceiverIds = new HashSet<String>();
		for(String receiverId : receiverIds)
			uniqueReceiverIds.add(receiverId);

		String senderId = getUserId();
		User user = (User) EntityManager.get(User.class, userId);
		Message m = new Message();
		m.setMessageTitle(title);
		m.setSender(user);
		m.setMessageBody(body);
		m.setCreateTime(DateUtils.getSysTimestamp());
		m.setIsPush(isPushMessage);
		
		//推送消息
		try{
			if("Y".equals(isPushMessage)){
				PushMessageUtil.sendPush(uniqueReceiverIds, body);
			}
		}catch(Exception ex){
			logger.error("",ex);
			throw Exceptions.code("推送消息异常！");
		}finally{
			MessageManager.getInstance().insertMessage(senderId, uniqueReceiverIds,m);
		}
	}
	

	public Object actAdd(){
		@SuppressWarnings("unused")
		String userId = getUserId();
		saveMessage();
		setParams();
		//setTransientVar("result", "success");
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return this.actQuerySend();
	}

	public Object actPreAdd() {
		setParams();
		return success();
	}
	public void setParams() {
		String userId = getUserId();
		Set availablePositions = getManagedPositions(userId);
		Set users = getManagedUsers(availablePositions);
		setTransientVar("positions", availablePositions);
		setTransientVar("users", users);
	}
	private Set getManagedPositions(String userId) {
		User user = (User) EntityManager.get(User.class, userId);
		Set positionSet = user.getPositions();
		Set allPositionSet = new HashSet();
		Iterator it = positionSet.iterator();
		while (it.hasNext()) {
			Position position = (Position) it.next();
			String sheldPositions = SysParamHandler.getInstance().getParamValue(SHIELD_MEG_POS);
			String[] sheldPosArray = sheldPositions.split(",");
			Boolean blockedPositionId = false;
			//检查其父岗位是否存在于消息屏蔽父岗位里面,如果在,则屏蔽其同级岗位
			String parentPositionId = position.getParentPosition().getPositionId();
			Set iterPositions = null;
			for(String positionTemp:sheldPosArray){
				if(positionTemp.equals(parentPositionId)){
					blockedPositionId = true;
				}
			}
			if(blockedPositionId && "Y".equals(position.getIsOutsource())){
			//除消息岗位外,不能通知同级职位,只能通知下级职位,满足外包公司不能互相发送信息需求,通过是否外包公司岗位	职位字段判别
			iterPositions =	position.getChildrenPositions();
			} else{
			//获取同级岗位,并取得它们的子岗位
			iterPositions = position.getParentPosition().getChildrenPositions();
			}
			Iterator itParall = iterPositions.iterator();
			while(itParall.hasNext()){
			Position parallPostion = (Position) itParall.next();
			allPositionSet.add(parallPostion);
			addPositions(allPositionSet, parallPostion);
			}
		}
		return allPositionSet;
	}

	private Set getManagedUsers(Collection positions) {
		Set users = new HashSet();
		for (Iterator it = positions.iterator(); it.hasNext();) {
			Position p = (Position) it.next();
			users.addAll(p.getUsers());
		}
		return users;
	}
	private void addPositions(Set set, Position position) {
		Iterator iter = position.getChildrenPositions().iterator();
		
		while (iter.hasNext()) {
			Position childPosition = (Position) iter.next();

			if (!childPosition.getPositionId().equals(
					childPosition.getParentPosition().getPositionId())) {
				set.add(childPosition);
				addPositions(set, childPosition);
			}
		}
	}

	/*
	 * public ActionForward execute(ActionMapping mapping, ActionForm form,
	 * HttpServletRequest request, HttpServletResponse response) throws
	 * Exception { String operation = request.getParameter("operation"); if
	 * (operation == null) operation = "peek";
	 * request.setAttribute("operation",operation); User user = null; try{ user =
	 * (User) EntityManager.get(User.class,getUserId()); }catch(Exception e){
	 * //这里可能是session失效了还在连接 //简单的处理是返回stop的信号让浏览器不再连接
	 * request.setAttribute("count",new Integer(-1)); //return success(); return
	 * new ActionForward("/WEB-INF/jsp/struts/default/Message.jsp"); }
	 * if("peek".equals(operation)) { int count =
	 * messageManager.getUnreadMessageCount(user);
	 * request.setAttribute("count",new Integer(count)); return new
	 * ActionForward("/WEB-INF/jsp/struts/default/Message.jsp"); } else
	 * if("retrieve".equals(operation)) { Collection messages =
	 * messageManager.retrieveUnreadMessages(user);
	 * request.setAttribute("messages",messages); } else
	 * if("listall".equals(operation)) { Collection messages =
	 * messageManager.getAllMessagesForUser(user);
	 * request.setAttribute("messages",messages); } return new
	 * ActionForward("/WEB-INF/jsp/struts/default/MessageList.jsp"); }
	 */
	
	
}
