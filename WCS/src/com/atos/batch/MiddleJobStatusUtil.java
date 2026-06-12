
package com.atos.batch;

import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.context.ApplicationContext;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.utils.DateUtils;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
public class MiddleJobStatusUtil  implements GacBatchConstants {
	private static Logger logger = Logger.getLogger(MiddleJobStatusUtil.class);
	
	 
    public static void createOrUpdateMDBatchStatus(String jobFullName,String batchStatus) throws Exception {
    	ApplicationContext ctx=ApplicationInstance.getApplicationContextInstance();
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		Date bizDate = wcsCutOver.getCurrDate();
		//如果关门批次跑成功后中间数据库更改或者插入批次状态，需要变更或者插入的是业务日期前一天的数据，因为业务日期已切日。
		if(batchStatus.equals("ok")&&jobFullName.equals("defaultJobGroup.TfsDayEndBatch"))
			bizDate = wcsCutOver.getPreDate();
		JdbcTemplateEx jdbcTemplate=(JdbcTemplateEx) ctx.getBean("jdbcTemplateEx");
		try{
		String tableName=getRemoteTableName("WCS_MIDDLE_BATCH_STATUS");
		//先查询是否已存在对应批次状态数据
		String sqlQuery="select * from "+tableName +" where biz_date= to_date('"+ bizDate.toString()+"','YYYY-mm-DD') and job_full_name ='"+jobFullName+"'";
		System.out.println(sqlQuery);
		List list=jdbcTemplate.queryForList(sqlQuery);
		Date updateDateTime=new Date();
		
		//若存在数据则更新状态，若不存在则插入数据
		String updateSql=" update  "+tableName +" set batch_status='"+batchStatus+"',update_time=to_date('"+DateUtils.format(updateDateTime, DateUtils.DEFAULT_PATTERN_S)+"','yyyy-MM-dd hh24:mi:ss')" +
				" where biz_date=to_date('"+DateUtils.format(bizDate, DateUtils.DATE_PATTERN_S) +"','yyyy-MM-dd') and job_full_name ='"+jobFullName+"'";
		
		if(list!=null&&list.size()>0){
			
			jdbcTemplate.update(updateSql);
		}else{
			try{
				String insertSql=" insert into "+tableName+"(biz_date,job_full_name,batch_status,update_time) values(" +
						"to_date('"+DateUtils.format(bizDate, DateUtils.DATE_PATTERN_S)+"','yyyy-MM-dd'),'"+jobFullName+"','"
						+batchStatus+"',to_date('"+DateUtils.format(updateDateTime, DateUtils.DEFAULT_PATTERN_S)+"','yyyy-MM-dd hh24:mi:ss'))";
				jdbcTemplate.execute(insertSql);
				jdbcTemplate.queryForList(sqlQuery);
			}catch(Exception e){
				logger.info(e.toString());
				logger.info("异常处理。。。");
				jdbcTemplate.update(updateSql);
			}
		}
		}catch(Exception e){
			logger.info(e.toString());
			throw e;
		}
    }
   
  
    

    
    
    private static String getRemoteTableName(String tableName) {
			return tableName + "@" + DBLINK_NAME_INTERFACE;
		}

}