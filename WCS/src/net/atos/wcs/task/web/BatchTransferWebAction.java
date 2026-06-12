package net.atos.wcs.task.web;

import java.text.SimpleDateFormat;
import java.util.*;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskHelper;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.query.web.QueryWebAction;

public class BatchTransferWebAction extends QueryWebAction{
	private static final Log logger = LogFactory.getLog(BatchTransferWebAction.class);
	public Object actQueryTaskCategory(){
		SQL sql = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId in(?,?,?)",TaskConstant.CASE_TYPE_FIELD,TaskConstant.CASE_TYPE_PHONE,TaskConstant.CASE_TYPE_OTHER)
			.sql(" or o.taskCategoryId in(?,?,?)", TaskConstant.PRE_LITIGAT_CATEGORY, TaskConstant.PRE_OUTSOURCE_CATEGORY, TaskConstant.PRE_WRITEOFF_CATEGORY)
			.end();
		List<?> categoryList = HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("categoryList", categoryList);
		return finish();
	}

	public Object actQueryTask(){
		String taskCategoryId = request("taskCategoryId").stringValue();
		SQL sql = SQL.begin().sql("select o, cs from RuTask o,CaseSumNew cs where o.caseId=cs.caseId and o.taskCategoryId=? and o.closedTime is null",taskCategoryId).end();
		this.getInfo();
		this.makePager(sql);
		return finish();
	}

	public Object actView(){
		String taskCategoryId = request("taskCategoryId").stringValue();
		this.setTransientVar("taskCategoryId", taskCategoryId);
		return super.actView();
	}

	private void getInfo(){
		long startTime = System.currentTimeMillis();
		String sessionId = getHttpSession().getAttribute("sessionid").toString();
		logger.info(sessionId + "-BatchTransferWebAction.getInfo--1--:" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		String taskCategoryId = request("taskCategoryId").stringValue();
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		this.setTransientVar("taskCategory", taskCategory);
		logger.info(sessionId + "-BatchTransferWebAction.getInfo--2--:" + (System.currentTimeMillis()-startTime));

		SQL sql3 = new SQL("select p from Position p");
		List<?> positionList = HibernateTemplateEx.getInstance().findByHQL(sql3);
		this.setTransientVar("positionList", positionList);
		logger.info(sessionId + "-BatchTransferWebAction.getInfo--3--:" + (System.currentTimeMillis()-startTime));

		Map<String,String> positionMap = new HashMap<String, String>();
		for(Iterator<?> it=positionList.iterator();it.hasNext();){
			Position p = (Position)it.next();
			positionMap.put(p.getPositionId(), p.getPositionNameI18N());
		}

		this.setTransientVar("positionMap", positionMap);
		logger.info(sessionId + "-BatchTransferWebAction.getInfo--4--:" + (System.currentTimeMillis()-startTime));

		actQueryTaskCategory();
		logger.info(sessionId + "-BatchTransferWebAction.getInfo--5--:" + (System.currentTimeMillis()-startTime));
	}

	public Object actTransfer(){
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		String taskCategoryId = request("taskCategoryId").stringValue();

		String targetCategoryId = request("targetCategoryId").stringValue();
		String positionId = request("selPosition").stringValue();
		String userId = request("selUser").stringValue();
		String assignMethod =request("assignMethod").stringValue();

		/*add by YuQi,获取当前任务所处的阶段，和将要转队列的阶段。2014/9/19
		 *
		 */
		TaskCategory taskCategory=(TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		String casetypeid=taskCategory.getCaseTypeId();
		TaskCategory targetCategory=(TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, targetCategoryId);
		String targetCasetypeid=targetCategory.getCaseTypeId();
		String isSameCasetype="N";
		if(casetypeid.equals(targetCasetypeid)){//判断转的队列与当前队列是否在同一阶段，如果同一级阶段则表示"Y",不同阶段为"N".
			isSameCasetype="Y";
		}



		if(assignMethod.equals("GROUP"))
			userId = null;

		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				SQL sql = SQL.begin().sql("select o from RuTask o where o.taskId ").in(taskList).end();
				taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
				}
		}else{
			String subSql="select o.taskId from RuTask o  where o.taskCategoryId='"+taskCategoryId+"' and o.closedTime is null";
			SQL sql = SQL.begin().sql("select o from RuTask o where o.taskId in ("+subSql+")").end();
			taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		}
		//系统参数设置ABS案件是否能转待核销队列，当配置项值为Y时，ABS案件可以进入核销；当配置项值为N时，ABS案件不能进入核销。
		SQL sqlAbsIsWF=SQL.begin().sql("select ssp.param_value from SM_SYSTEM_PARAM ssp where ssp.param_name='ABS_IS_WRITEOFF'").end();
		Map absIsWFMap=JdbcTemplateEx.getInstance().findFirst(sqlAbsIsWF);
		String absIsWFString=(String) absIsWFMap.get("param_value");
		for(Iterator<?> it=taskList.iterator();it.hasNext();){
			RuTask task = (RuTask)it.next();
			CaseSumNew casesum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, task.getCaseId());

			if(casesum.getAbsFlag()!=null&&casesum.getAbsFlag().equals("Y")&&targetCategoryId.equals("PRE_WRTOFF")&&absIsWFString.equals("N")){
				this.setTransientVar("absWriteoffStatus", "Y");//如果abs为Y的案件申请转待核销，且系统参数设置abs案件不能进入到核销，则返回absWriteoffStatus为"Y"
				return this.actView();
			}
		}

		TaskHelper.batchTransferCategory(taskList,isSameCasetype, targetCategoryId, this.getUserId(), positionId, userId,null);
		return this.actView();

	}

	public Object actQueryPosition(){

		String positionId=request("targetCategoryId").stringValue();
	    StringBuffer sb = new StringBuffer();

		SQL sql = SQL.begin().sql("select o from Position o,TaskCategoryPosition tp where o.positionId=tp.id.positionId and tp.id.taskCategoryId=?",positionId).end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);

		sb.append(":--");
		for(Iterator<?> it=list.iterator();it.hasNext();){
			Position p = (Position)it.next();
			sb.append(","+p.getPositionId()+":" + p.getPositionNameI18N()+"");
		}


		this.setTransientVar("ajaxString", sb.toString());
		return finish();
	}
	public Object actPageMoveNext(){
		super.actPageMoveNext();
		this.getInfo();

		return finish();
	}

	public Object actPageMovePrev(){

		super.actPageMovePrev();
		this.getInfo();

		return finish();
	}

	public Object actPageMoveTo(){
		super.actPageMoveTo();
		this.getInfo();

		return finish();

	}

	public Object actReassign(){
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();

		String currUserId = this.getUserId();

		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);

			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("RuTask")+".taskId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				taskList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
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

		String url = "base/batchtrans/batchreassignquery.jsp?objectName=BatchTransfer&objectEvent=View&queryType=batchReAssignTaskQuery";
		this.setTransientVar("redirect", url);

		return this.actView();
	}

	public Object actDoQuery() {
		long startTime = System.currentTimeMillis();
		String sessionId = getHttpSession().getAttribute("sessionid").toString();
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--1--:" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		String queryType = request("queryType").stringValue();
		String taskCategoryId = request("taskCategoryId").stringValue();
		Map paramMap = getRequest().getParameterMap();
		Map<String,String>  operatorMap = new HashMap();
		Map<String,String>  valueMap = new HashMap();
		String orderField=null;
		String orderSort=null;
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--2--:" + (System.currentTimeMillis()-startTime));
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
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--3--:" + (System.currentTimeMillis()-startTime));

		QueryDefinition queryDefinition=super.getQueryService().findQueryDefinition(queryType);
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--4--:" + (System.currentTimeMillis()-startTime));
		int valueSize=0;
		for (Iterator iterator = valueMap.values().iterator(); iterator.hasNext();) {
			String value = (String) iterator.next();
			if(value!=null&&value.length()>=1) {
				valueSize++;
			}
		}
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--5--:" + (System.currentTimeMillis()-startTime));

		prepareQuery(operatorMap, valueMap, queryDefinition);
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--6--:" + (System.currentTimeMillis()-startTime));

		 SQL sql=super.getQueryService().buildCustomizedSQL(queryDefinition, operatorMap,valueMap,orderField,orderSort);
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--7--:" + (System.currentTimeMillis()-startTime));
		 String orgSql = sql.getText();
		 int pos=orgSql.lastIndexOf(" order by ");
		    if(pos!=-1)
		    {
		    	String frontSQl=orgSql.substring(0,pos);
		    	String backSql = orgSql.substring(pos,orgSql.length()-1);
		    	frontSQl = frontSQl.concat(" and objth_ru_task.TASK_CATEGORY_ID ='" + taskCategoryId +"'");
		    	String newSql = frontSQl.concat(backSql);
		    	sql.setText(newSql);
		    }
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--8--:" + (System.currentTimeMillis()-startTime));
		getHttpSession().setAttribute("searchSQL",sql);
		getHttpSession().setAttribute("resultFields",queryDefinition.getResultFields());
		getHttpSession().setAttribute("queryType", queryType);

		//SQL extOrderby=SQL.begin().sql(" rownum asc").end();
		//sql=sql.extend(extOrderby);
//		this.setTransientVar("taskCategoryId", taskCategoryId);
		getHttpSession().setAttribute("taskCategoryId", taskCategoryId);//修复“批量转队列”翻页勾选转队列的bug，需要把taskCategoryId保存至session范围  by wusj 2020-3-14

		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--9--:" + (System.currentTimeMillis()-startTime));
		makePager_SQL(sql);
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--10--:" + (System.currentTimeMillis()-startTime));
		syncItemPos();
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--11--:" + (System.currentTimeMillis()-startTime));
		this.getInfo();
		logger.info(sessionId + "-BatchTransferWebAction.actDoQuery--12--:" + (System.currentTimeMillis()-startTime));
		return success();
	}
}
