package com.worldline.wcs.web.outsource.commissionrate;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 佣金计算基数设定 REST 接口。
 * <p>
 * 路径前缀 {@code /outsource/commission-rate}，覆盖查询、增删改、模板下载与 Excel 导入。
 */
@RestController
@RequestMapping("/outsource/commission-rate")
public class CommissionRateController {

    private final CommissionRateService commissionRateService;

    public CommissionRateController(CommissionRateService commissionRateService) {
        this.commissionRateService = commissionRateService;
    }

    /**
     * 分页查询佣金计算基数列表。
     */
    @GetMapping("/query")
    public ApiResponse<CommissionRateQueryResponse> query(
            @RequestParam(value = "agentId", required = false) String agentId,
            @RequestParam(value = "placType", required = false) String placType,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(commissionRateService.query(agentId, placType, page, size));
    }

    /**
     * 查询单条详情，供编辑回填。
     */
    @GetMapping("/view")
    public ApiResponse<CommissionRateViewResponse> view(@RequestParam("id") String id) {
        return ApiResponse.ok(commissionRateService.view(id));
    }

    /**
     * 返回新增/编辑页下拉数据。
     */
    @GetMapping("/preadd")
    public ApiResponse<CommissionRatePreAddResponse> preAdd() {
        return ApiResponse.ok(commissionRateService.preAdd());
    }

    /**
     * 新增佣金计算基数。
     */
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody CommissionRateSaveRequest request) {
        commissionRateService.add(request);
        return ApiResponse.ok();
    }

    /**
     * 更新佣金计算基数。
     */
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody CommissionRateSaveRequest request) {
        commissionRateService.update(request);
        return ApiResponse.ok();
    }

    /**
     * 删除佣金计算基数。
     */
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody CommissionRateDeleteRequest request) {
        commissionRateService.delete(request);
        return ApiResponse.ok();
    }

    /**
     * 下载当前全量数据 Excel（兼作导入模板）。
     */
    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        return commissionRateService.downloadTemplate();
    }

    /**
     * 上传 Excel 并全量替换佣金计算基数。
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CommissionRateImportResult> importTemp(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(commissionRateService.importTemp(file));
    }
}
