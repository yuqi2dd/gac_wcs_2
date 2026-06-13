package com.worldline.wcs.web.system.categoryposition.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.operationlink.entity.TaskCategoryPosition;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCategoryRepository;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionCandidateDto;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionCreateRequest;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionDetailDto;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionItemDto;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionPreAddResponse;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionUpdateRequest;
import com.worldline.wcs.web.system.categoryposition.dto.TaskCategoryOptionDto;
import com.worldline.wcs.web.system.categoryposition.repository.CategoryPositionRepository;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.repository.PositionRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CategoryPositionService {

    private final CategoryPositionRepository categoryPositionRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final PositionRepository positionRepository;

    public CategoryPositionService(
            CategoryPositionRepository categoryPositionRepository,
            TaskCategoryRepository taskCategoryRepository,
            PositionRepository positionRepository) {
        this.categoryPositionRepository = categoryPositionRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.positionRepository = positionRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskCategoryOptionDto> queryCategories() {
        return taskCategoryRepository.findAll(Sort.by(Sort.Direction.ASC, "taskCategoryId")).stream()
                .map(category -> new TaskCategoryOptionDto(
                        blankToNull(category.getTaskCategoryId()),
                        blankToNull(category.getTaskCategoryNameCn()),
                        blankToNull(category.getTaskCategoryNameEn())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryPositionItemDto> queryByCategory(String taskCategoryId) {
        TaskCategory taskCategory = findTaskCategory(taskCategoryId);
        List<TaskCategoryPosition> mappings = categoryPositionRepository.findByTaskCategoryIdOrderByPositionId(taskCategory.getTaskCategoryId());
        Map<String, Position> positions = positionRepository.findAllById(
                        mappings.stream().map(TaskCategoryPosition::getPositionId).toList())
                .stream()
                .collect(Collectors.toMap(Position::getPositionId, Function.identity(), (left, right) -> left));
        return mappings.stream()
                .map(mapping -> toItemDto(mapping, taskCategory, positions.get(mapping.getPositionId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryPositionPreAddResponse preAdd(String taskCategoryId) {
        TaskCategory taskCategory = findTaskCategory(taskCategoryId);
        List<CategoryPositionCandidateDto> candidates = categoryPositionRepository.findCandidatePositions(taskCategory.getTaskCategoryId()).stream()
                .map(position -> new CategoryPositionCandidateDto(
                        blankToNull(position.getPositionId()),
                        blankToNull(position.getPositionName())))
                .toList();
        return new CategoryPositionPreAddResponse(
                blankToNull(taskCategory.getTaskCategoryId()),
                firstNonBlank(taskCategory.getTaskCategoryNameCn(), taskCategory.getTaskCategoryNameEn(), taskCategory.getTaskCategoryId()),
                candidates);
    }

    @Transactional
    public void create(CategoryPositionCreateRequest req) {
        if (req == null) {
            throw new WcsException("CATEGORY_POSITION_INVALID_REQUEST", "request body is required");
        }
        String taskCategoryId = requireText(req.getTaskCategoryId(), "taskCategoryId is required");
        String positionId = requireText(req.getPositionId(), "positionId is required");
        int power = requirePower(req.getPower());

        findTaskCategory(taskCategoryId);
        findPosition(positionId);
        if (categoryPositionRepository.existsByTaskCategoryIdAndPositionId(taskCategoryId, positionId)) {
            throw new WcsException("CATEGORY_POSITION_EXISTS", "Category position mapping already exists: " + taskCategoryId + "/" + positionId);
        }

        TaskCategoryPosition mapping = new TaskCategoryPosition();
        mapping.setTaskCategoryId(taskCategoryId);
        mapping.setPositionId(positionId);
        mapping.setPower(power);
        categoryPositionRepository.save(mapping);
    }

    @Transactional(readOnly = true)
    public CategoryPositionDetailDto detail(String taskCategoryId, String positionId) {
        TaskCategoryPosition mapping = findMapping(taskCategoryId, positionId);
        TaskCategory taskCategory = findTaskCategory(mapping.getTaskCategoryId());
        Position position = findPosition(mapping.getPositionId());
        return toDetailDto(mapping, taskCategory, position);
    }

    @Transactional
    public void update(String taskCategoryId, String positionId, CategoryPositionUpdateRequest req) {
        if (req == null) {
            throw new WcsException("CATEGORY_POSITION_INVALID_REQUEST", "request body is required");
        }
        TaskCategoryPosition mapping = findMapping(taskCategoryId, positionId);
        mapping.setPower(requirePower(req.getPower()));
        categoryPositionRepository.save(mapping);
    }

    @Transactional
    public void delete(String taskCategoryId, String positionId) {
        TaskCategoryPosition mapping = findMapping(taskCategoryId, positionId);
        categoryPositionRepository.deleteByTaskCategoryIdAndPositionId(mapping.getTaskCategoryId(), mapping.getPositionId());
    }

    private TaskCategoryPosition findMapping(String taskCategoryId, String positionId) {
        String normalizedTaskCategoryId = requireText(taskCategoryId, "taskCategoryId is required");
        String normalizedPositionId = requireText(positionId, "positionId is required");
        return categoryPositionRepository.findByTaskCategoryIdAndPositionId(normalizedTaskCategoryId, normalizedPositionId)
                .orElseThrow(() -> new WcsException(
                        "CATEGORY_POSITION_NOT_FOUND",
                        "Category position mapping not found: " + normalizedTaskCategoryId + "/" + normalizedPositionId));
    }

    private TaskCategory findTaskCategory(String taskCategoryId) {
        String normalized = requireText(taskCategoryId, "taskCategoryId is required");
        return taskCategoryRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "Task category not found: " + normalized));
    }

    private Position findPosition(String positionId) {
        String normalized = requireText(positionId, "positionId is required");
        return positionRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("POSITION_NOT_FOUND", "Position not found: " + normalized));
    }

    private CategoryPositionItemDto toItemDto(TaskCategoryPosition mapping, TaskCategory taskCategory, Position position) {
        return new CategoryPositionItemDto(
                blankToNull(mapping.getTaskCategoryId()),
                firstNonBlank(taskCategory.getTaskCategoryNameCn(), taskCategory.getTaskCategoryNameEn(), taskCategory.getTaskCategoryId()),
                blankToNull(mapping.getPositionId()),
                firstNonBlank(position == null ? null : position.getPositionName(), position == null ? null : position.getPositionNameEn(), mapping.getPositionId()),
                mapping.getPower() == null ? 0 : mapping.getPower());
    }

    private CategoryPositionDetailDto toDetailDto(TaskCategoryPosition mapping, TaskCategory taskCategory, Position position) {
        return new CategoryPositionDetailDto(
                blankToNull(mapping.getTaskCategoryId()),
                firstNonBlank(taskCategory.getTaskCategoryNameCn(), taskCategory.getTaskCategoryNameEn(), taskCategory.getTaskCategoryId()),
                blankToNull(mapping.getPositionId()),
                firstNonBlank(position.getPositionName(), position.getPositionNameEn(), position.getPositionId()),
                mapping.getPower() == null ? 0 : mapping.getPower());
    }

    private int requirePower(Integer power) {
        if (power == null || power < 0 || power > 999) {
            throw new WcsException("CATEGORY_POSITION_INVALID_POWER", "power must be an integer between 0 and 999");
        }
        return power;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CATEGORY_POSITION_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }
}
