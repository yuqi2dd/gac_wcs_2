package net.atos.wcs.batch.agent;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.agent.AgentInfomation;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.functions.message.MessageManager;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**该批次类 工作内容：
 *	1，更新外包公司的合作状态。
 *	2，发送外包合同即将到期的 提醒信息
 */
public class AgentPartnerHandlerJob extends JobTask implements GacBatchConstants{
	
		static Logger logger = Logger.getLogger(AgentPartnerHandlerJob.class);
		/**
		 * 非web应用调用此函数开始任务
		 * @param ctx
		 * @throws Exception
		 */
		public void agentPartnerHandlerJob(ApplicationContext ctx) throws Exception{
			this.setSeq(5555);
			this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
			this.setTaskKey(GacBatchConstants.JOB_AGENT_PARTNER_HANDLER);
			this.setTaskName(GacBatchConstants.JOB_AGENT_PARTNER_HANDLER);
			
			BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_AGENT_PARTNER_HANDLER,
					SchedulerConstant.JOB_STATUS_RUNNING,"1");
			run(null);
			
			BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_AGENT_PARTNER_HANDLER,
					SchedulerConstant.JOB_STATUS_STOPPED,"2");
		}
		@Override
		public void run(JobExecutionContext context) throws Exception {
			this.addMessage("开始外包公司合作关系处理...");
			logger.info("开始外包公司合作关系处理...");

			Date bizDate, preBizDate;
			if(CommonUtils.isWebApp()){
				bizDate = getBizDate();
				preBizDate = getPreBizDate();
			}
			else{
			   bizDate = getBizDate("0001");
			   preBizDate = getPreBizDate("0001");
			}
			//查询出核销记录表中，已经发起核销申请且未核销的案件
			SQL sql = SQL.begin().sql("select ai  from AgentInfomation ai ").end();
			List list = HibernateTemplateEx.getInstance().findByHQL(sql);
			//通过查询 系统参数设置 获取发送岗位
			
			String[] positionsIds= MessageManager.getInstance().getSendPositions("AGENT_PARTNER_MSG");
			
			int preExpireCount=0;
			int expireCount=0;
			if(list!=null && list.size()>0){
				for (int i = 0; i < list.size(); i++) {
					AgentInfomation ai = (AgentInfomation) list.get(i);
					//三个月前主动提示合同即将到期信息
					int daysBetween=this.daysBetween(bizDate, ai.getPartnerEndDate());
					if(daysBetween<=90){
						DateFormat format = new SimpleDateFormat("yyyy-MM-dd"); 
						String partnerEndDate=format.format(ai.getPartnerEndDate());
						MessageManager.getInstance().saveMessage("Renee", 
								ai.getAgentName()+"，合同即将到期", 
								"外包公司："+ai.getAgentName()+"，将于"+partnerEndDate+"合作到期，请及时续约！",
								"position", positionsIds, null);
						preExpireCount++;
					}
					
					//合同已到期,则更新合作状态
					if(daysBetween<0){
						ai.setPartnerShip("已终止合作");
						HibernateTemplateEx.getInstance().update(ai);
						HibernateTemplateEx.getInstance().flush();
						expireCount++;
					}
				}
				
			
				this.addMessage("外包公司合同即将到期数量："+preExpireCount);
				logger.info("外包公司合同今日合同到期数量："+expireCount);		
			}
			
			this.addMessage("外包公司合作关系处理完成...");
			logger.info("外包公司合作关系处理完成...");		 
		}
		
		/** 
	     * 计算两个日期之间相差的天数 
	     * @param smdate 较小的时间
	     * @param bdate  较大的时间
	     * @return 相差天数
		 * @throws ParseException 
	     */  
	    public static int daysBetween(Date smdate,Date bdate) throws ParseException  
	    {  
	    	SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
	    	smdate=sdf.parse(sdf.format(smdate));
	    	bdate=sdf.parse(sdf.format(bdate));
	        Calendar cal = Calendar.getInstance();  
	        cal.setTime(smdate);  
	        long time1 = cal.getTimeInMillis();               
	        cal.setTime(bdate);  
	        long time2 = cal.getTimeInMillis();       
	        long between_days=(time2-time1)/(1000*3600*24);
	          
	       return Integer.parseInt(String.valueOf(between_days));         
	    }

		@Override
		public void rollBack(JobExecutionContext context) throws Exception {
			// TODO Auto-generated method stub
			
		}

}
