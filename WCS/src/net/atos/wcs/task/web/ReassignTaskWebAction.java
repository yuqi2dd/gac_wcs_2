package net.atos.wcs.task.web;

import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.reassignps.PsReasignHistory;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskHelper;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.web.QueryWebAction;
import workbench.utils.DateUtils;

public class ReassignTaskWebAction extends QueryWebAction {

		
	public Object actQueryUser(){
		String positionId=request("positionId").stringValue();
		SQL sql = SQL.begin().sql("select o from User o,UserPosition u where o.userId=u.id.userId and u.id.positionId=?",positionId).end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);
		StringBuffer sb = new StringBuffer();
		sb.append("--");
		for(Iterator<?> it=list.iterator();it.hasNext();){
			User u = (User)it.next();
			sb.append(","+u.getUserId()+"");
		}
		this.setTransientVar("ajaxString", sb.toString());
		return finish();
	}
	
	public Object actReassign(){
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		
		String currUserId = "SYSTEM";
		
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,false);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select objth_ru_task.task_Id "+fromSql;
				SQL newSql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					newSql.getParams().addAll(sql.getParams());
				taskList = (List<String>)JdbcTemplateEx.getInstance().findScalar(newSql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		String positionId = request("selPosition").stringValue();
		String userId = request("selUser").stringValue();
		String assignMethod = request("assignMethod").stringValue();
		if(assignMethod.equals("GROUP")){
			userId = null;
		}
		TaskHelper.batchReassign(taskList, currUserId, positionId, userId);
		
		String url = "base/task/reassign/reassignquery.jsp?objectName=ReassignTask&objectEvent=View&queryType=reAssignTaskQuery";
		this.setTransientVar("redirect", url);
		
		return this.actView();
	}
	
	public Object actDoQuery() {
		String queryType = request("queryType").stringValue();
		Map paramMap = getRequest().getParameterMap();
		Map<String,String>  operatorMap = new HashMap(); 
		Map<String,String>  valueMap = new HashMap(); 
		String orderField=null;
		String orderSort=null;
		for (Iterator iterator = paramMap.keySet().iterator(); iterator.hasNext();) {
			String key = (String) iterator.next();
			String value = request(key).stringValue();
			if(value!=null&&value.length()>0){
				value=value.trim();
			}
			if(key.startsWith("OP_")) {
				operatorMap.put(key.replaceAll("OP_", ""), value);
			}else if(key.startsWith("VALUE_")) {
				valueMap.put(key.replaceAll("VALUE_", ""), value);
			}else if (key.startsWith("ORDERBY_")) {
				orderField=value;
			}else if (key.startsWith("ORDERSORT_")) {
				if(value.equalsIgnoreCase("A"))
					orderSort=" asc ";
				else
					orderSort=" desc ";
			}else {
				//ignore
			}
		}
		QueryDefinition queryDefinition=super.getQueryService().findQueryDefinition(queryType);

		prepareQuery(operatorMap, valueMap, queryDefinition);
		
		SQL sql=super.getQueryService().buildCustomizedSQL(queryDefinition, operatorMap,valueMap,orderField,orderSort);
		
		//sql = prepareSQL(sql);
		
		getHttpSession().setAttribute("searchSQL",sql);
		System.out.println(queryDefinition.getResultFields());
		getHttpSession().setAttribute("resultFields",queryDefinition.getResultFields());
		getHttpSession().setAttribute("queryType", queryType);
		
		//SQL extOrderby=SQL.begin().sql(" rownum asc").end();
		//sql=sql.extend(extOrderby);
		
		// BUG:HGF060
		this.pageSize = 50;
		
		makePager_SQL(sql);
		syncItemPos();
		this.getInfo();
		return success();
	}
	
	private void getInfo(){
		//SQL sql3 = new SQL("select p from Position p where p.isOutsource!='Y'");
		//List<?> positionList = HibernateTemplateEx.getInstance().findByHQL(sql3);
		String taskCategoryId = request("taskCategoryId").stringValue();
		List<?> positionList = getPositionList(taskCategoryId);
		this.setTransientVar("positionList", positionList);
		if(StringUtils.isNotBlank(taskCategoryId)){
			TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
			this.setTransientVar("taskCategory", taskCategory);
		}
	}
	public Object actPageMoveNext(){
		super.actPageMoveNext();
		this.getInfo();
		
		dealParams4PSTasks();
		return finish();
	}
	
	public Object actPageMovePrev(){
		
		super.actPageMovePrev();
		this.getInfo();
		
		dealParams4PSTasks();
		return finish();
	}
	
	public Object actPageMoveTo(){
		super.actPageMoveTo();
		this.getInfo();
		
		dealParams4PSTasks();
		
		return finish();
		
	}
	
	private List<?> getPositionList(String taskCategoryId){
		List<?> positionList = null;
		if( StringUtils.equals(taskCategoryId, TaskConstant.CFV_FIELD_CATEGORY)){
				//||taskCategoryId.equals(TaskConstant.CFV_CONTROLLER_CATEGORY)){
			
			SqlBuilder sb = SQL.begin().sql("select p.POSITION_ID as positionId,p.POSITION_NAME as positionName from SM_POSITION p,ct_field_city fc where p.POSITION_ID = fc.POSITION_ID");
			if(taskCategoryId.equals(TaskConstant.CFV_FIELD_CATEGORY))
				sb.sql(" and fc.IS_CONTROLLER=?","N");
			else
				sb.sql(" and fc.IS_CONTROLLER=?","Y");
			sb.sql(" group by p.POSITION_ID,p.POSITION_NAME");
			SQL sql = sb.end();
			positionList = JdbcTemplateEx.getInstance().find(sql);
		} else {
			SQL sql = SQL.begin().sql("select p.POSITION_ID as positionId,p.POSITION_NAME as positionName from SM_POSITION p,TH_TASK_CATEGORY_POSITION tcp")
					.sql(" where p.POSITION_ID = tcp.POSITION_ID and tcp.TASK_CATEGORY_ID=?", taskCategoryId)
					.sql(" group by p.POSITION_ID,p.POSITION_NAME")
					.end();
			
			positionList = JdbcTemplateEx.getInstance().find(sql);
		}
		return positionList;
	}
	
	/**
	 * 外包诉讼跟进人重分配需要的参数
	 * @return
	 */
	private SQL dealParams4PSTasks(){
		String caseType = request("caseType").stringValue();  // 案件类型, 外包或者诉讼
		String bpName = request("bpName").stringValue();      // 借款人名字
		String province = request("province").stringValue(); 
		String city = request("city").stringValue();
		String region = request("region").stringValue();
		String taskUser = request("taskUser").stringValue();  // 任务负责人名字
		String psName = request("psName").stringValue();      // 跟进专员的名字
		
		String overDueDD_start = request("overDueDD_start").stringValue(); 
		String overDueDD_end = request("overDueDD_end").stringValue();
		String overDueAmt_start = request("overDueAmt_start").stringValue();
		String overDueAmt_end = request("overDueAmt_end").stringValue();  
		String lastActionCode = request("lastActionCode").stringValue();
		String contractNo = request("contractNo").stringValue();


		SqlBuilder sqlBuilder = SQL.begin().sql("select  tt.*, cs.*, cr.region_name," +
				" (case when su.user_name_cn is not null then su.user_name_cn when pos.position_name is not null then pos.position_name when psu.user_name_cn is not null then psu.user_name_cn else '' end) as user_name_cn," +
				" pos.position_name, psu.user_name_cn as follow_up_ps_n")
	          .sql(" from th_ru_task tt inner join cm_case_sum cs on tt.CASE_ID=cs.CASE_ID ")
	          .sql(" inner join TH_TASK_CATEGORY ttc on tt.task_Category_Id= ttc.task_Category_Id ") 
	         .sql(" inner join CT_REGION cr on cs.region_Cde=cr.region_Code")
	         .sql(" left join sm_user su on tt.user_Id=su.user_Id") 
	         .sql(" left join sm_position pos on tt.position_Id=pos.position_Id")
	         .sql(" left join sm_user psu on tt.follow_up_ps = psu.user_id")
		     .sql(" where tt.closed_Time is null ");
		
       
		// 缺省列出外包的案件
		if(StringUtils.isBlank(caseType)){
			caseType="OUTSR_COLL";
			
		}
		sqlBuilder.sql(" and ttc.case_Type_Id=? ", caseType);
		
		if(StringUtils.isNotBlank(bpName)){
			sqlBuilder.sql(" and cs.business_Partner_Nme like '%").sql(bpName).sql("%'");
		}
		
		if(StringUtils.isNotBlank(province)){
			sqlBuilder.sql(" and cs.state_Nme like '%").sql(province).sql("%'");
		}
		
		if(StringUtils.isNotBlank(city)){
			sqlBuilder.sql(" and cs.city_Nme like '%").sql(city).sql("%'");
		}

		if(StringUtils.isNotBlank(contractNo)){
			sqlBuilder.sql(" and cs.contract_no like '%").sql(contractNo).sql("%'");
		}
		
		

		if(StringUtils.isNotBlank(overDueDD_start)&&StringUtils.isNotBlank(overDueDD_end)){
			sqlBuilder.sql(" and cs.OVERDUE_DD between ? and ?",overDueDD_start,overDueDD_end);
		}
		
		if(StringUtils.isNotBlank(overDueAmt_start)&&StringUtils.isNotBlank(overDueAmt_end)){
			sqlBuilder.sql(" and cs.TOTAL_OD_AMT between ? and ?",overDueAmt_start,overDueAmt_end);
		}
		
		if(StringUtils.isNotBlank(lastActionCode)){
			sqlBuilder.sql(" and cs.last_collection_code = ?",lastActionCode);
		}
		
		
		if(StringUtils.isNotBlank(region)){
			sqlBuilder.sql(" and cr.region_name like '%").sql(region).sql("%'");
		}
		
		if(StringUtils.isNotBlank(taskUser)){
			sqlBuilder.sql(" and (su.user_name_cn like '%").sql(taskUser).sql("%'");
			sqlBuilder.sql("  or pos.position_name like '%").sql(taskUser).sql("%')");
		}
		
		if(StringUtils.isNotBlank(psName)){
			sqlBuilder.sql(" and psu.user_name_cn like '%").sql(psName).sql("%'");
		}
		
		this.setTransientVar("caseType", caseType);
		this.setTransientVar("bpName", bpName);
		this.setTransientVar("province", province);
		this.setTransientVar("city", city);
		this.setTransientVar("region", region);
		this.setTransientVar("taskUser", taskUser);
		this.setTransientVar("psName", psName);
		this.setTransientVar("overDueDD_start", overDueDD_start);
		this.setTransientVar("overDueDD_end", overDueDD_end);
		this.setTransientVar("overDueAmt_start", overDueAmt_start);
		this.setTransientVar("overDueAmt_end", overDueAmt_end);
		this.setTransientVar("lastActionCode", lastActionCode);
		this.setTransientVar("contractNo", contractNo);
		
		return sqlBuilder.end();
	}
	
	/**
	 * 列出各专员跟进的任务
	 * 
	 * @return
	 */
	public Object actQueryPSTasks() {
		
		SQL sql=dealParams4PSTasks();
        this.pageSize = 50;
		
		makePager_SQL(sql);
				
		return finish();
	}

	
	public Object actQueryPSTasksForUser() {
		String userId = this.getUserId();
		SQL sql=dealParams4PSTasksForUser(userId);
        this.pageSize = 50;
		
		makePager_SQL(sql);

		SQL rownumsqlUserStr = SQL.begin().sql("SELECT rownum,temp.task_Id from (").sql(sql).sql(") temp").end();
		//将查询来的任务列表按序号排列起来
		List list=JdbcTemplateEx.getInstance().find(rownumsqlUserStr);
		if(TaskManagerWebAction.taskListMap.containsKey(userId)){//如果缓存里有当前用户的记录，则删除该用户的任务列表存储记录
			TaskManagerWebAction.taskListMap.remove(userId);
		}
		TaskManagerWebAction.taskListMap.put(userId,list);		
		return finish();
	}

	
	
	private SQL dealParams4PSTasksForUser(String userId) {
		
		

		/*SqlBuilder sqlBuilder = SQL.begin().sql("select  rownum,tt.*, cs.*, cr.region_name, su.user_name_cn, pos.position_name, psu.user_name_cn as follow_up_ps_n")
	          .sql(" from th_ru_task tt inner join cm_case_sum cs on tt.CASE_ID=cs.CASE_ID ")
	          .sql(" inner join TH_TASK_CATEGORY ttc on tt.task_Category_Id= ttc.task_Category_Id ") 
	         .sql(" inner join CT_REGION cr on cs.region_Cde=cr.region_Code")
	         .sql(" left join sm_user su on tt.user_Id=su.user_Id") 
	         .sql(" left join sm_position pos on tt.position_Id=pos.position_Id")
	         .sql(" left join sm_user psu on tt.follow_up_ps = psu.user_id")
		     .sql(" where tt.closed_Time is null ")
		     .sql(" and psu.user_id = ?",userId);
		     		    
		return sqlBuilder.end();*/

		//添加条件的重分配外包/诉讼案件处理sql
		String queryType = request("queryType").stringValue();
		Map paramMap = getRequest().getParameterMap();
		Map<String,String>  operatorMap = new HashMap(); 
		Map<String,String>  valueMap = new HashMap(); 
		String orderField=null;
		String orderSort=null;
		for (Iterator iterator = paramMap.keySet().iterator(); iterator.hasNext();) {
			String key = (String) iterator.next();
			String value = request(key).stringValue();
			if(value!=null&&value.length()>0){
				value=value.trim();
			}
			if(key.startsWith("OP_")) {
				operatorMap.put(key.replaceAll("OP_", ""), value);
			}else if(key.startsWith("VALUE_")) {
				valueMap.put(key.replaceAll("VALUE_", ""), value);
			}else if (key.startsWith("ORDERBY_")) {
				orderField=value;
			}else if (key.startsWith("ORDERSORT_")) {
				if(value.equalsIgnoreCase("A"))
					orderSort=" asc ";
				else
					orderSort=" desc ";
			}else {
				//ignore
			}
		}
		QueryDefinition queryDefinition=super.getQueryService().findQueryDefinition(queryType);
		
		queryDefinition.setConditionExpression(queryDefinition.getConditionExpression()+" '"+userId+"' ");

		prepareQuery(operatorMap, valueMap, queryDefinition);
		
		SQL sql=super.getQueryService().buildCustomizedSQL(queryDefinition, operatorMap,valueMap,orderField,orderSort);
			
		return sql;
	}

	public Object actPreReassignPS() throws UnsupportedEncodingException {
		String caseType = request("caseType").stringValue();  // 案件类型, 外包或者诉讼
		String bpName = request("bpName").stringValue();      // 借款人名字
		String province = request("province").stringValue(); 
		String city = request("city").stringValue();
		String region = request("region").stringValue();
		String taskUser = request("taskUser").stringValue();  // 任务负责人名字
		String psName = request("psName").stringValue();      // 跟进专员的名字
		String taskIds = request("taskIds").stringValue();   // 用"_"隔开的task_id
		String selectAll = request("selectAll").stringValue(); // 等于_all时，操作 所有查询记录
		
		// 参数传到将要显示的页面
		this.setTransientVar("caseType", caseType);
		this.setTransientVar("bpName", bpName==null?"":new String(bpName.getBytes("8859_1"), "GBK"));
		this.setTransientVar("province", province==null?"":new String(province.getBytes("8859_1"), "GBK"));
		this.setTransientVar("city", city==null?"":new String(city.getBytes("8859_1"), "GBK"));
		this.setTransientVar("region", region==null?"":new String(region.getBytes("8859_1"), "GBK"));
		this.setTransientVar("taskUser", taskUser==null?"":new String(taskUser.getBytes("8859_1"), "GBK"));
		this.setTransientVar("psName", psName==null?"":new String(psName.getBytes("8859_1"), "GBK"));
		
		this.setTransientVar("taskIds", taskIds);
		this.setTransientVar("selectAll", selectAll);
		
		SQL sql = SQL.begin().sql("select distinct ca.id.userId, u.userNameCn from CsUserArea ca, User u where ca.id.userId = u.userId and ca.id.taskCategory =? order by u.userNameCn", caseType).end();
		
		List psList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		this.setTransientVar("psList", psList);
		
		return finish();
	}
	
	

	private static CacheManager m ;
	private static Cache mapCache;
	
	public Object actReassignPS() {
		final String taskIds = request("taskIds").stringValue();
		final String psAssignTo = request("psAssignTo").stringValue();

		String selectAll = request("selectAll").stringValue();

		
		try{
		
		
			if(m==null){
				m = CacheManager.create();
			}
			if(!m.cacheExists("userCache")){
				m.addCache("userCache"); 
			}
			mapCache = m.getCache("userCache");
			
			if(mapCache.isKeyInCache("TASK_GJR_CFP")){
				throw Exceptions.code("TASK_GJR_CFP_ERROR").param(getUserId());
			}else{
				Element e = new Element("TASK_GJR_CFP","1");
				mapCache.put(e);
			}
		
			if (StringUtils.isNotBlank(psAssignTo)) {
				if (StringUtils.isNotBlank(taskIds)) { // 操作 选中查询记录
	
					HibernateTemplateEx.getInstance().runInTransaction(
							new HibernateRunnable() {
	
								public Object doInHibernate(Session session)
										throws HibernateException {
									HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx
											.getInstance();
	
									StringTokenizer st = new StringTokenizer(
											taskIds, "_");
									while (st.hasMoreTokens()) {
										String taskId = st.nextToken();
										RuTask theTask = (RuTask) hibernateTemplateEx
												.get(RuTask.class, taskId);
										String caseId = theTask.getCaseId();
										CaseSumNew  cs = (CaseSumNew)hibernateTemplateEx.get(CaseSumNew.class, caseId);
										PsReasignHistory psReasignHistory = new PsReasignHistory();
										psReasignHistory.setOrgPs(theTask
												.getFollowUpPs());
										psReasignHistory.setReasignBy(getUserId());
										psReasignHistory.setReasignTime(DateUtils
												.getBusinessDate("0001"));
										psReasignHistory.setReasignTo(psAssignTo);
										psReasignHistory.setTaskId(taskId);
										
										psReasignHistory.setOverdueDD(cs.getOverdueDD());
										psReasignHistory.setOperationType("R");
										theTask.setFollowUpPs(psAssignTo);
										
	
										hibernateTemplateEx.save(psReasignHistory);
										hibernateTemplateEx.update(theTask);
									}
	
									return null;
								}
							});
	
				} else if (StringUtils.equals(selectAll, "_all")) { // 操作 所有查询记录
					SQL sql = dealParams4PSTasks();
	
					JdbcTemplateEx jdbcTemplateEx = JdbcTemplateEx.getInstance();
					List tasksInfo = jdbcTemplateEx.find(sql);
	
					HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx
							.getInstance();
					
					for(int i=0;i<tasksInfo.size();i++){
						Map row = (Map)tasksInfo.get(i);
						String taskId = (String)row.get("task_id");
						RuTask theTask = (RuTask) hibernateTemplateEx
								.get(RuTask.class, taskId);

						String caseId = theTask.getCaseId();
						CaseSumNew  cs = (CaseSumNew)hibernateTemplateEx.get(CaseSumNew.class, caseId);
						PsReasignHistory psReasignHistory = new PsReasignHistory();
						psReasignHistory.setOrgPs(theTask
								.getFollowUpPs());
						psReasignHistory.setReasignBy(getUserId());
						psReasignHistory.setReasignTime(DateUtils
								.getBusinessDate("0001"));
						psReasignHistory.setReasignTo(psAssignTo);
						psReasignHistory.setTaskId(taskId);
						psReasignHistory.setOverdueDD(cs.getOverdueDD());
						psReasignHistory.setOperationType("R");
						theTask.setFollowUpPs(psAssignTo);
		
						hibernateTemplateEx.save(psReasignHistory);
						hibernateTemplateEx.update(theTask);
					}
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}finally{
			mapCache.remove("TASK_GJR_CFP");
		}
		this.setTransientVar("type", "saved");

		return finish();
	}
	
	public Object actCancelAssign() {
		final String taskIds = request("taskIds").stringValue();
		final String psAssignTo = null;

		String selectAll = request("selectAll").stringValue();

		SQL sql = dealParams4PSTasks(); // 设置返回到页面的参数，并记录当前查询的sql
		
		if (StringUtils.isNotBlank(taskIds)&&!"_all".equals(selectAll)) { // 操作 选中查询记录

			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {

						public Object doInHibernate(Session session)
								throws HibernateException {
							HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx
									.getInstance();

							StringTokenizer st = new StringTokenizer(taskIds,
									"_");
							while (st.hasMoreTokens()) {
								String taskId = st.nextToken();
								RuTask theTask = (RuTask) hibernateTemplateEx
										.get(RuTask.class, taskId);

								String caseId = theTask.getCaseId();
								CaseSumNew  cs = (CaseSumNew)hibernateTemplateEx.get(CaseSumNew.class, caseId);
								PsReasignHistory psReasignHistory = new PsReasignHistory();
								psReasignHistory.setOrgPs(theTask
										.getFollowUpPs());
								psReasignHistory.setReasignBy(getUserId());
								psReasignHistory.setReasignTime(DateUtils
										.getBusinessDate("0001"));
								psReasignHistory.setReasignTo(psAssignTo);
								psReasignHistory.setTaskId(taskId);

								psReasignHistory.setOverdueDD(cs.getOverdueDD());
								psReasignHistory.setOperationType("C");
								theTask.setFollowUpPs(psAssignTo);

								hibernateTemplateEx.save(psReasignHistory);
								hibernateTemplateEx.update(theTask);
							}

							return null;
						}
					});

		} else if (StringUtils.equals(selectAll, "_all")) { // 操作 所有查询记录

			JdbcTemplateEx jdbcTemplateEx = JdbcTemplateEx.getInstance();
			List tasksInfo = jdbcTemplateEx.find(sql);

			HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx
					.getInstance();

			for (int i = 0; i < tasksInfo.size(); i++) {
				Map row = (Map) tasksInfo.get(i);
				String taskId = (String) row.get("task_id");
				RuTask theTask = (RuTask) hibernateTemplateEx.get(RuTask.class,
						taskId);

				String caseId = theTask.getCaseId();
				CaseSumNew  cs = (CaseSumNew)hibernateTemplateEx.get(CaseSumNew.class, caseId);
				PsReasignHistory psReasignHistory = new PsReasignHistory();
				psReasignHistory.setOrgPs(theTask.getFollowUpPs());
				psReasignHistory.setReasignBy(getUserId());
				psReasignHistory.setReasignTime(DateUtils
						.getBusinessDate("0001"));
				psReasignHistory.setReasignTo(psAssignTo);
				psReasignHistory.setTaskId(taskId);

				psReasignHistory.setOverdueDD(cs.getOverdueDD());
				psReasignHistory.setOperationType("C");
				theTask.setFollowUpPs(psAssignTo);

				hibernateTemplateEx.save(psReasignHistory);
				hibernateTemplateEx.update(theTask);
			}
		}

		this.setTransientVar("type", "saved");

		return finish();
	}
}
