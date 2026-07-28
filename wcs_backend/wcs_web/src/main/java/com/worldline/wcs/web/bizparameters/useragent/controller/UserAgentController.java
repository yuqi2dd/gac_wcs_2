package com.worldline.wcs.web.bizparameters.useragent.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentDto;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentPreAddResponse;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentPreUpdateResponse;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentQueryFilter;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentQueryResponse;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentRemoveRequest;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentSaveRequest;
import com.worldline.wcs.web.bizparameters.useragent.service.UserAgentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 催收员坐席映射管理接口。
 */
@RestController
@RequestMapping("/user-agent")
public class UserAgentController {

    private final UserAgentService userAgentService;

    public UserAgentController(UserAgentService userAgentService) {
        this.userAgentService = userAgentService;
    }

    /** 分页查询坐席映射。 */
    @GetMapping("/query")
    public ApiResponse<UserAgentQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "userId", required = false) String userId,
            @RequestParam(value = "agentId", required = false) String agentId,
            @RequestParam(value = "phoneNum", required = false) String phoneNum) {
        return ApiResponse.ok(userAgentService.query(page, size, new UserAgentQueryFilter(userId, agentId, phoneNum)));
    }

    /** 新增前置：返回未映射用户下拉。 */
    @GetMapping("/preadd")
    public ApiResponse<UserAgentPreAddResponse> preAdd() {
        return ApiResponse.ok(userAgentService.preAdd());
    }

    /** 新增映射。 */
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody UserAgentSaveRequest request) {
        userAgentService.add(request);
        return ApiResponse.ok();
    }

    /** 编辑前置：回填当前记录。 */
    @GetMapping("/preupdate")
    public ApiResponse<UserAgentPreUpdateResponse> preUpdate(@RequestParam("seq") Integer seq) {
        return ApiResponse.ok(userAgentService.preUpdate(seq));
    }

    /** 更新坐席工号与话机号码。 */
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody UserAgentSaveRequest request) {
        userAgentService.update(request);
        return ApiResponse.ok();
    }

    /** 查看详情。 */
    @GetMapping("/viewdetail")
    public ApiResponse<UserAgentDto> viewDetail(@RequestParam("seq") Integer seq) {
        return ApiResponse.ok(userAgentService.viewDetail(seq));
    }

    /** 按主键删除。 */
    @PostMapping("/remove")
    public ApiResponse<Void> remove(@RequestBody UserAgentRemoveRequest request) {
        userAgentService.remove(request);
        return ApiResponse.ok();
    }
}
