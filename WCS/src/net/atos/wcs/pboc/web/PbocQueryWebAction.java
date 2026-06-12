package net.atos.wcs.pboc.web;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.pboc.PbocQueryConditionInfo;
import net.atos.wcs.entity.pboc.PbocReturnInfo;
import net.atos.wcs.webservice.callPBOCWebService.CallPBOCWebService;
import workbench.apps.css.entities.generated.Attachment;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class PbocQueryWebAction extends DaoWebAction implements GacBatchConstants{

	public Object actQuery(){					
		//初始化下拉列表值
		initSelectVal("","");
		return success();
	}
	public Object actView() throws Exception{
		//进行PBOC查询时需NO序号、申请件编号applicationNumber、查询序列号Query_Sequence_Number、
		//查询目标总人数Query_Target_Number、贷款人类型lenderType、姓名Customer_Name、证件类型idCardType、idCardNo证件号码、当前用户账户User_Account
		String applicationNumber=(String) this.getRequest().getParameter("applicationNumber");
		applicationNumber=URLDecoder.decode(applicationNumber,"utf8"); 
		String lenderType=(String) this.getRequest().getParameter("lenderType");
		lenderType=URLDecoder.decode(lenderType,"utf8"); 
		String customerName=(String) this.getRequest().getParameter("customerName");
		customerName=URLDecoder.decode(customerName,"utf8"); 
		String idCardType=(String) this.getRequest().getParameter("idCardType");
		idCardType=URLDecoder.decode(idCardType,"utf8"); 
		String idCardNo=(String) this.getRequest().getParameter("idCardNo");	
		idCardNo=URLDecoder.decode(idCardNo,"utf8"); 
		setTransientVar("customerName", customerName);
		setTransientVar("applicationNumber", applicationNumber);
		setTransientVar("idCardNo", idCardNo);
		initSelectVal(lenderType,idCardType);
	    //获取PBOC查询序列编号，从统计表中查询。		
			SQL sqlStr = SQL.begin().sql("select * from BD_PBOC_QUERY_STAT bps ").end();
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			String seq;
			String totalSeqId="";
			if(listStr==null||listStr.size()==0){
				 seq="0";
			}else{
				Map map=(Map) listStr.get(0);
				 seq=map.get("TOTAL_QUERY")+"";	
				 totalSeqId=map.get("ID")+"";
			}	
			int seqNo=Integer.parseInt(seq)+1;
			seq=seqNo+"";
	    //获取申请合同号序列编号，从统计表中查询。		
		SQL sql = SQL.begin().sql("select * from bd_pboc_seq bps where bps.apllication_nbr= '"+applicationNumber+"'").end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		String querySeqNo;
		String querySeqId = "";
		if(list==null||list.size()==0){
			 querySeqNo="0";
		}else{
			Map map=(Map) list.get(0);
			querySeqId=map.get("id")+"";
			 querySeqNo=map.get("QUERY_SEQUENCE_NUMBER")+"";	
		}		
		int querySeq=Integer.parseInt(querySeqNo)+1;
		querySeqNo=querySeq+"";
		//获取当前用户账户
		String userAccount=getUserId();
		//PbocQueryConditionInfo queryConditionInfo=new PbocQueryConditionInfo(seq,applicationNumber,querySeqNo,"1",lenderType,customerName,idCardType,idCardNo,userAccount);
		PbocQueryConditionInfo queryConditionInfo=new PbocQueryConditionInfo();
		queryConditionInfo.setNo(seq);
		queryConditionInfo.setApplicationNumber(applicationNumber);
		queryConditionInfo.setQuerySeqNumber(querySeqNo);
		queryConditionInfo.setQueryTargetNumber("1");
		queryConditionInfo.setLenderType(lenderType);
		queryConditionInfo.setCustomerName(customerName);
		queryConditionInfo.setIdTypeCode(idCardType);
		queryConditionInfo.setIdTypeNumber(idCardNo);
		queryConditionInfo.setUserAccount(userAccount);
		//封装查询条件请求参数
		
		CallPBOCWebService callWebService=new CallPBOCWebService();
		//权限验证参数
		String inLicense=GacBatchConstants.PBOCWEBSERVICE_LICENSE;
		//String inLicense = "jHV+7qV2tQMJjY3bisCrFngFmbRtCyCpUHrxDTmy45pIiW/A91j5Mg==";
		//调用PBOC查询接口
		PbocReturnInfo returnInfo = new PbocReturnInfo();
		try {
			returnInfo = callWebService.callInterface(inLicense, queryConditionInfo);
		} catch (Exception e) {
			logger.error("PBOC接口异常："+e.getMessage(), e);
		}
		/*测试专用
		PbocReturnInfo returnInfo =new PbocReturnInfo();
		returnInfo.setCreditTotalLimit("200.00");
		returnInfo.setCreditUsedlimit("300.00");
		returnInfo.setResidentialMortgageNum("3");
		returnInfo.setOverdue30dayNum("0");
		returnInfo.setResidentialMortgageOverdue60dayNum("1");
		returnInfo.setReturnMessage("success");
		returnInfo.setLoansMonthlyPayment("221");
		returnInfo.setOpenCreditCardNum("3");
		returnInfo.setOpenTradeNum("1");
		returnInfo.setPbocPath("www.baidu.com");
		returnInfo.setOverdue60dayNum("0");
		returnInfo.setPbocReportPath("www.123.com");
		returnInfo.setPersonalLoanNum("0");
		returnInfo.setPersonalLoanTotalBalance("0");
		returnInfo.setSearchDate("2014-04-21");
		returnInfo.setSearchType("AUTO");
		returnInfo.setReturnCode("00001");*/
		setTransientVar("returnInfo", returnInfo);
		//更新PBOC查询统计次数
		if(listStr==null||listStr.size()==0){
			 String sqlStr1 = "insert into  BD_PBOC_QUERY_STAT (id,total_query) values (SEQUENCE_BD_PBOC_QUERY_STAT.nextval,"+seq+") ";
			 JdbcTemplateEx.getInstance().execute(sqlStr1);
		}else{
			 String sqlStr1 = "update  BD_PBOC_QUERY_STAT set  total_query ='"+seq+"' where id="+totalSeqId;
			 JdbcTemplateEx.getInstance().execute(sqlStr1);
		}	
		//更新单个合同查询统计次数
		if(list==null||list.size()==0){
			String sqlStr2 = "insert into  BD_PBOC_SEQ (id,apllication_nbr,query_sequence_number) values (SEQ_BD_PBOC_SEQ.nextval,'"+applicationNumber+"','1') ";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);
		}else{
				String sqlStr2 = "update  BD_PBOC_SEQ set  query_sequence_number ='"+querySeqNo+"' where id ="+querySeqId;
			 JdbcTemplateEx.getInstance().execute(sqlStr2);	
		}	
		
		
		return success();
	}
	/**
	 * 复写翻页获取页数查询，如果在select中的字段中有?,则会截取
	 */
	protected void makePager_SQL(SQL cond) {
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond).sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao().getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void initSelectVal(String role ,String idType){
		List roleMapList=new ArrayList();		
		//PBOC 贷款人角色录入
			Map roleMap = new HashMap();
			roleMap.put("id", "borrower");
			roleMap.put("value","borrower");
			if("borrower".equals(role)){
				roleMap.put("selected","selected");
			}else{
			roleMap.put("selected","");
			}
			roleMapList.add(roleMap);
			Map roleMap1 = new HashMap();
			roleMap1.put("id", "co-borrowers");
			roleMap1.put("value","co-borrowers");
			if("co-borrowers".equals(role)){
				roleMap1.put("selected","selected");
			}else{
				roleMap1.put("selected","");
			}
			roleMapList.add(roleMap1);
			Map roleMap2 = new HashMap();
			roleMap2.put("id", "guarantor");
			roleMap2.put("value","guarantor");
			if("guarantor".equals(role)){
				roleMap2.put("selected","selected");
			}else{
				roleMap2.put("selected","");
			}
			roleMapList.add(roleMap2);
			Map roleMap3 = new HashMap();
			roleMap3.put("id", "borrower  spouse");
			roleMap3.put("value","borrower  spouse");
			if("borrower  spouse".equals(role)){
				roleMap3.put("selected","selected");
			}else{
				roleMap3.put("selected","");
			}
			roleMapList.add(roleMap3);
			setTransientVar("roleList", roleMapList);		
		//PBOC 证件类型录入
			List idTypeMapList=new ArrayList();
			Map idTypeMap = new HashMap();
			idTypeMap.put("id", "00001");
			idTypeMap.put("value","居民身份证");
			if("00001".equals(idType)){
				idTypeMap.put("selected","selected");
			}else{
				idTypeMap.put("selected","");
			}
			idTypeMapList.add(idTypeMap);
			Map idTypeMap1 = new HashMap();
			idTypeMap1.put("id", "00003");
			idTypeMap1.put("value","护照");
			if("00003".equals(idType)){
				idTypeMap1.put("selected","selected");
			}else{
				idTypeMap1.put("selected","");
			}
			idTypeMapList.add(idTypeMap1);
			Map idTypeMap2 = new HashMap();
			idTypeMap2.put("id", "00004");
			idTypeMap2.put("value","军官证");
			if("00004".equals(idType)){
				idTypeMap2.put("selected","selected");
			}else{
				idTypeMap2.put("selected","");
			}
			idTypeMapList.add(idTypeMap2);
			Map idTypeMap3 = new HashMap();
			idTypeMap3.put("id", "00005");
			idTypeMap3.put("value","港澳居民来往内地通行证");
			if("00005".equals(idType)){
				idTypeMap3.put("selected","selected");
			}else{
				idTypeMap3.put("selected","");
			}
			idTypeMapList.add(idTypeMap3);
			Map idTypeMap4 = new HashMap();
			idTypeMap4.put("id", "00006");
			idTypeMap4.put("value","临时身份证");
			if("00006".equals(idType)){
				idTypeMap4.put("selected","selected");
			}else{
				idTypeMap4.put("selected","");
			}
			idTypeMapList.add(idTypeMap4);
			Map idTypeMap5 = new HashMap();
			idTypeMap5.put("id", "00007");
			idTypeMap5.put("value","台湾同胞来往内地通行证");
			if("00007".equals(idType)){
				idTypeMap5.put("selected","selected");
			}else{
				idTypeMap5.put("selected","");
			}
			idTypeMapList.add(idTypeMap5);
			setTransientVar("idTypeList", idTypeMapList);
	}
	
	//上传pboc文件
	public Object actUploadAttachment() throws UnsupportedEncodingException{
		String applicationNumber=request("applicationNumber").stringValue().trim();
		String pbocPath=request("pbocPath").stringValue();
		String pbocReportPath=request("pbocReportPath").stringValue();
		String realName =pbocReportPath.replace(pbocPath, "");
		String atmtType ="0021";
		
		//查询案件id和合同号
		SQL s=SQL.begin().sql("select ccs.case_id,ccs.contract_no from cm_contract_sum ccs,contract c where ccs.contract_no=c.external_contract_nbr and c.proposal_nbr=?",applicationNumber).end();
		List<Map<String,String>> li=JdbcTemplateEx.getInstance().find(s);
		if(li.size()<=0){
			throw Exceptions.code("申请号不存在");
		}
		
		String caseId =li.get(0).get("CASE_ID");
		String contractNo = li.get(0).get("CONTRACT_NO");
		String curUserId = this.getUserId();
		String curPositionId = this.getPositionId();
		String path = pbocPath;
		//String fileNameBody = AttachmentHandler.getInstance().getAttachmentName(caseId, atmtType, curPositionId);
		//String fileName=fileNameBody+"_"+System.currentTimeMillis()+"_"+realName;
		String fileName=realName;
		
		//创建附件保存信息
		Attachment atmt = new Attachment();
		atmt.setAtmtType(atmtType);
		atmt.setUploadTime(DateUtils.getSysCalendar().getTime());
		atmt.setUploadPosition(curPositionId);
		atmt.setUploadUserId(curUserId);
		atmt.setRealName(realName);
		atmt.setFileLocation(path);
		atmt.setFileName(fileName);
		atmt.setCaseId(caseId);
		atmt.setContractNo(contractNo);
		HibernateTemplateEx.getInstance().save(atmt);
		return actQuery();
	}
}
