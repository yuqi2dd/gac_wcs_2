package net.atos.wcs.entry.service;

import java.io.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.entity.cases.ContractSum;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import net.atos.wcs.entity.batchImportEntry.BatchImportEntry;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryWriteOff;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.functions.quartznew.SchedulerService;
import workbench.utils.DateUtils;
import workbench.utils.ResourceBundleUtil;
import net.atos.wcs.entry.utils.BatchImportEntryI18nUtil;
import net.atos.wcs.task.TaskConstant;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import workbench.utils.HttpUtils;

/**
 * 批量导入入账处理服务类
 * @author System
 */
public class BatchImportEntryHandler {
    private static final Logger logger = Logger.getLogger(BatchImportEntryHandler.class);
    private static BatchImportEntryHandler _inst;
    private static Object _obj = new Object();
    // 缓存最后一批结果以进行汇总计数
    private Map<String, String> lastBatchResultMap = new HashMap<String, String>();

    public static BatchImportEntryHandler getInstance(){
        if(_inst == null){
            synchronized (_obj) {
                if(_inst == null) {
                    _inst = new BatchImportEntryHandler();
                }
            }
        }
        return _inst;
    }

    /**
     * 同步单个批量入账记录的结果
     * 功能说明：
     * 1. 根据batchAccountId和importSeqNo查询批量入账记录
     * 2. 验证当前状态是否支持同步（只有F、P、R状态才能同步）
     * 3. 调用CMS接口2查询最新结果
     * 4. 如果返回Status=-1，则重新调用接口1和接口2
     * 5. 如果返回Status=1，则按照接口2结果更新状态
     * 6. ReceiptDate使用数据库中已保存的ENTRY_DATE
     *
     * @param importSeqNo 导入批次号
     * @return 同步结果消息，成功返回"同步成功"，失败返回错误信息
     */
    public String syncSingleEntry( String importSeqNo) {
        try {
            // 构建CMS接口2请求参数
            JSONObject requestParam = buildCmsSingleRequest(importSeqNo);

            // 调用CMS接口2进行同步
            boolean syncSuccess = processCMSInterface2Single(requestParam, importSeqNo);

            if (syncSuccess) {
                return ResourceBundleUtil.getString("batchImportEntry.success.sync");
            } else {
                return ResourceBundleUtil.getString("batchImportEntry.error.syncInterfaceException");
            }

        } catch (Exception e) {
            logger.error("同步入账结果失败: " + e.getMessage(), e);
            return ResourceBundleUtil.getString("batchImportEntry.error.syncFailed") + "：" + e.getMessage();
        }
    }

    /**
     * 构建同步CMS请求参数（单个）
     */
    private JSONObject buildCmsSingleRequest(String importSeqNo) {
        JSONObject req = new JSONObject();
        req.put("SubTenantId", "1");
        req.put("CompanyCode", "08611");
        req.put("BranchCode", "1");

        JSONObject data = new JSONObject();
        data.put("batchNumb", importSeqNo);
        req.put("Data", data);

        return req;
    }

    /**
     * CMS接口2同步处理（单个）
     */
    private boolean processCMSInterface2Single(JSONObject requestParam, String importSeqNo) {
        try {
            String getUrl = TaskConstant.props.getProperty("CORE_BATCH_IMPORT_GET_URL");
            String batchNumb = ((JSONObject) requestParam.get("Data")).optString("batchNumb");
            JSONObject queryReq = new JSONObject();
            queryReq.put("SubTenantId", requestParam.get("SubTenantId"));
            queryReq.put("CompanyCode", requestParam.get("CompanyCode"));
            queryReq.put("BranchCode", requestParam.get("BranchCode"));
            JSONObject data = new JSONObject();
            data.put("batchNumb", batchNumb);
            queryReq.put("Data", data);

            String queryRespStr = null;
            try {
                String body = queryReq.toString();
                // 记录接口2请求日志
                writeCoreBatchLog(batchNumb + "_SYNC_TWO_REQ", body);
                List<String> list = new ArrayList<String>();
                list.add(body);
                queryRespStr = HttpUtils.getInstance().postJSONString(getUrl, list);
                // 记录接口2响应日志
                writeCoreBatchLog(batchNumb + "_SYNC_TWO_RESP", queryRespStr);
            } catch (Exception e) {
                logger.error("CMS接口2同步调用失败: " + e.getMessage(), e);
//                // 更新状态为F（接口不通）
//                updateEntryResult(entry.getBatchAccountId(), "F", ResourceBundleUtil.getString("batchImportEntry.error.syncInterfaceException"));
                return false;
            }

            // 检查响应内容是否为空
            if (StringUtils.isEmpty(queryRespStr)) {
                logger.error("CMS接口2同步返回内容为空");
                return false;
            }
            
            JSONObject queryResp = JSONObject.fromObject(queryRespStr);
            String status = String.valueOf(queryResp.opt("Status"));

            if ("-1".equals(status)) {
                // 返回Status=-1，则重新走一遍CMS接口1和接口2的流程
                logger.info("同步调用CMS接口2返回Status=-1，不做处理");
//                return reprocessCMSInterfacesSingle(requestParam, entry);
                return false;
            } else if ("1".equals(status) && queryResp.has("Data") && queryResp.optString("Data").length()>50) {
                // 返回Status=1，则按照接口2结果更新
                return processCMSInterface2SingleResults(queryResp, importSeqNo);
            }

            return false;
        } catch (Exception e) {
            logger.error("CMS接口2同步处理失败: " + e.getMessage(), e);
            return false;
        }
    }


    /**
     * 为同步操作构建CMS接口1请求参数（单个）
     * 注意：ReceiptDate使用数据库中已保存的ENTRY_DATE
     */
    private HashMap buildCMSInterface1SingleRequestForSync(BatchImportEntry entry) {
        HashMap req = new HashMap();
        req.put("SubTenantId", "1");
        req.put("CompanyCode", "08611");
        req.put("BranchCode", "1");

        JSONObject data = new JSONObject();
        data.put("batchNumb", entry.getImportSeqNo());
        data.put("totalRecords", "1");
        final Date bizDate = SchedulerService.getBizDate("0001");
        BigDecimal totalAmt = entry.getAmount();
        data.put("batchAmt", totalAmt != null ? totalAmt.doubleValue() : 0.0);

        JSONArray details = new JSONArray();
        JSONObject detail = new JSONObject();
        detail.put("TransactionNumber", entry.getRemittanceTimeSeqNo());
        
        // ReceiptDate使用数据库中已保存的ENTRY_DATE,没有就new 一个
        if (entry.getEntryDate() == null) {
            entry.setEntryDate(new Date());
        }
//        String receiptDate = new SimpleDateFormat("yyyy-MM-dd").format(entry.getEntryDate());
        detail.put("ReceiptDate", DateUtils.format(bizDate, "yyyy-MM-dd"));
        
        detail.put("ContractNumber", entry.getContractNo());
        detail.put("UserName", entry.getCmsPerson());
        detail.put("PayeeBankName", entry.getPayeeBankName());
        detail.put("PayeeBankBranchName", entry.getPayeeBranchName());
        detail.put("PayeeBankBSB", entry.getBsb());
        detail.put("PayeeBankAccountNo", entry.getPayeeAccount());
        detail.put("ReceiptAmount", entry.getAmount() != null ? entry.getAmount().doubleValue() : 0.0);
        detail.put("RemittanceAccount", entry.getPayAccount());
        details.add(detail);

        data.put("ReceiptDetail", details);
        req.put("Data", data);

        return req;
    }

    /**
     * CMS接口1同步处理（单个）
     */
    private boolean processCMSInterface1SingleSync(HashMap requestParam, BatchImportEntry entry) {
        try {
            String postUrl = TaskConstant.props.getProperty("CORE_BATCH_IMPORT_POST_URL");
            String respStr = null;
            String batchNumb = entry.getImportSeqNo();

            try {
                String body = JSONObject.fromObject(requestParam).toString();
                // 记录接口1请求日志
                writeCoreBatchLog(batchNumb + "_SYNC_ONE_REQ", body);
                List<String> list = new ArrayList<String>();
                list.add(body);
                respStr = HttpUtils.getInstance().postJSONString(postUrl, list);
                // 记录接口1响应日志
                writeCoreBatchLog(batchNumb + "_SYNC_ONE_RESP", respStr);
            } catch (Exception e) {
                logger.error("CMS接口1同步调用失败: " + e.getMessage(), e);
                // 更新状态为F（接口不通）
                updateEntryResult(entry.getBatchAccountId(), "F", 
                    ResourceBundleUtil.getString("batchImportEntry.error.syncInterfaceException"));
                return false;
            }

            // 检查响应内容是否为空
            if (StringUtils.isEmpty(respStr)) {
                logger.error("CMS接口1同步返回内容为空");
                updateEntryResult(entry.getBatchAccountId(), "F", 
                    ResourceBundleUtil.getString("batchImportEntry.error.syncInterfaceException"));
                return false;
            }

            JSONObject postResp = JSONObject.fromObject(respStr);
            String status = String.valueOf(postResp.opt("Status"));

            if ("1".equals(status)) {
                // 接口1成功，更新状态为P，同时更新ENTRY_DATE为当前系统时间
                updateEntryResult(entry.getBatchAccountId(), "P", "");
                return true;
            } else if ("-1".equals(status)) {
                // 接口1失败，更新状态为N，同时更新ENTRY_DATE为当前系统时间
                String message = postResp.optString("Message", "CMS接口1验证失败");
                updateEntryResult(entry.getBatchAccountId(), "N", "{interface1:{message:" + message + "}}");
                return false;
            }

            return false;
        } catch (Exception e) {
            logger.error("CMS接口1同步处理失败: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理CMS接口2同步结果（单个）
     */
    private boolean processCMSInterface2SingleResults(JSONObject response, String importSeqNo) {
        try {
            JSONArray dataArray = JSONArray.fromObject(response.get("Data"));
            Map<String, String> codeMsg = buildCmsCodeMap();
            SQL sql = SQL.begin()
                    .sql("from BatchImportEntry where importSeqNo = ?",  importSeqNo)
                    .end();

            List<BatchImportEntry> entryList =  HibernateTemplateEx.getInstance().findByHQL(sql);

            // 将entryList转换成map，key是 importSeqNo_remittanceTimeSeqNo_contractNo，value是 BatchImportEntry
            Map<String, BatchImportEntry> entryMap = new HashMap<String, BatchImportEntry>();
            for (BatchImportEntry entry : entryList) {
                String key = entry.getImportSeqNo() + "_" + entry.getRemittanceTimeSeqNo() + "_" + entry.getContractNo();
                entryMap.put(key, entry);
            }

            for (int i = 0; i < dataArray.size(); i++) {
                JSONObject item = dataArray.getJSONObject(i);
                String contractNo = item.optString("ContractNumber");
                String transactionNumber = item.optString("TransactionNumber");
                String resultCode = item.optString("ResultCode");
                BatchImportEntry entry = entryMap.get(importSeqNo + "_" + transactionNumber + "_" + contractNo);
                // 检查是否是当前记录
                if (entry != null) {
                    String entryResult = "";

                    if ("0".equals(resultCode)) {
                        entryResult = "N";
                    } else if ("10".equals(resultCode)) {
                        entryResult = "Y";
                    }else{
                        // 未知的ResultCode，记录日志并跳过
                        logger.warn("未知的ResultCode: " + resultCode + ", contractNo: " + contractNo);
                        continue; // 跳过这条记录，继续处理下一条
                    }
                    // 只有当entryResult不为空时才更新
                    if (StringUtils.isNotEmpty(entryResult)) {
                        // 更新状态
                        updateEntryResult(entry.getBatchAccountId(), entryResult, codeMsg.get(resultCode));
                        return true;
                    }
                }
            }

            return false;
        } catch (Exception e) {
            logger.error("处理CMS接口2同步结果失败: " + e.getMessage(), e);
            return false;
        }
    }


    /**
     * 批量入账导入文件解析和初步验证
     * 功能说明：
     * 1. 解析Excel文件，提取入账数据
     * 2. 进行数据格式验证和业务规则验证
     * 3. 检查本次导入数据中的流水号重复
     * 4. 检查与历史数据的流水号重复（合同存在的情况下）
     * 5. 根据核销状态分类数据（核销前/核销后/合同不存在）
     * 6. 生成导入结果统计信息
     * 注意：
     * - 此方法只进行数据验证，不保存到数据库
     * - 批次号将在用户确认导入时生成，避免浪费批次号
     * - 验证失败的数据会在备注中显示具体错误信息
     * - 验证成功的数据状态为"待提交"，等待用户确认
     *
     * @param file 上传的文件对象
     * @param currUserId 当前操作用户ID
     * @return 处理结果列表，包含：
     *         - 统计信息（totalCount, validationSuccessCount等）
     *         - 每条数据的验证结果和错误信息
     * @throws FileNotFoundException 文件未找到异常
     * @throws IOException IO异常
     */
    public List<HashMap<String,String>> importEntryFile(File file, String currUserId)
            throws FileNotFoundException, IOException {

        List<HashMap<String,String>> rsList = parseFile(file);
        List<HashMap<String,String>> returnList = new ArrayList<HashMap<String,String>>();

        if (rsList.get(0).containsKey("errorStr")){
            return rsList;
        }

        // 数据校验和处理
        int totalCount = 0;
        int beforeWriteoffSuccessCount = 0;
        int beforeWriteoffFailCount = 0;
        int afterWriteoffSuccessCount = 0;
        int afterWriteoffFailCount = 0;
        int contractNotExistCount = 0;  // 合同不存在数量

        // 第一步：检查本次导入数据中的流水号重复
        Map<String, Integer> currentImportSeqMap = new HashMap<String, Integer>();
        for (HashMap rsMap : rsList) {
            String remittanceTimeSeqNo = (String) rsMap.get("remittanceTimeSeqNo");
            if (StringUtils.isNotEmpty(remittanceTimeSeqNo)) {
                Integer count = currentImportSeqMap.get(remittanceTimeSeqNo);
                currentImportSeqMap.put(remittanceTimeSeqNo, count == null ? 1 : count + 1);
            }
        }

        for (Iterator iterator = rsList.iterator(); iterator.hasNext();) {
            HashMap<String,String> rsMap = (HashMap<String,String>) iterator.next();
            totalCount++;

            // 数据清洗
            cleanData(rsMap);
            // 校验数据（包含流水号重复校验）
            String validationResult = validateDataForImport(rsMap, currentImportSeqMap);
            rsMap.put("validationResult", validationResult);

            String writeoffStatus = rsMap.get("writeoffStatus");
            if (StringUtils.isEmpty(validationResult)) {
                // 校验成功（合同存在的情况下）
                if ("N".equals(writeoffStatus)) {
                    // 未核销合同的验证成功
                    beforeWriteoffSuccessCount++;
                } else if ("Y".equals(writeoffStatus)) {
                    // 已核销合同的验证成功
                    afterWriteoffSuccessCount++;
                }
            }else{
                // 校验失败 - WCS验证不通过（合同存在但其他验证失败）
                if ("N".equals(writeoffStatus)) {
                    // 未核销合同的验证失败
                    beforeWriteoffFailCount++;
                } else if ("Y".equals(writeoffStatus)) {
                    // 已核销合同的验证失败
                    afterWriteoffFailCount++;
                } else if ("E".equals(writeoffStatus)) {
                    // 合同不存在 - 本身就是校验不通过，统计到合同不存在数量
                    contractNotExistCount++;
                    rsMap.put("submitResult", "N"); // 提交结果为失败
                    rsMap.put("entryResult", "N");  // 入账结果为失败
                }
                rsMap.put("remark", "{WSC:" + validationResult + "}");
            }
            // 自动补全收款银行信息
            autoFillBankInfo(rsMap);
            // 注意：importSeqNo将在确认导入时设置
            returnList.add(rsMap);
        }

        // 对数据进行排序：备注列非空的排在前面
        Collections.sort(returnList, new Comparator<HashMap>() {
            @Override
            public int compare(HashMap o1, HashMap o2) {
                String remark1 = (String) o1.get("remark");
                String remark2 = (String) o2.get("remark");

                // 如果o1有备注而o2没有备注，o1排在前面
                if (StringUtils.isNotEmpty(remark1) && StringUtils.isEmpty(remark2)) {
                    return -1;
                }
                // 如果o2有备注而o1没有备注，o2排在前面
                if (StringUtils.isEmpty(remark1) && StringUtils.isNotEmpty(remark2)) {
                    return 1;
                }
                // 如果都有备注或都没有备注，保持原有顺序
                return 0;
            }
        });

        // 设置统计信息
        HashMap<String,String> summaryMap = new HashMap<String,String>();
        summaryMap.put("totalCount", totalCount+"");
        summaryMap.put("totalCountText", BatchImportEntryI18nUtil.getSummaryMessage("totalCount"));
        summaryMap.put("beforeWriteoffSuccessCount", beforeWriteoffSuccessCount+"");
        summaryMap.put("beforeWriteoffSuccessCountText", BatchImportEntryI18nUtil.getSummaryMessage("beforeWriteoffSuccessCount"));
        summaryMap.put("beforeWriteoffFailCount", beforeWriteoffFailCount+"");
        summaryMap.put("beforeWriteoffFailCountText", BatchImportEntryI18nUtil.getSummaryMessage("beforeWriteoffFailCount"));
        summaryMap.put("afterWriteoffSuccessCount", afterWriteoffSuccessCount+"");
        summaryMap.put("afterWriteoffSuccessCountText", BatchImportEntryI18nUtil.getSummaryMessage("afterWriteoffSuccessCount"));
        summaryMap.put("afterWriteoffFailCount", afterWriteoffFailCount+"");
        summaryMap.put("afterWriteoffFailCountText", BatchImportEntryI18nUtil.getSummaryMessage("afterWriteoffFailCount"));
        summaryMap.put("contractNotExistCount", contractNotExistCount+"");
        summaryMap.put("contractNotExistCountText", BatchImportEntryI18nUtil.getSummaryMessage("contractNotExistCount"));
        summaryMap.put("isSummary", "true");
        returnList.add(0, summaryMap);
        return returnList;
    }

    /**
     * 确认导入处理 - 执行实际的数据库操作和外部接口调用
     * 功能说明：
     * 1. 生成批次号，为所有数据分配统一的导入批次标识
     * 2. 重新进行WCS验证，确保数据完整性
     * 3. 在事务中批量保存数据到BD_IMPORTENTRY_BATCH表
     * 4. 处理核销前数据：调用CMS接口进行入账操作
     * 5. 处理核销后数据：新增还款登记记录
     * 6. 生成最终的处理结果统计
     * 7. 从数据库查询最新状态返回给前端
     * 事务处理：
     * - 数据保存使用事务，确保要么全部成功要么全部失败
     * - CMS接口调用不在事务中，避免长时间占用数据库连接
     * - 如果CMS接口调用失败，记录错误信息但不回滚整个事务
     * 数据分类：
     * - 核销前数据（writeoffStatus="N"）：调用CMS接口进行入账
     * - 核销后数据（writeoffStatus="Y"）：新增还款登记
     * - 合同不存在（writeoffStatus="E"）：直接标记为失败
     * - 验证失败数据：标记为失败，在备注中记录错误原因
     *
     * @param dataList 从导入结果页面传递的数据列表
     * @param currUserId 当前操作用户ID
     * @return 处理结果列表，包含：
     *         - 统计信息（totalCount, validationSuccessCount等）
     *         - 每条数据的最终处理结果和状态
     */
    public List<Map<String, String>> confirmImport(final List<HashMap<String,String>> dataList, String currUserId) {
        List<Map<String, String>> resultList = new ArrayList<Map<String,String>>();
        final String userId = currUserId;

        // 生成导入批次号
        final String importSeqNo = generateImportSeqNo();
        logger.info("确认导入时生成批次号: " + importSeqNo);

        int totalCount = 0;
        int validationSuccessCount = 0;
        int beforeCmsSuccessCount = 0;
        int beforeCmsFailCount = 0;
        int contractNotExistCount = 0;  // 合同不存在数量

        // 使用final修饰符，因为需要在内部类中访问
        final int[] afterWcsSuccessCount = {0};
        final int[] afterWcsFailCount = {0};

        List<HashMap<String,String>> beforeCmsList = new ArrayList<HashMap<String,String>>(); // 核销前数据列表
        final List<HashMap<String,String>> afterWcsList = new ArrayList<HashMap<String,String>>();  // 核销后数据列表，需要final因为内部类要访问

        // 第一步：数据预处理和分类
        for (Iterator iterator = dataList.iterator(); iterator.hasNext();) {
            final HashMap<String,String> dataMap = (HashMap<String,String>) iterator.next();

            if (dataMap.containsKey("isSummary")) {
                continue; // 跳过统计信息
            }

            totalCount++;

            // 设置批次号
            dataMap.put("importSeqNo", importSeqNo);

            // 重新进行WCS验证（确保数据完整性）
            // 为什么这里重新验证1. 时间窗口问题 2. 并发场景示例 3. 为了将验证结果保存到数据库中
            String validationResult = validateDataForImport(dataMap,null);
            //核销状态（Y-已核销 N-未核销 E-不明确）
            String writeoffStatus = dataMap.get("writeoffStatus");

            //验证不通过
            if (StringUtils.isNotEmpty(validationResult)){
                // WCS验证失败（合同存在但其他验证失败），保存到失败列表，初始状态为N-失败
                dataMap.put("validationResult", validationResult);
                dataMap.put("entryResult", "N");
                dataMap.put("submitResult", "N");
                dataMap.put("remark", "{WSC:" + validationResult + "}");
                // 统计核销前/后的验证失败数
                if ("E".equals(writeoffStatus)) {
                    // 先检查合同是否存在  合同不存在 - 单独统计
                    contractNotExistCount++;
                    dataMap.put("validationResult", "合同不存在");
                    dataMap.put("entryResult", "N");
                    dataMap.put("submitResult", "N");
                    dataMap.put("remark", "{WSC:合同不存在}");
                    logger.warn("合同不存在: " + dataMap.get("contractNo"));
                }  else if ("N".equals(writeoffStatus)) {
                    beforeCmsFailCount++;
                } else if ("Y".equals(writeoffStatus)) {
                    afterWcsFailCount[0]++;
                }
                logger.warn("WCS验证失败: " + validationResult + ", 数据: " + dataMap);
            }else{
                    //验证通过
                    // WCS验证成功，初始状态为E-入库
                    validationSuccessCount++;
                    dataMap.put("entryResult", "E");
                    dataMap.put("remark", "");
                    dataMap.put("submitResult", "Y");
                    if ("N".equals(writeoffStatus)) {
                        // 核销前数据 - 需要调用CMS接口
                        beforeCmsList.add(dataMap);
                        beforeCmsSuccessCount++; // 统计核销前验证成功数
                    } else if ("Y".equals(writeoffStatus)) {
                        // 核销后数据 - 需要新增还款登记
                        afterWcsList.add(dataMap);
                    }
            }
            resultList.add(dataMap);
        }

        try {
            // 第二步：整体事务处理 - 批量插入到批量入账表
            HibernateTemplateEx.getInstance().runInTransaction(
                    new HibernateRunnable() {
                        @Override
                        public Object doInHibernate(Session session)
                                throws HibernateException {

                            // 批量保存所有数据（包括验证成功和失败的）
                            saveAllBatchImportEntries(dataList, userId, session);

                            // 处理核销后数据 - 新增还款登记表记录
                            for (HashMap dataMap : afterWcsList) {
                                try {
                                    boolean wcsResult = processWCSEntryInTransaction(dataMap, userId, session);
                                    if (wcsResult) {
                                        afterWcsSuccessCount[0]++; // 使用数组访问方式
                                        updateEntryResultInTransaction((String) dataMap.get("batchAccountId"), "P",
                                                ResourceBundleUtil.getString("batchImportEntry.success.wcsEntry"), session);
                                    } else {
                                        afterWcsFailCount[0]++; // 使用数组访问方式
                                        updateEntryResultInTransaction((String) dataMap.get("batchAccountId"), "N",
                                                ResourceBundleUtil.getString("batchImportEntry.error.wcsEntryFailed"), session);
                                    }
                                } catch (Exception e) {
                                    afterWcsFailCount[0]++; // 使用数组访问方式
                                    updateEntryResultInTransaction((String) dataMap.get("batchAccountId"), "N",
                                            ResourceBundleUtil.getString("batchImportEntry.error.processException") + "：" + e.getMessage(), session);
                                    logger.error("处理核销后数据失败: " + e.getMessage(), e);
                                }
                            }

                            return null;
                        }
                    });

            // 第三步：处理核销前数据 - 调用CMS接口（不在事务中）
            if (!beforeCmsList.isEmpty()) {
                try {
                    JSONObject requestParam = buildCmsBatchRequest(beforeCmsList);
                    // 调用CMS接口一进行验证
                    boolean submitted = processCMSInterface1(requestParam);//返回的是接口一，是否调通，不通的情况已经在方法里面处理过了。

                    // 注意：beforeCmsSuccessCount和beforeCmsFailCount已经在数据预处理阶段统计完成
                    // 这里不需要重新统计，因为统计的是WCS验证结果，不是CMS接口结果

                    // 如果CMS接口一调用成功，继续调用接口二进行轮询
                    if (submitted) {
                        processCMSInterface2(requestParam);// 接口二调通，根据ResultCode结果，根据批量入账结果：  在方法里面处理了。
                    }
                } catch (Exception e) {
                    logger.error("调用核心系统接口一或者接口二失败: " + e.getMessage(), e);
                }
            }

        } catch (Exception e) {
            // 整体事务失败，所有数据都应该回滚
            logger.error("确认导入整体事务失败: " + e.getMessage(), e);
            throw new RuntimeException("确认导入失败: " + e.getMessage(), e);
        }

        // 添加统计信息
        HashMap summaryMap = new HashMap();
        summaryMap.put("totalCount", totalCount);
        summaryMap.put("totalCountText", BatchImportEntryI18nUtil.getSummaryMessage("totalCount"));
        summaryMap.put("validationSuccessCount", validationSuccessCount);
        summaryMap.put("validationSuccessCountText", BatchImportEntryI18nUtil.getSummaryMessage("validationSuccessCount"));
        summaryMap.put("beforeCmsSuccessCount", beforeCmsSuccessCount);
        summaryMap.put("beforeCmsSuccessCountText", BatchImportEntryI18nUtil.getSummaryMessage("beforeCmsSuccessCount"));
        summaryMap.put("beforeCmsFailCount", beforeCmsFailCount);
        summaryMap.put("beforeCmsFailCountText", BatchImportEntryI18nUtil.getSummaryMessage("beforeCmsFailCount"));
        summaryMap.put("afterWcsSuccessCount", afterWcsSuccessCount[0]); // 使用数组访问方式
        summaryMap.put("afterWcsSuccessCountText", BatchImportEntryI18nUtil.getSummaryMessage("afterWcsSuccessCount"));
        summaryMap.put("afterWcsFailCount", afterWcsFailCount[0]); // 使用数组访问方式
        summaryMap.put("afterWcsFailCountText", BatchImportEntryI18nUtil.getSummaryMessage("afterWcsFailCount"));
        summaryMap.put("contractNotExistCount", contractNotExistCount);
        summaryMap.put("contractNotExistCountText", BatchImportEntryI18nUtil.getSummaryMessage("contractNotExistCount"));
        summaryMap.put("isSummary", true);

        // 第四步：从数据库查询最新数据返回给前端（确保显示的是数据库中的最新状态）
        try {
            // 继续处理
            if (StringUtils.isNotEmpty(importSeqNo)) {
                // 从数据库查询最新的数据
                Map<String, String> queryParams = new HashMap<String, String>();
                queryParams.put("importSeqNo", importSeqNo);

                List<Map<String, String>> latestDataList = queryBatchEntriesForDownload(queryParams);

                // 清空resultList，重新填充最新数据
                resultList.clear();

                // 添加最新的数据
                for (Map<String, String> data : latestDataList) {
                    resultList.add(data);
                }

                logger.info("从数据库查询最新数据成功，导入批次号: " + importSeqNo + ", 记录数: " + latestDataList.size());
            }

        } catch (Exception e) {
            logger.error("查询最新数据失败: " + e.getMessage(), e);
            // 如果查询失败，继续使用原有数据
        }

        resultList.add(0, summaryMap);
        return resultList;
    }

    /**
     * 解析Excel文件
     */
    private List<HashMap<String,String>> parseFile(File file) throws FileNotFoundException, IOException {
        List<HashMap<String,String>> rsList = new ArrayList<HashMap<String,String>>();

        try {
            FileInputStream fis = new FileInputStream(file);
            Workbook workbook = null;

            String fileName = file.getName();
            if (fileName.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis);
            } else if (fileName.endsWith(".xls")) {
                workbook = new HSSFWorkbook(fis);
            } else {
                HashMap<String,String> errorMap = new HashMap<String,String>();
                errorMap.put("errorStr", ResourceBundleUtil.getString("batchImportEntry.error.fileFormat"));
                rsList.add(errorMap);
                return rsList;
            }

            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getLastRowNum();
            Date now = new Date();
            String nowStr = DateUtils.format(now, "yyyy-MM-dd");
            // 从第2行开始读取数据（第1行为表头）
            for (int i = 1; i <= rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                HashMap<String,String> rowMap = new HashMap<String,String>();

                // 读取各列数据
                rowMap.put("xuhao", getCellValue(row.getCell(0))); // 序号
                rowMap.put("timestamp", getCellValue(row.getCell(1))); // 时间戳
                rowMap.put("payAccountName", getCellValue(row.getCell(2))); // 付方账户名称
                rowMap.put("payAccount", getCellValue(row.getCell(3))); // 付方账号
                rowMap.put("transactionSeqNo", getCellValue(row.getCell(4))); // 交易流水号

                rowMap.put("remittanceTimeSeqNo", getCellValue(row.getCell(5)).trim()); // 汇款时间+流水号
                rowMap.put("amount", getCellValue(row.getCell(6))); // 金额
                rowMap.put("contractNo", getCellValue(row.getCell(7))); // 入账合同编号
                rowMap.put("customerName", getCellValue(row.getCell(8))); // 客户姓名
                rowMap.put("cmsPerson", getCellValue(row.getCell(9))); // CMS入账员
                rowMap.put("reviewerPerson", getCellValue(row.getCell(10))); // 核销复核员
                rowMap.put("inputPerson", getCellValue(row.getCell(11))); // 核销录入员
                rowMap.put("payeeBankName", getCellValue(row.getCell(12))); // 收款银行
                rowMap.put("entryDate", nowStr); // 导入的时候就填写当前时间，后面都不用再判断了

                rsList.add(rowMap);
            }
            fis.close();
        } catch (Exception e) {
            HashMap<String,String> errorMap = new HashMap<String,String>();
            errorMap.put("errorStr", ResourceBundleUtil.getString("batchImportEntry.error.fileParse") + "：" + e.getMessage());
            rsList.add(errorMap);
        }
        return rsList;
    }

    /**
     * 获取单元格值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case Cell.CELL_TYPE_STRING:
                return cell.getStringCellValue().trim();
            case Cell.CELL_TYPE_NUMERIC:
                // 对于金额列（第6列），保留两位小数
                if (cell.getColumnIndex() == 6) {
                    DecimalFormat df = new DecimalFormat("#0.00");
                    return df.format(cell.getNumericCellValue());
                } else {
                    DecimalFormat df = new DecimalFormat("#");
                    return df.format(cell.getNumericCellValue());
                }
            case Cell.CELL_TYPE_BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case Cell.CELL_TYPE_FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * 数据清洗
     */
    private void cleanData(HashMap<String,String> dataMap) {
        // 去除空格和换行符
        for (String key : dataMap.keySet()) {
            Object value = dataMap.get(key);
            if (value instanceof String) {
                String strValue = ((String) value).replaceAll("\\s", "").replaceAll("\\n", "").replaceAll("\\r", "");
                dataMap.put(key, strValue);
            }
        }

        // 汇款时间+流水号转换为文本
        String remittanceTimeSeqNo = dataMap.get("remittanceTimeSeqNo");
        if (StringUtils.isNotEmpty(remittanceTimeSeqNo)) {
            dataMap.put("remittanceTimeSeqNo", remittanceTimeSeqNo);
        }

        // 金额保留两位小数，四舍五入
        String amountStr = dataMap.get("amount");
        if (StringUtils.isNotEmpty(amountStr)) {
            BigDecimal amount = roundAmount(amountStr);
            if (amount != null) {
                dataMap.put("amount", amount+"");
                logger.debug("金额处理: " + amountStr + " -> " + amount);
            }
        }
    }

    /**
     * 根据合同编号，获取案件ID
     */
    private String getCaseIdByContractNo(String contractNo) {
        try {
            SQL sql = SQL.begin()
                    .sql("SELECT CASE_ID FROM CM_CONTRACT_SUM WHERE CONTRACT_NO = ?", contractNo)
                    .end();

            String caseId = (String)JdbcTemplateEx.getInstance().queryForObject(sql.getText(), sql.getParamsArray(), String.class);
            return caseId;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
    /**
     * 自动补全银行信息
     */
    private void autoFillBankInfo(HashMap<String,String> dataMap) {
        String payeeBankName = dataMap.get("payeeBankName");
        if (StringUtils.isNotEmpty(payeeBankName)) {
            // 根据ListEnum.xml中的配置自动补全
            Map<String, String> bankInfo = getBankInfoFromEnum(payeeBankName);
            if (bankInfo != null) {
                dataMap.put("payeeBranchName", bankInfo.get("branchName"));
                dataMap.put("bsb", bankInfo.get("bsb"));
                dataMap.put("payeeAccount", bankInfo.get("account"));
            }
        }
    }

    /**
     * 从枚举配置中获取银行信息
     * 根据ListEnum.xml中的payeeBankDetails配置自动补全银行信息
     */
    private Map<String, String> getBankInfoFromEnum(String bankName) {
        try {
            Map<String, String> bankInfo = new HashMap<String, String>();
            // 尝试从ListEnum.xml中读取payeeBankDetails枚举配置
            Map<String,String> payeeBankDetails = EnumLoader.getInstance().loadByName("payeeBankDetails").getDataMap();
            String bankValueStr = payeeBankDetails.get(bankName);
            if(StringUtils.isNotBlank(bankValueStr)){
                String[] bankValues = bankValueStr.split("_");
                if(bankValues.length >= 3){
                    bankInfo.put("branchName", bankValues[0]);
                    bankInfo.put("bsb", bankValues[1]);
                    bankInfo.put("account", bankValues[2]);
                    return bankInfo;
                }
            }else{
                logger.debug("listEnum.xml中没有找到银行: " + bankName );
            }

        } catch (Exception e) {
            logger.error("获取银行配置失败：" + e.getMessage(), e);
            // 异常时也使用硬编码映射作为备选方案
        }
        return null;
    }



    /**
     * 生成导入批次号
     */
    private String generateImportSeqNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());

        try {
            // 查询当天已有的最大序号
            SQL sql = SQL.begin()
                    .sql("SELECT MAX(SUBSTR(IMPORT_SEQ_NO, 9, 3)) FROM BD_IMPORTENTRY_BATCH WHERE SUBSTR(IMPORT_SEQ_NO, 1, 8) = ?", dateStr)
                    .end();

            String maxSeqStr = (String) JdbcTemplateEx.getInstance().queryForObject(sql.getText(), sql.getParamsArray(), String.class);
            int nextSeq = 1;

            if (StringUtils.isNotEmpty(maxSeqStr)) {
                nextSeq = Integer.parseInt(maxSeqStr) + 1;
            }

            return dateStr + String.format("%03d", nextSeq);
        } catch (Exception e) {
            return dateStr + "001";
        }
    }

    /**
     * 调用接口一，没有出错，调通了，获取了返回值，就返回true，没有调通，网络超时或者异常，就返回false。
     * CMS接口1处理 - cms核心系统批量入账接口
     * 3.1 接口一不通，设为F，流程结束
     * 3.2 接口一调通，校验不通过设为N，校验通过设为P
     * 3.3 接口一成功：根据Status=1，代表数据都验证成功了，此时需要更新批量入账表中此次导入的数据，将入账状态字段全部设为P（PENDING）-待入账（调用接口1校验通过）
     * 如果部分或者全部验证失败的话，根据Status=-1，代表至少有部分数据都验证失败了，更新到批量入账表将返回的验证失败的数据，入账结果字段设为N（入账失败）备注字段json中增加interface1属性，标记cms核心系统接口一验证失败的原因，格式：{interface1：{messageCode:Message}}
     * 更新到批量入账表将没有返回的入账数据的入账状态字段标记为：P（PENDING）-待入账（调用接口1校验通过）
     */
    private boolean processCMSInterface1(JSONObject requestParam) {
        // requestParam与CMS批导入请求模式匹配
        lastBatchResultMap.clear();
        // Log request
        String batchNumb = ((JSONObject) requestParam.get("Data")).optString("batchNumb");
        String requestStr = requestParam.toString();
        writeCoreBatchLog(batchNumb+"_ONE_REQ", requestStr);
        String postUrl = TaskConstant.props.getProperty("CORE_BATCH_IMPORT_POST_URL");
        String respStr = null;

        try {
            List<String> requestParams= new ArrayList<String>();
            requestParams.add(requestStr);
            respStr = HttpUtils.getInstance().postJSONString(postUrl, requestParams);
        } catch (Exception e) {
            // 接口一不通，设为F，流程结束
            logger.error("CMS接口1调用失败: " + e.getMessage(), e);
            interface1ErrorMarkAllFirstError(requestParam, "调核心接口失败导致");
            return false;
        }
        writeCoreBatchLog(batchNumb+"_ONE_RESP", respStr);

        // 解析接口一响应
        JSONObject postResp = JSONObject.fromObject(respStr);
        String status = String.valueOf(postResp.getString("Status"));

        if ("1".equals(status)) {
            // 接口一成功：数据都验证成功了，将入账状态字段全部设为P（PENDING）-待入账（调用接口1校验通过）
            markAllAsPendingFromRequest(requestParam);
        } else if ("-1".equals(status)) {
            // 接口一失败：部分或者全部验证失败
            processCMSInterface1Failures(requestParam, postResp);
        } else {
            // 其他状态码，标记全部失败 根本就没有其他状态码
            logger.error("CMS接口1调用返回错误的状态码: " + status);
            markAllAsNoFromRequest(requestParam);
        }
        return true;
    }

    /**
     * CMS接口2处理 - cms核心系统入账查询接口（接口能调通的话，每1分钟调用一次，直至只有0和10，最高轮询10次调用）
     * 轮询逻辑：
     * 1. 接口能调通的话，每1分钟调用一次，最高轮询10次
     * 2. 如果接口2返回Status为1且Data是一个数组，且Data数组中所有数据的ResultCode属性均不为1的话，就结束轮询
     * 3. 如果接口不通，状态不变，保留N和P，流程结束
     * 4. 根据ResultCode结果更新批量入账结果：
     *    - ResultCode=0，则设为N（失败）
     *    - ResultCode=1，则设为R（入账中）
     *    - ResultCode=10，则设为Y（成功）
     */
    private void processCMSInterface2(JSONObject requestParam) {
        String getUrl = TaskConstant.props.getProperty("CORE_BATCH_IMPORT_GET_URL");
        String batchNumb = ((JSONObject) requestParam.get("Data")).optString("batchNumb");

        // 固定轮询2次调用，每10分钟调用一次
        int maxRetries = 4;
        int retryIntervalMinutes = 5;
        int times = 0;

        for (int i = 0; i < maxRetries; i++) {
//            if (i > 0) {
                try {
                    Thread.sleep(retryIntervalMinutes * 60 * 1000); // 等待10分钟
                } catch (InterruptedException ie) {
                    logger.warn("轮询等待被中断: " + ie.getMessage());
                }
//            }
            times = i+1;
            logger.info("CMS接口2 开始第"+times+"次轮询");
            JSONObject queryReq = new JSONObject();
            queryReq.put("SubTenantId", requestParam.get("SubTenantId"));
            queryReq.put("CompanyCode", requestParam.get("CompanyCode"));
            queryReq.put("BranchCode", requestParam.get("BranchCode"));
            JSONObject data = new JSONObject();
            data.put("batchNumb", batchNumb);
            queryReq.put("Data", data);
            String requestStr = queryReq.toString();
            writeCoreBatchLog(batchNumb+"_TWO_REQ_"+times, requestStr);
            String queryRespStr;
            try {
                List<String> requestParams= new ArrayList<String>();
                requestParams.add(requestStr);
                queryRespStr = HttpUtils.getInstance().postJSONString(getUrl, requestParams);
                logger.info("CMS接口2 结束第"+times+"次轮询");
            } catch (Exception e) {
                // 接口不通，状态不变，保留N和P，流程结束
                logger.error("CMS接口2调用失败: " + e.getMessage(), e);
                return;
            }
            writeCoreBatchLog(batchNumb+"_TWO_RESP_"+times, queryRespStr);

            JSONObject queryResp = JSONObject.fromObject(queryRespStr);
            String status = String.valueOf(queryResp.opt("Status"));

            if ("1".equals(status) && queryResp.has("Data") && queryResp.optString("Data").length()>50) {

                // 处理当前结果
                processCMSInterface2Results(requestParam, queryResp);

            } else if ("-1".equals(status)) {
                // 接口二失败，可能是没有调用接口一，也可能是调用了接口一，但是全部数据都没有通过验证
                logger.warn("CMS接口2返回失败: " + queryResp.optString("Message"));
                return;
            }

            // 继续下一轮轮询
        }

        // 轮询结束仍未获取到结果
        logger.warn("CMS接口2轮询结束，未获取到最终结果");
    }

    /**
     * 检查CMS接口2返回的Data数组中所有数据的ResultCode是否都不为1
     * 如果所有数据的ResultCode都不为1（即都为0或10），则返回true，表示可以结束轮询
     * 如果还有数据的ResultCode为1，则返回false，表示需要继续轮询
     *
     * @param response CMS接口2的响应数据
     * @return true表示可以结束轮询，false表示需要继续轮询
     */
    private boolean checkAllResultCodesNotOne(JSONObject response) {
        try {
            if (!response.has("Data") || response.get("Data") == null) {
                return false;
            }

            JSONArray dataArray = JSONArray.fromObject(response.get("Data"));
            if (dataArray == null || dataArray.size() == 0) {
                return false;
            }

            // 检查所有数据的ResultCode
            for (int i = 0; i < dataArray.size(); i++) {
                JSONObject item = dataArray.getJSONObject(i);
                String resultCode = item.optString("ResultCode");

                // 如果发现任何一条数据的ResultCode为1，则不能结束轮询
                if ("1".equals(resultCode)) {
                    return false;
                }
            }

            // 所有数据的ResultCode都不为1（即都为0或10），可以结束轮询
            return true;
        } catch (Exception e) {
            logger.error("检查ResultCode失败: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理CMS接口1的验证失败情况，其实这种情况，可能也有部分是成功的。
     * 根据Status=-1，代表至少有部分数据都验证失败了，TransactionNumber是失败的数据，MessageCode和Message是失败的提示信息。
     * 更新到批量入账表将返回的验证失败的数据，入账结果字段设为N（入账失败）备注字段json中增加interface1属性，标记cms核心系统接口一验证失败的原因，格式：{interface1：{messageCode:Message}}
     * 更新到批量入账表将没有返回的入账数据的入账状态字段标记为：P（PENDING）-待入账（调用接口1校验通过）
     */
    private void processCMSInterface1Failures(JSONObject requestParam, JSONObject response) {
        Map<String, String> remittanceTimeSeqNoBidMap = buildContractToBatchIdMapFromRequest(requestParam);
        Set<String> failedremittanceTimeSeqNo = new HashSet<String>();
        // 处理返回的失败数据
        if (response.has("Data") && response.optString("Data").length()>50) {
            JSONArray dataArray = JSONArray.fromObject(response.get("Data"));
            for (int i = 0; i < dataArray.size(); i++) {
                JSONObject item = dataArray.getJSONObject(i);
                String transactionNumber = item.optString("TransactionNumber");
                String messageCode = String.valueOf(item.opt("MessageCode"));
                String message = item.optString("Message", "");
                failedremittanceTimeSeqNo.add(transactionNumber);
                String batchAccountId =  remittanceTimeSeqNoBidMap.get(transactionNumber);
                if (StringUtils.isNotEmpty(batchAccountId)) {
                    // 使用JSON格式保存备注，与同步功能保持一致
                    String jsonRemark = "{interface1:{messageCode:" + messageCode + ",message:" + message + "}}";
                    updateEntryResult(batchAccountId, "N", jsonRemark);
                    lastBatchResultMap.put(batchAccountId, "N");
                }
            }
        }

        // 处理没有返回失败信息的数据，标记为P（PENDING）
        for (Map.Entry<String, String> entry : remittanceTimeSeqNoBidMap.entrySet()) {
            String remittanceTimeSeqNo = entry.getKey();
            String batchAccountId = entry.getValue();
            if (!failedremittanceTimeSeqNo.contains(remittanceTimeSeqNo)) {
                updateEntryResult(batchAccountId, "P", "待入账");
                lastBatchResultMap.put(batchAccountId, "P");
            }
        }
    }

    /**
     * 标记所有数据为PENDING状态
     * 功能说明：
     * 1. 从请求参数中构建合同号到批量入账ID的映射
     * 2. 遍历所有合同，将对应的批量入账记录状态更新为P（PENDING-待入账）
     * 3. 更新lastBatchResultMap缓存，用于后续结果统计
     * 使用场景：CMS接口1调用成功时，所有数据都通过验证，标记为待入账状态
     *
     * @param requestParam CMS接口请求参数，包含批次号和合同信息
     */
    private void markAllAsPendingFromRequest(JSONObject requestParam) {
        Map<String, String> remittanceTimeSeqNoBidMap = buildContractToBatchIdMapFromRequest(requestParam);
        for (Map.Entry<String, String> entry : remittanceTimeSeqNoBidMap.entrySet()) {
            String batchAccountId = entry.getValue();
            updateEntryResult(batchAccountId, "P", "待入账");
            lastBatchResultMap.put(batchAccountId, "P");
        }
    }

    /**
     * 标记所有数据为NO状态
     * 功能说明：
     * 1. 从请求参数中构建合同号到批量入账ID的映射
     * 2. 遍历所有合同，将对应的批量入账记录状态更新为N（NO-失败）
     * 3. 更新lastBatchResultMap缓存，用于后续结果统计
     * 使用场景：CMS接口1调用成功时，返回非法Status，不是1和-1
     *
     * @param requestParam CMS接口请求参数，包含批次号和合同信息
     */
    private void markAllAsNoFromRequest(JSONObject requestParam) {
        Map<String, String> remittanceTimeSeqNoBidMap = buildContractToBatchIdMapFromRequest(requestParam);
        for (Map.Entry<String, String> entry : remittanceTimeSeqNoBidMap.entrySet()) {
            String batchAccountId = entry.getValue();
            updateEntryResult(batchAccountId, "N", "接口1的Status非法");
            lastBatchResultMap.put(batchAccountId, "N");
        }
    }

    /**
     * 处理CMS接口2的结果
     * 功能说明：
     * 1. 解析CMS接口2返回的JSON数据，获取每个合同的处理结果
     * 2. 根据ResultCode更新对应的批量入账记录状态：
     *    - ResultCode=0：设为N（入账失败）
     *    - ResultCode=1：设为R（入账中）
     *    - ResultCode=10：设为Y（入账成功）
     * 3. 设置相应的备注信息，记录CMS系统返回的错误码和消息
     * 4. 更新lastBatchResultMap缓存，用于后续结果统计
     *
     * @param requestParam CMS接口请求参数，包含批次号和合同信息
     * @param response CMS接口2的响应数据，包含每个合同的处理结果
     */
    private void processCMSInterface2Results(JSONObject requestParam, JSONObject response) {
        JSONArray dataArray = JSONArray.fromObject(response.get("Data"));
        Map<String, String> remittanceTimeSeqNoBidMap = buildContractToBatchIdMapFromRequest(requestParam);
        Map<String, String> codeMsg = buildCmsCodeMap();
        for (int i = 0; i < dataArray.size(); i++) {
            JSONObject item = dataArray.getJSONObject(i);
            String transactionNumber = item.optString("TransactionNumber");
            String resultCode = item.optString("ResultCode");
            String batchAccountId = remittanceTimeSeqNoBidMap.get(transactionNumber);
            if (StringUtils.isNotEmpty(batchAccountId)) {
                String entryResult = "";
                String remark = "";
                if ("0".equals(resultCode)) {
                    entryResult = "N";
                } else if ("10".equals(resultCode)) {
                    entryResult = "Y";
                } else {
                    // 未知的ResultCode，记录日志并跳过
                    logger.warn("未知的ResultCode: " + resultCode + ", transactionNumber: " + transactionNumber);
                    continue; // 跳过这条记录，继续处理下一条
                }
                // 只有当entryResult不为空时才更新
                if (StringUtils.isNotEmpty(entryResult)) {
                    updateEntryResult(batchAccountId, entryResult, codeMsg.get(resultCode));
                    lastBatchResultMap.put(batchAccountId, entryResult);
                }
            }
        }
    }

    private void writeCoreBatchLog(String prefix, String content) {
        try {
            String path = TaskConstant.props.getProperty("CORE_BATCH_IMPORT_LOG_PATH");
            if (StringUtils.isEmpty(path)) {
                return;
            }
            File dir = new File(path);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String fileName = prefix+"_"+new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date()) + ".log";
            File file = new File(dir, fileName);
            FileWriter fw;
            BufferedWriter bw;
            if(!file.getParentFile().exists()){
                file.getParentFile().mkdirs();
            }
            if(!file.exists()){		//文件不存在
                file.createNewFile();
                fw = new FileWriter(file.getAbsoluteFile());
                bw = new BufferedWriter(fw);
                bw.write(content);
                bw.close();

            }
            else{
                fw = new FileWriter(file.getAbsoluteFile(),true);
                bw = new BufferedWriter(fw);
                bw.write("\r\n"+"\r\n"+content);
                bw.close();
                fw.close();
            }
        } catch (Exception ignore) {
            ignore.printStackTrace();
        }
    }

    private JSONObject buildCmsBatchRequest(List<HashMap<String,String>> beforeCmsList) {
        JSONObject req = new JSONObject();
        req.put("SubTenantId", "1");
        req.put("CompanyCode", "08611");
        req.put("BranchCode", "1");
        final Date bizDate = SchedulerService.getBizDate("0001");
        JSONObject data = new JSONObject();
        String importSeqNo = beforeCmsList.get(0).get("importSeqNo");
        data.put("batchNumb", importSeqNo);
        //参数实例中totalRecords 是字符串
        data.put("totalRecords", beforeCmsList.size()+"");

        BigDecimal totalAmt = new BigDecimal("0.00");
        JSONArray details = new JSONArray();
        for (HashMap<String,String> m : beforeCmsList) {
            JSONObject jsonObject = new JSONObject();
            //汇款时间+流水号
            jsonObject.put("TransactionNumber", m.get("remittanceTimeSeqNo"));
            //入账时间
//            String receiptDate = m.get("entryDate");
            jsonObject.put("ReceiptDate", DateUtils.format(bizDate, "yyyy-MM-dd"));
            jsonObject.put("ContractNumber", m.get("contractNo"));
            jsonObject.put("UserName", m.get("cmsPerson"));//cms入账员
            jsonObject.put("PayeeBankName", m.get("payeeBankName"));
            jsonObject.put("PayeeBankBranchName", m.get("payeeBranchName"));
            jsonObject.put("PayeeBankBSB", m.get("bsb"));
            //收款账号
            jsonObject.put("PayeeBankAccountNo", m.get("payeeAccount"));
            String amountStr = m.get("amount");
            BigDecimal amt;
            if (StringUtils.isNotBlank(amountStr)) {
                amt = new BigDecimal(amountStr);
                jsonObject.put("ReceiptAmount", amt.doubleValue());
                totalAmt = totalAmt.add(amt);
            } else {
                jsonObject.put("ReceiptAmount", 0.0);
            }
            //付款账号
            jsonObject.put("RemittanceAccount", m.get("payAccount"));
            details.add(jsonObject);
        }
        data.put("batchAmt", totalAmt.doubleValue());
        data.put("ReceiptDetail", details);
        req.put("Data", data);
        return req;
    }

    private Map<String, String> buildCmsCodeMap() {
        Map<String, String> map = new HashMap<String, String>();
        map.put("0", "0-General Processing Error");
        map.put("1", "1-Receipts are successfully settled.");
        map.put("2", "2-Invalid Company Code");
        map.put("3", "3-Invalid Branch Code");
        map.put("4", "4-Invalid Sub-tenant ID");
        map.put("5", "5-Transaction number already exists.");
        map.put("6", "6-Contract Number is invalid.");
        map.put("7", "7-Total receipt amount is inconsistent.");
        map.put("8", "8-Provided user is not a valid application/domain user");
        map.put("9", "9-Transaction number is null");
        map.put("10", "10-Receipt posted successfully");
        return map;
    }

    /**
     * 返回map
     * key:remittanceTimeSeqNo;// 汇款时间+流水号  唯一的
     * value:主键bid
     */
    private Map<String, String>  buildContractToBatchIdMapFromRequest(JSONObject requestParam) {
        Map<String, String> remittanceTimeSeqNoBidMap = new HashMap<String, String>();
        JSONObject data = (JSONObject) requestParam.get("Data");
        JSONArray arr = data.getJSONArray("ReceiptDetail");
        for (int i = 0; i < arr.size(); i++) {
            String importSeqNo = data.optString("batchNumb");
            JSONObject json = arr.getJSONObject(i);
            String contractNo = json.optString("ContractNumber");
            String remittanceTimeSeqNo = json.optString("TransactionNumber");
            try {
                SQL sql = SQL.begin()
                        .sql("SELECT BATCH_ACCOUNT_ID FROM BD_IMPORTENTRY_BATCH WHERE CONTRACT_NO = ? AND IMPORT_SEQ_NO = ? AND REMITTANCE_TIME_SEQ_NO = ? ORDER BY CREATE_TIME DESC", contractNo, importSeqNo,remittanceTimeSeqNo)
                        .end();
                String bid = (String) JdbcTemplateEx.getInstance().queryForObject(sql.getText(), sql.getParamsArray(), String.class);
                if (StringUtils.isNotEmpty(bid)) {
                    remittanceTimeSeqNoBidMap.put(remittanceTimeSeqNo,bid);
                }
            } catch (Exception ignore) {
                ignore.printStackTrace();
            }
        }
        return remittanceTimeSeqNoBidMap;
    }

    /**
     *
     * @param requestParam
     * @param msg
     */
    private void interface1ErrorMarkAllFirstError(JSONObject requestParam, String msg) {
        Map<String, String> remittanceTimeSeqNoBidMap = buildContractToBatchIdMapFromRequest(requestParam);
        for (Map.Entry<String, String> e : remittanceTimeSeqNoBidMap.entrySet()) {
            updateEntryResult(e.getValue(), "F", msg);
            lastBatchResultMap.put(e.getValue(), "F");
        }
    }

    /**
     * 更新入账结果
     */
    private void updateEntryResult(final String batchAccountId, final String entryResult, final String remark) {
        try {
            HibernateTemplateEx.getInstance().runInTransaction(
                    new HibernateRunnable() {
                        @Override
                        public Object doInHibernate(Session session)
                                throws HibernateException {

                            SQL sql = SQL.begin()
                                    .sql("from BatchImportEntry where batchAccountId = ?", batchAccountId)
                                    .end();

                            BatchImportEntry entry = (BatchImportEntry) HibernateTemplateEx.getInstance().findOneByHql(sql);
                            if (entry != null) {
                                entry.setEntryResult(entryResult);
                                entry.setRemark(remark);
                                entry.setUpdateTime(DateUtils.getSysTimestamp());
                                HibernateTemplateEx.getInstance().save(entry);
                            }

                            return null;
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 查询批量入账记录
     */
    public List<Map<String, Object>> queryBatchEntries(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BD_IMPORTENTRY_BATCH WHERE 1=1 ");

        List<Object> paramList = new ArrayList<Object>();

        if (params.get("entryDateFrom") != null) {
            sql.append(" AND ENTRY_DATE >= ? ");
            paramList.add(params.get("entryDateFrom"));
        }

        if (params.get("entryDateTo") != null) {
            sql.append(" AND ENTRY_DATE <= ? ");
            paramList.add(params.get("entryDateTo"));
        }

        if (params.get("remittanceTimeSeqNo") != null) {
            sql.append(" AND REMITTANCE_TIME_SEQ_NO LIKE ? ");
            paramList.add("%" + params.get("remittanceTimeSeqNo") + "%");
        }

        if (params.get("contractNo") != null) {
            sql.append(" AND CONTRACT_NO = ? ");
            paramList.add(params.get("contractNo"));
        }

        if (params.get("entryResult") != null) {
            sql.append(" AND ENTRY_RESULT = ? ");
            paramList.add(params.get("entryResult"));
        }

        if (params.get("payeeBankName") != null) {
            sql.append(" AND PAYEE_BANK_NAME LIKE ? ");
            paramList.add("%" + params.get("payeeBankName") + "%");
        }

        if (params.get("cmsPerson") != null) {
            sql.append(" AND CMS_PERSON = ? ");
            paramList.add(params.get("cmsPerson"));
        }

        if (params.get("writeoffStatus") != null) {
            sql.append(" AND WRITEOFF_STATUS = ? ");
            paramList.add(params.get("writeoffStatus"));
        }
        if (params.get("importSeqNo") != null) {
            sql.append(" AND IMPORT_SEQ_NO = ? ");
            paramList.add(params.get("importSeqNo"));
        }
        sql.append(" ORDER BY CREATE_TIME DESC ");

        return JdbcTemplateEx.getInstance().queryForList(sql.toString(), paramList.toArray());
    }

    /**
     * 金额四舍五入到两位小数
     * @param amount 原始金额
     * @return 四舍五入后的金额
     */
    public static BigDecimal roundAmount(BigDecimal amount) {
        if (amount == null) {
            return null;
        }
        return amount.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 金额四舍五入到两位小数（字符串输入）
     * @param amountStr 原始金额字符串
     * @return 四舍五入后的金额
     */
    public static BigDecimal roundAmount(String amountStr) {
        if (StringUtils.isEmpty(amountStr)) {
            return null;
        }
        try {
            // 去除可能的货币符号和千分位分隔符
            String cleanAmountStr = amountStr.replaceAll("[^\\d.-]", "");
            return new BigDecimal(cleanAmountStr).setScale(2, BigDecimal.ROUND_HALF_UP);
        } catch (Exception e) {
            logger.warn("金额格式错误: " + amountStr + ", 错误信息: " + e.getMessage());
            return null;
        }
    }

    /**
     * 导入时的数据校验
     * 1.金额校验
     * 2.入账合同(合同号码)校验
     * 3.汇款时间+流水号重复校验校验(非空)
     * 4.合同是否存在校验，并合同核销状态
     * 5.CMS入账员校验
     * 6.收款银行校验
     * 7.销复核员校验
     * 8.核销录入员校验
     * 9.付方账户名称校验
     * 10.主借人姓名校验
     * 11.汇款时间+流水号重复校验校验(与模板中数据对比校验)
     * 12.汇款时间+流水号重复校验校验(与历史数据对比校验)
     * @param dataMap 数据Map
     * @param currentImportSeqMap 本次导入的流水号统计Map
     * @return 验证错误信息，如果为空则表示验证通过
     */
    private String validateDataForImport(HashMap<String,String> dataMap, Map<String, Integer> currentImportSeqMap) {
        StringBuilder errorMsg = new StringBuilder();
        ContractSum caseSum = null;
        // 1.金额校验
        String amountStr = dataMap.get("amount");
        if (StringUtils.isEmpty(amountStr)) {
            errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.amountFormat")).append(";");
        } else {
            // 尝试将字符串转换为 BigDecimal，验证格式是否正确
            try {
                BigDecimal amount = new BigDecimal(amountStr);
                // 检查是否为负数
                if (amount.compareTo(BigDecimal.ZERO) < 0) {
                    errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.amountFormat")).append(";");
                }
                // 检查小数位数（最多 2 位）
                else if (amount.scale() > 2) {
                    errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.amountFormat")).append(";");
                }
            } catch (NumberFormatException e) {
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.amountFormat")).append(";");
            }
        }

        //2.入账合同(合同号码)校验
        if (StringUtils.isEmpty(dataMap.get("contractNo"))) {
            errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.contractNoEmpty")).append(";");
        }
        //3.汇款时间+流水号重复校验校验
        String remittanceTimeSeqNo = dataMap.get("remittanceTimeSeqNo");
        if (StringUtils.isEmpty(remittanceTimeSeqNo)) {
            errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.remittanceTimeSeqNoEmpty")).append(";");
        }
        //4.合同是否存在校验，并合同核销状态
        String contractNo = dataMap.get("contractNo");
        if (StringUtils.isEmpty(contractNo)) {
            errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.contractNoEmpty")).append(";");
            return errorMsg.toString();
        }else{
            SQL caseSumSql = SQL.begin().sql(" from ContractSum where contractNo=?",contractNo).end();
            caseSum=(ContractSum) HibernateTemplateEx.getInstance().findOneByHql(caseSumSql);
            if(caseSum == null){
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.contractNotExist")).append(";");
                dataMap.put("writeoffStatus", "E");//表示合同不存在
                return errorMsg.toString();
            }else{
                dataMap.put("writeoffStatus", "Y".equals(caseSum.getWriteOffFlag()) ? "Y" : "N");
            }
        }
        //4.1.合同状态不允许为"20-Current"
        if("20".equals(caseSum.getRequestStatusCde())){
            errorMsg.append("Current not allowed").append(";");
            return errorMsg.toString();
        }
        String writeoffStatus = dataMap.get("writeoffStatus");
        // 根据核销状态进行不同的字段校验
        if ("N".equals(writeoffStatus)) {
            //5.CMS入账员校验
            if (StringUtils.isEmpty(dataMap.get("cmsPerson"))) {
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.cmsPersonEmpty")).append(";");
            }
            //6.收款银行校验
            if (StringUtils.isEmpty(dataMap.get("payeeBankName"))) {
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.payeeBankNameEmpty")).append(";");
            }

        } else if ("Y".equals(writeoffStatus)) {
            SQL regionWriteoffSpecialistSql = SQL.begin()
                    .sql("SELECT USER_ID FROM SM_USER_POSITION WHERE POSITION_ID = 'GAC1020600'")
                    .end();
            List<Map<String,String>> regionWriteoffSpecialistList = JdbcTemplateEx.getInstance().find(regionWriteoffSpecialistSql);

            // 将区域核销专员 userId 列表转换为 Set，便于快速查找
            Set<String> regionWriteoffSpecialistUserIds = new HashSet<String>();
            if (regionWriteoffSpecialistList != null && !regionWriteoffSpecialistList.isEmpty()) {
                for (Map<String,String> specialistMap : regionWriteoffSpecialistList) {
                    String userId = specialistMap.get("USER_ID");
                    if (StringUtils.isNotBlank(userId)) {
                        regionWriteoffSpecialistUserIds.add(userId);
                    }
                }
            }
            //7.核销复核员校验
            String reviewerPerson = dataMap.get("reviewerPerson");
            if (StringUtils.isEmpty(reviewerPerson)) {
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.reviewerPersonEmpty")).append(";");
            }else{
                //7.1 还要验证核销复核员是否有区域核销专员
                if (isNotRegionWriteoffSpecialist(reviewerPerson, regionWriteoffSpecialistUserIds)) {
                    errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.reviewerPersonNotWriteOff")).append(";");
                }
            }
            //8.核销录入员校验
            String inputPerson = dataMap.get("inputPerson");
            if (StringUtils.isEmpty(inputPerson)) {
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.inputPersonEmpty")).append(";");
            }else{
                //8.1 还要验证核销录入员是否有区域核销专员
                if (isNotRegionWriteoffSpecialist(inputPerson, regionWriteoffSpecialistUserIds)) {
                    errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.inputPersonNotWriteOff")).append(";");
                }
            }
            //9.付方账户名称校验
            if (StringUtils.isEmpty(dataMap.get("payAccountName"))) {
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.payAccountNameEmpty")).append(";");
            }
        }

        //10.主借人姓名校验
        if (!StringUtils.equals(caseSum.getBusinessPartnerName(), dataMap.get("customerName"))) {
            errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.customerNameMismatch")).append(";");
        }

        if (StringUtils.isNotBlank(remittanceTimeSeqNo)) {
            //11.汇款时间+流水号重复校验校验(与模板中数据对比校验)
            Integer count = null;
            if(currentImportSeqMap != null){
                count = currentImportSeqMap.get(remittanceTimeSeqNo);
            }
            if (count != null && count > 1) {
                errorMsg.append(ResourceBundleUtil.getString("batchImportEntry.error.remittanceTimeSeqNoDuplicateInTemplate")).append(";");
            } else {
                //12.汇款时间+流水号重复校验校验(与历史数据对比校验)
                String duplicateCheckResult = checkRemittanceTimeSeqNoDuplicateForImport(remittanceTimeSeqNo, writeoffStatus);
                if (StringUtils.isNotEmpty(duplicateCheckResult)) {
                    errorMsg.append(duplicateCheckResult).append(";");
                }
            }
        }
        return errorMsg.toString();
    }

    /**
     * 验证用户是否不是区域核销专员权限
     * @param userId 用户 ID
     * @param regionWriteoffSpecialistUserIds 区域核销专员用户 ID 集合
     * @return 如果不是区域核销专员返回 true，否则返回 false
     */
    private boolean isNotRegionWriteoffSpecialist(String userId, Set<String> regionWriteoffSpecialistUserIds) {
        return regionWriteoffSpecialistUserIds == null || !regionWriteoffSpecialistUserIds.contains(userId);
    }
    /**
     * 导入时的汇款时间+流水号重复校验（与历史数据）
     * 核销前的还要和以往"入账成功"的进行校验
     * 核销后的则要和WCS历史数据的"备注"字段进行校验--"与历史流水号重复"
     *
     * @param remittanceTimeSeqNo 汇款时间+流水号
     * @param writeoffStatus 核销状态
     * @return 重复校验错误信息，如果为空则表示无重复
     */
    private String checkRemittanceTimeSeqNoDuplicateForImport(String remittanceTimeSeqNo, String writeoffStatus) {
        try {
            if ("N".equals(writeoffStatus)) {
                // 核销前
                //查询不是入账失败的数据
                SQL sql = SQL.begin()
                        .sql("SELECT COUNT(*) FROM BD_IMPORTENTRY_BATCH WHERE REMITTANCE_TIME_SEQ_NO = ? AND ENTRY_RESULT != 'N'", remittanceTimeSeqNo.trim())
                        .end();

                int count = JdbcTemplateEx.getInstance().queryForInt(sql.getText(), sql.getParamsArray());
                if (count > 0) {
                    return ResourceBundleUtil.getString("batchImportEntry.error.remittanceTimeSeqNoDuplicateAndNotFailed");
                }
            } else if ("Y".equals(writeoffStatus)) {
                // 核销后：和WCS历史数据的"备注"字段进行校验（还款登记表中的备注字段）
                // 查询还款登记表中是否已存在相同的流水号
                SQL sql = SQL.begin()
                        .sql("SELECT COUNT(*) FROM BD_REPAY_ENTRY WHERE REMARK = ?" ,remittanceTimeSeqNo.trim() )
                        .end();

                int count = JdbcTemplateEx.getInstance().queryForInt(sql.getText(), sql.getParamsArray());
                if (count > 0) {
                    return ResourceBundleUtil.getString("batchImportEntry.error.remittanceTimeSeqNoDuplicateWithHistory");
                }
            }
        } catch (Exception e) {
            logger.error("导入时流水号重复校验失败: " + e.getMessage(), e);
            return ResourceBundleUtil.getString("batchImportEntry.error.remittanceTimeSeqNoDuplicateException");
        }

        return "";
    }

    /**
     * 批量保存所有批量入账记录（在事务中）
     * 功能说明：
     * 1. 遍历所有数据列表，跳过统计信息
     * 2. 根据验证结果设置初始状态：
     *    - WCS验证成功：初始状态为E-入库，提交结果为Y
     *    - WCS验证失败：初始状态为N-失败，提交结果为N，备注格式为{WSC:错误原因}
     * 3. 设置创建时间、更新时间、创建用户等基础信息
     * 4. 保存到数据库并设置返回结果的ID
     *
     * @param dataList 数据列表，包含所有待保存的批量入账记录
     * @param userId 用户ID，用于设置创建用户和更新用户
     * @param session Hibernate会话，用于在同一事务中执行数据库操作
     */
    private void saveAllBatchImportEntries(List<HashMap<String,String>> dataList, String userId, Session session) {
        for (HashMap<String,String> dataMap : dataList) {
            if (dataMap.containsKey("isSummary")) {
                continue; // 跳过统计信息
            }

            BatchImportEntry entry = new BatchImportEntry();
            entry.setImportSeqNo( dataMap.get("importSeqNo"));
            entry.setPayAccountName( dataMap.get("payAccountName"));
            entry.setPayAccount( dataMap.get("payAccount"));
            entry.setTransactionSeqNo( dataMap.get("transactionSeqNo"));
            entry.setRemittanceTimeSeqNo( dataMap.get("remittanceTimeSeqNo"));
            BigDecimal amount = BigDecimal.ZERO;
            // 确保金额四舍五入到两位小数
            if(StringUtils.isNotEmpty(dataMap.get("amount") )){
                amount = new BigDecimal(dataMap.get("amount"));
            }
            amount = roundAmount(amount);
            entry.setAmount(amount);

            entry.setContractNo( dataMap.get("contractNo"));
            entry.setCustomerName( dataMap.get("customerName"));
            entry.setCmsPerson( dataMap.get("cmsPerson"));
            entry.setReviewerPerson( dataMap.get("reviewerPerson"));
            entry.setInputPerson( dataMap.get("inputPerson"));
            entry.setPayeeBankName( dataMap.get("payeeBankName"));
            entry.setPayeeBranchName( dataMap.get("payeeBranchName"));
            entry.setBsb( dataMap.get("bsb"));
            entry.setPayeeAccount( dataMap.get("payeeAccount"));
            entry.setWriteoffStatus(dataMap.get("writeoffStatus"));

            // 根据验证结果设置初始状态
            String validationResult =  dataMap.get("validationResult");
            if (StringUtils.isEmpty(validationResult)) {
                // WCS验证成功，初始状态为E-入库
                entry.setSubmitResult("Y");
                entry.setEntryResult("E");
                entry.setRemark("");
            } else {
                // WCS验证失败，初始状态为N-失败
                entry.setSubmitResult("N");
                entry.setEntryResult("N");
                entry.setRemark("{WSC:" + validationResult + "}");
            }
            Timestamp now = DateUtils.getSysTimestamp();
            if(dataMap.get("entryDate") != null){
                String entryDate = dataMap.get("entryDate");
                try{
                    Date date = new SimpleDateFormat("yyyy-MM-dd").parse(entryDate);
                    now = new Timestamp(date.getTime());
                }catch (Exception e){
                    logger.warn("日期格式转换失败，使用当前系统时间。entryDate: " + entryDate + ", 错误: " + e.getMessage());
                }
            }
            entry.setEntryDate(now);
            entry.setCreateUser(userId);
            entry.setCreateTime(now);
            entry.setUpdateUser(userId);
            entry.setUpdateTime(now);
            session.save(entry);

            // 设置返回结果的ID
            dataMap.put("batchAccountId", entry.getBatchAccountId());
        }
    }

    /**
     * 在事务中处理WCS还款登记
     * 功能说明：
     * 1. 创建RepayEntryWriteOff还款登记记录
     * 2. 设置合同号、还款金额（四舍五入到两位小数）
     * 3. 设置入账标识为N（未复核）、用户ID、入账时间
     * 4. 保存到数据库
     * 注意：此方法在事务中执行，确保与批量入账记录在同一事务中
     *
     * @param dataMap 数据Map，包含合同号、金额等信息
     * @param userId 用户ID，用于设置创建用户
     * @param session Hibernate会话，用于在同一事务中执行数据库操作
     * @return 处理是否成功，true表示成功，false表示失败
     */
    private boolean processWCSEntryInTransaction(HashMap<String,String> dataMap, String userId, Session session) {
        try {
            RepayEntryWriteOff repayEntry = new RepayEntryWriteOff();
            repayEntry.setContractNo( dataMap.get("contractNo"));

            // 确保金额四舍五入到两位小数
            BigDecimal amount = BigDecimal.ZERO;
            if(dataMap.get("amount") != null){
                amount = new BigDecimal(dataMap.get("amount")) ;
            }
            repayEntry.setRepaymentAmt(amount.doubleValue());
            // 已入账标识(未复核N，已复核P，已入账Y)
            repayEntry.setEntryFlag("N");
            repayEntry.setUserId(dataMap.get("inputPerson"));
            repayEntry.setCheckUser(dataMap.get("reviewerPerson"));
            repayEntry.setPositionId("GAC1020600");
            // 付方账户名称
            repayEntry.setRepaymentPnme( dataMap.get("payAccountName"));
            //案件ID
            repayEntry.setCaseId(getCaseIdByContractNo(( dataMap.get("contractNo"))));
            Date now = new Date();
            //还款时间
            repayEntry.setEntryTime(now);
            //入账时间
            repayEntry.setRepayEntryTime(now);
            //,这里存储汇款时间+流水号  这里是核销后的则需要和WCS历史数据的“备注”字段进行校验  也就是还款登记表中得备注字段--“与历史流水号重复”
            repayEntry.setRemark(dataMap.get("remittanceTimeSeqNo"));
            session.save(repayEntry);

            return true;
        } catch (Exception e) {
            logger.error("处理WCS还款登记失败: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * 在事务中更新入账结果
     * 功能说明：
     * 1. 根据批量入账ID查找对应的BatchImportEntry记录
     * 2. 更新入账结果状态和备注信息
     * 3. 更新修改时间为当前系统时间
     * 4. 保存到数据库
     * 注意：此方法在事务中执行，确保与其他数据库操作在同一事务中
     *
     * @param batchAccountId 批量入账ID，用于查找对应的入账记录
     * @param entryResult 入账结果，可能的值：E-入库，N-失败，P-待入账，F-接口不通，R-入账中，Y-入账成功
     * @param remark 备注信息，用于记录详细的错误信息或处理结果
     * @param session Hibernate会话，用于在同一事务中执行数据库操作
     */
    private void updateEntryResultInTransaction(String batchAccountId, String entryResult, String remark, Session session) {
        try {
            SQL sql = SQL.begin()
                    .sql("from BatchImportEntry where batchAccountId = ?", batchAccountId)
                    .end();

            BatchImportEntry entry = (BatchImportEntry) HibernateTemplateEx.getInstance().findOneByHql(sql);
            if (entry != null) {
                entry.setEntryResult(entryResult);
                entry.setRemark(remark);
                entry.setUpdateTime(DateUtils.getSysTimestamp());
                session.update(entry);
            }
        } catch (Exception e) {
            logger.error("更新入账结果失败: " + e.getMessage(), e);
        }
    }

    /**
     * 查询批量入账记录（用于下载Excel，按导入顺序排序）
     * @param params 查询参数
     * @return 查询结果列表
     */
    public List<Map<String, String>> queryBatchEntriesForDownload(Map<String, String> params) {
        try {
            String importSeqNo = params.get("importSeqNo");
            List<Object> paramList = new ArrayList<Object>();
            // 构建查询SQL，按照导入顺序排序（使用BATCH_ACCOUNT_ID排序，因为它是按插入顺序生成的）
            SQL sql = SQL.begin()
                    .sql("SELECT t.BATCH_ACCOUNT_ID, t.IMPORT_SEQ_NO, t.ENTRY_DATE, t.CONTRACT_NO, ")
                    .sql("t.REMITTANCE_TIME_SEQ_NO, t.AMOUNT, t.PAY_ACCOUNT_NAME, t.CUSTOMER_NAME, ")
                    .sql("t.CMS_PERSON, t.REVIEWER_PERSON, t.INPUT_PERSON, t.PAYEE_BANK_NAME, ")
                    .sql("t.SUBMIT_RESULT, t.ENTRY_RESULT, t.REMARK ")
                    .sql("FROM BD_IMPORTENTRY_BATCH t ")
                    .sql("WHERE t.IMPORT_SEQ_NO = ? ")
                    .sql("ORDER BY t.BATCH_ACCOUNT_ID ASC") // 按照批量入账ID升序排序，保持导入时的顺序
                    .end();
            paramList.add(importSeqNo);
            sql.setParams(paramList);
            List<Map<String, Object>> resultList = JdbcTemplateEx.getInstance().queryForList(
                    sql.getText(), sql.getParamsArray());

            // 转换字段名为小写格式，与JSP页面保持一致
            List<Map<String, String>> convertedResultList = new ArrayList<Map<String, String>>();
            for (Map<String, Object> data : resultList) {
                Map<String, String> convertedData = new HashMap<String, String>();
                Date entryDate = (Date) data.get("ENTRY_DATE");
                if(entryDate!= null){
                    convertedData.put("entryDate", DateUtils.format(entryDate, "yyyy-MM-dd"));
                }else{
                    entryDate = new Date();
                }
                String strEntryDate = DateUtils.format(entryDate, "yyyy-MM-dd");
                convertedData.put("entryDate", strEntryDate);
                convertedData.put("contractNo", data.get("CONTRACT_NO")+"");
                convertedData.put("remittanceTimeSeqNo", data.get("REMITTANCE_TIME_SEQ_NO")+"");
                convertedData.put("amount", data.get("AMOUNT")+"");
                convertedData.put("payAccountName", data.get("PAY_ACCOUNT_NAME")+"");
                convertedData.put("customerName", data.get("CUSTOMER_NAME")+"");
                convertedData.put("payeeBankName", data.get("PAYEE_BANK_NAME")+"");
                convertedData.put("cmsPerson", data.get("CMS_PERSON")+"");
                convertedData.put("inputPerson", data.get("INPUT_PERSON")+"");
                convertedData.put("reviewerPerson", data.get("REVIEWER_PERSON")+"");
                convertedData.put("submitResult", data.get("SUBMIT_RESULT")+"");
                convertedData.put("entryResult", data.get("ENTRY_RESULT")+"");
                convertedData.put("remark", data.get("REMARK")+"");
                convertedData.put("importSeqNo", data.get("IMPORT_SEQ_NO")+"");
                convertedResultList.add(convertedData);
            }

            logger.info("查询批量入账记录成功，导入批次号: " + importSeqNo + ", 记录数: " + convertedResultList.size());
            return convertedResultList;

        } catch (Exception e) {
            logger.error("查询批量入账记录失败: " + e.getMessage(), e);
            return new ArrayList<Map<String, String>>();
        }
    }
}