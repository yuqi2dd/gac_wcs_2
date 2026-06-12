package net.atos.wcs.batch.casehandler;

import java.awt.List;

import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class UpdateCaseHandlerJob extends JobTask{
	@Override
	
	/**更新案件的更进人
	 * @author 余琦
	 */
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始更新外包、诉讼的更进人");
		//查询外包任务案件
		String dropSql="delete from cm_case_handler";
		String outsourceSql="insert into cm_case_handler " +
				"select 'OUTSR_COLL',cca.user_id,cca.position_id,caseinfo.task_id,caseinfo.case_id from ct_csuser_area cca," +
				"(select tt.task_id,tt.case_id,cc.overdue_dd,CC.REGION_CDE " +
				"from th_ru_task tt,cm_case_sum cc " +
				"where tt.task_category_id in (select task_category_id from th_task_category where case_type_id='OUTSR_COLL') " +
				"and  tt.case_id not in (select case_id from th_ru_task where task_category_id='PRE_LITIGA'  and closed_time is null) " +
				"and tt.case_id=cc.case_id " +
				"and tt.closed_time is null) caseinfo " +
				"where cca.area_code=caseinfo.REGION_CDE " +
				" and cca.task_category='OUTSR_COLL'  " +
				" and  cca.od_days_start<=caseinfo.overdue_dd and cca.od_days_end>=caseinfo.overdue_dd " +
				" group by cca.user_id,cca.position_id,caseinfo.task_id,caseinfo.case_id ";
		String litigaSql="insert into cm_case_handler " +
				"select 'LITIG_COLL',cca.user_id,cca.position_id,caseinfo.task_id,caseinfo.case_id from ct_csuser_area cca," +
				"(select tt.task_id,tt.case_id,cc.overdue_dd,CC.REGION_CDE " +
				"from th_ru_task tt,cm_case_sum cc " +
				"where tt.task_category_id in (select task_category_id from th_task_category where case_type_id='LITIG_COLL') " +
				"and tt.case_id=cc.case_id " +
				"and tt.closed_time is null) caseinfo " +
				"where cca.area_code=caseinfo.REGION_CDE " +
				" and cca.task_category='LITIG_COLL' " +
				" and  cca.od_days_start<=caseinfo.overdue_dd and cca.od_days_end>=caseinfo.overdue_dd " +
				" group by cca.user_id,cca.position_id,caseinfo.task_id,caseinfo.case_id ";
		try{
		JdbcTemplateEx.getInstance().execute(dropSql);
		JdbcTemplateEx.getInstance().execute(outsourceSql);
		JdbcTemplateEx.getInstance().execute(litigaSql);
		this.addMessage("外包、诉讼的更进人更新完毕");
		}
		catch(Exception ex){
			System.out.println(ex);
			this.addMessage("外包、诉讼的更进人更新异常");
			this.addMessage("更新异常结束");
		}
		
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
}
