package workbench.functions.cases.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.db.SqlBuilder;
import workbench.entities.constants.WfConstantsImpl;

public class TaskSqls {

	static SQL _countTaskTypeByUser(String userId) {
		return SQL
				.begin()
				.sql(
						"select t.task_type_id as taskTypeId,count(task_type_id) as taskCount from cm_task t")
				.sql(" where t.user_id = ?", userId)
				.sql(
						" and (t.status_id='300' OR T.STATUS_ID='400' OR T.STATUS_ID='TASK_MONITORING' OR T.STATUS_ID='TASK_OPEN') group by t.task_type_id")
				.end();
	}

	static SQL _countPendingTaskOfUser(String userId) {
		return SQL
				.begin()
				.sql(
						"select t.task_type_id as taskTypeId,count(task_type_id) as taskCount from cm_task t")
				.sql(" where t.user_id=?", userId)
				.sql(" and t.status_id='300'").sql(" group by t.task_type_id")
				.end();
	}

	static SQL _userInPosition(String userId) {
		return SQL
				.begin()
				.sql(
						"select up.position_id from sm_user_position up where up.user_id = ?",
						userId).end();
	}

	public static SQL countTaskTypeByUser(String userId) {
		return SQL
				.begin()
				.sql(
						"select c.taskTypeId as typeId,c.taskCount as taskTypeCount,t.task_type_name as typeName ")
				.sql(" from ").subquery(_countTaskTypeByUser(userId)).sql(
						" c , cm_task_type t").sql(
						" where c.taskTypeId = t.task_type_id").end();
	}

	public static SQL countTaskTypeByUserInPosition(String userId) {
		return SQL
				.begin()
				.sql(
						"select ct.typeId,ct.taskTypeCount,ct.typeName,p.position_name as positionName ")
				.sql("from ")
				.subquery(countTaskTypeByUser(userId))
				.sql(" ct,sm_position_task_type pt,sm_position p ")
				.sql(
						"where ct.typeId = pt.task_type_id and pt.position_id = p.position_id and pt.position_id in ")
				.subquery(_userInPosition(userId)).end();
	}

	public static SQL _countTaskTypeListByUser(String userId,String positionId) {
		return SQL
				.begin()
				.sql(
						"select t.task_type_id as taskType,sum(case when status_id='220' and task_hide='N' then 1 else 0 end) as pendingTask,sum(case when status_id in ('220','230','240') then 1 else 0 end) as activeTask from cm_task t where t.user_id =?",
						userId)
				.sql(" and t.position_id =?",positionId)
				.sql(
						" and t.status_id in ('220','230','240') group by t.task_type_id")
				.end();
	}

	public static SQL _countTaskTypeListByPostion(String positionId) {
		return SQL
				.begin()
				.sql(
						"select task_type_id as typeId,sum(case when status_id='220' and task_hide='N'then 1 else 0 end) as pendingTask,sum(case when status_id in ('220','230','240') then 1 else 0 end) as activeTask from cm_task where position_id=?",
						positionId)
				.sql(
						" and task_lock = 0 and status_id in ('220','230','240') group by task_type_id")
				.end();
	}

	public static SQL getTaskTypeListByUser(String userId,String positionId) {
		return SQL
				.begin()
				.sql(
						"select c.taskType,tt.task_type_name as typeName,tt.task_type_assign_method as assignMethod,c.pendingTask as pendingCount,c.activeTask as activeCount from cm_task_type tt,")
				.subquery(_countTaskTypeListByUser(userId,positionId)).sql(
						" c where c.taskType = tt.task_type_id").end();
	}
/**
 * 
 * @param positionId
 * @param userId
 * @return
 */
	public static SQL getTaskTypeListByPosition(String positionId, String userId) {
		return SQL
				.begin()
				.sql(
						"select c.taskType,task_type_name as typeName,task_type_assign_method as assignMethod,c.pending as pendingCount,c.active as activeCount from cm_task_type tt,")
				.sql(
						"(select temp.typeId as taskType,sum(pendingTask)as pending,sum(activeTask) as active from")
				.sql(
						"(select task_type_id as typeId,sum(case when status_id='220'and task_hide='N'then 1 else 0 end) as pendingTask,sum(case when status_id in ('220','230','240') then 1 else 0 end) as activeTask from cm_task where user_id=?",
						userId)
				.sql(" and position_id=?",positionId)
				.sql(
						" and status_id in ('220','230','240') group by task_type_id union ")
				.sql(
						"select task_type_id as typeId,sum(case when status_id='220' and task_hide='N'then 1 else 0 end) as pendingTask,sum(case when status_id in ('220','230','240') then 1 else 0 end) as activeTask from cm_task where position_id=?",
						positionId)
				.sql(
						" and task_lock = 0 and status_id in ('220','230','240') group by task_type_id) temp group by temp.typeId) c where tt.task_type_id = c.taskType")
				.end();
	}
	public static String parseSortTemplate(Element orderBy)
	{
		// TODO Auto-generated method stub
		Map map = new HashMap();
		StringBuffer buffer = new StringBuffer();
		try
		{

			List list = orderBy.elements("table");
			for (Iterator it = list.iterator(); it.hasNext();)
			{
				Element table = (Element) it.next();
				String tableName = table.attributeValue("name");
				//String tableAlias = (String) TABLE_NAME_ALIAS_MAP
						//.get(tableName);
				List temp = table.elements("field");
				for (Iterator itb = temp.iterator(); itb.hasNext();)
				{
					Element field = (Element) itb.next();
					String name = field.attributeValue("name");
					String asc = field.attributeValue("asc");
					asc = "false".equals(asc) ? " desc" : "";
					buffer.setLength(0);// clear
					buffer.append(tableName).append(".").append(name).append(
							asc);
					String seqStr = field.attributeValue("sequence");
					Integer sequence = Integer.valueOf(seqStr);
					map.put(sequence, buffer.toString());
				}
			}
			buffer.setLength(0);
			for (int i = 1; i <= map.size(); i++)
			{
				String fragment = (String) map.get(new Integer(i));
				buffer.append(fragment).append(",");
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return "order by " + buffer.substring(0, buffer.length() - 1);
	}
	public static SQL getActiveList(String taskTypeId,String userId,String positionId)
	{
		List paras=new ArrayList(3);
		SQLMapService.getSQLClassByName("",paras);
		return null;
	}
	public static SQL getGroupActiveList(String taskTypeId, String userId,String positionId) {
		List paras=new ArrayList(3);
		paras.add(taskTypeId);
		paras.add(positionId);
		paras.add(userId);
		return SQLMapService.getSQLClassByName("listGroupActiveTasks_Aps",paras);
	}

	public static SQL getUserActiveList(String taskTypeId, String userId,String positionId) {
		List paras=new ArrayList(3);
		paras.add(userId);
		paras.add(taskTypeId);
		paras.add(positionId);
		return SQLMapService.getSQLClassByName("listUserActiveTasks_Aps",paras);
		/*return SQL
				.begin()
				.sql(
						"select task.task_id as taskID, aps.case_id as caseID,aps.p_name_ch as customerName,aps.p_paper_id as numberID,cc.card_category_name as cardCategory,ac.aps_case_type_name as caseType,task.status_id as statusID,task.task_start_date as createTime ")
				.sql(
						"from cm_task task,cm_aps_case aps,cm_case case,cm_task_type tt,ct_card_category cc,cm_aps_case_type ac")
				.sql(
						" where task.case_id = aps.case_id and aps.case_id=case.case_id and task.task_type_id=tt.task_type_id and aps.card_category_id= cc.card_category_id and aps.aps_case_type_id=ac.aps_case_type_id")
				.sql(" and task.task_type_id = ?", taskTypeId).sql(
						" and task.status_id in ('220','230','240') and ").sql(
						"task.user_id =?", userId).end();*/
	}

	public static SQL getTasksByCategory(String caseId, String taskCategoryId) {
		return SQL
				.begin()
				.sql(
						"select t.task_id as taskId from cm_task t,cm_case c,ct_task_category tc,cm_task_type tt ")
				.sql(
						"where t.task_type_id = tt.task_type_id and t.case_id = c.case_id and tt.category_id= tc.category_id and ")
				.sql("tc.category_id =?", taskCategoryId).sql(
						" and c.case_id=?", caseId).sql(
						" order by t.task_start_date desc").end();
	}

	public static SQL getTaskTypeListNoParent(String taskTypeId) {
		return SQL
				.begin()
				.sql(
						"select task_type_id as taskTypeId,task_type_name as taskTypeName from cm_task_type")
				.sql(" where task_type_id <>?", taskTypeId).end();
	}

	public static SQL getCaseByCustomer(String customerId) {
		return SQL
				.begin()
				.sql(
						"select c.p_name_ch,  c.p_name_en, c.p_paper_id, c.card_category_id, c.card_type_id,c.is_supplementary_app,c.L_RMB, c.l_rmb_cash, c.l_usd,c.l_usd_cash from cm_aps_case_hs c ")
				.sql("where p_paper_id=? ", customerId).end();
	}
	//for Manual transmit, to find all the task types which belong to Hang_collection and not the specified taskType 
	public static SQL getTaskTypeListForHangCol(String taskTypeId) {
		
		return SQL.begin()
		       .sql("select task_type_id as taskTypeId,task_type_name as taskTypeName,category_id as categoryId from cm_task_type")
		       .sql(" where category_id=?",WfConstantsImpl.getInstance().getTaskCategoryHangCase())
		       .sql(" and task_type_id<>?",taskTypeId)
		       .end();
//		return SQL
//				.begin()
//				.sql(
//						"select task_type_id as taskTypeId,task_type_name as taskTypeName from cm_task_type")
//				.sql(" where category_id = 'HANG_COLLECTION' and task_type_id <>?", taskTypeId).end();
	}
	
	public static SQL getTaskTypeListForHangCol4TMF(String taskTypeId) {
		String cannotMannulTransmitList = "AG_RES_ASQ,AG_DFP_QUE,F_ZG_QUEUE,AG_YFP_QUE,AG_CFP_QUE,AG_YAC_QUE,HX_YHX_QUE,SATISFY_OP";
		
		SQL sql = SQL.begin()
		       .sql("select ctt.task_type_id as taskTypeId,ctt.task_type_name as taskTypeName,ctt.category_id as categoryId from cm_task_type ctt")
		       .sql(" where category_id=?",WfConstantsImpl.getInstance().getTaskCategoryHangCase())
		       .sql(" and task_type_id<>?",taskTypeId)
		       .end();
		SQL sql2 = SQL.begin().sql(" and not exists (select 1 from cm_task_type ctt2 where ctt2.task_type_id = ctt.task_type_id and ctt2.task_type_id").in(cannotMannulTransmitList.split(",")).sql(")").end();
		return sql.extend(sql2);
	}
	
	
	public static SQL getTaskTypeListForChefCol(String taskTypeId) {
		SqlBuilder sqlbuild = SQL.begin().sql("select task_type_id as taskTypeId,task_type_name as taskTypeName,category_id as categoryId from cm_task_type")
				.sql(" where category_id=?",WfConstantsImpl.getInstance().getTaskCategoryHangCase());
		if(!taskTypeId.equals(""))	sqlbuild = sqlbuild.sql(" and 1=1 and task_type_id<>?",taskTypeId);
		return sqlbuild.end();
	}	

}
