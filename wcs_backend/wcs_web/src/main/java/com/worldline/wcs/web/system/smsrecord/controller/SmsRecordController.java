package com.worldline.wcs.web.system.smsrecord.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.smsrecord.dto.SmsRecordDto;
import com.worldline.wcs.web.system.smsrecord.dto.SmsRecordFilterDto;
import com.worldline.wcs.web.system.smsrecord.service.SmsRecordService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 短信日志记录 API。
 * 对应旧菜单 objectName=SMSRecord、objectEvent=Query，仅提供只读分页查询。
 */
@RestController
@RequestMapping("/sms-record")
public class SmsRecordController {

    private final SmsRecordService smsRecordService;

    public SmsRecordController(SmsRecordService smsRecordService) {
        this.smsRecordService = smsRecordService;
    }

    /**
     * 分页查询短信发送日志。
     *
     * @param req 分页与过滤条件
     * @return 列表分页数据
     */
    @PostMapping("/query")
    public ApiResponse<PageInfo<SmsRecordDto>> query(@RequestBody SearchCommonVO<SmsRecordFilterDto> req) {
        return ApiResponse.ok(smsRecordService.query(req));
    }
}
