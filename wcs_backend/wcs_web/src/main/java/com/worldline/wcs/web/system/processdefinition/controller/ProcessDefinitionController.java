package com.worldline.wcs.web.system.processdefinition.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.processdefinition.dto.ProcessDefinitionDto;
import com.worldline.wcs.web.system.processdefinition.dto.UpdateNodePrivilegeRequest;
import com.worldline.wcs.web.system.processdefinition.service.ProcessDefinitionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/process-definition")
@Validated
public class ProcessDefinitionController {

    private final ProcessDefinitionService processDefinitionService;

    public ProcessDefinitionController(ProcessDefinitionService processDefinitionService) {
        this.processDefinitionService = processDefinitionService;
    }

    @GetMapping("/list")
    public ApiResponse<List<ProcessDefinitionDto>> list() {
        return ApiResponse.ok(processDefinitionService.list());
    }

    @PutMapping("/nodes/{nodeDefKey}/privilege")
    public ApiResponse<Void> updateNodePrivilege(
            @PathVariable("nodeDefKey") @NotBlank String nodeDefKey,
            @Valid @RequestBody UpdateNodePrivilegeRequest request) {
        processDefinitionService.updateNodePrivilege(nodeDefKey, request.getNodePrivilege());
        return ApiResponse.ok();
    }
}
