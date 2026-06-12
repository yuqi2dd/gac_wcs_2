package net.atos.wcs.collectioncode.handler;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.collectioncode.LoseCollectionRecord;
import net.atos.wcs.entity.collectioncode.PtpCollection;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.infoRepair.service.OutInfRepairHandler;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskHelper;
import net.atos.wcs.task.helper.TaskQueryHandler;
import net.atos.wcs.task.runtime.TaskEngineFactory;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class CollectionHandler {

	private static CollectionHandler _instance = null;

	public static final String PTP_STATUS_PENDING = "P";
	public static final String PTP_STATUS_CANCEL = "C";
	public static final String PTP_STATUS_BROKEN = "B";
	public static final String PTP_STATUS_SATISFY = "S";
	public static final String PTP_STATUS_N = "N";
	public static final String PTP_STATUS_Y = "Y";
	public static final String P_SKIP_TASKCATEGORY ="P_SKIP_TASKCATEGORY";
	private CollectionHandler(){
		
	}
	public static CollectionHandler getInstance() {

		if (_instance == null) {
			_instance = new CollectionHandler();
		}
		return _instance;
	}
	
	public void custom(CustCollection custCollection){
		if(custCollection.getPtpFlag().equals("Y"))
			custCollection.setCollectionResult(CollectionHandler.PTP_STATUS_PENDING);
		//先保存，以便生成collection_id
		HibernateTemplateEx.getInstance().save(custCollection);
		
		if(custCollection.getPtpFlag().equals("Y")){
			SQL sql = SQL.begin().sql("select o from CustCollection o where o.caseId=?",custCollection.getCaseId())
				.sql(" and o.ptpFlag=?","Y").sql(" and o.collectionResult=?",CollectionHandler.PTP_STATUS_PENDING)
				.sql(" and o.collectionId<>?",custCollection.getCollectionId())
				.end();
			List<?> ptpCollHis = HibernateTemplateEx.getInstance().findByHQL(sql);
			
			for(Iterator<?> it=ptpCollHis.iterator();it.hasNext();){
				CustCollection cc = (CustCollection)it.next();
				cc.setCollectionResult(CollectionHandler.PTP_STATUS_CANCEL);
				HibernateTemplateEx.getInstance().update(cc);
			}
			
			PtpCollection ptpCollect = new PtpCollection();
			ptpCollect.setCollectionCodeName(custCollection.getCollectionCodeName());
			ptpCollect.setCollectionId(custCollection.getCollectionId());
			ptpCollect.setCommitAmount(custCollection.getCommitAmount());
			ptpCollect.setCommitDate(custCollection.getCommitDate());
			ptpCollect.setCollectionResult(CollectionHandler.PTP_STATUS_PENDING);
			
			HibernateTemplateEx.getInstance().save(ptpCollect);
			
		}
	}
	
	public void update( CustCollection custCollection,String caseId,String taskId,String positionId,String currentUserId,List<Boolean> isCloseReview ){
		if(isCloseReview==null){
			isCloseReview = new ArrayList<Boolean>();
			isCloseReview.add(false);
		}
		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		this.update(custCollection, caseId, task, positionId, currentUserId, isCloseReview);
	}
	public void update( CustCollection custCollection,String caseId,RuTask task,String positionId,String currentUserId,List<Boolean> isCloseReview ){
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
		//失联标识
		String[] lostContactCodes={"NR","PRCFV-P-N","PROCA-P-N","PRORA-P-N","VF"};
		List<String> lostContactCodesList = Arrays.asList(lostContactCodes);
		//可联标识
		String[] contactCodes={"RR","FVBW-Y","FVCW-Y","FVGW-Y","FVBH-Y","FVCH-Y","FVGH-Y","PRCFV-P-Y","PROCA-P-Y","PRORA-P-Y","RRI","RRP","RRS","RRC","RRN","RRF","RRO","FVBR-Y","FVBD-Y","FVO-Y","FVCR-Y","FVCO-Y","FVGO-Y"};
		List<String> contactCodesList = Arrays.asList(contactCodes);
		//可联但不发送站内消息
		String[] contactCodeNot ={"WLC"};
		List<String> contactCodesNotList = Arrays.asList(contactCodeNot);
		//复联标识
		String[] reviewCodes={"RR","RRP","RRC","RRO","RRS","RRI","RRN","RRF"};
		List<String> reviewCodesList = Arrays.asList(reviewCodes);
		//信息修复
		String[] stCode ={"ST1","ST2","ST3"};
		List<String> stCodesList = Arrays.asList(stCode);
		
		//关闭外包信息修复
		String[] closeCodes={"VS-N","VS-A"};
		List<String> closeCodesList = Arrays.asList(closeCodes);
		
		//外包信息修复下失联相关标识
		//String[] lostCodes={};
		//List<String> lostCodesList = Arrays.asList(lostCodes);
		
		//如果是失联标识 行动代码 ，且非外包公司岗位操作，更改案件失联标识
		if(lostContactCodesList.contains(custCollection.getCollectionCodeName())&&!("Y".equals(position.getIsOutsource()))){
			saveloseRecord(caseSum, custCollection, "Y");
		}
		//可联但不发送站内消息
		if(contactCodesNotList.contains(custCollection.getCollectionCodeName())&&!("Y".equals(position.getIsOutsource()))){
			saveloseRecord(caseSum, custCollection, "N");
		}
		//如果是可联标识 行动代码  ，且非外包公司岗位操作，更改案件失联标识
		if(contactCodesList.contains(custCollection.getCollectionCodeName())&&!("Y".equals(position.getIsOutsource()))){
			saveloseRecord(caseSum, custCollection, "N");
			//推送消息  信息修复阶段才发送消息  其他阶段下可联代码不发送消息
			if(TaskQueryHandler.IsInfoRepairCaseType(task.getTaskCategoryId())){
				OutInfRepairHandler.getInstance().infRepairSendMsg(caseSum,custCollection);
			}
		}
		
		if(custCollection.getNotifyTime()!=null){
			task.setAppointDate(new Timestamp(custCollection.getNotifyTime().getTime()));
		}
		TaskEngineFactory.handleTask(task, custCollection.getCollectionUser());
		
		boolean  isSME = "N".equals(caseSum.getSmeFlag());
		//信息修复暂挂队列下RR,RRP,RRC,RRO,RRS,RRI,RRN,RRF
		if (reviewCodesList.contains(custCollection.getCollectionCodeName()) && isSME ) {
			// 如果是复联标识，且为外包信息修复公司,任务转到信息修复复核队列
			boolean isOut = TaskQueryHandler.isOutInfoRepairCompany(positionId);
			//boolean isSkipTaskCategory = this.isSkipTaskCategory(task.getTaskCategoryId());
			if(isOut){
				TaskHelper.outSourceCaseReasign(task.getTaskId());
				isCloseReview.set(0, true);
			}
			//信息修复暂挂队列下RR,RRP,RRC,RRO,RRS,RRI,RRN,RRF自动跳出并关闭案件
			boolean isSkipHungTaskCategory =  this.isSkipHungTaskCategory(task.getTaskCategoryId());
			if(isSkipHungTaskCategory){
				TaskEngineFactory.closeTask(task, currentUserId);
				isCloseReview.set(0, true);
			}
		}
		
		// 如果是信息修复复核队列下VS-A或VS-N行动代码，关闭信息修复
		if (closeCodesList.contains(custCollection.getCollectionCodeName()) && isSME ) {
			boolean isReviewCategory = TaskQueryHandler.PositionIsBelongTaskCategory(positionId, task.getTaskCategoryId(), TaskConstant.INFO_REVI_CATEGORY);
			if(isReviewCategory){
				//	RuTask task = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
				TaskEngineFactory.closeTask(task, currentUserId);
				isCloseReview.set(0, true);
				saveloseRecord(caseSum, custCollection, "N");
				//推送消息通知
				OutInfRepairHandler.getInstance().infRepairSendMsg(caseSum,custCollection);
			}
		}
		
		// 如果是信息修复复核队列下VF或WLC行动代码，设置为失联
//		if (lostCodesList.contains(custCollection.getCollectionCodeName()) && isSME) {
//			boolean isReviewCategory = TaskQueryHandler.PositionIsBelongTaskCategory(positionId, task.getTaskCategoryId(), TaskConstant.INFO_REVI_CATEGORY);
//			if(isReviewCategory){
//				saveloseRecord(caseSum, custCollection, "Y");
//			}
//		}
	
		//【信息修复员】信息修复队列在当期出现第一个ST1,ST2，ST3时，自动进入【信息修复暂挂】队列
		if(stCodesList.contains(custCollection.getCollectionCodeName())){
			boolean isSkipTaskCategory = this.isSkipTaskCategory(task.getTaskCategoryId());
			if(isSkipTaskCategory){
				reasignSkipStock(task);
				isCloseReview.set(0, true);
			}
		}
		caseSum.setLastCollectionCode(custCollection.getCollectionCodeName());
		caseSum.setLastCollectionTime(DateUtils.getBusinessTimestamp("0001"));
		
		if(custCollection.getPtpFlag().equals("Y")){
			caseSum.setPtpStatus("Y");
		}
		
			
		if (custCollection.getCollectionResult() != null && custCollection.getCollectionResult().equals(CollectionHandler.PTP_STATUS_PENDING)) {
			caseSum.setPtpResult(CollectionHandler.PTP_STATUS_PENDING);
		}
		HibernateTemplateEx.getInstance().save(caseSum);
	}
	
	private void reasignSkipStock(RuTask task) {
		TaskCategory targetTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class,  TaskConstant.INFO_STOCK_CATEGORY);
		TaskCategory fromTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());

		TaskEngineFactory.transferCase(task, targetTaskCategory, fromTaskCategory, "admin", task.getPositionId(), task.getUserId(), task.getLastUpdateTime(),"");
	}
	//是否是信息修复暂挂队列
	private boolean isSkipHungTaskCategory(String taskCategoryId) {
		return TaskConstant.INFO_STOCK_CATEGORY.equals(taskCategoryId);
	}
	//在配置的信息修复阶段队列
	private boolean isSkipTaskCategory(String taskCategoryId) {
		SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,P_SKIP_TASKCATEGORY).end();
		
		Map m = JdbcTemplateEx.getInstance().findFirst(sql);
		
		String v = m==null?"":(m.get("value")==null?"":(String)m.get("value"));
		
		return v.contains(taskCategoryId);
	}
	private void saveloseRecord(CaseSumNew caseSum, CustCollection custCollection, String contractFlag) {
		caseSum.setLostContactFlag(contractFlag);
		LoseCollectionRecord lcr=new LoseCollectionRecord();
		lcr.setCollectionId(custCollection.getCollectionId());
		lcr.setCaseId(custCollection.getCaseId());
		lcr.setCollectionCodeName(custCollection.getCollectionCodeName());
		lcr.setCollectionCodeComment(custCollection.getCollectionCodeComment());
		lcr.setCollectionUser(custCollection.getCollectionUser());
		lcr.setCreateDatetime(custCollection.getCreateDatetime());
		lcr.setLostContactFlag(contractFlag);
		HibernateTemplateEx.getInstance().save(lcr);
	}
	
	/**
	 * 
	 * @param code
	 * @return
	 */
	public CollectionCode getCollectionCode(String code){
		
		SQL sql = SQL.begin().sql("select code from CollectionCode as code ,CollectionCodeMap map where code.collectionCodeId = map.collectionCodeId and map.code = ? ",code).end();
		
		Object o = HibernateTemplateEx.getInstance().findOneByHql(sql);
		return o==null?null:(CollectionCode)o;
	}

	public List filterCollectionCodes(List collectionCodes, String caseTypeId){
		List filterCodes = new ArrayList();
		if(collectionCodes != null){
			if(TaskConstant.CASE_TYPE_PHONE.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_PHONE_COLL"))){
						filterCodes.add(codeMap);
					}
				}
			}else if(TaskConstant.CASE_TYPE_FIELD.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_FIELD_COLL"))){
						filterCodes.add(codeMap);
					}
				}
			}else if(TaskConstant.CASE_TYPE_OUTSRC.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_OUTSR_COLL"))){
						filterCodes.add(codeMap);
					}
				}
			}else if(TaskConstant.CASE_TYPE_LITIG.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_LITIG_COLL"))){
						filterCodes.add(codeMap);
					}
				}
			}else if(TaskConstant.CASE_TYPE_WRITE.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_PRE_WRTOFF"))){
						filterCodes.add(codeMap);
					}
				}
			}else if(TaskConstant.CASE_TYPE_OTHER.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_OTHER_BOWL"))){
						filterCodes.add(codeMap);
					}
				}
			}else if(TaskConstant.CASE_TYPE_REPOSS.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_REPOSS_COL"))){
						filterCodes.add(codeMap);
					}
				}
			}else if(TaskConstant.CASE_TYPE_REPAIR.equals(caseTypeId)){
				for(int i=0; i<collectionCodes.size(); i++){
					Map codeMap = (Map)collectionCodes.get(i);
					if("Y".equals(codeMap.get("BL_INF_REPAIR"))){
						filterCodes.add(codeMap);
					}
				}
			}
		}
		return filterCodes;

	}
}
