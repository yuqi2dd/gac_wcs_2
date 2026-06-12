package workbench.functions.cases.services;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;

public class TaskTypeSqls {

	 static SQL positionsByTaskTypeID(String taskTypeId){
		return
		SQL.begin().sql(" select p.POSITION_ID from SM_POSITION_TASK_TYPE P ")
				   .sql(" where p.TASK_TYPE_ID=? ",taskTypeId)
		   .end();
	}
	 static SQL positionsByTaskTypeID(List groupList){
		/* return
		 SQL.begin().sql(" select p.POSITION_ID from SM_POSITION_TASK_TYPE P ")
		 .sql(" where p.TASK_TYPE_ID=? ",taskTypeId)
		 .end();*/
		 throw new UnsupportedOperationException();
	 }
	 static SQL positionsScaleByTaskTypeID(String taskTypeId){
		 return
		 SQL.begin().sql(" select p.POSITION_ID,p.scale from SM_POSITION_TASK_TYPE P ")
		 .sql(" where p.TASK_TYPE_ID=? ",taskTypeId)
		 .end();
	 }
	
	static SQL positionUserCount(){
		return
		   SQL.begin().sql(" select p.position_id, nvl(count(up.user_id),0) as userCount")
		              .sql(" from sm_position p left join sm_user_position up on p.position_id = up.position_id ")
		              .sql(" group by p.position_id ")
		      .end();
	}
	
	 static SQL availableUserInfo(){
		return
		SQL.begin().sql(" select ui.user_id from sm_userinfo ui")
				.sql(" where ui.isavailable is null or ui.isavailable='Y'")
				.end();
	}
	/**
	 * availabe users count in position
	 * @return
	 */
	 static SQL positionAvailableUserCount(){
		return
		   SQL.begin().sql(" select up.position_id, count(up.user_id) as userCount")
		              .sql(" from sm_user_position up join sm_userinfo ui on  up.user_id= ui.user_id ")
		              .sql(" where (ui.isavailable is null or ui.isavailable = 'Y')")
		              .sql(" group by up.position_id ")
		      .end();
	}
	/**
	 * active tasks' status
	 * @param synonym
	 * @return
	 */
	 static String condActiveTasks(String synonym){
		return synonym+".status_id in ( '300','400','410') ";
	}
	
	static SQL _positionCaseCountAndAmountSum(SQL condPosition){
		return
		SQL.begin().sql(" select p.POSITION_ID, count(cc.case_id) as caseCount, nvl(sum(cc.account_total_amount_deal* cce.exchange_rate),0) as amountSum")
		           .sql(" from cm_collection_case cc,  sm_position p , cm_task t, ct_currency_exchange cce")
		           .sql(" where cc.case_id = t.case_id and t.position_id = p.position_id ")
		           .sql(" and cce.from_currency = cc.account_currency")
		          // .sql(" and t.status_id").in(CaseConstants.ACTIVE_TASK_STATUS_LIST)
		           .sql(" and p.position_id in ").subquery(condPosition)
		           .sql(" group by p.position_id ")
		           .sql(" order by caseCount asc, nvl(amountSum,0) asc ")
		   .end();
	}
	
	static SQL _positionCaseCountAndAmountSum(String taskTypeID){
		return
		SQL.begin().sql(" select p.POSITION_ID, count(cc.case_id) as caseCount, sum(cc.account_total_amount_deal* cce.exchange_rate) as amountSum")
		.sql(" from cm_collection_case cc,  sm_position p , cm_task t, ct_currency_exchange cce")
		.sql(" where cc.case_id = t.case_id and t.position_id = p.position_id ")
		 .sql(" and cce.from_currency = cc.account_currency")
		//.sql(" and t.status_id").in(CaseConstants.ACTIVE_TASK_STATUS_LIST)
		.sql(" and t.task_type_id = ?",taskTypeID)
		.sql(" and p.position_id in ").subquery(positionsByTaskTypeID(taskTypeID))
		.sql(" group by p.position_id ")
		.end();
	}
	
	public static SQL positionProportionCaseCountAndAmountSumInOrder(String taskTypeID){
		
		return 
		SQL.begin().sql(" select y.position_id, nvl(x.caseCount/y.scale,0), nvl(x.amountSum/y.scale,0),y.scale ")
		.sql(" from ").subquery(positionsScaleByTaskTypeID(taskTypeID)).sql(" y left join ")
		.subquery(_positionCaseCountAndAmountSum(taskTypeID)).sql(" x ")
		.sql(" on x.position_id = y.position_id ")
		//.sql(" where y.position_id in ").subquery(condPosition)
		.sql(" order by nvl(x.caseCount/y.scale,0) asc, nvl(x.amountSum/y.scale,0) asc ")
		.end();
	}
	public static SQL positionProportionCaseCountAndAmountSumInOrder(String taskTypeID,List withinPosition){
		return 
		SQL.begin().sql(" select y.position_id, nvl(x.caseCount/y.scale,0), nvl(x.amountSum/y.scale,0),y.scale ")
		.sql(" from ").subquery(positionsScaleByTaskTypeID(taskTypeID)).sql(" y left join ")
		.subquery(_positionCaseCountAndAmountSum(taskTypeID)).sql(" x ")
		.sql(" on x.position_id = y.position_id ")
		.sql(" where y.position_id in ").subquery(getInSubQuery(withinPosition))
		.sql(" order by nvl(x.caseCount/y.scale,0) asc, nvl(x.amountSum/y.scale,0) asc ")
		.end();
	}
	
	static SQL getInSubQuery(List list){
		StringBuffer sb = new StringBuffer();
		Iterator it = list.iterator();
		while(it.hasNext()){
			sb.append("'").append(it.next().toString()).append("'").append(",");
		}
		if(sb.length()>0){
			sb.deleteCharAt(sb.length()-1);
		}
		return SQL.begin().sql(sb.toString()).end();

	}
	
	static SQL positionAvgCaseCountAndAmountSumInOrder(SQL condPosition){
		return 
		SQL.begin().sql(" select y.position_id, nvl(x.caseCount/y.userCount,0), nvl(x.amountSum/y.userCount,0),y.userCount ")
		        .sql(" from ").subquery(positionUserCount()).sql(" y left join ")
		        .subquery(_positionCaseCountAndAmountSum(condPosition)).sql(" x ")
		        .sql(" on x.position_id = y.position_id ")
		        .sql(" where y.position_id in ").subquery(condPosition)
		        .sql(" order by x.caseCount/y.userCount asc, nvl(x.amountSum/y.userCount,0) asc")
		    .end();
	}
	 static SQL _positionAllCaseCountAndAmountSumInOrder(SQL condPosition){
		 return 
			SQL.begin().sql(" select y.position_id, nvl(x.caseCount,0), nvl(x.amountSum,0),y.userCount ")
			        .sql(" from ").subquery(positionUserCount()).sql(" y left join ")
			        .subquery(_positionCaseCountAndAmountSum(condPosition)).sql(" x ")
			        .sql(" on x.position_id = y.position_id ")
			        .sql(" where y.position_id in ").subquery(condPosition)
			        .sql(" order by x.caseCount/y.userCount asc, nvl(x.amountSum/y.userCount,0) asc")
			    .end();
	}
	
	static SQL _positionAvailUserCaseCountAndAmountSum(SQL condPosition){
		
		
		// this sql statement can be tested in pl/sql 
		return
		SQL.begin().sql(" select p.POSITION_ID, count(cc.case_id) as caseCount, nvl(sum(cc.account_total_amount_deal),0) as amountSum")
		           .sql(" from cm_collection_case cc, cm_task t, sm_position p ")
		           .sql(" where cc.case_id = t.case_id ")
		           .sql(" and ").sql(condActiveTasks("t"))
		           .sql(" and t.position_id = p.position_id ")
		           .sql(" and p.position_id in ").subquery(condPosition)
		           .sql(" and (t.user_id is null or t.user_id in ").subquery(availableUserInfo())
		           .sql(" )")
		           .sql(" group by p.position_id ")
		   .end();
	}
	/**
	 * 
	 * @param positionID
	 * @param manageLevel
	 * @return
	 * @deprecated
	 */
	public static SQL userAvailableCaseCountAndAmountSumInOrder(String positionID,String manageLevel){
		return
		SQL.begin().sql(" select x.user_id, nvl(y.caseCount,0) as caseCount, nvl(y.amountSum,0) as amountSum")
		.sql(" from ").subquery(userAvailableInPosition(positionID,manageLevel)).sql(" x left join ")
		.subquery(_userAllCaseCountAndAmountSumInOrder(positionID,manageLevel)).sql(" y  on x.user_id = y.user_id ")
		.sql(" order by  caseCount asc, nvl(amountSum,0) asc ")
		.end();
	}
	public static SQL userAvailableCaseCountAndAmountSumInOrder(String positionID,List manageLevel){
		return
		SQL.begin().sql(" select x.user_id, nvl(y.caseCount,0) as caseCount, nvl(y.amountSum,0) as amountSum")
		.sql(" from ").subquery(userAvailableInPosition(positionID,manageLevel)).sql(" x left join ")
		.subquery(_userAllCaseCountAndAmountSumInOrder(positionID,manageLevel)).sql(" y  on x.user_id = y.user_id ")
		.sql(" order by  caseCount asc, nvl(amountSum,0) asc ")
		.end();
	}
	
	 static SQL _userAvailableCaseCountAndAmountSumInOrder(String positionID,String manageLevel){
		return
		SQL.begin().sql(" select up.user_id, count(cc.case_id) as caseCount, nvl(sum(cc.account_total_amount_deal),0) as amountSum")
					.sql(" from cm_collection_case cc, cm_task t, sm_user_position up ")
					.sql(" where cc.case_id = t.case_id ")
					.sql(" and ").sql(condActiveTasks("t"))
					.sql(" and t.position_id = up.position_id ")
					.sql(" and up.position_id =? ",positionID)
					.sql(" and t.user_id = up.user_id ")
					.sql(" and  t.user_id in ").subquery(userAvailableInPosition(positionID,manageLevel))
					.sql(" group by up.user_id ")
					.sql(" order by  caseCount asc, nvl(amountSum,0) asc ")
		.end();
	}
	/**
	 * 
	 * @param positionID
	 * @param manageLevel
	 * @return
	 * @deprecated
	 */
	 static SQL _userAllCaseCountAndAmountSumInOrder(String positionID,String manageLevel){
		return
		SQL.begin().sql(" select up.user_id, count(cc.case_id) as caseCount, nvl(sum(cc.account_total_amount_deal),0) as amountSum")
					.sql(" from cm_collection_case cc, cm_task t, sm_user_position up ")
					.sql(" where cc.case_id = t.case_id ")
					.sql(" and ").sql(condActiveTasks("t"))
					.sql(" and t.position_id = up.position_id ")
					.sql(" and up.position_id =? ",positionID)
					.sql(" and t.user_id = up.user_id ")
					.sql(" and  t.user_id in ").subquery(userAllInPosition(positionID,manageLevel))
					.sql(" group by up.user_id ")
					.sql(" order by  caseCount asc, nvl(amountSum,0) asc ")
		.end();
	}
	 static SQL _userAllCaseCountAndAmountSumInOrder(String positionID,List manageLevel){
		 return
		 SQL.begin().sql(" select up.user_id, count(cc.case_id) as caseCount, nvl(sum(cc.account_total_amount_deal* cce.exchange_rate),0) as amountSum")
		 .sql(" from cm_collection_case cc, cm_task t, sm_user_position up,ct_currency_exchange cce ")
		 .sql(" where cc.case_id = t.case_id ")
		 .sql(" and cce.from_currency = cc.account_currency")
		 .sql(" and ").sql(condActiveTasks("t"))
		 .sql(" and t.position_id = up.position_id ")
		 .sql(" and up.position_id =? ",positionID)
		 .sql(" and t.user_id = up.user_id ")
		 .sql(" and  t.user_id in ").subquery(userAllInPosition(positionID,manageLevel))
		 .sql(" group by up.user_id ")
		 .sql(" order by  caseCount asc, nvl(amountSum,0) asc ")
		 .end();
	 }
	public static SQL userAllCaseCountAndAmountSumInOrder(String positionID,List manageLevel){
		return
		SQL.begin().sql(" select x.user_id, nvl(y.caseCount,0) as caseCount, nvl(y.amountSum,0) as amountSum")
		.sql(" from ").subquery(userAllInPosition(positionID,manageLevel)).sql(" x left join ")
		.subquery(_userAllCaseCountAndAmountSumInOrder(positionID,manageLevel)).sql(" y  on x.user_id = y.user_id ")
		.sql(" order by  caseCount asc, amountSum asc ")
		.end();
	}
	
	public static SQL positionAllcaseCountAndAmountSumInOrder(String taskTypeID){
		return _positionAllCaseCountAndAmountSumInOrder(positionsByTaskTypeID(taskTypeID));
	}
	public static SQL positionAllcaseCountAndAmountSumInOrder(String taskTypeID,List withinPosition){
		return _positionAllCaseCountAndAmountSumInOrder(getInSubQuery(withinPosition));
	}
	
	public static SQL positionAvgCaseCountAndAmountSumInOrder(String taskTypeID){
		return positionAvgCaseCountAndAmountSumInOrder(positionsByTaskTypeID(taskTypeID));
	}
	/*public static SQL positionAvgCaseCountAndAmountSumInOrder(List groupList){
		return positionAvgCaseCountAndAmountSumInOrder(positionsByTaskTypeID(groupList));
	}*/
	public static SQL positionAvailableUserAvgCaseCountAndAmountSumInOrder(String taskTypeID){
		return positionAvailableUserAvgCaseCountAndAmountSumInOrder(positionsByTaskTypeID(taskTypeID));
	}
	/**
	 * Get position, order by user's average CaseCount,Amount in the position 
	 * @param condPosition
	 * @return
	 */
	static SQL positionAvailableUserAvgCaseCountAndAmountSumInOrder(SQL condPosition){
			return 
			SQL.begin().sql(" select y.position_id, x.caseCount/y.userCount, x.amountSum/y.userCount,y.userCount ")
			        .sql(" from ").subquery(positionAvailableUserCount()).sql(" y left join ")
			        .subquery(_positionAvailUserCaseCountAndAmountSum(condPosition)).sql(" x ")
			        .sql(" on x.position_id = y.position_id ")
			        .sql(" where y.position_id in ").subquery(condPosition)
			        .sql("  order by x.caseCount/y.userCount asc, x.amountSum/y.userCount asc")
			    .end();
	}
	/**
	 * Get available users in position
	 * @param positionID
	 * @param manageLevel
	 * @return
	 * @deprecated
	 */
	 static SQL userAvailableInPosition(String positionID,String manageLevel){
		return SQL.begin().sql(" select u.user_id from SM_userinfo u  join SM_user_position up  on  u.user_id = up.user_id ")
						.sql(" where up.position_id =? ",positionID)
						.sql(" and u.ml_code = ? ",manageLevel)
						.sql(" and (u.isavailable is null or u.isavailable = 'Y')")
					.end();
	}
	 
	 static SQL userAvailableInPosition(String positionID,List manageLevel){
		 return SQL.begin().sql(" select u.user_id from SM_userinfo u  join SM_user_position up  on  u.user_id = up.user_id ")
		 .sql(" where up.position_id =? ",positionID)
		 .sql(" and u.ml_code ").in(manageLevel)
		 .sql(" and (u.isavailable is null or u.isavailable = 'Y')")
		 .end();
	 }
	/**
	 * Get all users in Position
	 * @param positionID
	 * @param manageLevel
	 * @return
	 * @deprecated
	 */
	 static SQL userAllInPosition(String positionID,String manageLevel){
			return SQL.begin().sql(" select u.user_id from SM_userinfo u  join SM_user_position up  on  u.user_id = up.user_id ")
							.sql(" where up.position_id =? ",positionID)
							.sql(" and u.ml_code = ?",manageLevel)
							.end();
		}
	 static SQL userAllInPosition(String positionID,List manageLevel){
		 return SQL.begin().sql(" select u.user_id from SM_userinfo u  join SM_user_position up  on  u.user_id = up.user_id ")
		 .sql(" where up.position_id =? ",positionID)
		 .sql(" and u.ml_code ").in(manageLevel)
		 .end();
	 }
	 /**
	  * Get user's tasks in active status
	  * @param userID
	  * @return
	  */
	public  static SQL userActiveTasks(String userID){
		 return SQL.begin().sql(" select task.task_id as taskID from cm_task task where ")
		 					.sql(" task.user_id = ?",userID)
		 					.sql(" and ")
		 					.sql(condActiveTasks("task"))
		 					.end();
	 }
	 /**
	  * Get user's tasks in pending status
	  */
	 public static SQL userPendingTasks(String userID){
		 return SQL.begin().sql(" select task.task_id as taskID from cm_task task where ")
							 .sql(" task.user_id = ?",userID)
		 					.sql(" and task.status_id in ('300')")
		 					.end();
	 }
	 
	 public static SQL taskInfo(String taskTypeId)
	 {
		 return SQL.begin()
		 	.sql("select task.position_id, task.task_id, task.case_id, cc.account_total_amount_deal ")
		 			.sql("from cm_task task, cm_collection_case cc ")
		 			.sql("where task.case_id = cc.case_id and task.position_id ")
		 			.sql("in (select position_id from sm_position_task_type where task_type_id=?) ",taskTypeId)
		 			.sql("order by task.position_id")
		 	.end();
	 }
	 public static SQL positionAndScale(String taskTypeId)
	 {
		 return SQL.begin()
		 		.sql("select position_id, scale from sm_position_task_type where task_type_id=? ",taskTypeId)
		 		.end();
	 }
	 
	 public static SQL statisticByTaskType(String taskTypeId, Collection positionIds)
	 {
		 return SQL.begin().sql("select x.pname, x.sum1, x.sum2, y.sum3, x.scale from ")
		 	.subquery(taskCountGroupByPosition(taskTypeId, positionIds))
		 	.sql(" x left join ")
		 	.subquery(sumAmountGroupByPosition(taskTypeId, positionIds))
		 	.sql(" y on x.pid = y.pid")
		 	.end();
	 }
	 static SQL sumAmountGroupByPosition(String taskTypeId, Collection positionIds)
	 {
		 SqlBuilder temp = SQL.begin().sql("select rt.position_id pid, sum(rt.account_total_amount_deal) sum3 from ( ")
		 		.sql("select distinct task.position_id, cc.case_id, cc.account_total_amount_deal * ex.exchange_rate account_total_amount_deal from cm_task task, cm_collection_case cc, ct_currency_exchange ex ") 
				.sql("where task.case_id = cc.case_id and cc.account_currency=ex.from_currency and task.task_type_id= ? and task.status_id in ", taskTypeId)
				.sql("('300','400','410')");
		 if(positionIds!=null)
			 temp = temp.sql("and task.position_id ").in(positionIds);
	     
		 return temp.sql(") rt group by rt.position_id").end();
		 
	 }
	 static SQL taskCountGroupByPosition(String taskTypeId, Collection positionIds)
	 {
		 SqlBuilder temp = SQL.begin().sql("select ptt.position_id pid, ptt.scale scale, ptt.position_name pname, ")
	 		.sql("sum(case when task.status_id='300' then 1 else 0 end) sum1, ")
	 		.sql("sum(case when task.status_id in ('300','400','410') then 1 else 0 end) sum2 ")
			.sql("from ").subquery(test2(taskTypeId)).sql(" ptt left join cm_task task on ptt.position_id=task.position_id and ptt.task_type_id=task.task_type_id ")
			.sql("where ptt.task_type_id= ? ",taskTypeId);
		 if(positionIds!=null)
			 temp = temp.sql("and ptt.position_id ").in(positionIds);
		 return temp.sql("group by ptt.position_id, ptt.position_name, ptt.scale").end();
//		 return SQL.begin().sql("select ptt.position_id pid, ptt.scale scale, ptt.position_name pname, ")
//		 		.sql("sum(case when task.status_id='300' then 1 else 0 end) sum1, ")
//		 		.sql("sum(case when task.status_id in ('300','400','410') then 1 else 0 end) sum2 ")
//				.sql("from ").subquery(test2(taskTypeId)).sql(" ptt left join cm_task task on ptt.position_id=task.position_id and ptt.task_type_id=task.task_type_id ")
//				.sql("where ptt.task_type_id= ? ",taskTypeId)
//				.sql("and ptt.position_id ").in(positionIds)
//				.sql("group by ptt.position_id, ptt.position_name, ptt.scale").end();
	}
	 
	 static SQL test2(String taskTypeId)
	 {
		 return SQL.begin().sql("select p.position_id, p.position_name, ")
		 		.sql("pt.scale, pt.task_type_id from sm_position p, ")
		 		.sql("sm_position_task_type pt where p.position_id=pt.position_id ")
		 		.sql("and pt.task_type_id=?",taskTypeId).end();
	 }
	 
//	 static SQL test3(String taskTypeId, Collection )
	 
	public static void toBeDel(String args[]){
		positionUserCount().dump();
	}
}