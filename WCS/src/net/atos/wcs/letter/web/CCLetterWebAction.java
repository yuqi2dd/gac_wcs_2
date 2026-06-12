package net.atos.wcs.letter.web;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.letter.CaseSumLetter;
import net.atos.wcs.entity.letter.CmLetterContent;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.letter.service.CCLetterService;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import workbench.apps.css.entities.generated.FormatTemplate;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;
import workbench.utils.DocTemplateEntry;
import workbench.utils.PropertiesFileUtil;
import workbench.utils.StringUtils;
import workbench.utils.Word2007Utils;

public class CCLetterWebAction extends DaoWebAction{

	public static Properties intefaceProperties;
	
	String entityName = "";

	public String getEntityName()
	{
		return entityName;
	}

	public void setEntityName(String eName) {
		this.entityName = eName;
	}
	
	CCLetterService ccLetterService;
	
	public CCLetterService getCcLetterService() {
		return ccLetterService;
	}

	public void setCcLetterService(CCLetterService ccLetterService) {
		this.ccLetterService = ccLetterService;
	}

	//进入发送信函页面方法
	public Object actPreSendLetter() throws Exception
	{
		String taskId = request("taskId").stringValue();
		RuTask rutask = (RuTask) EntityManager.get(RuTask.class, taskId);
		
		//MyCase cases = task.getMyCase();
		setTransientVar("taskId",taskId);
	
		setTransientVar("task", rutask);
		
		String positionId = request("positionId").stringValue();
		String taskTypeId = request("taskTypeId").stringValue();
		
		List letterTemplates = EnumLoader.getInstance().loadByName("List","letterTemplateList").getData();
		
		setTransientVar("templatelist",letterTemplates);
		
		CaseSumNew casesum =(CaseSumNew)EntityManager.get(CaseSumNew.class,rutask.getCaseId());
		//setTransientVar("lastSendInfo",new LastSendInfoHelper(casesum.getLastLetterUser(),casesum.getLastLetterTmt(),casesum.getLastLetterTime()));
	    setTransientVar("contractNbr",casesum.getContractNo());
	   
		List receiverList =  ccLetterService.getAddressbyContract(casesum.getContractId());
		setTransientVar("receiverList",receiverList);
		return success();
	}
	
	//人工信函发送方法
	public Object actSendLetter()
	{		
		final String caseId = request("caseId").stringValue();
		final String templateCde= request("templateName").stringValue();
		final String userId = this.getUserId();

		String receiver =  request("receiver").stringValue();
		final Map<String,Object> paras = new HashMap<String,Object>();
		String[] paraArray = receiver.split(",");
		paras.put("bpRoleCde", paraArray[0]);
		paras.put("bpRoleDsc", paraArray[1]);
		paras.put("bpId", paraArray[2]);
		paras.put("bpName", paraArray[3]);
		paras.put("province", paraArray[5]);
		paras.put("city", paraArray[6]);
		paras.put("address", paraArray[7]);
		paras.put("postalcode", paraArray[8]);
		
		actAutoSendLetter(caseId,templateCde,paras,userId);
		this.setTransientVar("type", "saved");
		return success();
	}
	
	//自动信函发送方法
	public boolean actAutoSendLetter(String caseId,String templateCde,Map<String,Object> paras,String userId)
	{
		try {
			CaseSumLetter cl = (CaseSumLetter)HibernateTemplateEx.getInstance().get(CaseSumLetter.class, caseId);
			if(cl!=null){
				String rentalsql = "SELECT RENTAL_AMT FROM REPAYMENT_PLAN where CONTRACT_ID=? AND to_char(DUE_DTE, 'yyyy-mm') = to_char(sysdate,'yyyy-mm')";
				SQL sql = SQL.begin().sql(rentalsql,cl.getContractId()).end();
				List list = JdbcTemplateEx.getInstance().find(sql);
				if(list!=null && list.size()>0){
					Map map = (Map) list.get(0);
					cl.setInstallmentamt(map.get("RENTAL_AMT")+"");
				}
				if(paras!=null){
					cl.setAddress((String)paras.get("address"));
					cl.setPostalcode((String)paras.get("postalcode"));
					if("30D_0003".equals(templateCde)){
						cl.setBorrower((String)paras.get("bpName"));
						String nsql = "SELECT GENDER_STS FROM BP_INDIVIDUAL WHERE BUSINESS_PARTNER_ID=?";
						SQL Snsql = SQL.begin().sql(nsql,paras.get("bpId")).end();
						List slist = JdbcTemplateEx.getInstance().find(Snsql);
						if(slist!=null && slist.size()>0){
							Map map = (Map) slist.get(0);
							cl.setGender(map.get("GENDER_STS")+"");
						}
					}
				}
				exportLetterDoc(templateCde,cl,paras,userId);
				return true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	 public static void exportLetterDoc(String templateId,CaseSumLetter cl,Map<String,Object> paras,String userId) throws Exception{
		FormatTemplate template = ((FormatTemplate)EntityManager.get(FormatTemplate.class, templateId));
		String templateFileName = template.getTemplatePath();
		String templateName = template.getTemplateName();
    	if(templateFileName==null || templateFileName.equalsIgnoreCase(""))
    		throw new Exception("Template File Name has not been set:"+templateId);
		File TempFile = DocTemplateEntry.getTemplateFile(templateFileName);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		SimpleDateFormat sdd = new SimpleDateFormat("yyyy/MM/dd");
		SimpleDateFormat subFileName = new SimpleDateFormat("yyyyMMdd");
		Date current = DateUtils.getBusinessDate("0001");
		if(intefaceProperties==null){
			intefaceProperties = new Properties();
			intefaceProperties = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		}
		String letterPath = intefaceProperties.getProperty("LETTER_PATH");
		
		letterPath = letterPath + "\\" + subFileName.format(current)+"\\"+templateName;
		File pathFile = new File(letterPath);
		if(!pathFile.isDirectory() || !pathFile.exists()) 
			pathFile.mkdirs();
		
		long  random = new Random().nextLong();
		
		String fileName = cl.getContractno()+"_"+ templateId + sdf.format(current) + "_" + StringUtils.replaceNull(templateName) + "_" + random +".docx";
		
		Map<String, Object> param = new HashMap<String, Object>();
		String dateStr = sdd.format(current);
		if(cl.getDueday()!=null && !"".equals(cl.getDueday())){
			String dueDateStr = sdd.format(cl.getDueday());
			param.put("DueDay", dueDateStr);
		}else{
			param.put("DueDay", "");
		}
    	param.put("postalcode", cl.getPostalcode());
		param.put("address", cl.getAddress());
		param.put("borrower", cl.getBorrower());
		if("M".equals(cl.getGender())){
			param.put("gender", "先生");
		}else{
			param.put("gender", "女士");
		}
		param.put("overduePeriod", cl.getOverduePeriod());
		param.put("ContractNumber", cl.getContractno());
		param.put("InstallmentAmt", cl.getInstallmentamt());
		param.put("date",dateStr);
		param.put("OverdueAmt", cl.getOverdueamt());
		param.put("FinancedAmount", cl.getFinancedamt()/10000.0);
		param.put("Co.borrower", cl.getCoborrower());
		param.put("guarantor", cl.getGuatantor());
		
		File destFile = new File(pathFile,fileName);
		CmLetterContent clc = new CmLetterContent();
		if(cl.getPostalcode()!=null && !"".equals(cl.getPostalcode())){
			clc.setPostalCode(cl.getPostalcode());
		}
		clc.setAddress(cl.getAddress());
		clc.setBorrowerName(cl.getBorrower());
		clc.setBorrowerTitle(cl.getGender());
		clc.setCaseId(cl.getCaseId());
		clc.setContractNo(cl.getContractno());
		clc.setCreateDate(current);
		clc.setOdDueDate(cl.getDueday());
		clc.setUserId(userId);
		if(paras!=null){
			clc.setReceiverName((String)paras.get("bpName"));
			clc.setProvince((String)paras.get("province"));
			clc.setCity((String)paras.get("city"));
		}else{
			clc.setReceiverName(cl.getBorrower());
		}
		HibernateTemplateEx.getInstance().save(clc);
		Word2007Utils.replaceTemplatePlaceHolders(TempFile, param, destFile);
	}
}
