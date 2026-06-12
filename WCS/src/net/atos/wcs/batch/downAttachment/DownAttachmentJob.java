package net.atos.wcs.batch.downAttachment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.attache.ImageAttachment;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 下载影响系统审批材料和放款材料
 *
 */

@SuppressWarnings({"rawtypes","unchecked"})
public class DownAttachmentJob extends JobTask implements GacBatchConstants{

	protected final Log logger = LogFactory.getLog(getClass());
	private int maxThread = 3;
	private int maxErrorNum;
	private static final String MAX_ERRORS = "RS_MAX_ERROR_NUM";
	
	private static final String NOT_DEAL_TYPE = "NOT_DEAL_TYPE";
	
	
	public Map<String,String> attacheTypeMap = new ConcurrentHashMap();
	
	public List<String> notDealType =new ArrayList();
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void downAttachmentJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2121);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_IMAGE_DOWN_ATTACH);
		this.setTaskName(GacBatchConstants.JOB_IMAGE_DOWN_ATTACH);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_IMAGE_DOWN_ATTACH,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_IMAGE_DOWN_ATTACH,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		String bizDate= DateUtils.getBusinessDate(DateUtils.DATE_PATTERN_S, "0001");
		
		init();
		
		insertDownAttachement(bizDate);
		downAttachement(bizDate);
		clear();
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

	private void downAttachement(String bizDate) throws InterruptedException{
		DownCaseQueue queue = new DownCaseQueue();
		List threadList = new ArrayList<DownAttachementWorkerThread>();
		
		this.addMessage("DownAttachmentJob-开始下载附件...");

		try{
			maxThread = Integer.parseInt(DOWN_ATTACH_THREAD_NUM);//从配置文件读取线程数
		}catch(Exception e){
			maxThread = 3;
			e.printStackTrace();
		}
		for (int i = 0; i < maxThread; i++) {
			String threadName = "DownAttachementWorkerThread" + i;
			DownAttachementWorkerThread thread = new DownAttachementWorkerThread(threadName, queue);
			logger.info("Initilize DownAttacheWorkerThread..... " + thread.getName());
			thread.setJob(this);
			//thread.setRcmt(this);
			thread.start();
			threadList.add(thread);
		}
		int queueSize = queue.getQueueSize();
		int tempCount = 0;
		Throwable ex = null;
		//ReassignCaseWorkerThread thread  = null;
		DownAttachementWorkerThread thread  = null;
		this.addMessage("DownAttachmentJob-需要处理的案件数量:" + queueSize);
		while(true){
			boolean flag = true;
			for (int i = 0; i < maxThread; i++) {
				thread = (DownAttachementWorkerThread) threadList.get(i);
				flag = flag && !(thread.isAlive());
				if(ex == null)
					ex = thread.getEx();
			}
			
			if (ex != null)
				for (int i = 0; i < maxThread; i++) {
					thread = (DownAttachementWorkerThread) threadList.get(i);
					thread.setTerminateFlag(true);
				}
			
			this.addMessage("DownAttachmentJob-当前处理的案件数量:" + queue.getProcessed());
			
			if(flag) {
				for (int i = 0; i < maxThread; i++) {
					//caseStat.add(((DownAttachementWorkerThread) threadList.get(i)).getStat());
				}
				break;
			}
			
			logger.info("[Down Attache Cases] Queue:" + queueSize + " Remain:" + (queueSize - queue.getProcessed()) + " Speed:" + (queue.getProcessed() - tempCount) + "/25s");
			tempCount = queue.getProcessed();			
			
			Thread.sleep(25000L);
		}
		this.addMessage("下载附件主流程:" + (ex == null ? "成功完成" : "异常结束"));
		
		//this.setCutMsg(false);
		if(ex != null) {
			Iterator it = threadList.iterator();
			while (it.hasNext()) {
				DownAttachementWorkerThread t = (DownAttachementWorkerThread) it.next();
				Throwable e = t.getEx();
				if (e != null) {
					addMessage("下载失败 failed! " + e.getMessage());
				}
			}
			
		}
		
		
		if(ex!=null){
			throw Exceptions.source(ex);
		}
	}
	private void insertDownAttachement(String bizDate) throws InterruptedException{
		
		this.addMessage("开始处理要下载附件案件...");
		GetDownCaseQueue queue = new GetDownCaseQueue(bizDate);
		List idList;
		
		while (true) {
			try {
				idList = (List) queue.getIdList();
			} catch (NoSuchElementException e) {
				// the queue is empty, break current thread
				break;
			}
            logger.info("wusj--insertDownAttachement--idList=" + idList);
			insertDown(idList);
			idList.clear();
		}
	}
	private void insertDown(List idList) {
		Map<String,ImageAttachment> imageAttacheMap = new HashMap();
		Map<String,String> proposalNbrMap = new HashMap();
		Map<String,String> caseIdMap = new HashMap();
		initDownData(idList,imageAttacheMap,proposalNbrMap,caseIdMap);
		try{
			batchSaveDownAttachement(caseIdMap, proposalNbrMap, imageAttacheMap);
		}catch(Exception e){
			logger.error("异常："+e.getMessage(), e);
		}finally{
			imageAttacheMap.clear();
			proposalNbrMap.clear();
			caseIdMap.clear();
		 
		}
	}

	private void batchSaveDownAttachement(Map<String, String> caseIdMap,
			Map<String, String> proposalNbrMap,
			Map<String, ImageAttachment> imageAttacheMap) {
		
		for (String contractNo : caseIdMap.keySet()) {
		//	String caseId = caseIdMap.get(conttractNo);
			ImageAttachment a = null;
			
			if(imageAttacheMap.containsKey(contractNo)){//如果已经之前存在已经下载的
				a = imageAttacheMap.get(contractNo);
				a.setDownloadStatus("N");
				a.setUpdateAddress(null);
				a.setUpdateDate(new Date());
			}else{
				a = new ImageAttachment();
				a.setContractNo(contractNo);
				a.setCaseId(caseIdMap.get(contractNo));
				 
				if(!proposalNbrMap.containsKey(contractNo)){
					logger.info("合同"+contractNo+"没有查询到申请号。");
					continue;
				}
				a.setProposalNbr(proposalNbrMap.get(contractNo));
				a.setStatus("P");
				a.setDownloadStatus("N");
				a.setCreateDate(new Date());
				a.setUpdateDate(new Date());
			}
			HibernateTemplateEx.getInstance().saveOrUpdate(a);
		}
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
	}

	private void initDownData(List idList,
			Map<String, ImageAttachment> imageAttacheMap,
			Map<String, String> proposalNbrMap, Map<String, String> caseIdMap) {
		SQL iaSql = SQL.begin().sql("from ImageAttachment i where i.caseId ").in(idList).end();
		List l = HibernateTemplateEx.getInstance().findByHQL(iaSql);
		String exitImageConNos = "";
		for (Object object : l) {
			ImageAttachment a = (ImageAttachment) object;
			imageAttacheMap.put(a.getContractNo(), a);
            exitImageConNos = exitImageConNos + "," + a.getContractNo();
		}
        logger.info("wusj--initDownData--exitImageConNos=" + exitImageConNos);
		l.clear();
		SQL contractSql = SQL.begin().sql("select ccs.contract_no CONTRACTNO,SUBSTR(c.proposal_nbr,0,10) APPNO,ccs.case_Id CASEID from contract c,cm_contract_sum ccs where ccs.contract_id= c.contract_id and ccs.case_id ").in(idList).end();
		l = JdbcTemplateEx.getInstance().find(contractSql);
		for (Object object : l) {
			Map a =  (Map) object;
			String contractNo = a.get("CONTRACTNO")==null?null: a.get("CONTRACTNO").toString();
			String caseId = a.get("CASEID")==null?null: a.get("CASEID").toString();
			String proposalNbr = a.get("APPNO")==null?null: a.get("APPNO").toString();
			proposalNbrMap.put(contractNo, proposalNbr);
			caseIdMap.put(contractNo, caseId);
		}
        logger.info("wusj--initDownData--proposalNbrMap=" + proposalNbrMap);
        logger.info("wusj--initDownData--caseIdMap=" + caseIdMap);
		l.clear();
	}

	private void clear() {
		if(attacheTypeMap!=null){
			attacheTypeMap.clear();
		}
		if(notDealType!=null){
			notDealType.clear();
		}
	}
	private void init() {
		/*RegionInfoService regionInfoService = new RegionInfoService();
		this.regionInfo = regionInfoService.queryAllRegionInfo();	*/
		
		String num;
		if(CommonUtils.isWebApp()){
		   num = SysParamHandler.getInstance().getParamValue(MAX_ERRORS);
		}
		else{
		  num = GacBatchConstants.MAX_ERRORS;
		}
		
		if (num == null) {
			num = "10";
		}
		try {
			maxErrorNum = Integer.valueOf(num).intValue();
		} catch (Exception e1) {
			logger.error(MAX_ERRORS + "param not exist",e1);
			maxErrorNum = 10;
		}
		attacheTypeMap= new ConcurrentHashMap();
		SQL sql = SQL.begin().sql("select type_id ID ,type_name NAME from ct_image_attache_type where isvalid ='Y'").end();
		List l =JdbcTemplateEx.getInstance().find(sql);
		if(l!=null){
			for (Object object : l) {
				Map o =(Map)object;
				attacheTypeMap.put(o.get("ID").toString(), o.get("NAME").toString());
			}
		}
		l.clear();
		logger.info("wusj--init--attacheTypeMap=" + attacheTypeMap);
		String notDeal=null;
		try{
			SQL pql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,NOT_DEAL_TYPE).end();
			
			Map m = JdbcTemplateEx.getInstance().findFirst(pql);
			
			notDeal = m==null?"":(m.get("value")==null?"":(String)m.get("value"));
			 
		}catch(Exception e){
			logger.error("获取配置不处理下载附件异常.",e);
			notDeal = "";
		}
		notDealType.clear();
		if(!StringUtils.isNullOrEmpty(notDeal)){
			String[]notDeals  = notDeal.split(",");
			//notDealType =Arrays.asList(notDeals);
			Collections.addAll(notDealType, notDeals);
		}else{
			logger.error("没有不要处理的附件类型.");
		}
        logger.info("wusj--init--notDealType=" + notDealType);
	}
	public int getMaxErrorNum() {
		return maxErrorNum;
	}

	public void setMaxErrorNum(int maxErrorNum) {
		this.maxErrorNum = maxErrorNum;
	}

	public int getMaxThread() {
		return maxThread;
	}

	public void setMaxThread(int maxThread) {
		this.maxThread = maxThread;
	}
	
	
}
