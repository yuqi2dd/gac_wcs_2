package com.worldline.wcs.web.bizparameters.etconfig;

import com.worldline.wcs.base.jpa.etconfig.EtChargeRule;
import com.worldline.wcs.base.jpa.etconfig.EtChargeRuleRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class EtChargeRuleService {

    private static final String VALID_FLAG = "Y";
    private static final String INVALID_FLAG = "N";

    private final EtChargeRuleRepository etChargeRuleRepository;
    private final EntityManager entityManager;

    public EtChargeRuleService(
            EtChargeRuleRepository etChargeRuleRepository,
            EntityManager entityManager) {
        this.etChargeRuleRepository = etChargeRuleRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<EtChargeRuleDto> query() {
        return etChargeRuleRepository.findByIsValidOrderByEtConfigTypeAscPriorityIdAsc(VALID_FLAG).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void create(EtChargeRuleCreateRequest request) {
        if (request == null) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", "提前还款补偿金比例规则请求不能为空");
        }
        Timestamp now = new Timestamp(System.currentTimeMillis());
        EtChargeRule entity = new EtChargeRule();
        entity.setId(generateId());
        entity.setCreateTime(now);
        entity.setCreateUser(UserContext.currentUserIdOrSystem());
        entity.setUpdateTime(now);
        entity.setUpdateUser(UserContext.currentUserIdOrSystem());
        entity.setIsValid(VALID_FLAG);
        fillEntity(entity, request.etConfigType(), request.priorityId(), request.rentalIdStart(), request.rentalIdEnd(),
                request.customerRteStart(), request.customerRteEnd(), request.overdueDdStart(), request.overdueDdEnd(),
                request.requestStatusDsc(), request.financialProductNme(), request.etChargePercentage(), request.remark());
        etChargeRuleRepository.save(entity);
        entityManager.flush();
    }

    @Transactional
    public void update(String id, EtChargeRuleUpdateRequest request) {
        if (request == null) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", "提前还款补偿金比例规则请求不能为空");
        }
        String normalizedId = requireText(id, "规则ID不能为空");
        if (StringUtils.hasText(request.id()) && !normalizedId.equals(request.id().trim())) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", "路径ID与请求体ID不一致");
        }
        EtChargeRule entity = findActiveById(normalizedId);
        entity.setUpdateTime(new Timestamp(System.currentTimeMillis()));
        entity.setUpdateUser(UserContext.currentUserIdOrSystem());
        fillEntity(entity, request.etConfigType(), request.priorityId(), request.rentalIdStart(), request.rentalIdEnd(),
                request.customerRteStart(), request.customerRteEnd(), request.overdueDdStart(), request.overdueDdEnd(),
                request.requestStatusDsc(), request.financialProductNme(), request.etChargePercentage(), request.remark());
        etChargeRuleRepository.save(entity);
        entityManager.flush();
    }

    @Transactional
    public void delete(String id) {
        EtChargeRule entity = findActiveById(id);
        entity.setIsValid(INVALID_FLAG);
        entity.setUpdateTime(new Timestamp(System.currentTimeMillis()));
        entity.setUpdateUser(UserContext.currentUserIdOrSystem());
        etChargeRuleRepository.save(entity);
        entityManager.flush();
    }

    private EtChargeRule findActiveById(String id) {
        String normalizedId = requireText(id, "规则ID不能为空");
        EtChargeRule entity = etChargeRuleRepository.findById(normalizedId)
                .orElseThrow(() -> new WcsException("ET_CHARGE_RULE_NOT_FOUND", "提前还款补偿金比例规则不存在：" + normalizedId));
        if (!VALID_FLAG.equalsIgnoreCase(blankToNull(entity.getIsValid()))) {
            throw new WcsException("ET_CHARGE_RULE_NOT_FOUND", "提前还款补偿金比例规则不存在：" + normalizedId);
        }
        return entity;
    }

    private EtChargeRuleDto toDto(EtChargeRule entity) {
        return new EtChargeRuleDto(
                blankToNull(entity.getId()),
                blankToNull(entity.getEtConfigType()),
                typeLabel(entity.getEtConfigType()),
                entity.getPriorityId(),
                entity.getRentalIdStart(),
                entity.getRentalIdEnd(),
                entity.getCustomerRteStart(),
                entity.getCustomerRteEnd(),
                entity.getOverdueDdStart(),
                entity.getOverdueDdEnd(),
                blankToNull(entity.getRequestStatusDsc()),
                blankToNull(entity.getFinancialProductNme()),
                entity.getEtChargePercentage(),
                blankToNull(entity.getRemark()));
    }

    private void fillEntity(
            EtChargeRule entity,
            String etConfigType,
            Integer priorityId,
            Integer rentalIdStart,
            Integer rentalIdEnd,
            BigDecimal customerRteStart,
            BigDecimal customerRteEnd,
            Integer overdueDdStart,
            Integer overdueDdEnd,
            String requestStatusDsc,
            String financialProductNme,
            BigDecimal etChargePercentage,
            String remark) {
        entity.setEtConfigType(normalizeType(etConfigType));
        entity.setPriorityId(normalizeRequiredInteger(priorityId, "优先级别不能为空"));
        entity.setRentalIdStart(normalizeOptionalInteger(rentalIdStart, "实际已还款期数-开始不能小于0"));
        entity.setRentalIdEnd(normalizeOptionalInteger(rentalIdEnd, "实际已还款期数-结束不能小于0"));
        entity.setCustomerRteStart(normalizeOptionalDecimal(customerRteStart, "客户利率-开始(%)不能小于0"));
        entity.setCustomerRteEnd(normalizeOptionalDecimal(customerRteEnd, "客户利率-结束(%)不能小于0"));
        entity.setOverdueDdStart(normalizeOptionalInteger(overdueDdStart, "逾期天数-开始不能小于0"));
        entity.setOverdueDdEnd(normalizeOptionalInteger(overdueDdEnd, "逾期天数-结束不能小于0"));
        entity.setRequestStatusDsc(limitLength(requestStatusDsc, 100, "合同状态最大长度不能超过100位"));
        entity.setFinancialProductNme(limitLength(financialProductNme, 100, "金融产品名称最大长度不能超过100位"));
        entity.setEtChargePercentage(normalizeRequiredDecimal(etChargePercentage, "ET违约金的计算比例(%)不能为空"));
        entity.setRemark(limitLength(remark, 120, "备注最大长度不能超过120位"));
        validateRanges(entity.getRentalIdStart(), entity.getRentalIdEnd(), entity.getCustomerRteStart(), entity.getCustomerRteEnd(),
                entity.getOverdueDdStart(), entity.getOverdueDdEnd());
    }

    private void validateRanges(
            Integer rentalIdStart,
            Integer rentalIdEnd,
            BigDecimal customerRteStart,
            BigDecimal customerRteEnd,
            Integer overdueDdStart,
            Integer overdueDdEnd) {
        if (rentalIdStart != null && rentalIdEnd != null && rentalIdStart > rentalIdEnd) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_RANGE", "实际已还款期数-开始必须小于或等于实际已还款期数-结束");
        }
        if (customerRteStart != null && customerRteEnd != null && customerRteStart.compareTo(customerRteEnd) > 0) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_RANGE", "客户利率-开始(%)必须小于或等于客户利率-结束(%)");
        }
        if (overdueDdStart != null && overdueDdEnd != null && overdueDdStart > overdueDdEnd) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_RANGE", "逾期天数-开始必须小于或等于逾期天数-结束");
        }
    }

    private String normalizeType(String value) {
        String normalized = requireText(value, "补偿金类型不能为空");
        if (!"1".equals(normalized) && !"2".equals(normalized)) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_TYPE", "补偿金类型仅支持 1 或 2");
        }
        return normalized;
    }

    private Integer normalizeRequiredInteger(Integer value, String emptyMessage) {
        if (value == null) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", emptyMessage);
        }
        if (value < 0) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", "数值不能小于0");
        }
        return value;
    }

    private Integer normalizeOptionalInteger(Integer value, String invalidMessage) {
        if (value == null) {
            return null;
        }
        if (value < 0) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", invalidMessage);
        }
        return value;
    }

    private BigDecimal normalizeRequiredDecimal(BigDecimal value, String emptyMessage) {
        if (value == null) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", emptyMessage);
        }
        return normalizeOptionalDecimal(value, "数值不能小于0");
    }

    private BigDecimal normalizeOptionalDecimal(BigDecimal value, String invalidMessage) {
        if (value == null) {
            return null;
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", invalidMessage);
        }
        return value;
    }

    private String limitLength(String value, int maxLength, String message) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        if (normalized.length() > maxLength) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("ET_CHARGE_RULE_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String typeLabel(String type) {
        return "2".equals(blankToNull(type)) ? "补偿金参考" : "补偿金";
    }

    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
