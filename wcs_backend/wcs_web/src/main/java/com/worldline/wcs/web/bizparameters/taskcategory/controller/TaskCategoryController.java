package com.worldline.wcs.web.bizparameters.taskcategory.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryDetailResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryPreAddResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryPreUpdateResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryQueryFilter;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryQueryResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategorySaveRequest;
import com.worldline.wcs.web.bizparameters.taskcategory.service.TaskCategoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 浠诲姟绫诲瀷閰嶇疆鎺ュ彛锛屾彁渚涘垪琛ㄦ煡璇€佽鎯呫€佹柊澧炪€佺紪杈戝拰鍒犻櫎鑳藉姏銆? */
@RestController
@RequestMapping("/wcs/task/taskcategory")
public class TaskCategoryController {

    private final TaskCategoryService taskCategoryService;

    public TaskCategoryController(TaskCategoryService taskCategoryService) {
        this.taskCategoryService = taskCategoryService;
    }

    /**
     * 鍒嗛〉鏌ヨ浠诲姟绫诲瀷鍒楄〃銆?     */
    @GetMapping("/query")
    public ApiResponse<TaskCategoryQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "caseTypeId", required = false) String caseTypeId,
            @RequestParam(value = "taskCategoryNameCn", required = false) String taskCategoryNameCn,
            @RequestParam(value = "taskCategoryNameEn", required = false) String taskCategoryNameEn,
            @RequestParam(value = "hangupFlag", required = false) String hangupFlag,
            @RequestParam(value = "isSysCategory", required = false) String isSysCategory,
            @RequestParam(value = "sys_query_field", required = false) String queryField,
            @RequestParam(value = "sys_query_value", required = false) String queryValue) {
        TaskCategoryQueryFilter filter = new TaskCategoryQueryFilter(
                taskCategoryId,
                caseTypeId,
                taskCategoryNameCn,
                taskCategoryNameEn,
                hangupFlag,
                isSysCategory,
                queryField,
                queryValue);
        return ApiResponse.ok(taskCategoryService.query(page, size, filter));
    }

    /**
     * 鑾峰彇鏂板椤甸潰鎵€闇€涓嬫媺鏁版嵁銆?     */
    @GetMapping("/preadd")
    public ApiResponse<TaskCategoryPreAddResponse> preAdd() {
        return ApiResponse.ok(taskCategoryService.preAdd());
    }

    /**
     * 鏂板浠诲姟绫诲瀷銆?     */
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody TaskCategorySaveRequest req) {
        taskCategoryService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 鑾峰彇缂栬緫椤甸潰鎵€闇€涓嬫媺鏁版嵁鍜屽綋鍓嶄换鍔＄被鍨嬩俊鎭€?     */
    @GetMapping("/preupdate")
    public ApiResponse<TaskCategoryPreUpdateResponse> preUpdate(@RequestParam("taskCategoryId") String taskCategoryId) {
        return ApiResponse.ok(taskCategoryService.preUpdate(taskCategoryId));
    }

    /**
     * 鏇存柊浠诲姟绫诲瀷銆?     */
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody TaskCategorySaveRequest req) {
        taskCategoryService.update(req);
        return ApiResponse.ok();
    }

    /**
     * 鏌ヨ浠诲姟绫诲瀷璇︽儏銆?     */
    @GetMapping("/viewdetail")
    public ApiResponse<TaskCategoryDetailResponse> viewDetail(@RequestParam("taskCategoryId") String taskCategoryId) {
        return ApiResponse.ok(taskCategoryService.detail(taskCategoryId));
    }

    /**
     * 鍒犻櫎浠诲姟绫诲瀷銆?     */
    @DeleteMapping("/remove/{taskCategoryId}")
    public ApiResponse<Void> remove(@PathVariable("taskCategoryId") String taskCategoryId) {
        taskCategoryService.delete(taskCategoryId);
        return ApiResponse.ok();
    }
}
