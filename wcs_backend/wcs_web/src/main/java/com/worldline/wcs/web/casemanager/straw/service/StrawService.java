package com.worldline.wcs.web.casemanager.straw.service;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyer;
import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyerRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.web.casemanager.straw.dto.StrawOptionsResponse;
import com.worldline.wcs.web.casemanager.straw.dto.StrawRequest;
import com.worldline.wcs.web.casemanager.straw.dto.StrawSubmitResponse;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理详情「代购信息」(STRAW)：
 * 对齐旧 StrawBuyerInfoWebAction.PreUpdate / Update，维护 BD_STRAW_BUYER 并同步 CM_CASE_SUM.STRAWBUYER_FLAG。
 */
@Service
public class StrawService {

    private static final String FLAG_TRUE = "T";
    private static final String FLAG_FALSE = "F";

    private final CurrentRequestContextService currentRequestContextService;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final StrawBuyerRepository strawBuyerRepository;

    public StrawService(
            CurrentRequestContextService currentRequestContextService,
            RuTaskRepository ruTaskRepository,
            CaseSumNewRepository caseSumNewRepository,
            StrawBuyerRepository strawBuyerRepository) {
        this.currentRequestContextService = currentRequestContextService;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.strawBuyerRepository = strawBuyerRepository;
    }

    /**
     * 装载代购信息弹窗：返回当前代购标识与明细字段。
     */
    @Transactional(readOnly = true)
    public StrawOptionsResponse strawOptions(String taskId) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());
        StrawBuyer strawBuyer = strawBuyerRepository.findFirstByCaseId(task.getCaseId()).orElse(null);
        return new StrawOptionsResponse(
                task.getTaskId(),
                task.getCaseId(),
                blankToNull(caseSum.getContractNo()),
                normalizeFlag(strawBuyer == null ? null : strawBuyer.getHasStrawbuyer()),
                blankToNull(strawBuyer == null ? null : strawBuyer.getStrawbuyerName()),
                blankToNull(strawBuyer == null ? null : strawBuyer.getStrawbuyerIdNumber()),
                blankToNull(strawBuyer == null ? null : strawBuyer.getStrawbuyerContactPhone()),
                blankToNull(strawBuyer == null ? null : strawBuyer.getStrawbuyerResidentialAddress()),
                blankToNull(strawBuyer == null ? null : strawBuyer.getStrawbuyerWorkAddress()),
                blankToNull(strawBuyer == null ? null : strawBuyer.getStrawbuyerUnitAddress()));
    }

    /**
     * 保存代购信息并同步案件标识。
     */
    @Transactional
    public StrawSubmitResponse saveStraw(String taskId, StrawRequest request) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());
        if (request == null) {
            throw new WcsException("STRAW_BAD_REQUEST", "代购信息参数不能为空");
        }
        String hasStrawbuyer = normalizeFlag(request.getHasStrawbuyer());
        validateRequest(request);

        StrawBuyer strawBuyer = strawBuyerRepository.findFirstByCaseId(task.getCaseId()).orElseGet(StrawBuyer::new);
        if (!StringUtils.hasText(strawBuyer.getStrawbuyerId())) {
            strawBuyer.setStrawbuyerId(UUID.randomUUID().toString().replace("-", ""));
        }
        strawBuyer.setCaseId(task.getCaseId());
        strawBuyer.setHasStrawbuyer(hasStrawbuyer);
        // 对齐旧页面行为：标识切换为 F 时，保存时必须清空全部明细字段。
        if (FLAG_FALSE.equals(hasStrawbuyer)) {
            strawBuyer.setStrawbuyerName(null);
            strawBuyer.setStrawbuyerIdNumber(null);
            strawBuyer.setStrawbuyerContactPhone(null);
            strawBuyer.setStrawbuyerResidentialAddress(null);
            strawBuyer.setStrawbuyerWorkAddress(null);
            strawBuyer.setStrawbuyerUnitAddress(null);
        } else {
            strawBuyer.setStrawbuyerName(trimLength(request.getStrawbuyerName(), 100));
            strawBuyer.setStrawbuyerIdNumber(trimLength(request.getStrawbuyerIdNumber(), 20));
            strawBuyer.setStrawbuyerContactPhone(trimLength(request.getStrawbuyerContactPhone(), 20));
            strawBuyer.setStrawbuyerResidentialAddress(trimLength(request.getStrawbuyerResidentialAddress(), 300));
            strawBuyer.setStrawbuyerWorkAddress(trimLength(request.getStrawbuyerWorkAddress(), 300));
            strawBuyer.setStrawbuyerUnitAddress(trimLength(request.getStrawbuyerUnitAddress(), 300));
        }

        caseSum.setStrawbuyerFlag(hasStrawbuyer);
        strawBuyerRepository.save(strawBuyer);
        caseSumNewRepository.save(caseSum);
        return new StrawSubmitResponse("detail");
    }

    /**
     * 服务端防御校验：
     * 1) 非 ASCII 校验保持与旧 JSP 一致；2) 长度按实体列上限限制，避免 Oracle 列超长。
     */
    private void validateRequest(StrawRequest request) {
        ensureNoFullWidth(request.getStrawbuyerIdNumber(), "代购人证件号格式不正确");
        ensureNoFullWidth(request.getStrawbuyerContactPhone(), "联系电话格式不正确");
        ensureLength(request.getStrawbuyerName(), 100, "代购人姓名长度不能超过100");
        ensureLength(request.getStrawbuyerIdNumber(), 20, "代购人证件号长度不能超过20");
        ensureLength(request.getStrawbuyerContactPhone(), 20, "联系电话长度不能超过20");
        ensureLength(request.getStrawbuyerResidentialAddress(), 300, "居住地址长度不能超过300");
        ensureLength(request.getStrawbuyerWorkAddress(), 300, "工作地址长度不能超过300");
        ensureLength(request.getStrawbuyerUnitAddress(), 300, "单位地址长度不能超过300");
    }

    private RuTask requireTask(String taskId) {
        String normalizedTaskId = WcsValidation.requireText(taskId, "STRAW_BAD_REQUEST", "taskId 不能为空");
        return ruTaskRepository
                .findById(normalizedTaskId)
                .orElseThrow(() -> new WcsException("STRAW_TASK_NOT_FOUND", "任务不存在"));
    }

    private CaseSumNew requireCaseSum(String caseId) {
        String normalizedCaseId = WcsValidation.requireText(caseId, "STRAW_BAD_REQUEST", "caseId 不能为空");
        return caseSumNewRepository
                .findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("STRAW_CASE_NOT_FOUND", "案件不存在"));
    }

    private String normalizeFlag(String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return FLAG_FALSE;
        }
        String upper = normalized.toUpperCase(Locale.ROOT);
        if (FLAG_TRUE.equals(upper) || FLAG_FALSE.equals(upper)) {
            return upper;
        }
        throw new WcsException("STRAW_BAD_REQUEST", "代购标识必须为 T 或 F");
    }

    private void ensureNoFullWidth(String value, String message) {
        String text = blankToNull(value);
        if (text == null) {
            return;
        }
        if (text.matches(".*[^\\x00-\\xff].*")) {
            throw new WcsException("STRAW_VALIDATION", message);
        }
    }

    private void ensureLength(String value, int maxLength, String message) {
        String text = blankToNull(value);
        if (text == null) {
            return;
        }
        if (text.length() > maxLength) {
            throw new WcsException("STRAW_VALIDATION", message);
        }
    }

    private String trimLength(String value, int maxLength) {
        String text = blankToNull(value);
        if (text == null) {
            return null;
        }
        return text.length() > maxLength ? text.substring(0, maxLength) : text;
    }

    private String blankToNull(String value) {
        return WcsStrings.blankToNull(value);
    }
}
