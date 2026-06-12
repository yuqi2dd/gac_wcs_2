package net.atos.wcs.carInfo;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.StringTokenizer;

import net.atos.wcs.agent.cs.helper.CSAgentCaseHelper;
import net.atos.wcs.entity.carInfo.CarInfo;
import net.atos.wcs.entity.carInfo.CarInfoImportLog;
import net.atos.wcs.entity.carInfo.CarInfoMain;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.helper.TaskQueryHandler;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.service.QueryService;
import workbench.functions.reui.ISortAble;
import workbench.utils.DateUtils;

public class CarInfoImportHandler extends EntityDao {
	private static CarInfoImportHandler _inst;
	private static Object _obj = new Object();
	private static final int version2003 = 2003;
	private static final int version2007 = 2007;
	private static int version = version2003;

	public static CarInfoImportHandler getInstance() {
		if (_inst == null) {
			synchronized (_obj) {
				if (_inst == null)
					_inst = new CarInfoImportHandler();
			}
		}
		return _inst;
	}

	public List<String> importCollection(File file, String currentUserId, String positionId, QueryService queryService, String taskCategoryId, String type,String queryType,boolean smeFlag)
			throws FileNotFoundException, IOException, NumberFormatException, ParseException {
		List<String> errorStrList = new ArrayList<String>();
		Map<String, Object> rsMap = parseFile(file);

		if (rsMap.containsKey("isSuccess") && false == Boolean.parseBoolean(rsMap.get("isSuccess").toString())) {
			errorStrList = (List<String>) rsMap.get("errorList");
		} else {
			List<Map<String, Object>> carInfoList = (List<Map<String, Object>>) rsMap.get("carInfoList");// 车辆信息

			// 车辆信息处理
			for (int i = 0; i < carInfoList.size(); i++) {
				String contractNo = "";// 合同号
				try {
					Map<String, Object> tmpMap = carInfoList.get(i);
					// 车辆信息新增
					CarInfo carInfo = new CarInfo();
					contractNo = tmpMap.get("contractNo") == null ? "" : tmpMap.get("contractNo").toString();

					boolean can = canOperate(currentUserId, positionId, contractNo, queryService, taskCategoryId, type,queryType,smeFlag);
					if (!can) {
						errorStrList.add("合同号:" + contractNo + "不在您名下的任务，您无权导入！");
						continue;
					}

					carInfo.setContractNo(contractNo);
					
					if(tmpMap.get("carLicNo") != null && !"".equals(tmpMap.get("carLicNo").toString())){
						StringTokenizer st = new StringTokenizer(tmpMap.get("carLicNo").toString(),".");//把"."作为分割标志，然后把分割好的字符赋予
						carInfo.setVehicleNo(st.nextToken());
					}else{
						carInfo.setVehicleNo("");
					}
					
					if(tmpMap.get("vinNo") != null && !"".equals(tmpMap.get("vinNo").toString())){
						StringTokenizer st = new StringTokenizer(tmpMap.get("vinNo").toString(),".");//把"."作为分割标志，然后把分割好的字符赋予
						carInfo.setVinNbr(st.nextToken());
					}else{
						carInfo.setVinNbr("");
					}
					
					if(tmpMap.get("engineNo") != null && !"".equals(tmpMap.get("engineNo").toString())){
						StringTokenizer st = new StringTokenizer(tmpMap.get("engineNo").toString(),".");//把"."作为分割标志，然后把分割好的字符赋予
						carInfo.setEngineNo(st.nextToken());
					}else{
						carInfo.setEngineNo("");
					}
					
					Map caseMap = getCaseInfo(contractNo);
					carInfo.setCaseId(caseMap.get("CASE_ID") == null ? "" : caseMap.get("CASE_ID").toString());

					// 导入日志记录
					CarInfoImportLog carInfoImportLog = new CarInfoImportLog();
					carInfoImportLog.setContractNo(contractNo);
					carInfoImportLog.setVehicleNo(carInfo.getVehicleNo());
					carInfoImportLog.setVinNbr(carInfo.getVinNbr());
					carInfoImportLog.setEngineNo(carInfo.getEngineNo());
					carInfoImportLog.setImpFilename(file.getName());
					carInfoImportLog.setImpUser(currentUserId);

					HibernateTemplateEx.getInstance().save(carInfo);
					HibernateTemplateEx.getInstance().save(carInfoImportLog);

					// 保存车辆主信息
					if (i == carInfoList.size() - 1) {
						CarInfoMain carInfoMain = new CarInfoMain(carInfo);
						HibernateTemplateEx.getInstance().saveOrUpdate(carInfoMain);
					}

					this.saveCaseSum(carInfo);// 更新车架号,车牌号,发动机号到caseSum中
				} catch (Exception e) {
					e.printStackTrace();
					errorStrList.add("合同号:" + contractNo + "出现错误，错误内容:" + e.toString());
				}
			}
		}
		return errorStrList;
	}

	public boolean canOperate(String currentUserId, String positionId, String contractNo, QueryService queryService, String taskCategoryId, String type,String queryType,boolean smfFlag) {
		List result = TaskQueryHandler.getTaskStat(positionId, currentUserId);

		if (taskCategoryId == null || taskCategoryId.equals("") || type == null || type.equals("")) {
			if (result != null && result.size() > 0) {
				Map m = (Map) result.get(0);
				taskCategoryId = (String) m.get("task_category_id");
				type = (String) m.get("type");
			}
		}
		String conditionClause = " and cc.contract_no = '" + contractNo + "'";
		if("caselist".equals(queryType)){
			SQL sqlData = CSAgentCaseHelper.getCaseListSQL(positionId,currentUserId,conditionClause,"",smfFlag);//外包专员案件处理任务列表查询
			List sqlResultList = JdbcTemplateEx.getInstance().find(sqlData);
			if (sqlResultList != null && sqlResultList.size() > 0) {
				return true;
			}else{
				return false;
			}
		}
		if("tasklist".equals(queryType)){
			if (taskCategoryId != null && !taskCategoryId.equals("")) {
				// 获取筛选条件
				
				// 判断是否为外包专员或者诉讼专员岗位
				boolean iscsuser = TaskQueryHandler.ISCSuser(positionId);
	
				SQL rowNumTaskIdSQL = null;//查询出任务列表以及排列出的序号的SQL，用于之后的任务跳转
				if(type.equals("USER")){
					rowNumTaskIdSQL = TaskQueryHandler.getUserTaskSQL(positionId, currentUserId, taskCategoryId,conditionClause,"",2);
				}
				else{
					if(iscsuser){
						rowNumTaskIdSQL = TaskQueryHandler.getGroupTaskSQL(positionId, currentUserId, taskCategoryId,conditionClause,"",2);
					}
					if(!iscsuser){
						rowNumTaskIdSQL = TaskQueryHandler.getGroupTaskSQL(positionId, currentUserId, taskCategoryId,conditionClause,"",2);
					}
				}
				
				List sqlResultList = JdbcTemplateEx.getInstance().find(rowNumTaskIdSQL);
				if (sqlResultList != null && sqlResultList.size() > 0) {
					return true;
				}else{
					return false;
				}
			}
		}
		return false;
	}

	public boolean canOperateOld(String currentUserId, String positionId, String contractNo, QueryService queryService) {
		String queryType = "TeleTask";
		Map<String, String> operatorMap = new HashMap();
		Map<String, String> valueMap = new HashMap();
		String orderField = null;
		String orderSort = null;
		QueryDefinition queryDefinition = queryService.findQueryDefinition(queryType);

		prepareQuery(operatorMap, valueMap, queryDefinition, currentUserId, positionId);

		queryDefinition.setConditionExpression(queryDefinition.getConditionExpression() + " and objCaseSumNew.Contract_No = '" + contractNo + "' ");
		SQL sql = queryService.buildCustomizedSQL(queryDefinition, operatorMap, valueMap, orderField, orderSort);

		sql = prepareSQL(sql);

		// System.out.println(queryDefinition.getResultFields());

		SQL extOrderby = SQL.begin().sql(" 1 asc").end();
		sql = sql.extend(extOrderby);

		// System.out.println("---------------sql:" + sql);

		List sqlResultList = JdbcTemplateEx.getInstance().find(sql);
		if (sqlResultList != null && sqlResultList.size() > 0) {
			return true;
		}

		return false;
	}

	protected SQL prepareSQL(SQL sql) {
		String sqltext = sql.getText();
		// 用于逾期范围查询
		sqltext = sqltext.replaceAll("OVERDUE_DD1", "OVERDUE_DD");

		return new SQL(sqltext, sql.getParams());
	}

	protected void prepareQuery(Map<String, String> operatorMap, Map<String, String> valueMap, QueryDefinition queryDefinition, String userId, String positionId) {
		String condition = queryDefinition.getConditionExpression();
		StringBuffer conditionBuffer = new StringBuffer();

		/*
		 * String taskCategoryId = valueMap.get("RuTask.taskCategoryId");
		 * TaskCategory taskCategory =
		 * (TaskCategory)HibernateTemplateEx.getInstance
		 * ().get(TaskCategory.class, taskCategoryId);
		 * if(taskCategory.getAssignMethod().equals("USER")){
		 * conditionBuffer.append
		 * (" and RuTask.positionId='"+this.getPositionId()
		 * +"' and RuTask.userId='"+this.getUserId()+"'"); }else{
		 * conditionBuffer
		 * .append(" and RuTask.positionId='"+this.getPositionId()+"'"); }
		 */
		conditionBuffer.append(" and (( RuTask.positionId='" + positionId + "' and RuTask.userId='" + userId + "')");

		boolean iscsuser = TaskQueryHandler.ISCSuser(positionId);
		if (iscsuser) {
			if ("TeleTask".equals(queryDefinition.getQueryName())) {// 催收任务查询,采用SQL的查询方式
				conditionBuffer.append(" or (  objRuTask.user_Id is null ");

				conditionBuffer.append(" and objcasesumnew.region_Cde = objccarea.area_Code and objccarea.user_Id='").append(userId).append("' and objccarea.position_Id='")
						.append(positionId).append("'");
				conditionBuffer.append(" and objcasesumnew.overdue_DD > = objccarea.od_days_start and objcasesumnew.overdue_DD < = objccarea.od_days_end ");
				conditionBuffer.append("))");

				conditionBuffer.append(" and (tctype.case_Type_Id = 'LITIG_COLL' or tctype.case_Type_Id = 'OUTSR_COLL') ");

				// 修改from Sql
				StringBuffer fromSqlSB = new StringBuffer(queryDefinition.getFromSQL());
				fromSqlSB.append(" join CT_CSUSER_AREA objccarea on objccarea.user_id = objrutask.user_id ");
				fromSqlSB.append(" join th_task_category ttcag on ttcag.task_category_id = objRuTask.Task_Category_Id ");
				fromSqlSB.append(" join TH_CASE_TYPE tctype on tctype.case_type_id = ttcag.case_type_id and tctype.case_type_id = objccarea.task_category ");
				queryDefinition.setFromSQL(fromSqlSB.toString());

			} else {// HQL查询方式
				conditionBuffer.append(" or (  RuTask.userId is null ");

				conditionBuffer.append(" and CaseSumNew.regionCde = CsUserArea.id.areaCode and CsUserArea.id.userId='").append(userId).append("' and CsUserArea.id.positionId='")
						.append(positionId).append("'");
				conditionBuffer.append(" and CaseSumNew.overdueDD>=CsUserArea.id.odDaysStart and CaseSumNew.overdueDD<=CsUserArea.id.odDaysEnd ");
				conditionBuffer.append("))");

				conditionBuffer
						.append(" and TaskCaseType.caseTypeId=TaskCategory.caseTypeId and TaskCaseType.caseTypeId=CsUserArea.id.taskCategory and TaskCategory.taskCategoryId=RuTask.taskCategoryId ");
				conditionBuffer.append("  and ( TaskCaseType.caseTypeId='LITIG_COLL' or  TaskCaseType.caseTypeId='OUTSR_COLL') ");

				queryDefinition.getFromEntities().add("CsUserArea");
				queryDefinition.getFromEntities().add("TaskCaseType");
				queryDefinition.getFromEntities().add("TaskCategory");
			}
		} else {
			conditionBuffer.append(" or ( RuTask.positionId='" + positionId + "' and RuTask.userId is null))");
		}

		if ("TeleTask".equals(queryDefinition.getQueryName())) {// 催收任务查询,采用SQL的查询方式
			String tmpStr = conditionBuffer.toString();
			tmpStr = tmpStr.replaceAll(".positionId", ".position_Id");
			tmpStr = tmpStr.replaceAll(".userId", ".user_Id");

			queryDefinition.setConditionExpression(condition + tmpStr);
		} else {
			queryDefinition.setConditionExpression(condition + conditionBuffer.toString());
		}
	}

	/**
	 * 修改案件信息中的 车架号、车牌号、发动机号
	 * 
	 * @param carInfo
	 * @return
	 */
	public boolean saveCaseSum(CarInfo carInfo) {
		boolean result = false;
		try {
			// 更新 车架号、车牌号、发动机号 到caseSum中
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, carInfo.getCaseId());
			if (caseSum != null) {
				caseSum.setVinNbr(carInfo.getVinNbr());// 车架
				caseSum.setVehicleRegNbr(carInfo.getVehicleNo());// 车牌号
				caseSum.setEngineNo(carInfo.getEngineNo());// 发动机号
				HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
			}
			result = true;
		} catch (Exception e) {
			e.printStackTrace();
			result = false;
		}

		return result;
	}

	public ListOrderedMap getCaseInfo(String contractNo) {
		SQL sqlStr = SQL.begin().sql(" SELECT CASE_ID,CONTRACT_NO FROM CM_CASE_SUM WHERE CONTRACT_NO =?", contractNo).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		for (Iterator it = sqlResultList.iterator(); it.hasNext();) {
			map = (ListOrderedMap) it.next();
		}
		return map;
	}

	private Map<String, Object> parseFile(File file) throws FileNotFoundException, IOException, NumberFormatException, ParseException {
		Map<String, Object> resMap = new HashMap<String, Object>();
		boolean isSuccess = false;// 是否成功
		List<String> errorList = new ArrayList<String>();// 错误结果列表

		List<Map<String, Object>> carInfoList = new ArrayList<Map<String, Object>>();// 车辆信息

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

		Sheet carInfoSheet = book.getSheetAt(0);// 车辆信息

		// 处理车辆信息
		int carInfoRowCount = carInfoSheet.getPhysicalNumberOfRows();
		HashMap<String, Object> dataMap = null;
		for (int i = 1; i < carInfoRowCount; i++) {
			try {
				Row row = carInfoSheet.getRow(i);

				if (row.getCell(0) == null) {
					continue;
				}
				dataMap = new HashMap<String, Object>();
				dataMap.put("contractNo", getString(row.getCell(0), 20, "合同号"));
				dataMap.put("carLicNo", getString(row.getCell(1), 60, "车牌信息"));
				dataMap.put("vinNo", getString(row.getCell(2), 60, "车架号"));
				dataMap.put("engineNo", getString(row.getCell(3), 60, "发动机号"));

				carInfoList.add(dataMap);
				isSuccess = true;
			} catch (Exception e) {
				System.out.println(("行:" + (i + 1) + " 出错原因：" + e.getMessage() + "\n").getBytes());
				e.printStackTrace();

				String errorStr = "行:" + (i + 1) + " 出错原因：" + e.getMessage() + "";
				errorList.add(errorStr);

				isSuccess = false;
			}
		}

		if (input != null) {
			input.close();
		}

		resMap.put("carInfoList", carInfoList);
		resMap.put("errorList", errorList);
		resMap.put("isSuccess", isSuccess);

		return resMap;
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
			if (e.getMessage().startsWith("You cannot get a string value from an error cell"))
				return null;
			// else throw e;
		}
		return null;
	}

	public Date getDate(Cell cell) throws Exception {
		Date date = null;
		if (cell == null)
			return null;
		String value = getString(cell);
		if (value == null || value.trim().length() == 0) {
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
				// out.write(("行:" + rowNum +"  日期值格式不对:" + value
				// +"\n").getBytes());
			}
			return date;
		}
	}

	public String getString(Cell cell, int maxLength, String fieldName) throws Exception, IOException {
		String rs = null;

		if (cell == null) {
			// out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return rs;
		}

		try {
			rs = getString(cell).trim();
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (rs == null || "".equals(rs)) {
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

	private int calclDb2Len(String content) {

		if (content == null)
			return 0;
		int len1 = (content.getBytes()).length;
		int len2 = content.length();
		return (2 * len1 - len2);
	}

	public String getUniqSeqNum(String value) throws Exception {
		if (value.indexOf("Y") == -1 && value.indexOf("E") == -1 && value.indexOf("S") == -1) {
			// out.write(("行:" + rowNum +" 手别值不正确:" + value+
			// " 必须包含Y,E,S其中一个\n").getBytes());
		}
		if (value.indexOf("Y") != -1) {
			return "1";
		}
		if (value.indexOf("E") != -1) {
			return "2";
		}
		if (value.indexOf("S") != -1) {
			return "3";
		}
		return value;

	}

	public BigDecimal getBigDecimal(Cell cell) throws IOException {

		String value = null;
		try {
			if (cell == null)
				return null;
			if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
				return (new BigDecimal(cell.getNumericCellValue())).setScale(2, BigDecimal.ROUND_HALF_UP);
			} else {
				value = cell.getStringCellValue();
				if (value == null || value.trim().length() == 0)
					return null;

				return new BigDecimal(value.trim()).setScale(2, BigDecimal.ROUND_HALF_UP);
			}
		} catch (RuntimeException e) {
			// out.write(("行:" + rowNum +" 金额格式不对:" +value + "\n").getBytes());
			e.printStackTrace();
			return null;
		}

	}

	private String getCurrency(Cell cell) throws Exception {
		String value = getString(cell);
		if (value == null) {
			// out.write(("行:" + rowNum +" 币别值为空\n").getBytes());
			return null;
		}
		if (value.trim().toUpperCase().indexOf("RMB") != -1)
			return "156";
		if (value.trim().toUpperCase().indexOf("HKD") != -1)
			return "110";
		if (value.trim().toUpperCase().indexOf("US") != -1)
			return "840";

		// out.write(("行:" + rowNum +" 币别值非法:" + value.trim()
		// +"\n").getBytes());
		return value;
	}

	public String getEnumId(List enumData, String userInfo) {
		if (enumData == null || enumData.isEmpty())
			return null;
		int i, n = enumData.size();
		for (i = 0; i < n; i++) {
			Map item = (Map) enumData.get(i);
			Object itemValue = item.get("value");
			if (itemValue.equals(userInfo)) {
				Object id = item.get("id");
				if (id != null)
					return id.toString();
				else
					return null;
			}
		}
		return null;
	}

	CellStyle titleStyle = null;
	CellStyle conditionStyle = null;
	CellStyle resultStyle = null;

	public ByteArrayOutputStream export(String[] caseIds) throws IOException {

		HSSFWorkbook book = new HSSFWorkbook();

		titleStyle = book.createCellStyle();
		titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
		titleStyle.setFillForegroundColor(HSSFColor.YELLOW.index);

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		int i = 0;
		List rsList = getContratList(caseIds);
		HSSFSheet sheet = book.createSheet("合同信息");
		generateContractSheet(sheet, rsList);

		List connectList = getConnectInfoList(caseIds);
		HSSFSheet sheet2 = book.createSheet("联系人信息");
		generateConnectSheet(sheet2, connectList);

		book.write(out);
		out.flush();
		return out;
	}

	private void generateContractSheet(HSSFSheet sheet, List rsList) {
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		// 创建表头
		HSSFRow hssfRow = sheet.createRow((short) 0);
		HSSFCell cell0 = hssfRow.createCell((short) seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell0.setCellValue(new HSSFRichTextString("合同号"));

		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString("逾期天数"));

		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString("贷款金额"));

		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString("首付款"));

		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString("当期期数"));

		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString("贷款发放日"));

		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString("贷款期限"));

		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString("未到期本金"));

		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell8.setCellValue(new HSSFRichTextString("逾期利息"));

		HSSFCell cell9 = hssfRow.createCell((short) seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell9.setCellValue(new HSSFRichTextString("罚息"));

		HSSFCell cell10 = hssfRow.createCell((short) seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell10.setCellValue(new HSSFRichTextString("其他费用"));

		HSSFCell cell11 = hssfRow.createCell((short) seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell11.setCellValue(new HSSFRichTextString("逾期应收款项(RMB)"));

		HSSFCell cell12 = hssfRow.createCell((short) seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12.setCellValue(new HSSFRichTextString("全部应收款项(RMB)"));

		HSSFCell cell13 = hssfRow.createCell((short) seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell13.setCellValue(new HSSFRichTextString("省"));

		HSSFCell cell14 = hssfRow.createCell((short) seq++);
		cell14.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell14.setCellValue(new HSSFRichTextString("城市"));

		HSSFCell cell15 = hssfRow.createCell((short) seq++);
		cell15.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15.setCellValue(new HSSFRichTextString("车牌号"));

		HSSFCell cell16 = hssfRow.createCell((short) seq++);
		cell16.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell16.setCellValue(new HSSFRichTextString("车型"));

		HSSFCell cell17 = hssfRow.createCell((short) seq++);
		cell17.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell17.setCellValue(new HSSFRichTextString("车架号"));

		HSSFCell cell18 = hssfRow.createCell((short) seq++);
		cell18.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell18.setCellValue(new HSSFRichTextString("经销商名称"));

		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateContractRow(hssfRow, cCell);
		}

	}

	private void generateContractRow(HSSFRow hssfRow, ListOrderedMap rsMap) {

		int seq = 0;
		HSSFCell cell0 = hssfRow.createCell((short) seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell0.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_NO"))));

		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell1.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OVERDUE_DD"))));

		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("FINANCED_AMT"))));

		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell3.setCellValue(new HSSFRichTextString(getCashDeposit(rsMap.get("FINANCED_AMT"), rsMap.get("CASH_DEPOSIT_PCT"))));

		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CURR_RENTAL_ID"))));

		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell5.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_START_DATE"))));

		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell6.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_END_DATE"))));

		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell7.setCellValue(new HSSFRichTextString(object2String(rsMap.get("UNDUE_PRINCIPAL_AMT"))));

		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell8.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OD_INTEREST_AMT"))));

		HSSFCell cell9 = hssfRow.createCell((short) seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell9.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OD_PENALTY_AMT"))));

		HSSFCell cell10 = hssfRow.createCell((short) seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell10.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OD_CHARGE_AMT"))));

		HSSFCell cell11 = hssfRow.createCell((short) seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell11.setCellValue(new HSSFRichTextString(object2String(rsMap.get("TOTAL_OD_AMT"))));

		HSSFCell cell12 = hssfRow.createCell((short) seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell12.setCellValue(new HSSFRichTextString(object2String(rsMap.get("RESIDUAL_TOTAL_AMT"))));

		HSSFCell cell13 = hssfRow.createCell((short) seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell13.setCellValue(new HSSFRichTextString(object2String(rsMap.get("STATE_NME"))));

		HSSFCell cell14 = hssfRow.createCell((short) seq++);
		cell14.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell14.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CITY_NME"))));

		HSSFCell cell15 = hssfRow.createCell((short) seq++);
		cell15.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell15.setCellValue(new HSSFRichTextString(object2String(rsMap.get("VEHICLE_REG_NBR"))));

		HSSFCell cell16 = hssfRow.createCell((short) seq++);
		cell16.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell16.setCellValue(new HSSFRichTextString(object2String(rsMap.get("ASSET_MODEL_DSC"))));

		HSSFCell cell17 = hssfRow.createCell((short) seq++);
		cell17.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell17.setCellValue(new HSSFRichTextString(object2String(rsMap.get("VIN_NBR"))));

		HSSFCell cell18 = hssfRow.createCell((short) seq++);
		cell18.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell18.setCellValue(new HSSFRichTextString(object2String(rsMap.get("DEALER_NME"))));
	}

	private void generateConnectSheet(HSSFSheet sheet, List rsList) {
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		// 创建表头
		HSSFRow hssfRow = sheet.createRow((short) 0);
		HSSFCell cell0 = hssfRow.createCell((short) seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell0.setCellValue(new HSSFRichTextString("合同号"));

		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString("联系人类型"));

		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString("姓名"));

		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString("身份证号"));

		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString("手机号码"));

		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString("办公电话"));

		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString("家庭电话"));

		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString("催收电话"));

		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell8.setCellValue(new HSSFRichTextString("其他电话"));

		HSSFCell cell9 = hssfRow.createCell((short) seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell9.setCellValue(new HSSFRichTextString("家庭地址"));

		HSSFCell cell10 = hssfRow.createCell((short) seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell10.setCellValue(new HSSFRichTextString("Mailing地址"));

		HSSFCell cell11 = hssfRow.createCell((short) seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell11.setCellValue(new HSSFRichTextString("办公地址"));

		HSSFCell cell12 = hssfRow.createCell((short) seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12.setCellValue(new HSSFRichTextString("户口地址"));

		HSSFCell cell13 = hssfRow.createCell((short) seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell13.setCellValue(new HSSFRichTextString("其他地址"));

		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateConnectRow(hssfRow, cCell);
		}
	}

	private void generateConnectRow(HSSFRow hssfRow, ListOrderedMap rsMap) {

		int seq = 0;
		HSSFCell cell0 = hssfRow.createCell((short) seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell0.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_NO"))));

		HSSFCell cell1 = hssfRow.createCell((short) seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell1.setCellValue(new HSSFRichTextString(convertRoleType(rsMap.get("ROLE_CDE"))));

		HSSFCell cell2 = hssfRow.createCell((short) seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("BUSINESS_PARTNER_NME"))));

		HSSFCell cell3 = hssfRow.createCell((short) seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell3.setCellValue(new HSSFRichTextString(object2String(rsMap.get("BUSINESS_PARTNER_NBR"))));

		HSSFCell cell4 = hssfRow.createCell((short) seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_SHOUJI"))));

		HSSFCell cell5 = hssfRow.createCell((short) seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell5.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_BANGONG"))));

		HSSFCell cell6 = hssfRow.createCell((short) seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell6.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_JIATING"))));

		HSSFCell cell7 = hssfRow.createCell((short) seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell7.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_CUISHOU"))));

		HSSFCell cell8 = hssfRow.createCell((short) seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell8.setCellValue(new HSSFRichTextString(object2String(rsMap.get("P_QITA"))));

		HSSFCell cell9 = hssfRow.createCell((short) seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell9.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_JIATING"))));

		HSSFCell cell10 = hssfRow.createCell((short) seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell10.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_MAIL"))));

		HSSFCell cell11 = hssfRow.createCell((short) seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell11.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_BANGONG"))));

		HSSFCell cell12 = hssfRow.createCell((short) seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell12.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_HUKOU"))));

		HSSFCell cell13 = hssfRow.createCell((short) seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		// cell.setEncoding(HSSFWorkbook.ENCODING_UTF_16);
		cell13.setCellValue(new HSSFRichTextString(object2String(rsMap.get("A_QITA"))));

	}

	private String replace(String value) {
		if (value == null)
			return "";
		if (value.startsWith("&lt;"))
			return value.replaceAll("&lt;", "<");
		else if (value.startsWith("&gt;"))
			return value.replaceAll("&gt;", ">");
		return value;
	}

	private String object2String(Object o) {
		return o != null ? o.toString() : null;
	}

	private String convertRoleType(Object o) {
		String roleCode = object2String(o).trim();
		if ("00003".equals(roleCode)) {
			return "贷款人";
		} else if ("00004".equals(roleCode)) {
			return "共同借款人";
		} else if ("00005".equals(roleCode)) {
			return "担保人";
		}
		return null;
	}

	private static class RuleComparator implements Comparator {
		public int compare(Object o1, Object o2) {
			return (new Integer(((ISortAble) o1).getSeq())).compareTo(new Integer(((ISortAble) o2).getSeq()));
		}
	}

	public String getCashDeposit(Object all, Object percent) {
		Double allAmt = all != null ? new Double(all.toString()) : 0;
		Double pcent = percent != null ? new Double(percent.toString()) : 0;
		return new Double(allAmt * pcent * 0.01).toString();
	}

	public List getContratList(String[] caseIds) {
		SQL sqlStr = SQL.begin().sql("SELECT CONTRACT_NO,OVERDUE_DD,FINANCED_AMT,CASH_DEPOSIT_PCT,CURR_RENTAL_ID,CONTRACT_START_DATE,")
				.sql(" CONTRACT_END_DATE,UNDUE_PRINCIPAL_AMT,OD_INTEREST_AMT,OD_PENALTY_AMT,OD_CHARGE_AMT,TOTAL_OD_AMT,RESIDUAL_TOTAL_AMT,")
				.sql(" STATE_NME,CITY_NME,VEHICLE_REG_NBR,ASSET_MODEL_DSC,VIN_NBR,DEALER_NME ").sql(" FROM CM_CASE_SUM WHERE CASE_ID ").in(caseIds).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}

	public List getConnectInfoList(String[] caseIds) {
		SQL sqlStr = SQL.begin().sql("SELECT A1.BUSINESS_PARTNER_NME,A1.BUSINESS_PARTNER_NBR,A1.BUSINESS_PARTNER_ID,A1.ROLE_CDE,A1.CONTRACT_NO,A2.P_SHOUJI,")
				.sql(" A2.P_BANGONG,A2.P_JIATING,A2.P_CUISHOU,A2.P_QITA,A3.A_JIATING,A3.A_MAIL,A3.A_BANGONG,A3.A_HUKOU,A3.A_QITA FROM (")
				.sql(" SELECT BM.BUSINESS_PARTNER_NME,BM.BUSINESS_PARTNER_NBR,CC.* FROM BP_MAIN BM, (")
				.sql(" SELECT CB.BUSINESS_PARTNER_ID,CB.ROLE_CDE,CCS.CONTRACT_NO FROM CONTRACT_BP CB,CM_CASE_SUM CCS ")
				.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
				.sql(" ) CC WHERE BM.BUSINESS_PARTNER_ID = CC.BUSINESS_PARTNER_ID ) A1,").sql(" (select business_partner_id,")
				.sql(" max(decode(phone_type_cde,'00003',phone_nbr,null)) as P_SHOUJI,").sql(" max(decode(phone_type_cde,'00001',phone_nbr,null)) as P_BANGONG,")
				.sql(" max(decode(phone_type_cde,'00002',phone_nbr,null)) as P_JIATING,").sql(" max(decode(phone_type_cde,'00008',phone_nbr,null)) as P_CUISHOU,")
				.sql(" max(decode(phone_type_cde,'00009',phone_nbr,null)) as P_QITA")
				.sql(" from BP_PHONE where phone_type_cde in ('00003','00001','00002','00008','00009') and business_partner_id IN ")
				.sql(" (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CASE_SUM CCS ")
				.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
				.sql(" ) group by business_partner_id) A2,(select business_partner_id,").sql(" max(decode(address_type_cde,'00002',building_nme,null)) as A_JIATING,")
				.sql(" max(decode(address_type_cde,'00001',building_nme,null)) as A_MAIL,").sql(" max(decode(address_type_cde,'00003',building_nme,null)) as A_BANGONG,")
				.sql(" max(decode(address_type_cde,'00006',building_nme,null)) as A_HUKOU,").sql(" max(decode(address_type_cde,'00007',building_nme,null)) as A_QITA")
				.sql(" from BP_ADDRESS where address_type_cde in ('00002','00001','00003','00006','00007') and ")
				.sql("  business_partner_id IN (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CASE_SUM CCS ")
				.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(caseIds)
				.sql(" ) group by business_partner_id) A3 WHERE A1.BUSINESS_PARTNER_ID = A2.BUSINESS_PARTNER_ID AND ").sql(" A2.BUSINESS_PARTNER_ID = A3.BUSINESS_PARTNER_ID")
				.end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}

	public String getFirstLetterCaption(String str) {
		str = str.replaceFirst(str.substring(0, 1), str.substring(0, 1).toUpperCase());
		return str;
	}
}
