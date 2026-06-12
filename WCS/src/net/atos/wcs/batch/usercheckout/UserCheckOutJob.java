package net.atos.wcs.batch.usercheckout;

import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.jfree.util.Log;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import net.atos.wcs.app.common.utils.BaiduHttpApiUtil;
import net.atos.wcs.app.operation.service.TrackHandler;
import net.atos.wcs.app.operation.web.CfvMonitorJob;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.appinfo.AppRoute;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

public class UserCheckOutJob  extends JobTask implements GacBatchConstants{
	private static final AppRoute o = null;
	static Logger logger = Logger.getLogger(UserCheckOutJob.class);
	
	
	@Override
	public void run(JobExecutionContext context) throws Exception {

		this.addMessage("开始处理任务");
		this.addMessage("更新行程所属任务");
		SQL updateMisSql =SQL.begin().sql("update app_route r set ( r.end_sign_id ,r.update_date ) = (select start_sign_id,create_date from (  select  r1.* from app_route r1 where exists (select 1  from SM_CUTOVER sc  where sc.case_type_id = '0001'  and to_char(sc.curr_date, 'YYYY-MM-DD') =  to_char(r1.create_date, 'YYYY-MM-DD') ) order by r1.create_date asc ) ")
				                       .sql(" a where a.user_id = r.user_id and a.create_date >=r.create_date and a.id != r.id  and rownum =1 ) where  exists (select 1  from SM_CUTOVER sc  where sc.case_type_id = '0001'  and to_char(sc.curr_date, 'YYYY-MM-DD') =  to_char(r.create_date, 'YYYY-MM-DD')) and r.end_sign_id is null").end();
		JdbcTemplateEx.getInstance().update(updateMisSql);
		SQL updateTaskSql = SQL.begin().sql("update app_route r set r.task_line_id = (select line.id from app_task_line line, app_plan plan")
									   .sql( " where plan.id = line.plan_id  and line.curr_state = 'C' and r.user_id = plan.user_id  and rownum = 1 " )
									   .sql( " and exists (select 1  from SM_CUTOVER sc where sc.case_type_id = '0001' and to_char(sc.curr_date, 'YYYY-MM-DD') = to_char(plan.create_time, 'YYYY-MM-DD')) ")
									   .sql( ") where r.end_sign_id is null  and exists (select 1  from SM_CUTOVER sc  where sc.case_type_id = '0001'  and to_char(sc.curr_date, 'YYYY-MM-DD') =  to_char(r.create_date, 'YYYY-MM-DD'))").end();
		JdbcTemplateEx.getInstance().update(updateTaskSql);
		this.addMessage("行程所属任务更新完毕");
		this.addMessage("行程签出");
		SQL updateSql = SQL.begin().sql("update app_route r set r.end_sign_id = '1' ,r.distance = 0,r.update_date = sysdate where r.end_sign_id is null ")
                          .sql("and exists (select 1 from SM_CUTOVER sc where sc.case_type_id = '0001' and to_char(sc.curr_date, 'YYYY-MM-DD') = to_char(r.create_date, 'YYYY-MM-DD'))").end();
		JdbcTemplateEx.getInstance().update(updateSql);
		this.addMessage("行程签出完毕");
		calculateDistance();
		this.addMessage("任务处理完毕");
	}

	private void calculateDistance() {
		this.addMessage("更新行程距离");
		String busDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		String ak = (String) TrackHandler.getInstance().getValidValue(CfvMonitorJob.BAIDU_AK);// 百度鹰眼ak
		String service_id = (String) TrackHandler.getInstance().getValidValue(CfvMonitorJob.BAIDU_SERVICE_ID);// 百度鹰眼service_id
		String url = "http://api.map.baidu.com/trace/v2/track/gethistory";

		SQL fhql = SQL.begin().sql("from AppRoute r where to_Char(r.createDate,'YYYY-MM-DD') =? ",busDate).end();
		List l = HibernateTemplateEx.getInstance().findByHQL(fhql);
		if(l!=null&&!l.isEmpty()){
			this.addMessage("更新行程距离数目："+l.size());
			for (Object o : l) {
				AppRoute r = (AppRoute)o;
				String entity_name = r.getUserId();
				if(r.getCreateDate()!=null&&r.getUpdateDate()!=null){
					long start_time =r.getCreateDate().getTime()/1000;
					long end_time = r.getUpdateDate().getTime()/1000;
					String params = "?ak=" + ak + "&service_id=" + service_id
						+ "&entity_name=" + entity_name + "&start_time="
						+ start_time + "&end_time=" + end_time+"&simple_return=2&supplement_mode=driving&radius_threshold=100&is_processed=1";
					try{
						// 通过查询百度鹰眼API,查询用户的历史轨迹
						String jsonString = BaiduHttpApiUtil.loadJson(url + params);
				
						Map jsonMap = BaiduHttpApiUtil.toMap(jsonString);
						if(jsonMap.get("status").equals("0")){
							double distance = Double.valueOf((String) jsonMap
									.get("distance") == null ? "0" : (String) jsonMap
									.get("distance"));
						    r.setDistance(distance);
						    HibernateTemplateEx.getInstance().update(r);
						}else{
							logger.error("用户"+entity_name+",开始时间："+r.getCreateDate()+",结束时间："+r.getUpdateDate()+"距离计算失败："+jsonString);
						}
					}catch(Exception e){
						logger.error("距离计算失败："+e.getMessage(), e);
					}
				}
			}
			HibernateTemplateEx.getInstance().flush();
		}
		this.addMessage("距离更新结束");
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

	public void checkOutJob(ApplicationContext ctx) throws Exception {
		this.setSeq(3010);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_USER_CHECKOUT);
		this.setTaskName(GacBatchConstants.JOB_USER_CHECKOUT);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_USER_CHECKOUT,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_USER_CHECKOUT,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}

}
