package com.worldline.wcs.web.bizparameters.etconfig;

import com.worldline.wcs.base.model.ApiResponse;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/bizparameters/et-charge-rule")
public class EtChargeRuleController {

    private final EtChargeRuleService etChargeRuleService;

    public EtChargeRuleController(EtChargeRuleService etChargeRuleService) {
        this.etChargeRuleService = etChargeRuleService;
    }

    @PostMapping("/query")
    public ApiResponse<List<EtChargeRuleDto>> query() {
        return ApiResponse.ok(etChargeRuleService.query());
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody EtChargeRuleCreateRequest request) {
        etChargeRuleService.create(request);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{id}")
    public ApiResponse<Void> update(@PathVariable("id") String id, @RequestBody EtChargeRuleUpdateRequest request) {
        etChargeRuleService.update(id, request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") String id) {
        etChargeRuleService.delete(id);
        return ApiResponse.ok();
    }
}
