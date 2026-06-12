package net.atos.wcs.app.message.web;

import java.util.HashMap;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.MessageReceiver;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;

@SuppressWarnings({"unchecked","rawtypes"})
public class MessageWebAction extends AppWebAction{
	
	/**
	 * 查询该用户所有消息
	 * */
	public Object actQueryReceive(){
		
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String receiver=request("receiver").stringValue();;
			String jsUserId = this.getUserId();
			if(!jsUserId.equals(receiver)){
				throw new Exception("not User");
			}
			SQL sql = SQL.begin().sql("select  r.message_id messageId,r.MR_ID receiId,r.MREAD, m.message_title title,m.MESSAGE_BODY body,m.SENDER_ID senderId,m.create_time createTime  from SM_MESSAGE_RECEIVER r , SM_MESSAGE m where r.message_id = m.message_id and r.receiver_id = ? and r.is_Sender is null and m.message_title = '费用减免审批同步结果' ",receiver).sql("  order by m.create_time desc").end();
			JsonPager pager = pager(sql);
			result.put("pager", pager);
			result.put("state", "001");
		}
		catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * 查询该用户最新3条消息，用于展示在APP主页
	 * */
	public Object actQueryByRow(){
		
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String receiver=request("receiver").stringValue();
			String jsUserId = this.getUserId();
			if(!jsUserId.equals(receiver)){
				throw new Exception("not User");
			}
			SQL sql = SQL.begin().sql("select * from (select  r.message_id messageId,r.MR_ID receiId,r.MREAD, m.message_title title,m.MESSAGE_BODY body,m.SENDER_ID senderId,m.create_time createTime from SM_MESSAGE_RECEIVER r , SM_MESSAGE m where r.message_id = m.message_id and  r.is_Sender  is null   and r.receiver_id = ?  and m.message_title = '费用减免审批同步结果' order by m.create_time desc ) where rownum<=3",receiver).end();
			//JsonPager pager = pager(sql);
			List newmes= JdbcTemplateEx.getInstance().find(sql);
			result.put("messageList", newmes);
			result.put("state", "001");
		}
		catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
	
		paraseJsonDateFormatDefault(result);
		return success();
	}
	//查询新消息 个数
	public Object actQueryNewMessage(){
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String receiver=request("receiver").stringValue();;
			String sql="from MessageReceiver where receiver = ? and isSender = null and msgRead = 'N'";
			List<MessageReceiver> newmes=HibernateTemplateEx.getInstance().find(sql, receiver);
			int size=newmes.size();
			this.setTransientVar("ajaxString", size);
			result.put("state", "001");
		}
		catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	//
	@Override
	public Object actViewDetail(){
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			Integer messageId=request("messageId").intValue();
			Integer receiveId=request("receiId").intValue();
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
			
//			Message message = (Message)EntityManager.get(Message.class, messageId);
//			SQL sql = SQL.begin().sql("select o from MessageReply o where o.message = ? ",message).sql(" order by o.replyTime ").end();
//			this.makePager(sql);
//			this.setTransientVar("messages", message);
			result.put("state", "001");
		}
		catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}

}
