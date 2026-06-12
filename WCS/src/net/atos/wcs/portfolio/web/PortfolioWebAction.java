package net.atos.wcs.portfolio.web;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.collectioncode.handler.CollectionHandler;
import net.atos.wcs.entity.caseflag.CaseFlag;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.field.CfvRecord;
import net.atos.wcs.entity.field.CfvResult;
import net.atos.wcs.entity.portfolio.CfvPortfolio;
import net.atos.wcs.entity.portfolio.CfvPortfolioId;
import net.atos.wcs.entity.portfolio.LitigPortfolio;
import net.atos.wcs.entity.portfolio.LitigPortfolioId;
import net.atos.wcs.entity.portfolio.OutsrcPortfolio;
import net.atos.wcs.entity.portfolio.OutsrcPortfolioId;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.field.CFVConstants;
import net.atos.wcs.field.web.CFVInfoWebAction;
import net.atos.wcs.task.helper.TaskQueryHandler;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.commons.lang.StringUtils;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.utils.DateUtils;


public class PortfolioWebAction extends DaoWebAction{
	// portfolio类型为实地
	public static final int PORTFOLIO_TYPE_CFV = 1;
	// portfolio类型为外包
	public static final int PORTFOLIO_TYPE_OUTSRC = 2;
	// portfolio类型为诉讼
	public static final int PORTFOLIO_TYPE_LITIG = 3;
	
	// Portfolio review的行动代码ID
	public static final String COLLECTION_CODE_ID_PRILC = "00000117";
	public static final String COLLECTION_CODE_ID_PROLF = "00000114";
	
	public static final String COLLECTION_CODE_ID_PRCFV_P ="00000109";
	
	public static final String COLLECTION_CODE_ID_PROCA_P = "00000112";
	public static final String COLLECTION_CODE_ID_PRORA_P = "00000111";
	
	/**
	 * Portfolio 提醒清单列表查询功能
	 * @reurn 
	 * @author 余琦
	 */
	public Object actGetPortfolioList(){
		String portfolioStatus=request("PortfolioStatus").stringValue();
		// 代理商或者实地催收员的名称
		String taskuserId=request("taskuserId").stringValue();
		int overdueDD=request("overdueDD").intValue();
		String contractNo=request("contractNo").stringValue();
		String userId=this.getUserId();
		String positionId = this.getPositionId();
		String dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		String roleId=null;
		SQL rolesql=SQL.begin().sql("select role_id from sm_role_Position where position_id=?",positionId).end();
		List roleIdlist=JdbcTemplateEx.getInstance().find(rolesql);
		Iterator iter=roleIdlist.iterator();
		for(int i=0;i<roleIdlist.size();i++){
			Map map=(Map) roleIdlist.get(i);
			roleId=(String) map.get("role_id");
		}
		String sqlstr="";
		String sqlstrUnion="";
		String portfolioStr="";
		String useridSqlStr="";
		String useridSqlStrUnion="";
		String overddSqlStr="";
		String contracNoSqlStr="";
		String outsoPortfolioStatus=" (case when (select count(op.task_id) from outsrc_portfolio  op where op.tasK_id=tt.tasK_id and " +
				"stage=(select ceil(to_number(to_date('"+dateStr+"','YYYY-MM-DD')- to_date(to_char(tt.create_time,'YYYY-MM-DD'),'YYYY-MM-DD')+1)/pf.pfl_freq) from portfolio_freq pf where pf.case_type_id='OUTSR_COLL')) =0  then 'A' " +
				"else 'N' end) ";
		String litigaPortfolioStatus=" (case when (select count(lp.task_id) from litig_portfolio  lp where lp.tasK_id=tt.tasK_id and " +
						"stage=(select ceil(to_number(to_date('"+dateStr+"','YYYY-MM-DD')- to_date(to_char(tt.create_time,'YYYY-MM-DD'),'YYYY-MM-DD')+1)/pf.pfl_freq) from portfolio_freq pf where pf.case_type_id='LITIG_COLL'))=0 then 'A' " +
						"when (select count(plh.id) from pm_litiga_history plh,(select max(update_time) as update_time,case_id from litig_portfolio lp group by case_id) lpt " +
						" where  plh.case_id=cc.case_id and lpt.case_id=plh.case_id and plh.update_time>lpt.update_time) >=1 then 'E' " +
						"when ( select count(bcc.collection_id) from bd_cust_collection bcc,(select max(update_time) as update_time,case_id from litig_portfolio lp group by case_id) lpt " +
						"where bcc.case_id=cc.case_id and bcc.case_id=lpt.case_id and bcc.create_datetime>lpt.update_time) >=1 then 'C' " +
						"when  (select to_date('"+dateStr+"','YYYY-MM-DD') -bbct.create_datetime from "+
						"(select max(create_datetime) as create_datetime,case_id  from bd_cust_collection bbc  group by case_id) bbct  where  bbct.case_id=cc.case_id) >30 then 'F' " +
						"when  (select to_date('"+dateStr+"','YYYY-MM-DD') -bbct.update_time from " +
						"(select max(update_time)  as update_time,case_id from pm_litiga_history bcc group by case_id) bbct where bbct.case_id=cc.case_id ) >30 then 'G' " +
						"else 'N' end) ";
		String cfvPortfolioStatus=" (case when (select count(lp.task_id) from cfv_portfolio  lp where lp.tasK_id=tt.tasK_id and " +
						"stage=(select ceil(to_number(to_date('"+dateStr+"','YYYY-MM-DD')- to_date(to_char(tt.create_time,'YYYY-MM-DD'),'YYYY-MM-DD')+1)/pf.pfl_freq) from portfolio_freq pf where pf.case_type_id='FIELD_COLL' ))=0 then 'A' " +
						"when (select count(bcc.collection_id) from bd_cust_collection bcc,(select max(update_time) as update_time,case_id from cfv_portfolio group by case_id) cpt " +
						"where bcc.case_id=cc.case_id and cpt.case_id=bcc.case_id  and bcc.ptp_flag='Y' and bcc.commit_date>cpt.update_time " +
						"and bcc.commit_date<(select sc.curr_date from sm_cutover sc where sc.case_type_id='0001')) >=1 then 'B' " +
						"when ( select count(bcc.collection_id) from bd_cust_collection bcc,(select max(update_time) as update_time,case_id from cfv_portfolio lp group by case_id) lpt " +
						"where bcc.case_id=cc.case_id and bcc.case_id=lpt.case_id and bcc.collection_id not in ('PTP') and bcc.create_datetime>lpt.update_time) >=1 then 'C'" +
						"when  (select count(cr.case_id) from cfv_result cr,(select max(update_time) as update_time,case_id from cfv_portfolio group by case_id) cpt " +
						"where cr.case_id=cc.case_id and cpt.case_id=cr.case_id and cr.update_date>cpt.update_time ) >=1 then 'D'" +
						"when  (select to_date('"+dateStr+"','YYYY-MM-DD') -bbct.update_time from " +
						"(select max(update_time)  as update_time,case_id from pm_litiga_history bcc group by case_id) bbct where bbct.case_id=cc.case_id ) >30 then 'G' " +
						"else 'N' end) ";
		
		// 供页面显示的字符串:代理商，实地催收员
		String lable4TaskuserId = "";
		//判断岗位，判断是高级实地催收员还是外包专员、或者是诉讼专员。不同的岗位，查询的SQL语句不同。如果外包专员，查询的到的提醒列表SQL
		if(roleId.equals("GACR000013"))
		{
			sqlstr="select tt.task_id taskId,tt.task_category_id as taskCategoryId, cc.contract_id as contractId,cc.case_id as caseId,CC.BUSINESS_PARTNER_NME bpsNme,cc.contract_no contractNo,cc.overdue_dd dueday,CC.TOTAL_OD_AMT amt,CC.CITY_NME cityname,TT.USER_ID userid," +
					outsoPortfolioStatus+" as status, (case when tt.task_category_id='PRE_OUTSOC' then (select su.user_name_cn from sm_user su where su.user_id = '"+userId+"')  else sp.position_name end) as repPerson " +
					"from cm_case_sum cc, th_ru_task tt left join sm_position sp on tt.position_id=sp.position_id " +
					"where cc.case_id=tt.case_id " +
					" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='OUTSR_COLL') " +
					" and cc.region_cde in ( select cca.area_code from ct_csuser_area cca where cca.position_id='"+positionId+"' " +
					" and cca.task_category='OUTSR_COLL' and cca.user_id='"+userId+"' and cc.OVERDUE_DD>=cca.od_days_start and cc.OVERDUE_DD<=cca.od_days_end " +
					" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG = cc.OUTSOURCE_LITIGA_FLAG)) " +
					" and tt.closed_time is null";

			if(taskuserId!=null && !"".equals(taskuserId.trim())){
				useridSqlStr=" and sp.position_name like '%"+taskuserId.trim()+"%'";
			}
			
			this.setTransientVar("portfolioType", PORTFOLIO_TYPE_OUTSRC);
			
			lable4TaskuserId = "代理商/负责人";
		}
		//高级实地催收员，查询的到的提醒列表SQL
		if(roleId.equals("GACR000011"))
		{		
			if(taskuserId!=null && !"".equals(taskuserId.trim())){
				sqlstr="select tt.task_id taskId,tt.task_category_id as taskCategoryId, cc.contract_id as contractId,cc.case_id caseId,CC.BUSINESS_PARTNER_NME bpsNme,cc.contract_no contractNo,cc.overdue_dd dueday,CC.TOTAL_OD_AMT amt,CC.CITY_NME cityname,TT.USER_ID userid," +
						cfvPortfolioStatus+" as status, su.user_name_cn as repPerson , (trunc(collection.commit_date,'DD')-trunc(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS'),'DD')) as ptpTime  "+
						"from cm_case_sum cc, th_ru_task tt left join BD_CUST_COLLECTION collection on collection.case_id=tt.CASE_ID and collection.PTP_FLAG='Y'  and collection.collection_result='P', sm_user su "+
						"where cc.case_id=tt.case_id and tt.user_id = su.user_id "+
						"and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='FIELD_COLL') "+
						"and tt.position_id in (select sp.position_id from sm_position sp where sp.parent_position_id='"+positionId+"') " +
						"and tt.closed_time is null";
				
				useridSqlStr=" and su.user_name_cn like '%"+taskuserId.trim()+"%'";
			}
			else{
				sqlstr="select tt.task_id taskId,tt.task_category_id as taskCategoryId, cc.contract_id as contractId,cc.case_id caseId,CC.BUSINESS_PARTNER_NME bpsNme,cc.contract_no contractNo,cc.overdue_dd dueday,CC.TOTAL_OD_AMT amt,CC.CITY_NME cityname,TT.USER_ID userid," +
						cfvPortfolioStatus+" as status, su.user_name_cn as repPerson, (trunc(collection.commit_date,'DD')-trunc(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS'),'DD')) as ptpTime  "+
						"from cm_case_sum cc, th_ru_task tt left join sm_user su on tt.user_id = su.user_id left join BD_CUST_COLLECTION collection on collection.case_id=tt.CASE_ID and collection.PTP_FLAG='Y'  and collection.collection_result='P' "+
						"where cc.case_id=tt.case_id "+
						"and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='FIELD_COLL') "+
						"and tt.position_id in (select sp.position_id from sm_position sp where sp.parent_position_id='"+positionId+"') " +
						"and tt.closed_time is null";
			}
			
			this.setTransientVar("portfolioType", PORTFOLIO_TYPE_CFV);
			
			lable4TaskuserId = "实地催收员";
		}
		//诉讼专员，查询的到的提醒列表SQL
		if(roleId.equals("GACR000014"))
		{
			sqlstr="select tt.task_id taskId,tt.task_category_id as taskCategoryId, cc.contract_id as contractId,cc.case_id caseId,CC.BUSINESS_PARTNER_NME bpsNme,cc.contract_no contractNo,cc.overdue_dd dueday,CC.TOTAL_OD_AMT amt,CC.CITY_NME cityname,TT.USER_ID userid," +
					litigaPortfolioStatus+" as status, (case when tt.task_category_id='PRE_LITIGA' then (select su.user_name_cn from sm_user su where su.user_id = '"+userId+"')  else sp.position_name end) as repPerson  "+
					"from cm_case_sum cc, th_ru_task tt left join sm_position sp on tt.position_id=sp.position_id " +
					"where cc.case_id=tt.case_id " +
					" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='LITIG_COLL' and task_category_id!='LIT_INTRNL') " +
					" and cc.region_cde in ( select cca.area_code from ct_csuser_area cca where cca.position_id='"+positionId+"' " +
					" and cca.task_category='LITIG_COLL' and cca.user_id='"+userId+"'  and cc.OVERDUE_DD>=cca.od_days_start and cc.OVERDUE_DD<=cca.od_days_end " +
					" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG = cc.OUTSOURCE_LITIGA_FLAG)) " +
					" and tt.closed_time is null ";
			sqlstrUnion	=" UNION all select tt.task_id taskId,tt.task_category_id as taskCategoryId, cc.contract_id as contractId,cc.case_id caseId,CC.BUSINESS_PARTNER_NME bpsNme,cc.contract_no contractNo,cc.overdue_dd dueday,CC.TOTAL_OD_AMT amt,CC.CITY_NME cityname,TT.USER_ID userid," +
					litigaPortfolioStatus+" as status,su.user_name_cn  as repPerson "+
					" from cm_case_sum cc, th_ru_task tt left join sm_user su on tt.user_id=su.user_id " +
					" where cc.case_id=tt.case_id " +
					" and tt.task_category_id ='LIT_INTRNL' " +
					" and tt.position_id='"+positionId+"' and tt.user_id='"+userId+"' "+
					" and tt.closed_time is null ";

			if(taskuserId!=null && !"".equals(taskuserId.trim())){
				useridSqlStr=" and sp.position_name like '%"+taskuserId.trim()+"%'";
				useridSqlStrUnion=" and su.user_name_cn like '%"+taskuserId.trim()+"%'";
			}
			
			this.setTransientVar("portfolioType", PORTFOLIO_TYPE_LITIG);
			
			lable4TaskuserId = "代理商/负责人";
		}
		
		this.setTransientVar("lable4TaskuserId", lable4TaskuserId);
		
		if(portfolioStatus!=null && !"".equals(portfolioStatus)){
			if(roleId.equals("GACR000013"))
				portfolioStr=" and "+outsoPortfolioStatus +"= '"+portfolioStatus.trim()+"'";
			if(roleId.equals("GACR000011"))	
				portfolioStr=" and "+cfvPortfolioStatus +"= '"+portfolioStatus.trim()+"'";
			if(roleId.equals("GACR000014"))
				portfolioStr=" and "+litigaPortfolioStatus +"= '"+portfolioStatus.trim()+"'";
		}
		
		String overdueDD1=request("overdueDD1").stringValue();
		String overdueDD2=request("overdueDD2").stringValue();
		if(overdueDD1==null||overdueDD1.trim().equals(""))
			overdueDD1="0";
		if(overdueDD2==null||overdueDD2.trim().equals(""))
			overdueDD2="999999";
		overddSqlStr=" and cc.OVERDUE_DD between "+overdueDD1.trim()+" and "+overdueDD2.trim();
		if(contractNo!=null && !"".equals(contractNo.trim())){
			contracNoSqlStr=" and cc.contract_no like '%"+contractNo.trim()+"%'";
		}
		String orderSqlStr=" order by status";
		if(sqlstr !=null&&sqlstr!=""){
			SQL sql = SQL.begin().sql(sqlstr+portfolioStr+useridSqlStr+overddSqlStr+contracNoSqlStr+orderSqlStr).end();
			if(roleId.equals("GACR000014"))
				sql = SQL.begin().sql(sqlstr+portfolioStr+useridSqlStr+overddSqlStr+contracNoSqlStr+
						sqlstrUnion+portfolioStr+useridSqlStrUnion+overddSqlStr+contracNoSqlStr
						+orderSqlStr).end();
			List list = JdbcTemplateEx.getInstance().find(sql);
			makePager_SQL(sql);
			this.setTransientVar("power", "Y");
			this.setTransientVar("list", list);
			this.setTransientVar("portfolioStatus", portfolioStatus);
			this.setTransientVar("taskuserId", taskuserId);
			this.setTransientVar("overdueDD1", overdueDD1);
			this.setTransientVar("overdueDD2", overdueDD2);
			this.setTransientVar("contractNo", contractNo);
		}
		else if(sqlstr ==null||sqlstr==""){
			this.setTransientVar("power", "N");
		}
		return finish();
	}
	protected void makePager_SQL(SQL cond) {
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond).sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao().getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	/**
	 * Portfolio提醒清单添加筛选功能
	 * @author 余琦
	 * @return
	 */
	public Object actListQuery(){
		
		
		return null;
	}
	/**
	 * 列出当前的portfolio频率配置信息
	 * @return
	 */
	public Object actPortfolioRateList(){
		//SQL sql= SQL.begin().sql("select a.*, b.case_type_name_cn from portfolio_freq a,  th_case_type b where a.case_type_id=b.case_type_id").end();
		SQL sql= SQL.begin().sql("select a.*, b.case_type_name_cn, c.user_name_cn  from portfolio_freq a left join th_case_type b on a.case_type_id=b.case_type_id left join sm_user c on a.update_by= c.user_id").end();
		List<?> rateList = JdbcTemplateEx.getInstance().find(sql);
		
		this.setTransientVar("rateList", rateList);
		return finish();
	}
	
	/**
	 * 编辑选中的portfolio频率信息
	 * @return
	 */
	public Object actEditPortfolioRate(){
		String caseTypeId = request("caseTypeId").stringValue();
		SQL sql= SQL.begin().sql("select a.*, b.case_type_name_cn from portfolio_freq a,  th_case_type b where a.case_type_id=b.case_type_id and a.case_type_id=?", caseTypeId).end();
		Map portfolioRateInfo = JdbcTemplateEx.getInstance().findFirst(sql);
		this.setTransientVar("caseTypeId", portfolioRateInfo.get("case_type_id"));
		this.setTransientVar("caseTypeNameCn", portfolioRateInfo.get("case_type_name_cn"));
		this.setTransientVar("pflFreq", portfolioRateInfo.get("pfl_freq"));
		return finish();
	}
	
	/**
	 * 更新portfolio频率
	 * @return
	 */
	public Object actUpdatePortfolioRate(){
		String caseTypeId = request("caseTypeId").stringValue();
		int pflFreq = request("pflFreq").intValue();
		
		
		SQL sql= SQL.begin().sql("update portfolio_freq set pfl_freq=?, update_time=?, update_by=? where case_type_id=?",pflFreq, DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID), this.getUserId(), caseTypeId).end();
		JdbcTemplateEx.getInstance().update(sql);
		
		return actPortfolioRateList();
	}
	
	
	/**
	 * 取portfolio期数列表
	 * @param taskId
	 * @return Map(期数--> 时间段)
	 * @throws ParseException 
	 */
	private Map<String,String> getTheStageMap(String taskId) throws ParseException{
		LinkedHashMap<String, String> stageMap = new LinkedHashMap<String, String>();
		
		if(StringUtils.isBlank(taskId)){
			return stageMap;
		}
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String dateStr;
		// 当前业务时间
		Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);
		dateStr = sdf.format(curDate);
		
		Calendar tmpCalendar = Calendar.getInstance();
		tmpCalendar.setTime(sdf.parse(dateStr));
		
		// 结束日期取当前业务日期
		Calendar endCalendar = Calendar.getInstance();
		endCalendar.setTime(tmpCalendar.getTime());
		
		// 当前任务
		RuTask curTask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class,taskId);
		dateStr = sdf.format(curTask.getCreateTime());		
		tmpCalendar.setTime(sdf.parse(dateStr));
		
		// 开始日期取任务创建日期
		Calendar startCalendar = Calendar.getInstance();
		startCalendar.setTime(tmpCalendar.getTime());
		
		// 取portfolio频率
		SQL sql= SQL.begin().sql("select pf.pflFreq from PortfolioFreq pf, TaskCategory tc where pf.caseTypeId = tc.caseTypeId and tc.taskCategoryId=?",curTask.getTaskCategoryId()).end();
		long freq = HibernateTemplateEx.getInstance().findInt(sql, 7);
		
		// 24小时 -> 86400000毫秒
		long freqInMillis = freq * 86400000;
		long tmpValue = endCalendar.getTimeInMillis() -startCalendar.getTimeInMillis() + 86400000;
		long stage = tmpValue / freqInMillis;
				
		if(tmpValue % freqInMillis > 0){
			stage = stage+1;
		}
		
		if(stage==0){
			// stage 从1开始算
			stage = 1;
		}
		
		for(int i=1;i<=stage;i++){
			startCalendar.setTimeInMillis(curTask.getCreateTime().getTime()+freqInMillis*(i-1));
			endCalendar.setTimeInMillis(startCalendar.getTimeInMillis()+freqInMillis-86400000);
			
			String startTime = sdf.format(startCalendar.getTime());
			String endTime = sdf.format(endCalendar.getTime());
			
			stageMap.put(String.valueOf(i), startTime + " -> " + endTime);
		}
		
		this.setTransientVar("stageMap", stageMap);
		
		return stageMap;
	}
	
	/**
	 * 取CFV portfolio记录，如果记录不存在则新建一条
	 * @return
	 * @throws ParseException 
	 */
	private CfvPortfolio getCfvPortfolio() throws ParseException{
		String taskId = request("taskId").stringValue();
		String stage = request("stage").stringValue();
		this.setTransientVar("taskId", taskId);
		
		Map<String,String> stageMap = getTheStageMap(taskId);
		
		if(stage==null){
			// 默认取当前期数
			if(stageMap.size()>0){
			  stage=String.valueOf(stageMap.size());
			}
			else{
				stage = "1";
			}
		}
		
		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);
		
		CfvPortfolioId cfvPortfolioId = new CfvPortfolioId(taskId, Integer.valueOf(stage));
		CfvPortfolio cfvPortfolio = (CfvPortfolio) HibernateTemplateEx.getInstance()
				.get(CfvPortfolio.class, cfvPortfolioId);
		
		SQL sql;
		if(cfvPortfolio==null){
			cfvPortfolio = new CfvPortfolio();
			sql= SQL.begin().sql("select cfvp from CfvPortfolio cfvp where cfvp.caseId=? order by cfvp.portfolioTime desc", caseId).end();
			List cfvPortfolioList = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(cfvPortfolioList.size()>0){
				CfvPortfolio existCfvPortfolio = (CfvPortfolio)cfvPortfolioList.get(0);
				cfvPortfolio.setPtpDueDate(existCfvPortfolio.getPtpDueDate());
				cfvPortfolio.setPtpAmount(existCfvPortfolio.getPtpAmount());
				cfvPortfolio.setOdDays(existCfvPortfolio.getOdDays());
				cfvPortfolio.setOdAmount(existCfvPortfolio.getOdAmount());
				cfvPortfolio.setRetAmount(existCfvPortfolio.getRetAmount());
				cfvPortfolio.setRetAmountSum(existCfvPortfolio.getRetAmountSum());
				cfvPortfolio.setCfvAddrType(existCfvPortfolio.getCfvAddrType());
				cfvPortfolio.setAddrValid(existCfvPortfolio.getAddrValid());
				cfvPortfolio.setMetCustomer(existCfvPortfolio.getMetCustomer());
				cfvPortfolio.setSawCar(existCfvPortfolio.getSawCar());
				cfvPortfolio.setAddrOfCar(existCfvPortfolio.getAddrOfCar());
				cfvPortfolio.setStatusOfCar(existCfvPortfolio.getStatusOfCar());
				cfvPortfolio.setToReclaimCar(existCfvPortfolio.getToReclaimCar());
				cfvPortfolio.setReclaimCarDate(existCfvPortfolio.getReclaimCarDate());
				cfvPortfolio.setIsFraud(existCfvPortfolio.getIsFraud());
				cfvPortfolio.setNextAction(existCfvPortfolio.getNextAction());
				cfvPortfolio.setOtherInfo(existCfvPortfolio.getOtherInfo());
			}
			else{				
				// 从cfv取相关字段
				CfvResult cfvResult = (CfvResult)HibernateTemplateEx.getInstance()
						.get(CfvResult.class, caseId);
				
				sql= SQL.begin().sql("select cr from CfvRecord cr where cr.caseId=? order by cr.visitDate desc", caseId).end(); 
				CfvRecord cfvRecord = (CfvRecord)HibernateTemplateEx.getInstance().findOneByHql(sql);
				
				if(cfvResult!=null){
					cfvPortfolio.setPtpDueDate(cfvResult.getPtpDueDate());
					cfvPortfolio.setPtpAmount(cfvResult.getPtpAmount());
					
					
					// 地址是否真实有效
					if(StringUtils.isNotBlank(cfvResult.getCustAddrConfirmedOnCfv())){
						if(StringUtils.equals(CFVConstants.ADDR_VERIFY_RSLT_1, cfvResult.getCustAddrConfirmedOnCfv())){
					       cfvPortfolio.setAddrValid(CFVConstants.YES);
						}
						else{
							cfvPortfolio.setAddrValid(CFVConstants.NO);
						}
					}
					//是否见到客户
					if(StringUtils.isNotBlank(cfvResult.getMetCustAtTheAddr())){
						if(StringUtils.equals(CFVConstants.MEETING_STATUS_1, cfvResult.getMetCustAtTheAddr())){
							cfvPortfolio.setMetCustomer(CFVConstants.YES);
						}
						else{
							cfvPortfolio.setMetCustomer(CFVConstants.NO);
						}
					}
					//是否确认车辆位置
					cfvPortfolio.setSawCar(cfvResult.getCfvLocatedCar());
					//车辆现状
					cfvPortfolio.setStatusOfCar(cfvResult.getCarSituation());
					//车辆地点
					cfvPortfolio.setAddrOfCar(cfvResult.getCfvConfirmedCarLctn());
						
				}
				
				if(cfvRecord!=null){
					cfvPortfolio.setCfvAddrType(cfvRecord.getVisitType());
					cfvPortfolio.setCfvTime(cfvRecord.getVisitDate());
					cfvPortfolio.setNextAction(cfvRecord.getDetailOfNextAction());
					
				}
				CaseSumNew casesum = (CaseSumNew)HibernateTemplateEx.getInstance()
						.get(CaseSumNew.class, caseId);
				//逾期天数、逾期金额、收车状态、收车时间、欺诈标识
				cfvPortfolio.setOdDays(casesum.getOverdueDD().longValue());
				cfvPortfolio.setOdAmount(casesum.getTotalOdAmt().doubleValue());
				cfvPortfolio.setToReclaimCar(casesum.getRepossStatus());
				cfvPortfolio.setReclaimCarDate(casesum.getRepossDate());
				if(casesum.getRiskLevel().equals("1"))
					cfvPortfolio.setIsFraud("Y");
				else
					cfvPortfolio.setIsFraud("N");
				//本期任务回款金额、累计还款金额
				BigDecimal currAmount =new BigDecimal(0);
				if(getRetAmount("currAmt",caseId,taskId)!=null)
				currAmount =getRetAmount("currAmt",caseId,taskId);
				Double retAmount=currAmount.doubleValue();
				BigDecimal totalAmount =new BigDecimal(0);
				if(getRetAmount("totalAmt",caseId,taskId)!=null)
				totalAmount =getRetAmount("totalAmt",caseId,taskId);
				Double retAmountSum=totalAmount.doubleValue();
				cfvPortfolio.setRetAmount(retAmount);
				cfvPortfolio.setRetAmountSum(retAmountSum);
				
			}
			
			RuTask curTask = (RuTask)HibernateTemplateEx.getInstance()
					.get(RuTask.class, taskId);
			
			cfvPortfolio.setCfvPerson(curTask.getUserId());
			
			cfvPortfolio.setAssignTime(curTask.getCreateTime());
			cfvPortfolio.setId(cfvPortfolioId);
			cfvPortfolio.setCaseId(caseId);
			
			Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);
			cfvPortfolio.setCheckTime(curDate);
			
			String errorMsg = "记录不存在，生成临时记录，请注意保存。";
			this.setTransientVar("errorMsg", errorMsg);
		}
		
		if(StringUtils.isNotBlank(cfvPortfolio.getCfvPerson())){
			User cfvPersonDetail = (User)HibernateTemplateEx.getInstance()
					.get(User.class, cfvPortfolio.getCfvPerson());
			
			this.setTransientVar("cfvPersonName", cfvPersonDetail.getUserNameCn());
		}
		
		return cfvPortfolio;
	}
	
	/**
	 * 保存/更新 CFV portfolio 信息
	 * @return
	 * @throws ParseException
	 */
	private CfvPortfolio saveCfvPortfolio() throws ParseException {
		CfvPortfolio cfvPortfolio = getCfvPortfolio();

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		String cfvTime = request("cfvTime").stringValue();
		if (StringUtils.isNotBlank(cfvTime)) {
			cfvPortfolio.setCfvTime(sdf.parse(cfvTime));
		}

		String checkTime = request("checkTime").stringValue();
		if (StringUtils.isNotBlank(checkTime)) {
			cfvPortfolio.setCheckTime(sdf.parse(checkTime));
		}

		String ptpDueDate = request("ptpDueDate").stringValue();
		if (StringUtils.isNotBlank(ptpDueDate)) {
			cfvPortfolio.setPtpDueDate(sdf.parse(ptpDueDate));
		}

		String ptpAmount = request("ptpAmount").stringValue();
		if (StringUtils.isNotBlank(ptpAmount)) {
			cfvPortfolio.setPtpAmount(Double.valueOf(ptpAmount));
		}

		String odDays = request("odDays").stringValue();
		if (StringUtils.isNotBlank(odDays)) {
			cfvPortfolio.setOdDays(Long.valueOf(odDays));
		}

		String odAmount = request("odAmount").stringValue();
		if (StringUtils.isNotBlank(odAmount)) {
			cfvPortfolio.setOdAmount(Double.valueOf(odAmount));
		}

		String retAmount = request("retAmount").stringValue();
		if (StringUtils.isNotBlank(retAmount)) {
			cfvPortfolio.setRetAmount(Double.valueOf(retAmount));
		}

		String retAmountSum = request("retAmountSum").stringValue();
		if (StringUtils.isNotBlank(retAmountSum)) {
			cfvPortfolio.setRetAmountSum(Double.valueOf(retAmountSum));
		}

		String visitType = request("visitType").stringValue();
		cfvPortfolio.setCfvAddrType(visitType);

		String addrValid = request("addrValid").stringValue();
		cfvPortfolio.setAddrValid(addrValid);

		String metCustomer = request("metCustomer").stringValue();
		cfvPortfolio.setMetCustomer(metCustomer);

		String sawCar = request("sawCar").stringValue();
		cfvPortfolio.setSawCar(sawCar);

		String addrOfCar = request("addrOfCar").stringValue();
		cfvPortfolio.setAddrOfCar(addrOfCar);

		String statusOfCar = request("statusOfCar").stringValue();
		cfvPortfolio.setStatusOfCar(statusOfCar);

		String toReclaimCar = request("toReclaimCar").stringValue();
		cfvPortfolio.setToReclaimCar(toReclaimCar);

		String reclaimCarDate = request("reclaimCarDate").stringValue();
		if (StringUtils.isNotBlank(reclaimCarDate)) {
			cfvPortfolio.setReclaimCarDate(sdf.parse(reclaimCarDate));
		}

		String isFraud = request("isFraud").stringValue();
		cfvPortfolio.setIsFraud(isFraud);

		String nextAction = request("nextAction").stringValue();
		cfvPortfolio.setNextAction(nextAction);

		String otherInfo = request("otherInfo").stringValue();
		cfvPortfolio.setOtherInfo(otherInfo);

		// 当前业务时间
		Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);

		if (cfvPortfolio.getPortfolioTime() == null) {
			cfvPortfolio.setPortfolioTime(curDate);
		}

		cfvPortfolio.setUpdateBy(this.getUserId());
		cfvPortfolio.setUpdateTime(curDate);

		HibernateTemplateEx.getInstance().saveOrUpdate(cfvPortfolio);
		HibernateTemplateEx.getInstance().flush();

		return cfvPortfolio;
	}
	
	/**
	 * 取外包 portfolio记录，如果记录不存在则新建一条
	 * @return
	 * @throws ParseException 
	 */
	private OutsrcPortfolio getOutsrcPortfolio() throws ParseException{
		String taskId = request("taskId").stringValue();
		String stage = request("stage").stringValue();
		this.setTransientVar("taskId", taskId);
		
		Map<String,String> stageMap = getTheStageMap(taskId);
		
		if(stage==null){
			// 默认取当前期数
			if(stageMap.size()>0){
			  stage=String.valueOf(stageMap.size());
			}
			else{
				stage = "1";
			}
		}
		
		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);
		
		OutsrcPortfolioId outsrcPortfolioId = new OutsrcPortfolioId(taskId, Integer.valueOf(stage));
		OutsrcPortfolio outsrcPortfolio = (OutsrcPortfolio) HibernateTemplateEx.getInstance()
				.get(OutsrcPortfolio.class, outsrcPortfolioId);
		
		SQL sql;
		if(outsrcPortfolio==null){
			outsrcPortfolio = new OutsrcPortfolio();
			sql= SQL.begin().sql("select osp from OutsrcPortfolio osp where osp.caseId=? order by osp.portfolioTime desc", caseId).end();
			List outsrcPortfolioList = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(outsrcPortfolioList.size()>0){
				OutsrcPortfolio existOutsrcPortfolio = (OutsrcPortfolio)outsrcPortfolioList.get(0);
				outsrcPortfolio.setPtpDueDate(existOutsrcPortfolio.getPtpDueDate());
				outsrcPortfolio.setPtpAmount(existOutsrcPortfolio.getPtpAmount());
				outsrcPortfolio.setOdDays(existOutsrcPortfolio.getOdDays());
				outsrcPortfolio.setOdAmount(existOutsrcPortfolio.getOdAmount());
				outsrcPortfolio.setRetAmount(existOutsrcPortfolio.getRetAmount());
				outsrcPortfolio.setRetAmountSum(existOutsrcPortfolio.getRetAmountSum());
				outsrcPortfolio.setCfvAddrType(existOutsrcPortfolio.getCfvAddrType());
				outsrcPortfolio.setAddrValid(existOutsrcPortfolio.getAddrValid());
				outsrcPortfolio.setMetCustomer(existOutsrcPortfolio.getMetCustomer());
				outsrcPortfolio.setSawCar(existOutsrcPortfolio.getSawCar());
				outsrcPortfolio.setAddrOfCar(existOutsrcPortfolio.getAddrOfCar());
				outsrcPortfolio.setStatusOfCar(existOutsrcPortfolio.getStatusOfCar());
				outsrcPortfolio.setToReclaimCar(existOutsrcPortfolio.getToReclaimCar());
				outsrcPortfolio.setReclaimCarDate(existOutsrcPortfolio.getReclaimCarDate());
				outsrcPortfolio.setIsFraud(existOutsrcPortfolio.getIsFraud());
				outsrcPortfolio.setNextAction(existOutsrcPortfolio.getNextAction());
				outsrcPortfolio.setOtherInfo(existOutsrcPortfolio.getOtherInfo());
			}
			else{
				
				// 从cfv取相关字段
				CfvResult cfvResult = (CfvResult)HibernateTemplateEx.getInstance()
						.get(CfvResult.class, caseId);
				
				sql= SQL.begin().sql("select cr from CfvRecord cr where cr.caseId=? order by cr.visitDate desc", caseId).end(); 
				CfvRecord cfvRecord = (CfvRecord)HibernateTemplateEx.getInstance().findOneByHql(sql);
				
				if(cfvResult!=null){
					outsrcPortfolio.setPtpDueDate(cfvResult.getPtpDueDate());
					outsrcPortfolio.setPtpAmount(cfvResult.getPtpAmount());
					// 地址是否真实有效
					if(StringUtils.isNotBlank(cfvResult.getCustAddrConfirmedOnCfv())){
						if(StringUtils.equals(CFVConstants.ADDR_VERIFY_RSLT_1, cfvResult.getCustAddrConfirmedOnCfv())){
							outsrcPortfolio.setAddrValid(CFVConstants.YES);
						}
						else{
							outsrcPortfolio.setAddrValid(CFVConstants.NO);
						}
					}
					//是否见到客户
					if(StringUtils.isNotBlank(cfvResult.getMetCustAtTheAddr())){
						if(StringUtils.equals(CFVConstants.MEETING_STATUS_1, cfvResult.getMetCustAtTheAddr())){
							outsrcPortfolio.setMetCustomer(CFVConstants.YES);
						}
						else{
							outsrcPortfolio.setMetCustomer(CFVConstants.NO);
						}
					}
					//是否确认车辆位置
					outsrcPortfolio.setSawCar(cfvResult.getCfvLocatedCar());
					//车辆现状
					outsrcPortfolio.setStatusOfCar(cfvResult.getCarSituation());
					//车辆地点
					outsrcPortfolio.setAddrOfCar(cfvResult.getCfvConfirmedCarLctn());
				}
				
				if(cfvRecord!=null){
					outsrcPortfolio.setCfvAddrType(cfvRecord.getVisitType());
					outsrcPortfolio.setCfvTime(cfvRecord.getVisitDate());
					outsrcPortfolio.setNextAction(cfvRecord.getDetailOfNextAction());
					
				}
				CaseSumNew casesum = (CaseSumNew)HibernateTemplateEx.getInstance()
						.get(CaseSumNew.class, caseId);
				
				//逾期天数
				if(casesum.getOverdueDD()!=null){
					outsrcPortfolio.setOdDays(casesum.getOverdueDD().longValue());
				}
				//逾期金额
				if(casesum.getTotalOdAmt()!=null){
					outsrcPortfolio.setOdAmount(casesum.getTotalOdAmt().doubleValue());
				}
				//回款金额。累计回款金额
				BigDecimal currAmount =new BigDecimal(0);
				if(getRetAmount("currAmt",caseId,taskId)!=null)
				currAmount =getRetAmount("currAmt",caseId,taskId);
				Double retAmount=currAmount.doubleValue();
				BigDecimal totalAmount =new BigDecimal(0);
				if(getRetAmount("totalAmt",caseId,taskId)!=null)
				totalAmount =getRetAmount("totalAmt",caseId,taskId);
				Double retAmountSum=totalAmount.doubleValue();
				outsrcPortfolio.setRetAmount(retAmount);
				outsrcPortfolio.setRetAmountSum(retAmountSum);
			}
			
			RuTask curTask = (RuTask)HibernateTemplateEx.getInstance()
					.get(RuTask.class, taskId);
			outsrcPortfolio.setTheAgent(curTask.getPositionId());
			
			outsrcPortfolio.setAssignTime(curTask.getCreateTime());
			outsrcPortfolio.setId(outsrcPortfolioId);
			outsrcPortfolio.setCaseId(caseId);
			
			Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);
			outsrcPortfolio.setCheckTime(curDate);
			
			String errorMsg = "记录不存在，生成临时记录，请注意保存。";
			this.setTransientVar("errorMsg", errorMsg);
		}
		
		Position agentDetail = (Position)HibernateTemplateEx.getInstance()
				.get(Position.class, outsrcPortfolio.getTheAgent());
		this.setTransientVar("theAgentName", agentDetail.getPositionName());
		
		return outsrcPortfolio;
	}
	
	private OutsrcPortfolio saveOutsrcPortfolio() throws ParseException {
		OutsrcPortfolio outsrcPortfolio = getOutsrcPortfolio();

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		String cfvTime = request("cfvTime").stringValue();
		if (StringUtils.isNotBlank(cfvTime)) {
			outsrcPortfolio.setCfvTime(sdf.parse(cfvTime));
		}

		String checkTime = request("checkTime").stringValue();
		if (StringUtils.isNotBlank(checkTime)) {
			outsrcPortfolio.setCheckTime(sdf.parse(checkTime));
		}

		String ptpDueDate = request("ptpDueDate").stringValue();
		if (StringUtils.isNotBlank(ptpDueDate)) {
			outsrcPortfolio.setPtpDueDate(sdf.parse(ptpDueDate));
		}

		String ptpAmount = request("ptpAmount").stringValue();
		if (StringUtils.isNotBlank(ptpAmount)) {
			outsrcPortfolio.setPtpAmount(Double.valueOf(ptpAmount));
		}

		String odDays = request("odDays").stringValue();
		if (StringUtils.isNotBlank(odDays)) {
			outsrcPortfolio.setOdDays(Long.valueOf(odDays));
		}

		String odAmount = request("odAmount").stringValue();
		if (StringUtils.isNotBlank(odAmount)) {
			outsrcPortfolio.setOdAmount(Double.valueOf(odAmount));
		}

		String retAmount = request("retAmount").stringValue();
		if (StringUtils.isNotBlank(retAmount)) {
			outsrcPortfolio.setRetAmount(Double.valueOf(retAmount));
		}

		String retAmountSum = request("retAmountSum").stringValue();
		if (StringUtils.isNotBlank(retAmountSum)) {
			outsrcPortfolio.setRetAmountSum(Double.valueOf(retAmountSum));
		}

		String visitType = request("visitType").stringValue();
		outsrcPortfolio.setCfvAddrType(visitType);

		String addrValid = request("addrValid").stringValue();
		outsrcPortfolio.setAddrValid(addrValid);

		String metCustomer = request("metCustomer").stringValue();
		outsrcPortfolio.setMetCustomer(metCustomer);

		String sawCar = request("sawCar").stringValue();
		outsrcPortfolio.setSawCar(sawCar);

		String addrOfCar = request("addrOfCar").stringValue();
		outsrcPortfolio.setAddrOfCar(addrOfCar);

		String statusOfCar = request("statusOfCar").stringValue();
		outsrcPortfolio.setStatusOfCar(statusOfCar);

		String toReclaimCar = request("toReclaimCar").stringValue();
		outsrcPortfolio.setToReclaimCar(toReclaimCar);

		String reclaimCarDate = request("reclaimCarDate").stringValue();
		if (StringUtils.isNotBlank(reclaimCarDate)) {
			outsrcPortfolio.setReclaimCarDate(sdf.parse(reclaimCarDate));
		}

		String isFraud = request("isFraud").stringValue();
		outsrcPortfolio.setIsFraud(isFraud);

		String nextAction = request("nextAction").stringValue();
		outsrcPortfolio.setNextAction(nextAction);

		String otherInfo = request("otherInfo").stringValue();
		outsrcPortfolio.setOtherInfo(otherInfo);

		// 当前业务时间
		Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);

		if (outsrcPortfolio.getPortfolioTime() == null) {
			outsrcPortfolio.setPortfolioTime(curDate);
		}

		outsrcPortfolio.setUpdateBy(this.getUserId());
		outsrcPortfolio.setUpdateTime(curDate);

		HibernateTemplateEx.getInstance().saveOrUpdate(outsrcPortfolio);
		HibernateTemplateEx.getInstance().flush();

		return outsrcPortfolio;
	}

	/**
	 * 取诉讼 portfolio记录，如果记录不存在则新建一条
	 * @return
	 * @throws ParseException 
	 */
	private LitigPortfolio getLitigPortfolio() throws ParseException{
		String taskId = request("taskId").stringValue();
		String stage = request("stage").stringValue();
		this.setTransientVar("taskId", taskId);
		
		Map<String,String> stageMap = getTheStageMap(taskId);
		
		if(stage==null){
			// 默认取当前期数
			if(stageMap.size()>0){
			  stage=String.valueOf(stageMap.size());
			}
			else{
				stage = "1";
			}
		}
		
		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);
		
		LitigPortfolioId litigPortfolioId = new LitigPortfolioId(taskId, Integer.valueOf(stage));
		LitigPortfolio litigPortfolio = (LitigPortfolio) HibernateTemplateEx.getInstance()
				.get(LitigPortfolio.class, litigPortfolioId);
		
		SQL sql;
		if(litigPortfolio==null){
			litigPortfolio = new LitigPortfolio();
			sql= SQL.begin().sql("select lp from LitigPortfolio lp where lp.caseId=? order by lp.portfolioTime desc", caseId).end();
			List litigPortfolioList = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(litigPortfolioList.size()>0){
				LitigPortfolio existLitigPortfolio = (LitigPortfolio)litigPortfolioList.get(0);
				litigPortfolio.setPtpDueDate(existLitigPortfolio.getPtpDueDate());
				litigPortfolio.setPtpAmount(existLitigPortfolio.getPtpAmount());
				litigPortfolio.setOdDays(existLitigPortfolio.getOdDays());
				litigPortfolio.setOdAmount(existLitigPortfolio.getOdAmount());
				litigPortfolio.setRetAmount(existLitigPortfolio.getRetAmount());
				litigPortfolio.setRetAmountSum(existLitigPortfolio.getRetAmountSum());
				litigPortfolio.setLitigFileSubmitted(existLitigPortfolio.getLitigFileSubmitted());
				litigPortfolio.setLitigRegistered(existLitigPortfolio.getLitigRegistered());
				litigPortfolio.setCourtSessionOpened(existLitigPortfolio.getCourtSessionOpened());
				litigPortfolio.setLitigAdjudicated(existLitigPortfolio.getLitigAdjudicated());
				litigPortfolio.setLitigAdjuTime(existLitigPortfolio.getLitigAdjuTime());
				litigPortfolio.setExeFileSubmitted(existLitigPortfolio.getExeFileSubmitted());
				litigPortfolio.setExecutionRegistered(existLitigPortfolio.getExecutionRegistered());
				litigPortfolio.setExcecutionAdjudicated(existLitigPortfolio.getExcecutionAdjudicated());
				litigPortfolio.setOtherItems(existLitigPortfolio.getOtherItems());
				litigPortfolio.setNextAction(existLitigPortfolio.getNextAction());
				litigPortfolio.setOtherInfo(existLitigPortfolio.getOtherInfo());
			}
			else{

				CaseSumNew casesum = (CaseSumNew)HibernateTemplateEx.getInstance()
						.get(CaseSumNew.class, caseId);
				
				if(casesum.getOverdueDD()!=null){
					litigPortfolio.setOdDays(casesum.getOverdueDD().longValue());
				}
				if(casesum.getTotalOdAmt()!=null){
					litigPortfolio.setOdAmount(casesum.getTotalOdAmt().doubleValue());
				}
				
				BigDecimal currAmount =new BigDecimal(0);
				if(getRetAmount("currAmt",caseId,taskId)!=null)
				currAmount =getRetAmount("currAmt",caseId,taskId);
				Double retAmount=currAmount.doubleValue();
				BigDecimal totalAmount =new BigDecimal(0);
				if(getRetAmount("totalAmt",caseId,taskId)!=null)
				totalAmount =getRetAmount("totalAmt",caseId,taskId);
				Double retAmountSum=totalAmount.doubleValue();
				litigPortfolio.setRetAmount(retAmount);
				litigPortfolio.setRetAmountSum(retAmountSum);
			}
			
			RuTask curTask = (RuTask)HibernateTemplateEx.getInstance()
					.get(RuTask.class, taskId);
			
			litigPortfolio.setTheAgent(curTask.getPositionId());
			
			litigPortfolio.setAssignTime(curTask.getCreateTime());
			litigPortfolio.setId(litigPortfolioId);
			litigPortfolio.setCaseId(caseId);
			
			Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);
			litigPortfolio.setCheckTime(curDate);
			
			String errorMsg = "记录不存在，生成临时记录，请注意保存。";
			this.setTransientVar("errorMsg", errorMsg);
		}
		
		Position agentDetail = (Position)HibernateTemplateEx.getInstance()
				.get(Position.class, litigPortfolio.getTheAgent());
		if(agentDetail!=null){
		  this.setTransientVar("theAgentName", agentDetail.getPositionName());
		}
		
		return litigPortfolio;
	}
	
	private LitigPortfolio saveLitigPortfolio() throws ParseException {
		LitigPortfolio litigPortfolio = getLitigPortfolio();
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		String checkTime = request("checkTime").stringValue();
		if(StringUtils.isNotBlank(checkTime)){
			litigPortfolio.setCheckTime(sdf.parse(checkTime));
		}
		
		String ptpDueDate = request("ptpDueDate").stringValue();
		if(StringUtils.isNotBlank(ptpDueDate)){
			litigPortfolio.setPtpDueDate(sdf.parse(ptpDueDate));
		}
		
		String ptpAmount = request("ptpAmount").stringValue();
		if(StringUtils.isNotBlank(ptpAmount)){
			litigPortfolio.setPtpAmount(Double.valueOf(ptpAmount));
		}
		
		String odDays = request("odDays").stringValue();
		if(StringUtils.isNotBlank(odDays)){
			litigPortfolio.setOdDays(Long.valueOf(odDays));
		}
		
		String odAmount = request("odAmount").stringValue();
		if(StringUtils.isNotBlank(odAmount)){
			litigPortfolio.setOdAmount(Double.valueOf(odAmount));
		}
		
		String retAmount = request("retAmount").stringValue();
		if(StringUtils.isNotBlank(retAmount)){
			litigPortfolio.setRetAmount(Double.valueOf(retAmount));
		}
		
		String retAmountSum = request("retAmountSum").stringValue();
		if(StringUtils.isNotBlank(retAmountSum)){
			litigPortfolio.setRetAmountSum(Double.valueOf(retAmountSum));
		}
		
		String litigFileSubmitted = request("litigFileSubmitted").stringValue();
		litigPortfolio.setLitigFileSubmitted(litigFileSubmitted);
		
		String litigRegistered = request("litigRegistered").stringValue();
		litigPortfolio.setLitigRegistered(litigRegistered);
		
		String courtSessionOpened = request("courtSessionOpened").stringValue();
		litigPortfolio.setCourtSessionOpened(courtSessionOpened);
		
		String litigAdjudicated = request("litigAdjudicated").stringValue();
		litigPortfolio.setLitigAdjudicated(litigAdjudicated);
		
		String litigAdjuTime = request("litigAdjuTime").stringValue();
		if(StringUtils.isNotBlank(litigAdjuTime)){
			litigPortfolio.setLitigAdjuTime(sdf.parse(litigAdjuTime));
		}
		
		String exeFileSubmitted = request("exeFileSubmitted").stringValue();
		litigPortfolio.setExeFileSubmitted(exeFileSubmitted);
		
		String executionRegistered = request("executionRegistered").stringValue();
		litigPortfolio.setExecutionRegistered(executionRegistered);
		
		String excecutionAdjudicated = request("excecutionAdjudicated").stringValue();
		litigPortfolio.setExcecutionAdjudicated(excecutionAdjudicated);
		
		String otherItems = request("otherItems").stringValue();
		litigPortfolio.setOtherItems(otherItems);

		String communicationInfo =request("communicationInfo").stringValue();
		litigPortfolio.setCommunicationInfo(communicationInfo);
			
		String nextAction = request("nextAction").stringValue();
		if(StringUtils.isNotBlank(nextAction)){
			litigPortfolio.setNextAction(nextAction);
		}
		
		String otherInfo = request("otherInfo").stringValue();
		litigPortfolio.setOtherInfo(otherInfo);
		
		// 当前业务时间
		Date curDate = DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID);
				
		if(litigPortfolio.getPortfolioTime()==null){
			litigPortfolio.setPortfolioTime(curDate);
		}
		
		litigPortfolio.setUpdateBy(this.getUserId());
		litigPortfolio.setUpdateTime(curDate);
		
		HibernateTemplateEx.getInstance().saveOrUpdate(litigPortfolio);
		HibernateTemplateEx.getInstance().flush();
		
		return litigPortfolio;
	}

	/**
	 * 准备增加portfolio记录(新增页面)
	 * @return
	 * @throws ParseException 
	 */
	public Object actPreAddPortfolio() throws ParseException {
		int portfolioType = request("portfolioType").intValue(PORTFOLIO_TYPE_CFV);
		
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
	 	
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("portfolioType", portfolioType);
		this.setTransientVar("contractNo", contractNo);
		

		Map<String, String> yesNoMap = CFVInfoWebAction.getCommonMap(0);
		this.setTransientVar("yesNoMap", yesNoMap);
		
		Map<String, String> carStatusMap= CFVInfoWebAction.getCarStatusMap();
		this.setTransientVar("carStatusMap", carStatusMap);
		
		Map<String, String> visitAddrTypeMap=CFVInfoWebAction.getVisitAddrTypeMap();
		this.setTransientVar("visitAddrTypeMap", visitAddrTypeMap);
		
		switch (portfolioType) {
		case PORTFOLIO_TYPE_CFV:
			CfvPortfolio cfvPortfolio = getCfvPortfolio();
			this.setTransientVar("cfvPortfolio", cfvPortfolio);
			// 地址标识信息
			preSetFlag();
			break;
		case PORTFOLIO_TYPE_OUTSRC:
			OutsrcPortfolio outsrcPortfolio = getOutsrcPortfolio();
			this.setTransientVar("outsrcPortfolio", outsrcPortfolio);
			// 地址标识信息
			preSetFlag();
			break;
		case PORTFOLIO_TYPE_LITIG:
			LitigPortfolio litigPortfolio = getLitigPortfolio();
			this.setTransientVar("litigPortfolio", litigPortfolio);
			break;
		}
		
		return finish();
	}
	
	/**
	 * 保存portfolio记录
	 * @return
	 * @throws ParseException 
	 */
	public Object actSavePortfolio() throws ParseException{
		int portfolioType = request("portfolioType").intValue(PORTFOLIO_TYPE_CFV);

		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
	 	
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("portfolioType", portfolioType);
		this.setTransientVar("contractNo", contractNo);

		Map<String, String> yesNoMap = CFVInfoWebAction.getCommonMap(0);
		this.setTransientVar("yesNoMap", yesNoMap);
		
		Map<String, String> carStatusMap= CFVInfoWebAction.getCarStatusMap();
		this.setTransientVar("carStatusMap", carStatusMap);
		
		Map<String, String> visitAddrTypeMap=CFVInfoWebAction.getVisitAddrTypeMap();
		this.setTransientVar("visitAddrTypeMap", visitAddrTypeMap);
		
		try {
			switch (portfolioType) {
			case PORTFOLIO_TYPE_CFV:
				CfvPortfolio cfvPortfolio = saveCfvPortfolio();
				this.setTransientVar("cfvPortfolio", cfvPortfolio);
				// 保存地址标识
				saveFlag();
				break;
			case PORTFOLIO_TYPE_OUTSRC:
				OutsrcPortfolio outsrcPortfolio = saveOutsrcPortfolio();
				this.setTransientVar("outsrcPortfolio", outsrcPortfolio);
				// 保存地址标识
				saveFlag();
				break;
			case PORTFOLIO_TYPE_LITIG:
				LitigPortfolio litigPortfolio = saveLitigPortfolio();
				this.setTransientVar("litigPortfolio", litigPortfolio);
				break;
			}
			
			saveCollectonCode(portfolioType);
			
			String errorMsg = "保存成功。";
			this.setTransientVar("errorMsg", errorMsg);
		} catch (Exception e) {
			String errorMsg = "保存失败： "+ e.toString();
			this.setTransientVar("errorMsg", errorMsg);
			e.printStackTrace();
		}
		
		actPortfolioReview();
		
		return finish();
	}
	
	public Object actPortfolioList(){
		return null;
	}
	
	/**
	 * 列出最近5次portfolio
	 * @return
	 * @throws ParseException 
	 */
	public Object actPortfolioReview() throws ParseException{
		int portfolioType = request("portfolioType").intValue(PORTFOLIO_TYPE_CFV);
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
	 	
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("portfolioType", portfolioType);
		this.setTransientVar("contractNo", contractNo);
		
		int curStage = 1;
		LinkedHashMap<String,String> theStageMap = (LinkedHashMap<String,String>)getTheStageMap(taskId);
		 if(theStageMap!=null){
			 if(theStageMap.keySet().size()>0){
				 curStage = theStageMap.keySet().size();
			 }
		 }
		 
		SQL sql=null;
		// 用于查询当前区间是否有portfolio记录
		SQL sqlCount = null;
		// 用于查询该专员负责的区域和逾期 天数是否匹配
		
		switch (portfolioType) {
		case PORTFOLIO_TYPE_CFV:
			sql=SQL.begin().sql("select pf.*,task.task_category_name, to_char(task.create_time+(stage-1)*pff.pfl_freq, 'yyyy-mm-dd') as pfStartTime, to_char(task.create_time+stage*pff.pfl_freq-1, 'yyyy-mm-dd') as pfEndTime ")
			.sql(" from cfv_portfolio pf, TH_RU_TASK task ,portfolio_freq pff, th_task_category ttc ")
			.sql(" where task.task_id= pf.task_id  and ttc.task_category_id=task.task_category_id "+
					" and ttc.case_type_id=pff.case_type_id and pf.case_id=? and rownum <=5 ",caseId)
			.sql(" order by pf.portfolio_time desc")
			.end();
			
			sqlCount=SQL.begin().sql("select count(0) from cfv_portfolio pf where task_id=? and stage=?", taskId, curStage).end();
			
			break;
		case PORTFOLIO_TYPE_OUTSRC:
			sql=SQL.begin().sql("select pf.*,sp.position_name,task.task_category_name,to_char(task.create_time+(stage-1)*pff.pfl_freq, 'yyyy-mm-dd') as pfStartTime, to_char(task.create_time+stage*pff.pfl_freq-1, 'yyyy-mm-dd') as pfEndTime ")
					.sql(" from outsrc_portfolio pf, CM_CASE_SUM cc, TH_RU_TASK task , ct_csuser_area cca, TH_CASE_TYPE tct, th_task_category ttc, portfolio_freq pff,sm_position sp")
					.sql(" where pf.case_id=cc.case_id and cc.case_id= task.case_id and task.task_id= pf.task_id and sp.position_id=pf.the_agent " +
							"and cc.case_id=?  and tct.case_type_id=pff.case_type_id and rownum <=5 ",caseId)
			.sql(TaskQueryHandler.getRegionCdt(false,false,"cc", "task", "cca","tct", "ttc"), this.getUserId(), this.getUserId(), this.getPositionId())
			.sql(" order by pf.portfolio_time desc")
			.end();
			
			sqlCount=SQL.begin().sql("select count(0) from outsrc_portfolio pf where task_id=? and stage=?", taskId, curStage).end();
			break;
		case PORTFOLIO_TYPE_LITIG:
			sql=SQL.begin().sql("select pf.*,sp.position_name, task.task_category_name,to_char(task.create_time+(stage-1)*pff.pfl_freq, 'yyyy-mm-dd') as pfStartTime, to_char(task.create_time+stage*pff.pfl_freq-1, 'yyyy-mm-dd') as pfEndTime ")
					.sql(" from litig_portfolio pf, CM_CASE_SUM cc, TH_RU_TASK task , ct_csuser_area cca, TH_CASE_TYPE tct, th_task_category ttc, portfolio_freq pff,sm_position sp")
					.sql(" where pf.case_id=cc.case_id and cc.case_id= task.case_id  and task.task_id= pf.task_id and sp.position_id=pf.the_agent " +
							"and cc.case_id=?  and tct.case_type_id=pff.case_type_id and rownum <=5 ",caseId)
			.sql(TaskQueryHandler.getRegionCdt(false,false,"cc", "task", "cca","tct", "ttc"), this.getUserId(), this.getUserId(), this.getPositionId())
			.sql(" order by pf.portfolio_time desc")
			.end();
			
			sqlCount=SQL.begin().sql("select count(0) from litig_portfolio pf where task_id=? and stage=?", taskId, curStage).end();
			break;
		}
		
		int curStageCount = JdbcTemplateEx.getInstance().findInt(sqlCount);
		
		// 决定页面显示"增加" 还是 "更新"
		String operation = "";
			if(curStageCount>0){
			  operation = "Update";
			}
			else{
				operation = "Add";
			}
		this.setTransientVar("operation", operation);
		
		this.makePager_SQL(sql);
		
		actPreAddPortfolio();
		
		return finish();
	}
	
	/**获取到当前任务期间的回款金额，或者获取当前案件的所有回款金额总和
	 * @return BigDecimal
	 * @author 余琦
	 * @param String amtType,String caseId,String taskId
	 * */
	public static BigDecimal getRetAmount(String amtType,String caseId,String taskId){
		SQL Amtsql=SQL.begin().end();
		//类型“currAmt”表示当前任务期间的回款金额
		if("currAmt".equals(amtType)){
			Amtsql=SQL.begin().sql("select  sum(rp.receipt_amt) Amt from receivable_paid rp " +
					"JOIN  CONTRACT_RECEIVABLE_PAID crp ON rp.RECEIPT_ID = crp.RECEIPT_ID " +
					"WHERE  crp.CONTRACT_ID = (select contract_id from cm_case_sum where case_id=?) AND rp.RECEIPT_STS <> 'U' " +
					"and rp.receipt_dte >= (select t.create_time from th_ru_task t where task_id=? ) " +
					"and rp.receipt_dte <= decode((select t.closed_time from th_ru_task t where task_id=?)," +
					"null,(select sc.curr_date from sm_cutover sc where sc.case_type_id='0001')," +
					"(select t.closed_time from th_ru_task t where task_id=?))",caseId,taskId,taskId,taskId).end();
		}
		//类型“currAmt”表示当前案件的所有回款金额总和
		else{
			Amtsql=SQL.begin().sql("select  sum(rp.receipt_amt) Amt from receivable_paid rp " +
					"JOIN  CONTRACT_RECEIVABLE_PAID crp ON rp.RECEIPT_ID = crp.RECEIPT_ID " +
					"WHERE  crp.CONTRACT_ID = (select contract_id from cm_case_sum where case_id=?) AND rp.RECEIPT_STS <> 'U' ",
			caseId).end();
		}	
		Map AmountMap=JdbcTemplateEx.getInstance().findFirst(Amtsql);
		BigDecimal retAmount=(BigDecimal) AmountMap.get("Amt");
		return retAmount;
	}
	
	/**
	 * 保存行动代码. 参考CustCollectionWebAction.save
	 * @throws ParseException 
	 */
	public void saveCollectonCode(int portfolioType) throws ParseException{
		final String taskId = request("taskId").stringValue();
		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		
		final String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		
		final CustCollection custCollection = new CustCollection();
		custCollection.setCaseId(caseId);
		
		String collectionCodeId = null;
		// 根据客户反馈的PR行动代码逻辑，确定行动代码
		SQL sql;
		String positionId = "";
		if(StringUtils.isNotBlank(task.getPositionId())){
			positionId = task.getPositionId();
		}
		switch (portfolioType) {
		case PORTFOLIO_TYPE_CFV:
			collectionCodeId = COLLECTION_CODE_ID_PRCFV_P;
			break;
		case PORTFOLIO_TYPE_OUTSRC:
			collectionCodeId = COLLECTION_CODE_ID_PROCA_P;
			sql= SQL.begin().sql("select count(0) from BD_AGENT_INFOMATION where position_id=? and agent_type='ORA' and not exists (select agent_id from BD_AGENT_INFOMATION where position_id=? and agent_type='OCA')", positionId, positionId).end();
			// ORA的
			if(JdbcTemplateEx.getInstance().findInt(sql)>0){
				collectionCodeId = COLLECTION_CODE_ID_PRORA_P;
			}
			break;
		case PORTFOLIO_TYPE_LITIG:
			collectionCodeId = COLLECTION_CODE_ID_PRILC;
			sql= SQL.begin().sql("select count(0) from BD_AGENT_INFOMATION where position_id=?", positionId).end();
			// 已外包到律所的
			if(JdbcTemplateEx.getInstance().findInt(sql)>0){
				collectionCodeId = COLLECTION_CODE_ID_PROLF;
			}
			break;
		}
		
		CollectionCode collectionCode = (CollectionCode)HibernateTemplateEx.getInstance().get(CollectionCode.class, collectionCodeId);
		custCollection.setCollectionCodeId(collectionCode.getCollectionCodeId());
		custCollection.setCollectionCodeName(collectionCode.getCollectionCodeName());
		custCollection.setCollectionCodeComment(collectionCode.getCollectionCodeComment());
		custCollection.setPtpFlag(collectionCode.getIsPtpAmount());
		
		custCollection.setIsfinished("Y");
		
		final Timestamp curTime = DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID);
		custCollection.setCloseDatetime(curTime);
		
		// 客户需求, 催收记录备注对应“下一步计划”
		custCollection.setCollectionComment(request("nextAction").stringValue());
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		// 家访日期
		String cfvTime = request("cfvTime").stringValue();
		if (StringUtils.isNotBlank(cfvTime)) {
			custCollection.setNotifyTime(new Timestamp(sdf.parse(cfvTime).getTime()));
		}
		// 承诺还款日期
        String ptpDueDate = request("ptpDueDate").stringValue();
		if (StringUtils.isNotBlank(ptpDueDate)) {
			custCollection.setCommitDate(sdf.parse(ptpDueDate));
		}
		// 承诺还款金额
		String ptpAmount = request("ptpAmount").stringValue();
		if (StringUtils.isNotBlank(ptpAmount)) {
			custCollection.setCommitAmount(new BigDecimal(ptpAmount));
		}
		// 支付金额
		String retAmount = request("retAmount").stringValue();
		if (StringUtils.isNotBlank(retAmount)) {
			custCollection.setPaymentAmount(new BigDecimal(retAmount));
		}
		
		custCollection.setCollectionUser(this.getUserId());
		
		custCollection.setContractNo(contractNo);
		
		custCollection.setPositionId(this.getPositionId());
		custCollection.setTaskId(taskId);
		custCollection.setCreateDatetime(curTime);
				
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		
		custCollection.setContractId(caseSum.getContractId());
		CollectionHandler.getInstance().custom(custCollection);
		
		
		caseSum.setLastCollectionCode(custCollection.getCollectionCodeName());
		caseSum.setLastCollectionTime(curTime);
		
		if(custCollection.getPtpFlag().equals("Y")){
			caseSum.setPtpStatus("Y");
		}
		
		
		if(custCollection.getNotifyTime()!=null)
			task.setAppointDate(new Timestamp(custCollection.getNotifyTime().getTime()));
		
		TaskEngineFactory.handleTask(task, custCollection.getCollectionUser());
	}
	
	/**
	 * 查询出当前地址标识信息(参考FlagMaintainWebAction。actPreSetFlag)
	 */
	public void preSetFlag() {
		List addrConCode = EnumLoader.getInstance()
				.loadByName("List", "addrConCode").getData();
		setTransientVar("addrConCode", addrConCode);

		String caseId = request("caseId").stringValue();
		//this.setTransientVar("caseId", caseId);

		SQL sqlFlag = SQL.begin().sql("select o from CaseFlag o where o.caseId = ? ", caseId).end();
		CaseFlag caseFlag = (CaseFlag) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag);
		
		this.setTransientVar("CaseFlag", caseFlag);			
	}
	
	/**
	 * 保存地址标识信息
	 */
	public void saveFlag() {
		String caseId = request("caseId").stringValue();
		String homeAddr1FlagOn =request("homeaddr1_avl").stringValue()!=null?"Y":"N";
		String homeAddr1Flag = request("ha1").stringValue();
		String homeAddr2FlagOn = request("homeaddr2_avl").stringValue()!=null?"Y":"N";
		String homeAddr2Flag = request("ha2").stringValue();
		String homeAddr3FlagOn = request("homeaddr3_avl").stringValue()!=null?"Y":"N";
		String homeAddr3Flag = request("ha3").stringValue();
		String workAddr1FlagOn = request("workaddr1_avl").stringValue()!=null?"Y":"N";
		String workAddr1Flag = request("wa1").stringValue();
		String workAddr2FlagOn = request("workaddr2_avl").stringValue()!=null?"Y":"N";
		String workAddr2Flag = request("wa2").stringValue();
		String workAddr3FlagOn = request("workaddr3_avl").stringValue()!=null?"Y":"N";
		String workAddr3Flag = request("wa3").stringValue();		
		
		CaseFlag caseFlag = null;
		
		SQL sqlFlag = SQL.begin().sql("select o from CaseFlag o where o.caseId = ? ", caseId).end();
		caseFlag = (CaseFlag) HibernateTemplateEx.getInstance().findOneByHql(sqlFlag);		
		if (caseFlag == null) {
			caseFlag = new CaseFlag();
			
			// 这些标识不允许空，所以要初始化
			String strawBuyerOn = request("sbcon_avl").stringValue()!=null?"Y":"N";
			String strawBuyer = request("strawbuyercon").stringValue();
			String fieldFlagOn = request("fieldcon_avl").stringValue()!=null?"Y":"N";
			String fieldFlag = request("fieldcon").stringValue();
			String vehicleFlagOn = request("vehicon_avl").stringValue()!=null?"Y":"N";
			String vehicleFlag = request("vehicon").stringValue();
			String gpsFlag = request("GPS").stringValue()!=null?"Y":"N";
			caseFlag.setStrawBuyerOn(strawBuyerOn);
			caseFlag.setStrawBuyer(strawBuyer);
			caseFlag.setFieldFlagOn(fieldFlagOn);
			caseFlag.setFieldFlag(fieldFlag);
			caseFlag.setVehicleFlagOn(vehicleFlagOn);
			caseFlag.setVehicleFlag(vehicleFlag);
			caseFlag.setGpsFlag(gpsFlag);
		} 
				
		caseFlag.setCaseId(caseId);
		caseFlag.setHomeAddr1FlagOn(homeAddr1FlagOn);
		caseFlag.setHomeAddr1Flag(homeAddr1Flag);
		caseFlag.setHomeAddr2FlagOn(homeAddr2FlagOn);
		caseFlag.setHomeAddr2Flag(homeAddr2Flag);
		caseFlag.setHomeAddr3FlagOn(homeAddr3FlagOn);
		caseFlag.setHomeAddr3Flag(homeAddr3Flag);
		caseFlag.setWorkAddr1FlagOn(workAddr1FlagOn);
		caseFlag.setWorkAddr1Flag(workAddr1Flag);
		caseFlag.setWorkAddr2FlagOn(workAddr2FlagOn);
		caseFlag.setWorkAddr2Flag(workAddr2Flag);
		caseFlag.setWorkAddr3FlagOn(workAddr3FlagOn);
		caseFlag.setWorkAddr3Flag(workAddr3Flag);
		
		HibernateTemplateEx.getInstance().saveOrUpdate(caseFlag);
		HibernateTemplateEx.getInstance().flush();	
	}
	private void setCommonVar(){
		String positionId = this.getPositionId();
		String roleId=null;
		SQL rolesql=SQL.begin().sql("select role_id from sm_role_Position where position_id=?",positionId).end();
		List roleIdlist=JdbcTemplateEx.getInstance().find(rolesql);
		Iterator iter=roleIdlist.iterator();
		for(int i=0;i<roleIdlist.size();i++){
			Map map=(Map) roleIdlist.get(i);
			roleId=(String) map.get("role_id");
		}
		// 供页面显示的字符串:代理商，实地催收员
		String lable4TaskuserId = "";
		//判断岗位，判断是高级实地催收员还是外包专员、或者是诉讼专员。不同的岗位，查询的SQL语句不同。如果外包专员，查询的到的提醒列表SQL
		if(roleId.equals("GACR000013")){
			this.setTransientVar("portfolioType", PORTFOLIO_TYPE_OUTSRC);
			lable4TaskuserId = "代理商/负责人";
		}
		if(roleId.equals("GACR000014")){
			this.setTransientVar("portfolioType", PORTFOLIO_TYPE_LITIG);
			lable4TaskuserId = "代理商/负责人";
		}
		if(roleId.equals("GACR000011")){
			this.setTransientVar("portfolioType", PORTFOLIO_TYPE_CFV);
			lable4TaskuserId = "实地催收员";
		}
		this.setTransientVar("lable4TaskuserId", lable4TaskuserId);
	}	
	public Object actPageMoveFirst() {
		setCommonVar();
		return super.actPageMoveFirst();
	}

	public Object actPageMoveLast() {
		setCommonVar();
		return super.actPageMoveLast();
	}

	public Object actPageMoveNext() {
		setCommonVar();
		return super.actPageMoveNext();
	}

	public Object actPageMovePrev() {		
		setCommonVar();
		return super.actPageMovePrev();
	}
	public Object actPageMoveTo() {		
		setCommonVar();
		return super.actPageMoveTo();
	}
}
