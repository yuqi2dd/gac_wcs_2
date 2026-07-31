package com.worldline.wcs.web.casemanager.collectiontasks.service;

import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplateRepository;
import com.worldline.wcs.base.jpa.sms.CaseSumSms;
import com.worldline.wcs.base.jpa.sms.CaseSumSmsRepository;
import com.worldline.wcs.base.jpa.sms.DBChannelRecord;
import com.worldline.wcs.base.jpa.sms.DBChannelRecordRepository;
import com.worldline.wcs.base.jpa.sms.MiddleSms;
import com.worldline.wcs.base.jpa.sms.MiddleSmsRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionSmsOptionDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionSmsOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionSmsReceiverDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionSmsRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.support.SmsContentRenderer;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理详情「短信」(SMS)：模板/收件人装载、正文预览与人工发送落库。
 * 对齐旧 CCSMS.PreSendSMS / ChangeUser / SendSMS 与 CCSMSService.saveChannelRecord。
 */
@Service
public class CollectionSmsService {

    private static final String CONTENT_TYPE_SMS = "1003";
    private static final String PHONE_TYPE_CELL = "00003";
    private static final String ROLE_BORROWER = "00003";
    private static final String ROLE_COBORROWER = "00004";
    private static final String ROLE_GUARANTOR = "00005";
    private static final String CUSTOM_ROLE_CDE = "10000";
    private static final String CUSTOM_ROLE_DSC = "customDsc";
    private static final String CUSTOM_BP_ID = "00000000";
    private static final String CUSTOM_BP_NAME = "自定义用户";
    private static final String SEND_TYPE_MANUAL = "M";
    private static final String SEND_FLAG_YES = "YES";
    private static final int SMS_BYTE_LIMIT = 1000;
    private static final String BUSINESS_DATE_PATTERN_CN = "yyyy年MM月dd日";

    private final CurrentRequestContextService currentRequestContextService;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumSmsRepository caseSumSmsRepository;
    private final ContentTemplateRepository contentTemplateRepository;
    private final DBChannelRecordRepository dbChannelRecordRepository;
    private final MiddleSmsRepository middleSmsRepository;
    private final SmsContentRenderer smsContentRenderer;
    private final SystemBusinessDateService businessDateService;

    public CollectionSmsService(
            CurrentRequestContextService currentRequestContextService,
            NamedParameterJdbcTemplate jdbcTemplate,
            RuTaskRepository ruTaskRepository,
            CaseSumSmsRepository caseSumSmsRepository,
            ContentTemplateRepository contentTemplateRepository,
            DBChannelRecordRepository dbChannelRecordRepository,
            MiddleSmsRepository middleSmsRepository,
            SmsContentRenderer smsContentRenderer,
            SystemBusinessDateService businessDateService) {
        this.currentRequestContextService = currentRequestContextService;
        this.jdbcTemplate = jdbcTemplate;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumSmsRepository = caseSumSmsRepository;
        this.contentTemplateRepository = contentTemplateRepository;
        this.dbChannelRecordRepository = dbChannelRecordRepository;
        this.middleSmsRepository = middleSmsRepository;
        this.smsContentRenderer = smsContentRenderer;
        this.businessDateService = businessDateService;
    }

    /**
     * 装载短信弹窗：按任务队列授权模板、合同手机号，并按模板/收件人渲染预览正文。
     */
    @Transactional(readOnly = true)
    public CollectionSmsOptionsResponse smsOptions(String taskId, String templateId, String receiverKey) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumSms caseSumSms = caseSumSmsRepository
                .findById(task.getCaseId())
                .orElseThrow(() -> new WcsException("CASE_SUM_SMS_NOT_FOUND", "案件短信汇总不存在"));

        List<CollectionSmsOptionDto> templates = loadTemplates(task.getTaskCategoryId());
        if (templates.isEmpty()) {
            return new CollectionSmsOptionsResponse(
                    task.getTaskId(),
                    task.getCaseId(),
                    caseSumSms.getContractNo(),
                    true,
                    false,
                    List.of(),
                    null,
                    List.of(),
                    null,
                    null);
        }

        List<CollectionSmsReceiverDto> receivers = loadReceivers(caseSumSms.getContractId());
        if (receivers.isEmpty()) {
            return new CollectionSmsOptionsResponse(
                    task.getTaskId(),
                    task.getCaseId(),
                    caseSumSms.getContractNo(),
                    false,
                    true,
                    templates,
                    templates.get(0).value(),
                    List.of(),
                    null,
                    null);
        }

        String selectedTemplateId = resolveSelectedTemplateId(templates, templateId);
        String selectedReceiverKey = resolveSelectedReceiverKey(receivers, receiverKey);
        CollectionSmsReceiverDto selectedReceiver = receivers.stream()
                .filter(item -> item.receiverKey().equals(selectedReceiverKey))
                .findFirst()
                .orElse(receivers.get(0));

        String smsContent = renderPreview(caseSumSms, selectedTemplateId, selectedReceiver);
        return new CollectionSmsOptionsResponse(
                task.getTaskId(),
                task.getCaseId(),
                caseSumSms.getContractNo(),
                false,
                false,
                templates,
                selectedTemplateId,
                receivers,
                selectedReceiver.receiverKey(),
                smsContent);
    }

    /**
     * 人工发送短信：校验后写 BD_CHANNEL_RECORD + BD_MIDDLE_SMS（网关中间表，非同步外呼）。
     */
    @Transactional
    public void sendSms(String taskId, CollectionSmsRequest request) {
        var ctx = currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        if (request == null) {
            throw new WcsException("SMS_REQUEST_REQUIRED", "短信请求不能为空");
        }

        String templateId = requireText(request.getTemplateId(), "请选择短信模板");
        String smsContent = requireText(request.getSmsContent(), "请添加催收短信内容！");
        if (strByteLength(smsContent) >= SMS_BYTE_LIMIT) {
            throw new WcsException("SMS_CONTENT_TOO_LONG", "短信内容不能大于1000个字符");
        }

        String receiverMode = StringUtils.hasText(request.getReceiverMode()) ? request.getReceiverMode().trim() : "0";
        String bpRoleCde;
        String bpRoleDsc;
        String bpId;
        String bpName;
        String phone;

        if ("1".equals(receiverMode)) {
            // 自定义号码：对齐旧 msgReceiver=1 临时角色
            phone = requireText(request.getCustomPhone(), "请输入手机号码");
            if (!phone.matches("^1\\d{10}$")) {
                throw new WcsException("SMS_PHONE_INVALID", "请输入正确的手机号或电话号码");
            }
            bpRoleCde = CUSTOM_ROLE_CDE;
            bpRoleDsc = CUSTOM_ROLE_DSC;
            bpId = CUSTOM_BP_ID;
            bpName = CUSTOM_BP_NAME;
        } else {
            String receiverKey = requireText(request.getReceiverKey(), "请选择手机号码");
            String[] parts = receiverKey.split(",", -1);
            if (parts.length < 5) {
                throw new WcsException("SMS_RECEIVER_INVALID", "收件人参数无效");
            }
            bpRoleCde = parts[0];
            bpRoleDsc = parts[1];
            bpId = parts[2];
            bpName = parts[3];
            phone = parts[4];
            if (!StringUtils.hasText(phone) || !phone.trim().matches("^1\\d{10}$")) {
                throw new WcsException("SMS_PHONE_INVALID", "请输入正确的手机号或电话号码");
            }
            phone = phone.trim();
        }

        ContentTemplate template = contentTemplateRepository
                .findById(templateId)
                .orElseThrow(() -> new WcsException("SMS_TEMPLATE_NOT_FOUND", "短信模板不存在"));

        LocalDateTime sendDateTime = businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
        Date sendTime = Date.from(sendDateTime.atZone(ZoneId.systemDefault()).toInstant());

        DBChannelRecord channelRecord = new DBChannelRecord();
        channelRecord.setRecordId(UUID.randomUUID().toString().replace("-", ""));
        channelRecord.setSmsResult(smsContent);
        channelRecord.setSendTime(sendTime);
        channelRecord.setBpRoleCde(bpRoleCde);
        channelRecord.setBpRoleDsc(bpRoleDsc);
        channelRecord.setBpFullname(bpName);
        channelRecord.setBpId(parseBpId(bpId));
        channelRecord.setTemplateId(templateId);
        channelRecord.setTemplateName(template.getContentTemplateName());
        channelRecord.setSmsPhone(phone);
        channelRecord.setSendFlag(SEND_FLAG_YES);
        channelRecord.setUserId(ctx.userId());
        channelRecord.setCaseId(task.getCaseId());
        channelRecord.setSendType(SEND_TYPE_MANUAL);
        dbChannelRecordRepository.save(channelRecord);

        MiddleSms middleSms = new MiddleSms();
        middleSms.setId(nextMiddleSmsId());
        middleSms.setDbChannelRecordId(channelRecord.getRecordId());
        middleSms.setInsertTime(sendTime);
        middleSms.setSendContent(smsContent);
        middleSms.setSendNo(phone);
        middleSmsRepository.save(middleSms);
    }

    private String renderPreview(CaseSumSms source, String templateId, CollectionSmsReceiverDto receiver) {
        ContentTemplate template = contentTemplateRepository
                .findById(templateId)
                .orElseThrow(() -> new WcsException("SMS_TEMPLATE_NOT_FOUND", "短信模板不存在"));

        // 仅用于渲染的工作副本，不回写 CASE_SUM_SMS（对齐旧 actChangeUser 的临时字段语义）
        CaseSumSms renderEntity = copyForRender(source);
        renderEntity.setBusinessPartnerNme(receiver.bpName());
        String genderTitle = loadGenderTitle(receiver.bpId());
        if (StringUtils.hasText(genderTitle)) {
            renderEntity.setGenderSts(genderTitle);
        }

        String businessDateText = businessDateService.formatBusinessDate(
                BUSINESS_DATE_PATTERN_CN, BusinessDateConstants.CASE_TYPE_ONE);
        Map<String, String> extras = smsContentRenderer.businessDateExtras(businessDateText);
        return smsContentRenderer.render(template.getContentTemplateDocument(), renderEntity, extras);
    }

    private CaseSumSms copyForRender(CaseSumSms source) {
        CaseSumSms copy = new CaseSumSms();
        copy.setCaseId(source.getCaseId());
        copy.setBusinessPartnerNme(source.getBusinessPartnerNme());
        copy.setContractId(source.getContractId());
        copy.setGenderSts(source.getGenderSts());
        copy.setTotalOdAmt(source.getTotalOdAmt());
        copy.setContractNo(source.getContractNo());
        copy.setPaymentDd(source.getPaymentDd());
        copy.setAccountNbr(source.getAccountNbr());
        return copy;
    }

    /** 性别称谓：M→先生 / F→女士，供模板 [[genderSts]] 使用。 */
    private String loadGenderTitle(String bpId) {
        if (!StringUtils.hasText(bpId)) {
            return "";
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select decode(GENDER_STS, 'M', '先生', 'F', '女士', '') as GENDER_STS
                  from BP_INDIVIDUAL
                 where BUSINESS_PARTNER_ID = :bpId
                """,
                new MapSqlParameterSource("bpId", bpId.trim()));
        if (rows.isEmpty() || rows.get(0).get("GENDER_STS") == null) {
            return "";
        }
        return String.valueOf(rows.get(0).get("GENDER_STS"));
    }

    private List<CollectionSmsOptionDto> loadTemplates(String taskCategoryId) {
        if (!StringUtils.hasText(taskCategoryId)) {
            return List.of();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select t.CONTENT_TEMPLATE_ID as contentTemplateId,
                       t.CONTENT_TEMPLATE_NAME as contentTemplateName
                  from TM_CONTENT_TEMPLATE t
                 where t.CONTENT_TEMPLATE_ID in (
                       select a.TEMPLATE_ID
                         from TMP_TASK_AUTH a
                        where a.TASK_CATEGORY_ID = :taskCategoryId)
                   and t.CONTENT_TYPE_ID = :contentType
                   and t.DISABLE_FLAG = 'N'
                 order by t.CONTENT_TEMPLATE_ID
                """,
                new MapSqlParameterSource()
                        .addValue("taskCategoryId", taskCategoryId.trim())
                        .addValue("contentType", CONTENT_TYPE_SMS));
        List<CollectionSmsOptionDto> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String id = stringValue(row.get("contentTemplateId"));
            String name = stringValue(row.get("contentTemplateName"));
            if (StringUtils.hasText(id)) {
                result.add(new CollectionSmsOptionDto(id, name));
            }
        }
        return result;
    }

    private List<CollectionSmsReceiverDto> loadReceivers(Long contractId) {
        if (contractId == null) {
            return List.of();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select brc.ROLE_CDE as ROLECODE,
                       brc.ROLE_DSC as ROLEDSC,
                       cbp.BUSINESS_PARTNER_ID as BPID,
                       bpm.BUSINESS_PARTNER_NME as BPNAME,
                       bpp.PHONE_NBR as PHONENBR
                  from CONTRACT_BP cbp
                  left join BP_ROLE_CODE brc on cbp.ROLE_CDE = brc.ROLE_CDE
                  left join BP_MAIN bpm on cbp.BUSINESS_PARTNER_ID = bpm.BUSINESS_PARTNER_ID
                  left join BP_PHONE bpp on cbp.BUSINESS_PARTNER_ID = bpp.BUSINESS_PARTNER_ID
                 where cbp.CONTRACT_ID = :contractId
                   and bpp.PHONE_TYPE_CDE = :phoneType
                   and brc.ROLE_CDE in (:roleBorrower, :roleCoborrower, :roleGuarantor)
                 order by brc.ROLE_DSC
                """,
                new MapSqlParameterSource()
                        .addValue("contractId", contractId)
                        .addValue("phoneType", PHONE_TYPE_CELL)
                        .addValue("roleBorrower", ROLE_BORROWER)
                        .addValue("roleCoborrower", ROLE_COBORROWER)
                        .addValue("roleGuarantor", ROLE_GUARANTOR));

        List<CollectionSmsReceiverDto> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String roleCode = stringValue(row.get("ROLECODE"));
            String roleDsc = stringValue(row.get("ROLEDSC"));
            String bpId = stringValue(row.get("BPID"));
            String bpName = stringValue(row.get("BPNAME"));
            String phoneNbr = stringValue(row.get("PHONENBR"));
            if (!StringUtils.hasText(phoneNbr)) {
                continue;
            }
            String key = String.join(",", roleCode, roleDsc, bpId, bpName, phoneNbr);
            String label = roleDsc + " / " + bpName + " / " + phoneNbr;
            result.add(new CollectionSmsReceiverDto(key, roleCode, roleDsc, bpId, bpName, phoneNbr, label));
        }
        return result;
    }

    private Long nextMiddleSmsId() {
        Long id = jdbcTemplate.queryForObject(
                "select SEQ_MIDDLE_SMS.NEXTVAL from dual", new MapSqlParameterSource(), Long.class);
        if (id == null) {
            throw new WcsException("MIDDLE_SMS_SEQ_FAILED", "获取短信中间表序列失败");
        }
        return id;
    }

    private RuTask requireTask(String taskId) {
        String id = requireText(taskId, "taskId 不能为空");
        return ruTaskRepository
                .findById(id)
                .orElseThrow(() -> new WcsException("TASK_NOT_FOUND", "任务不存在"));
    }

    private String resolveSelectedTemplateId(List<CollectionSmsOptionDto> templates, String templateId) {
        if (StringUtils.hasText(templateId)
                && templates.stream().anyMatch(item -> item.value().equals(templateId.trim()))) {
            return templateId.trim();
        }
        return templates.get(0).value();
    }

    private String resolveSelectedReceiverKey(List<CollectionSmsReceiverDto> receivers, String receiverKey) {
        if (StringUtils.hasText(receiverKey)
                && receivers.stream().anyMatch(item -> item.receiverKey().equals(receiverKey))) {
            return receiverKey;
        }
        return receivers.get(0).receiverKey();
    }

    private Long parseBpId(String bpId) {
        if (!StringUtils.hasText(bpId)) {
            return null;
        }
        try {
            return Long.valueOf(bpId.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** 对齐旧 strByteLength：按平台默认字符集计字节（非 ASCII 通常 2 字节）。 */
    private int strByteLength(String str) {
        return str.getBytes(Charset.defaultCharset()).length;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("SMS_VALIDATION", message);
        }
        return value.trim();
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
