package net.atos.wcs.writeoff.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import com.oreilly.servlet.MultipartRequest;

import net.atos.wcs.entity.batchWriteoff.BatchWriteoffApply;
import net.atos.wcs.infoRepair.ImportOutRepairHandler;
import net.atos.wcs.outsorc.web.OutImportExportWebAction;
import net.atos.wcs.writeoff.service.SMEBatchWrireoffHandler;
import net.atos.wcs.writeoff.service.WriteoffService;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.SchedulerService;
import workbench.utils.DateUtils;

public class SMEBatchWriteoffWebAction extends DaoWebAction{
	private WriteoffService writeoffService;
	
	/**
	 * 下载模板
	 * 
	 * @return
	 * @throws IOException
	 */
	public Object actDownloadTemp() throws IOException {
		String fileName = "BatchWriteoffApplyFile.xlsx";

		Class clazz = OutImportExportWebAction.class;// 当前方法所在的类。
		java.net.URL urls = clazz.getResource("");
		// str会得到这个函数所在类的路径
		String str = urls.toString();
		// 截去file：/

		str = str.substring(6, str.length());
		// 将%20换成空格（这是因为假如文件所在的目录带有空格的话，会在取得的字符串上变成%20）
		str = str.replaceAll("%20", " ");
		// 查找“classes”在该字符串的位置
		int num = str.indexOf("classes");
		str = str.substring(0, num + "classes".length());// tomcat部署的当前项目所有的classes目录所对应的路径
		str = str + "/resource/importTemplate";
		FileInputStream input = new FileInputStream(str + File.separator + fileName);

		downLoadFileToPC(input, fileName);
		return success();
	}
	
	/**
	 * 进入批量核销申请页面
	 * 
	 * @return
	 */
	public Object actPreImport(){
		return finish();
	}
	
	/**批量导入核销审批材料
	 * 通过读取批量核销审批文件的数据，首先校验数据，校验成功所有合同成功导入核销审批材料，并且记录导入数据；校验失败返回校验失败原因
	 * @throws IOException 
	 * */
	public Object actBatchImport() throws IOException{
		String curUserId = this.getUserId();
		
		String realName = request("realName").stringValue();
		realName=URLDecoder.decode(realName, "utf-8");
		String path = AttachmentHandler.getInstance().getAttachmentPath("BatchWriteoff");
		String fileNameBody = "BatchWriteoffFile";
		File atmtFile1;
		File atmtFile2;
		//校验核销申请文件内容
		String checkResult="Y";
		
		try {
			int maxPostSize = 800 * 1024 * 1024;
			MultipartRequest multi = new MultipartRequest(getRequest(), path, maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));
			atmtFile1 = multi.getFile("file1");
			atmtFile2 = multi.getFile("file2");
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		try {
			List<HashMap> rsList = SMEBatchWrireoffHandler.getInstance().importApprovalFile(atmtFile1.getName(),atmtFile2,curUserId,path,this.getPositionId(),realName);
			if(rsList.get(0)!=null&&rsList.get(0).containsKey("checkResult")){
				checkResult="N";
				setTransientVar("rsList",rsList);
			}else if(rsList.get(0)!=null&&rsList.get(0).containsKey("errorStr")){
				checkResult="E";
				setTransientVar("rsList",rsList);
			}else{
				checkResult="Y";
				setTransientVar("rsList",rsList.get(0).get("list"));
			}
			setTransientVar("checkResult",checkResult);
		} catch (NumberFormatException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		return finish();
	}
	public Object actQueryBatchRs(){
		List rsList = SMEBatchWrireoffHandler.getInstance().queryWriteoff();
		setTransientVar("rsList",rsList);
		setTransientVar("checkResult","Y");
		return finish();
		
	}
	public Object actBatchWriteoff(){
		
		Date bizDate = SchedulerService.getBizDate("0001");
		final String strApprovedDate = DateUtils.format(bizDate, "yyyyMMdd");
		final  String requestUserID = this.getUserId();
		final String reqeustUserName = this.getUserName();
		
		List applyList= SMEBatchWrireoffHandler.getInstance().queryWriteoff();
		final List<HashMap> errorList = new ArrayList<HashMap>();
		for (Iterator iterator = applyList.iterator(); iterator.hasNext();) {
			final  Map rsMap = (Map) iterator.next();
			final  Double approvedPrincipal = ((BigDecimal) rsMap.get("reside_due_principal_amt")).doubleValue();
			final  Double approvedInterest = ((BigDecimal) rsMap.get("residue_interest_amt")).doubleValue();
			final  Double approvedODI = ((BigDecimal) rsMap.get("od_penalty_amt")).doubleValue();
			final  Double approvedCharge = ((BigDecimal) rsMap.get("charge_amt")).doubleValue();
			final String caseid = (String) rsMap.get("case_id");
			final  String ncaWriteoffFlag = (String) rsMap.get("nca_writeoff_flag");
			final  String writeOffReason = (String) rsMap.get("writeoff_reason");
			final  String remark=(String) rsMap.get("remark");
			try{
				HibernateTemplateEx.getInstance().runInTransaction(
						new HibernateRunnable() {
							public Object doInHibernate(Session session)
									throws HibernateException {
								SQL oldbwaSql = SQL.begin().sql("from BatchWriteoffApply where contractNo=? and applyStatus='W'",(String) rsMap.get("contract_No"))
										.end();
								BatchWriteoffApply oldbwa = (BatchWriteoffApply) HibernateTemplateEx.getInstance().findOneByHql(oldbwaSql);
								String applyStatus = "Y";
								try{
									writeoffService.SMEwriteOff(caseid,(String) rsMap.get("contract_No"), requestUserID,
											reqeustUserName,
											approvedPrincipal,
											approvedInterest, approvedODI,
											approvedCharge,
											strApprovedDate,
											ncaWriteoffFlag,
											writeOffReason, remark);
								
								}catch(Exception e){
									HashMap<String, Object> errorMap = new HashMap<String, Object>();
									String errorStr = "合同号"+(String) rsMap.get("contract_No")+"核销申请发起失败";
									errorMap.put("errorStr", errorStr);
									errorList.add(errorMap);
									logger.error(e.getMessage(),e);
									applyStatus = "E";
								}finally{
									if (oldbwa != null) {
										oldbwa.setApplyStatus(applyStatus);// 将原记录无效
										oldbwa.setUpdateUser(requestUserID);
										oldbwa.setUpdateTime(DateUtils
												.getSysTimestamp());
										HibernateTemplateEx.getInstance().save(oldbwa);
									}
								}
								return null;
							}
						});
			}catch (Exception e) {
				e.printStackTrace();
				HashMap<String, Object> errorMap = new HashMap<String, Object>();
				String errorStr = "合同号"+(String) rsMap.get("contract_No")+"核销申请发起失败";
				errorMap.put("errorStr", errorStr);
				errorList.add(errorMap);
			}
		}
		if(errorList.size()!=0){
			this.setTransientVar("type", "F");
			this.setTransientVar("errorList", errorList);
		}
		else{
			this.setTransientVar("type", "S");
		}
		return success();
		
	}
	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path, maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));
		File file = multi.getFile(inputName);
		return file;
	}
	
	private void downLoadFileToPC(InputStream in, String fileName) throws IOException {
		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);
		OutputStream out = null;
		try {
			byte[] b = new byte[1024];
			int cnt = 0;
			out = getResponse().getOutputStream();
			while (true) {
				cnt = in.read(b);
				if (cnt == -1)
					break;
				out.write(b, 0, cnt);
			}
		} finally {
			if (in != null)
				in.close();
			if (out != null)
				out.close();
		}
	}

	public WriteoffService getWriteoffService() {
		return writeoffService;
	}

	public void setWriteoffService(WriteoffService writeoffService) {
		this.writeoffService = writeoffService;
	}

	
	

}
