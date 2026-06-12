package net.atos.wcs.repossession.service;

import java.util.List;

import net.atos.wcs.entity.assessestimate.AssessEstimate;
import net.atos.wcs.entity.buyerprice.BuyerPrice;
import net.atos.wcs.entity.carInfo.CarInfoMain;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.repossessionprocess.RepossProcess;
import net.atos.wcs.entity.repossessionput.RepossPut;
import net.atos.wcs.task.helper.TaskQueryHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.StringUtils;

public class RepossHelper {
	private static RepossHelper _inst;
	private static Object _obj = new Object();
	public static RepossHelper getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new RepossHelper();
			}
		}
		return _inst;
	}
	public RepossEntry getRepossByContractNo(String caseId,String contractNo){
		Object repossEntry = null;
		if(StringUtils.isNullOrEmpty(caseId)&&StringUtils.isNullOrEmpty(contractNo))
			return null;
		
		SqlBuilder hql = SQL.begin().sql("from RepossEntry where 1=1 ");
				
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql.sql(" and  caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql.sql(" and contractNo=?",contractNo);
		}
		repossEntry =  HibernateTemplateEx.getInstance().findOneByHql(hql.end());
		return repossEntry==null?null:(RepossEntry) repossEntry ;
	}
	/* 获取发动机号
	 * 以caseSum 中的数据为准，如果为空则需查询原cms系统的车辆信息表
	 * */
	/*public static String getEngineNbr(CaseSumNew caseSum){
		 String contractId=caseSum.getContractId().toString();
			String engineNbr="";//发动机号
			if(caseSum.getEngineNo()!=null&&caseSum.getEngineNo().trim()!="")
				engineNbr=caseSum.getEngineNo();
			else{
				SQL sqlcarEngineNbr = SQL.begin().sql("select t2.engine_nbr from contract_asset t1 ")
						.sql("left join vehicle_information t2 on t1.asset_id=t2.asset_id ")
						.sql("where t1.CONTRACT_ID=?",contractId).end();
				Map carEngineNbrMap= JdbcTemplateEx.getInstance().findFirst(sqlcarEngineNbr);
				if (carEngineNbrMap!=null && carEngineNbrMap.size()!=0){
					engineNbr=carEngineNbrMap.get("engine_nbr")+"";
			    }
			}
		 return engineNbr;
	 }
	*/
	

	/* 收车列表关联任务
	 * 以caseSum 中的数据为准，如果为空则需查询原cms系统的车辆信息表
	 * */
	public SqlBuilder getSqlBuilder(String positionId,String userId,SqlBuilder sqlBuilder){
		//判断是否为外包专员或者诉讼专员 ，该专员通过无条件任务查询获取当前用户当前岗位所有任务的案件对应的收车列表
    	boolean isoutcsuser = TaskQueryHandler.ISOutCSuser(positionId);
 		if (isoutcsuser) {
 			sqlBuilder.sql(" join (select distinct objCaseSumNew.case_id from CM_CASE_SUM objCaseSumNew ")
    	 		.sql("join th_ru_task objRuTask  on objCaseSumNew.Case_Id = objRuTask.Case_Id ")
 				.sql("join th_task_category ttcag    on ttcag.task_category_id = objRuTask.Task_Category_Id "+
 					" join TH_CASE_TYPE tctype    on tctype.case_type_id = ttcag.case_type_id " +
	 				" join CT_CSUSER_AREA objccarea on tctype.case_type_id = objccarea.task_category ");
 			sqlBuilder.sql("where objRuTask.Closed_Time is null " )
 				.sql("and (( objRuTask.position_Id=? and objRuTask.user_id=?)",positionId,userId)
 				.sql("or  ( objRuTask.user_Id is null and (objRuTask.follow_up_ps = ? " +
    	 				"or (objRuTask.follow_up_ps is null and   objCaseSumNew.region_Cde = objccarea.area_Code and  objccarea.user_Id = ? and " +
    	 				"objccarea.position_Id = ? and  nvl(objCaseSumNew.overdue_DD,0) > = objccarea.od_days_start and " +
    	 				" nvl(objCaseSumNew.overdue_DD,0) < = objccarea.od_days_end " +
						"AND (objccarea.OUTSOURCE_LITIGA_FLAG = 'A' OR objccarea.OUTSOURCE_LITIGA_FLAG = objCaseSumNew.OUTSOURCE_LITIGA_FLAG ) " +
								"))))  and  (tctype.case_Type_Id = 'LITIG_COLL' or tctype.case_Type_Id = 'OUTSR_COLL')",
    	 				userId,userId,positionId);
 			sqlBuilder.sql(") temp  on  temp.case_id=t1.case_id ") ; 
 		}
 		//判断是否为各个区的车辆处置专员,则按照车辆处置专员区域映射的关系,判断收车案件的跟进人
    	boolean isrepossuser = TaskQueryHandler.ISReposUser(positionId);
 		if (isrepossuser) {
 			sqlBuilder.sql(" join CT_CSUSER_AREA objccarea on t2.region_Cde = objccarea.area_Code ");
 			sqlBuilder.sql("where objccarea.user_Id = ? and objccarea.position_Id = ? and  nvl(t2.overdue_DD,0) > = objccarea.od_days_start and " +
    	 				" nvl(t2.overdue_DD,0) < = objccarea.od_days_end and objccarea.task_category='REPOSS_COL' " +
						" AND (objccarea.OUTSOURCE_LITIGA_FLAG = 'A' OR objccarea.OUTSOURCE_LITIGA_FLAG = t2.OUTSOURCE_LITIGA_FLAG )",
    	 				userId,positionId);
 			
 		}else{
 			sqlBuilder.sql(" where 1=1 ");
 		}
 		
		 return sqlBuilder;
	 }

	
	public CarInfoMain getCarInfoMainByContractNo(String caseId,String contractNo){
		Object carInfoMain = null;
		if(StringUtils.isNullOrEmpty(caseId)&&StringUtils.isNullOrEmpty(contractNo))
			return null;
		
		SqlBuilder hql = SQL.begin().sql("from CarInfoMain where 1=1 ");
				
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql.sql(" and  caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql.sql(" and contractNo=?",contractNo);
		}
		carInfoMain =  HibernateTemplateEx.getInstance().findOneByHql(hql.end());
		return carInfoMain==null?null:(CarInfoMain) carInfoMain ;
	}
	public RepossProcess getRepossProcessByContractNo(String caseId,String contractNo){
		Object repossProcess = null;
		if(StringUtils.isNullOrEmpty(caseId)&&StringUtils.isNullOrEmpty(contractNo))
			return null;
		
		SqlBuilder hql = SQL.begin().sql("from RepossProcess where 1=1 ");
				
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql.sql(" and  caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql.sql(" and contractNo=?",contractNo);
		}
		repossProcess =  HibernateTemplateEx.getInstance().findOneByHql(hql.end());
		return repossProcess==null?null:(RepossProcess) repossProcess ;
	}
	
	
	public RepossPut getRepossPutByContractNo(String caseId,String contractNo){
		Object repossPut = null;
		if(StringUtils.isNullOrEmpty(caseId)&&StringUtils.isNullOrEmpty(contractNo))
			return null;
		
		SqlBuilder hql = SQL.begin().sql("from RepossPut where 1=1 ");
				
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql.sql(" and  caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql.sql(" and contractNo=?",contractNo);
		}
		repossPut =  HibernateTemplateEx.getInstance().findOneByHql(hql.end());
		return repossPut==null?null:(RepossPut) repossPut ;
	}
	
	public BuyerPrice getBuyerPriceByContractNo(String caseId,String contractNo,String buyerName){
		Object repossPut = null;
		if(StringUtils.isNullOrEmpty(caseId)&&StringUtils.isNullOrEmpty(contractNo))
			return null;
		
		SqlBuilder hql = SQL.begin().sql("from BuyerPrice o where 1=1 ");
				
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql.sql(" and  o.caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql.sql(" and o.contractNo=?",contractNo);
		}
		if(!StringUtils.isNullOrEmpty(buyerName)){
			  hql.sql("and o.buyerName=?",buyerName);
		}
		repossPut =  HibernateTemplateEx.getInstance().findOneByHql(hql.end());
		return repossPut==null?null:(BuyerPrice) repossPut ;
	}
	
	public List getBuyerPriceList(String caseId,String contractNo){
		Object repossPut = null;
		if(StringUtils.isNullOrEmpty(caseId)&&StringUtils.isNullOrEmpty(contractNo))
			return null;
		
		SqlBuilder hql = SQL.begin().sql("from BuyerPrice where 1=1 ");
				
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql.sql(" and  caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql.sql(" and contractNo=?",contractNo);
		}
		return HibernateTemplateEx.getInstance().findByHQL(hql.end());
	}
	
	public List getAssessEstimateList(String caseId,String contractNo){
		SqlBuilder sqlEs = SQL.begin().sql("select * from BD_ASSESS_ESTIMATE bae where 1=1  ");
		if(!StringUtils.isNullOrEmpty(caseId)){
			sqlEs.sql(" and  case_Id=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			sqlEs.sql(" and contract_No=?",contractNo);
		}
        List estimateList = JdbcTemplateEx.getInstance().find(sqlEs.end());
		return estimateList;
	}
	public List getAssessEstimateObjList(String caseId,String contractNo){
		SqlBuilder sqlEs = SQL.begin().sql("select o from AssessEstimate o where 1=1  ");
		if(!StringUtils.isNullOrEmpty(caseId)){
			sqlEs.sql(" and  o.caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			sqlEs.sql(" and o.contractNo=?",contractNo);
		}
        List estimateList = HibernateTemplateEx.getInstance().findByHQL(sqlEs.end());
		return estimateList;
	}
	

	public List getRepossMemoList(String caseId,String contractNo){
		SqlBuilder sqlEs = SQL.begin().sql("select * from BD_REPOSS_MEMO bae where 1=1  ");
		if(!StringUtils.isNullOrEmpty(caseId)){
			sqlEs.sql(" and  case_Id=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			sqlEs.sql(" and contract_No=?",contractNo);
		}
		sqlEs.sql("  order by ADD_TIME DESC")  ;
        List estimateList = JdbcTemplateEx.getInstance().find(sqlEs.end());
		return estimateList;
	}
	public AssessEstimate getAssessEstimateByContractNo(String caseId,String contractNo,String assessCompany){
		Object assessEstimate = null;
		if(StringUtils.isNullOrEmpty(caseId)&&StringUtils.isNullOrEmpty(contractNo))
			return null;
		
		SqlBuilder hql = SQL.begin().sql("from AssessEstimate where 1=1 ");
				
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql.sql(" and  caseId=?",caseId);
		}
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql.sql(" and contractNo=?",contractNo);
		}
		if(!StringUtils.isNullOrEmpty(assessCompany)){
			hql.sql(" and assessCompany=?",assessCompany);
		}
		assessEstimate =  HibernateTemplateEx.getInstance().findOneByHql(hql.end());
		return assessEstimate==null?null:(AssessEstimate) assessEstimate ;
	}
	public boolean isAllCarPut(String caseId) {
		SQL sql = SQL.begin().sql("select count(*) from RepossEntry re where not exists (select 1 from  RepossProcess rp where rp.contractNo = re.contractNo ) and re.caseId = ? ",caseId).end();
		int i =HibernateTemplateEx.getInstance().findInt(sql, -1);
		if(i> 0){
			return false;
		}
		sql = SQL.begin().sql("select count(*) from RepossEntry re where exists (select 1 from  RepossProcess rp where rp.contractNo = re.contractNo and re.carPutTime is null) and re.caseId = ? ",caseId).end();
		int j =HibernateTemplateEx.getInstance().findInt(sql, -1);
		if(j> 0){
			return false;
		}
		return true;
	}
}
