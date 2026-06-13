package com.worldline.wcs.web.system.categoryposition.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionCreateRequest;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionDetailDto;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionItemDto;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionPreAddResponse;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionUpdateRequest;
import com.worldline.wcs.web.system.categoryposition.dto.TaskCategoryOptionDto;
import com.worldline.wcs.web.system.categoryposition.service.CategoryPositionService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/category-position")
public class CategoryPositionController {

    private final CategoryPositionService categoryPositionService;

    public CategoryPositionController(CategoryPositionService categoryPositionService) {
        this.categoryPositionService = categoryPositionService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<TaskCategoryOptionDto>> categories() {
        return ApiResponse.ok(categoryPositionService.queryCategories());
    }

    @GetMapping("/list")
    public ApiResponse<List<CategoryPositionItemDto>> list(@RequestParam("taskCategoryId") String taskCategoryId) {
        return ApiResponse.ok(categoryPositionService.queryByCategory(taskCategoryId));
    }

    @GetMapping("/pre-add")
    public ApiResponse<CategoryPositionPreAddResponse> preAdd(@RequestParam("taskCategoryId") String taskCategoryId) {
        return ApiResponse.ok(categoryPositionService.preAdd(taskCategoryId));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody CategoryPositionCreateRequest req) {
        categoryPositionService.create(req);
        return ApiResponse.ok();
    }

    @GetMapping("/detail/{taskCategoryId}/{positionId}")
    public ApiResponse<CategoryPositionDetailDto> detail(
            @PathVariable("taskCategoryId") String taskCategoryId,
            @PathVariable("positionId") String positionId) {
        return ApiResponse.ok(categoryPositionService.detail(taskCategoryId, positionId));
    }

    @PutMapping("/update/{taskCategoryId}/{positionId}")
    public ApiResponse<Void> update(
            @PathVariable("taskCategoryId") String taskCategoryId,
            @PathVariable("positionId") String positionId,
            @RequestBody CategoryPositionUpdateRequest req) {
        categoryPositionService.update(taskCategoryId, positionId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{taskCategoryId}/{positionId}")
    public ApiResponse<Void> delete(
            @PathVariable("taskCategoryId") String taskCategoryId,
            @PathVariable("positionId") String positionId) {
        categoryPositionService.delete(taskCategoryId, positionId);
        return ApiResponse.ok();
    }
}
