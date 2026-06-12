package net.atos.wcs.carInfo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import net.atos.wcs.entity.carInfo.CarInfo;
import net.atos.wcs.entity.carInfo.CarInfoMain;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.outsorc.web.OutImportExportWebAction;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.repossession.web.PageModel;
import net.atos.wcs.task.helper.TaskQueryHandler;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.service.QueryService;

import com.oreilly.servlet.MultipartRequest;

/**
 * 车辆信息管理WebAction
 * 
 * @author Challenger 20150428
 * 
 */
public class CarInfoWebAction extends DaoWebAction {
	private QueryService queryService;

	/**
	 * 不做任务操作直接跳转到成功页面
	 * 
	 * @return
	 */
	public Object actNone() {
		return success();
	}

	/**
	 * 得到车辆信息记录
	 * 
	 * @return
	 */
	public Object actViewCarInfoList() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		SQL sql = new SQL("from CarInfo where createTime is not null and caseId = '" + caseId + "' order by createTime desc");
		List<CarInfo> carInfoList = super.findPartByHQL(sql, 0, 3);

		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("carInfoList", carInfoList);

		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		
		CarInfoMain carInfoMain = RepossHelper.getInstance().getCarInfoMainByContractNo(caseId, null);
		//(CarInfoMain) HibernateTemplateEx.getInstance().get(CarInfoMain.class, caseId);
		this.setTransientVar("caseSum", caseSum);
		this.setTransientVar("contractNo", caseSum.getContractNo());
		String contractId = caseSum.getContractId().toString();
		this.setTransientVar("contractId", contractId);
		this.setTransientVar("carInfoMain", carInfoMain);
		return success();
	}

	/**
	 * 添加车辆信息
	 * 
	 * @return
	 */
	public Object actAddCarInfo() {
		String carInfoId = request("carInfoId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String vehicleNo = request("vehicleNo").stringValue();
		String carColor = request("carColor").stringValue();
		String isStrawbuyer = request("isStrawbuyer").stringValue();
		String isGps = request("isGps").stringValue();
		String vinNbr = request("vinNbr").stringValue();
		String engineNo = request("engineNo").stringValue();
		String assetModelDsc = request("assetModelDsc").stringValue();
		String carYear = request("carYear").stringValue();
		String isReposs = request("isReposs").stringValue();
		String repossPerson = request("repossPerson").stringValue();
		String isSell = request("isSell").stringValue();
		String beforeRepossStatus = request("beforeRepossStatus").stringValue();
		String carLocation = request("carLocation").stringValue();
		String carAppearance = request("carAppearance").stringValue();
		String carStatus = request("carStatus").stringValue();
		String carStatusInfo = request("carStatusInfo").stringValue();
		String carControlman = request("carControlman").stringValue();
		String carControlmanRel = request("carControlmanRel").stringValue();
		String carControlmanPhone = request("carControlmanPhone").stringValue();
		String carControlmanName = request("carControlmanName").stringValue();
		String carControlmanAddr = request("carControlmanAddr").stringValue();
		String drivingDistance = request("drivingDistance").stringValue();
		double drivingDistanceD = 0d;

		if (drivingDistance != null && !"".equals(drivingDistance)) {
			drivingDistanceD = Double.parseDouble(drivingDistance);
		} else {
			drivingDistanceD = Double.parseDouble("0");
		}
		CarInfo carInfo = new CarInfo();
		if (carInfoId != null && !"".equals(carInfoId)) {
			carInfo = (CarInfo) HibernateTemplateEx.getInstance().get(CarInfo.class, carInfoId);
		}
		carInfo.setId(carInfoId);
		carInfo.setCaseId(caseId);
		carInfo.setContractNo(contractNo);
		carInfo.setVehicleNo(vehicleNo);
		carInfo.setCarColor(carColor);
		carInfo.setIsStrawbuyer(isStrawbuyer);
		carInfo.setIsGps(isGps);
		carInfo.setVinNbr(vinNbr);
		carInfo.setEngineNo(engineNo);
		carInfo.setAssetModelDsc(assetModelDsc);
		carInfo.setCarYear(carYear);
		carInfo.setIsReposs(isReposs);
		carInfo.setRepossPerson(repossPerson);
		carInfo.setIsSell(isSell);
		carInfo.setBeforeRepossStatus(beforeRepossStatus);
		carInfo.setCarLocation(carLocation);
		carInfo.setCarAppearance(carAppearance);
		carInfo.setCarStatus(carStatus);
		carInfo.setCarStatusInfo(carStatusInfo);
		carInfo.setCarControlman(carControlman);
		carInfo.setCarControlmanRel(carControlmanRel);
		carInfo.setCarControlmanPhone(carControlmanPhone);
		carInfo.setCarControlmanName(carControlmanName);
		carInfo.setCarControlmanAddr(carControlmanAddr);
		carInfo.setDrivingDistance(drivingDistanceD);

		HibernateTemplateEx.getInstance().saveOrUpdate(carInfo);

		// 同步更新CaseSum信息
		 CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		 caseSum.setVehicleRegNbr(vehicleNo);
		 caseSum.setVinNbr(vinNbr);
		 caseSum.setAssetModelDsc(assetModelDsc);
		 caseSum.setEngineNo(engineNo);
		 HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);

		// 保存车辆主信息
		CarInfoMain carInfoMain = new CarInfoMain(caseSum,carColor);
		HibernateTemplateEx.getInstance().saveOrUpdate(carInfoMain);

		HibernateTemplateEx.getInstance().flush();
		return actViewCarInfoList();
	}

	/**
	 * 删除车辆信息
	 * 
	 * @return
	 */
	public Object actDelCarInfo() {
		String carInfoId = request("carInfoId").stringValue();

		CarInfo carInfo = new CarInfo();
		carInfo.setId(carInfoId);

		super.entityDao.deleteEntity(carInfo);
		return success();
	}

	public Object actPreImport() {
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		String type = this.request("type").stringValue();
		String queryType = this.request("queryType").stringValue();
		
		this.setTransientVar("taskCategoryId", taskCategoryId);
		this.setTransientVar("type", type);
		this.setTransientVar("queryType", queryType);
		
		return finish();
	}

	public Object actImportCollection() throws IOException {
		String currentUserId = this.getUserId();// 当前用户
		String positionId = this.getPositionId();
		String path = AttachmentHandler.getInstance().getAttachmentPath("collection");
		String fileName = "Tmp_CarInfoImportFile";
		// AttachmentHandler.getInstance().getAttachmentName("", "", "");
		File atmtFile = null;
		try {
			atmtFile = this.saveUploadFile(path, "file1", fileName);//
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		List<String> errStrList = new ArrayList<String>();
		boolean isSuccess = false;

		try {
			String taskCategoryId = this.request("taskCategoryId").stringValue();
			String type = this.request("type").stringValue();
			String queryType = this.request("queryType").stringValue();//判断那个入口进入车辆信息导入的，任务处理列表进入车辆信息导入，值“tasklist”,外包专员案件处理进入车辆信息导入，值为‘caselist’
			
			errStrList = CarInfoImportHandler.getInstance().importCollection(atmtFile, currentUserId, positionId, queryService,taskCategoryId,type,queryType,false);//
		} catch (NumberFormatException e) {
			e.printStackTrace();
			errStrList.add(e.getMessage());
		} catch (ParseException e) {
			e.printStackTrace();
			errStrList.add(e.getMessage());
		}

		if (errStrList != null && errStrList.size() > 0) {
			errStrList.add(0, "导入失败,以下为详细说明：");
			isSuccess = false;
		} else {
			errStrList.add("导入成功！");
			isSuccess = true;
		}
		setTransientVar("errStr", errStrList);
		setTransientVar("isSuccess", isSuccess);
		return actPreImport();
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

	/**
	 * 下载模板
	 * 
	 * @return
	 * @throws IOException
	 */
	public Object actDownloadTemp() throws IOException {
		String fileName = "CarInfoImportTemplate.xls";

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

	public QueryService getQueryService() {
		return queryService;
	}

	public void setQueryService(QueryService queryService) {
		this.queryService = queryService;
	}

	/**
	 * 得到导出列表
	 * 
	 * @return
	 */
	public Object actQueryExportList() {
		SQL sqlList = SQL
				.begin()
				.sql("select t2.CASE_ID,t2.CONTRACT_ID,t2.STATE_NME,t2.CITY_NME, ")
				.sql("t2.BUSINESS_PARTNER_NME,t2.CONTRACT_NO,t2.OVERDUE_DD,t2.RESIDUAL_TOTAL_AMT,t1.IS_SEAL,t1.PARKING_LOCATION,t1.CAR_STYLE,t1.VEHICLE_REG_NBR, t1.HANDOVER_WISH, t1.IS_BUYBACK,t3.region_name,t4.user_id from bd_reposs_entry t1 ")
				.sql("left join cm_case_sum t2 on t1.case_id=t2.case_id ").sql("left join CT_REGION t3 on t2.REGION_CDE=t3.REGION_CODE ")
				.sql("left join BD_REPOSS_PROCESS t4 on t1.CASE_ID=t4.CASE_ID ").end();

		String isBuyBack = request("isBuyBack").stringValue();
		if (isBuyBack != null && !isBuyBack.equals("")) {
			sqlList = SQL.begin().sql(sqlList).sql(" where t1.IS_BUYBACK=?", isBuyBack).end();
		}

		sqlList = SQL.begin().sql(sqlList).sql(" order by t1.IS_BUYBACK,t2.contract_no ").end();

		PageModel pageModel = new PageModel(JdbcTemplateEx.getInstance(), sqlList);
		int pageNo = request("moveToPage").intValue();
		List repossList = pageModel.fetchPage(pageNo);

		this.setTransientVar("repossList", repossList);
		this.setTransientVar("isBuyBack", isBuyBack);
		this.setTransientVar("pageModel", pageModel);

		return success();
	}

	/**
	 * 导出车辆信息2Excel
	 * 
	 * @return
	 */
	public Object actExportCarList() {
		String[] contractNos = request("carExportCB").stringArrayValue();
		String expType = request("expType").stringValue();
		if("1".equals(expType)){//导出全部时
			contractNos = null;
		}
		
		String positionId = this.getPositionId();// 岗位ID

		ByteArrayOutputStream out;
		try {
			out = export(contractNos, positionId);
			ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
			downLoadFileToPC(in, "car_information_export.xls");

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return success();
	}
	/**
	 * 导出车辆信息2Excel
	 * 
	 * @return
	 */
	public Object actSMEExportCarList() {
		String[] caseIds = request("carExportCB").stringArrayValue();
		List<String> contractNos = new ArrayList<String>();
		for (int i = 0; i < caseIds.length; i++) {
			SQL sql = SQL.begin().sql("SELECT contract_no from CM_CONTRACT_SUM where case_id=? ", caseIds
					[i]).end();
			List list = JdbcTemplateEx.getInstance().find(sql);
			for (int j = 0; j < list.size(); j++) {
				Map<?, ?> map = (Map<?, ?>) list.get(j);
				contractNos.add((String) map.get("contract_no"));
			}
			
		}
		String expType = request("expType").stringValue();
		if("1".equals(expType)){//导出全部时
			contractNos = null;
		}

		String positionId = this.getPositionId();// 岗位ID

		ByteArrayOutputStream out;
		try {
			out = export(contractNos.toArray(new String[contractNos.size()]), positionId);
			ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
			downLoadFileToPC(in, "car_information_export.xls");

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return success();
	}

	public ByteArrayOutputStream export(String[] contractNos, String positionId) throws IOException {
		HSSFWorkbook book = new HSSFWorkbook();

		CellStyle titleStyle = book.createCellStyle();
		titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
		titleStyle.setFillForegroundColor(HSSFColor.YELLOW.index);

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		int i = 0;
		List rsList = getCarInfoList(contractNos);
		HSSFSheet sheet = book.createSheet("车辆信息");
		generateCarSheet(sheet, rsList, positionId);

		book.write(out);
		out.flush();
		return out;
	}

	public List getCarInfoList(String[] contractNos) {
		 //通过无条件任务查询获取当前用户当前岗位所有任务
	   	 boolean iscsuser = TaskQueryHandler.ISCSuser(this.getPositionId());
	   	 SqlBuilder sqlBuilder  = SQL.begin().sql("select t1.CASE_ID, "+
	   	 				" max(t2.CONTRACT_ID) CONTRACT_ID,max(t2.STATE_NME) STATE_NME,max(t2.CITY_NME) CITY_NME, " +
	   	 				" max(t2.BUSINESS_PARTNER_NME) BUSINESS_PARTNER_NME,max(t2.CONTRACT_NO)CONTRACT_NO,max(t2.OVERDUE_DD)OVERDUE_DD,max(t2.RESIDUAL_TOTAL_AMT)RESIDUAL_TOTAL_AMT, " +
	   	 				" max(t1.IS_SEAL)IS_SEAL,max(t1.PARKING_LOCATION)PARKING_LOCATION,max(am.asset_dsc||'  '||abc.asset_brand_dsc) as CAR_STYLE,max(t2.VEHICLE_REG_NBR)VEHICLE_REG_NBR,"
	   	 				+ " max(t1.HANDOVER_WISH)HANDOVER_WISH,max(t1.IS_BUYBACK)IS_BUYBACK,max(t3.region_name)region_name,max(t4.user_id)user_id,"
	   	 				+ " max(t2.VIN_NBR)VIN_NBR, max(t1.ENTRY_DATE)ENTRY_DATE, (select vit2.engine_nbr from contract_asset cat1 left join vehicle_information vit2 on cat1.asset_id=vit2.asset_id where cat1.CONTRACT_ID=t2.contract_id and rownum <=1)ENGINE_NO,max(bdd.dealer_name)dealer_name,max(t2.OUTPUT_DATE)OUTPUT_DATE" +
	   	 				" from  bd_reposs_entry t1 ")
	   	 		.sql(" left join cm_case_sum t2 on t1.case_id=t2.case_id ")
				.sql(" left join CT_REGION t3 on t2.REGION_CDE=t3.REGION_CODE ")
				.sql("left join BD_REPOSS_PROCESS t4 on t1.CASE_ID=t4.CASE_ID "
			 			+ " left join contract contract on contract.contract_id = t2.contract_id "
			 			+ " left join bd_dealer bdd on bdd.dealer_id = contract.bp_dealer_id ")
			 	.sql("left join contract_asset ca on ca.contract_id=t2.contract_id ")
 				.sql("left join asset_main am on am.asset_id=ca.asset_id ")
 				.sql("left join vehicle_information vi on vi.asset_id=ca.asset_id ")
 				.sql("left join asset_brand_code abc on abc.asset_brand_cde=vi.asset_brand_cde ");

	   	//join 关联任务
    	 sqlBuilder=RepossHelper.getInstance().getSqlBuilder(this.getPositionId(), this.getUserId(), sqlBuilder);
    	 
	   	 String isBuyBack = request("isBuyBack").stringValue();
	   	 if(isBuyBack!=null && !isBuyBack.equals("")){
	   		 sqlBuilder.sql(" and t1.IS_BUYBACK=?", isBuyBack).end();
	   	 }
		if (contractNos != null && !"".equals(contractNos) && contractNos.length >0) {// 选择了合同
			StringBuffer sbStr = new StringBuffer();
			sbStr.append(" and t2.contract_no in(");
			for (String contractNo : contractNos) {
				sbStr.append("'");
				sbStr.append(contractNo);
				sbStr.append("',");
			}
			String sqlStr = sbStr.substring(0, sbStr.length() - 1);

			sqlBuilder.sql(sqlStr + ")").end();
		} else {// 导出全部
			sqlBuilder.sql(" and 1=1 ").end();
		}

		sqlBuilder.sql(" GROUP BY t1.case_id,t2.contract_no,t2.contract_id ").end();
		sqlBuilder.sql(" order by t2.contract_no ").end();

		return JdbcTemplateEx.getInstance().find(sqlBuilder.end());
	}

	public void generateCarSheet(HSSFSheet sheet, List rsList, String positionId) {
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		// 创建表头
		String[] sheetList = { "合同号", "客户", "车型", "车架号", "发动机号", "车牌号", "收车信息录入时间", "售出经销店", "客户结清日期", "省份", "城市", "是否竞价", "放车地点" };
		HSSFRow hssfRow = sheet.createRow((short) 0);

		int len = sheetList.length - 1;
		if (TaskQueryHandler.ISReposUser(positionId)) {// 车辆处理专员:GAC1020500
			len = sheetList.length;
		}
		for (int i = 0; i < len; i++) {
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(sheetList[i]));
		}
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateCarRow(hssfRow, cCell, positionId);
		}
	}

	private void generateCarRow(HSSFRow hssfRow, ListOrderedMap rsMap, String positionId) {
		int seq = 0;
		String[] contentList = { "CONTRACT_NO", "BUSINESS_PARTNER_NME", "CAR_STYLE", "VIN_NBR", "ENGINE_NO", "VEHICLE_REG_NBR", "ENTRY_DATE", "DEALER_NAME", "OUTPUT_DATE",
				"STATE_NME", "CITY_NME", "是否竞价==", "PARKING_LOCATION" };

		int len = contentList.length - 1;
		if ("GAC1020500".equals(positionId)) {// 车辆处理专员:GAC1020500
			len = contentList.length;
		}

		for (int i = 0; i < len; i++) {
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get(contentList[i]))));
		}
	}

	private String object2String(Object o) {
		return o != null ? o.toString() : null;
	}

}
