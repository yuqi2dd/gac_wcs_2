package net.atos.wcs.docexport.writeoff.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import net.atos.wcs.docexport.IDocumentGenerator;
import net.atos.wcs.docexport.PlaceHolder;
import net.atos.wcs.docexport.writeoff.service.WriteoffExportHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.payment.DDPaymentInfoStr;
import net.atos.wcs.outsorc.web.OutImportExportWebAction;
import net.atos.wcs.writeoff.service.WriteoffService;
import net.lingala.zip4j.core.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.util.Zip4jConstants;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRXlsExporterParameter;

import org.apache.commons.lang.SystemUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.functions.report.services.JasperFillManagerProxy;
import workbench.functions.report.services.JasperReportManager;

import com.oreilly.servlet.MultipartRequest;

public class WriteoffExportWebAction extends DaoWebAction {
	public Object actDocList(){
		this.setTransientVar("docTypeList", WriteoffExportHandler.getDocType());
		return success();
	}
	public Object actExportDoc() throws Exception {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String docType = request("type").stringValue();
		
		IDocumentGenerator generator = 
			WriteoffExportHandler.getDocGenerator(docType);
		File templateFile = generator.getTemplateFile(docType);
		
		String path = WorkbenchConfig.getWorkbenchPath(WriteoffExportHandler.DOC_FILE_PATH);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String fileName = "_"+sdf.format(Calendar.getInstance().getTime())+".docx";
		
		File destFile = generator.getDestFile(path, fileName);
		Map<String,Object> params = new HashMap<String, Object>();
		params.put("caseId", caseId);
		params.put("contractNo", contractNo);
		params.put("docType", docType);
		Map<String, Object> contentMap = generator.generateContents(params);
		this.handleForRJL(contentMap,caseId);
		generator.generateDocx(templateFile, contentMap, destFile);
		
		exportDoc(this, destFile,false);
		return success();
	}

	private void handleForRJL(Map<String, Object> contentMap, String caseId){
		SQL sqlJnt = SQL.begin().sql(
				"SELECT s.JL_FLAG ,a.JNT_FINC_SHRG_PCNT FROM CM_CASE_SUM s ,CONTRACT_ASSET a WHERE s.CONTRACT_ID = a.CONTRACT_ID AND s.CASE_ID = ?",
				caseId).end();
		Map resultMap = JdbcTemplateEx.getInstance().findFirst(sqlJnt);
		if (resultMap != null && "Y".equals(resultMap.get("JL_FLAG"))) {
			double pcnt = new BigDecimal(resultMap.get("JNT_FINC_SHRG_PCNT").toString()).doubleValue();
			//剩余贷款本金
			BigDecimal ResiPriAmt = new BigDecimal(contentMap.get(PlaceHolder.RESI_PRI_AMT.getPlaceHolder()).toString());
			if(ResiPriAmt.compareTo(new BigDecimal(0)) != 0){
				BigDecimal ResiPriAmt_r = ResiPriAmt.multiply(new BigDecimal(1 - pcnt * 0.01)).setScale(2, RoundingMode.HALF_UP);
				contentMap.put(PlaceHolder.RESI_PRI_AMT.getPlaceHolder(), ResiPriAmt_r.doubleValue());
			}
			// 尚欠利息
			BigDecimal ReTolInt = new BigDecimal(contentMap.get(PlaceHolder.RE_TOT_INT_AMT.getPlaceHolder()).toString());
			if(ReTolInt.compareTo(new BigDecimal(0)) != 0){
				BigDecimal ReTolInt_r = ReTolInt.multiply(new BigDecimal(1 - pcnt * 0.01)).setScale(2, RoundingMode.HALF_UP);
				contentMap.put(PlaceHolder.RE_TOT_INT_AMT.getPlaceHolder(), ReTolInt_r.doubleValue());
			}
			//逾期利息
			BigDecimal ODIntAmt = new BigDecimal(contentMap.get(PlaceHolder.OD_PENALTY_AMT.getPlaceHolder()).toString());
			if(ODIntAmt.compareTo(new BigDecimal(0)) != 0){
				BigDecimal ODIntAmt_r = ODIntAmt.multiply(new BigDecimal(1 - pcnt * 0.01)).setScale(2, RoundingMode.HALF_UP);
				contentMap.put(PlaceHolder.OD_PENALTY_AMT.getPlaceHolder(), ODIntAmt_r.doubleValue());
			}
			//催收工本金
			BigDecimal cIFeew = new BigDecimal(contentMap.get(PlaceHolder. COLLEC_CHARGE_AMT_WRITEOFF.getPlaceHolder()).toString());
			if(cIFeew.compareTo(new BigDecimal(0)) != 0){
				BigDecimal cIFeew_r = cIFeew.multiply(new BigDecimal(1 - pcnt * 0.01)).setScale(2, RoundingMode.HALF_UP);
				contentMap.put(PlaceHolder. COLLEC_CHARGE_AMT_WRITEOFF.getPlaceHolder(), cIFeew_r.doubleValue());
			}
			//贷款本金
			BigDecimal FinancialAmt = new BigDecimal(contentMap.get(PlaceHolder. FINANCIAL_AMT.getPlaceHolder()).toString());
			if(ResiPriAmt.compareTo(new BigDecimal(0)) != 0){
				BigDecimal FinancialAmt_r = FinancialAmt.multiply(new BigDecimal(1 - pcnt * 0.01)).setScale(2, RoundingMode.HALF_UP);
				contentMap.put(PlaceHolder. FINANCIAL_AMT.getPlaceHolder(), FinancialAmt_r.doubleValue());
			}
		}
	}
	/**
	 * 导出文件
	 * @param webAction
	 * @param destFile
	 * @throws Exception
	 */
	public static synchronized void exportDoc(WriteoffExportWebAction webAction, File destFile,boolean isDelete) throws Exception{
		
		try{
			downloadToPC(webAction,destFile);
		}catch(Exception e){
			logger.error(e.getMessage(),e);
			throw e;
		}finally{
			if(isDelete&&destFile != null && destFile.exists()){
				try{
					destFile.delete();
				}catch(Exception ex){
					logger.error(ex);
				}
			}
		}
	}
	
	public static void downloadToPC(WriteoffExportWebAction webAction,File caseFile) throws Exception{
		webAction.setContentType("text/plain;charset=GBK");
		webAction.setHeader("Content-disposition", "attachment;filename=" + caseFile.getName());	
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
	
	
	public Object actDataPre(){
		return finish();
	}

	/**
	 * 批量导出扣款流水、核销前账单
	 * @return
	 * @throws Exception
	 */
	public Object actImportCollection() throws Exception{
		String path1 = AttachmentHandler.getInstance().getAttachmentPath("collection");
		String fileNameBody = "WriteoffExportPro";
        String exportType =request("exportType").stringValue() ;
		String errorMsg ="";
		if(exportType!=null&&!"".equals(exportType)){
			File file = null;
			try {
				file = this.saveUploadFile(path1, "file1", fileNameBody);
			} catch (DuplicateFileException e) {
				getRequest().setAttribute("error", "Y");
				errorMsg ="file upload error:"+e.getMessage()+" ,please try again!";
				this.setTransientVar("errorMsg", errorMsg);
				return finish();
			}
			List errors = new ArrayList();
			List m =WriteoffExportHandler.getInstance().parseFile(file,errors);
			String contractNos = "";
			if((m==null||m.size()==0)&&errors.size()==0){
				errorMsg ="data not exists , please try again!";
				getRequest().setAttribute("error", "Y");
				this.setTransientVar("errorMsg", errorMsg);
				
			}else{
				List contractNoList = new ArrayList();
				for (Object object : m) {
					Map dataMap = (Map) object;
					String contractNo = (String) dataMap.get("contractNo");
					if(contractNo!=null&&!"".equals(contractNo)){
						contractNos = contractNos+contractNo +",";
					}
				}
				
				if(exportType.equals("exportDdpayment")){
					List contractIds = null;
					Map contractIdT = new HashMap();
					if(!contractNos.equals("")){
						contractNos =contractNos.substring(0, contractNos.length()-1);
						contractIds =WriteoffExportHandler.getInstance().getByContractNo(contractNos,contractIdT,exportType,contractNoList);
					}
					String path = getPath();
					try{
						ArrayList files = this.ParaseToXLS(contractIds,errors,contractIdT,path);
						if(!contractNos.equals("")&&contractNoList.size()!=m.size()){
							notFindContract(contractNos,contractNoList,errors);
						}
						if(errors!=null&&errors.size()>0){
							File errorfile = ParaseErrorXLS(errors,"error_contract",path);
							files.add(errorfile);
						}
						if(files.size()!=0){
							File zip =zipFiles(files,"dd_history",path);
							exportDoc(this,zip,true);
						}
					}catch(Exception e){
						logger.error(e.getMessage(),e);
						errorMsg ="file export error:"+e.getMessage()+" ,please try again!";
						this.setTransientVar("errorMsg", errorMsg);
						getRequest().setAttribute("error", "Y");
					}finally{
						deleteTemfile(path);
					}
					
				}else if(exportType.equals("exportyPreBill")){
					List caseIds = null;
					Map caseIdT = new HashMap();
					if(!contractNos.equals("")){
						contractNos =contractNos.substring(0, contractNos.length()-1);
						caseIds =WriteoffExportHandler.getInstance().getByContractNo(contractNos,caseIdT,exportType,contractNoList);
					}
					String path = getPath();
					try{
					   ArrayList files =ParaseToPDF(caseIds, errors,caseIdT,path);
					   if(!contractNos.equals("")&&contractNoList.size()!=m.size()){
							notFindContract(contractNos,contractNoList,errors);
						}
					   if(errors!=null&&errors.size()>0){
						   File errorfile = ParaseErrorXLS(errors,"error_contract",path);
						   files.add(errorfile);
					   }
					   if(files.size()!=0){
						   File zip =zipFiles(files,"writeoff_info",path);
						   exportDoc(this,zip,true);
					   }
					}catch(Exception e){
						logger.error(e.getMessage(),e);
						errorMsg ="file export error:"+e.getMessage()+" ,please try again!";
						this.setTransientVar("errorMsg", errorMsg);
						getRequest().setAttribute("error", "Y");
					}finally{
						deleteTemfile(path);
					}
				}else if(exportType.equals("writeOffDoc")){
					List caseIds = null;
					Map caseIdT = new HashMap();
					if(!contractNos.equals("")){
						contractNos =contractNos.substring(0, contractNos.length()-1);
						caseIds =WriteoffExportHandler.getInstance().getByContractNo(contractNos,caseIdT,exportType,contractNoList);
					}
					String path = getPath();
					try{
						ArrayList files =exportWriteOffDocs(caseIds, errors,caseIdT,path);
						if(!contractNos.equals("")&&contractNoList.size()!=m.size()){
							notFindContract(contractNos,contractNoList,errors);
						}
						if(errors!=null&&errors.size()>0){
							File errorfile = ParaseErrorXLS(errors,"error_contract",path);
							files.add(errorfile);
						}
						if(files.size()!=0){
							File zip =zipFiles(files,"writeoff_doc",path);
							exportDoc(this,zip,true);
						}
					}catch(Exception e){
						logger.error(e.getMessage(),e);
						errorMsg ="file export error:"+e.getMessage()+" ,please try again!";
						this.setTransientVar("errorMsg", errorMsg);
						getRequest().setAttribute("error", "Y");
					}finally{
						deleteTemfile(path);
					}
				}else if(exportType.equals("collRec")){
					List caseIds = null;
					Map caseIdT = new HashMap();
					if(!contractNos.equals("")){
						contractNos =contractNos.substring(0, contractNos.length()-1);
						caseIds =WriteoffExportHandler.getInstance().getByContractNo(contractNos,caseIdT,exportType,contractNoList);
					}
					String path = getPath();
					try{
						ArrayList files =exportCollRecs(caseIds, errors,caseIdT,path);
						if(!contractNos.equals("")&&contractNoList.size()!=m.size()){
							notFindContract(contractNos,contractNoList,errors);
						}
						if(errors!=null&&errors.size()>0){
							File errorfile = ParaseErrorXLS(errors,"error_contract",path);
							files.add(errorfile);
						}
						if(files.size()!=0){
							File zip =zipFiles(files,"collRec_cvs",path);
							exportDoc(this,zip,true);
						}
					}catch(Exception e){
						logger.error(e.getMessage(),e);
						errorMsg ="file export error:"+e.getMessage()+" ,please try again!";
						this.setTransientVar("errorMsg", errorMsg);
						getRequest().setAttribute("error", "Y");
					}finally{
						deleteTemfile(path);
					}
				}
			}
		}
		return finish();
	}
	/**
	 * 
	 * @param contractNos
	 * @param contractNoList
	 * @param errors
	 */
	private void notFindContract(String contractNos, List contractNoList, List errors) {
		String [] contracts = contractNos.split(",");
		for (String contract : contracts) {
			if(!contractNoList.contains(contract)){
				Map m = new HashMap();
				m.put("code", contract);
				m.put("msg", "can't find data information");
				errors.add(m);
			}
		}
	}
	/**
	 * 删除临时文件
	 * @param path
	 */
	private void deleteTemfile(String path) {
		// TODO Auto-generated method stub
		File pathFile= new File(path);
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
				logger.error(ex.getMessage(),ex);
				
			}
		}
	}
	private String getPath(){
		String path = WorkbenchConfig.getWorkbenchPath(WriteoffExportHandler.DOC_FILE_PATH);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyyMMdd");
		//新建一个临时目录,用来存放批量文件
		path = path+SystemUtils.FILE_SEPARATOR+"dd"+sdf.format(Calendar.getInstance().getTime());
		File pathFile= new File(path);
		if (!pathFile.isDirectory() || !pathFile.exists())
			pathFile.mkdirs();
		return path;
	}
	/**
	 * 压缩文件
	 * @param files
	 * @param zipFilename
	 * @param path
	 * @return
	 * @throws Exception
	 */
	private File zipFiles(ArrayList files,String zipFilename, String path) throws Exception {
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyyMMdd");
		File zip =null;
		try {
			zip = getDestFile(path,zipFilename+"_"+sdf2.format(Calendar.getInstance().getTime())+".zip");
			ZipFile zipFile = new ZipFile(zip); 
			ZipParameters parameters = new ZipParameters();

			parameters.setCompressionMethod(Zip4jConstants.COMP_DEFLATE);
			parameters.setCompressionLevel(Zip4jConstants.DEFLATE_LEVEL_NORMAL);
		    zipFile.addFiles(files, parameters);
		} catch (Exception e) {
			logger.error(e.getMessage(),e);
			throw e;
		}
		return zip;
		  
	}
	/**
	 * 根据caseId循环生成pdf
	 * @param caseIds
	 * @param errors
	 * @param caseIdT
	 * @param path
	 * @return
	 */
	private ArrayList ParaseToPDF(List caseIds, List errors,Map caseIdT,String path) {
		
		ArrayList files = new ArrayList();
		String subPath = "\\reports\\zh\\WriteOffPreBill.jrxml";
		String jasperPath = WorkbenchConfig.getResourcePath(subPath);

		for (Object caseId : caseIds) {
			JasperReport jasperReport;
			try {
//				jasperReport = JasperReportManager.getInstance().getJasperReport(jasperPath);
				jasperReport = JasperCompileManager.compileReport(jasperPath);
				Map params = new HashMap();
				params.put("caseId", caseId);
				JasperPrint jasperPrint = JasperFillManagerProxy.fillReport(jasperReport,params);
				  
				String filename= caseIdT.get(caseId)==null||caseIdT.get(caseId).equals("")?caseId.toString():(String)caseIdT.get(caseId);
				File destFile =getDestFile(path, filename+".pdf");
				JRPdfExporter exporter = new JRPdfExporter();
				exporter.setParameter(JRExporterParameter.JASPER_PRINT, jasperPrint);
			    exporter.setParameter(JRExporterParameter.OUTPUT_FILE,destFile );
			    exporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS,Boolean.TRUE);
			    exporter.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET,Boolean.FALSE);
			    exporter.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND,Boolean.TRUE);
			    exporter.setParameter(JRXlsExporterParameter.IS_DETECT_CELL_TYPE,Boolean.TRUE); //add by Jenny
			    exporter.exportReport();
			    files.add(destFile);
			} catch (Exception e) {
				Map error = new HashMap();
				String code = caseIdT.get(caseId)==null?caseId.toString() :(String)caseIdT.get(caseId);
				error.put("code", code);
				error.put("msg", e.getMessage());
				errors.add(error);
				e.printStackTrace();
			}
			
			
		}
		return files;
	}
	/**
	 * 根据caseId批量生成核销文书
	 * @param caseIds
	 * @param errors
	 * @param caseIdT
	 * @param path
	 * @return
	 */
	private ArrayList exportWriteOffDocs(List caseIds, List errors,Map caseIdT,String path) throws Exception {

		ArrayList files = new ArrayList();
		String docType = "WOA_0001";
		IDocumentGenerator generator =
				WriteoffExportHandler.getDocGenerator(docType);
		File templateFile = generator.getTemplateFile(docType);
		Map params = null;

		for (Object caseId : caseIds) {
			try {
				String filename= caseIdT.get(caseId)==null||caseIdT.get(caseId).equals("")?caseId.toString():(String)caseIdT.get(caseId);
				File destFile =getDestFile(path, filename+".doc");
				params = new HashMap<String, Object>();
				params.put("caseId", caseId);
				params.put("docType", docType);
				Map<String, Object> contentMap = generator.generateContents(params);
				this.handleForRJL(contentMap,caseId+"");
				generator.generateDocx(templateFile, contentMap, destFile);
				files.add(destFile);
			} catch (Exception e) {
				Map error = new HashMap();
				String code = caseIdT.get(caseId)==null?caseId.toString() :(String)caseIdT.get(caseId);
				error.put("code", code);
				error.put("msg", e.getMessage());
				errors.add(error);
			}


		}
		return files;
	}
	/**
	 * 根据caseId批量生成催收记录
	 * @param caseIds
	 * @param errors
	 * @param caseIdT
	 * @param path
	 * @return
	 */
	private ArrayList exportCollRecs(List caseIds, List errors,Map caseIdT,String path) throws Exception {

		ArrayList files = new ArrayList();
		WriteoffService ws = new WriteoffService();
		for (Object caseId : caseIds) {
			try {
				String filename= caseIdT.get(caseId)==null||caseIdT.get(caseId).equals("")?caseId.toString():(String)caseIdT.get(caseId);
				File destFile =getDestFile(path, filename+".csv");

				List collectList = ws.getCollectList((String)caseId);
				WriteoffService.writeFile(destFile, null, collectList);
				files.add(destFile);
			} catch (Exception e) {
				Map error = new HashMap();
				String code = caseIdT.get(caseId)==null?caseId.toString() :(String)caseIdT.get(caseId);
				error.put("code", code);
				error.put("msg", e.getMessage());
				errors.add(error);
			}
		}
		return files;
	}
	/**
	 * 文件上传
	 * @param path
	 * @param inputName
	 * @param fileNameBody
	 * @return
	 * @throws DuplicateFileException
	 * @throws IOException
	 */
	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path,
				maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));	
		File file = multi.getFile(inputName);
		return file;
	}
	/**
	 * 根据要导出的合同循环生成扣款流水Excel
	 * @param exportList
	 * @param errors
	 * @param contractIdT
	 * @param path
	 * @return
	 */
	private  ArrayList  ParaseToXLS(List exportList,List errors,Map contractIdT,String path){
		ArrayList filesToAdd = new ArrayList();
		if(exportList!=null&&exportList.size()!=0){
			for (int i = 0; i < exportList.size(); i++) {
				BigDecimal contractId =(BigDecimal) exportList.get(i);
				List dd =DDpaymentParse(contractId.toString(),errors,contractIdT);
				FileOutputStream outputStream = null;
				try {
					HSSFWorkbook wb = createExcelForRJL(dd);
					String filename = contractIdT.get(contractId)==null?contractId.toString(): (String)contractIdT.get(contractId);
					File destFile =getDestFile(path,filename+".xls");
				    outputStream = new FileOutputStream(destFile); 
				    wb.write(outputStream);
				    filesToAdd.add(destFile);
				} catch (Exception e) {
					Map error = new HashMap();
					String contract_no = contractIdT.get(contractId)==null?contractId.toString():(String)contractIdT.get(contractId);
					error.put("code", contract_no);
					error.put("msg", e.getMessage());
					errors.add(error);
				}finally{
					if(outputStream!=null){
						try {
							outputStream.close();
						} catch (IOException e) {
							logger.error(e.getMessage(),e);
						}
					}
				}
			}
		}
		
		return filesToAdd;
	}
	
	/**
	 * 根据错误信息生成错误合同信息Excel、
	 * @param errormap
	 * @param filename
	 * @param path
	 * @return
	 */
	private File ParaseErrorXLS(List errormap,String filename,String path) {
		FileOutputStream outputStream = null;
		File destFile =null;
		try {
			HSSFWorkbook wb = new HSSFWorkbook();  
			HSSFSheet sheet = wb.createSheet("错误信息");  
			 
			HSSFRow row = sheet.createRow((int) 0);  
		       
			HSSFCellStyle style = wb.createCellStyle();  
	        style.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式  
	        HSSFCell cell = row.createCell(0);
	        cell.setCellValue("合同号");  
	        cell.setCellStyle(style);  
	        cell = row.createCell(  1);  
	        cell.setCellValue("备注");  
	        for (int i = 0; i < errormap.size(); i++)  
	        {  
	            row = sheet.createRow((int) i + 1);  
	            Map error = (Map) errormap.get(i);
	            // 第四步，创建单元格，并设置值  
	            cell = row.createCell(0);
		        cell.setCellValue(error.get("code")==null?"":error.get("code").toString());  
		        cell.setCellStyle(style);  
		        cell = row.createCell(  1);  
		        cell.setCellValue(error.get("msg")==null?"":error.get("msg").toString());  
		        cell.setCellStyle(style);  
		       
	        }
	        
	        destFile =getDestFile(path,filename+".xls");
		    outputStream = new FileOutputStream(
					destFile); 
		    wb.write(outputStream);
		   
		}catch(Exception e){
			logger.error(e.getMessage(),e);
		}finally{
			if(outputStream!=null){
				try {
					outputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return destFile;
	}
	/**
	 * 根据合同id查询该合同扣款成功的扣款流水
	 * @param contractId
	 * @param errors
	 * @param caseIdT
	 * @return
	 */
	private List DDpaymentParse(String  contractId,List errors,Map caseIdT) {

		List exportList = new ArrayList();
		if(contractId!=null&&!"".equals(contractId)){
			try{
				
			SQL sqlreceivable = SQL.begin().sql("select  rp.receipt_dte,rp.receipt_amt,rp.drawer_nme,rp.bsb,rp.account_nbr,rp.receipt_sts, pmc.payment_dsc, " +
						" ccs.JL_FLAG, ca.JNT_FINC_SHRG_PCNT, (100-ca.JNT_FINC_SHRG_PCNT) AS gac_pcnt, bm.BUSINESS_PARTNER_NME" +
						" from receivable_paid rp   " +
						" left join PAYMENT_MODE_CODE pmc on pmc.payment_mode_cde=rp.payment_mode_cde " +
						"  JOIN  CONTRACT_RECEIVABLE_PAID crp ON rp.RECEIPT_ID = crp.RECEIPT_ID  " +
						" LEFT JOIN CM_CASE_SUM ccs ON crp.CONTRACT_ID = ccs.CONTRACT_ID" +
						" LEFT JOIN CONTRACT_ASSET ca ON ccs.CONTRACT_ID = ca.CONTRACT_ID " +
						" LEFT JOIN contract ct ON ct.contract_Id = ccs.contract_Id" +
						" LEFT JOIN BP_MAIN bm ON ct.JNT_FNCR_BP_ID = bm.BUSINESS_PARTNER_ID " +
						" WHERE  crp.CONTRACT_ID = ? AND   rp.RECEIPT_STS <> 'U'" +
						" order by rp.receipt_dte desc ",contractId).end();
			
			    List receivableList = JdbcTemplateEx.getInstance().find(sqlreceivable);
			    if(receivableList!=null&&receivableList.size()>0){
			    	SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");  
			    	for(int j=0;j<receivableList.size();j++){
			    		Map map=(Map)receivableList.get(j);
						DDPaymentInfoStr ddPaymentInfo=new DDPaymentInfoStr(
									formater.format(formater.parse(map.get("receipt_dte")+"")),
									map.get("receipt_amt")==null?"":map.get("receipt_amt")+"",	
									map.get("drawer_nme")==null?"":map.get("drawer_nme")+"",	
								    map.get("bsb")==null?"":map.get("bsb")+"",	
								    map.get("account_nbr")==null?"":map.get("account_nbr")+"",
								    map.get("payment_dsc")==null?"":map.get("payment_dsc")+"",
								    "",
								    "",
								    map.get("receipt_sts")==null?"":map.get("receipt_sts")+""
						     );
						ddPaymentInfo.setJlFlag(map.get("JL_FLAG")==null?"":map.get("JL_FLAG")+"");
						ddPaymentInfo.setJntBankRate(map.get("JNT_FINC_SHRG_PCNT")==null?"":map.get("JNT_FINC_SHRG_PCNT")+"");
						ddPaymentInfo.setJntGacRate(map.get("gac_pcnt")==null?"":map.get("gac_pcnt")+"");
						ddPaymentInfo.setBankName(map.get("BUSINESS_PARTNER_NME")==null?"":map.get("BUSINESS_PARTNER_NME")+"");
						exportList.add(ddPaymentInfo);
					}
				}
			}catch(Exception e){
				Map error = new HashMap();
				String contract_no = caseIdT.get(contractId)==null?contractId:(String)caseIdT.get(contractId);
				error.put("code", contract_no);
				error.put("msg", e.getMessage());
				errors.add(error);
			}
			
		}
		return exportList;
	}
	public Object actExportDDpayment() throws ParseException{
		String caseId = request("caseId").stringValue();
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		if(caseSum!=null){
			String name = caseSum.getBusinessPartnerName()==null?"":caseSum.getBusinessPartnerName();
			List<DDPaymentInfoStr> ddList = new ArrayList<DDPaymentInfoStr>(); 
			SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");  
			String contractNo = caseSum.getContractNo();
			Long contractId=caseSum.getContractId();
			SQL sqlreceivable = SQL.begin().sql("select  rp.receipt_dte,rp.receipt_amt,rp.drawer_nme,rp.bsb,rp.account_nbr,rp.receipt_sts, pmc.payment_dsc " +
					" from receivable_paid rp   " +
					" left join PAYMENT_MODE_CODE pmc on pmc.payment_mode_cde=rp.payment_mode_cde " +
					"  JOIN  CONTRACT_RECEIVABLE_PAID crp ON rp.RECEIPT_ID = crp.RECEIPT_ID  " +
					" WHERE  crp.CONTRACT_ID = ? AND   rp.RECEIPT_STS <> 'U'" +
					" order by rp.receipt_dte desc ",contractId).end();
		
			List receivableList = JdbcTemplateEx.getInstance().find(sqlreceivable);
			if(receivableList!=null&&receivableList.size()>0){
			
				for(int i=0;i<receivableList.size();i++){
				
					Map map=(Map)receivableList.get(i);
				
					DDPaymentInfoStr ddPaymentInfo=new DDPaymentInfoStr(
							formater.format(formater.parse(map.get("receipt_dte")+"")),
							map.get("receipt_amt")==null?"":map.get("receipt_amt")+"",	
							map.get("drawer_nme")==null?"":map.get("drawer_nme")+"",	
						    map.get("bsb")==null?"":map.get("bsb")+"",	
						    map.get("account_nbr")==null?"":map.get("account_nbr")+"",
						    map.get("payment_dsc")==null?"":map.get("payment_dsc")+"",
						    "",
						    "",
						    map.get("receipt_sts")==null?"":map.get("receipt_sts")+""
				     );
				     ddList.add(ddPaymentInfo);
				}
			}
			//按userId排序   
			HSSFWorkbook wb =null;
			try {
				wb = createExcel(ddList);
			} catch (Exception e) {
				logger.error(e.getMessage(),e);
			}
			Map wbs= new HashMap();
			wbs.put(contractNo+"_"+name, wb);
			downloadToPC(wbs);
		}
		return finish();
	}
	public Object actSMEExportDDpayment() throws ParseException{
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		//根据caseid和合同号查询汇总信息
		SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId)
				.sql(" and contractNo=?",contractNo).end();
		ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
		if(caseSum!=null){
			String name = caseSum.getBusinessPartnerName()==null?"":caseSum.getBusinessPartnerName();
			List<DDPaymentInfoStr> ddList = new ArrayList<DDPaymentInfoStr>(); 
			SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");  
			Long contractId=caseSum.getContractId();
			SQL sqlreceivable = SQL.begin().sql("select  rp.receipt_dte,rp.receipt_amt,rp.drawer_nme,rp.bsb,rp.account_nbr,rp.receipt_sts, pmc.payment_dsc " +
					" from receivable_paid rp   " +
					" left join PAYMENT_MODE_CODE pmc on pmc.payment_mode_cde=rp.payment_mode_cde " +
					"  JOIN  CONTRACT_RECEIVABLE_PAID crp ON rp.RECEIPT_ID = crp.RECEIPT_ID  " +
					" WHERE  crp.CONTRACT_ID = ? AND   rp.RECEIPT_STS <> 'U'" +
					" order by rp.receipt_dte desc ",contractId).end();
			
			List receivableList = JdbcTemplateEx.getInstance().find(sqlreceivable);
			if(receivableList!=null&&receivableList.size()>0){
				
				for(int i=0;i<receivableList.size();i++){
					
					Map map=(Map)receivableList.get(i);
					
					DDPaymentInfoStr ddPaymentInfo=new DDPaymentInfoStr(
							formater.format(formater.parse(map.get("receipt_dte")+"")),
							map.get("receipt_amt")==null?"":map.get("receipt_amt")+"",	
									map.get("drawer_nme")==null?"":map.get("drawer_nme")+"",	
											map.get("bsb")==null?"":map.get("bsb")+"",	
													map.get("account_nbr")==null?"":map.get("account_nbr")+"",
															map.get("payment_dsc")==null?"":map.get("payment_dsc")+"",
																	"",
																	"",
																	map.get("receipt_sts")==null?"":map.get("receipt_sts")+""
							);
					ddList.add(ddPaymentInfo);
				}
			}
			//按userId排序   
			HSSFWorkbook wb =null;
			try {
				wb = createExcel(ddList);
			} catch (Exception e) {
				logger.error(e.getMessage(),e);
			}
			Map wbs= new HashMap();
			wbs.put(contractNo+"_"+name, wb);
			downloadToPC(wbs);
		}
		return finish();
	}
	
	private void downloadToPC(Map wbs) {
		OutputStream out=null;
		try{
			if(wbs!=null&&!wbs.isEmpty()){
				Set key = wbs.keySet();
				String s =key.toArray()[0].toString();
				Object w =wbs.get(s);
				if(w instanceof HSSFWorkbook){
					setContentType("text/plain;charset=UTF-8");
					String name = new String(s.getBytes("GBK"),"ISO8859-1");
					setHeader("Content-disposition", "attachment;filename=" +name+".xls");	
					HSSFWorkbook wb=(HSSFWorkbook) w;
					out= getResponse().getOutputStream();
					wb.write(out);
				}
			}
		}catch (Exception e) {
			logger.error(e.getMessage(),e);
		}finally{
			if(out!=null){
				try {
					out.close();
				} catch (IOException e) {
					logger.error(e.getMessage(),e);
				}
			}
		}
	}


   public File getDestFile(String path, String FileName) throws Exception {
		
		File filePath = new File(path);
		if (!filePath.exists()) {
			filePath.mkdirs();
		}
		return new File(path, FileName);
	}
   
   
   /**
    * 根据扣款流水生成Excel
    * @param sortList
    * @return
    * @throws Exception
    */
   private HSSFWorkbook createExcel(List sortList) throws Exception{
		HSSFWorkbook wb = new HSSFWorkbook();  
	       
		try {
			int seq = 0;
			HSSFSheet sheet = wb.createSheet("扣款流水");  
			 
			HSSFRow row = sheet.createRow((int) 0);  
		       
			HSSFCellStyle style = wb.createCellStyle();  
	        style.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式  
	        HSSFCell cell = row.createCell(seq++);
	        cell.setCellValue("扣款日期");  
	        cell.setCellStyle(style);  
	        cell = row.createCell(  seq++);
	        cell.setCellValue("扣款金额");  
	        cell.setCellStyle(style); 
	        cell = row.createCell(seq++);
	        cell.setCellValue("还款人");  
	        cell.setCellStyle(style); 
	        cell = row.createCell(seq++);
	        cell.setCellValue("银行编号");  
	        cell.setCellStyle(style);  
	        cell = row.createCell(seq++);
	        cell.setCellValue("银行账号");  
	        cell.setCellStyle(style);
	        cell = row.createCell(seq++);
	        cell.setCellValue("扣款结果");  
	        cell.setCellStyle(style);
	        cell = row.createCell(seq++);
	        cell.setCellValue("银行备注");  
	        cell.setCellStyle(style);
	        
	        for (int i = 0; i < sortList.size(); i++)  
	        {  
	            row = sheet.createRow((int) i + 1);  
	            DDPaymentInfoStr ddPayment = (DDPaymentInfoStr) sortList.get(i);  
	            // 第四步，创建单元格，并设置值
				seq = 0;
	            cell = row.createCell(seq++);
		        cell.setCellValue(ddPayment.getValueDte());  
		        cell.setCellStyle(style);  
		        cell = row.createCell(seq++);
		        cell.setCellValue(ddPayment.getPaymentAmt());  
		        cell.setCellStyle(style);  
		        cell = row.createCell(seq++);
		        cell.setCellValue(ddPayment.getPayerNme());  
		        cell.setCellStyle(style);  
		        cell = row.createCell(seq++);
		        cell.setCellValue(ddPayment.getBankCde());  
		        cell.setCellStyle(style);
		        cell = row.createCell(seq++);
		        cell.setCellValue(ddPayment.getPayerAccountNbr());  
		        cell.setCellStyle(style);
		        cell = row.createCell(seq++);
		        cell.setCellValue(ddPayment.getTransStsCde());  
		        cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getStsReason());
				cell.setCellStyle(style);
	        }  
	        
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error(e.getMessage(),e);
			throw e;
		}
		return wb;
	}

	/**
	 * 根据扣款流水生成Excel
	 * 专用于【核销管理】-【核销资料准备】中附件类型为“扣款流水”的下载功能，扩展了联合贷相关的4个字段
	 * @param sortList
	 * @return
	 * @throws Exception
	 */
	private HSSFWorkbook createExcelForRJL(List sortList) throws Exception{
		HSSFWorkbook wb = new HSSFWorkbook();

		try {
			int seq = 0;
			HSSFSheet sheet = wb.createSheet("扣款流水");

			HSSFRow row = sheet.createRow((int) 0);

			HSSFCellStyle style = wb.createCellStyle();
			style.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
			HSSFCell cell = row.createCell(seq++);
			cell.setCellValue("扣款日期");
			cell.setCellStyle(style);
			cell = row.createCell(  seq++);
			cell.setCellValue("扣款金额");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("还款人");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("银行编号");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("银行账号");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("扣款结果");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("银行备注");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("联合贷标识");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("合作银行出资比例(%)");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("自营部分出资比例(%)");
			cell.setCellStyle(style);
			cell = row.createCell(seq++);
			cell.setCellValue("合作银行");
			cell.setCellStyle(style);

			for (int i = 0; i < sortList.size(); i++)
			{
				row = sheet.createRow((int) i + 1);
				DDPaymentInfoStr ddPayment = (DDPaymentInfoStr) sortList.get(i);
				// 第四步，创建单元格，并设置值
				seq = 0;
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getValueDte());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getPaymentAmt());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getPayerNme());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getBankCde());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getPayerAccountNbr());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getTransStsCde());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getStsReason());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getJlFlag());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getJntBankRate());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getJntGacRate());
				cell.setCellStyle(style);
				cell = row.createCell(seq++);
				cell.setCellValue(ddPayment.getBankName());
				cell.setCellStyle(style);
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error(e.getMessage(),e);
			throw e;
		}
		return wb;
	}
	

	public Object actDownloadTemp() throws IOException{
	    
		java.util.Properties properties = new Properties();
	    
		String fileName = "WriteoffContract.xls";
	    String res ="";
	    //TheClazz表示当前方法所在的类。
	    Class clazz = OutImportExportWebAction.class;
	    java.net.URL urls = clazz .getResource("");
	    //str会得到这个函数所在类的路径
	    String str = urls.toString();
	    //截去file：/
	    str = str.substring(6, str.length());
	    //将%20换成空格（这是因为假如文件所在的目录带有空格的话，会在取得的字符串上变成%20）
	    str = str.replaceAll("%20", " ");
	    //查找“classes”在该字符串的位置
	    int num = str.indexOf("classes");
	    str = str.substring(0, num + "classes".length());//tomcat部署的当前项目所有的classes目录所对应的路径
	    str = str+"/resource/importTemplate";
	    File file =new File(str+File.separator+ fileName);
	    try {
		   exportDoc(this,file,false);
	    } catch (Exception e) {
	    	logger.error(e.getMessage(),e);
	    }
	   return success();
	}
	
};
