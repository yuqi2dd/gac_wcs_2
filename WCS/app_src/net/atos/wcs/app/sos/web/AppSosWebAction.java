package net.atos.wcs.app.sos.web;

import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.app.common.utils.PushMessageUtil;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.entity.wcsapp.AppSos;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;

public class AppSosWebAction extends AppWebAction {

	private int pushSosMessage(String msg){
		String[] positionsIds = MessageManager.getInstance().getSendPositions("SOS_MESSAGE");
		int messageId = 0;
		if(positionsIds!=null){
			// 向各个用户推送消息
			String[] selectedPositionIds = positionsIds;
			Set selectedPositions = new HashSet();
			for(String positionId: selectedPositionIds){
				Position position = (Position) EntityManager.get(Position.class, positionId);
				selectedPositions.add(position);
			}
			Set users = MessageManager.getInstance().getManagedUsers(selectedPositions);
			logger.info("user.size():"+users.size());
			for (Iterator<User> it = users.iterator(); it.hasNext();) {
				User u = it.next();
				try{
					String entityName = u.getUserId();
					PushMessageUtil.sendPushByUserId(entityName,msg);
					
				}catch(Exception e){
					logger.info("移动距离--推送消息失败");
					e.printStackTrace();
					continue;
				}finally{
	
				}
			}
			messageId = MessageManager.getInstance().saveMessage("SYSTEM", "SOS",msg, "position", positionsIds, null);
		}
		return messageId;
	}
	
	

	/**
	 * 发起SOS
	 * @return
	 */
	public Object actCreateSos(){
		String sosUserid = request("sosUserid").stringValue();
		String sosLoc = request("sosLoc").stringValue();
		Double sosLng = request("sosLng").doubleValue();
		Double sosLat = request("sosLat").doubleValue();
		Date currentTime = (Date) DateUtils.getBusinessDate(DateUtils.CASE_TYPE_ONE);
		
		//发起新的SOS，需取消本人原来发起的SOS，SOS只有一个是开启的
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			final AppSos sosInfo = new AppSos();
			sosInfo.setSosUserid(sosUserid);
			sosInfo.setSosLoc(sosLoc);
			sosInfo.setSosLng(sosLng);
			sosInfo.setSosLat(sosLat);
			sosInfo.setSosTime(currentTime);
			sosInfo.setStatus("Y");
			logger.info("开始SOS");
			
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					//取消本人已发起的SOS请求
//					SQL sql2 = SQL.begin().sql("update sm_message_receiver set mread = 'Y'  where (mread is null or mread  = 'N') and message_id in (select message_id from BD_APP_SOS where status = 'Y' and SOS_USERID = ? )",sosInfo.getSosUserid()).end();
//					JdbcTemplateEx.getInstance().update(sql2);
					SQL sql = SQL.begin().sql("update  BD_APP_SOS set status = 'N',update_Time = current_date  where status = 'Y' and SOS_USERID = ?",sosInfo.getSosUserid()).end();
					JdbcTemplateEx.getInstance().update(sql);
					
					String msg = sosInfo.getSosUserid()+ " 在实地过程遇到紧急情况，求助！求助地址："+sosInfo.getSosLoc();
					int messageId = pushSosMessage(msg);
								sosInfo.setMessageId( messageId);
								
								HibernateTemplateEx.getInstance().saveOrUpdate(sosInfo);
					return null;
				}
			});
			//发送消息
			result.put("state",  STATUS_SUCC);
		}catch (Exception e) {
			result.put("state", STATUS_FAILED);
			result.put("msg", "发起SOS异常："+e.getMessage());
    		logger.error("发起SOS异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
		
	}
	
	public Object actCancelSos(){
		
		String sosUserid = request("sosUserid").stringValue();
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			//取消本人已发起的SOS请求
//			SQL sql2 = SQL.begin().sql("update sm_message_receiver set mread = 'Y'  where (mread is null or mread  = 'N') and message_id in (select message_id from BD_APP_SOS where status = 'Y' and SOS_USERID = ? )",sosUserid).end();
//			JdbcTemplateEx.getInstance().update(sql2);
			SQL sql = SQL.begin().sql("update  BD_APP_SOS set status = 'N',update_Time = current_date  where status = 'Y' and SOS_USERID = ?",sosUserid).end();
			JdbcTemplateEx.getInstance().update(sql);
			String msg = "用户："+sosUserid+"取消SOS求助.";
			pushSosMessage(msg);
//			logger.error("取消sos-1："+sql2);
			logger.error("取消sos-2："+sql);
			result.put("state",  STATUS_SUCC);
		}catch (Exception e) {
			result.put("state", STATUS_FAILED);
			result.put("msg", "发起SOS异常："+e.getMessage());
    		logger.error("发起SOS异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
}
