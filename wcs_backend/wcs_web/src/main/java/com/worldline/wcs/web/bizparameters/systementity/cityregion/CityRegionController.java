package com.worldline.wcs.web.bizparameters.systementity.cityregion;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/systementity/cityregion")
public class CityRegionController {

    private final CityRegionService cityRegionService;

    public CityRegionController(CityRegionService cityRegionService) {
        this.cityRegionService = cityRegionService;
    }

    @GetMapping("/query")
    public ApiResponse<CityRegionQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(cityRegionService.query(page, size));
    }

    @GetMapping("/preadd")
    public ApiResponse<Void> preAdd() {
        return ApiResponse.ok();
    }

    @GetMapping("/detail")
    public ApiResponse<CityRegionDto> detail(@RequestParam("regionCode") String regionCode) {
        return ApiResponse.ok(cityRegionService.detail(regionCode));
    }

    @GetMapping("/preupdate")
    public ApiResponse<CityRegionPreUpdateResponse> preUpdate(@RequestParam("regionCode") String regionCode) {
        return ApiResponse.ok(cityRegionService.preUpdate(regionCode));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody CityRegionSaveRequest request) {
        cityRegionService.create(request);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody CityRegionSaveRequest request) {
        cityRegionService.update(request);
        return ApiResponse.ok();
    }

    @PostMapping("/remove")
    public ApiResponse<Void> remove(@RequestBody CityRegionRemoveRequest request) {
        cityRegionService.remove(request);
        return ApiResponse.ok();
    }
}
