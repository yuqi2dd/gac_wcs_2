package com.worldline.wcs.web.outsource.commissioninvoice;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 外包佣金发票管理接口。
 * 提供列表查询、新增上传、附件下载与删除能力。
 */
@RestController
@RequestMapping("/outsource/commission-invoice")
public class CommissionInvoiceController {

    private final CommissionInvoiceService commissionInvoiceService;

    public CommissionInvoiceController(CommissionInvoiceService commissionInvoiceService) {
        this.commissionInvoiceService = commissionInvoiceService;
    }

    /**
     * 分页查询佣金发票列表。
     */
    @GetMapping("/query")
    public ApiResponse<CommissionInvoiceQueryResponse> query(
            @RequestParam(value = "companyId", required = false) String companyId,
            @RequestParam(value = "companyName", required = false) String companyName,
            @RequestParam(value = "settlementMonth", required = false) String settlementMonth,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(commissionInvoiceService.query(companyId, companyName, settlementMonth, page, size));
    }

    /**
     * 新增页外包公司下拉数据。
     */
    @GetMapping("/preadd")
    public ApiResponse<CommissionInvoicePreAddResponse> preAdd() {
        return ApiResponse.ok(commissionInvoiceService.preAdd());
    }

    /**
     * 新增佣金发票并上传附件。
     */
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Void> add(
            @RequestParam("companyId") String companyId,
            @RequestParam("settlementAmt") Double settlementAmt,
            @RequestParam("settlementMonth") String settlementMonth,
            @RequestParam("file") MultipartFile file) {
        commissionInvoiceService.add(companyId, settlementAmt, settlementMonth, file);
        return ApiResponse.ok();
    }

    /**
     * 下载发票附件。
     */
    @GetMapping("/{seq}/download")
    public ResponseEntity<Resource> download(@PathVariable("seq") String seq) {
        return commissionInvoiceService.download(seq);
    }

    /**
     * 删除佣金发票及附件（仅创建人）。
     */
    @DeleteMapping("/{seq}")
    public ApiResponse<Void> delete(@PathVariable("seq") String seq) {
        commissionInvoiceService.delete(seq);
        return ApiResponse.ok();
    }
}
