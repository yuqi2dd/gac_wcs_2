package net.atos.wcs.dataMigration.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.ecs.html.Col;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.batch.collectionDataMigration.ImportCollectionDataMigrationJob;
import net.atos.wcs.batch.importjob.ImportDataJob;
import net.atos.wcs.entity.disposal.BdDisposalAssetType;
import net.atos.wcs.entity.disposaldetail.BdDisposalAssetDetail;
import net.atos.wcs.entity.lit.BdLitHis;
import net.atos.wcs.entity.outsourcing.BdOutsourcingReceivable;
import net.atos.wcs.entity.pboc.PbocQueryConditionInfo;
import net.atos.wcs.entity.pboc.PbocReturnInfo;
import net.atos.wcs.entity.proc.ProcessDef;
import net.atos.wcs.entity.repossession.BdOutsourcingRepossession;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.webservice.callPBOCWebService.CallPBOCWebService;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;
import workbench.functions.query.QueryDefinition;
import workbench.functions.user.services.UserHandler;

public class DataMigrationWebAction extends DaoWebAction {

	public Object actQuery() {
		// 初始化下拉列表值
		initSelectVal("", "");
		return success();
	}

	public Object actView() {
		initSelectVal("", "");
		return success();

	}

	public Object actLoadCollectionData() {
		ImportCollectionDataMigrationJob importDataJob = new ImportCollectionDataMigrationJob();
		try {
			importDataJob.importDataMigrationCollectionDataJob();
			System.out.println("CMS表数据迁移完毕!");
			String json = "[{result:'success'}]";
			this.setTransientVar("ajaxString", json);
		} catch (Exception e) {
			e.printStackTrace();
			String json = "[{result:'" + e.toString() + "'}]";
			this.setTransientVar("ajaxString", json);

		}
		return finish();
	}

	public Object actFileDataMigration() {
		try {
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							/*String resourcePath = WorkbenchConfig
									.getResourcePath();*/
							String resourcePath="D:";
							// 解析委外收款模板
							String path = resourcePath + File.separator
									+ "dataMigration" + File.separator
									+ "outsourcing" + File.separator
									+ "receivables" + File.separator;
							File f = new File(path); // 新建文件实例
							File[] list = f.listFiles(); /* 此处获取文件夹下的所有文件 */
							JdbcTemplateEx.getInstance().execute(
									"truncate table BD_OUTSOURCING_RECEIVABLE");
							for (int i = 0; i < list.length; i++) {
								ArrayList<BdOutsourcingReceivable> row = DataMigrationWebAction
										.readOutSourcingReceivableExcel(list[i]
												.getAbsolutePath());
								for (int j = 0; j < row.size(); j++) {
									HibernateTemplateEx.getInstance().save(
											row.get(j));
								}
							}
							// 解析委外收车模板
							String path1 = resourcePath + File.separator
									+ "dataMigration" + File.separator
									+ "outsourcing" + File.separator
									+ "repossession" + File.separator;
							File f1 = new File(path1); // 新建文件实例
							File[] list1 = f1.listFiles(); /* 此处获取文件夹下的所有文件 */
							JdbcTemplateEx
									.getInstance()
									.execute(
											"truncate table BD_OUTSOURCING_REPOSSESSION");
							for (int i = 0; i < list1.length; i++) {
								ArrayList<BdOutsourcingRepossession> row = DataMigrationWebAction
										.readOutSourcingRepossessionExcel(list1[i]
												.getAbsolutePath());
								for (int j = 0; j < row.size(); j++) {
									HibernateTemplateEx.getInstance().save(
											row.get(j));

								}
							}
							// 解析诉讼历史记录模板
							String path2 = resourcePath + File.separator
									+ "dataMigration" + File.separator
									+ "litgationHistory" + File.separator;
							File f2 = new File(path2); // 新建文件实例
							File[] list2 = f2.listFiles(); /* 此处获取文件夹下的所有文件 */
							JdbcTemplateEx.getInstance().execute(
									"truncate table BD_LIT_HIS");
							for (int i = 0; i < list2.length; i++) {
								ArrayList<BdLitHis> row = DataMigrationWebAction
										.readLitgationHisExcel(list2[i]
												.getAbsolutePath());
								for (int j = 0; j < row.size(); j++) {
									HibernateTemplateEx.getInstance().save(
											row.get(j));

								}
							}
							// 解析处置车辆情况分类模板
							String path3 = resourcePath + File.separator
									+ "dataMigration" + File.separator
									+ "disposal" + File.separator;
							File f3 = new File(path3); // 新建文件实例
							File[] list3 = f3.listFiles(); /* 此处获取文件夹下的所有文件 */
							JdbcTemplateEx.getInstance().execute(
									"truncate table BD_DISPOSAL_ASSET_TYPE");
							for (int i = 0; i < list3.length; i++) {
								ArrayList<BdDisposalAssetType> row = DataMigrationWebAction
										.readBdDisposalAssetTypeExcel(list3[i]
												.getAbsolutePath());
								for (int j = 0; j < row.size(); j++) {
									HibernateTemplateEx.getInstance().save(
											row.get(j));

								}
							}

							// 解析处置车辆详细信息模板

							String path4 = resourcePath + File.separator
									+ "dataMigration" + File.separator
									+ "disposalDetail" + File.separator;
							File f4 = new File(path4); // 新建文件实例
							File[] list4 = f4.listFiles(); /* 此处获取文件夹下的所有文件 */
							JdbcTemplateEx.getInstance().execute(
									"truncate table BD_DISPOSAL_ASSET_DETAIL");
							for (int i = 0; i < list4.length; i++) {
								ArrayList<BdDisposalAssetDetail> row = DataMigrationWebAction
										.readBdDisposalDetailExcel(list4[i]
												.getAbsolutePath());
								for (int j = 0; j < row.size(); j++) {
									HibernateTemplateEx.getInstance().save(
											row.get(j));

								}
							}
							return null;
						}
					});
			
			 //bd_disposal_asset_detail更新完毕后,更新cms历史收车标识
			SQL updateRepossion = SQL.begin().sql("update cm_case_sum  casesum set  casesum.reposs_status = 'Y'")
					.sql(",casesum.reposs_date = (select to_date(cmsdetail.repossessed_date,'yyyy/MM/dd') from  bd_disposal_asset_detail cmsdetail where casesum.contract_no = cmsdetail.contract_id)")
					.sql(" where exists  (select cmsdetail.contract_id  from  bd_disposal_asset_detail cmsdetail where casesum.contract_no = cmsdetail.contract_id and cmsdetail.repossessed_date is not null)")
					.end();
			JdbcTemplateEx.getInstance().update(updateRepossion.toString());
			
			String json = "[{result:'success'}]";
			this.setTransientVar("ajaxString", json);
		} catch (Exception e) {
			e.printStackTrace();
			String json = "[{result:'" + e.toString() + "'}]";
			this.setTransientVar("ajaxString", json);
		}
		return finish();
	}

	// 解析委外收款模板数据
	public static ArrayList<BdOutsourcingReceivable> readOutSourcingReceivableExcel(
			String fullPath) {
		ArrayList<BdOutsourcingReceivable> Row = new ArrayList<BdOutsourcingReceivable>();

		try {
			Workbook workBook = null;
			try {
				workBook = new XSSFWorkbook(fullPath);
			} catch (Exception ex) {
				workBook = new HSSFWorkbook(new FileInputStream(fullPath));
			}

			for (int numSheet = 0; numSheet < workBook.getNumberOfSheets(); numSheet++) {
				Sheet sheet = workBook.getSheetAt(numSheet);
				if (sheet == null) {
					continue;
				}
				// 循环行Row
				for (int rowNum = 3; rowNum <= sheet.getLastRowNum(); rowNum++) {
					Row row = sheet.getRow(rowNum);

					if (row == null || row.getLastCellNum() == -1) {
						continue;
					}
					BdOutsourcingReceivable sr = new BdOutsourcingReceivable();
					// 循环列Cell
					for (int cellNum = 0; cellNum <= row.getLastCellNum(); cellNum++) {
						Cell cell = row.getCell(cellNum);
						if (cell == null) {
							continue;
						}
						String cellValue = getValue(cell);
						if (cellNum == 0) {
							sr.setOutsourcingDate(cellValue==null?"":cellValue.trim().trim());
						} else if (cellNum == 1) {
							sr.setContractNumber(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 2) {
							sr.setCustomerName(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 3) {
							sr.setOutsourcingType(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 4) {
							sr.setOutsourcingAmount(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 5) {
							sr.setOcaName(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 6) {
							sr.setOccupation(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 7) {
							sr.setOverdueDays(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 8) {
							sr.setWhichHand(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 9) {
							sr.setVehicleIdentificationNumber(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 10) {
							sr.setCarColorOrContractNumber(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 11) {
							sr.setTerDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 12) {
							sr.setIsSend(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 13) {
							sr.setSevenDayReportDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 14) {
							sr.setSevenDayReportComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 15) {
							sr.setThirtyDayReportDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 16) {
							sr.setThirtyDayReportComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 17) {
							sr.setFourtyfiveDayReportDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 18) {
							sr.setFourtyfiveDayReportComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 19) {
							sr.setFourtyfiveDayAfterComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 20) {
							sr.setDueDte(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 21) {
							sr.setAmountCollected(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 22) {
							sr.setPaymentCollectedDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 23) {
							sr.setHowTimeCollectMoney(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 24) {
							sr.setCommissionRate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 25) {
							sr.setCommissionPaid(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 26) {
							sr.setFinalOutcome(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 27) {
							sr.setFollowStatus(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 28) {
							sr.setFollowName(cellValue==null?"":cellValue.trim());
						}
					}
					Row.add(sr);
				}
			}
		} catch (IOException e) {
			System.out.println("e:" + e);
		}

		return Row;
	}

	// 解析委外收车模板数据
	public static ArrayList<BdOutsourcingRepossession> readOutSourcingRepossessionExcel(
			String fullPath) {
		ArrayList<BdOutsourcingRepossession> Row = new ArrayList<BdOutsourcingRepossession>();

		try {
			Workbook workBook = null;
			try {
				workBook = new XSSFWorkbook(fullPath);
			} catch (Exception ex) {
				workBook = new HSSFWorkbook(new FileInputStream(fullPath));
			}

			for (int numSheet = 0; numSheet < workBook.getNumberOfSheets(); numSheet++) {
				Sheet sheet = workBook.getSheetAt(numSheet);
				if (sheet == null) {
					continue;
				}
				// 循环行Row
				for (int rowNum = 3; rowNum <= sheet.getLastRowNum(); rowNum++) {
					Row row = sheet.getRow(rowNum);

					if (row == null || row.getLastCellNum() == -1) {
						continue;
					}
					BdOutsourcingRepossession sr = new BdOutsourcingRepossession();
					// 循环列Cell
					for (int cellNum = 0; cellNum <= row.getLastCellNum(); cellNum++) {
						Cell cell = row.getCell(cellNum);
						if (cell == null) {
							continue;
						}
						String cellValue = getValue(cell);
						if (cellNum == 0) {
							sr.setOutsourcingDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 1) {
							sr.setContractNumber(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 2) {
							sr.setCustomerName(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 3) {
							sr.setOutsourcingType(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 4) {
							sr.setOutsourcingAmount(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 5) {
							sr.setOcaName(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 6) {
							sr.setOccupation(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 7) {
							sr.setOverdueDays(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 8) {
							sr.setWhichHand(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 9) {
							sr.setVehicleIdentificationNumber(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 10) {
							sr.setCarColorOrContractNumber(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 11) {
							sr.setTerDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 12) {
							sr.setRepossessionDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 13) {
							sr.setSevenDayReportDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 14) {
							sr.setSevenDayReportComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 15) {
							sr.setThirtyDayReportDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 16) {
							sr.setThirtyDayReportComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 17) {
							sr.setFourtyfiveDayReportDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 18) {
							sr.setFourtyfiveDayReportComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 19) {
							sr.setFourtyfiveDayAfterComment(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 20) {
							sr.setAmountCollected(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 21) {
							sr.setPaymentCollectedDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 22) {
							sr.setHowTimeCollectMoney(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 23) {
							sr.setCommissionRate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 24) {
							sr.setCommissionPaid(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 25) {
							sr.setPayDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 26) {
							sr.setRepossessionTime(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 27) {
							sr.setStorageAddress(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 28) {
							sr.setHandOverContact(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 29) {
							sr.setContactName(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 30) {
							sr.setKey(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 31) {
							sr.setRemark(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 32) {
							sr.setFollowStatus(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 33) {
							sr.setFollowName(cellValue==null?"":cellValue.trim());
						}
					}
					Row.add(sr);
				}
			}
		} catch (IOException e) {
			System.out.println("e:" + e);
		}

		return Row;
	}

	// 解析诉讼历史模板数据
	public static ArrayList<BdLitHis> readLitgationHisExcel(String fullPath) {
		ArrayList<BdLitHis> Row = new ArrayList<BdLitHis>();

		try {
			Workbook workBook = null;
			try {
				workBook = new XSSFWorkbook(fullPath);
			} catch (Exception ex) {
				workBook = new HSSFWorkbook(new FileInputStream(fullPath));
			}

			for (int numSheet = 0; numSheet < workBook.getNumberOfSheets(); numSheet++) {
				Sheet sheet = workBook.getSheetAt(numSheet);
				if (sheet == null) {
					continue;
				}
				// 循环行Row
				for (int rowNum = 2; rowNum <= sheet.getLastRowNum(); rowNum++) {
					Row row = sheet.getRow(rowNum);

					if (row == null || row.getLastCellNum() == -1) {
						continue;
					}
					BdLitHis sr = new BdLitHis();
					// 循环列Cell
					for (int cellNum = 0; cellNum <= row.getLastCellNum(); cellNum++) {
						Cell cell = row.getCell(cellNum);
						if (cell == null) {
							continue;
						}
						String cellValue = getValue(cell);
						if (cellNum == 0) {
							sr.setOrderSeq(cellValue.split("\\.")[0]+"");
						} else if (cellNum == 1) {
							sr.setOutsourcingDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 2) {
							sr.setContractNo(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 3) {
							sr.setApplicationNo(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 4) {
							sr.setCustomerName(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 5) {
							sr.setCourtInstitution(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 6) {
							sr.setOutsourcingFirms(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 7) {
							sr.setFirmsFollowStatus(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 8) {
							sr.setCaseStatus(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 9) {
							sr.setTerDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 10) {
							sr.setArbitrationTime(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 11) {
							sr.setRegistrationDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 12) {
							sr.setOneCaseNo(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 13) {
							sr.setFirstTimeLitfeesTime(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 14) {
							sr.setPreLitfeesAmt(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 15) {
							sr.setPayCourtCostsTime(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 16) {
							sr.setPayCourtCosts(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 17) {
							sr.setArbitrationMediationDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 18) {
							sr.setApplicationDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 19) {
							sr.setExecuteCaseNo(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 20) {
							sr.setExecuteCourt(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 21) {
							sr.setRemark(cellValue==null?"":cellValue.trim());
						}
					}
					Row.add(sr);
				}
			}
		} catch (IOException e) {
			System.out.println("e:" + e);
		}

		return Row;
	}

	// 解析处置车辆情况分类模板
	public static ArrayList<BdDisposalAssetType> readBdDisposalAssetTypeExcel(
			String fullPath) {
		ArrayList<BdDisposalAssetType> Row = new ArrayList<BdDisposalAssetType>();

		try {
			Workbook workBook = null;
			try {
				workBook = new XSSFWorkbook(fullPath);
			} catch (Exception ex) {
				workBook = new HSSFWorkbook(new FileInputStream(fullPath));
			}

			for (int numSheet = 0; numSheet < workBook.getNumberOfSheets(); numSheet++) {
				Sheet sheet = workBook.getSheetAt(numSheet);
				if (sheet == null) {
					continue;
				}
				// 循环行Row
				for (int rowNum = 2; rowNum <= sheet.getLastRowNum(); rowNum++) {
					Row row = sheet.getRow(rowNum);

					if (row == null || row.getLastCellNum() == -1) {
						continue;
					}
					BdDisposalAssetType sr = new BdDisposalAssetType();
					// 循环列Cell
					for (int cellNum = 0; cellNum <= row.getLastCellNum(); cellNum++) {
						Cell cell = row.getCell(cellNum);
						if (cell == null) {
							continue;
						}
						String cellValue = getValue(cell);
						if (cellNum == 0) {
							sr.setOrderSeq(cellValue.split("\\.")[0]+"");
						} else if (cellNum == 1) {
							sr.setCustomerName(cellValue);
						} else if (cellNum == 2) {
							sr.setContractId(cellValue);
						} else if (cellNum == 3) {
							sr.setVichicleNo(cellValue);
						} else if (cellNum == 4) {
							sr.setCarType(cellValue);
						} else if (cellNum == 5) {
							sr.setAssetRegistDate(cellValue);
						} else if (cellNum == 6) {
							sr.setRepossessedDate(cellValue);
						} else if (cellNum == 7) {
							sr.setCurrentStatus(cellValue);
						} else if (cellNum == 8) {
							sr.setExecuteInfo(cellValue);
						} else if (cellNum == 9) {
							sr.setSalesProgress(cellValue);
						} else if (cellNum == 10) {
							sr.setExpectedCompleted(cellValue);
						} else if (cellNum == 11) {
							sr.setFollowInfo(cellValue);
						}
					}
					Row.add(sr);
				}
			}
		} catch (IOException e) {
			System.out.println("e:" + e);
		}

		return Row;
	}

	// 解析处置车辆详细信息
	public static ArrayList<BdDisposalAssetDetail> readBdDisposalDetailExcel(
			String fullPath) {
		ArrayList<BdDisposalAssetDetail> Row = new ArrayList<BdDisposalAssetDetail>();

		try {
			Workbook workBook = null;
			try {
				workBook = new XSSFWorkbook(fullPath);
			} catch (Exception ex) {
				workBook = new HSSFWorkbook(new FileInputStream(fullPath));
			}

			for (int numSheet = 0; numSheet < workBook.getNumberOfSheets(); numSheet++) {
				Sheet sheet = workBook.getSheetAt(numSheet);
				if (sheet == null) {
					continue;
				}
				// 循环行Row
				for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
					Row row = sheet.getRow(rowNum);

					if (row == null || row.getLastCellNum() == -1) {
						continue;
					}
					BdDisposalAssetDetail sr = new BdDisposalAssetDetail();
					// 循环列Cell
					for (int cellNum = 0; cellNum <= row.getLastCellNum(); cellNum++) {
						Cell cell = row.getCell(cellNum);
						if (cell == null) {
							continue;
						}
						String cellValue = getValue(cell);
						if (cellNum == 0) {
							sr.setOrderSeq(cellValue.split("\\.")[0]+"");
						} else if (cellNum == 1) {
							sr.setCustomerName(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 2) {
							sr.setContractId(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 3) {
							sr.setVichicleNo(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 4) {
							sr.setCarType(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 5) {
							sr.setAssetRegistDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 6) {
							sr.setRepossessedDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 7) {
							sr.setCarPrice(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 8) {
							sr.setAmountFinanced(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 9) {
							sr.setReturnClientDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 10) {
							sr.setEstimatePrice(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 11) {
							sr.setThirdpartyEstimatedPrice(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 12) {
							sr.setEstimatingProblem(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 13) {
							sr.setQuptation1(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 14) {
							sr.setQuptation2(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 15) {
							sr.setQuptation3(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 16) {
							sr.setReceivedAmount(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 17) {
							sr.setEtDate(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 18) {
							sr.setPricipalAmount(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 19) {
							sr.setPrincipalOutstanding(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 20) {
							sr.setOverdueRentals(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 21) {
							sr.setInterestReceivables(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 22) {
							sr.setEtPct(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 23) {
							sr.setOutstandingOverdueInterest(cellValue);
						} else if (cellNum == 24) {
							sr.setTotalAmount(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 25) {
							sr.setSundryCharges(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 26) {
							sr.setStorageAddress(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 27) {
							sr.setRepossessionAgency(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 28) {
							sr.setHandoverPerson(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 29) {
							sr.setKeyKeeper(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 30) {
							sr.setOverdueReason(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 31) {
							sr.setNextStep(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 32) {
							sr.setStatus(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 33) {
							sr.setNotes(cellValue==null?"":cellValue.trim());
						} else if (cellNum == 34) {
							sr.setRemark(cellValue==null?"":cellValue.trim());
						}
					}
					Row.add(sr);
				}
			}
		} catch (IOException e) {
			System.out.println("e:" + e);
		}

		return Row;
	}

	private static String getValue(Cell cell) {
		if (cell.getCellType() == cell.CELL_TYPE_BOOLEAN) {
			return String.valueOf(cell.getBooleanCellValue());
		} else if (cell.getCellType() == cell.CELL_TYPE_NUMERIC) {
			if (HSSFDateUtil.isCellDateFormatted(cell)) {
				Date d = cell.getDateCellValue();
				DateFormat formater = new SimpleDateFormat("yyyy/MM/dd");
				return formater.format(d).toString() + "";
			} else {
				double v = cell.getNumericCellValue();
				return v + "";
			}
		} else if (cell.getCellType() == cell.CELL_TYPE_FORMULA) {
			if (HSSFDateUtil.isCellDateFormatted(cell)) {
				Date d = cell.getDateCellValue();
				DateFormat formater = new SimpleDateFormat("yyyy/MM/dd");
				return formater.format(d).toString() + "";
			} else {
				double v = cell.getNumericCellValue();
				return v + "";
			}

		} else {
			return String.valueOf(cell.getStringCellValue());
		}
	}

	/**
	 * 复写翻页获取页数查询，如果在select中的字段中有?,则会截取
	 */
	protected void makePager_SQL(SQL cond) {
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond)
				.sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao()
				.getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}

	public void initSelectVal(String role, String idType) {
		List roleMapList = new ArrayList();
		// PBOC 贷款人角色录入
		Map roleMap = new HashMap();
		roleMap.put("id", "borrower");
		roleMap.put("value", "borrower");
		if ("borrower".equals(role)) {
			roleMap.put("selected", "selected");
		} else {
			roleMap.put("selected", "");
		}
		roleMapList.add(roleMap);
		Map roleMap1 = new HashMap();
		roleMap1.put("id", "co-borrowers");
		roleMap1.put("value", "co-borrowers");
		if ("co-borrowers".equals(role)) {
			roleMap1.put("selected", "selected");
		} else {
			roleMap1.put("selected", "");
		}
		roleMapList.add(roleMap1);
		Map roleMap2 = new HashMap();
		roleMap2.put("id", "guarantor");
		roleMap2.put("value", "guarantor");
		if ("guarantor".equals(role)) {
			roleMap2.put("selected", "selected");
		} else {
			roleMap2.put("selected", "");
		}
		roleMapList.add(roleMap2);
		Map roleMap3 = new HashMap();
		roleMap3.put("id", "borrower  spouse");
		roleMap3.put("value", "borrower  spouse");
		if ("borrower  spouse".equals(role)) {
			roleMap3.put("selected", "selected");
		} else {
			roleMap3.put("selected", "");
		}
		roleMapList.add(roleMap3);
		setTransientVar("roleList", roleMapList);
		// PBOC 证件类型录入
		List idTypeMapList = new ArrayList();
		Map idTypeMap = new HashMap();
		idTypeMap.put("id", "00001");
		idTypeMap.put("value", "居民身份证");
		if ("00001".equals(idType)) {
			idTypeMap.put("selected", "selected");
		} else {
			idTypeMap.put("selected", "");
		}
		idTypeMapList.add(idTypeMap);
		Map idTypeMap1 = new HashMap();
		idTypeMap1.put("id", "00003");
		idTypeMap1.put("value", "护照");
		if ("00003".equals(idType)) {
			idTypeMap1.put("selected", "selected");
		} else {
			idTypeMap1.put("selected", "");
		}
		idTypeMapList.add(idTypeMap1);
		Map idTypeMap2 = new HashMap();
		idTypeMap2.put("id", "00004");
		idTypeMap2.put("value", "军官证");
		if ("00004".equals(idType)) {
			idTypeMap2.put("selected", "selected");
		} else {
			idTypeMap2.put("selected", "");
		}
		idTypeMapList.add(idTypeMap2);
		Map idTypeMap3 = new HashMap();
		idTypeMap3.put("id", "00005");
		idTypeMap3.put("value", "港澳居民来往内地通行证");
		if ("00005".equals(idType)) {
			idTypeMap3.put("selected", "selected");
		} else {
			idTypeMap3.put("selected", "");
		}
		idTypeMapList.add(idTypeMap3);
		Map idTypeMap4 = new HashMap();
		idTypeMap4.put("id", "00006");
		idTypeMap4.put("value", "临时身份证");
		if ("00006".equals(idType)) {
			idTypeMap4.put("selected", "selected");
		} else {
			idTypeMap4.put("selected", "");
		}
		idTypeMapList.add(idTypeMap4);
		Map idTypeMap5 = new HashMap();
		idTypeMap5.put("id", "00007");
		idTypeMap5.put("value", "台湾同胞来往内地通行证");
		if ("00007".equals(idType)) {
			idTypeMap5.put("selected", "selected");
		} else {
			idTypeMap5.put("selected", "");
		}
		idTypeMapList.add(idTypeMap5);
		setTransientVar("idTypeList", idTypeMapList);
	}
}
