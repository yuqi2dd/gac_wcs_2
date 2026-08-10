package com.worldline.wcs.web.bizparameters.dealer;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.dealer.Dealer;
import com.worldline.wcs.base.jpa.dealer.DealerRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerDto;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerPreUpdateResponse;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerQueryResponse;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.DealerSaveRequest;
import com.worldline.wcs.web.bizparameters.dealer.DealerDtos.OptionItem;
import jakarta.persistence.criteria.Predicate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 经销商信息维护业务：分页查询、详情、编辑，以及更新后同步案件汇总经销商名称。
 */
@Service
public class DealerService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private final DealerRepository dealerRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final EnumLoader enumLoader;

    public DealerService(
            DealerRepository dealerRepository,
            CaseSumNewRepository caseSumNewRepository,
            EnumLoader enumLoader) {
        this.dealerRepository = dealerRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.enumLoader = enumLoader;
    }

    /**
     * 按经销商名称模糊分页查询。
     *
     * @param page       页码（从 1 起）
     * @param size       每页条数
     * @param dealerName 名称关键字，可空
     */
    @Transactional(readOnly = true)
    public DealerQueryResponse query(Integer page, Integer size, String dealerName) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? DEFAULT_PAGE_SIZE : size;
        Specification<Dealer> specification = buildQuerySpec(dealerName);
        Page<Dealer> result = dealerRepository.findAll(
                specification,
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.ASC, "dealerName")));
        List<DealerDto> items = result.getContent().stream().map(this::toDto).toList();
        return new DealerQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    /**
     * 按主键查询详情。
     */
    @Transactional(readOnly = true)
    public DealerDto detail(String id) {
        return toDto(findRequired(id));
    }

    /**
     * 编辑前回填记录并返回表单枚举选项。
     */
    @Transactional(readOnly = true)
    public DealerPreUpdateResponse preUpdate(String id) {
        return new DealerPreUpdateResponse(
                toDto(findRequired(id)),
                toOptions(enumLoader.loadByName("YesOrNo")),
                toOptions(enumLoader.loadByName("BlankOrYesOrNo")));
    }

    /**
     * 更新经销商信息：强制标记已修改，并同步案件汇总表中的经销商名称。
     *
     * @param request 更新字段；主键与名称必填
     */
    @Transactional
    public void update(DealerSaveRequest request) {
        if (request == null) {
            throw new WcsException("DEALER_INVALID_REQUEST", "请求体不能为空");
        }
        Dealer entity = findRequired(request.id());
        String dealerName = requireMaxLength(request.dealerName(), "经销商名称", 100, true);
        applyUpdatableFields(entity, request, dealerName);
        // 人工维护后标记为已修改，避免日切批处理覆盖本条记录
        entity.setIsModify("Y");
        dealerRepository.save(entity);
        caseSumNewRepository.updateDealerNameByDealerId(entity.getId(), dealerName);
    }

    private Specification<Dealer> buildQuerySpec(String dealerName) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(dealerName)) {
                String keyword = dealerName.trim().toLowerCase(Locale.ROOT);
                predicates.add(cb.like(cb.lower(root.get("dealerName")), "%" + keyword + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private void applyUpdatableFields(Dealer entity, DealerSaveRequest request, String dealerName) {
        entity.setDealerName(dealerName);
        entity.setDealerPhone(requireMaxLength(request.dealerPhone(), "经销店电话", 20, true));
        entity.setDealerAddr(requireMaxLength(request.dealerAddr(), "经销店地址", 100, true));
        entity.setDealerContactName(requireMaxLength(request.dealerContactName(), "联系人", 100, false));
        entity.setDealerContactPhone(requireMaxLength(request.dealerContactPhone(), "经销店联系人电话", 20, false));
        entity.setDealerEmail(requireMaxLength(request.dealerEmail(), "经销商联系邮箱", 50, true));
        entity.setDealerFaName(requireMaxLength(request.dealerFaName(), "FA姓名", 60, true));
        entity.setDealerFcName(requireMaxLength(request.dealerFcName(), "FC姓名", 60, true));
        entity.setDealerDmName(requireMaxLength(request.dealerDmName(), "DM姓名", 60, true));
        entity.setDealerFaPhone(requireMaxLength(request.dealerFaPhone(), "FA联系电话", 18, true));
        entity.setDealerFcPhone(requireMaxLength(request.dealerFcPhone(), "FC联系电话", 18, true));
        entity.setDealerDmPhone(requireMaxLength(request.dealerDmPhone(), "DM联系电话", 18, true));
        entity.setIsMaintenance(normalizeBlankOrYesOrNo(request.isMaintenance(), "是否提供逾期客户维修保养情况"));
        entity.setIsHelpFind(normalizeBlankOrYesOrNo(request.isHelpFind(), "是否协助查找车辆"));
        entity.setIsHelpGps(normalizeBlankOrYesOrNo(request.isHelpGps(), "是否协助贴gps定位工具"));
        entity.setIsHelpCollection(normalizeBlankOrYesOrNo(request.isHelpCollection(), "是否协助存放回收车辆"));
        entity.setIsHelpReturn(normalizeBlankOrYesOrNo(request.isHelpReturn(), "是否协助交还客户车辆"));
        entity.setIsHelpPhone(normalizeBlankOrYesOrNo(request.isHelpPhone(), "是否协助进行电话联系客户"));
        entity.setIsHelpFv(normalizeBlankOrYesOrNo(request.isHelpFv(), "是否协助进行实地回访"));
        entity.setIsHelpFile(normalizeBlankOrYesOrNo(request.isHelpFile(), "是否协助现场签署文件或交收相关文件"));
        entity.setIsHelpCollectionInfo(
                normalizeBlankOrYesOrNo(request.isHelpCollectionInfo(), "是否协助收集客户最新的信息（联系方式，地址，等）"));
    }

    private Dealer findRequired(String id) {
        String normalized = requireText(id, "经销商ID不能为空");
        return dealerRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("DEALER_NOT_FOUND", "经销商不存在：" + normalized));
    }

    private DealerDto toDto(Dealer entity) {
        return new DealerDto(
                blankToNull(entity.getId()),
                blankToNull(entity.getDealerName()),
                blankToNull(entity.getDealerPhone()),
                blankToNull(entity.getDealerAddr()),
                blankToNull(entity.getDealerContactName()),
                blankToNull(entity.getDealerContactPhone()),
                blankToNull(entity.getDealerEmail()),
                blankToNull(entity.getDealerFaName()),
                blankToNull(entity.getDealerFcName()),
                blankToNull(entity.getDealerDmName()),
                blankToNull(entity.getDealerFaPhone()),
                blankToNull(entity.getDealerFcPhone()),
                blankToNull(entity.getDealerDmPhone()),
                blankToNull(entity.getIsMaintenance()),
                blankToNull(entity.getIsHelpFind()),
                blankToNull(entity.getIsHelpGps()),
                blankToNull(entity.getIsHelpCollection()),
                blankToNull(entity.getIsHelpReturn()),
                blankToNull(entity.getIsHelpPhone()),
                blankToNull(entity.getIsHelpFv()),
                blankToNull(entity.getIsHelpFile()),
                blankToNull(entity.getIsHelpCollectionInfo()),
                blankToNull(entity.getIsModify()),
                formatDate(entity.getCreateTime()));
    }

    private List<OptionItem> toOptions(EnumLoader.EnumData enumData) {
        if (enumData == null || enumData.getData() == null) {
            return List.of();
        }
        return enumData.getData().stream()
                .map(item -> new OptionItem(
                        item.id() == null ? "" : item.id(),
                        item.value() == null ? "" : item.value()))
                .toList();
    }

    private String normalizeBlankOrYesOrNo(String value, String fieldLabel) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (!"Y".equals(normalized) && !"N".equals(normalized)) {
            throw new WcsException("DEALER_INVALID_FLAG", fieldLabel + "只能是空、Y 或 N");
        }
        return normalized;
    }

    private String requireMaxLength(String value, String fieldLabel, int maxLength, boolean required) {
        if (!StringUtils.hasText(value)) {
            if (required) {
                throw new WcsException("DEALER_FIELD_REQUIRED", fieldLabel + "不能为空");
            }
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new WcsException("DEALER_FIELD_TOO_LONG", fieldLabel + "长度不能超过" + maxLength);
        }
        return trimmed;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("DEALER_FIELD_REQUIRED", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String formatDate(Date value) {
        if (value == null) {
            return null;
        }
        return new SimpleDateFormat(DATE_TIME_PATTERN).format(value);
    }
}
