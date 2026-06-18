package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.HomeDataDto;
import com.worldline.wcs.web.system.base.service.HomeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 棣栭〉鏁版嵁鎺ュ彛锛屾牴鎹綋鍓嶇敤鎴峰拰宀椾綅杩斿洖宀椾綅鍒楄〃銆佽彍鍗曟爲鍜屼笟鍔℃棩鏈熴€? */
@RestController
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/home")
    public ApiResponse<HomeDataDto> home(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId) {
        return ApiResponse.ok(homeService.getHomeData(userId, positionId));
    }
}
