package net.atos.wcs.writeoff.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.batchWriteoff.BatchWriteoffApply;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmt;
import workbench.apps.css.entities.generated.Attachment;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class BatchWrireoffHandler {
	private static BatchWrireoffHandler _inst;
	private static Object _obj = new Object();
	private static final int version2003 = 2003;
    private static final int version2007 = 2007;
    private static int version = version2003;
    
    private int  rowNum;
	private boolean ok = true;
	public static BatchWrireoffHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new BatchWrireoffHandler();
			}
		}
		return _inst;
	}
	
	/**
	 * 解析文件
	 * 数据校验
	 * 保存记录、保存文件
	 * 返回校验结果
	 * 
	 * * */
	public List<HashMap> importApprovalFile(String fileName, File atmtFile2,
			String currUserId, String path1, String curPositionId,
			String realName) throws FileNotFoundException, IOException,
			NumberFormatException, ParseException {
		String errorStr = "";

		List<HashMap> rsList = parseFile(atmtFile2);
		List<HashMap> checkList = new ArrayList<HashMap>();
		List<HashMap> returnList = new ArrayList<HashMap>();
		if (rsList.get(0).containsKey("errorStr")){
			return rsList;
		}else {
			String status = "Y";

			// 校验数据
			for (Iterator iterator = rsList.iterator(); iterator.hasNext();) {
				HashMap rsMap = (HashMap) iterator.next();
				SQL writeoffSql = SQL
						.begin()
						.sql("from Writeoffs where contractno=?",
								(String) rsMap.get("contractNo")).end();
				Writeoffs writeoffs = (Writeoffs) HibernateTemplateEx
						.getInstance().findOneByHql(writeoffSql);
				String checkResult = "";
				if (writeoffs == null) {
					checkResult = checkResult + "合同未进入核销阶段或合同号不存在;";
					rsMap.put("checkResult", checkResult);
					status = "N";
				}
				else if (writeoffs != null && !("W".equals(writeoffs.getWriteOffFlag()) ||"R".equals(writeoffs.getWriteOffFlag()))) {
					checkResult = checkResult + "合同已发起核销申请;";
					rsMap.put("checkResult", checkResult);
					status = "N";
				}
				else if (!("Y".equals((String) rsMap.get("ncaWriteoffFlag")) 
						|| "N".equals((String) rsMap.get("ncaWriteoffFlag"))) ) {
					checkResult = checkResult + "核销后不再追偿标识,录入的值必须是Y/N;";
					rsMap.put("checkResult", checkResult);
					status = "N";
				}else if(rsMap.get("writeOffReason")==null||"".equals(rsMap.get("writeOffReason"))){
					checkResult = checkResult + "核销原因不能为空;";
					rsMap.put("checkResult", checkResult);
					status = "N";
				}else {
					rsMap.put("checkResult", checkResult + "校验通过");
				}
				
				checkList.add(rsMap);
			}
			if (status == "N") {// 如果校验失败则，返回校验列表信息
				return checkList;
			} else {// 如果校验成功，则记录数据，并导入审批材料
				this.saveWriteoffFile(rsList, currUserId, curPositionId,realName, path1, fileName);
				List applyList=this.queryWriteoff();
				HashMap rsMap =new HashMap();
				rsMap.put("list", applyList);
				rsMap.put("status", "Y");
				returnList.add(rsMap);
				return returnList;
			}
		}
	}

	 /**
	  * 保存批量核销申请文件、保存核销文件存放记录
	  * */
	public void saveWriteoffFile(List rsList, final String currUserId,
			final String curPositionId, final String realName,
			final String path1, final String fileName)
			throws UnsupportedEncodingException {

		final String batchTime = DateUtils.getCurrentTime("yyyyMMDDHHmmss");
		for (Iterator iterator = rsList.iterator(); iterator.hasNext();) {
			final HashMap rsMap = (HashMap) iterator.next();


			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							SQL casesumSql = SQL.begin()
									.sql("from CaseSumNew where contractNo=?",(String) rsMap.get("contractNo"))
									.end();
							CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx
									.getInstance().findOneByHql(casesumSql);

							// 查询出原带核销申请记录，如果存在记录，则该记录将无效
							SQL oldbwaSql = SQL.begin()
									.sql("from BatchWriteoffApply where contractNo=? and applyStatus='W'",(String) rsMap.get("contractNo"))
									.end();
							BatchWriteoffApply oldbwa = (BatchWriteoffApply) HibernateTemplateEx
									.getInstance().findOneByHql(oldbwaSql);
							if (oldbwa != null) {
								oldbwa.setApplyStatus("N");// 将原记录无效
								oldbwa.setUpdateUser(currUserId);
								oldbwa.setUpdateTime(DateUtils
										.getSysTimestamp());
								HibernateTemplateEx.getInstance().save(oldbwa);
							}
							// 保存批量核销申请记录
							BatchWriteoffApply bwa = new BatchWriteoffApply();
							bwa.setContractNo((String) rsMap.get("contractNo"));
							bwa.setCaseId(caseSum.getCaseId());
							bwa.setNcaWriteoffFlag((String) rsMap
									.get("ncaWriteoffFlag"));
							bwa.setWriteOffReason((String) rsMap
									.get("writeOffReason"));
							bwa.setRemark((String) rsMap.get("remark"));
							bwa.setApplyStatus("W");
							bwa.setUpdateUser(currUserId);
							bwa.setUpdateTime(DateUtils.getSysTimestamp());
							bwa.setInsertBatch(batchTime);
							HibernateTemplateEx.getInstance().save(bwa);

							// 报销核销审批材料存放
							Attachment atmt = new Attachment();
							atmt.setAtmtType("0028");
							atmt.setUploadTime(DateUtils.getSysCalendar()
									.getTime());
							atmt.setUploadPosition(curPositionId);
							atmt.setUploadUserId(currUserId);
							atmt.setRealName(realName);
							atmt.setFileLocation(path1);
							atmt.setFileName(fileName);
							atmt.setCaseId(caseSum.getCaseId());
							HibernateTemplateEx.getInstance().save(atmt);
							HibernateTemplateEx.getInstance().flush();
							HibernateTemplateEx.getInstance().clear();
							return null;
						}
					});
		}
	}
	
	public List queryWriteoff(){
		SQL applyListSql = SQL.begin()
				.sql("select b.contract_no,                                                                                          "+
						"						        b.case_id,                                                                      "+
						"						        c.business_partner_nme,                                                         "+
						"						        nvl(c.reside_due_principal_amt, 0) as reside_due_principal_amt,                 "+
						"						        nvl(c.residue_interest_amt, 0) as residue_interest_amt,                         "+
						"						        nvl(c.od_penalty_amt, 0) as od_penalty_amt,                                     "+
						"						        nvl(c.od_charge_amt, 0) as charge_amt,              							"+
						"						        c.reposs_status,                                                                "+
						"						        lc.loan_Classification_Dsc,                                                     "+
						"						        ct.lncls_overdue_dd,                                                            "+
						"						        case                                                                            "+
						"						          when b.writeoff_reason = null then                                            "+
						"						           c.write_off_reason                                                           "+
						"						          else                                                                          "+
						"						           b.writeoff_reason                                                            "+
						"						        end as writeoff_reason,                                                         "+
						"						        b.remark,                                                                       "+
						"						        b.apply_status,                                                                 "+
						"						        b.nca_writeoff_flag                                                             "+
						"						   from bd_batch_writeoff_apply b                                                       "+
						"						   left join cm_case_sum c                                                              "+
						"						     on b.case_id = c.case_id                                                           "+
						"						   left join BD_REPOSS_ENTRY bre                                                        "+
						"						     on b.case_id = bre.case_id                                                         "+
						"						   left join (select sum(plf.fee_amount) as fee_amount, plf.case_id                     "+
						"						                from PM_LITIGA_FEE plf                                                  "+
						"						               where plf.fee_type in ('F1', 'F2', 'F10', 'F13')                         "+
						"						               group by plf.case_id) temp1                                              "+
						"						     on b.case_id = temp1.case_id                                                       "+
						"						   left join contract ct                                                                "+
						"						     on ct.contract_id = c.contract_id                                                  "+
						"						   LEFT JOIN LOAN_CLASSIFICATION_CODE lc                                                "+
						"						     ON ct.LOAN_CLASSIFICATION_CDE = LC.LOAN_CLASSIFICATION_CDE                         "+
						" where b.apply_status = 'W'                                                               ")
				.end();

		List applyList = JdbcTemplateEx.getInstance()
				.find(applyListSql);
		return applyList;
		
	}
	
	/**解析文件
	 * */
	private List<HashMap> parseFile(File file) throws FileNotFoundException,
			IOException, NumberFormatException, ParseException {
		FileInputStream input = new FileInputStream(file);
		String filePath = file.getPath();
		if (filePath.endsWith(".xls"))
			version = version2003;
		else if (filePath.endsWith(".xlsx"))
			version = version2007;

		Workbook book = null;
		InputStream stream = null;
		if (version == version2003) {
			stream = new FileInputStream(filePath);
			book = (Workbook) new HSSFWorkbook(stream);
		} else if (version == version2007) {
			book = (Workbook) new XSSFWorkbook(filePath);
		}

		Sheet sheet = book.getSheetAt(0);
		int rowCount = sheet.getPhysicalNumberOfRows();
		List<HashMap> rsList = new ArrayList<HashMap>();
		HashMap<String, Object> dataMap = null;
		for (int i = 1; i < rowCount; i++) {
			try {

				Row row = sheet.getRow(i);

				if (getRowNumber(row.getCell(Short.parseShort("0"))) == 0) {
					break;
				}

				ok = true;
				rowNum = i + 1;
				dataMap = new HashMap<String, Object>();
				dataMap.put("contractNo", getString(row.getCell(0), 20, "合同号"));
				dataMap.put("ncaWriteoffFlag",
						getString(row.getCell(1), 10, "核销后不再追偿标识(Y/N)"));
				dataMap.put("writeOffReason",
						getString(row.getCell(2), 100, "核销原因"));
				dataMap.put("remark", getString(row.getCell(3), 1000, "备注"));
				rsList.add(dataMap);
			} catch (Exception e) {
				System.out
						.println(("行:" + (i + 1) + " 出错原因：" + e.getMessage() + "\n")
								.getBytes());
				System.out.println(("\n").getBytes());
				e.printStackTrace();
				List<HashMap> errorList = new ArrayList<HashMap>();
				HashMap<String, Object> errorMap = new HashMap<String, Object>();
				String errorStr = "第" + i + "条修复记录数据解析有误，请修正后再次上传导入！";
				errorMap.put("errorStr", errorStr);
				errorList.add(errorMap);
				return errorList;
			}
		}

		if (input != null)
			input.close();

		if(rsList.size()==0){
			HashMap<String, Object> errorMap = new HashMap<String, Object>();
			String errorStr = "模板有误或者上传文件中数据不存在，请重试!";
			errorMap.put("errorStr", errorStr);
			rsList.add(errorMap);
		}
		// save to dtabase
		// flush();
		System.out.println(("Import File: " + file.getName() + "  结束\n")
				.getBytes());
		return rsList;
	}

	private int getRowNumber(Cell cell) throws Exception {
		String value = getString(cell);
		if (value == null || "".equals(value)) {
			return 0;
		}
		return 1;
	}

	public String getString(Cell cell) {
		try {
			if (cell == null)
				return "";
			if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC)
				return String.valueOf(cell.getNumericCellValue());
			else
				return cell.getStringCellValue().trim();
		} catch (Exception e) {
			if (e.getMessage().startsWith(
					"You cannot get a string value from an error cell"))
				return null;
			// else throw e;
		}
		return null;
	}

	public String getString(Cell cell, int maxLength, String fieldName)
			throws Exception, IOException {
		String rs = null;

		if (cell == null) {
			ok = false;
			// out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return rs;
		}

		try {
			rs = getString(cell).trim();
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (rs == null || "".equals(rs)) {
			ok = false;
			// out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return rs;
		}
		// 计算在数据库的可以使用的长度

		if (rs.length() > maxLength) {
			return rs.substring(0, maxLength);
			// ok = false;
			// out.write(("行:" + rowNum + fieldName +" 字段"+ "值:|" + rs+"|"
			// +"超长！最长为：" +maxLength + "\n").getBytes());
		}
		return rs;
	}

	public Date getDate(Cell cell) throws Exception {
		Date date = null;
		if (cell == null)
			return null;
		String value = getString(cell);
		if (value == null || value.trim().length() == 0) {
			ok = false;
			// out.write(("行:" + rowNum +"日期值为空\n").getBytes());
		}

		try {
			return DateUtils.parse(value, "yyyy-MM-dd");
		} catch (ParseException e) {

			try {
				date = cell.getDateCellValue();
			} catch (RuntimeException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
				ok = false;
				// out.write(("行:" + rowNum +"  日期值格式不对:" + value
				// +"\n").getBytes());
			}
			return date;
		}
	}
	
	public WriteoffAmt getWriteoffAmtByContractNo(String caseId,String contractNo){
		SqlBuilder hql2 = SQL.begin().sql("from WriteoffAmt where 1=1 ");
		if(!StringUtils.isNullOrEmpty(contractNo)){
			hql2.sql(" and contractNo=?",contractNo);
		}
		if(!StringUtils.isNullOrEmpty(caseId)){
			hql2.sql(" and caseId= ?",caseId);
		 
		}
		Object o =HibernateTemplateEx.getInstance().findOneByHql(hql2.end());
		return o==null?null:(WriteoffAmt)o;
	}

}
