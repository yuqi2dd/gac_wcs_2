package net.atos.wcs.batch.sms;

import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.sms.DBChannelRecord;
import net.atos.wcs.entity.sms.MiddleSms;
import net.atos.wcs.entity.sms.MiddleSmsRecord;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.message.MessageManager;

/**
 * 短信发送到中间库线程
 * @author jiahui wang
 *
 */
public class SmsAutoSendThread extends Thread {
	private static final Log logger = LogFactory.getLog(SmsAutoSendThread.class);

	private boolean live=true;
	
	public boolean isLive() {
		return live;
	}

	public void setLive(boolean live) {
		this.live = live;
	}

	public void run() {
		while (live) {
			try{
			logger.info("短信发送线程开始");
			Thread.sleep(60000);  			//启动后线程休眠1分钟再执行
			//查询规则条件把符合发送短信的案件插入到临时表
			
			
			//定时任务固定在同一台服务器上执行
			SQL paramSql = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='AUTOMATE_TASK_SERVER' ").end();
			List paramList = JdbcTemplateEx.getInstance().find(paramSql);
			String automateTaskServer = "";
			if(paramList!=null&&paramList.size()>0){
				Map automateTaskServerMap=(Map) paramList.get(0);
				automateTaskServer=(String)automateTaskServerMap.get("param_value");
			}
			String hostName = InetAddress.getLocalHost().getHostName();
			if(!hostName.equals(automateTaskServer))  continue;
			
			System.out.println("SMS_TASK_START IN "+ hostName);
			
			
			String queryId = "SELECT MAX(DB_MIDDLE_SMS_ID) as MAXID from BD_MIDDLE_SMS_RECORD";
			SQL sql = SQL.begin().sql(queryId).end();
			List list = JdbcTemplateEx.getInstance().find(sql);
			Long queryMaxId = 0L;
			if(list!=null && list.size()>0){
				Map map = (Map) list.get(0);
				Object obj = map.get("MAXID");
				if(obj!=null && !"".equals(obj)){
					queryMaxId = Long.parseLong(map.get("MAXID")+"");
				}
			}
			
			logger.error("maxID:"+queryMaxId);
			
			String hql ="from MiddleSms ms where ms.id>"+queryMaxId+"";
			List<MiddleSms> listms = HibernateTemplateEx.getInstance().find(hql);
			if(listms!=null && listms.size()>0){
				Date date = null;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
				for (int i = 0; i < listms.size(); i++) {
					MiddleSms ms =listms.get(i);
					if(ms!=null){
						Long id = ms.getId();
						String sendno = ms.getSendNo();
						String sendContent= ms.getSendContent()==null?"":ms.getSendContent().replace("'", "");
						date = new Date();
						
						DBChannelRecord dbChannelRecord = (DBChannelRecord)HibernateTemplateEx.getInstance().get(DBChannelRecord.class, ms.getDbChannelRecordId());
						
						String middelSql = "insert into DWSMS.SMS_API_MT_DTL@SMS_DB_LINK(API_MT_DTL_SEQ,SMS_SUBJECT,MOBILE_PHONE,SOURCE_CODE, SMS_CONTENT) values(dwsms.sms_api_mt_dtl_s.nextval@sms_db_link,'wcs_" +dbChannelRecord.getTemplateId()+"', '"+sendno+"','WCS','"+sendContent+"')";
						
						MiddleSmsRecord msr = new MiddleSmsRecord();
						msr.setDbMiddleSmsId(id);
						msr.setSendTime(date);
						saveSendSms(middelSql,msr);
					}
				}
			}
			
			Thread.sleep(240000);  //线程休眠4分钟
			} catch (Exception e) {
				
				//live = false;
				try {
					//调整日志级别
					logger.error(e,e);
					logger.error(e.toString());
					logger.error("短信发送线程异常出现异常，请检查!");
					//短信发送线程接收的岗位
					String[] positionsIds = MessageManager.getInstance().getSendPositions("SYS_MONITOR_MSG");
					MessageManager.getInstance().saveMessage("SYSTEM", "短信线程异常", "短信发送线程异常出现异常，请检查!", "position", positionsIds, null);
					//如果短信发送线程异常，线程将休眠10分钟
				} catch (Exception ex) {
					ex.printStackTrace();
				}
				finally{
					try {
						Thread.sleep(600000);
					} catch (InterruptedException e1) {
						e1.printStackTrace();
					}
				}
			}
		}
	}
	
	public void saveSendSms(final String hql,final MiddleSmsRecord msr) throws Exception{
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
//				logger.error("++++");
				JdbcTemplateEx.getInstance().execute(hql);
				HibernateTemplateEx.getInstance().save(msr);
//				logger.error("=");
				return null;
			}
		});
	}
}
