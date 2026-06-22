package com.worldline.wcs.web.tabpage.writeoffrepayment;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/tabs/writeoff-repayment")
public class WriteoffRepaymentTabController {

    private final WriteoffRepaymentTabService writeoffRepaymentTabService;

    public WriteoffRepaymentTabController(WriteoffRepaymentTabService writeoffRepaymentTabService) {
        this.writeoffRepaymentTabService = writeoffRepaymentTabService;
    }

    @GetMapping
    public ApiResponse<WriteoffRepaymentTabDto> detail(@RequestParam("caseId") String caseId) {
        return ApiResponse.ok(writeoffRepaymentTabService.detail(caseId));
    }
}
