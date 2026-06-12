package net.atos.wcs.litiga.helper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.litiga.LitigaCourt;
import net.atos.wcs.entity.litiga.LitigaDetail;
import net.atos.wcs.entity.litiga.LitigaFee;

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
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.reui.ISortAble;
import workbench.utils.DateUtils;

public class LitigaImportHandler extends EntityDao {
	private static LitigaImportHandler _inst;
	private static Object _obj = new Object();
	private static final int version2003 = 2003;
	private static final int version2007 = 2007;

	private static final String DATATYPE_SELECT = "select";// 数据类型：下拉框

	private static int version = version2003;
	private static Map<String, Object> importColumnNameMap = null;// 导入数据列说明MAP
	public static boolean isSuccess = true;// excel文件解析是否成功;

	public static LitigaImportHandler getInstance() {
		if (_inst == null) {
			synchronized (_obj) {
				if (_inst == null)
					_inst = new LitigaImportHandler();
			}
		}
		return _inst;
	}

	public List<String> importCollection(File file, String currentUserId) throws FileNotFoundException, IOException, NumberFormatException, ParseException {
		List<String> errorStrList = new ArrayList<String>();
		Map<String, Object> rsMap = parseFile(file);
		String sheetName = "诉讼信息Sheet页";// 当前Sheet页名称

		if (rsMap.containsKey("isSuccess") && false == Boolean.parseBoolean(rsMap.get("isSuccess").toString())) {
			errorStrList = (List<String>) rsMap.get("errorList");
		} else {
			errorStrList = (List<String>) rsMap.get("errorList");

			List<Map<String, Object>> litigaInfoList = (List<Map<String, Object>>) rsMap.get("litigaInfoList");// 诉讼信息
			List<Map<String, Object>> courtInfoList = (List<Map<String, Object>>) rsMap.get("courtInfoList");// 法院信息
			List<Map<String, Object>> feeInfoList = (List<Map<String, Object>>) rsMap.get("feeInfoList");// 费用信息

			if(litigaInfoList.size() > 200){
				errorStrList.add("诉讼信息记录数为"+ litigaInfoList.size() +"，已超过200，请删减后重试!");
				return errorStrList;
			}else if(courtInfoList.size() > 200){
				errorStrList.add("法院信息记录数为"+ courtInfoList.size() +"，已超过200，请删减后重试!");
				return errorStrList;
			}else if(feeInfoList.size() > 200){
				errorStrList.add("费用信息记录数为"+ feeInfoList.size() +"，已超过200，请删减后重试!");
				return errorStrList;
			}

			// 诉讼信息处理
			sheetName = "诉讼信息Sheet页";// 当前Sheet页名称
			if (litigaInfoList != null && litigaInfoList.size() > 0) {
				for (int i = 0; i < litigaInfoList.size(); i++) {
					String contractNo = "";// 合同号
					try {
						String currentCaseId = "";
						Map<String, Object> tmpMap = litigaInfoList.get(i);
						contractNo = tmpMap.get("contractNo") == null ? "" : tmpMap.get("contractNo").toString();

						SQL sql = new SQL("from LitigaCase where contractNo = '" + tmpMap.get("contractNo") + "'");
						List<LitigaCase> litigaCaseList = HibernateTemplateEx.getInstance().findByHQL(sql);

						if (litigaCaseList == null || litigaCaseList.size() <= 0) {
							errorStrList.add(sheetName + ",合同号:" + contractNo + "没找到对应的诉讼案件，请确认!");
							continue;
						}

						if (litigaCaseList != null && litigaCaseList.size() > 0) {
							LitigaCase tmpLitigaCase = litigaCaseList.get(0);
							currentCaseId = tmpLitigaCase.getCaseId();
						} else {
							continue;
						}

						SQL sqlDetail = new SQL("from LitigaDetail where caseId = '" + currentCaseId + "'");
						LitigaDetail litigaDetail = (LitigaDetail) HibernateTemplateEx.getInstance().findOneByHql(sqlDetail);

						Class clazz = litigaDetail.getClass();

						for (String keyStr : tmpMap.keySet()) {
							if (tmpMap.get(keyStr) == null || "contractNo".equals(keyStr)) {
								continue;
							}

							if (",courtOpentimeFst,courtOpentimeFst2,courtOpentimeSec,courtOpentimeSec2,courtOpentimeRetrial,courtOpentimeRetrial2,advocateTime,advocateResultTime,collDocTime,fee2MyAccountTime,fee2SystemTime,docs2CourtTime,caseDataTime,caseAcceptedTime,otherArbitrationTime,adjustTime,judgmentTime,adjustFinalPaymentTime,adjustFirstPaymentTime,fileEffectTime,fileSignedTime,appellatePetitionSubmitedTime,appellatePetitionReceivedTime,fileEffectTimeSec,fileSignedTimeSec,retrialAppellatePetitionSubmitedTime,feeReturnedDoc2CourtTime,fee2AccountTime,fileEffectTimeRetrial,fileSignedTimeRetrial,applyPropertyProtectTime,takePropertyProtectTime,propertyProtectStartTime,propertyProtectEndTime,executeMoney2AccountTime,executeArbitrationForceTime,executeJudgementTime,executeAdjustPaymentTime,executePayment2BorrowerAccountTime,paymentTime,createDate,ModifyDate,"
									.contains("," + keyStr + ",")) {// Date

								if (",courtOpentimeFst,courtOpentimeFst2,courtOpentimeSec,courtOpentimeSec2,courtOpentimeRetrial,courtOpentimeRetrial2,createDate,ModifyDate,"
										.contains("," + keyStr + ",")) {// Util
																		// Date
									try {
										Date tmpDate = null;
										if (tmpMap.get(keyStr) != null && !"".equals(tmpMap.get(keyStr).toString())) {// 设值
											tmpDate = DateUtils.parse(tmpMap.get(keyStr).toString(), DateUtils.DEFAULT_PATTERN_S);
										} else {// 设空值

										}

										Method method = clazz.getDeclaredMethod("set" + getFirstLetterCaption(keyStr), Date.class);
										method.invoke(litigaDetail, tmpDate);
									} catch (Exception e) {
										e.printStackTrace();

										String columnName = this.getImportName(keyStr);
										errorStrList.add(sheetName + "合同号:" + contractNo + "，请填写正确的时间格式," + columnName + ":" + tmpMap.get(keyStr));
										break;
									}
								} else {// SQL Date
									try {
										java.sql.Date resDate = null;

										if (tmpMap.get(keyStr) != null && !"".equals(tmpMap.get(keyStr).toString())) {// 设值
											Date tmpDate = DateUtils.parse(tmpMap.get(keyStr).toString(), DateUtils.DEFAULT_PATTERN_S);
											resDate = new java.sql.Date(tmpDate.getTime());
										} else {// 设空值

										}

										Method method = clazz.getDeclaredMethod("set" + getFirstLetterCaption(keyStr), java.sql.Date.class);
										method.invoke(litigaDetail, resDate);
									} catch (Exception e) {
										e.printStackTrace();

										String columnName = this.getImportName(keyStr);
										errorStrList.add(sheetName + "合同号:" + contractNo + "，请填写正确的时间格式," + columnName + ":" + tmpMap.get(keyStr));
										break;
									}
								}
							} else if (",arbitrationPrincipal,arbitrationInterest,arbitrationPenalty,arbitrationFee,abamMyNoteFee,abamMyEvaluateFee,abamMyJudgementFee,abamMyAPF,abamMyHoldFee,abamMyOtherFee,abamMyExecuteFee,abamMyWinFee,paymentAmount,"
									.contains("," + keyStr + ",")) {// BigDecimal
								try {
									if (tmpMap.get(keyStr) != null && !"".equals(tmpMap.get(keyStr).toString())) {
										BigDecimal tmpBigDecimal = new BigDecimal(tmpMap.get(keyStr).toString());
										Method method = clazz.getDeclaredMethod("set" + getFirstLetterCaption(keyStr), BigDecimal.class);
										method.invoke(litigaDetail, tmpBigDecimal);
									}
								} catch (Exception e) {
									// e.printStackTrace();
									String columnName = this.getImportName(keyStr);
									errorStrList.add(sheetName + "合同号:" + contractNo + "，请填写正确的浮点数格式:" + columnName + ":" + tmpMap.get(keyStr));
									break;
								}
							} else if (",paymentReturnDays,".contains("," + keyStr + ",")) {// Integer
								try {
									if (tmpMap.get(keyStr) != null && !"".equals(tmpMap.get(keyStr).toString())) {
										Integer tmpInt = Integer.parseInt(tmpMap.get(keyStr).toString());
										Method method = clazz.getDeclaredMethod("set" + getFirstLetterCaption(keyStr), Integer.class);
										method.invoke(litigaDetail, tmpInt);
									}
								} catch (Exception e) {
									e.printStackTrace();
									String columnName = this.getImportName(keyStr);
									errorStrList.add(sheetName + "合同号:" + contractNo + "，请填写正确的整数格式:" + columnName + ":" + tmpMap.get(keyStr));
									break;
								}
							} else {// String
								if ("propertyProtectCarUnderControl".equals(keyStr) || "appointArbitration".equals(keyStr) || "refundStatus".equals(keyStr)
										|| "canReturnMoney".equals(keyStr)) {// 是否
									String tmpStr = "";
									if (tmpMap.get(keyStr) != null && "是".equals(tmpMap.get(keyStr).toString())) {
										tmpStr = "Y";
									} else if (tmpMap.get(keyStr) != null && "否".equals(tmpMap.get(keyStr).toString())) {
										tmpStr = "N";
									}

									tmpMap.put(keyStr, tmpStr);
								}
								Method method = clazz.getDeclaredMethod("set" + getFirstLetterCaption(keyStr), String.class);
								method.invoke(litigaDetail, tmpMap.get(keyStr).toString());
							}
						}

						if (litigaDetail.getCreateDate() == null) {
							litigaDetail.setCreateDate(new Date());
						}

						if (litigaDetail.getCreateUser() == null || "".equals(litigaDetail.getCreateUser())) {
							litigaDetail.setCreateUser(currentUserId);
						}

						HibernateTemplateEx.getInstance().save(litigaDetail);
//						errorStrList.add(sheetName + ",合同号:" + contractNo + "导入成功！");

					} catch (Exception e) {
						e.printStackTrace();

						errorStrList.add(sheetName + ",合同号:" + contractNo + "入库出现错误，请检查");
					}
				}
			}
			// 法院信息处理
			sheetName = "法院信息Sheet页";// 当前Sheet页名称
			if (courtInfoList != null && courtInfoList.size() > 0) {
				for (int i = 0; i < courtInfoList.size(); i++) {
					String contractNo = "";// 合同号
					try {
						Map<String, Object> tmpMap = courtInfoList.get(i);

						LitigaCourt litigaCourt = null;

						String courtType = LitigaDetailHelper.getCourtTypeIdByName(tmpMap.get("courtType") == null ? "" : tmpMap.get("courtType").toString());
						contractNo = tmpMap.get("contractNo") == null ? "" : tmpMap.get("contractNo").toString();
						
						String courtName=tmpMap.get("courtName") == null ? "" : tmpMap.get("courtName").toString();
						String justice=tmpMap.get("justice") == null ? "" : tmpMap.get("justice").toString();
						String judgesType=tmpMap.get("judgesType") == null ? "" : LitigaDetailHelper.getJudgesTypeIdByName(tmpMap.get("judgesType").toString());

						CaseSumNew tmpCaseSumNew = getCaseSumNew(contractNo);//
						if (tmpCaseSumNew == null) {
							errorStrList.add(sheetName + ",合同号:" + contractNo + "没找到对应的案件，请确认!");
							continue;
						}

						
						SQL sql = SQL.begin().sql("from LitigaCourt where contractNo = ? and courtType=? and courtName=?  and justice=? and judgesType=?",  contractNo , courtType ,courtName,justice,judgesType).end();
						
						List<LitigaCourt> litigaCourtList = HibernateTemplateEx.getInstance().findByHQL(sql);
						
						
						if (litigaCourtList != null && litigaCourtList.size() > 0) {// 存在记录
							litigaCourt = litigaCourtList.get(0);
						} else {// 不存在记录
							litigaCourt = new LitigaCourt();
							litigaCourt.setContractNo(contractNo);
							litigaCourt.setCourtType(courtType);
						}
						litigaCourt.setCaseSumNew(tmpCaseSumNew);

						litigaCourt.setCourtName(tmpMap.get("courtName") == null ? "" : tmpMap.get("courtName").toString());
						litigaCourt.setJustice(tmpMap.get("justice") == null ? "" : tmpMap.get("justice").toString());

						litigaCourt.setPhone(tmpMap.get("phone") == null ? "" : tmpMap.get("phone").toString());
						litigaCourt.setCourtAddress(tmpMap.get("courtAddress") == null ? "" : tmpMap.get("courtAddress").toString());
						litigaCourt.setCity(tmpMap.get("city") == null ? "" : tmpMap.get("city").toString());
						litigaCourt.setDistrict(tmpMap.get("district") == null ? "" : tmpMap.get("district").toString());
						litigaCourt.setEnterUserId(tmpMap.get("enterUserId") == null || "".equals(tmpMap.get("enterUserId").toString()) ? currentUserId : tmpMap.get("enterUserId")
								.toString());

						if (tmpMap.containsKey("enterTime") && null != tmpMap.get("enterTime") && !"".equals(tmpMap.get("enterTime"))) {
							String enterTimeStr = tmpMap.get("enterTime").toString().replaceAll("\\.", "");
							try {
								litigaCourt.setEnterTime(new Timestamp(DateUtils.parse(enterTimeStr, DateUtils.DEFAULT_PATTERN_S).getTime()));
							} catch (Exception e) {
								errorStrList.add(sheetName + ",合同号:" + contractNo + "添加时间格式有误," + enterTimeStr);
							}

						} else {
							litigaCourt.setEnterTime(new Timestamp(System.currentTimeMillis()));
						}

						if (litigaCourt.getEnterTime() == null) {
							litigaCourt.setEnterTime(new Timestamp(System.currentTimeMillis()));
						}

						if (litigaCourt.getEnterUserId() == null || "".equals(litigaCourt.getEnterUserId())) {
							litigaCourt.setEnterUserId(currentUserId);
						}

						litigaCourt.setMemo(tmpMap.get("memo") == null ? "" : tmpMap.get("memo").toString());
						litigaCourt.setJudgesType(tmpMap.get("judgesType") == null ? "" : LitigaDetailHelper.getJudgesTypeIdByName(tmpMap.get("judgesType").toString()));
						litigaCourt.setClerkName(tmpMap.get("clerkName") == null ? "" : tmpMap.get("clerkName").toString());

						HibernateTemplateEx.getInstance().save(litigaCourt);
//						errorStrList.add(sheetName + ",合同号:" + contractNo + "导入成功！");

					} catch (Exception e) {
						e.printStackTrace();

						errorStrList.add(sheetName + ",合同号:" + contractNo + "入库出现错误，请检查");
					}
				}
			}
			// 费用信息处理
			sheetName = "费用信息Sheet页";// 当前Sheet页名称
			if (feeInfoList != null && feeInfoList.size() > 0) {
				for (int i = 0; i < feeInfoList.size(); i++) {
					String contractNo = "";// 合同号
					try {
						Map<String, Object> tmpMap = feeInfoList.get(i);

						contractNo = tmpMap.get("contractNo") == null ? "" : tmpMap.get("contractNo").toString();

						CaseSumNew tmpCaseSumNew = getCaseSumNew(contractNo);//
						if (tmpCaseSumNew == null) {
							errorStrList.add(sheetName + ",合同号:" + contractNo + "没找到对应的案件，请确认!");
							continue;
						}

						String feeType = LitigaDetailHelper.getLawsuitFeeIdByName(tmpMap.get("feeType") == null ? "" : tmpMap.get("feeType").toString());
						BigDecimal feeAmount =new BigDecimal( (String) (tmpMap.get("feeAmount") == null ? "" : tmpMap.get("feeAmount")));
						Date feedate=new java.sql.Date(DateUtils.parse(tmpMap.get("feeDate").toString(), DateUtils.DATE_PATTERN_S).getTime());
						
						LitigaFee litigaFee = null;//

						SQL sql = SQL.begin().sql("from LitigaFee where contractNo = ? and feeType=? and feeDate=? and feeAmount=?",  contractNo , feeType ,feedate,feeAmount).end();
						List<LitigaFee> litigaFeeList = HibernateTemplateEx.getInstance().findByHQL(sql);

						if (litigaFeeList != null && litigaFeeList.size() > 0) {// 存在记录
							litigaFee = litigaFeeList.get(0);
						} else {// 不存在记录
							litigaFee = new LitigaFee();
							litigaFee.setContractNo(contractNo);
							litigaFee.setFeeType(feeType);
						}

						litigaFee.setCaseSumNew(tmpCaseSumNew);
						litigaFee.setCaseId(tmpCaseSumNew.getCaseId());

						litigaFee.setFeeAmount((tmpMap.get("feeAmount") == null || "".equals(tmpMap.get("feeAmount").toString()) || "null".equals(tmpMap.get("feeAmount")
								.toString().toLowerCase())) ? new BigDecimal("0") : new BigDecimal(tmpMap.get("feeAmount").toString()));

						if (tmpMap.containsKey("feeDate") && null != tmpMap.get("feeDate") && !"".equals(tmpMap.get("feeDate"))) {
							litigaFee.setFeeDate(new java.sql.Date(DateUtils.parse(tmpMap.get("feeDate").toString(), DateUtils.DATE_PATTERN_S).getTime()));
						} else {
							errorStrList.add(sheetName + ",合同号:" + contractNo + "缴纳时间不能为空");
							continue;
							// litigaFee.setFeeDate(new
							// java.sql.Date(System.currentTimeMillis()));
						}

						litigaFee.setPaymentUser(tmpMap.get("paymentUser") == null ? "" : tmpMap.get("paymentUser").toString());
						litigaFee.setPaymentMethod(tmpMap.get("paymentMethod") == null ? "" : tmpMap.get("paymentMethod").toString());

						litigaFee.setInvoiceSubmitedStatus(tmpMap.get("invoiceSubmitedStatus") == null ? "" : tmpMap.get("invoiceSubmitedStatus").toString());

						if (tmpMap.containsKey("invoiceReimbursementStatus") && null != tmpMap.get("invoiceReimbursementStatus")
								&& !"".equals(tmpMap.get("invoiceReimbursementStatus"))) {
							String tmpStr = tmpMap.get("invoiceReimbursementStatus").toString();
							if ("未报销".equals(tmpMap.get("invoiceReimbursementStatus").toString())) {
								tmpStr = "N";
							} else if ("未报销".equals(tmpMap.get("invoiceReimbursementStatus").toString())) {
								tmpStr = "Y";
							}

							litigaFee.setInvoiceReimbursementStatus(tmpStr);
						} else {

						}

						if (tmpMap.containsKey("invoice2FinanceDate") && null != tmpMap.get("invoice2FinanceDate") && !"".equals(tmpMap.get("invoice2FinanceDate"))) {
							litigaFee.setInvoice2FinanceDate(new java.sql.Date(DateUtils.parse(tmpMap.get("invoice2FinanceDate").toString(), DateUtils.DATE_PATTERN_S).getTime()));
						} else {
							// litigaFee.setInvoice2FinanceDate(new
							// java.sql.Date(System.currentTimeMillis()));
						}

						litigaFee.setRefundStatus(tmpMap.get("refundStatus") == null ? "" : tmpMap.get("refundStatus").toString());

						if (tmpMap.get("refundAmount") == null || "".equals(tmpMap.get("refundAmount").toString())
								|| "null".equals(tmpMap.get("refundAmount").toString().toLowerCase())) {
							litigaFee.setRefundAmount(new BigDecimal(0));
						} else {
							litigaFee.setRefundAmount(new BigDecimal(tmpMap.get("refundAmount").toString()));
						}

						if (tmpMap.containsKey("refundDate") && null != tmpMap.get("refundDate") && !"".equals(tmpMap.get("refundDate"))) {// 退款时间
							litigaFee.setRefundDate(new java.sql.Date(DateUtils.parse(tmpMap.get("refundDate").toString(), DateUtils.DATE_PATTERN_S).getTime()));
						} else {
							// litigaFee.setRefundDate(new
							// java.sql.Date(System.currentTimeMillis()));
						}

						litigaFee.setCanReturnMoney(tmpMap.get("canReturnMoney") == null ? "" : tmpMap.get("canReturnMoney").toString());
						litigaFee.setMemo(tmpMap.get("memo") == null ? "" : tmpMap.get("memo").toString());

						litigaFee.setEnterUserId(currentUserId);
						litigaFee.setEnterTime(new Timestamp(System.currentTimeMillis()));

						HibernateTemplateEx.getInstance().save(litigaFee);
//						errorStrList.add(sheetName + ",合同号:" + contractNo + "导入成功！");

					} catch (Exception e) {
						e.printStackTrace();

						errorStrList.add(sheetName + ",合同号:" + contractNo + "入库出现错误，请检查");
					}
				}
			}
		}
		return errorStrList;
	}

	public CollectionCode getCollection(String cCode) {
		SQL sql = SQL.begin().sql(" from CollectionCode cc where cc.collectionCodeName = ?", cCode).end();
		return (CollectionCode) HibernateTemplateEx.getInstance().findOneByHql(sql);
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

	public CaseSumNew getCaseSumNew(String contractNo) {
		SQL hqlStr = SQL.begin().sql("from CaseSumNew WHERE contractNo = ?", contractNo).end();
		List<CaseSumNew> resultList = HibernateTemplateEx.getInstance().findByHQL(hqlStr);
		ListOrderedMap map = null;
		CaseSumNew caseSumNew = null;
		if (resultList != null && resultList.size() > 0) {
			caseSumNew = resultList.get(0);
		}
		return caseSumNew;
	}

	private Map<String, Object> parseFile(File file) throws FileNotFoundException, IOException, NumberFormatException, ParseException {
		Map<String, Object> resMap = new HashMap<String, Object>();
		List<String> errorList = new ArrayList<String>();// 错误结果列表
		LitigaImportHandler.isSuccess = true;

		List<Map<String, Object>> litigaInfoList = new ArrayList<Map<String, Object>>();// 诉讼信息
		List<Map<String, Object>> courtInfoList = new ArrayList<Map<String, Object>>();// 法院信息
		List<Map<String, Object>> feeInfoList = new ArrayList<Map<String, Object>>();// 费用信息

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

		String sheetName = "诉讼信息Sheet页";// 当前Sheet页名称
		Sheet litigaInfoSheet = book.getSheetAt(0);// 诉讼信息
		Sheet courtInfoSheet = book.getSheetAt(1);// 法院信息
		Sheet feeInfoSheet = book.getSheetAt(2);// 费用信息

		HashMap<String, Object> dataMap = null;

		// 处理诉讼信息
		sheetName = "诉讼信息Sheet页";// 当前Sheet页名称
		int litigaInfoRowCount = litigaInfoSheet.getLastRowNum();
		// System.out.println("litigaInfoRowCount:" + litigaInfoRowCount);
		for (int i = 1; i < litigaInfoRowCount + 1; i++) {
			try {
				Row row = litigaInfoSheet.getRow(i);

				if (row == null || row.getCell(0) == null || "".equals(row.getCell(0).toString())) {
					errorList.add(sheetName + "第" + (i + 1) + "行,合同号不能为空!");
					continue;
				}

				int currentErrorListSize = errorList.size();// 当前错误数

				dataMap = new HashMap<String, Object>();
				dataMap.put("contractNo", getString(row.getCell(0), "contractNo", errorList, sheetName, i, "合同号"));
				dataMap.put("advocateTime", getDateStr(row.getCell(1), DateUtils.DEFAULT_PATTERN, "提交债权主张时间", errorList, sheetName, i));// 提交债权主张时间
				dataMap.put("advocateResultTime", getDateStr(row.getCell(2), DateUtils.DATE_PATTERN_S, "债权主张结果日期", errorList, sheetName, i));// 债权主张结果日期
				dataMap.put("collDocTime", getDateStr(row.getCell(3), DateUtils.DATE_PATTERN_S, "提交收款材料日期", errorList, sheetName, i));// 提交收款材料日期
				dataMap.put("fee2MyAccountTime", getDateStr(row.getCell(4), DateUtils.DATE_PATTERN_S, "款项到达GSAFC账户日期", errorList, sheetName, i));// 款项到达GSAFC账户日期
				dataMap.put("fee2SystemTime", getDateStr(row.getCell(5), DateUtils.DATE_PATTERN_S, "款项收入系统日期", errorList, sheetName, i));// 款项收入系统日期
				dataMap.put("advocateResult", getString(row.getCell(6), "advocateResult", errorList, sheetName, i, "债权主张结果"));

				dataMap.put("appointArbitration", getString(row.getCell(7), "appointArbitration", errorList, sheetName, i, "合同是否约定仲裁"));
				dataMap.put("caseNbrFst", getString(row.getCell(8), "caseNbrFst", errorList, sheetName, i, "一审案号"));
				dataMap.put("docs2CourtTime", getDateStr(row.getCell(9), DateUtils.DATE_PATTERN_S, "诉讼/仲裁材料提交法院/仲裁委员会日期", errorList, sheetName, i));// 诉讼/仲裁材料提交法院/仲裁委员会日期
				dataMap.put("arbitrationMoney", getString(row.getCell(10), "arbitrationMoney", errorList, sheetName, i, "诉讼/仲裁标的额"));
				dataMap.put("arbitrationPrincipal", getString(row.getCell(11), "arbitrationPrincipal", errorList, sheetName, i, "诉讼/仲裁本金"));
				dataMap.put("arbitrationInterest", getString(row.getCell(12), "arbitrationInterest", errorList, sheetName, i, "诉讼/仲裁利息"));
				dataMap.put("arbitrationPenalty", getString(row.getCell(13), "arbitrationPenalty", errorList, sheetName, i, "诉讼/仲裁罚息"));
				dataMap.put("arbitrationFee", getString(row.getCell(14), "arbitrationFee", errorList, sheetName, i, "诉讼/仲裁费用"));
				dataMap.put("caseDataTime", getDateStr(row.getCell(15), DateUtils.DATE_PATTERN_S, "取数日期", errorList, sheetName, i));// 取数日期
				dataMap.put("caseAcceptedTime", getDateStr(row.getCell(16), DateUtils.DATE_PATTERN_S, "案件受理日期", errorList, sheetName, i));// 案件受理日期

				dataMap.put("courtOpentimeFst", getDateStr(row.getCell(17), DateUtils.DEFAULT_PATTERN, "第一次开庭时间（一审）", errorList, sheetName, i));// 第一次开庭时间（一审）
				dataMap.put("courtOpenAddressFst", getString(row.getCell(18), "courtOpenAddressFst", errorList, sheetName, i, "第一次开庭地点（一审）"));
				dataMap.put("courtOpentimeFst2", getDateStr(row.getCell(19), DateUtils.DEFAULT_PATTERN, "第二次开庭时间（一审）", errorList, sheetName, i));// 第二次开庭时间（一审）
				dataMap.put("courtOpenAddressFst2", getString(row.getCell(20), "courtOpenAddressFst2", errorList, sheetName, i, "第二次开庭地点（一审）"));

				dataMap.put("judgmentTime", getDateStr(row.getCell(21), DateUtils.DEFAULT_PATTERN, "判决/裁决时间", errorList, sheetName, i));// 判决/裁决时间
				dataMap.put("adjustTime", getDateStr(row.getCell(22), DateUtils.DEFAULT_PATTERN, "调解时间", errorList, sheetName, i));// 调解时间
				dataMap.put("otherArbitrationTime", getDateStr(row.getCell(23), DateUtils.DATE_PATTERN_S, "其他裁定日期", errorList, sheetName, i));// 其他裁定日期
				dataMap.put("judgmentResult", getString(row.getCell(24), "judgmentResult", errorList, sheetName, i, "判决/裁决结果"));
				dataMap.put("adjustResult", getString(row.getCell(25), "adjustResult", errorList, sheetName, i, "调解结果"));
				dataMap.put("otherArbitrationResult", getString(row.getCell(26), "otherArbitrationResult", errorList, sheetName, i, "其他裁定内容"));
				dataMap.put("adjustFinalPaymentTime", getDateStr(row.getCell(27), DateUtils.DATE_PATTERN_S, "调解最后还款日期", errorList, sheetName, i));// 调解最后还款日期
				dataMap.put("adjustFirstPaymentTime", getDateStr(row.getCell(28), DateUtils.DATE_PATTERN_S, "调解第一次还款日期", errorList, sheetName, i));// 调解第一次还款日期
				dataMap.put("fileEffectTime", getDateStr(row.getCell(29), DateUtils.DATE_PATTERN_S, "裁判文书生效日期", errorList, sheetName, i));// 裁判文书生效日期
				dataMap.put("fileSignedTime", getDateStr(row.getCell(30), DateUtils.DATE_PATTERN_S, "签收裁判文书日期", errorList, sheetName, i));// 签收裁判文书日期
				dataMap.put("arbitrationResultFst", getString(row.getCell(31), "arbitrationResultFst", errorList, sheetName, i, "一审/仲结果明细"));

				dataMap.put("caseNbrSec", getString(row.getCell(32), "caseNbrSec", errorList, sheetName, i, "二审案号"));
				dataMap.put("appellor", getString(row.getCell(33), "appellor", errorList, sheetName, i, "上诉人"));
				dataMap.put("appellatePetitionSubmitedTime", getDateStr(row.getCell(34), DateUtils.DATE_PATTERN_S, "提交上诉状日期", errorList, sheetName, i));// 提交上诉状日期
				dataMap.put("appellatePetitionReceivedTime", getDateStr(row.getCell(35), DateUtils.DATE_PATTERN_S, "收到上诉状日期", errorList, sheetName, i));// 收到上诉状日期
				dataMap.put("courtOpentimeSec", getDateStr(row.getCell(36), DateUtils.DATE_PATTERN_S, "第一次开庭日期（二审）", errorList, sheetName, i));// 第一次开庭日期（二审）
				dataMap.put("courtOpenAddressSec", getString(row.getCell(37), "courtOpenAddressSec", errorList, sheetName, i, "第一次开庭地点（二审）"));
				dataMap.put("courtOpentimeSec2", getDateStr(row.getCell(38), DateUtils.DATE_PATTERN_S, "第二次开庭日期（二审）", errorList, sheetName, i));// 第二次开庭日期（二审）
				dataMap.put("courtOpenAddressSec2", getString(row.getCell(39), "courtOpenAddressSec2", errorList, sheetName, i, "第二次开庭地点（二审）"));

				dataMap.put("fileEffectTimeSec", getDateStr(row.getCell(40), DateUtils.DATE_PATTERN_S, "裁判文书生效日期", errorList, sheetName, i));// 裁判文书生效日期
				dataMap.put("fileSignedTimeSec", getDateStr(row.getCell(41), DateUtils.DATE_PATTERN_S, "裁判签收日期", errorList, sheetName, i));// 裁判签收日期
				dataMap.put("arbitrationResultSec", getString(row.getCell(42), "arbitrationResultSec", errorList, sheetName, i, "判决内容"));

				dataMap.put("caseNbrRetrial", getString(row.getCell(43), "caseNbrRetrial", errorList, sheetName, i, "再审案号"));
				dataMap.put("retrialAppellor", getString(row.getCell(44), "retrialAppellor", errorList, sheetName, i, "再审申请人"));
				dataMap.put("retrialAppellatePetitionSubmitedTime", getDateStr(row.getCell(45), DateUtils.DATE_PATTERN_S, "提交/收到再审申请书日期", errorList, sheetName, i));// 提交/收到再审申请书日期
				dataMap.put("feeReturnedAfterJudgment", getString(row.getCell(46), "feeReturnedAfterJudgment", errorList, sheetName, i, "判决后需退诉讼费金额"));
				dataMap.put("feeReturnedDoc2CourtTime", getDateStr(row.getCell(46), DateUtils.DEFAULT_PATTERN, "退费申请提交法院时间", errorList, sheetName, i));// 退费申请提交法院时间
				dataMap.put("fee2AccountTime", getDateStr(row.getCell(48), DateUtils.DEFAULT_PATTERN, "诉讼费退费入账时间", errorList, sheetName, i));// 诉讼费退费入账时间
				dataMap.put("courtOpentimeRetrial", getDateStr(row.getCell(49), DateUtils.DATE_PATTERN_S, "第一次开庭日期（再审）", errorList, sheetName, i));// 第一次开庭日期（再审）
				dataMap.put("courtOpenAddressRetrial", getString(row.getCell(50), "courtOpenAddressRetrial", errorList, sheetName, i, "第一次开庭地点（再审）"));
				dataMap.put("courtOpentimeRetrial2", getDateStr(row.getCell(51), DateUtils.DATE_PATTERN_S, "第一次开庭日期（再审）", errorList, sheetName, i));// 第一次开庭日期（再审）
				dataMap.put("courtOpenAddressRetrial2", getString(row.getCell(52), "courtOpenAddressRetrial2", errorList, sheetName, i, "第二次开庭地点（再审）"));
				dataMap.put("fileEffectTimeRetrial", getDateStr(row.getCell(53), DateUtils.DATE_PATTERN_S, "再审裁决生效日期", errorList, sheetName, i));// 再审裁决生效日期
				dataMap.put("fileSignedTimeRetrial", getDateStr(row.getCell(54), DateUtils.DATE_PATTERN_S, "再审裁决签收日期", errorList, sheetName, i));// 再审裁决签收日期
				dataMap.put("arbitrationResultRetrial", getString(row.getCell(55), "arbitrationResultRetrial", errorList, sheetName, i, "再审结果明细"));

				dataMap.put("abamMyNoteFee", getString(row.getCell(56), "abamMyNoteFee", errorList, sheetName, i, "裁决我司承担的公告费"));
				dataMap.put("abamMyEvaluateFee", getString(row.getCell(57), "abamMyEvaluateFee", errorList, sheetName, i, "裁决我司承担的评估费"));
				dataMap.put("abamMyJudgementFee", getString(row.getCell(58), "abamMyJudgementFee", errorList, sheetName, i, "裁决我司承担的诉讼/仲裁费"));
				dataMap.put("abamMyAPF", getString(row.getCell(59), "abamMyAPF", errorList, sheetName, i, "裁决我司承担的鉴定费"));
				dataMap.put("abamMyHoldFee", getString(row.getCell(60), "abamMyHoldFee", errorList, sheetName, i, "裁决我司承担的保全费"));
				dataMap.put("abamMyOtherFee", getString(row.getCell(61), "abamMyOtherFee", errorList, sheetName, i, "裁决我司承担的其他费用"));
				dataMap.put("abamMyExecuteFee", getString(row.getCell(62), "abamMyExecuteFee", errorList, sheetName, i, "裁决我司承担的执行费"));
				dataMap.put("abamMyWinFee", getString(row.getCell(63), "abamMyWinFee", errorList, sheetName, i, "裁决我司胜诉金额"));

				dataMap.put("applyPropertyProtectTime", getDateStr(row.getCell(64), DateUtils.DATE_PATTERN_S, "申请财产保全日期", errorList, sheetName, i));// 申请财产保全日期
				dataMap.put("propertyProtectType", getString(row.getCell(65), "propertyProtectType", errorList, sheetName, i, "财产保全类型"));
				dataMap.put("takePropertyProtectTime", getDateStr(row.getCell(66), DateUtils.DEFAULT_PATTERN, "采取保全措施时间", errorList, sheetName, i));// 采取保全措施时间
				dataMap.put("applyPropertyProtectStatus", getString(row.getCell(67), "applyPropertyProtectStatus", errorList, sheetName, i, "申请财产保全情况"));
				dataMap.put("propertyProtectCarUnderControl", getString(row.getCell(68), "propertyProtectCarUnderControl", errorList, sheetName, i, "车辆是否已被我司控制"));
				dataMap.put("propertyProtectStartTime", getDateStr(row.getCell(69), DateUtils.DATE_PATTERN_S, "财产保全开始日期", errorList, sheetName, i));// 财产保全开始日期
				dataMap.put("propertyProtectEndTime", getDateStr(row.getCell(70), DateUtils.DATE_PATTERN_S, "财产保全结束日期", errorList, sheetName, i));// 财产保全结束日期

				dataMap.put("executeCaseNbr", getString(row.getCell(71), "executeCaseNbr", errorList, sheetName, i, "执行案号"));
				dataMap.put("executeMoney2AccountTime", getDateStr(row.getCell(72), DateUtils.DATE_PATTERN_S, "执行回款入对公账户日期", errorList, sheetName, i));// 执行回款入对公账户日期
				dataMap.put("executeArbitrationForceTime", getDateStr(row.getCell(73), DateUtils.DATE_PATTERN_S, "裁决书申请强制执行日期", errorList, sheetName, i));// 裁决书申请强制执行日期
				dataMap.put("executeJudgementTime", getDateStr(row.getCell(74), DateUtils.DATE_PATTERN_S, "执行裁定日期", errorList, sheetName, i));// 执行裁定日期
				dataMap.put("executeAdjustPaymentTime", getDateStr(row.getCell(75), DateUtils.DATE_PATTERN_S, "执行和解最后还款日期", errorList, sheetName, i));// 执行和解最后还款日期
				dataMap.put("executePayment2BorrowerAccountTime", getDateStr(row.getCell(76), DateUtils.DATE_PATTERN_S, "执行回款调入借款人账户日期", errorList, sheetName, i));// 执行回款调入借款人账户日期
				dataMap.put("executeAdjustContent", getString(row.getCell(77), "executeAdjustContent", errorList, sheetName, i, "执行和解内容"));
				dataMap.put("executeResult", getString(row.getCell(78), "executeResult", errorList, sheetName, i, "执行结果"));

				dataMap.put("hasContractOrig", getString(row.getCell(79), "hasContractOrig", errorList, sheetName, i, "是否有贷款合同(原件)"));
				dataMap.put("hasContractCopy", getString(row.getCell(80), "hasContractCopy", errorList, sheetName, i, "是否有贷款合同(扫描件)"));
				dataMap.put("hasVehicleCertOrig", getString(row.getCell(81), "hasVehicleCertOrig", errorList, sheetName, i, "是否有车辆登记证(原件)"));
				dataMap.put("hasVehicleCertCopy", getString(row.getCell(82), "hasVehicleCertCopy", errorList, sheetName, i, "是否有车辆登记证(扫描件)"));
				dataMap.put("hasTransferVoucher", getString(row.getCell(83), "executeResult", errorList, sheetName, i, "是否有划款凭证(原件)"));

				if (errorList.size() == currentErrorListSize) {// 错误列表数量未增加
					litigaInfoList.add(dataMap);
				}
			} catch (Exception e) {
				e.printStackTrace();

				String errorStr = sheetName + ",行:" + (i + 1) + "解析出错,请查检";
				errorList.add(errorStr);

				LitigaImportHandler.isSuccess = false;
			}
		}

		// 处理法院信息
		sheetName = "法院信息Sheet页";// 当前Sheet页名称
		int courtInfoRowCount = courtInfoSheet.getLastRowNum();
		// System.out.println("courtInfoRowCount:" + courtInfoRowCount);
		for (int i = 1; i < courtInfoRowCount + 1; i++) {
			try {
				Row row = courtInfoSheet.getRow(i);

				if (row == null || row.getCell(0) == null || "".equals(row.getCell(0).toString())) {
					errorList.add(sheetName + "第" + (i + 1) + "行,合同号不能为空!");
					continue;
				}

				if (row.getCell(1) == null || "".equals(row.getCell(1).toString())) {// 法院名称不能为空
					errorList.add(sheetName + "第" + (i + 1) + "行,法院名称不能为空!");
					continue;
				}

				int currentErrorListSize = errorList.size();// 当前错误数

				dataMap = new HashMap<String, Object>();
				dataMap.put("contractNo", getString(row.getCell(0), "contractNo", errorList, sheetName, i, "合同号"));
				dataMap.put("courtName", getString(row.getCell(1), "courtName", errorList, sheetName, i, "法院名称"));
				dataMap.put("courtType", getString(row.getCell(2), "courtType", errorList, sheetName, i, "法院类型"));
				dataMap.put("justice", getString(row.getCell(3), "justice", errorList, sheetName, i, "法官名称"));
				dataMap.put("phone", getString(row.getCell(4), "phone", errorList, sheetName, i, "联系电话"));
				dataMap.put("courtAddress", getString(row.getCell(5), "courtAddress", errorList, sheetName, i, "法院地址"));
				dataMap.put("city", getString(row.getCell(6), "city", errorList, sheetName, i, "城市"));
				dataMap.put("district", getString(row.getCell(7), "district", errorList, sheetName, i, "区域"));
				dataMap.put("enterUserId", getString(row.getCell(8), "enterUserId", errorList, sheetName, i, "添加用户"));
				dataMap.put("enterTime", getDateStr(row.getCell(9), DateUtils.DATE_PATTERN_S, "添加时间", errorList, sheetName, i));// TODO
				dataMap.put("memo", getString(row.getCell(10), "memo", errorList, sheetName, i, "备注"));
				dataMap.put("judgesType", getString(row.getCell(11), "judgesType", errorList, sheetName, i, "法官类型"));
				dataMap.put("clerkName", getString(row.getCell(12), "clerkName", errorList, sheetName, i, "书记员/办案秘书"));

				if (errorList.size() == currentErrorListSize) {// 错误列表数量未增加
					courtInfoList.add(dataMap);
				}
			} catch (Exception e) {
				e.printStackTrace();

				String errorStr = sheetName + ",行:" + (i + 1) + "解析出错,请查检";
				errorList.add(errorStr);

				LitigaImportHandler.isSuccess = false;
			}
		}

		// 处理费用信息
		sheetName = "费用信息Sheet页";// 当前Sheet页名称
		int feeInfoRowCount = feeInfoSheet.getLastRowNum();
		// System.out.println("feeInfoRowCount:" + feeInfoRowCount);
		for (int i = 1; i < feeInfoRowCount + 1; i++) {
			try {
				Row row = feeInfoSheet.getRow(i);

				if (row == null || row.getCell(0) == null || "".equals(row.getCell(0).toString())) {// 合同号不能为空
					errorList.add(sheetName + "第" + (i + 1) + "行,合同号不能为空!");
					continue;
				}

				if (row.getCell(1) == null || "".equals(row.getCell(1).toString())) {// 费用类别不能为空
					errorList.add(sheetName + "第" + (i + 1) + "行,费用类别不能为空!");
					continue;
				}

				if (row.getCell(2) == null || "".equals(row.getCell(2).toString())) {// 金额不能为空
					errorList.add(sheetName + "第" + (i + 1) + "行,金额不能为空!");
					continue;
				}

				if (row.getCell(3) == null || "".equals(row.getCell(3).toString())) {// 缴纳时间不能为空
					errorList.add(sheetName + "第" + (i + 1) + "行,缴纳时间不能为空!");
					continue;
				}

				int currentErrorListSize = errorList.size();// 当前错误数
				dataMap = new HashMap<String, Object>();

				dataMap.put("contractNo", getString(row.getCell(0), "contractNo", errorList, sheetName, i, "合同号"));
				dataMap.put("feeType", getString(row.getCell(1), "feeType", errorList, sheetName, i, "费用类别"));
				dataMap.put("feeAmount", getBigDecimal(row.getCell(2), "金额", errorList, sheetName, i) + "");// 金额
				dataMap.put("feeDate", getDateStr(row.getCell(3), DateUtils.DEFAULT_PATTERN, "缴纳时间", errorList, sheetName, i));// 缴纳时间
				dataMap.put("paymentUser", getString(row.getCell(4), "paymentUser", errorList, sheetName, i, "缴费人"));
				dataMap.put("paymentMethod", getString(row.getCell(5), "paymentMethod", errorList, sheetName, i, "支付方式"));
				dataMap.put("invoiceReimbursementStatus", getString(row.getCell(6), "invoiceReimbursementStatus", errorList, sheetName, i, "报销状态"));
				dataMap.put("invoiceSubmitedStatus", getString(row.getCell(7), "invoiceSubmitedStatus", errorList, sheetName, i, "发票递交状态"));
				dataMap.put("invoice2FinanceDate", getDateStr(row.getCell(8), DateUtils.DEFAULT_PATTERN, "发票递交财务时间", errorList, sheetName, i));// 发票递交财务时间
				dataMap.put("refundStatus", getString(row.getCell(9), "refundStatus", errorList, sheetName, i, "是否已退款"));
				dataMap.put("refundAmount", getBigDecimal(row.getCell(10), "退款金额", errorList, sheetName, i) + "");// 退款金额
				dataMap.put("refundDate", getDateStr(row.getCell(11), DateUtils.DEFAULT_PATTERN, "退款时间", errorList, sheetName, i));// 退款时间
				dataMap.put("canReturnMoney", getString(row.getCell(12), "canReturnMoney", errorList, sheetName, i, "是否可回款"));
				dataMap.put("memo", getString(row.getCell(13), "memo", errorList, sheetName, i, "备注"));

				if (errorList.size() == currentErrorListSize) {// 错误列表数量未增加
					feeInfoList.add(dataMap);
				}
			} catch (Exception e) {
				e.printStackTrace();

				String errorStr = sheetName + ",行:" + (i + 1) + "解析出错,请查检";
				errorList.add(errorStr);

				LitigaImportHandler.isSuccess = false;
			}
		}

		if (input != null) {
			input.close();
		}

		resMap.put("litigaInfoList", litigaInfoList);
		resMap.put("courtInfoList", courtInfoList);
		resMap.put("feeInfoList", feeInfoList);
		resMap.put("errorList", errorList);
		resMap.put("isSuccess", LitigaImportHandler.isSuccess);
//		resMap.put("isSuccess", true);

		return resMap;
	}

	/**
	 * 写入诉讼相关信息到excel
	 * 
	 * @param file
	 * @param litigaDetail
	 * @param litigaCourtList
	 * @param litigaFeeList
	 * @return
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws NumberFormatException
	 * @throws ParseException
	 */
	public boolean writeLitigaFile(File file, LitigaDetail litigaDetail, List<LitigaCourt> litigaCourtList, List<LitigaFee> litigaFeeList, String caseId, String contractNo)
			throws FileNotFoundException, IOException, NumberFormatException, ParseException {
		boolean result = false;
		FileOutputStream fos = null;
		InputStream stream = null;

		try {
			String filePath = file.getPath();
			if (filePath.endsWith(".xls"))
				version = version2003;
			else if (filePath.endsWith(".xlsx"))
				version = version2007;

			Workbook book = null;

			if (version == version2003) {
				stream = new FileInputStream(filePath);
				book = (Workbook) new HSSFWorkbook(stream);
			} else if (version == version2007) {
				book = (Workbook) new XSSFWorkbook(filePath);
			}

			Sheet litigaInfoSheet = book.getSheetAt(0);// 诉讼信息
			Sheet courtInfoSheet = book.getSheetAt(1);// 法院信息
			Sheet feeInfoSheet = book.getSheetAt(2);// 费用信息

			// 写入诉讼信息
			int nextRowNumLitiga = litigaInfoSheet.getLastRowNum();

			Row rowLitiga = litigaInfoSheet.getRow(nextRowNumLitiga);
			if (rowLitiga == null) {
				rowLitiga = litigaInfoSheet.createRow(nextRowNumLitiga);
			}

			// 日期单元格格式定义
			DataFormat format = book.createDataFormat();
			CellStyle cellStyleDate = book.createCellStyle();
			cellStyleDate.setDataFormat(format.getFormat("yyyy-MM-dd"));

			CellStyle cellStyleDateTime = book.createCellStyle();
			cellStyleDateTime.setDataFormat(format.getFormat("yyyy-MM-dd HH:mm:ss"));

			rowLitiga.createCell(0).setCellValue(contractNo);
			if (litigaDetail.getAdvocateTime() != null) {
				rowLitiga.createCell(1).setCellValue(litigaDetail.getAdvocateTime());
				rowLitiga.getCell(1).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getAdvocateResultTime() != null) {
				rowLitiga.createCell(2).setCellValue(litigaDetail.getAdvocateResultTime());
				rowLitiga.getCell(2).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCollDocTime() != null) {
				rowLitiga.createCell(3).setCellValue(litigaDetail.getCollDocTime());
				rowLitiga.getCell(3).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFee2MyAccountTime() != null) {
				rowLitiga.createCell(4).setCellValue(litigaDetail.getFee2MyAccountTime());
				rowLitiga.getCell(4).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFee2SystemTime() != null) {
				rowLitiga.createCell(5).setCellValue(litigaDetail.getFee2SystemTime());
				rowLitiga.getCell(5).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getAdvocateResult() != null) {
				rowLitiga.createCell(6).setCellValue(litigaDetail.getAdvocateResult());
			}
			if (litigaDetail.getAppointArbitration() != null) {
				rowLitiga.createCell(7).setCellValue(litigaDetail.getAppointArbitration());
			}
			if (litigaDetail.getCaseNbrFst() != null) {
				rowLitiga.createCell(8).setCellValue(litigaDetail.getCaseNbrFst());
			}
			if (litigaDetail.getDocs2CourtTime() != null) {
				rowLitiga.createCell(9).setCellValue(litigaDetail.getDocs2CourtTime());
				rowLitiga.getCell(6).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getArbitrationMoney() != null) {
				rowLitiga.createCell(10).setCellValue(litigaDetail.getArbitrationMoney());
			}
			if (litigaDetail.getArbitrationPrincipal() != null) {
				rowLitiga.createCell(11).setCellValue(litigaDetail.getArbitrationPrincipal().doubleValue());
			}
			if (litigaDetail.getArbitrationInterest() != null) {
				rowLitiga.createCell(12).setCellValue(litigaDetail.getArbitrationInterest().doubleValue());
			}
			if (litigaDetail.getArbitrationPenalty() != null) {
				rowLitiga.createCell(13).setCellValue(litigaDetail.getArbitrationPenalty().doubleValue());
			}
			if (litigaDetail.getArbitrationFee() != null) {
				rowLitiga.createCell(14).setCellValue(litigaDetail.getArbitrationFee().doubleValue());
			}
			if (litigaDetail.getCaseDataTime() != null) {
				rowLitiga.createCell(15).setCellValue(litigaDetail.getCaseDataTime());
				rowLitiga.getCell(15).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCaseAcceptedTime() != null) {
				rowLitiga.createCell(16).setCellValue(litigaDetail.getCaseAcceptedTime());
				rowLitiga.getCell(16).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpentimeFst() != null) {
				rowLitiga.createCell(17).setCellValue(litigaDetail.getCourtOpentimeFst());
				rowLitiga.getCell(17).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpenAddressFst() != null) {
				rowLitiga.createCell(18).setCellValue(litigaDetail.getCourtOpenAddressFst());
			}
			if (litigaDetail.getCourtOpentimeFst2() != null) {
				rowLitiga.createCell(19).setCellValue(litigaDetail.getCourtOpentimeFst2());
				rowLitiga.getCell(19).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpenAddressFst2() != null) {
				rowLitiga.createCell(20).setCellValue(litigaDetail.getCourtOpenAddressFst2());
			}
			if (litigaDetail.getJudgmentTime() != null) {
				rowLitiga.createCell(21).setCellValue(litigaDetail.getJudgmentTime());
				rowLitiga.getCell(21).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getAdjustTime() != null) {
				rowLitiga.createCell(22).setCellValue(litigaDetail.getAdjustTime());
				rowLitiga.getCell(22).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getOtherArbitrationTime() != null) {
				rowLitiga.createCell(23).setCellValue(litigaDetail.getOtherArbitrationTime());
				rowLitiga.getCell(23).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getJudgmentResult() != null) {
				rowLitiga.createCell(24).setCellValue(litigaDetail.getJudgmentResult());
			}
			if (litigaDetail.getAdjustResult() != null) {
				rowLitiga.createCell(25).setCellValue(litigaDetail.getAdjustResult());
			}
			if (litigaDetail.getOtherArbitrationResult() != null) {
				rowLitiga.createCell(26).setCellValue(litigaDetail.getOtherArbitrationResult());
			}
			if (litigaDetail.getAdjustFinalPaymentTime() != null) {
				rowLitiga.createCell(27).setCellValue(litigaDetail.getAdjustFinalPaymentTime());
				rowLitiga.getCell(27).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getAdjustFirstPaymentTime() != null) {
				rowLitiga.createCell(28).setCellValue(litigaDetail.getAdjustFirstPaymentTime());
				rowLitiga.getCell(28).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFileEffectTime() != null) {
				rowLitiga.createCell(29).setCellValue(litigaDetail.getFileEffectTime());
				rowLitiga.getCell(29).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFileSignedTime() != null) {
				rowLitiga.createCell(30).setCellValue(litigaDetail.getFileSignedTime());
				rowLitiga.getCell(30).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getArbitrationResultFst() != null) {
				rowLitiga.createCell(31).setCellValue(litigaDetail.getArbitrationResultFst());
			}
			if (litigaDetail.getCaseNbrSec() != null) {
				rowLitiga.createCell(32).setCellValue(litigaDetail.getCaseNbrSec());
			}
			if (litigaDetail.getAppellor() != null) {
				rowLitiga.createCell(33).setCellValue(litigaDetail.getAppellor());
			}
			if (litigaDetail.getAppellatePetitionSubmitedTime() != null) {
				rowLitiga.createCell(34).setCellValue(litigaDetail.getAppellatePetitionSubmitedTime());
				rowLitiga.getCell(34).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getAppellatePetitionReceivedTime() != null) {
				rowLitiga.createCell(35).setCellValue(litigaDetail.getAppellatePetitionReceivedTime());
				rowLitiga.getCell(35).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpentimeSec() != null) {
				rowLitiga.createCell(36).setCellValue(litigaDetail.getCourtOpentimeSec());
				rowLitiga.getCell(36).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpenAddressSec() != null) {
				rowLitiga.createCell(37).setCellValue(litigaDetail.getCourtOpenAddressSec());
			}
			if (litigaDetail.getCourtOpentimeSec2() != null) {
				rowLitiga.createCell(38).setCellValue(litigaDetail.getCourtOpentimeSec2());
				rowLitiga.getCell(38).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpenAddressSec2() != null) {
				rowLitiga.createCell(39).setCellValue(litigaDetail.getCourtOpenAddressSec2());
			}
			if (litigaDetail.getFileEffectTimeSec() != null) {
				rowLitiga.createCell(40).setCellValue(litigaDetail.getFileEffectTimeSec());
				rowLitiga.getCell(40).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFileSignedTimeSec() != null) {
				rowLitiga.createCell(41).setCellValue(litigaDetail.getFileSignedTimeSec());
				rowLitiga.getCell(41).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getArbitrationResultSec() != null) {
				rowLitiga.createCell(42).setCellValue(litigaDetail.getArbitrationResultSec());
			}
			if (litigaDetail.getCaseNbrRetrial() != null) {
				rowLitiga.createCell(43).setCellValue(litigaDetail.getCaseNbrRetrial());
			}
			if (litigaDetail.getRetrialAppellor() != null) {
				rowLitiga.createCell(44).setCellValue(litigaDetail.getRetrialAppellor());
			}
			if (litigaDetail.getRetrialAppellatePetitionSubmitedTime() != null) {
				rowLitiga.createCell(45).setCellValue(litigaDetail.getRetrialAppellatePetitionSubmitedTime());
				rowLitiga.getCell(45).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFeeReturnedAfterJudgment() != null) {
				rowLitiga.createCell(46).setCellValue(litigaDetail.getFeeReturnedAfterJudgment());
			}
			if (litigaDetail.getFeeReturnedDoc2CourtTime() != null) {
				rowLitiga.createCell(47).setCellValue(litigaDetail.getFeeReturnedDoc2CourtTime());
				rowLitiga.getCell(47).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFee2AccountTime() != null) {
				rowLitiga.createCell(48).setCellValue(litigaDetail.getFee2AccountTime());
				rowLitiga.getCell(48).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpentimeRetrial() != null) {
				rowLitiga.createCell(49).setCellValue(litigaDetail.getCourtOpentimeRetrial());
				rowLitiga.getCell(49).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpenAddressRetrial() != null) {
				rowLitiga.createCell(50).setCellValue(litigaDetail.getCourtOpenAddressRetrial());
			}
			if (litigaDetail.getCourtOpentimeRetrial2() != null) {
				rowLitiga.createCell(51).setCellValue(litigaDetail.getCourtOpentimeRetrial2());
				rowLitiga.getCell(51).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getCourtOpenAddressRetrial2() != null) {
				rowLitiga.createCell(52).setCellValue(litigaDetail.getCourtOpenAddressRetrial2());
			}
			if (litigaDetail.getFileEffectTimeRetrial() != null) {
				rowLitiga.createCell(53).setCellValue(litigaDetail.getFileEffectTimeRetrial());
				rowLitiga.getCell(43).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getFileSignedTimeRetrial() != null) {
				rowLitiga.createCell(54).setCellValue(litigaDetail.getFileSignedTimeRetrial());
				rowLitiga.getCell(54).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getArbitrationResultRetrial() != null) {
				rowLitiga.createCell(55).setCellValue(litigaDetail.getArbitrationResultRetrial());
			}
			if (litigaDetail.getAbamMyNoteFee() != null) {
				rowLitiga.createCell(56).setCellValue(litigaDetail.getAbamMyNoteFee().doubleValue());
			}
			if (litigaDetail.getAbamMyEvaluateFee() != null) {
				rowLitiga.createCell(57).setCellValue(litigaDetail.getAbamMyEvaluateFee().doubleValue());
			}
			if (litigaDetail.getAbamMyJudgementFee() != null) {
				rowLitiga.createCell(58).setCellValue(litigaDetail.getAbamMyJudgementFee().doubleValue());
			}
			if (litigaDetail.getAbamMyAPF() != null) {
				rowLitiga.createCell(59).setCellValue(litigaDetail.getAbamMyAPF().doubleValue());
			}
			if (litigaDetail.getAbamMyHoldFee() != null) {
				rowLitiga.createCell(60).setCellValue(litigaDetail.getAbamMyHoldFee().doubleValue());
			}
			if (litigaDetail.getAbamMyOtherFee() != null) {
				rowLitiga.createCell(61).setCellValue(litigaDetail.getAbamMyOtherFee().doubleValue());
			}
			if (litigaDetail.getAbamMyExecuteFee() != null) {
				rowLitiga.createCell(62).setCellValue(litigaDetail.getAbamMyExecuteFee().doubleValue());
			}
			if (litigaDetail.getAbamMyWinFee() != null) {
				rowLitiga.createCell(63).setCellValue(litigaDetail.getAbamMyWinFee().doubleValue());
			}
			if (litigaDetail.getApplyPropertyProtectTime() != null) {
				rowLitiga.createCell(64).setCellValue(litigaDetail.getApplyPropertyProtectTime());
				rowLitiga.getCell(64).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getPropertyProtectType() != null) {
				rowLitiga.createCell(65).setCellValue(litigaDetail.getPropertyProtectType());
			}
			if (litigaDetail.getTakePropertyProtectTime() != null) {
				rowLitiga.createCell(66).setCellValue(litigaDetail.getTakePropertyProtectTime());
				rowLitiga.getCell(66).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getApplyPropertyProtectStatus() != null) {
				rowLitiga.createCell(67).setCellValue(litigaDetail.getApplyPropertyProtectStatus());
			}
			if (litigaDetail.getPropertyProtectCarUnderControl() != null) {
				rowLitiga.createCell(68).setCellValue(litigaDetail.getPropertyProtectCarUnderControl());
			}
			if (litigaDetail.getPropertyProtectStartTime() != null) {
				rowLitiga.createCell(69).setCellValue(litigaDetail.getPropertyProtectStartTime());
				rowLitiga.getCell(69).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getPropertyProtectEndTime() != null) {
				rowLitiga.createCell(70).setCellValue(litigaDetail.getPropertyProtectEndTime());
				rowLitiga.getCell(70).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getExecuteCaseNbr() != null) {
				rowLitiga.createCell(71).setCellValue(litigaDetail.getExecuteCaseNbr());
			}
			if (litigaDetail.getExecuteMoney2AccountTime() != null) {
				rowLitiga.createCell(72).setCellValue(litigaDetail.getExecuteMoney2AccountTime());
				rowLitiga.getCell(72).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getExecuteArbitrationForceTime() != null) {
				rowLitiga.createCell(73).setCellValue(litigaDetail.getExecuteArbitrationForceTime());
				rowLitiga.getCell(73).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getExecuteJudgementTime() != null) {
				rowLitiga.createCell(74).setCellValue(litigaDetail.getExecuteJudgementTime());
				rowLitiga.getCell(74).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getExecuteAdjustPaymentTime() != null) {
				rowLitiga.createCell(75).setCellValue(litigaDetail.getExecuteAdjustPaymentTime());
				rowLitiga.getCell(75).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getExecutePayment2BorrowerAccountTime() != null) {
				rowLitiga.createCell(76).setCellValue(litigaDetail.getExecutePayment2BorrowerAccountTime());
				rowLitiga.getCell(76).setCellStyle(cellStyleDateTime);
			}
			if (litigaDetail.getExecuteAdjustContent() != null) {
				rowLitiga.createCell(77).setCellValue(litigaDetail.getExecuteAdjustContent());
			}
			if (litigaDetail.getExecuteResult() != null) {
				rowLitiga.createCell(78).setCellValue(litigaDetail.getExecuteResult());
			}

			// 删除模板中原有的第一条记录,并把第一行以下的数据向上移动
			litigaInfoSheet.removeRow(litigaInfoSheet.getRow(1));
			litigaInfoSheet.shiftRows(2, nextRowNumLitiga, -1);

			// 写入法院信息
			int nextRowNumCourt = 0;
			for (LitigaCourt litigaCourt : litigaCourtList) {
				nextRowNumCourt = courtInfoSheet.getLastRowNum();

				Row rowCourt = courtInfoSheet.getRow(nextRowNumCourt);
				if (rowCourt == null) {
					rowCourt = courtInfoSheet.createRow(nextRowNumCourt);
				}
				rowCourt.createCell(0).setCellValue(contractNo);

				if (litigaCourt.getCourtName() != null) {
					rowCourt.createCell(1).setCellValue(litigaCourt.getCourtName());
				}
				if (litigaCourt.getCourtType() != null) {
					rowCourt.createCell(2).setCellValue(LitigaDetailHelper.getCourtMap().get(litigaCourt.getCourtType()));
				}
				if (litigaCourt.getJustice() != null) {
					rowCourt.createCell(3).setCellValue(litigaCourt.getJustice());
				}
				if (litigaCourt.getPhone() != null) {
					rowCourt.createCell(4).setCellValue(litigaCourt.getPhone());
				}
				if (litigaCourt.getCourtAddress() != null) {
					rowCourt.createCell(5).setCellValue(litigaCourt.getCourtAddress());
				}
				if (litigaCourt.getCity() != null) {
					rowCourt.createCell(6).setCellValue(litigaCourt.getCity());
				}
				if (litigaCourt.getDistrict() != null) {
					rowCourt.createCell(7).setCellValue(litigaCourt.getDistrict());
				}
				if (litigaCourt.getEnterUserId() != null) {
					rowCourt.createCell(8).setCellValue(litigaCourt.getEnterUserId());
				}
				if (litigaCourt.getEnterTime() != null) {
					rowCourt.createCell(9).setCellValue(litigaCourt.getEnterTime());
					rowCourt.getCell(9).setCellStyle(cellStyleDateTime);
				}
				if (litigaCourt.getMemo() != null) {
					rowCourt.createCell(10).setCellValue(litigaCourt.getMemo());
				}
				if (litigaCourt.getJudgesType() != null) {
					rowCourt.createCell(11).setCellValue(LitigaDetailHelper.getJudgesTypeMap().get(litigaCourt.getJudgesType()));
				}
				if (litigaCourt.getClerkName() != null) {
					rowCourt.createCell(12).setCellValue(litigaCourt.getClerkName());
				}
			}

			// 删除模板中原有的第一条记录,并把第一行以下的数据向上移动
			courtInfoSheet.removeRow(courtInfoSheet.getRow(1));
			courtInfoSheet.shiftRows(2, nextRowNumCourt, -1);

			// 写入费用信息
			int nextRowNumFee = 0;
			for (LitigaFee litigaFee : litigaFeeList) {
				nextRowNumFee = feeInfoSheet.getLastRowNum();

				Row rowFee = feeInfoSheet.getRow(nextRowNumFee);
				if (rowFee == null) {
					rowFee = feeInfoSheet.createRow(nextRowNumFee);
				}
				rowFee.createCell(0).setCellValue(contractNo);
				if (litigaFee.getFeeType() != null) {
					rowFee.createCell(1).setCellValue(LitigaDetailHelper.getLawsuitFeeMap().get(litigaFee.getFeeType()));
				}
				if (litigaFee.getFeeAmount() != null) {
					rowFee.createCell(2).setCellValue(litigaFee.getFeeAmount().doubleValue());
				}
				if (litigaFee.getFeeDate() != null) {
					rowFee.createCell(3).setCellValue(litigaFee.getFeeDate());
				}
				if (litigaFee.getPaymentUser() != null) {
					rowFee.createCell(4).setCellValue(litigaFee.getPaymentUser());
				}
				if (litigaFee.getPaymentMethod() != null) {
					rowFee.createCell(5).setCellValue(LitigaDetailHelper.getPaymentMethodMap().get(litigaFee.getPaymentMethod()));
				}
				if (litigaFee.getInvoiceReimbursementStatus() != null) {
					rowFee.createCell(6).setCellValue(litigaFee.getInvoiceReimbursementStatus());
				}
				if (litigaFee.getInvoiceSubmitedStatus() != null) {
					rowFee.createCell(7).setCellValue(litigaFee.getInvoiceSubmitedStatus());
				}
				if (litigaFee.getInvoice2FinanceDate() != null) {
					rowFee.createCell(8).setCellValue(litigaFee.getInvoice2FinanceDate());
				}
				if (litigaFee.getRefundStatus() != null) {
					rowFee.createCell(9).setCellValue(litigaFee.getRefundStatus());
				}
				if (litigaFee.getRefundAmount() != null) {
					rowFee.createCell(10).setCellValue(litigaFee.getRefundAmount().doubleValue());
				}
				if (litigaFee.getRefundDate() != null) {
					rowFee.createCell(11).setCellValue(litigaFee.getRefundDate());
					rowFee.getCell(11).setCellStyle(cellStyleDateTime);
				}
				if (litigaFee.getCanReturnMoney() != null) {
					rowFee.createCell(12).setCellValue(litigaFee.getCanReturnMoney());
				}
				if (litigaFee.getMemo() != null) {
					rowFee.createCell(13).setCellValue(litigaFee.getMemo());
				}
			}

			// 删除模板中原有的第一条记录,并把第一行以下的数据向上移动
			feeInfoSheet.removeRow(feeInfoSheet.getRow(1));
			feeInfoSheet.shiftRows(2, nextRowNumFee, -1);

			fos = new FileOutputStream(file);
			book.write(fos);

			result = true;
		} catch (Exception e) {
			e.printStackTrace();
			result = false;
		} finally {
			if (fos != null) {
				fos.close();
			}
			if (stream != null) {
				stream.close();
			}
		}

		return result;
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
			else
				return cell.getStringCellValue().trim();
		} catch (Exception e) {
			if (e.getMessage().startsWith("You cannot get a string value from an error cell"))
				return "";
			// else throw e;
		}
		return "";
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

	public Date getDate(Cell cell, String datePattern) throws Exception {
		Date date = null;
		if (cell == null)
			return null;
		String value = getString(cell);
		if (value == null || value.trim().length() == 0) {
			// out.write(("行:" + rowNum +"日期值为空\n").getBytes());
		}

		try {
			return DateUtils.parse(value, datePattern);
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

	public String getDateStr(Cell cell, String datePattern, String columnName, List<String> errStrList, String sheetName, int rowNum) throws Exception {
		Date date = null;
		if (cell == null)
			return "";

		String value = getString(cell);
		if (value == null || value.trim().length() == 0) {
			// out.write(("行:" + rowNum +"日期值为空\n").getBytes());
			// return "";
		}

		try {
			date = DateUtils.parse(value, datePattern);
			if (date == null) {
				return "";
			}
			return date.toLocaleString();
		} catch (ParseException e) {
			if (value.trim().length() > 0) {
				errStrList.add(sheetName + ",第" + (rowNum + 1) + "行," + columnName + ",非法的日期格式:" + cell.getStringCellValue());
				return "";
			}

			try {
				if (value == null || value.trim().length() == 0) {
					date = cell.getDateCellValue();
				}
			} catch (IllegalStateException e1) {
				
			} catch (RuntimeException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
				errStrList.add(sheetName + ",第" + (rowNum + 1) + "行," + columnName + ",非法的日期格式:" + cell.getStringCellValue());
				LitigaImportHandler.isSuccess = false;
				// throw e1;
			}
			if (date == null) {
				return "";
			}
			return date.toLocaleString();
		}
	}

	public String getDateStr(Cell cell, String datePattern) throws Exception {
		Date date = null;
		if (cell == null)
			return "";
		String value = getString(cell);
		if (value == null || value.trim().length() == 0) {
			// out.write(("行:" + rowNum +"日期值为空\n").getBytes());
		}

		try {
			date = DateUtils.parse(value, datePattern);
			if (date == null) {
				return "";
			}
			return date.toLocaleString();
		} catch (ParseException e) {

			try {
				date = cell.getDateCellValue();
			} catch (RuntimeException e1) {
				// TODO Auto-generated catch block
				// e1.printStackTrace();
				throw e1;
			}
			if (date == null) {
				return "";
			}
			return date.toLocaleString();
		}
	}

	public String getString(Cell cell, int maxLength, String fieldName, int abcTmp) throws Exception, IOException {
		String rs = null;

		if (cell == null) {
			return "";
		}

		try {
			rs = getString(cell).trim();
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (rs == null || "".equals(rs)) {
			return "";
		}
		// 计算在数据库的可以使用的长度
		if (rs.length() > maxLength) {
			return rs.substring(0, maxLength);
		}
		return rs.trim();
	}

	/**
	 * TODO
	 * 
	 * @param cell
	 * @param fieldCode
	 * @param errStrList
	 * @param sheetName
	 * @param rowNum
	 * @param clName
	 * @return
	 * @throws Exception
	 * @throws IOException
	 */
	public String getString(Cell cell, String fieldCode, List<String> errStrList, String sheetName, int rowNum, String clName) throws Exception, IOException {
		String rs = null;

		if (cell == null) {
			return "";
		}

		if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
			rs = cell.getNumericCellValue() + "";
			// rs = getString(cell).trim();
		} else {
			try {
				rs = getString(cell).trim();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		if (rs == null || "".equals(rs)) {
			return "";
		}
		// 计算在数据库的可以使用的长度
		int maxLength = Integer.parseInt(getImportMaxLen(fieldCode));
		String columnName = getImportName(fieldCode);

		if (rs.length() > maxLength && !DATATYPE_SELECT.equals(getImportDataType(fieldCode))) {
			errStrList.add(sheetName + ",第" + (rowNum + 1) + "行," + columnName + "列值:" + cell.getStringCellValue() + ",超出最大限制的长度" + maxLength);
			LitigaImportHandler.isSuccess = false;
		}
		return rs.trim();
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

	public BigDecimal getBigDecimal(Cell cell, String columnName, List<String> errStrList, String sheetName, int rowNum) {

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
		} catch (Exception e) {
			// out.write(("行:" + rowNum +" 金额格式不对:" +value + "\n").getBytes());
			// e.printStackTrace();
			errStrList.add(sheetName + ",第" + (rowNum + 1) + "行," + columnName + ",非法的数字格式:" + cell.getStringCellValue());
			LitigaImportHandler.isSuccess = false;
			return null;
			// throw e;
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

	/**
	 * 
	 * @param enName
	 * @param flag
	 *            【1:获取名称,2获取最大长度,3:数据类型】
	 * @return
	 */
	public static String getImportName(String enName, String flag) {
		if (importColumnNameMap == null) {
			importColumnNameMap = new HashMap();
			// 诉讼信息Sheet页字段
			importColumnNameMap.put("contractNo", new ImportObj("contractNo", "合同号", 20));
			importColumnNameMap.put("advocateTime", new ImportObj("advocateTime", "提交债权主张时间", 121));
			importColumnNameMap.put("advocateResultTime", new ImportObj("advocateResultTime", "债权主张结果日期", 121));
			importColumnNameMap.put("collDocTime", new ImportObj("collDocTime", "提交收款材料日期", 121));
			importColumnNameMap.put("fee2MyAccountTime", new ImportObj("fee2MyAccountTime", "款项到达GSAFC账户日期", 121));
			importColumnNameMap.put("fee2SystemTime", new ImportObj("fee2SystemTime", "款项收入系统日期", 121));
			importColumnNameMap.put("advocateResult", new ImportObj("advocateResult", "债权主张结果", 200));

			importColumnNameMap.put("appointArbitration", new ImportObj("appointArbitration", "合同是否约定仲裁", 1, DATATYPE_SELECT));
			importColumnNameMap.put("caseNbrFst", new ImportObj("caseNbrFst", "一审案号", 120));
			importColumnNameMap.put("docs2CourtTime", new ImportObj("docs2CourtTime", "诉讼/仲裁材料提交法院/仲裁委员会日期", 121));
			importColumnNameMap.put("arbitrationMoney", new ImportObj("arbitrationMoney", "诉讼/仲裁标的额", 121));
			importColumnNameMap.put("arbitrationPrincipal", new ImportObj("arbitrationPrincipal", "诉讼/仲裁本金", 121));
			importColumnNameMap.put("arbitrationInterest", new ImportObj("arbitrationInterest", "诉讼/仲裁利息", 121));
			importColumnNameMap.put("arbitrationPenalty", new ImportObj("arbitrationPenalty", "诉讼/仲裁罚息", 121));
			importColumnNameMap.put("arbitrationFee", new ImportObj("arbitrationFee", "诉讼/仲裁费用", 121));
			importColumnNameMap.put("caseDataTime", new ImportObj("caseDataTime", "取数日期", 121));
			importColumnNameMap.put("caseAcceptedTime", new ImportObj("caseAcceptedTime", "案件受理日期", 121));

			importColumnNameMap.put("courtOpentimeFst", new ImportObj("courtOpentimeFst", "第一次开庭时间（一审）", 121));
			importColumnNameMap.put("courtOpenAddressFst", new ImportObj("courtOpenAddressFst", "第一次开庭地点（一审）", 400));
			importColumnNameMap.put("courtOpentimeFst2", new ImportObj("courtOpentimeFst2", "第二次开庭时间（一审）", 121));
			importColumnNameMap.put("courtOpenAddressFst2", new ImportObj("courtOpenAddressFst2", "第二次开庭地点（一审）", 400));

			importColumnNameMap.put("judgmentTime", new ImportObj("judgmentTime", "判决/裁决时间", 121));
			importColumnNameMap.put("adjustTime", new ImportObj("adjustTime", "调解时间", 121));
			importColumnNameMap.put("otherArbitrationTime", new ImportObj("otherArbitrationTime", "其他裁定日期", 121));
			importColumnNameMap.put("judgmentResult", new ImportObj("judgmentResult", "判决/裁决结果", 2000));
			importColumnNameMap.put("adjustResult", new ImportObj("adjustResult", "调解结果", 500));
			importColumnNameMap.put("otherArbitrationResult", new ImportObj("otherArbitrationResult", "其他裁定内容", 400));
			importColumnNameMap.put("adjustFinalPaymentTime", new ImportObj("adjustFinalPaymentTime", "调解最后还款日期", 121));
			importColumnNameMap.put("adjustFirstPaymentTime", new ImportObj("adjustFirstPaymentTime", "调解第一次还款日期", 121));
			importColumnNameMap.put("fileEffectTime", new ImportObj("fileEffectTime", "裁判文书生效日期", 121));
			importColumnNameMap.put("fileSignedTime", new ImportObj("fileSignedTime", "签收裁判文书日期", 121));
			importColumnNameMap.put("arbitrationResultFst", new ImportObj("arbitrationResultFst", "一审/仲结果明细", 2000));

			importColumnNameMap.put("caseNbrSec", new ImportObj("caseNbrSec", "二审案号", 120));
			importColumnNameMap.put("appellor", new ImportObj("appellor", "上诉人", 120));
			importColumnNameMap.put("appellatePetitionSubmitedTime", new ImportObj("appellatePetitionSubmitedTime", "提交上诉状日期", 121));
			importColumnNameMap.put("appellatePetitionReceivedTime", new ImportObj("appellatePetitionReceivedTime", "收到上诉状日期", 121));
			importColumnNameMap.put("courtOpentimeSec", new ImportObj("courtOpentimeSec", "第一次开庭日期（二审）", 121));
			importColumnNameMap.put("courtOpenAddressSec", new ImportObj("courtOpenAddressSec", "第一次开庭地点（二审）", 400));
			importColumnNameMap.put("courtOpentimeSec2", new ImportObj("courtOpentimeSec2", "第二次开庭日期（二审）", 121));
			importColumnNameMap.put("courtOpenAddressSec2", new ImportObj("courtOpenAddressSec2", "第二次开庭地点（二审）", 400));

			importColumnNameMap.put("fileEffectTimeSec", new ImportObj("fileEffectTimeSec", "二审裁判文书生效日期", 121));
			importColumnNameMap.put("fileSignedTimeSec", new ImportObj("fileSignedTimeSec", "二审裁判签收日期", 121));
			importColumnNameMap.put("arbitrationResultSec", new ImportObj("arbitrationResultSec", "二审判决内容", 2000));

			importColumnNameMap.put("caseNbrRetrial", new ImportObj("caseNbrRetrial", "再审案号", 120));
			importColumnNameMap.put("retrialAppellor", new ImportObj("retrialAppellor", "再审申请人", 120));
			importColumnNameMap.put("retrialAppellatePetitionSubmitedTime", new ImportObj("retrialAppellatePetitionSubmitedTime", "提交/收到再审申请书日期", 121));
			importColumnNameMap.put("feeReturnedAfterJudgment", new ImportObj("feeReturnedAfterJudgment", "判决后需退诉讼费金额", 121));
			importColumnNameMap.put("feeReturnedDoc2CourtTime", new ImportObj("feeReturnedDoc2CourtTime", "退费申请提交法院时间", 121));
			importColumnNameMap.put("fee2AccountTime", new ImportObj("fee2AccountTime", "诉讼费退费入账时间", 121));
			importColumnNameMap.put("courtOpentimeRetrial", new ImportObj("courtOpentimeRetrial", "第一次开庭日期（再审）", 121));
			importColumnNameMap.put("courtOpenAddressRetrial", new ImportObj("courtOpenAddressRetrial", "第一次开庭地点（再审）", 400));
			importColumnNameMap.put("courtOpentimeRetrial2", new ImportObj("courtOpentimeRetrial2", "第二次开庭日期（再审）", 121));
			importColumnNameMap.put("courtOpenAddressRetrial2", new ImportObj("courtOpenAddressRetrial2", "第二次开庭地点（再审）", 400));
			importColumnNameMap.put("fileEffectTimeRetrial", new ImportObj("fileEffectTimeRetrial", "再审裁决生效日期", 121));
			importColumnNameMap.put("fileSignedTimeRetrial", new ImportObj("fileSignedTimeRetrial", "再审裁决签收日期", 121));
			importColumnNameMap.put("arbitrationResultRetrial", new ImportObj("arbitrationResultRetrial", "再审结果明细", 2000));

			importColumnNameMap.put("abamMyNoteFee", new ImportObj("abamMyNoteFee", "裁决我司承担的公告费", 121));
			importColumnNameMap.put("abamMyEvaluateFee", new ImportObj("abamMyEvaluateFee", "裁决我司承担的评估费", 121));
			importColumnNameMap.put("abamMyJudgementFee", new ImportObj("abamMyJudgementFee", "裁决我司承担的诉讼/仲裁费", 121));
			importColumnNameMap.put("abamMyAPF", new ImportObj("abamMyAPF", "裁决我司承担的鉴定费", 121));
			importColumnNameMap.put("abamMyHoldFee", new ImportObj("abamMyHoldFee", "裁决我司承担的保全费", 121));
			importColumnNameMap.put("abamMyOtherFee", new ImportObj("abamMyOtherFee", "裁决我司承担的其他费用", 121));
			importColumnNameMap.put("abamMyExecuteFee", new ImportObj("abamMyExecuteFee", "裁决我司承担的执行费", 121));
			importColumnNameMap.put("abamMyWinFee", new ImportObj("abamMyWinFee", "裁决我司胜诉金额", 121));

			importColumnNameMap.put("applyPropertyProtectTime", new ImportObj("applyPropertyProtectTime", "申请财产保全日期", 121));
			importColumnNameMap.put("propertyProtectType", new ImportObj("propertyProtectType", "财产保全类型", 1, DATATYPE_SELECT));
			importColumnNameMap.put("takePropertyProtectTime", new ImportObj("takePropertyProtectTime", "采取保全措施时间", 121));
			importColumnNameMap.put("applyPropertyProtectStatus", new ImportObj("applyPropertyProtectStatus", "申请财产保全情况", 400));
			importColumnNameMap.put("propertyProtectCarUnderControl", new ImportObj("propertyProtectCarUnderControl", "车辆是否已被我司控制", 1, DATATYPE_SELECT));
			importColumnNameMap.put("propertyProtectStartTime", new ImportObj("propertyProtectStartTime", "财产保全开始日期", 121));
			importColumnNameMap.put("propertyProtectEndTime", new ImportObj("propertyProtectEndTime", "财产保全结束日期", 121));

			importColumnNameMap.put("executeCaseNbr", new ImportObj("executeCaseNbr", "执行案号", 120));
			importColumnNameMap.put("executeMoney2AccountTime", new ImportObj("executeMoney2AccountTime", "执行回款入对公账户日期", 121));
			importColumnNameMap.put("executeArbitrationForceTime", new ImportObj("executeArbitrationForceTime", "裁决书申请强制执行日期", 121));
			importColumnNameMap.put("executeJudgementTime", new ImportObj("executeJudgementTime", "执行裁定日期", 121));
			importColumnNameMap.put("executeAdjustPaymentTime", new ImportObj("executeAdjustPaymentTime", "执行和解最后还款日期", 121));
			importColumnNameMap.put("executePayment2BorrowerAccountTime", new ImportObj("executePayment2BorrowerAccountTime", "执行回款调入借款人账户日期", 121));
			importColumnNameMap.put("executeAdjustContent", new ImportObj("executeAdjustContent", "执行和解内容", 400));
			importColumnNameMap.put("executeResult", new ImportObj("executeResult", "执行结果", 2000));
			importColumnNameMap.put("hasContractOrig", new ImportObj("hasContractOrig", "是否有贷款合同(原件)", 1));
			importColumnNameMap.put("hasContractCopy", new ImportObj("hasContractCopy", "是否有贷款合同(扫描件)", 1));
			importColumnNameMap.put("hasVehicleCertOrig", new ImportObj("hasVehicleCertOrig", "是否有车辆登记证(原件)", 1));
			importColumnNameMap.put("hasVehicleCertCopy", new ImportObj("hasVehicleCertCopy", "是否有车辆登记证(扫描件)", 1));
			importColumnNameMap.put("hasTransferVoucher", new ImportObj("hasTransferVoucher", "是否有划款凭证(原件)", 1));

			// 法院信息Sheet页字段
			importColumnNameMap.put("contractNo", new ImportObj("contractNo", "合同号", 20));
			importColumnNameMap.put("courtName", new ImportObj("courtName", "法院名称", 60));
			importColumnNameMap.put("courtType", new ImportObj("courtType", "法院类型", 2, DATATYPE_SELECT));
			importColumnNameMap.put("justice", new ImportObj("justice", "法官名称", 45));
			importColumnNameMap.put("phone", new ImportObj("phone", "联系电话", 24));
			importColumnNameMap.put("courtAddress", new ImportObj("courtAddress", "法院地址", 300));
			importColumnNameMap.put("city", new ImportObj("city", "城市", 30));
			importColumnNameMap.put("district", new ImportObj("district", "区域", 30));
			importColumnNameMap.put("enterUserId", new ImportObj("enterUserId", "添加用户", 255));
			importColumnNameMap.put("enterTime", new ImportObj("enterTime", "添加时间", 121));
			importColumnNameMap.put("memo", new ImportObj("memo", "备注", 1000));
			importColumnNameMap.put("judgesType", new ImportObj("judgesType", "法官类型", 2, DATATYPE_SELECT));
			importColumnNameMap.put("clerkName", new ImportObj("clerkName", "书记员/办案秘书", 20));

			// 费用信息Sheet页字段
			importColumnNameMap.put("contractNo", new ImportObj("contractNo", "合同号", 20));
			importColumnNameMap.put("feeType", new ImportObj("feeType", "费用类别", 4, DATATYPE_SELECT));
			importColumnNameMap.put("feeAmount", new ImportObj("feeAmount", "金额", 121));
			importColumnNameMap.put("feeDate", new ImportObj("feeDate", "缴纳时间", 121));
			importColumnNameMap.put("paymentUser", new ImportObj("paymentUser", "缴费人", 20));
			importColumnNameMap.put("paymentMethod", new ImportObj("paymentMethod", "支付方式", 5, DATATYPE_SELECT));
			importColumnNameMap.put("invoiceReimbursementStatus", new ImportObj("invoiceReimbursementStatus", "报销状态", 1, DATATYPE_SELECT));
			importColumnNameMap.put("invoiceSubmitedStatus", new ImportObj("invoiceSubmitedStatus", "发票递交状态", 1, DATATYPE_SELECT));

			importColumnNameMap.put("invoice2FinanceDate", new ImportObj("invoice2FinanceDate", "发票递交财务时间", 121));
			importColumnNameMap.put("refundStatus", new ImportObj("refundStatus", "是否已退款", 1, DATATYPE_SELECT));
			importColumnNameMap.put("refundAmount", new ImportObj("refundAmount", "退款金额", 121));
			importColumnNameMap.put("refundDate", new ImportObj("refundDate", "退款时间", 121));
			importColumnNameMap.put("canReturnMoney", new ImportObj("canReturnMoney", "是否可回款", 1, DATATYPE_SELECT));
			importColumnNameMap.put("memo", new ImportObj("memo", "备注", 500));

		}
		ImportObj importObj = (ImportObj) importColumnNameMap.get(enName);
		if (importObj == null) {
			return "";
		}

		if ("1".equals(flag)) {// 获取名称
			return importObj.getName();
		} else if ("2".equals(flag)) {// 最大长度
			return importObj.getMaxLength() + "";
		} else {// 数据类型
			return importObj.getDataType();
		}
	}

	/**
	 * 获取名称
	 * 
	 * @param enName
	 * @return
	 */
	public static String getImportName(String enName) {
		return getImportName(enName, "1");
	}

	/**
	 * 获取最大长度
	 * 
	 * @param enName
	 * @return
	 */
	public static String getImportMaxLen(String enName) {
		return getImportName(enName, "2");
	}

	/**
	 * 获取数据类型
	 * 
	 * @param enName
	 * @return
	 */
	public static String getImportDataType(String enName) {
		return getImportName(enName, "3");
	}

	public static void main(String[] args) {
		LitigaImportHandler.getImportName("");
		for (String keyStr : importColumnNameMap.keySet()) {
			System.out.println(keyStr + ":::" + importColumnNameMap.get(keyStr));
		}
	}
}
