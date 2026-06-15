package com.worldline.wcs.web.bizparameters.portfoliofreq;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/portfolio/freq")
public class PortfolioFreqController {

    private final PortfolioFreqService portfolioFreqService;

    public PortfolioFreqController(PortfolioFreqService portfolioFreqService) {
        this.portfolioFreqService = portfolioFreqService;
    }

    @GetMapping("/query")
    public ApiResponse<PortfolioFreqQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(portfolioFreqService.query(page, size));
    }

    @GetMapping("/detail")
    public ApiResponse<PortfolioFreqDto> detail(@RequestParam("caseTypeId") String caseTypeId) {
        return ApiResponse.ok(portfolioFreqService.detail(caseTypeId));
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody PortfolioFreqUpdateRequest request) {
        portfolioFreqService.update(request);
        return ApiResponse.ok();
    }
}
