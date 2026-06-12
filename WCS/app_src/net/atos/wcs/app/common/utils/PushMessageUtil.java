package net.atos.wcs.app.common.utils;

/** 
 * iPhone 消息推送
 * */

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import javapns.devices.Device;
import javapns.devices.implementations.basic.BasicDevice;
import javapns.notification.AppleNotificationServerBasicImpl;
import javapns.notification.PushNotificationManager;
import javapns.notification.PushNotificationPayload;
import javapns.notification.PushedNotification;

import org.apache.log4j.Logger;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.utils.PropertiesFileUtil;
import workbench.utils.StringUtils;

/**
 * TODO
 * 
 * @author cuiran
 * @version TODO
 */
public class PushMessageUtil {
	static Logger log = Logger.getLogger(PushMessageUtil.class);
	/**
	 * 推销消息
	 * 
	 * @param userId
	 *            推送的用户ID
	 * 
	 * @param message
	 *            推送消息内容
	 * */

	public static void sendPushByUserId(String userId, String message) throws Exception{

		SQL sql = SQL
				.begin()
				.sql("select stu.user_id,STU.DEVICE_TOKEN from sm_terminal_user stu where  STU.DEVICE_TOKEN IS NOT NULL AND stu.user_id=? and stu.is_valid='Y' and STU.DEVICE_TOKEN is not null ",userId)
				.end();

		Map map = JdbcTemplateEx.getInstance().findFirst(sql);

		if (map == null) {
			log.info(userId + ",没有配置对应的终端号，或者对应的终端号无效！");

		} else {
			String token = (String) map.get("DEVICE_TOKEN");// 获取token
			List<String> tokens = new ArrayList<String>();
			tokens.add(token);
			sendpush(tokens, message);
			log.info(  userId + ",消息推送到App终端成功。" );
		}
	}
	/**
	 * 批量推销消息
	 * 
	 * @param userIds
	 *            推送的用户ID组
	 * 
	 * @param message
	 *            推送消息内容
	 * */

	public static void sendPush(Set<String> userIds, String message) {
		
		String successUserId="";
		String erroruserId1="";
		String erroruserId2="";
		for(String userId : userIds){
			try{
				SQL sql = SQL
						.begin()
						.sql("select stu.user_id,stu.terminal_id,STU.DEVICE_TOKEN from sm_terminal_user stu where STU.DEVICE_TOKEN IS NOT NULL AND stu.user_id=? and stu.is_valid='Y' and STU.DEVICE_TOKEN is not null ",userId)
						.end();
	
				Map map = JdbcTemplateEx.getInstance().findFirst(sql);
	
				if (map == null) {
					erroruserId1=erroruserId1+userId+",";
	
				} else {
					String token = (String) map.get("DEVICE_TOKEN");// 获取token
	
					log.info(message);
					List<String> tokens = new ArrayList<String>();
	
					tokens.add(token);
					
					sendpush(tokens, message);
					
					successUserId=successUserId+userId ;
				}
			}catch(Exception ex){
				log.error("", ex);
				erroruserId2=erroruserId2+userId;
				continue;
			}
			
		}
		if(!StringUtils.isNullOrEmpty(erroruserId1)){
			log.info( "以下用户："+erroruserId1+" 没有配置对应的终端号， 没有配置对应的终端号，或者对应的终端号无效！ ");
		}
		if(!StringUtils.isNullOrEmpty(erroruserId2)){
			log.info( "以下用户："+erroruserId2+" 推送消息异常！");
		}
		if(!StringUtils.isNullOrEmpty(successUserId)){
			log.info( "以下用户："+ successUserId+" 消息推送到App终端成功。" );
		}
	}
	/**
	 * 批量推销消息
	 * 
	 * @param roleId
	 *            推送的角色ID	 * 
	 * @param message
	 *            推送消息内容
	 * */

	public static String sendPushByRole(String roleId, String message) {
		
		//通过roleId 查询用户列表
		SQL sqlUserList = SQL
				.begin()
				.sql("select su.user_id                                     "
						+ "  from sm_user su                                     "
						+ "  left join sm_user_position sup                      "
						+ "    on sup.user_id = su.user_id                       "
						+ "  left join sm_role_position srp                      "
						+ "    on srp.position_id = sup.position_id              "
						+ " where srp.role_id = ?                    ", roleId)
				.end();
		
		List<String> userList=JdbcTemplateEx.getInstance().find(sqlUserList);
		String successUserId="";
		String erroruserId1="";
		String erroruserId2="";
		for(Iterator<String> it = userList.iterator(); it.hasNext();){
			String userId = it.next();
			try{
				SQL sql = SQL
						.begin()
						.sql("select stu.user_id,stu.terminal_id,stu.DEVICE_TOKEN  from sm_terminal_user stu where stu.DEVICE_TOKEN IS NOT NULL AND  stu.user_id=? and stu.is_valid='Y'",userId)
						.end();
	
				Map map = JdbcTemplateEx.getInstance().findFirst(sql);
	
				if (map == null) {
					erroruserId1=erroruserId1+userId+",";
	
				} else {
					String token = (String) map.get("DEVICE_TOKEN");// 获取token
	
					List<String> tokens = new ArrayList<String>();
	
					tokens.add(token);
					
					sendpush(tokens, message);
					
					successUserId=successUserId+userId ;
				}
			}
			catch(Exception ex){
				log.error("", ex);
				erroruserId2=erroruserId2+userId;
				continue;
			}
			
		}
		return "以下用户："+erroruserId1+"  没有配置对应的终端号，或者对应的终端号无效！ "+
		"以下用户："+erroruserId2+" 推送消息异常！"+
		"以下用户："+ successUserId+"  消息推送到App终端成功。消息内容：" + message;
		
	}

	private final static Properties  props = PropertiesFileUtil.loadProperties("Interface.properties", 5);
	private final static String fileName = props.getProperty("FILE_IOS_P12_NAME");
	private final static String password = props.getProperty("FILE_IOS_P12_PASSWORD");
	private final static boolean production = props.getProperty("FILE_IOS_P12_PRODUCTION")!=null&&props.getProperty("FILE_IOS_P12_PRODUCTION").equals("true")?true:false;
	/************************************************
	 * 测试推送服务器地址：gateway.sandbox.push.apple.com /2195
	 * 产品推送服务器地址：gateway.push.apple.com / 2195
	 * 
	 * 需要javaPNS_2.2.jar包
	 ***************************************************/
	/**
	 * 
	 * 这是一个比较简单的推送方法，
	 * 
	 * apple的推送方法
	 * 
	 * @param tokens
	 *            iphone手机获取的token
	 * 
	 * @param message
	 *            推送消息的内容
	 * 
	 * @throws Exception
	 */
	public static void sendpush(List<String> tokens, String message)
			throws Exception {
		/**
		 * @param path
		 *            这里是一个.p12格式的文件路径，需要去apple官网申请一个
		 * 
		 * @param password
		 *            p12的密码 此处注意导出的证书密码不能为空因为空密码会报错
		 * 
		 * @param message
		 *            推送消息的内容
		 * 
		 * @param count
		 *            应用图标上小红圈上的数值
		 * 
		 * @param sendCount
		 *            单发还是群发 true：单发 false：群发
		 */
		PushNotificationManager pushManager = null;
		try{
		String rootpath=WorkbenchConfig.getResourcePath();
			
			String path = rootpath+"/iosPushMessage/"+fileName;
			//String password = "gac_1234";
		String alert = "{'aps':{'alert':'iphone推送测试--wcs'}}";
		Integer count = 1;
		boolean sendCount = false;
		// message是一个json的字符串{“aps”:{“alert”:”iphone推送测试”}}
		
		PushNotificationPayload payLoad = PushNotificationPayload
				.fromJSON(alert);

		payLoad.addAlert(message); // 消息内容

		payLoad.addBadge(count); // iphone应用图标上小红圈上的数值

		payLoad.addSound("default"); // 铃音 默认

			pushManager = new PushNotificationManager();

		// true：表示的是产品发布推送服务 false：表示的是产品测试推送服务
		pushManager.initializeConnection(new AppleNotificationServerBasicImpl(
					path, AESUtil.decrypt(password), production));

		List<PushedNotification> notifications = new ArrayList<PushedNotification>();
		// 发送push消息
		if (sendCount) {
				log.debug("--apple 推送 单");
			Device device = new BasicDevice();

			device.setToken(tokens.get(0));

			PushedNotification notification = pushManager.sendNotification(
					device, payLoad, true);

			notifications.add(notification);

		} else {
				log.debug("--apple 推送 群");
			List<Device> device = new ArrayList<Device>();
			for (String token : tokens) {
				device.add(new BasicDevice(token));
			}
			notifications = pushManager.sendNotifications(payLoad, device);

		}

		List<PushedNotification> failedNotifications = PushedNotification
				.findFailedNotifications(notifications);

		List<PushedNotification> successfulNotifications = PushedNotification
				.findSuccessfulNotifications(notifications);

		int failed = failedNotifications.size();

		int successful = successfulNotifications.size();

		if (successful > 0 && failed == 0) {
				log.info("-----All notifications pushed 成功 ("+ successfulNotifications.size() + "):");
		} else if (successful == 0 && failed > 0) {
				log.info("-----All notifications 失败 ("+ failedNotifications.size() + "):");
		} else if (successful == 0 && failed == 0) {
				log.info("No notifications could be sent, probably because of a critical error");
		} else {
				log.info("------Some notifications 失败 ("+ failedNotifications.size() + "):");
				log.info("------Others 成功 (" + successfulNotifications.size()+ "):");
		}
		}catch(Exception e){
			throw e;
		}finally{
		// 停止连接APNS
			if(pushManager!=null){
		pushManager.stopConnection();
			}
		}

	}
	/*
	*//**
	 * TODO
	 * 
	 * @param args
	 */
	public static void main(String[] args) { 
		List<String> tokens = new ArrayList<String>();
		tokens.add("741fdca9acefcbd5f9a3e70689176c41466782acd5f8b0689bdb6590043c629d");
		String message ="测试";
		try {
			sendpush(tokens,message);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			
			System.out.println("ceshi yichang");
			e.printStackTrace();
		}
	  
	  }
	 

}
