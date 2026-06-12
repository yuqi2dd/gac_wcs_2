package net.atos.wcs.docexport.lawsuit.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.SystemUtils;





import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.docexport.IDocumentGenerator;
import net.atos.wcs.docexport.RentalMapGenerator;
import net.atos.wcs.docexport.WFRentalMapGenerator;
import net.atos.wcs.docexport.lawsuit.service.LawsuitExportHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.lingala.zip4j.core.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.util.Zip4jConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;

public class LawsuitExportWebAction extends DaoWebAction {
	public Object actDocList(){
		String caseId = request("caseId").stringValue();
		CaseSumNew caseSumNew = (CaseSumNew)EntityManager.get(CaseSumNew.class, caseId);
		String MortageFlag=caseSumNew.getMortageFlag();//获取免抵押标识
		String jlFlag = caseSumNew.getJlFlag();//联合贷标识
		Map<String, String> docTypeMap = null;
		//判断是否为无抵押案件
		if("Y".equals(MortageFlag)){
			docTypeMap = LawsuitExportHandler.getDocTypeFreeMortage(jlFlag);
		}else{
			docTypeMap = LawsuitExportHandler.getDocType(jlFlag);
		}

		this.setTransientVar("docTypeList", docTypeMap);
		return success();
	}
	
	public Object actExportDoc() throws Exception {
		String caseId = request("caseId").stringValue();
		String docType = request("type").stringValue();
		//获取当前核销状态，如果已核销则诉讼文书内容则取之前在核销前已经记录的金额等数据
		SQL sql=SQL.begin().sql("select b.write_off_flag from bd_writeoffs b where b.case_id=?",caseId).end();
		Map map=JdbcTemplateEx.getInstance().findFirst(sql);
		String writeoffFlag="";
		if(map!=null)
		 writeoffFlag=(String) map.get("write_off_flag");
		IDocumentGenerator generator =null;
		if(docType!=null && (docType.equals("UPD_0002")||docType.equals("PPB_0001"))){
			if(!writeoffFlag.equals("Y")){
				generator = new RentalMapGenerator();
			}
			if(writeoffFlag.equals("Y")){
				generator = new WFRentalMapGenerator();
			}
		}
		else{
			generator = LawsuitExportHandler.getDocGenerator();
		}
		File templateFile = generator.getTemplateFile(docType);
		
		String path = WorkbenchConfig.getWorkbenchPath(LawsuitExportHandler.DOC_FILE_PATH);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String fileName = "_"+sdf.format(Calendar.getInstance().getTime())+".docx";
		
		File destFile = generator.getDestFile(path, fileName);
		Map<String,Object> params = new HashMap<String, Object>();
		params.put("caseId", caseId);
		params.put("docType", docType);
		Map<String, Object> contentMap = generator.generateContents(params);
		generator.generateDocx(templateFile, contentMap, destFile);
		
		exportDoc(this, destFile);
		return success();
	}
	
	
	public Object actViewDoc(){
		String caseId = request("caseId").stringValue();
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		String contractNo =caseSum.getContractNo();
		String contractId =caseSum.getContractId().toString();
		Integer currRentalId=caseSum.getCurrRentalId();
		if(currRentalId==null){
			currRentalId=999;
		}
		
		Date Crdate = new java.util.Date(); //让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
		Crdate =DateUtils.getBusinessDate("0001"); /* getBusinessDate("0001");*/
		SQL sqlCus = SQL.begin().sql("select * from customer_view cv where cv.CONTRACT_ID = '"+contractId+ "'").end();
		List cuList = JdbcTemplateEx.getInstance().find(sqlCus);
		Map map=(Map) cuList.get(0);
		
		ContentMapGenerator generator=new ContentMapGenerator(caseId);
		BigDecimal receInt=generator.getReceInt();
		BigDecimal totalPriInt=generator.getTotalInt().add(caseSum.getResiduePrincipalAmt());
		BigDecimal cvCharge=generator.getPenaltyCharge();
		BigDecimal etFee=generator.getETCharge();
		BigDecimal totalCharge=generator.getTotalCharge();
		BigDecimal totalAmt=generator.getTotal();
		
		this.setTransientVar("receInt", receInt);
		this.setTransientVar("totalPriInt", totalPriInt);
		this.setTransientVar("cvCharge", cvCharge);//催收工本费和车辆违约金总计
		this.setTransientVar("etFee", etFee);  //提前结清手续费总计
		this.setTransientVar("totalCharge", totalCharge); 
		this.setTransientVar("totalAmt", totalAmt);
		this.setTransientVar("odPriInt", caseSum.getOdPricipalAmt().add(caseSum.getOdInterestAmt()));
		
		//实际还款天数加1
	
		List repaymentplan = this.getRepaymentPlan(caseId);
		Double totalInterest = 0.00;  
		Double totalPrincipal = 0.00; 
		if (repaymentplan==null || repaymentplan.size()==0){
			totalInterest=0.00;
	    }
	    else{
	    	for(int i=0;i<repaymentplan.size();i++){
	    		Map map0 =(Map) repaymentplan.get(i);
	    		if( ((java.math.BigDecimal)map0.get("rental_id")).intValue()<currRentalId){    			
	    			totalInterest= totalInterest+  ((java.math.BigDecimal)map0.get("INTEREST_AMT")).doubleValue();
	    			totalPrincipal= totalPrincipal+  ((java.math.BigDecimal)map0.get("PRINCIPAL_AMT")).doubleValue();
	    			
	    		}
	    }
	    }
		
		//本期还款计划
		SQL sqlcurr = SQL.begin().sql("select * from RENTAL_AMORTIZATION_SCHEDULE t where t.contract_id=?",contractId)
				                 .sql( "and t.rental_id=?",currRentalId)
				                 .end();
		
		Map Mapcurr =JdbcTemplateEx.getInstance().findFirst(sqlcurr);
		

		//查询所有cms产生的费用
		SQL sqlfee = SQL.begin().sql("SELECT ccr.charge_cde, ccr.due_dte,ccr.charge_amt,ccr.settle_amt, ")
				.sql("(NVL(CCR.TOTAL_CHARGE_AMT,0)-NVL(CCR.SETTLE_AMT,0)-NVL(CCR.CHARGE_WAIVE_AMT,0)-NVL(CCR.ADJUSTED_AMT,0)-NVL(CCR.TAX_SETTLE_AMT,0)) as finalFee")
                .sql(" FROM ctr_charge_receivable ccr")
                .sql(" WHERE ccr.Contract_Id=?",contractId)
                .sql(" and ccr.charge_cde in(121,63)")
                .sql(" order by ccr.CHARGE_SEQ")
                .end();
		
		List feeList = JdbcTemplateEx.getInstance().find(sqlfee);
		this.setTransientVar("feeList",feeList);
	    
	    //rental overdue 表
	    SQL sqloverdue = SQL.begin().sql("select * from RENTAL_overdue t where t.contract_id=?",contractId)
	    		.sql(" and t.net_overdue_amt!=0")
	    		.sql(" order by t.rental_id")
                .end();
        List odList =JdbcTemplateEx.getInstance().find(sqloverdue);
	    this.setTransientVar("odList",odList); 
	
		this.setTransientVar("proposalNbr",map.get("PROPOSAL_NBR"));
		this.setTransientVar("businessPartnerNme",map.get("business_partner_nme"));
		this.setTransientVar("nidNbr",map.get("nid_nbr"));
		this.setTransientVar("repaymentplan",repaymentplan);
		this.setTransientVar("currRentalId",currRentalId);
		this.setTransientVar("Mapcurr",Mapcurr);
		this.setTransientVar("receInt",receInt);
		
		SQL sqlSum1=SQL.begin().sql("select sum(ras.principal_amt) as pri_sum, sum(ras.interest_amt) as int_sum ")
				.sql("from rental_amortization_schedule ras ")
				.sql("where ras.contract_id=?",contractId)
				.end();
		
		SQL sqlSum2=SQL.begin().sql("select sum(rp.rental_amt) as rental_sum ")
				.sql("from repayment_plan rp where rp.contract_id=?",contractId)
				.end();
		Map repaymentSum1 = JdbcTemplateEx.getInstance().findFirst(sqlSum1);
		Map repaymentSum2 = JdbcTemplateEx.getInstance().findFirst(sqlSum2);
		
		if(repaymentSum1!=null){
			this.setTransientVar("pri_sum", repaymentSum1.get("pri_sum"));
			this.setTransientVar("int_sum", repaymentSum1.get("int_sum"));
		}
		if(repaymentSum2!=null){
			this.setTransientVar("rental_sum", repaymentSum2.get("rental_sum"));
		}
		this.setTransientVar("Crdate",Crdate);
		this.setTransientVar("caseSum",caseSum);
		this.setTransientVar("caseId",caseId);
		

		return success();
	}
	


	
	public static synchronized void exportDoc(LawsuitExportWebAction webAction, File destFile) throws Exception{
		
		try{
			downloadToPC(webAction,destFile);
		}catch(Exception e){
			logger.error(e);
			throw e;
		}finally{
			if(destFile != null && destFile.exists()){
				try{
					destFile.delete();
				}catch(Exception ex){
					logger.error(ex);
				}
			}
		}
	}
	
	public static void downloadToPC(LawsuitExportWebAction webAction,File caseFile) throws Exception{
		webAction.setContentType("text/plain;charset=GBK");
		webAction.setHeader("Content-disposition", "attachment;filename=" + new String(caseFile.getName().getBytes("gb2312"), "ISO8859-1" ));	
		FileInputStream in = null;
		OutputStream out=null;
		try {
			in = new FileInputStream(caseFile);
			byte[]  b=new byte[1024];
			int cnt =0;
			out=webAction.getResponse().getOutputStream();
			while(true){
				cnt = in.read(b);
				if(cnt == -1) break;
				out.write(b,0,cnt);
			}
		} finally {
			if(in != null) in.close();
			if(out!=null)
				out.close();
		}
	}
	
	/*
	 * 本方法用于获取还款计划表，
	 */
	private List getRepaymentPlan(String caseId){
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class,caseId);
		
		SQL sql=SQL.begin()
				.sql("SELECT rp.rental_id,rp.due_dte,ras.principal_amt,ras.interest_amt,ras.monthly_interest_amt,")
				.sql("ras.compound_interest_amt,rp.rental_amt,rp.settle_amt,ras.principal_outstanding_amt, ")
				.sql("(SELECT max(ro.execution_dte) FROM rental_trans ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as payDate,")
				.sql("(SELECT sum(ro.overdue_dd) FROM rental_overdue ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as overdue_dd ")
				.sql("FROM repayment_plan rp ")
				.sql("left join rental_amortization_schedule ras on (rp.contract_id=ras.contract_id and rp.rental_id=ras.rental_id) ")
				.sql("WHERE rp.contract_id=?",caseSum.getContractId())
				.sql(" order by rp.rental_id")
				.end();
		
		List<Map<String, Object>> planList=JdbcTemplateEx.getInstance().find(sql);
		return planList;
	}
	
	
	//批量导出zip
		public Object actExportDocBatch() throws Exception {
			String caseId = request("caseId").stringValue();
			String docTypes = request("type").stringValue();
			
			CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			//获取当前核销状态，如果已核销则诉讼文书内容则取之前在核销前已经记录的金额等数据
			SQL sql=SQL.begin().sql("select b.write_off_flag from bd_writeoffs b where b.case_id=?",caseId).end();
			Map map=JdbcTemplateEx.getInstance().findFirst(sql);
			String writeoffFlag="";
			if(map!=null)
			 writeoffFlag=(String) map.get("write_off_flag");
			
			List<String> typeList=null;
			
			if(docTypes!=null){
				typeList=Arrays.asList(docTypes.split(";"));
			}
			
			String path = WorkbenchConfig.getWorkbenchPath(LawsuitExportHandler.DOC_FILE_PATH);
			
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
			SimpleDateFormat sdf2 = new SimpleDateFormat("yyyyMMdd");
			
			//新建一个临时目录,用来存放批量文件
			path = path+SystemUtils.FILE_SEPARATOR+caseId+sdf.format(Calendar.getInstance().getTime());
			File pathFile= new File(path);
			if (!pathFile.isDirectory() || !pathFile.exists())
				pathFile.mkdirs();
		
			ZipFile zipFile = new ZipFile("诉讼文书_"+caseSum.getContractNo()+"_"+sdf2.format(Calendar.getInstance().getTime())+".zip"); 
			ArrayList filesToAdd = new ArrayList(); 
			
			//判断是否是免抵押
			Map<String, String> m=("Y".equals(caseSum.getMortageFlag())?LawsuitExportHandler.getDocTypeFreeMortage(caseSum.getJlFlag()):LawsuitExportHandler.getDocType(caseSum.getJlFlag()));
			
			for(String docType :typeList){
				IDocumentGenerator generator =null;
				if(docType!=null && ( docType.equals("UPD_0002")||docType.equals("PPB_0001"))){
					if(!writeoffFlag.equals("Y")){
						generator = new RentalMapGenerator();
					}
					if(writeoffFlag.equals("Y")){
						generator = new WFRentalMapGenerator();
					}
				}
				else{
					generator = LawsuitExportHandler.getDocGenerator();
				}
				File templateFile = generator.getTemplateFile(docType);
				String fileName =m.get(docType)+".docx";
				File destFile = generator.getDestFile(path, fileName);
				Map<String,Object> params = new HashMap<String, Object>();
				params.put("caseId", caseId);
				params.put("docType", docType);
				Map<String, Object> contentMap = generator.generateContents(params);
				generator.generateDocx(templateFile, contentMap, destFile);
				filesToAdd.add(destFile);
			}
			
			ZipParameters parameters = new ZipParameters();

			parameters.setCompressionMethod(Zip4jConstants.COMP_DEFLATE);
			parameters.setCompressionLevel(Zip4jConstants.DEFLATE_LEVEL_NORMAL);
			zipFile.addFiles(filesToAdd, parameters);
			exportDoc(this, zipFile.getFile());
			
			//删除临时文件夹
			if(pathFile != null && pathFile.exists()){
				File[] files = pathFile.listFiles(); 
				try{
					if(files!=null &&files.length>0){
						for (int i = 0; i < files.length; i++) {
							//删除子文件   
							files[i].delete();
						}
					}
					pathFile.delete();
				}catch(Exception ex){
					logger.error(ex);
				}
			}
			
			return success();
		}
}