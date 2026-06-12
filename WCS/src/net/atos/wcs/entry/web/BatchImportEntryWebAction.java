package net.atos.wcs.entry.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.atos.wcs.outsorc.web.OutImportExportWebAction;
import net.atos.wcs.study.utils.FileButFixUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import com.oreilly.servlet.MultipartRequest;
import net.atos.wcs.entry.service.BatchImportEntryHandler;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;
import workbench.utils.ResourceBundleUtil;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import org.apache.log4j.Logger;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 批量入账导入功能Web控制器
 * 功能概述：
 * 负责处理批量入账导入功能的所有HTTP请求，包括：
 * 1. 文件上传和解析
 * 2. 数据验证和结果显示
 * 3. 确认导入和数据库操作
 * 4. 结果查询和Excel下载
 * 主要流程：
 * 1. actPreImport() -> 显示导入页面
 * 2. actBatchImport() -> 处理文件上传，调用importEntryFile()进行验证
 * 3. actConfirmImport() -> 处理确认导入，调用confirmImport()执行数据库操作
 * 4. actPreQuery() -> 查询历史导入记录
 * 5. actDownloadQueryResult() -> 下载Excel结果文件
 *
 */
public class BatchImportEntryWebAction extends DaoWebAction {
    private static final Logger logger = Logger.getLogger(BatchImportEntryWebAction.class);
    private static final String MODEL_ID = "2000004056";
    private static final String MODEL_NAME = "批量入账";

    /**
     * 显示批量入账导入页面
     * 功能：跳转到batchImportEntry.jsp页面，显示文件上传界面
     * 用户在此页面选择Excel文件进行批量入账导入
     *
     * @return 跳转到导入页面
     */
    public Object actPreImport() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        return finish();
    }
    /**
     * 查询历史批量入账导入记录
     * 功能：
     * 1. 查询BD_IMPORTENTRY_BATCH表中的所有历史导入记录
     * 2. 按入账日期和批次ID倒序排列，最新记录在前
     * 3. 支持分页显示，使用标准的页面分页组件
     * 4. 显示字段包括：批次号、入账日期、合同号、流水号、金额等
     * 用途：用户可以在导入页面查看历史导入记录，了解之前的导入情况
     *
     * @return 跳转到查询结果页面
     */
    public Object actPreQuery() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        // 页面加载时自动查询所有数据
        try {
            // 构建查询SQL，查询所有历史导入记录
            SQL sqlList = SQL
                    .begin()
                    .sql("select t.BATCH_ACCOUNT_ID, t.IMPORT_SEQ_NO, t.ENTRY_DATE, t.CONTRACT_NO, ")
                    .sql("t.REMITTANCE_TIME_SEQ_NO, t.AMOUNT, t.PAY_ACCOUNT_NAME, t.CUSTOMER_NAME, ")
                    .sql("t.CMS_PERSON, t.REVIEWER_PERSON, t.INPUT_PERSON, t.PAYEE_BANK_NAME, ")
                    .sql("t.SUBMIT_RESULT, t.ENTRY_RESULT, t.REMARK, t.WRITEOFF_STATUS ")
                    .sql("from bd_importentry_batch t order by t.ENTRY_DATE desc, t.BATCH_ACCOUNT_ID desc ").end();

            logger.info("BatchImportEntry Default Query SQL: " + sqlList.toString());

            // 使用标准分页处理
            makePager_SQL(sqlList);

        } catch (Exception e) {
            e.printStackTrace();
            logger.error("Default query failed: " + e.getMessage(), e);
        }

        return finish();
    }

    /**
     * 创建分页对象
     */
    @Override
    protected void  makePager_SQL(SQL cond) {
        SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond).sql(")").end();
        IPageViewer viewer = new SqlPageViewer(this.getEntityDao().getSessionFactory(), getCountSql, cond);
        Pager pager = new Pager(viewer, getPageSize());
        pager.setName(PAGER_NAME);
        thisObj.put(PAGER_NAME, pager);
    }

    /**
     * 处理批量入账文件导入
     * 功能流程：
     * 1. 接收用户上传的Excel文件
     * 2. 调用BatchImportEntryHandler.importEntryFile()进行文件解析和数据验证
     * 3. 将验证结果保存到session中，供后续页面使用
     * 4. 根据验证结果设置页面跳转参数
     * 验证结果处理：
     * - 如果文件解析失败或格式错误，返回错误信息
     * - 如果验证通过，跳转到batchImportEntryRs.jsp显示验证结果
     * - 用户可以在结果页面查看验证通过的记录和失败的记录
     * - 验证通过的记录显示"待提交"状态，等待用户确认导入
     * 注意：
     * - 此方法只进行数据验证，不执行实际的数据库操作
     * - 批次号将在用户确认导入时生成
     * - 验证结果会显示详细的错误信息，帮助用户修正数据
     *
     * @return 跳转到验证结果页面或错误页面
     */
    public Object actBatchImport() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            // 文件上传处理
            int maxPostSize = 800 * 1024 * 1024;
            String path = AttachmentHandler.getInstance().getAttachmentPath("BatchWriteoff");
            String fileNameBody = "BatchWriteoffFile";
            MultipartRequest multi = new MultipartRequest(getRequest(), path, maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));
            File file = multi.getFile("file");

            if (file == null) {
                List<HashMap<String,String>> errorList = new ArrayList<HashMap<String,String>>();
                HashMap<String,String> errorMap = new HashMap<String,String>();
                errorMap.put("errorStr", ResourceBundleUtil.getString("batchImportEntry.tip.selectFile"));
                errorList.add(errorMap);
                this.setTransientVar("rsList", errorList);
                this.setTransientVar("checkResult", "E");
                return finish();
            }
            FileButFixUtil.checkFileSecurity(file,new String[]{"xlsx","xls"});

            // 调用服务处理导入
            List<HashMap<String,String>> resultList = BatchImportEntryHandler.getInstance()
                    .importEntryFile(file, this.getUserId());

            // 检查是否有错误
            if (resultList.size() > 0 && resultList.get(0).containsKey("errorStr")) {
                this.setTransientVar("rsList", resultList);
                this.setTransientVar("checkResult", "E");
            } else {
                this.setTransientVar("rsList", resultList);
                getRequest().getSession().setAttribute("rsList", resultList);
                this.setTransientVar("checkResult", "Y");
            }

            // 删除临时文件
            if (file.exists()) {
                file.delete();
            }

        } catch (Exception e) {
            e.printStackTrace();
            List<HashMap<String,String>> errorList = new ArrayList<HashMap<String,String>>();
            HashMap errorMap = new HashMap();
            errorMap.put("errorStr", ResourceBundleUtil.getString("batchImportEntry.error.fileParse") + "：" + e.getMessage());
            errorList.add(errorMap);
            this.setTransientVar("rsList", errorList);
            this.setTransientVar("checkResult", "E");
        }

        return finish();
    }

    /**
     * 处理用户确认导入操作
     * 功能流程：
     * 1. 从session中获取之前验证通过的数据列表
     * 2. 调用BatchImportEntryHandler.confirmImport()执行实际的数据库操作
     * 3. 处理核销前数据：调用CMS接口进行入账
     * 4. 处理核销后数据：新增还款登记记录
     * 5. 生成最终的处理结果统计
     * 6. 跳转到确认结果页面显示处理结果
     * 数据库操作：
     * - 生成批次号，为所有数据分配统一的导入批次标识
     * - 在事务中批量保存数据到BD_IMPORTENTRY_BATCH表
     * - 调用CMS接口处理核销前数据
     * - 新增还款登记处理核销后数据
     * 结果处理：
     * - 成功：显示处理结果统计和各条记录的最终状态
     * - 失败：显示错误信息，用户可以查看具体失败原因
     * 注意：
     * - 此方法执行实际的数据库操作和外部接口调用
     * - 使用事务确保数据一致性
     * - CMS接口调用失败不会回滚整个事务，但会记录错误信息
     *
     * @return 跳转到确认结果页面
     */
    public Object actConfirmImport() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            // 从session中获取导入数据
            List<HashMap<String,String>> dataList = (List<HashMap<String,String>>) this.getRequest().getSession().getAttribute("rsList");
            if (dataList == null || dataList.isEmpty()) {
                List<HashMap> errorList = new ArrayList<HashMap>();
                HashMap errorMap = new HashMap();
                errorMap.put("errorStr", ResourceBundleUtil.getString("batchImportEntry.tip.noData"));
                errorList.add(errorMap);
                this.setTransientVar("resultList", errorList);
                this.setTransientVar("type", "F");
                return finish();
            }

            // 调用服务处理确认导入
            List<Map<String, String>> resultList = BatchImportEntryHandler.getInstance()
                    .confirmImport(dataList, this.getUserId());

            this.setTransientVar("resultList", resultList);
            this.setTransientVar("type", "S");

        } catch (Exception e) {
            e.printStackTrace();
            List<HashMap<String,String>> errorList = new ArrayList<HashMap<String,String>>();
            HashMap<String,String> errorMap = new HashMap<String,String>();
            errorMap.put("errorStr", ResourceBundleUtil.getString("batchImportEntry.tip.failed") + "：" + e.getMessage());
            errorList.add(errorMap);
            this.setTransientVar("resultList", errorList);
            this.setTransientVar("type", "F");
        }

        return finish();
    }

    /**
     * 查询批量入账记录
     */
    public Object actQueryBatchEntries() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            Map<String, Object> params = new HashMap<String, Object>();
            HttpServletRequest request = getRequest();
            // 获取查询参数
            String entryDateFrom = request.getParameter("entryDateFrom");
            String entryDateTo = request.getParameter("entryDateTo");
            String remittanceTimeSeqNo = request.getParameter("remittanceTimeSeqNo");
            String contractNo = request.getParameter("contractNo");
            String entryResult = request.getParameter("entryResult");
            String payeeBankName = request.getParameter("payeeBankName");
            String cmsPerson = request.getParameter("cmsPerson");
            String writeoffStatus = request.getParameter("writeoffStatus");

            if (entryDateFrom != null && !entryDateFrom.trim().isEmpty()) {
                params.put("entryDateFrom", DateUtils.parse(entryDateFrom, "yyyy-MM-dd"));
            }
            if (entryDateTo != null && !entryDateTo.trim().isEmpty()) {
                params.put("entryDateTo", DateUtils.parse(entryDateTo, "yyyy-MM-dd"));
            }
            if (remittanceTimeSeqNo != null && !remittanceTimeSeqNo.trim().isEmpty()) {
                params.put("remittanceTimeSeqNo", remittanceTimeSeqNo.trim());
            }
            if (contractNo != null && !contractNo.trim().isEmpty()) {
                params.put("contractNo", contractNo.trim());
            }
            if (entryResult != null && !entryResult.trim().isEmpty()) {
                params.put("entryResult", entryResult.trim());
            }
            if (payeeBankName != null && !payeeBankName.trim().isEmpty()) {
                params.put("payeeBankName", payeeBankName.trim());
            }
            if (cmsPerson != null && !cmsPerson.trim().isEmpty()) {
                params.put("cmsPerson", cmsPerson.trim());
            }
            if (writeoffStatus != null && !writeoffStatus.trim().isEmpty()) {
                params.put("writeoffStatus", writeoffStatus.trim());
            }

            // 构建查询SQL
            SQL sqlList = SQL
                    .begin()
                    .sql("select t.BATCH_ACCOUNT_ID, t.IMPORT_SEQ_NO, t.ENTRY_DATE, t.CONTRACT_NO, ")
                    .sql("t.REMITTANCE_TIME_SEQ_NO, t.AMOUNT, t.PAY_ACCOUNT_NAME, t.CUSTOMER_NAME, ")
                    .sql("t.CMS_PERSON, t.REVIEWER_PERSON, t.INPUT_PERSON, t.PAYEE_BANK_NAME, ")
                    .sql("t.SUBMIT_RESULT, t.ENTRY_RESULT, t.REMARK,t.WRITEOFF_STATUS ")
                    .sql("from bd_importentry_batch t where 1=1 ").end();

            // 添加查询条件
            if (entryDateFrom != null && !entryDateFrom.trim().isEmpty()) {
                sqlList = SQL.begin().sql(sqlList).sql(" and t.ENTRY_DATE >= ?", DateUtils.parse(entryDateFrom, "yyyy-MM-dd")).end();
            }
            if (entryDateTo != null && !entryDateTo.trim().isEmpty()) {
                sqlList = SQL.begin().sql(sqlList).sql(" and t.ENTRY_DATE <= ?", DateUtils.parse(entryDateTo, "yyyy-MM-dd")).end();
            }
            if (remittanceTimeSeqNo != null && !remittanceTimeSeqNo.trim().isEmpty()) {
                sqlList = SQL.begin().sql(sqlList).sql(" and t.REMITTANCE_TIME_SEQ_NO like ?", "%" + remittanceTimeSeqNo.trim() + "%").end();
            }
            if (contractNo != null && !contractNo.trim().isEmpty()) {
                sqlList = SQL.begin().sql(sqlList).sql(" and t.CONTRACT_NO like ?", "%" + contractNo.trim() + "%").end();
            }
            if (entryResult != null && !entryResult.trim().isEmpty()) {
                if("N".equals(entryResult.trim())){
                    sqlList = SQL.begin().sql(sqlList).sql(" and t.ENTRY_RESULT in ('N','F') ").end();
                }else{
                    sqlList = SQL.begin().sql(sqlList).sql(" and t.ENTRY_RESULT = ?", entryResult.trim()).end();
                }
            }
            if (payeeBankName != null && !payeeBankName.trim().isEmpty()) {
                sqlList = SQL.begin().sql(sqlList).sql(" and t.PAYEE_BANK_NAME like ?", "%" + payeeBankName.trim() + "%").end();
            }
            if (cmsPerson != null && !cmsPerson.trim().isEmpty()) {
                sqlList = SQL.begin().sql(sqlList).sql(" and t.CMS_PERSON like ?", "%" + cmsPerson.trim() + "%").end();
            }
            if (writeoffStatus != null && !writeoffStatus.trim().isEmpty()) {
                sqlList = SQL.begin().sql(sqlList).sql(" and t.WRITEOFF_STATUS = ?", writeoffStatus.trim()).end();
            }

            sqlList = SQL.begin().sql(sqlList).sql(" order by t.ENTRY_DATE desc, t.BATCH_ACCOUNT_ID desc ").end();

            // 使用标准分页处理
            makePager_SQL(sqlList);

            // 处理分页参数
            String moveToPageStr = request.getParameter("moveToPage");
            if (moveToPageStr != null && !moveToPageStr.trim().isEmpty()) {
                try {
                    int moveToPage = Integer.parseInt(moveToPageStr);
                    if (moveToPage > 0) {
                        Pager pager = (Pager) thisObj.get(PAGER_NAME);
                        if (pager != null) {
                            pager.moveTo(moveToPage);
                            logger.info("Moving to page: " + moveToPage);
                        }
                    }
                } catch (NumberFormatException e) {
                    logger.warn("Invalid page number: " + moveToPageStr);
                }
            }

            this.setTransientVar("entryDateFrom", entryDateFrom);
            this.setTransientVar("entryDateTo", entryDateTo);
            this.setTransientVar("remittanceTimeSeqNo", remittanceTimeSeqNo);
            this.setTransientVar("contractNo", contractNo);
            this.setTransientVar("entryResult", entryResult);
            this.setTransientVar("payeeBankName", payeeBankName);
            this.setTransientVar("cmsPerson", cmsPerson);
            this.setTransientVar("writeoffStatus", writeoffStatus);

        } catch (Exception e) {
            e.printStackTrace();
            this.setTransientVar("resultList", new ArrayList<Map<String, Object>>());
        }

        return success();
    }

    /**
     * 下载模板
     */
    public Object actDownloadTemplate() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            String fileName = "batchImportEntryTemplate.xlsx";

            Class clazz = OutImportExportWebAction.class;// 当前方法所在的类。
            java.net.URL urls = clazz.getResource("");
            // str会得到这个函数所在类的路径
            String str = urls.toString();
            // 截去file：/
            str = str.substring(6, str.length());
            // 将%20换成空格（这是因为假如文件所在的目录带有空格的话，会在取得的字符串上变成%20）
            str = str.replaceAll("%20", " ");
            // 查找"classes"在该字符串的位置
            int num = str.indexOf("classes");
            str = str.substring(0, num + "classes".length());// tomcat部署的当前项目所有的classes目录所对应的路径
            str = str + "/resource/importTemplate";
            String templatePath = str + File.separator + fileName;

            File templateFile = new File(templatePath);
            if (!templateFile.exists()) {
                getResponse().getWriter().write(ResourceBundleUtil.getString("batchImportEntry.error.templateNotFound"));
                return success();
            }

            FileInputStream input = new FileInputStream(templatePath);
            downLoadFileToPC(input, fileName);
        } catch (Exception e) {
            e.printStackTrace();
            try {
                getResponse().getWriter().write(ResourceBundleUtil.getString("batchImportEntry.error.downloadFailed"));
            } catch (IOException ioe) {
                ioe.printStackTrace();
            }
        }

        return success();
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
                if (cnt == -1) {
                    break;
                }
                out.write(b, 0, cnt);
            }
        } finally {
            if (in != null) {
                in.close();
            }
            if (out != null) {
                out.close();
            }
        }
    }
    /**
     * 下载导入结果
     */
    public Object actDownloadResult() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            HttpServletRequest request = getRequest();
            HttpServletResponse response = getResponse();
            String importSeqNo = request.getParameter("importSeqNo");
            if (importSeqNo == null || importSeqNo.trim().isEmpty()) {
                response.getWriter().write(ResourceBundleUtil.getString("batchImportEntry.error.importSeqNoEmpty"));
                return null;
            }

            // 查询导入结果数据，按照导入顺序排序
            Map<String, String> params = new HashMap<String, String>();
            params.put("importSeqNo", importSeqNo.trim());

            List<Map<String, String>> resultList = BatchImportEntryHandler.getInstance()
                    .queryBatchEntriesForDownload(params);

            // 生成Excel文件
            Workbook workbook = new HSSFWorkbook();
            Sheet sheet = workbook.createSheet(ResourceBundleUtil.getString("batchImportEntry.page.result"));

            // 创建表头
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.entryDate"));
            headerRow.createCell(1).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.contractNo"));
            headerRow.createCell(2).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.remittanceTimeSeqNo"));
            headerRow.createCell(3).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.amount"));
            headerRow.createCell(4).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.payAccountName"));
            headerRow.createCell(5).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.customerName"));
            headerRow.createCell(6).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.cmsPerson"));
            headerRow.createCell(7).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.reviewerPerson"));
            headerRow.createCell(8).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.inputPerson"));
            headerRow.createCell(9).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.payeeBankName"));
            headerRow.createCell(10).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.submitResult"));
            headerRow.createCell(11).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.entryResult"));
            headerRow.createCell(12).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.remark"));

            // 填充数据 - 使用小写字段名（与queryBatchEntriesForDownload返回的字段名保持一致）
            int rowIndex = 1;
            for (Map<String, String> data : resultList) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(data.get("entryDate") != null ? data.get("entryDate") : "");
                row.createCell(1).setCellValue(data.get("contractNo") != null ? data.get("contractNo") : "");
                row.createCell(2).setCellValue(data.get("remittanceTimeSeqNo") != null ? data.get("remittanceTimeSeqNo") : "");
                row.createCell(3).setCellValue(data.get("amount") != null ? data.get("amount") : "");
                row.createCell(4).setCellValue(data.get("payAccountName") != null ? data.get("payAccountName") : "");
                row.createCell(5).setCellValue(data.get("customerName") != null ? data.get("customerName") : "");
                row.createCell(6).setCellValue(data.get("cmsPerson") != null ? data.get("cmsPerson") : "");
                row.createCell(7).setCellValue(data.get("reviewerPerson") != null ? data.get("reviewerPerson") : "");
                row.createCell(8).setCellValue(data.get("inputPerson") != null ? data.get("inputPerson") : "");
                row.createCell(9).setCellValue(data.get("payeeBankName") != null ? data.get("payeeBankName") : "");

                // 提交结果翻译
                String submitResult = data.get("submitResult") != null ? data.get("submitResult") : "";
                String submitResultText = translateSubmitResult(submitResult);
                row.createCell(10).setCellValue(submitResultText);

                // 入账结果翻译
                String entryResult = data.get("entryResult") != null ? data.get("entryResult") : "";
                String entryResultText = translateEntryResult(entryResult);
                row.createCell(11).setCellValue(entryResultText);

                row.createCell(12).setCellValue(data.get("remark") != null ? data.get("remark") : "");
            }

            response.setContentType("application/vnd.ms-excel");
            String fileName = ResourceBundleUtil.getString("batchImportEntry.page.result") + "_" + importSeqNo + ".xls";
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLDecoder.decode(fileName, "UTF-8"));

            workbook.write(response.getOutputStream());
//            workbook.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return success();
    }

    /**
     * 翻译提交结果状态
     */
    private String translateSubmitResult(String submitResult) {
        if ("T".equals(submitResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.submit.T");
        } else if ("Y".equals(submitResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.submit.Y");
        } else if ("N".equals(submitResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.submit.N");
        } else {
            return ResourceBundleUtil.getString("batchImportEntry.status.submit.T");
        }
    }

    /**
     * 翻译入账结果状态
     */
    private String translateEntryResult(String entryResult) {
        if ("E".equals(entryResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.entry.E");
        } else if ("F".equals(entryResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.entry.F");
        } else if ("N".equals(entryResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.entry.N");
        } else if ("P".equals(entryResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.entry.P");
        } else if ("R".equals(entryResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.entry.R");
        } else if ("Y".equals(entryResult)) {
            return ResourceBundleUtil.getString("batchImportEntry.status.entry.Y");
        } else {
            return ""; // 空值显示空白
        }
    }

    /**
     * 同步入账结果
     * 功能说明：
     * 1. 接收前端传递的批量入账ID和导入批次号参数
     * 2. 调用BatchImportEntryHandler.syncSingleEntry()执行同步逻辑
     * 3. 根据同步结果返回相应的提示信息
     *
     * @return 同步处理结果，通过setTransientVar设置syncResult变量
     */
    public Object actSyncEntry() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            HttpServletRequest request = getRequest();
            String importSeqNo = request.getParameter("importSeqNo");

            if (StringUtils.isEmpty(importSeqNo)) {
                this.setTransientVar("syncResult", ResourceBundleUtil.getString("batchImportEntry.error.syncParamMissing"));
                return forward("/base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreQuery&moveToPage=1");
            }

            // 调用Handler进行同步处理
            String syncResult = BatchImportEntryHandler.getInstance().syncSingleEntry( importSeqNo);
            
            this.setTransientVar("syncResult", syncResult);

        } catch (Exception e) {
            logger.error("同步入账结果失败: " + e.getMessage(), e);
            this.setTransientVar("syncResult", ResourceBundleUtil.getString("batchImportEntry.error.syncFailed") + "：" + e.getMessage());
        }

        // 同步完成后返回查询页面，并自动执行查询以显示最新数据
        return forward("/base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreQuery&moveToPage=1");
    }

    /**
     * 下载查询结果
     */
    public Object actDownloadQueryResult() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            HttpServletRequest request = getRequest();
            HttpServletResponse response = getResponse();

            Map<String, Object> params = new HashMap<String, Object>();
            // 获取查询参数
            String entryDateFrom = request.getParameter("entryDateFrom");
            String entryDateTo = request.getParameter("entryDateTo");
            String remittanceTimeSeqNo = request.getParameter("remittanceTimeSeqNo");
            String contractNo = request.getParameter("contractNo");
            String entryResult = request.getParameter("entryResult");
            String payeeBankName = request.getParameter("payeeBankName");
            String cmsPerson = request.getParameter("cmsPerson");
            String writeoffStatus = request.getParameter("writeoffStatus");

            if (entryDateFrom != null && !entryDateFrom.trim().isEmpty()) {
                params.put("entryDateFrom", DateUtils.parse(entryDateFrom, "yyyy-MM-dd"));
            }
            if (entryDateTo != null && !entryDateTo.trim().isEmpty()) {
                params.put("entryDateTo", DateUtils.parse(entryDateTo, "yyyy-MM-dd"));
            }
            if (remittanceTimeSeqNo != null && !remittanceTimeSeqNo.trim().isEmpty()) {
                params.put("remittanceTimeSeqNo", remittanceTimeSeqNo.trim());
            }
            if (contractNo != null && !contractNo.trim().isEmpty()) {
                params.put("contractNo", contractNo.trim());
            }
            if (entryResult != null && !entryResult.trim().isEmpty()) {
                params.put("entryResult", entryResult.trim());
            }
            if (payeeBankName != null && !payeeBankName.trim().isEmpty()) {
                params.put("payeeBankName", payeeBankName.trim());
            }
            if (cmsPerson != null && !cmsPerson.trim().isEmpty()) {
                params.put("cmsPerson", cmsPerson.trim());
            }
            if (writeoffStatus != null && !writeoffStatus.trim().isEmpty()) {
                params.put("writeoffStatus", writeoffStatus.trim());
            }

            // 查询数据
            List<Map<String, Object>> resultList = BatchImportEntryHandler.getInstance()
                    .queryBatchEntries(params);

            // 生成Excel文件
            Workbook workbook = new HSSFWorkbook();
            Sheet sheet = workbook.createSheet(ResourceBundleUtil.getString("batchImportEntry.page.queryResult"));

            // 创建表头 - 与页面列顺序完全一致
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.sequenceNo"));
            headerRow.createCell(1).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.contractNo"));
            headerRow.createCell(2).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.remittanceTimeSeqNo"));
            headerRow.createCell(3).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.amount"));
            headerRow.createCell(4).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.payeeBankName"));
            headerRow.createCell(5).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.cmsPerson"));
            headerRow.createCell(6).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.inputPerson"));
            headerRow.createCell(7).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.reviewerPerson"));
            headerRow.createCell(8).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.submitResult"));
            headerRow.createCell(9).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.entryResult"));
            headerRow.createCell(10).setCellValue(ResourceBundleUtil.getString("batchImportEntry.field.remark"));

            // 填充数据 - 与页面列顺序完全一致
            int rowIndex = 1;
            for (Map<String, Object> data : resultList) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(rowIndex - 1); // 序号
                row.createCell(1).setCellValue(data.get("CONTRACT_NO") != null ? data.get("CONTRACT_NO").toString() : "");
                row.createCell(2).setCellValue(data.get("REMITTANCE_TIME_SEQ_NO") != null ? data.get("REMITTANCE_TIME_SEQ_NO").toString() : "");
                row.createCell(3).setCellValue(data.get("AMOUNT") != null ? data.get("AMOUNT").toString() : "");
                row.createCell(4).setCellValue(data.get("PAYEE_BANK_NAME") != null ? data.get("PAYEE_BANK_NAME").toString() : "");
                row.createCell(5).setCellValue(data.get("CMS_PERSON") != null ? data.get("CMS_PERSON").toString() : "");
                row.createCell(6).setCellValue(data.get("INPUT_PERSON") != null ? data.get("INPUT_PERSON").toString() : "");
                row.createCell(7).setCellValue(data.get("REVIEWER_PERSON") != null ? data.get("REVIEWER_PERSON").toString() : "");

                // 提交结果翻译
                String submitResult = data.get("SUBMIT_RESULT") != null ? data.get("SUBMIT_RESULT").toString() : "";
                String submitResultText = translateSubmitResult(submitResult);
                row.createCell(8).setCellValue(submitResultText);

                // 入账结果翻译
                String entryResultValue = data.get("ENTRY_RESULT") != null ? data.get("ENTRY_RESULT").toString() : "";
                String entryResultText = translateEntryResult(entryResultValue);
                row.createCell(9).setCellValue(entryResultText);

                // 备注
                row.createCell(10).setCellValue(data.get("REMARK") != null ? data.get("REMARK").toString() : "");
            }

            response.setContentType("application/vnd.ms-excel");
            String fileName = ResourceBundleUtil.getString("batchImportEntry.page.queryResult") + "_" + DateUtils.getSysDate("yyyyMMddHHmmss") + ".xls";
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLDecoder.decode(fileName, "UTF-8"));

            workbook.write(response.getOutputStream());
//            workbook.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return success();
    }
}