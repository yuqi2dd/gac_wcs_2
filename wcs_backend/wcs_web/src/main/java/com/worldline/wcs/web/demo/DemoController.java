package com.worldline.wcs.web.demo;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.base.security.UserContext;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    @GetMapping("/read")
    public ResponseEntity<ApiResponse<Map<String, Object>>> read() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "module", "wcs_web",
                "userId", UserContext.currentUserIdOrSystem(),
                "time", Instant.now().toString())));
    }

    @PostMapping("/write")
    public ResponseEntity<ApiResponse<Map<String, Object>>> write(@RequestBody DemoWriteRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "accepted", true,
                "businessKey", request.businessKey(),
                "memo", request.memo() == null ? "" : request.memo())));
    }

    public record DemoWriteRequest(String businessKey, String memo) {
    }
}
