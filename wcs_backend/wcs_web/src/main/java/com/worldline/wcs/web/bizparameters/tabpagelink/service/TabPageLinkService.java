package com.worldline.wcs.web.bizparameters.tabpagelink.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.operationlink.entity.TaskCategoryPosition;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageDto;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkAddRequest;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkCheckAddResponse;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkPreAddResponse;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkQueryFilter;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkQueryResponse;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkRow;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkSelectOption;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkUpdateRequest;
import com.worldline.wcs.web.bizparameters.tabpagelink.entity.TabPage;
import com.worldline.wcs.web.bizparameters.tabpagelink.entity.TabPageLink;
import com.worldline.wcs.web.bizparameters.tabpagelink.repository.TabPageLinkRepository;
import com.worldline.wcs.web.bizparameters.tabpagelink.repository.TabPageRepository;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCaseType;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCaseTypeRepository;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCategoryRepository;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.repository.PositionRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TabPageLinkService {

    private final TabPageLinkRepository tabPageLinkRepository;
    private final TabPageRepository tabPageRepository;
    private final TabPageResolveService tabPageResolveService;
    private final TaskCaseTypeRepository taskCaseTypeRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final PositionRepository positionRepository;

    public TabPageLinkService(
            TabPageLinkRepository tabPageLinkRepository,
            TabPageRepository tabPageRepository,
            TabPageResolveService tabPageResolveService,
            TaskCaseTypeRepository taskCaseTypeRepository,
            TaskCategoryRepository taskCategoryRepository,
            PositionRepository positionRepository) {
        this.tabPageLinkRepository = tabPageLinkRepository;
        this.tabPageRepository = tabPageRepository;
        this.tabPageResolveService = tabPageResolveService;
        this.taskCaseTypeRepository = taskCaseTypeRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.positionRepository = positionRepository;
    }

    @Transactional(readOnly = true)
    public TabPageLinkQueryResponse query(Integer page, Integer size, TabPageLinkQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;

        Page<TabPageLink> result = tabPageLinkRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize));
        List<TabPageLinkRow> items = toRows(result.getContent());
        int pages = result.getTotalPages();
        return new TabPageLinkQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                pages,
                pageNo <= 1,
                pages == 0 || pageNo >= pages,
                loadCaseTypes(),
                loadTabPages(),
                loadTaskCategories(),
                loadPositions());
    }

    @Transactional(readOnly = true)
    public TabPageLinkPreAddResponse preAdd() {
        List<TabPageLinkSelectOption> caseTypes = loadCaseTypes();
        List<TabPageDto> tabPages = loadTabPages();
        List<TabPageLinkSelectOption> taskCategories = loadTaskCategories();
        List<TabPageLinkSelectOption> positions = loadPositions();
        return new TabPageLinkPreAddResponse(caseTypes, tabPages, taskCategories, positions);
    }

    private List<TabPageLinkSelectOption> loadCaseTypes() {
        return taskCaseTypeRepository.findAll(Sort.by("caseTypeId")).stream()
                .map(item -> new TabPageLinkSelectOption(
                        blankToNull(item.getCaseTypeId()),
                        blankToNull(item.getCaseTypeNameCn()),
                        blankToNull(item.getCaseTypeNameEn())))
                .toList();
    }

    private List<TabPageDto> loadTabPages() {
        return tabPageRepository.findAll(Sort.by("tabPageCode")).stream()
                .map(tabPage -> new TabPageDto(
                        blankToNull(tabPage.getTabPageCode()),
                        blankToNull(tabPage.getTabPageName()),
                        blankToNull(tabPage.getTabPageNameEn()),
                        blankToNull(tabPage.getTabPageScript()),
                        blankToNull(tabPage.getTabPageUrl()),
                        null))
                .toList();
    }

    private List<TabPageLinkSelectOption> loadTaskCategories() {
        return taskCategoryRepository.findAll(Sort.by("taskCategoryId")).stream()
                .map(item -> new TabPageLinkSelectOption(
                        blankToNull(item.getTaskCategoryId()),
                        blankToNull(item.getTaskCategoryNameCn()),
                        blankToNull(item.getTaskCategoryNameEn())))
                .toList();
    }

    private List<TabPageLinkSelectOption> loadPositions() {
        return positionRepository.findAll(Sort.by("positionId")).stream()
                .map(item -> new TabPageLinkSelectOption(
                        blankToNull(item.getPositionId()),
                        blankToNull(item.getPositionName()),
                        blankToNull(item.getPositionNameEn())))
                .toList();
    }

    @Transactional
    public void create(TabPageLinkAddRequest req) {
        String type = normalizeType(req == null ? null : req.getType());
        String tabPageCode = requireText(req == null ? null : req.getTabPageCode(), "tabPageCode is required");
        String position = blankToNull(req.getPosition());
        String isSme = normalizeIsSme(req.getIsSme());
        String caseTypeId = TabPageResolveService.TASK_TYPE.equals(type) ? blankToNull(req.getCaseTypeId()) : null;
        String taskCategoryId = TabPageResolveService.TASK_TYPE.equals(type) ? blankToNull(req.getTaskCategoryId()) : null;
        Integer pageOrder = req.getPageOrder();

        String checkResult = checkAdd(type, caseTypeId, taskCategoryId, tabPageCode, position, isSme).ajaxString();
        if (StringUtils.hasText(checkResult)) {
            throw new WcsException("TAB_PAGE_LINK_EXISTS", "Tab page link conflicts with existing configuration: " + checkResult);
        }

        TabPageLink link = new TabPageLink();
        link.setId(UUID.randomUUID().toString().replace("-", ""));
        link.setCaseTypeId(caseTypeId);
        link.setTabPageCode(tabPageCode);
        link.setPositionId(position);
        link.setType(type);
        link.setTaskCategoryId(taskCategoryId);
        link.setIsSme(isSme);
        link.setPageOrder(pageOrder);
        tabPageLinkRepository.save(link);
        tabPageResolveService.reload();
    }

    @Transactional
    public void update(TabPageLinkUpdateRequest req) {
        String id = requireText(req == null ? null : req.getId(), "id is required");
        String type = normalizeType(req.getType());
        String tabPageCode = requireText(req.getTabPageCode(), "tabPageCode is required");
        String position = blankToNull(req.getPosition());
        String isSme = normalizeIsSme(req.getIsSme());
        String caseTypeId = TabPageResolveService.TASK_TYPE.equals(type) ? blankToNull(req.getCaseTypeId()) : null;
        String taskCategoryId = TabPageResolveService.TASK_TYPE.equals(type) ? blankToNull(req.getTaskCategoryId()) : null;
        Integer pageOrder = req.getPageOrder();

        String checkResult = checkAdd(id, type, caseTypeId, taskCategoryId, tabPageCode, position, isSme).ajaxString();
        if (StringUtils.hasText(checkResult)) {
            throw new WcsException("TAB_PAGE_LINK_EXISTS", "Tab page link conflicts with existing configuration: " + checkResult);
        }

        TabPageLink link = tabPageLinkRepository.findById(id)
                .orElseThrow(() -> new WcsException("TAB_PAGE_LINK_NOT_FOUND", "Tab page link not found: " + id));
        link.setCaseTypeId(caseTypeId);
        link.setTabPageCode(tabPageCode);
        link.setPositionId(position);
        link.setType(type);
        link.setTaskCategoryId(taskCategoryId);
        link.setIsSme(isSme);
        link.setPageOrder(pageOrder);
        tabPageLinkRepository.save(link);
        tabPageResolveService.reload();
    }

    @Transactional
    public void delete(String id) {
        String normalized = requireText(id, "id is required");
        TabPageLink link = tabPageLinkRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("TAB_PAGE_LINK_NOT_FOUND", "Tab page link not found: " + normalized));
        tabPageLinkRepository.delete(link);
        tabPageResolveService.reload();
    }

    @Transactional(readOnly = true)
    public TabPageLinkCheckAddResponse checkAdd(String type, String caseTypeId, String taskCategoryId, String tabPageCode, String position, String isSme) {
        return checkAdd(null, type, caseTypeId, taskCategoryId, tabPageCode, position, isSme);
    }

    private TabPageLinkCheckAddResponse checkAdd(String excludedId, String type, String caseTypeId, String taskCategoryId, String tabPageCode, String position, String isSme) {
        String normalizedType = normalizeType(type);
        String normalizedTabPageCode = requireText(tabPageCode, "tabPageCode is required");
        String normalizedCaseTypeId = blankToNull(caseTypeId);
        String normalizedTaskCategoryId = blankToNull(taskCategoryId);
        String normalizedPosition = blankToNull(position);
        String normalizedIsSme = normalizeIsSme(isSme);
        List<TabPageLink> links = tabPageLinkRepository.findAll().stream()
                .filter(link -> !Objects.equals(blankToNull(link.getId()), blankToNull(excludedId)))
                .toList();

        if (TabPageResolveService.CASE_TYPE.equals(normalizedType)) {
            if (StringUtils.hasText(normalizedPosition)) {
                if (exists(links, normalizedType, null, null, normalizedTabPageCode, null, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("A");
                }
                if (exists(links, normalizedType, null, null, normalizedTabPageCode, normalizedPosition, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("B");
                }
            } else if (exists(links, normalizedType, null, null, normalizedTabPageCode, null, normalizedIsSme)) {
                return new TabPageLinkCheckAddResponse("B");
            }
        }

        if (TabPageResolveService.TASK_TYPE.equals(normalizedType)) {
            if (StringUtils.hasText(normalizedPosition)) {
                if (exists(links, normalizedType, normalizedCaseTypeId, normalizedTaskCategoryId, normalizedTabPageCode, null, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("A");
                }
                if (exists(links, normalizedType, normalizedCaseTypeId, normalizedTaskCategoryId, normalizedTabPageCode, normalizedPosition, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("B");
                }
            } else if (StringUtils.hasText(normalizedTaskCategoryId)) {
                if (exists(links, normalizedType, normalizedCaseTypeId, null, normalizedTabPageCode, null, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("A");
                }
                if (exists(links, normalizedType, normalizedCaseTypeId, normalizedTaskCategoryId, normalizedTabPageCode, null, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("B");
                }
            } else if (StringUtils.hasText(normalizedCaseTypeId)) {
                if (exists(links, normalizedType, null, null, normalizedTabPageCode, null, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("A");
                }
                if (exists(links, normalizedType, normalizedCaseTypeId, null, normalizedTabPageCode, null, normalizedIsSme)) {
                    return new TabPageLinkCheckAddResponse("B");
                }
            } else if (exists(links, normalizedType, null, null, normalizedTabPageCode, null, normalizedIsSme)) {
                return new TabPageLinkCheckAddResponse("B");
            }
        }

        return new TabPageLinkCheckAddResponse(null);
    }

    private Specification<TabPageLink> buildSpec(TabPageLinkQueryFilter filter) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(
                        cb.asc(root.get("type")),
                        cb.asc(root.get("pageOrder")),
                        cb.asc(root.get("id")));
            }
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            if (StringUtils.hasText(filter.type())) {
                predicate = cb.and(predicate, cb.equal(root.get("type"), normalizeType(filter.type())));
            }
            if (StringUtils.hasText(filter.caseTypeId())) {
                predicate = cb.and(predicate, cb.equal(root.get("caseTypeId"), filter.caseTypeId().trim()));
            }
            if (StringUtils.hasText(filter.taskCategoryId())) {
                predicate = cb.and(predicate, cb.equal(root.get("taskCategoryId"), filter.taskCategoryId().trim()));
            }
            if (StringUtils.hasText(filter.tabPageCode())) {
                predicate = cb.and(predicate, cb.equal(root.get("tabPageCode"), filter.tabPageCode().trim()));
            }
            if (StringUtils.hasText(filter.isSme())) {
                predicate = cb.and(predicate, cb.equal(root.get("isSme"), normalizeIsSme(filter.isSme())));
            }
            if (StringUtils.hasText(filter.position())) {
                predicate = addPositionPredicate(predicate, cb, query, root, filter.position());
            }
            return predicate;
        };
    }

    private Predicate addPositionPredicate(
            Predicate predicate,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.CriteriaQuery<?> query,
            Root<TabPageLink> root,
            String position) {
        String likeValue = "%" + position.trim().toUpperCase(Locale.ROOT) + "%";

        Subquery<String> directPositions = matchingPositions(query, cb, likeValue);

        Subquery<String> taskCategories = query.subquery(String.class);
        Root<TaskCategoryPosition> taskCategoryPosition = taskCategories.from(TaskCategoryPosition.class);
        taskCategories.select(taskCategoryPosition.get("taskCategoryId"))
                .where(taskCategoryPosition.get("positionId").in(matchingPositions(query, cb, likeValue)));

        Subquery<String> taskCategoriesForCaseTypes = query.subquery(String.class);
        Root<TaskCategoryPosition> caseTypePosition = taskCategoriesForCaseTypes.from(TaskCategoryPosition.class);
        taskCategoriesForCaseTypes.select(caseTypePosition.get("taskCategoryId"))
                .where(caseTypePosition.get("positionId").in(matchingPositions(query, cb, likeValue)));

        Subquery<String> caseTypes = query.subquery(String.class);
        Root<TaskCategory> taskCategory = caseTypes.from(TaskCategory.class);
        caseTypes.select(taskCategory.get("caseTypeId"))
                .where(taskCategory.get("taskCategoryId").in(taskCategoriesForCaseTypes));

        Predicate directPosition = root.get("positionId").in(directPositions);
        Predicate taskCategoryInherited = cb.and(
                cb.isNull(root.get("positionId")),
                root.get("taskCategoryId").in(taskCategories));
        Predicate caseTypeInherited = cb.and(
                cb.isNull(root.get("positionId")),
                cb.isNull(root.get("taskCategoryId")),
                root.get("caseTypeId").in(caseTypes));
        Predicate globalConfig = cb.and(
                cb.isNull(root.get("positionId")),
                cb.isNull(root.get("taskCategoryId")),
                cb.isNull(root.get("caseTypeId")));

        return cb.and(predicate, cb.or(directPosition, taskCategoryInherited, caseTypeInherited, globalConfig));
    }

    private Subquery<String> matchingPositions(
            jakarta.persistence.criteria.CriteriaQuery<?> query,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            String likeValue) {
        Subquery<String> positions = query.subquery(String.class);
        Root<Position> position = positions.from(Position.class);
        positions.select(position.get("positionId"))
                .where(cb.or(
                        cb.like(cb.upper(position.get("positionId")), likeValue),
                        cb.like(cb.upper(position.get("positionName")), likeValue),
                        cb.like(cb.upper(position.get("positionNameEn")), likeValue)));
        return positions;
    }

    private List<TabPageLinkRow> toRows(List<TabPageLink> links) {
        Map<String, TaskCaseType> caseTypes = mapById(
                taskCaseTypeRepository.findAllById(ids(links, TabPageLink::getCaseTypeId)),
                TaskCaseType::getCaseTypeId);
        Map<String, TaskCategory> taskCategories = mapById(
                taskCategoryRepository.findAllById(ids(links, TabPageLink::getTaskCategoryId)),
                TaskCategory::getTaskCategoryId);
        Map<String, TabPage> tabPages = mapById(
                tabPageRepository.findAllById(ids(links, TabPageLink::getTabPageCode)),
                TabPage::getTabPageCode);
        Map<String, Position> positions = mapById(
                positionRepository.findAllById(ids(links, TabPageLink::getPositionId)),
                Position::getPositionId);
        return links.stream()
                .map(link -> toRow(link, caseTypes, taskCategories, tabPages, positions))
                .toList();
    }

    private TabPageLinkRow toRow(
            TabPageLink link,
            Map<String, TaskCaseType> caseTypes,
            Map<String, TaskCategory> taskCategories,
            Map<String, TabPage> tabPages,
            Map<String, Position> positions) {
        TaskCaseType caseType = caseTypes.get(blankToNull(link.getCaseTypeId()));
        TaskCategory taskCategory = taskCategories.get(blankToNull(link.getTaskCategoryId()));
        TabPage tabPage = tabPages.get(blankToNull(link.getTabPageCode()));
        Position position = positions.get(blankToNull(link.getPositionId()));
        String isSme = normalizeIsSme(link.getIsSme());
        return new TabPageLinkRow(
                blankToNull(link.getId()),
                blankToNull(link.getType()),
                TabPageResolveService.CASE_TYPE.equals(link.getType()) ? "案件类型" : "任务类型",
                TabPageResolveService.CASE_TYPE.equals(link.getType()) ? "Case Type" : "Task Type",
                blankToNull(link.getCaseTypeId()),
                caseType == null ? null : blankToNull(caseType.getCaseTypeNameCn()),
                caseType == null ? null : blankToNull(caseType.getCaseTypeNameEn()),
                blankToNull(link.getTaskCategoryId()),
                taskCategory == null ? null : blankToNull(taskCategory.getTaskCategoryNameCn()),
                taskCategory == null ? null : blankToNull(taskCategory.getTaskCategoryNameEn()),
                blankToNull(link.getTabPageCode()),
                tabPage == null ? null : blankToNull(tabPage.getTabPageName()),
                tabPage == null ? null : blankToNull(tabPage.getTabPageNameEn()),
                blankToNull(link.getPositionId()),
                position == null ? null : blankToNull(position.getPositionName()),
                position == null ? null : blankToNull(position.getPositionNameEn()),
                isSme,
                "1".equals(isSme) ? "SME" : "零售",
                "1".equals(isSme) ? "SME" : "Retail",
                link.getPageOrder());
    }

    private boolean exists(
            List<TabPageLink> links,
            String type,
            String caseTypeId,
            String taskCategoryId,
            String tabPageCode,
            String positionId,
            String isSme) {
        return links.stream().anyMatch(link ->
                Objects.equals(blankToNull(link.getType()), type)
                        && Objects.equals(blankToNull(link.getCaseTypeId()), caseTypeId)
                        && Objects.equals(blankToNull(link.getTaskCategoryId()), taskCategoryId)
                        && Objects.equals(blankToNull(link.getTabPageCode()), tabPageCode)
                        && Objects.equals(blankToNull(link.getPositionId()), positionId)
                        && Objects.equals(normalizeIsSme(link.getIsSme()), isSme));
    }

    private List<String> ids(List<TabPageLink> links, Function<TabPageLink, String> mapper) {
        return links.stream()
                .map(mapper)
                .map(this::blankToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private <T> Map<String, T> mapById(Collection<T> items, Function<T, String> mapper) {
        return items.stream()
                .collect(Collectors.toMap(item -> blankToNull(mapper.apply(item)), Function.identity(), (left, right) -> left));
    }

    private String normalizeType(String type) {
        String normalized = requireText(type, "type is required").toUpperCase(Locale.ROOT);
        if (!TabPageResolveService.CASE_TYPE.equals(normalized) && !TabPageResolveService.TASK_TYPE.equals(normalized)) {
            throw new WcsException("TAB_PAGE_LINK_INVALID_TYPE", "Invalid type: " + type);
        }
        return normalized;
    }

    private String normalizeIsSme(String isSme) {
        if (!StringUtils.hasText(isSme)) {
            return "0";
        }
        String normalized = isSme.trim().toUpperCase(Locale.ROOT);
        if (!"0".equals(normalized) && !"1".equals(normalized)) {
            throw new WcsException("TAB_PAGE_LINK_INVALID_IS_SME", "Invalid isSme: " + isSme);
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("TAB_PAGE_LINK_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static boolean isCountQuery(jakarta.persistence.criteria.CriteriaQuery<?> query) {
        return Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType());
    }
}
