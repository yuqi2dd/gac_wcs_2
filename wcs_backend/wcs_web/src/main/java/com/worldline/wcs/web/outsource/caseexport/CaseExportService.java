package com.worldline.wcs.web.outsource.caseexport;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportExportRequest;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportQueryRequest;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportQueryResponse;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportRow;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.InitResponse;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.OptionItem;
import com.worldline.wcs.web.support.HttpContentDispositions;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包案件导出业务服务。
 * 负责可管区域初始化、OutCase 条件分页查询，以及双 Sheet Excel 导出。
 */
@Service
public class CaseExportService {

    private static final String CASE_TYPE_OUTSRC = "OUTSR_COLL";
    private static final String EXPORT_FILE_NAME = "case_export.xls";
    private static final int MAX_IN_CHUNK = 900;

    private static final Map<String, String> ORDER_FIELD_MAP = Map.of(
            "dueDate", "oc.DUE_DATE",
            "placDate", "oc.PLAC_DATE",
            "overdueDD", "cc.OVERDUE_DD",
            "contractNo", "cc.CONTRACT_NO",
            "caseId", "cc.CASE_ID");

    private static final String[] CONTRACT_HEADERS = {
            "客户", "合同号", "逾期天数", "贷款金额", "首付款", "当期期数", "贷款发放日", "贷款期限",
            "未到期本金", "逾期利息", "罚息", "其他费用", "逾期应收款项(RMB)", "全部应收款项(RMB)",
            "省", "城市", "车牌号", "车型", "车架号", "经销商名称"
    };

    private static final String[] CONTACT_HEADERS = {
            "合同号", "联系人类型", "姓名", "身份证号", "手机号码", "办公电话", "家庭电话", "催收电话",
            "其他电话", "家庭地址", "Mailing地址", "办公地址", "户口地址", "其他地址"
    };

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final EnumLoader enumLoader;
    private final CurrentRequestContextService currentRequestContextService;

    public CaseExportService(
            NamedParameterJdbcTemplate jdbcTemplate,
            EnumLoader enumLoader,
            CurrentRequestContextService currentRequestContextService) {
        this.jdbcTemplate = jdbcTemplate;
        this.enumLoader = enumLoader;
        this.currentRequestContextService = currentRequestContextService;
    }

    /**
     * 初始化查询页：加载枚举下拉，并按专员区域配置过滤可管区域。
     *
     * @return 下拉选项与当前用户/岗位
     */
    @Transactional(readOnly = true)
    public InitResponse init() {
        String userId = requireText(currentRequestContextService.currentUserId(), "当前用户不能为空");
        String positionId = requireText(currentRequestContextService.currentPositionId(), "当前岗位不能为空");

        List<OptionItem> agents = loadEnumOptions("agentList");
        List<OptionItem> taskCategories = loadEnumOptions("taskTypeName");
        // 仅保留当前用户在 OUTSR_COLL 下已配置的区域，避免误查无权区域。
        Set<String> unmanaged = loadUnmanagedRegionCodes(userId, positionId);
        List<OptionItem> regions = loadEnumOptions("cityRegionList").stream()
                .filter(item -> !unmanaged.contains(item.value()))
                .toList();

        return new InitResponse(agents, taskCategories, regions, userId, positionId);
    }

    /**
     * 分页查询可导出的外包案件列表。
     * 区域代码必填；用户/岗位强制绑定当前会话，防止越权。
     *
     * @param request 筛选与分页条件
     * @return 分页结果
     */
    @Transactional(readOnly = true)
    public CaseExportQueryResponse query(CaseExportQueryRequest request) {
        CaseExportQueryRequest safeRequest = request == null ? new CaseExportQueryRequest() : request;
        String userId = requireText(currentRequestContextService.currentUserId(), "当前用户不能为空");
        String positionId = requireText(currentRequestContextService.currentPositionId(), "当前岗位不能为空");
        validateRegion(safeRequest.getRegionCde(), userId, positionId);

        int page = safeRequest.getPage() == null || safeRequest.getPage() < 1 ? 1 : safeRequest.getPage();
        int size = safeRequest.getSize() == null || safeRequest.getSize() < 1 ? 10 : safeRequest.getSize();

        QueryParts parts = buildListSql(safeRequest, userId, positionId, false);
        long total = queryCount(parts.sql(), parts.params());
        List<CaseExportRow> list = queryPage(parts.sql(), parts.orderBy(), parts.params(), page, size);
        return new CaseExportQueryResponse(list, total, page, size);
    }

    /**
     * 导出外包案件 Excel（合同信息 + 联系人信息）。
     * selectMode=all 时按当前筛选重查全部 caseId；其余模式使用传入 caseIds。
     *
     * @param request 导出模式、案件 ID 与筛选条件
     * @return xls 二进制响应
     */
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> export(CaseExportExportRequest request) {
        CaseExportExportRequest safeRequest = request == null ? new CaseExportExportRequest() : request;
        String userId = requireText(currentRequestContextService.currentUserId(), "当前用户不能为空");
        String positionId = requireText(currentRequestContextService.currentPositionId(), "当前岗位不能为空");

        List<String> caseIds = resolveExportCaseIds(safeRequest, userId, positionId);
        if (caseIds.isEmpty()) {
            throw new WcsException("CASE_EXPORT_EMPTY", "请先选择需要导出的案件");
        }

        byte[] content = buildWorkbook(caseIds);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(EXPORT_FILE_NAME))
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(content);
    }

    /**
     * 按导出模式解析案件 ID：all 走筛选重查，selected/page 使用前端勾选。
     */
    private List<String> resolveExportCaseIds(
            CaseExportExportRequest request, String userId, String positionId) {
        String mode = blankToNull(request.getSelectMode());
        if ("all".equalsIgnoreCase(mode)) {
            CaseExportQueryRequest query = request.getQuery() == null
                    ? new CaseExportQueryRequest()
                    : request.getQuery();
            validateRegion(query.getRegionCde(), userId, positionId);
            QueryParts parts = buildListSql(query, userId, positionId, true);
            List<String> ids = jdbcTemplate.query(
                    parts.sql() + parts.orderBy(),
                    parts.params(),
                    (rs, rowNum) -> rs.getString("caseId"));
            return distinctNonBlank(ids);
        }

        List<String> selected = request.getCaseIds() == null ? List.of() : request.getCaseIds();
        return distinctNonBlank(selected);
    }

    /**
     * 组装列表/导出 ID 查询 SQL。
     * caseIdOnly=true 时只投影 caseId，供全量导出使用（不再按退案日排序，避免 DISTINCT 冲突）。
     */
    private QueryParts buildListSql(
            CaseExportQueryRequest request, String userId, String positionId, boolean caseIdOnly) {
        StringBuilder sql = new StringBuilder();
        if (caseIdOnly) {
            sql.append("select distinct oc.CASE_ID as caseId ");
        } else {
            sql.append("""
                    select oc.TASK_ID as taskId,
                           oc.CASE_ID as caseId,
                           cr.REGION_NAME as regionName,
                           cc.CITY_NME as cityNme,
                           cc.STATE_NME as stateNme,
                           cc.BUSINESS_PARTNER_NME as businessPartnerName,
                           cc.CONTRACT_NO as contractNo,
                           to_char(cc.OVERDUE_DD) as overdueDD,
                           to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                           ai.AGENT_NAME as agentName,
                           oc.HAND as hand,
                           to_char(oc.PLAC_DATE, 'yyyy-mm-dd') as placDate,
                           to_char(oc.DUE_DATE, 'yyyy-mm-dd') as dueDate,
                           to_char(oc.PLAC_AMOUNT) as placAmount,
                           tc.TASK_CATEGORY_NAME_CN as taskCategoryNameCn
                    """);
        }
        // 关联口径与手工退案一致：专员区域 + 逾期区间 + 诉讼标识 + 当前用户岗位。
        sql.append("""
                  from PM_OUTSOURCE_CASE oc
                  join CM_CASE_SUM cc
                    on oc.CASE_ID = cc.CASE_ID
                  join TH_TASK_CATEGORY tc
                    on oc.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID
                  join CT_REGION cr
                    on cc.REGION_CDE = cr.REGION_CODE
                  join BD_AGENT_INFOMATION ai
                    on oc.AGENT_CODE = ai.AGENT_ID
                  join CT_CSUSER_AREA cua
                    on cc.REGION_CDE = cua.AREA_CODE
                   and cua.TASK_CATEGORY = tc.CASE_TYPE_ID
                  join TH_RU_TASK rt
                    on oc.TASK_ID = rt.TASK_ID
                   and rt.CASE_ID = cc.CASE_ID
                   and rt.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID
                 where oc.STATUS = 'A'
                   and nvl(cc.SME_FLAG, 'N') = 'N'
                   and cc.OVERDUE_DD >= cua.OD_DAYS_START
                   and cc.OVERDUE_DD <= cua.OD_DAYS_END
                   and (cua.OUTSOURCE_LITIGA_FLAG = 'A'
                        or cua.OUTSOURCE_LITIGA_FLAG = cc.OUTSOURCE_LITIGA_FLAG)
                   and cua.USER_ID = :userId
                   and cua.POSITION_ID = :positionId
                   and cc.REGION_CDE = :regionCde
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("positionId", positionId)
                .addValue("regionCde", request.getRegionCde().trim());

        addEqual(sql, params, "oc.AGENT_CODE", "agentId", request.getAgentId());
        addEqual(sql, params, "oc.TASK_CATEGORY_ID", "taskCategoryId", request.getTaskCategoryId());
        addDate(sql, params, "oc.DUE_DATE", "dueDate1", request.getDueDate1(), request.getDueDate1Operator());
        addDate(sql, params, "oc.DUE_DATE", "dueDate2", request.getDueDate2(), request.getDueDate2Operator());
        addEqual(sql, params, "cc.CASE_ID", "caseId", request.getCaseId());
        addText(sql, params, "cc.VEHICLE_REG_NBR", "vehicleRegNbr",
                request.getVehicleRegNbr(), request.getVehicleRegNbrOperator());
        addText(sql, params, "cc.BUSINESS_PARTNER_NME", "businessPartnerName",
                request.getBusinessPartnerName(), request.getBusinessPartnerNameOperator());
        addText(sql, params, "cc.CONTRACT_NO", "contractNo",
                request.getContractNo(), request.getContractNoOperator());
        addText(sql, params, "cc.CITY_NME", "cityNme", request.getCityNme(), request.getCityNmeOperator());
        addText(sql, params, "cc.STATE_NME", "stateNme", request.getStateNme(), request.getStateNmeOperator());

        String orderBy = caseIdOnly ? " order by caseId asc" : buildOrderBy(request);
        return new QueryParts(sql.toString(), orderBy, params);
    }

    private String buildOrderBy(CaseExportQueryRequest request) {
        String requested = blankToNull(request.getOrderBy());
        String orderField = requested == null
                ? "oc.DUE_DATE"
                : ORDER_FIELD_MAP.getOrDefault(requested, "oc.DUE_DATE");
        String orderSort = "desc".equalsIgnoreCase(blankToNull(request.getOrderSort())) ? "desc" : "asc";
        return " order by " + orderField + " " + orderSort + ", oc.CASE_ID asc";
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<CaseExportRow> queryPage(
            String baseSql, String orderBy, MapSqlParameterSource params, int page, int size) {
        int offset = (page - 1) * size;
        String pageSql = """
                select * from (
                    select t.*, rownum rn from (
                        %s
                        %s
                    ) t where rownum <= :endRow
                ) where rn > :startRow
                """.formatted(baseSql, orderBy);
        MapSqlParameterSource pageParams = new MapSqlParameterSource(params.getValues())
                .addValue("startRow", offset)
                .addValue("endRow", offset + size);
        return jdbcTemplate.query(pageSql, pageParams, (rs, rowNum) -> mapRow(rs));
    }

    private CaseExportRow mapRow(ResultSet rs) throws SQLException {
        return new CaseExportRow(
                rs.getString("taskId"),
                rs.getString("caseId"),
                rs.getString("regionName"),
                rs.getString("cityNme"),
                rs.getString("stateNme"),
                rs.getString("businessPartnerName"),
                rs.getString("contractNo"),
                rs.getString("overdueDD"),
                rs.getString("totalOdAmt"),
                rs.getString("agentName"),
                rs.getString("hand"),
                rs.getString("placDate"),
                rs.getString("dueDate"),
                rs.getString("placAmount"),
                rs.getString("taskCategoryNameCn"));
    }

    /**
     * 生成与旧 AgentDataLoadExportHandler 一致的双 Sheet 工作簿。
     */
    private byte[] buildWorkbook(List<String> caseIds) {
        try (Workbook workbook = new HSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet contractSheet = workbook.createSheet("合同信息");
            writeContractSheet(contractSheet, loadContractRows(caseIds));

            Sheet contactSheet = workbook.createSheet("联系人信息");
            writeContactSheet(contactSheet, loadContactRows(caseIds));

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new WcsException("CASE_EXPORT_FAILED", "导出外包案件失败", ex);
        }
    }

    private List<Map<String, Object>> loadContractRows(List<String> caseIds) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (List<String> chunk : partition(caseIds, MAX_IN_CHUNK)) {
            MapSqlParameterSource params = new MapSqlParameterSource("caseIds", chunk);
            rows.addAll(jdbcTemplate.queryForList(
                    """
                            select BUSINESS_PARTNER_NME, BUSINESS_PARTNER_ID, CONTRACT_NO, OVERDUE_DD,
                                   FINANCED_AMT, CASH_DEPOSIT_PCT, CURR_RENTAL_ID, CONTRACT_START_DATE,
                                   CONTRACT_END_DATE, UNDUE_PRINCIPAL_AMT, OD_INTEREST_AMT, OD_PENALTY_AMT,
                                   OD_CHARGE_AMT, TOTAL_OD_AMT, RESIDUAL_TOTAL_AMT,
                                   STATE_NME, CITY_NME, VEHICLE_REG_NBR, ASSET_MODEL_DSC, VIN_NBR, DEALER_NME
                              from CM_CONTRACT_SUM
                             where CASE_ID in (:caseIds)
                             order by BUSINESS_PARTNER_ID
                            """,
                    params));
        }
        return rows;
    }

    private List<Map<String, Object>> loadContactRows(List<String> caseIds) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (List<String> chunk : partition(caseIds, MAX_IN_CHUNK)) {
            MapSqlParameterSource params = new MapSqlParameterSource("caseIds", chunk);
            rows.addAll(jdbcTemplate.queryForList(
                    """
                            select A1.BUSINESS_PARTNER_NME, A1.BUSINESS_PARTNER_NBR, A1.BUSINESS_PARTNER_ID,
                                   A1.ROLE_CDE, A1.CONTRACT_NO, A2.P_SHOUJI, A2.P_BANGONG, A2.P_JIATING,
                                   A2.P_CUISHOU, A2.P_QITA, A3.A_JIATING, A3.A_MAIL, A3.A_BANGONG,
                                   A3.A_HUKOU, A3.A_QITA, A1.CUSTID
                              from (
                                    select BM.BUSINESS_PARTNER_NME, BM.BUSINESS_PARTNER_NBR, CC.*
                                      from BP_MAIN BM,
                                           (
                                            select CCS.BUSINESS_PARTNER_ID as CUSTID,
                                                   CB.BUSINESS_PARTNER_ID,
                                                   CB.ROLE_CDE,
                                                   CCS.CONTRACT_NO
                                              from CONTRACT_BP CB, CM_CONTRACT_SUM CCS
                                             where CB.CONTRACT_ID = CCS.CONTRACT_ID
                                               and CB.ROLE_CDE in ('00003', '00004', '00005')
                                               and CCS.CASE_ID in (:caseIds)
                                           ) CC
                                     where BM.BUSINESS_PARTNER_ID = CC.BUSINESS_PARTNER_ID
                                   ) A1,
                                   (
                                    select business_partner_id,
                                           max(decode(phone_type_cde, '00003', phone_nbr, null)) as P_SHOUJI,
                                           max(decode(phone_type_cde, '00001', phone_nbr, null)) as P_BANGONG,
                                           max(decode(phone_type_cde, '00002', phone_nbr, null)) as P_JIATING,
                                           max(decode(phone_type_cde, '00008', phone_nbr, null)) as P_CUISHOU,
                                           max(decode(phone_type_cde, '00009', phone_nbr, null)) as P_QITA
                                      from BP_PHONE
                                     where phone_type_cde in ('00003', '00001', '00002', '00008', '00009')
                                       and business_partner_id in (
                                            select CB.BUSINESS_PARTNER_ID
                                              from CONTRACT_BP CB, CM_CONTRACT_SUM CCS
                                             where CB.CONTRACT_ID = CCS.CONTRACT_ID
                                               and CB.ROLE_CDE in ('00003', '00004', '00005')
                                               and CCS.CASE_ID in (:caseIds)
                                       )
                                     group by business_partner_id
                                   ) A2,
                                   (
                                    select business_partner_id,
                                           max(decode(address_type_cde, '00002', building_nme, null)) as A_JIATING,
                                           max(decode(address_type_cde, '00001', building_nme, null)) as A_MAIL,
                                           max(decode(address_type_cde, '00003', building_nme, null)) as A_BANGONG,
                                           max(decode(address_type_cde, '00006', building_nme, null)) as A_HUKOU,
                                           max(decode(address_type_cde, '00007', building_nme, null)) as A_QITA
                                      from BP_ADDRESS
                                     where address_type_cde in ('00002', '00001', '00003', '00006', '00007')
                                       and business_partner_id in (
                                            select CB.BUSINESS_PARTNER_ID
                                              from CONTRACT_BP CB, CM_CONTRACT_SUM CCS
                                             where CB.CONTRACT_ID = CCS.CONTRACT_ID
                                               and CB.ROLE_CDE in ('00003', '00004', '00005')
                                               and CCS.CASE_ID in (:caseIds)
                                       )
                                     group by business_partner_id
                                   ) A3
                             where A1.BUSINESS_PARTNER_ID = A2.BUSINESS_PARTNER_ID
                               and A2.BUSINESS_PARTNER_ID = A3.BUSINESS_PARTNER_ID
                            """,
                    params));
        }
        return rows;
    }

    private void writeContractSheet(Sheet sheet, List<Map<String, Object>> rows) {
        Row header = sheet.createRow(0);
        for (int i = 0; i < CONTRACT_HEADERS.length; i++) {
            header.createCell(i).setCellValue(CONTRACT_HEADERS[i]);
        }
        String previousBpId = null;
        int mergeStart = 1;
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> rowData = rows.get(i);
            int rowIndex = i + 1;
            Row row = sheet.createRow(rowIndex);
            row.createCell(0).setCellValue(asString(rowData.get("BUSINESS_PARTNER_NME")));
            row.createCell(1).setCellValue(asString(rowData.get("CONTRACT_NO")));
            row.createCell(2).setCellValue(asString(rowData.get("OVERDUE_DD")));
            row.createCell(3).setCellValue(asString(rowData.get("FINANCED_AMT")));
            row.createCell(4).setCellValue(calcCashDeposit(rowData.get("FINANCED_AMT"), rowData.get("CASH_DEPOSIT_PCT")));
            row.createCell(5).setCellValue(asString(rowData.get("CURR_RENTAL_ID")));
            row.createCell(6).setCellValue(asString(rowData.get("CONTRACT_START_DATE")));
            row.createCell(7).setCellValue(asString(rowData.get("CONTRACT_END_DATE")));
            row.createCell(8).setCellValue(asString(rowData.get("UNDUE_PRINCIPAL_AMT")));
            row.createCell(9).setCellValue(asString(rowData.get("OD_INTEREST_AMT")));
            row.createCell(10).setCellValue(asString(rowData.get("OD_PENALTY_AMT")));
            row.createCell(11).setCellValue(asString(rowData.get("OD_CHARGE_AMT")));
            row.createCell(12).setCellValue(asString(rowData.get("TOTAL_OD_AMT")));
            row.createCell(13).setCellValue(asString(rowData.get("RESIDUAL_TOTAL_AMT")));
            row.createCell(14).setCellValue(asString(rowData.get("STATE_NME")));
            row.createCell(15).setCellValue(asString(rowData.get("CITY_NME")));
            row.createCell(16).setCellValue(asString(rowData.get("VEHICLE_REG_NBR")));
            row.createCell(17).setCellValue(asString(rowData.get("ASSET_MODEL_DSC")));
            row.createCell(18).setCellValue(asString(rowData.get("VIN_NBR")));
            row.createCell(19).setCellValue(asString(rowData.get("DEALER_NME")));

            String bpId = asString(rowData.get("BUSINESS_PARTNER_ID"));
            if (previousBpId == null) {
                previousBpId = bpId;
                mergeStart = rowIndex;
                continue;
            }
            // 同一客户连续行合并“客户”列，便于阅读多合同客户。
            if (!previousBpId.equals(bpId)) {
                mergeCustomerColumn(sheet, mergeStart, rowIndex - 1);
                previousBpId = bpId;
                mergeStart = rowIndex;
            }
        }
        if (!rows.isEmpty()) {
            mergeCustomerColumn(sheet, mergeStart, rows.size());
        }
    }

    private void writeContactSheet(Sheet sheet, List<Map<String, Object>> rows) {
        Row header = sheet.createRow(0);
        for (int i = 0; i < CONTACT_HEADERS.length; i++) {
            header.createCell(i).setCellValue(CONTACT_HEADERS[i]);
        }
        String previousCustId = null;
        int mergeStart = 1;
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> rowData = rows.get(i);
            int rowIndex = i + 1;
            Row row = sheet.createRow(rowIndex);
            row.createCell(0).setCellValue(asString(rowData.get("CONTRACT_NO")));
            row.createCell(1).setCellValue(convertRoleType(rowData.get("ROLE_CDE")));
            row.createCell(2).setCellValue(asString(rowData.get("BUSINESS_PARTNER_NME")));
            row.createCell(3).setCellValue(asString(rowData.get("BUSINESS_PARTNER_NBR")));
            row.createCell(4).setCellValue(asString(rowData.get("P_SHOUJI")));
            row.createCell(5).setCellValue(asString(rowData.get("P_BANGONG")));
            row.createCell(6).setCellValue(asString(rowData.get("P_JIATING")));
            row.createCell(7).setCellValue(asString(rowData.get("P_CUISHOU")));
            row.createCell(8).setCellValue(asString(rowData.get("P_QITA")));
            row.createCell(9).setCellValue(asString(rowData.get("A_JIATING")));
            row.createCell(10).setCellValue(asString(rowData.get("A_MAIL")));
            row.createCell(11).setCellValue(asString(rowData.get("A_BANGONG")));
            row.createCell(12).setCellValue(asString(rowData.get("A_HUKOU")));
            row.createCell(13).setCellValue(asString(rowData.get("A_QITA")));

            String custId = asString(rowData.get("CUSTID"));
            if (previousCustId == null) {
                previousCustId = custId;
                mergeStart = rowIndex;
                continue;
            }
            if (!previousCustId.equals(custId)) {
                mergeCustomerColumn(sheet, mergeStart, rowIndex - 1);
                previousCustId = custId;
                mergeStart = rowIndex;
            }
        }
        if (!rows.isEmpty()) {
            mergeCustomerColumn(sheet, mergeStart, rows.size());
        }
    }

    private void mergeCustomerColumn(Sheet sheet, int startRow, int endRow) {
        if (startRow < endRow) {
            sheet.addMergedRegion(new CellRangeAddress(startRow, endRow, 0, 0));
        }
    }

    private Set<String> loadUnmanagedRegionCodes(String userId, String positionId) {
        List<String> codes = jdbcTemplate.query(
                """
                        select REGION_CODE
                          from CT_REGION cr
                         where cr.REGION_CODE not in (
                                select AREA_CODE
                                  from CT_CSUSER_AREA
                                 where TASK_CATEGORY = :taskCategory
                                   and USER_ID = :userId
                                   and POSITION_ID = :positionId
                         )
                        """,
                new MapSqlParameterSource()
                        .addValue("taskCategory", CASE_TYPE_OUTSRC)
                        .addValue("userId", userId)
                        .addValue("positionId", positionId),
                (rs, rowNum) -> rs.getString(1));
        return codes.stream().filter(StringUtils::hasText).map(String::trim).collect(Collectors.toSet());
    }

    private void validateRegion(String regionCde, String userId, String positionId) {
        String region = blankToNull(regionCde);
        if (region == null) {
            throw new WcsException("CASE_EXPORT_REGION_REQUIRED", "区域代码不能为空，请确认已分配专员处理区域！");
        }
        Set<String> unmanaged = loadUnmanagedRegionCodes(userId, positionId);
        if (unmanaged.contains(region)) {
            throw new WcsException("CASE_EXPORT_REGION_FORBIDDEN", "无权查询该区域案件");
        }
    }

    private List<OptionItem> loadEnumOptions(String enumName) {
        return enumLoader.loadByName(enumName).getData().stream()
                .filter(item -> StringUtils.hasText(item.id()))
                .map(item -> new OptionItem(
                        item.id().trim(),
                        StringUtils.hasText(item.value()) ? item.value().trim() : item.id().trim()))
                .toList();
    }

    private void addEqual(StringBuilder sql, MapSqlParameterSource params, String column, String key, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(key);
        params.addValue(key, normalized);
    }

    private void addText(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String key,
            String value,
            String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        String op = normalizeOperator(operator, "=");
        if ("like".equals(op)) {
            sql.append(" and ").append(column).append(" like :").append(key);
            params.addValue(key, "%" + normalized + "%");
            return;
        }
        if ("in".equals(op)) {
            List<String> values = Arrays.stream(normalized.split("[,;\\s]+"))
                    .map(this::blankToNull)
                    .filter(item -> item != null)
                    .toList();
            if (values.isEmpty()) {
                return;
            }
            sql.append(" and ").append(column).append(" in (:").append(key).append(")");
            params.addValue(key, values);
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(key);
        params.addValue(key, normalized);
    }

    private void addDate(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String key,
            String value,
            String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        String op = normalizeOperator(operator, "=");
        if (!Set.of("=", "<=", ">=").contains(op)) {
            op = "=";
        }
        sql.append(" and trunc(").append(column).append(") ").append(op)
                .append(" trunc(:").append(key).append(')');
        String dateText = normalized.length() >= 10 ? normalized.substring(0, 10) : normalized;
        params.addValue(key, java.sql.Date.valueOf(dateText));
    }

    private String normalizeOperator(String operator, String defaultOp) {
        String op = blankToNull(operator);
        return op == null ? defaultOp : op.toLowerCase(Locale.ROOT);
    }

    private List<String> distinctNonBlank(List<String> values) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String value : values) {
            String normalized = blankToNull(value);
            if (normalized != null) {
                set.add(normalized);
            }
        }
        return new ArrayList<>(set);
    }

    private List<List<String>> partition(List<String> values, int size) {
        List<List<String>> chunks = new ArrayList<>();
        for (int i = 0; i < values.size(); i += size) {
            chunks.add(values.subList(i, Math.min(i + size, values.size())));
        }
        return chunks;
    }

    private String calcCashDeposit(Object financedAmt, Object cashDepositPct) {
        BigDecimal amount = toDecimal(financedAmt);
        BigDecimal percent = toDecimal(cashDepositPct);
        return amount.multiply(percent).multiply(new BigDecimal("0.01"))
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private BigDecimal toDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.toString().trim());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private String convertRoleType(Object roleCode) {
        String code = asString(roleCode).trim();
        return switch (code) {
            case "00003" -> "贷款人";
            case "00004" -> "共同借款人";
            case "00005" -> "担保人";
            default -> code;
        };
    }

    private String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String blankToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String requireText(String value, String message) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new WcsException("CASE_EXPORT_INVALID", message);
        }
        return normalized;
    }

    private record QueryParts(String sql, String orderBy, MapSqlParameterSource params) {
    }
}
