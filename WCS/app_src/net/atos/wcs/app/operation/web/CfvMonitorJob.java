package net.atos.wcs.app.operation.web;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.app.common.utils.BaiduHttpApiUtil;
import net.atos.wcs.app.common.utils.PushMessageUtil;
import net.atos.wcs.app.operation.service.TrackHandler;
import net.atos.wcs.batch.GacBatchHandler;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

/**
 * 实地信息监控线程
 * 
 * 定时监控CFV移动距离
 * 
 * 定时监控CFV签入状态
 * */
public class CfvMonitorJob {
	public static final String BAIDU_AK = "BAIDU_AK";
	public static final String BAIDU_SERVICE_ID = "BAIDU_SERVICE_ID";
	private static final String DISTANCE = "DISTANCE";
	private static final String TIMELONG = "TIMELONG";

	private static final Log logger = LogFactory.getLog(CfvMonitorJob.class);

	/**
	 * 监控所有实地催收员的移动距离，判断是否推送消息
	 * 
	 * */
	public void cfvMonitorDistance() {
		try{
			logger.info("移动距离--开始");
			String automatePushServer = (String) TrackHandler.getInstance().getValidValue("AUTOMATE_PUSH_SERVER");

			String hostName = InetAddress.getLocalHost().getHostName();
			if(!hostName.equals(automatePushServer))  {
				logger.info("移动距离--配置任务不在该机器，不执行任务！");
	 			return;
			}
			
			if(GacBatchHandler.isHoliday()){
				logger.info("移动距离--今日为节假日，不执行该任务！");
	 			return;
			}
			
			String workTime = (String) TrackHandler.getInstance().getValidValue("CFV_WORK_TIME");
			if(!StringUtils.isNullOrEmpty(workTime)&&workTime.contains("-")){
				String[]times = workTime.split("-");
			
				String d = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
				Date begin = DateUtils.parse(d+" "+times[0], "yyyy-MM-dd HH:mm");
				Date end = DateUtils.parse(d+" "+times[1], "yyyy-MM-dd HH:mm");;
				Date currTime =  DateUtils.getBusinessDate("0001");
				if( currTime.after(begin)&&currTime.before(end)){
					SQL sql = SQL.begin().sql("select distinct stu.user_id, STU.DEVICE_TOKEN,stu.position_id ,p.parent_position_id from sm_terminal_user stu left join sm_position p on p.position_id = stu.position_id where stu.is_valid='Y' and stu.is_monitor='Y' and  STU.DEVICE_TOKEN IS NOT NULL").end();

					List<Map> userList = JdbcTemplateEx.getInstance().find(sql);

					String ak = (String) TrackHandler.getInstance().getValidValue(BAIDU_AK);// 百度鹰眼ak

					String service_id = (String) TrackHandler.getInstance().getValidValue(BAIDU_SERVICE_ID);// 百度鹰眼service_id

					double shouldDistance = Double.valueOf((String) TrackHandler.getInstance().getValidValue(DISTANCE));// 规定移动距离

					int timelong = Integer.valueOf((String) TrackHandler.getInstance().getValidValue(TIMELONG));// 规定时间长

					String url = "http://api.map.baidu.com/trace/v2/track/gethistory";

					int end_time = (int) (System.currentTimeMillis() / 1000);// 当前时间UNIX
																		// 时间戳
					int start_time = end_time - timelong * 60;// 规定时间之前的UNIX 时间戳

					ArrayList<Map> arrayList = new ArrayList<Map>();

					logger.info("需要计算的行动距离的用户数"+userList.size());
					Set positions = new HashSet();
					Map posistonsM = new HashMap();
					for (Iterator<Map> it = userList.iterator(); it.hasNext();) {
						try{
							Map m =  it.next();
							String entity_name = (String)m.get("USER_ID");
							String params = "?ak=" + ak + "&service_id=" + service_id
							+ "&entity_name=" + entity_name + "&start_time="
							+ start_time + "&end_time=" + end_time+"&simple_return=2&supplement_mode=driving";
							// 通过查询百度鹰眼API,查询用户的历史轨迹
							String jsonString = BaiduHttpApiUtil.loadJson(url + params);
					
							Map jsonMap = BaiduHttpApiUtil.toMap(jsonString);
							if(jsonMap.get("status").equals("0")){
								// 获取历史轨迹中的移动距离
								double distance = Double.valueOf((String) jsonMap
								.get("distance") == null ? "0" : (String) jsonMap
								.get("distance"));
								// 记录需要推销消息的用户id
								if (distance < shouldDistance) {
									arrayList.add(m);
									if(m.get("PARENT_POSITION_ID")!=null&&!"".equals(m.get("PARENT_POSITION_ID"))){
										String postion  = (String)m.get("PARENT_POSITION_ID");
										positions.add(postion);
										Set us = posistonsM.get(postion)==null?null:(Set)posistonsM.get(postion);
										if(us==null){
											us = new HashSet();
											posistonsM.put(postion, us);
										}
										us.add(entity_name);
									}
								}else{
									logger.info("用户"+entity_name+"移动距离大于设定值");
								}
							}else{
								logger.info("用户"+entity_name+"移动距离--计算距离失败："+jsonString);
							}
						}catch(Exception e){
							logger.info("移动距离--添加用户失败",e);
							//e.printStackTrace();
							continue;
						}
					}

					if(!arrayList.isEmpty()){
						pushUserListMessages(arrayList,"移动距离监控","您在规定时间内移动的距离不足，请赶快行动起来！Action！");
						if(!positions.isEmpty()){
							pushPositionsMessages(positions,posistonsM,"移动距离监控","规定时间内移动的距离不足!");
						}
					}
				}else{
					logger.info("移动距离--非工作时间，不执行该任务！");
				}
			}else{
				logger.info("移动距离--配置的工作时间有误，不计算移动距离");
			}
			logger.info("移动距离--结束");
		}catch(Exception e){
			logger.info("移动距离--异常",e);
		}

	}

	private void pushPositionsMessages(Set positions, Map posistonsM,String title,String msg) {
		logger.info("发送消息岗位数"+positions.size());
		for (Iterator<String> it = positions.iterator(); it.hasNext();) {
			String positionId  = it.next();
			logger.info("发送消息岗位"+positionId);
			Set s = (Set) posistonsM.get(positionId);
			String msgs = s.toString() + msg;
			Position position = (Position) EntityManager.get(Position.class, positionId);
			String[] receiverIds = new String[0];
			Set users = position.getUsers();
			String[]userIds = new String[users.size()];
			int i=0;
			for(Object u: users){
				userIds[i++]=((User)u).getUserId();
			}
			receiverIds = userIds;
			Set<String> uniqueReceiverIds = new HashSet<String>();
			for(String receiverId : receiverIds)
				uniqueReceiverIds.add(receiverId);
			
			PushMessageUtil.sendPush(uniqueReceiverIds, msgs);
			User user = (User) EntityManager.get(User.class, "SYSTEM");
			Message m = new Message();
			m.setMessageTitle(title);
			m.setSender(user);
			m.setMessageBody(msgs);
			m.setCreateTime(DateUtils.getSysTimestamp());
			m.setIsPush("T");
			MessageManager.getInstance().insertMessage("SYSTEM", uniqueReceiverIds,m);
		}
		
	}

	private void pushUserListMessages(List users,String title,String msg){
		logger.info("发送消息用户数"+users.size());
				// 向各个用户推送消息
		for (Iterator<Map> it = users.iterator(); it.hasNext();) {
			Map map = it.next();
			String entityName = (String) map.get("USER_ID");
			logger.info("发送用户："+entityName);
					try{
				String deviceToken = (String) map.get("DEVICE_TOKEN");
				if(deviceToken!= null&&!"".equals(deviceToken)){
					List tokens = new ArrayList();
					tokens.add(deviceToken);
					PushMessageUtil.sendpush(tokens,msg);
					}
				//logger.info(pushResult);
			}catch(Exception e){
						logger.info("移动距离--推送消息失败",e);
						//e.printStackTrace();
						continue;
			}finally{
				try{
						User user = (User) EntityManager.get(User.class, "SYSTEM");//发送人 
						Message m = new Message();
						m.setMessageTitle("移动距离监控");
						m.setSender(user);
					m.setMessageBody(msg);
						m.setCreateTime(DateUtils.getSysTimestamp());
						Set<String> uniqueReceiverIds = new HashSet<String>();
						uniqueReceiverIds.add(entityName);
						MessageManager.getInstance().insertMessage("SYSTEM", uniqueReceiverIds,m);
				}catch(Exception e){
					logger.info("移动距离--站内消息失败",e);
					}
				}
			}

	}
	/**
	 * 监控cfv 在指定时间的签入状态，判断是否推送消息
	 * 
	 * */
	public void cfvMonitorSign() {
		try{
			logger.info("签入状态--开始");
			
			String automatePushServer = (String) TrackHandler.getInstance().getValidValue("AUTOMATE_PUSH_SERVER");
	
			String hostName = InetAddress.getLocalHost().getHostName();
			if(!hostName.equals(automatePushServer))  {
				logger.info("移动距离--配置任务不在该机器，不执行任务！");
	 			return;
			}
	
			if(GacBatchHandler.isHoliday()){
				logger.info("今日为节假日，不执行该任务！");
	 			return;
			}
			String currDateStr = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
	
			SQL sql = SQL.begin().sql("select distinct stu.user_id,STU.DEVICE_TOKEN ,stu.position_id ,p.parent_position_id from sm_terminal_user stu left join sm_position p on p.position_id = stu.position_id where stu.is_valid='Y' and stu.is_monitor='Y' ").end();
	
			List<Map> userList = JdbcTemplateEx.getInstance().find(sql);
			ArrayList<Map> arrayList = new ArrayList<Map>();
			Set positions = new HashSet();
			Map posistonsM = new HashMap();
	
			for (Iterator<Map> it = userList.iterator(); it.hasNext();) {
				try {
					Map m = it.next();
					String userId = (String) m.get("USER_ID");
	
					SQL sql2 = SQL
							.begin()
							.sql("select aus.user_id,aus.type from app_user_sign aus "
									+ "where aus.user_id=? and to_char(aus.sign_date,'yyyy-mm-dd') =? "
									+ "order by sign_date desc", userId,
									currDateStr).end();// 查询当天最新签到状态
	
					Map map = JdbcTemplateEx.getInstance().findFirst(sql2);
	
					// 如果当前用户当天签到或者签入状态
					if (map == null|| map.get("TYPE") == null
							|| !(map.get("TYPE").equals("C") || map.get("TYPE").equals("S"))) {
						arrayList.add(m);
						if(m.get("PARENT_POSITION_ID")!=null&&!"".equals(m.get("PARENT_POSITION_ID"))){
							String postion  = (String)m.get("PARENT_POSITION_ID");
							positions.add(postion);
							Set us = posistonsM.get(postion)==null?null:(Set)posistonsM.get(postion);
							if(us==null){
								us = new HashSet();
								posistonsM.put(postion, us);
							}
							us.add(userId);
					}
				}
				}catch(Exception e){
					logger.info("签入状态--添加用户失败",e);
					//e.getStackTrace();
					continue;
				}
			}
			// 向各个用户推送消息
			if(!arrayList.isEmpty()){
				pushUserListMessages(arrayList,"签入状态监控","您在规定时间内没有签入，请赶快投入工作中！加油！");
				if(!positions.isEmpty()){
					pushPositionsMessages(positions,posistonsM,"签入状态监控","规定时间内没有签入!");
				}
			}
			
			logger.info("签入状态--结束");
		}catch(Exception e){
			logger.info("签入状态--异常");
		}

	}

}
