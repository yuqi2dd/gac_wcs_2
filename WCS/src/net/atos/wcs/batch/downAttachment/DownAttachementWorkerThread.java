package net.atos.wcs.batch.downAttachment;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import com.sunyard.insurance.encode.client.EncodeAccessParam;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.attache.ImageAttachment;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.SimpleHttpConnectionManager;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.css.entities.generated.Attachment;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.constants.WfConstants;
import workbench.utils.DateUtils;
import workbench.utils.HttpUtils;
import workbench.utils.StringUtils;

@SuppressWarnings({"rawtypes","unchecked"})
public class DownAttachementWorkerThread extends Thread implements CCaseConstants, WfConstants {

	static Logger logger = Logger.getLogger(DownAttachementWorkerThread.class);

	private DownCaseQueue queue = null;
	private DownAttachmentJob job;
	
	private volatile Throwable ex = null;
	private volatile boolean terminateFlag = false;

	//激活日期在此之前（含当天）的合同，不下载“申请材料”，配置格式：“yyyy-MM-dd”
	private String ignoreDate = "2020-06-06";

	public DownAttachementWorkerThread(String name, DownCaseQueue queue) {
		super(name);
		this.queue = queue;

		SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
		try {
			sdf.parse(GacBatchConstants.APPLY_ATTCH_IGNORE_DATE);
			ignoreDate = GacBatchConstants.APPLY_ATTCH_IGNORE_DATE;
		} catch (ParseException e) {
			logger.error("影像下载中【申请材料】过滤日期配置格式错误，配置值=" + GacBatchConstants.APPLY_ATTCH_IGNORE_DATE);
			e.printStackTrace();
		}
	} 

	public void run() {

		try {
			HibernateTemplateEx.getInstance().executeWithSession(
					new HibernateCallback() {
						public Object doInHibernate(Session session) throws HibernateException, SQLException {
							List idList;
							while (true) {
								if (terminateFlag) {
									logger.info(getName() + " is terminated!");
									break;
								}
								try {
									idList = (List) queue.getIdList();
								} catch (NoSuchElementException e) {
									// the queue is empty, break current thread
									break;
								}
								downloadAttachement(idList);
								idList.clear();
							}
							return null;
						}

					});
		} catch (Throwable e) {
			ex = e;
			logger.fatal("reassign faild!", e);
		}
	}

	private void downloadAttachement(List idList)  {

		Map<String,ImageAttachment> imageAttacheMap = new HashMap();
		Map<String, Attachment> attacheMap= new HashMap();
		Map<String,Set> lendModelMap = new HashMap();
		Map contractTypeMap = new HashMap();
		logger.info("wusj--downloadAttachement--idList=" + idList);
		try{
			init(idList,imageAttacheMap,attacheMap,lendModelMap,contractTypeMap);
			batchSave( imageAttacheMap,attacheMap,lendModelMap,contractTypeMap);
		}catch(Exception e){
			logger.error("异常："+e.getMessage(), e);
			this.setEx(e);
		}finally{
			imageAttacheMap.clear();
			attacheMap.clear();
			lendModelMap.clear();
			contractTypeMap.clear();
			HttpUtils.getInstance().IdleConnection();
		}
		
	}
	private void batchSave(Map<String, ImageAttachment> imageAttacheMap,Map<String, Attachment> attacheMap,Map<String,Set> lendModelMap,Map<String,Set> contractTypeMap) {
		for (String contractNo : imageAttacheMap.keySet()) {
			ImageAttachment ia = imageAttacheMap.get(contractNo);
			try{
				String proposalNbr = ia.getProposalNbr();
				boolean b= true;
				
				if("P".equals(ia.getStatus())){//新增的下载3种类型文件 申请资料 贷款信息变更资料 放款材料
					
					if(!lendModelMap.containsKey(proposalNbr)){
						logger.info("合同"+contractNo+"不存在附件类型。");
						continue;
					}else{
						Set s = lendModelMap.get(proposalNbr);
						Set ct = contractTypeMap.get(contractNo);
						if(ct!=null){
							logger.info("合同"+contractNo+"存在已上传附件类型："+ct);
						}
						for (Object object2 : s) {
							if(!this.job.notDealType.contains(object2)){
								String uurl =  getImageAttacheUrlNew(ia.getProposalNbr(),object2.toString());
								if(!StringUtils.isNullOrEmpty(uurl)){
									logger.info("【"+getName() +"】合同"+contractNo+"的"+object2+"类型下载地址为："+uurl);
									
									if(object2.equals(GacBatchConstants.IMAGE_ATTACHE_APPLY_CODE)){//申请材料
										if(ct==null||!ct.contains("0030")){
											SqlBuilder dateSql = SQL.begin().sql("SELECT TO_CHAR(t.contract_start_dte,'yyyy-MM-dd') startDate FROM CM_CASE_SUM m ");
											dateSql.sql(" LEFT JOIN contract t ON m.CONTRACT_ID = t.CONTRACT_ID");
											dateSql.sql(" WHERE m.CASE_ID = ? ", ia.getCaseId());
											Map resultMap = JdbcTemplateEx.getInstance().findFirst(dateSql.end());
											String startDate = resultMap.get("startDate").toString();
											if(org.apache.commons.lang.StringUtils.isBlank(startDate) || startDate.compareTo(ignoreDate) > 0){
												ia.setApplyAddress(uurl);
												if(!download("0030",object2.toString(),ia.getCaseId(),ia.getContractNo(),ia.getProposalNbr(),ia.getApplyAddress())){
													b=false;
													logger.info("【"+getName() +"】合同"+contractNo+"的"+object2+"类型失败。");
												}
											}
										}
									}else if(object2.equals(GacBatchConstants.IMAGE_ATTACHE_UPDATE_CODE)){//更新材料
										if(ct==null||!ct.contains("0032")){
											ia.setUpdateAddress(uurl);
											if(!download("0032",object2.toString(),ia.getCaseId(),ia.getContractNo(),ia.getProposalNbr(),ia.getUpdateAddress())){
												b=false;
												logger.info("【"+getName() +"】合同"+contractNo+"的"+object2+"类型失败。");
											}
										}
									}else if(object2.equals(GacBatchConstants.IMAGE_ATTACHE_REGISTER_CODE)){//车辆登记证
										if(ct==null||!ct.contains("0033")){
											ia.setRegisterAddress(uurl);
											if(!download("0033",object2.toString(),ia.getCaseId(),ia.getContractNo(),ia.getProposalNbr(),ia.getRegisterAddress())){
												b=false;
												logger.info("【"+getName() +"】合同"+contractNo+"的"+object2+"类型失败。");
											}
										}
									}else{//放款材料
										if(ct==null||!ct.contains("0031")){
											ia.setLoanAddress(uurl);
											if(!download("0031",object2.toString(),ia.getCaseId(),ia.getContractNo(),ia.getProposalNbr(),ia.getLoanAddress())){
												b=false;
												logger.info("【"+getName() +"】合同"+contractNo+"的"+object2+"类型失败。");
											}
										}
									}
								}else{
									b=false;
									logger.info("【"+getName() +"】合同"+contractNo+"的"+object2+"类型下载地址为空。");
								}
							}else{
								logger.info("【"+getName() +"】合同"+contractNo+"的"+object2+"类型配置不下载。");
							}
						}
						if(b){
							ia.setStatus("U");
						}
					}
				}else{//如果存在更新贷款信息变更资料
					if(!lendModelMap.containsKey(proposalNbr)){
						logger.info("【"+getName() +"】合同"+contractNo+"不存在附件类型。");
						continue;
					}else{
						Set s = lendModelMap.get(proposalNbr);
						if(s.contains(GacBatchConstants.IMAGE_ATTACHE_UPDATE_CODE)){
							String uurl =  getImageAttacheUrlNew(ia.getProposalNbr(),GacBatchConstants.IMAGE_ATTACHE_UPDATE_CODE);
							if(!StringUtils.isNullOrEmpty(uurl)){
								ia.setUpdateAddress(uurl);
								boolean r =download("0032",GacBatchConstants.IMAGE_ATTACHE_UPDATE_CODE,ia.getCaseId(),ia.getContractNo(),ia.getProposalNbr(),ia.getUpdateAddress());
								if(!r){
									b=false;
									logger.info("【"+getName() +"】合同"+contractNo+"的下载地址为空。");
								}
								if(r && attacheMap.containsKey(contractNo)){
									Attachment a  =attacheMap.get(contractNo);
									File aFile = new File(a.getFileLocation(), a.getFileName());
									org.apache.commons.io.FileUtils.deleteQuietly(aFile);
									HibernateTemplateEx.getInstance().delete(a);
								}
							}
						}
					}
				}
				if(b){
					ia.setDownloadStatus("Y");
				}else{
					logger.info("【"+getName() +"】合同"+contractNo+"有下载异常的附件。");
				}
			}catch(Exception e){
				ia.setDownloadStatus("E");
				logger.error("【"+getName() +"】下载异常："+e.getMessage(), e);
			}finally{
				HibernateTemplateEx.getInstance().update(ia);
			}
		}
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
	}

	private boolean download(String atmtType,String imgType,String caseId,String contractNo,String appNbr, String fileAddress) throws Exception {
		String filename = contractNo+"_"+DateUtils.getSysTime(null)+(int)(Math.random()*100)+".zip";
		String path = AttachmentHandler.getInstance().getAttachmentPath("case");
		File file = HttpUtils.getInstance().downFile(fileAddress, path,filename);
		
		if(file!=null){
			Attachment atmt = new Attachment();
			atmt.setAtmtType(atmtType);
			atmt.setUploadTime(DateUtils.getSysCalendar().getTime());
			atmt.setUploadPosition("GAC01A0000");
			atmt.setUploadUserId("system");
			atmt.setRealName(appNbr+" "+this.job.attacheTypeMap.get(imgType)+".zip");
			atmt.setFileLocation(path);
			atmt.setFileName(filename);
			atmt.setCaseId(caseId);
			atmt.setContractNo(contractNo);
			HibernateTemplateEx.getInstance().save(atmt);
		}
		return true;
	}
	

	private String getXmlString(String proposalNbr,String appCode){
		StringBuilder sb = new StringBuilder("<?xml version='1.0' encoding='UTF-8'?>");
		sb.append("<root>");
		sb.append("<BASE_DATA>");
		sb.append("<USER_CODE>").append(GacBatchConstants.IMAGE_ATTACH_USER_CODE).append("</USER_CODE>");
		sb.append("<USER_NAME>").append(GacBatchConstants.IMAGE_ATTACH_USER_NAME).append("</USER_NAME>");
		sb.append("<ORG_CODE>").append(GacBatchConstants.IMAGE_ATTACH_ORG_CODE).append("</ORG_CODE>");
		sb.append("<COM_CODE>0005</COM_CODE>");
		sb.append("<ORG_NAME>").append(GacBatchConstants.IMAGE_ATTACH_ORG_NAME).append("</ORG_NAME>");
		sb.append("<ROLE_CODE>").append(GacBatchConstants.IMAGE_ATTACH_ROLE_CODE).append("</ROLE_CODE>");
		sb.append("</BASE_DATA>");
		sb.append("<META_DATA>");
		sb.append("<BATCH>");
		sb.append("<APP_CODE>").append(appCode).append("</APP_CODE>");
		sb.append("<APP_NAME>").append(this.job.attacheTypeMap.get(appCode)).append("</APP_NAME>");
		sb.append("<BUSI_NUM>").append(proposalNbr).append("</BUSI_NUM>");
		sb.append("</BATCH>");
		//增加下载类型代码 by wusj 2020-11-10
		String[] imageTypes = null;
		try{
			//从配置文件读取需要收集的表
			if(GacBatchConstants.IMAGE_ATTACHE_APPLY_CODE.equals(appCode)){
				imageTypes = GacBatchConstants.IMAGE_TYPES_10I.split(",");
			}else if(GacBatchConstants.IMAGE_ATTACHE_UPDATE_CODE.equals(appCode)){
				imageTypes = GacBatchConstants.IMAGE_TYPES_200.split(",");
			}else if(GacBatchConstants.IMAGE_ATTACHE_INVOICE_CODE.equals(appCode)){
				imageTypes = GacBatchConstants.IMAGE_TYPES_30I010.split(",");
			}else if(GacBatchConstants.IMAGE_ATTACHE_CERTIFICATE_CODE.equals(appCode)){
				imageTypes = GacBatchConstants.IMAGE_TYPES_30I020.split(",");
			}else if(GacBatchConstants.IMAGE_ATTACHE_TAX_CODE.equals(appCode)){
				imageTypes = GacBatchConstants.IMAGE_TYPES_30I030.split(",");
			}else if(GacBatchConstants.IMAGE_ATTACHE_REGISTRATION_CODE.equals(appCode)){
				imageTypes = GacBatchConstants.IMAGE_TYPES_30I040.split(",");
			}else if(GacBatchConstants.IMAGE_ATTACHE_REGISTER_CODE.equals(appCode)){
				imageTypes = GacBatchConstants.IMAGE_TYPES_40010.split(",");
			}
		}catch (Exception e){
			e.printStackTrace();
		}
		if(imageTypes!=null && imageTypes.length>0 && org.apache.commons.lang.StringUtils.isNotBlank(imageTypes[0])){
			sb.append("<IMAGE_TYPES>");
			for(int i=0; i<imageTypes.length; i++){
				sb.append("<IMAGE_TYPE>").append(imageTypes[i]).append("</IMAGE_TYPE>");
			}
			sb.append("</IMAGE_TYPES>");
		}
		sb.append("</META_DATA>");
		sb.append("</root>");
		return sb.toString();
	}

	private HashMap<String, Object> xmlToMap(String xml) {
		HashMap<String, Object> map = new HashMap<String, Object>();
		Document doc = null;
		if(!StringUtils.isNullOrEmpty(xml)){
			try {
				doc = DocumentHelper.parseText(xml); // 将字符串转为XML
				Element rootElt = doc.getRootElement(); // 获取根节点
				for (Iterator i = rootElt.elementIterator(); i.hasNext();) {
					Element e = (Element) i.next();
					map.put(e.getName(), e.getText());
				}
			} catch (DocumentException e) {
				logger.error("",e);
			} catch (Exception e) { 
				logger.error("",e);
			}
		}
		return map;
	}
	private String getImageAttacheUrl(String proposalNbr,
			String imageAttacheUpdateCode) throws Exception {
		String xmlString =getXmlString(proposalNbr,imageAttacheUpdateCode);
		
		List<NameValuePair> params = new ArrayList();
		params.add(new BasicNameValuePair("format",GacBatchConstants.IMAGE_ATTACH_FORMAT));
		params.add(new BasicNameValuePair("code",GacBatchConstants.IMAGE_ATTACH_CODE));
		params.add(new BasicNameValuePair("xml", xmlString));
		try {
			//logger.info("请求报文:"+xmlString);
			String xml =HttpUtils.getInstance().postString(GacBatchConstants.IMAGE_ATTACH_DOWN_URL, params);
			//logger.error("返回报文，xml为："+(xml==null?"空":xml));
			Map m= xmlToMap(xml);
			if(m.containsKey("RESPONSE_CODE")){
				if("200".equals(m.get("RESPONSE_CODE"))){
					String url = m.get("IMAGE_ZIP_URL")==null?null: m.get("IMAGE_ZIP_URL").toString();
					return url;
				}else{
					//String msg =m.get("RESPONSE_MSG")==null?"": m.get("RESPONSE_MSG").toString();
					logger.info("getImageAttacheUrl请求报文:"+xmlString);
					logger.error("请求失败，xml为："+(xml==null?"空":xml));
				}
			}else{
				logger.info("getImageAttacheUrl请求报文:"+xmlString);
				logger.error("请求失败,返回CODE为空，xml为："+(xml==null?"空":xml));
			}
		} catch (Exception e) {
			logger.error("getImageAttacheUrl-请求失败", e);
			throw e;
		}
		return null;
	}

	private String getImageAttacheUrlNew(String proposalNbr, String imageAttacheUpdateCode) throws Exception{
		String xmlString =getXmlString(proposalNbr,imageAttacheUpdateCode);
		PostMethod postMethod = null;
		HttpClient httpClient = null;
		try{
//			logger.info("wusj--getImageAttacheUrlNew-format="+GacBatchConstants.IMAGE_ATTACH_FORMAT);
//			logger.info("wusj--getImageAttacheUrlNew-code="+GacBatchConstants.IMAGE_ATTACH_CODE);
//			logger.info("wusj--getImageAttacheUrlNew-xml="+xmlString);
//			logger.info("wusj--getImageAttacheUrlNew-secretKey="+GacBatchConstants.DOWN_ATTACH_SECRET_KEY);
			String param = EncodeAccessParam.getEncodeParam("format="+ GacBatchConstants.IMAGE_ATTACH_FORMAT +"&code="+ GacBatchConstants.IMAGE_ATTACH_CODE +"&xml="+xmlString,100, GacBatchConstants.DOWN_ATTACH_SECRET_KEY);
			postMethod = new PostMethod(GacBatchConstants.IMAGE_ATTACH_DOWN_URL);
			// 设置格式
			// 请求参数
			postMethod.setParameter("data", param);
			postMethod.setRequestHeader("Referer","WCS");
			httpClient = new HttpClient();
			// 执行postMethod
			int statusCode = httpClient.executeMethod(postMethod);
			if(statusCode== HttpStatus.SC_OK){
				byte[] bodydata = postMethod.getResponseBody();
				//取得返回值
				String xml = new String(bodydata, "UTF-8");
//				logger.info("wusj--getImageAttacheUrlNew-返回报文，xml为："+(xml==null?"空":xml));
				Map m= xmlToMap(xml);
				if(m.containsKey("RESPONSE_CODE")){
					if("200".equals(m.get("RESPONSE_CODE"))){
						String url = m.get("IMAGE_ZIP_URL")==null?null: m.get("IMAGE_ZIP_URL").toString();
						return url;
					}else{
						logger.info("getImageAttacheUrlNew请求报文:"+xmlString);
						logger.info("请求失败，xml为："+(xml==null?"空":xml));
					}
				}else{
					logger.info("getImageAttacheUrlNew请求报文:"+xmlString);
					logger.info("请求失败,返回CODE为空，xml为："+(xml==null?"空":xml));
				}
			}else{
				logger.info("wusj--getImageAttacheUrlNew-请求报文:"+xmlString);
				throw new Exception();
			}
		}catch (HttpException e) {
			//协议发生异常，URL不合法请检查URL！
			throw e;
		} catch (IOException e) {
			//请检查网络是否通畅，检查网线是否插好！
			throw e;
		} catch(Exception e){
			throw e;
		}finally {
			if (postMethod != null) {
				try {
					postMethod.releaseConnection();
				} catch (Exception e) {

				}
			}
		}
		return null;
	}

	private void init(List idList, Map<String, ImageAttachment> imageAttacheMap,Map<String, Attachment> attacheMap ,Map<String, Set> lendModelMap,Map<String,Set>contractTypeMap) throws Exception {
		SQL iaSql = SQL.begin().sql("from ImageAttachment i where i.id ").in(idList).end();
		List appCodeList = new ArrayList();
		List l = HibernateTemplateEx.getInstance().findByHQL(iaSql);
		for (Object object : l) {
			ImageAttachment a = (ImageAttachment) object;
			if(a.getProposalNbr()!=null){
				imageAttacheMap.put(a.getContractNo(), a);
				appCodeList.add(a.getProposalNbr());
				JSONArray arr = getBatchInfoData(appCodeList);
				if(arr!=null){
					for(int i = 0;i<arr.size();i++){
						JSONObject json = arr.getJSONObject(i);
						String appCode =json.getString("appCode");
						String busiNo = json.getString("busiNo");
						/**
						 * 剔除申请材料不需要下载
						 */
						Set m =lendModelMap.get(busiNo);
						if(m== null){
							m= new HashSet();
						}
						m.add(appCode);
						lendModelMap.put(busiNo, m);
					}
					arr.clear();
				}
			}
			appCodeList.clear();
		}
		l.clear();
		//贷款信息变更资料需要更新
		SQL aSql = SQL.begin().sql("select a from Attachment a,ImageAttachment i where a.caseId= i.caseId and a.uploadUserId ='system' and a.atmtType in ('0030','0031','0032','0033') and i.id ").in(idList).end();
		l = HibernateTemplateEx.getInstance().findByHQL(aSql);
		for (Object object : l) {
			Attachment a = (Attachment) object;
			//变更材料
			if("0032".equals(a.getAtmtType())){
				attacheMap.put(a.getContractNo(), a);
			}
			if(a.getContractNo()!=null){
				Set ct =contractTypeMap.get(a.getContractNo());
				if(ct==null){
					ct = new HashSet();
				}
				ct.add(a.getAtmtType());
				contractTypeMap.put(a.getContractNo(), ct);
			}
		}
		l.clear();
		
//		SQL lendSql = SQL.begin().sql("select c.contract_no CONTRACTNO,info.app_code CODE from b_batchs_info info ,PM_IMAGE_ATTACHEMENT c where info.busi_no = SUBSTR(c.proposal_nbr,0,10)  and c.id ").in(idList).end();
//		l = JdbcTemplateEx.getInstance().find(lendSql);
		/*JSONArray arr = getBatchInfoData(appCodeList);
		if(arr!=null){
		for(int i = 0;i<arr.size();i++){
			JSONObject json = arr.getJSONObject(i);
			String appCode =json.getString("appCode");
			String busiNo = json.getString("busiNo");
			*//**
			 * 剔除申请材料不需要下载
			 *//*
			Set m =lendModelMap.get(busiNo);
			if(m== null){
				m= new HashSet();
			}
			m.add(appCode);
			lendModelMap.put(busiNo, m);
			 
		}
		arr.clear();
		}*/
		
	}

	/**
	 * 根据申请号获取各个合同的影像系统的资料类型
	 * @param appCodeList
	 * @return
	 * @throws Exception 
	 */
	private JSONArray getBatchInfoData(List appCodeList) throws Exception {
		List params= new ArrayList();
		for (Object object : appCodeList) {
			params.add(new BasicNameValuePair("busiNo",object.toString()));
		}
		String results =HttpUtils.getInstance().postJSONString(GacBatchConstants.IMAGE_BATCH_INFO_URL, params);
//		logger.info("wusj--getBatchInfoData--IMAGE_BATCH_INFO_URL=" + GacBatchConstants.IMAGE_BATCH_INFO_URL);
//		logger.info("wusj--getBatchInfoData--params=" + params);
//		logger.info("wusj--getBatchInfoData--results=" + results);
		if(!StringUtils.isNullOrEmpty(results))
			return JSONArray.fromObject(results);
		return null;
	}

	public Throwable getEx() {
		return ex;
	}

	public void setEx(Throwable ex) {
		this.ex = ex;
	}

	public boolean isTerminateFlag() {
		return terminateFlag;
	}

	public void setTerminateFlag(boolean terminateFlag) {
		this.terminateFlag = terminateFlag;
	}
 
	public DownAttachmentJob getJob() {
		return job;
	}

	public void setJob(DownAttachmentJob job) {
		this.job = job;
	}

}
