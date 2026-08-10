package com.worldline.wcs.web.bizparameters.dealer;

import java.util.List;

/**
 * 经销商信息维护接口的请求/响应模型。
 */
public final class DealerDtos {

    private DealerDtos() {
    }

    /** 下拉选项：value 为枚举 id，label 为展示文案。 */
    public record OptionItem(String value, String label) {
    }

    /**
     * 列表、详情与编辑回填共用的经销商字段。
     */
    public record DealerDto(
            String id,
            String dealerName,
            String dealerPhone,
            String dealerAddr,
            String dealerContactName,
            String dealerContactPhone,
            String dealerEmail,
            String dealerFaName,
            String dealerFcName,
            String dealerDmName,
            String dealerFaPhone,
            String dealerFcPhone,
            String dealerDmPhone,
            String isMaintenance,
            String isHelpFind,
            String isHelpGps,
            String isHelpCollection,
            String isHelpReturn,
            String isHelpPhone,
            String isHelpFv,
            String isHelpFile,
            String isHelpCollectionInfo,
            String isModify,
            String createTime) {
    }

    /** 分页查询结果。 */
    public record DealerQueryResponse(
            List<DealerDto> items,
            long total,
            int page,
            int size,
            int pages,
            boolean first,
            boolean last) {
    }

    /**
     * 编辑前数据：记录本身 + 表单所需枚举选项。
     */
    public record DealerPreUpdateResponse(
            DealerDto record,
            List<OptionItem> yesOrNo,
            List<OptionItem> blankOrYesOrNo) {
    }

    /**
     * 更新请求体；主键必填，其余字段按业务校验后写入。
     */
    public record DealerSaveRequest(
            String id,
            String dealerName,
            String dealerPhone,
            String dealerAddr,
            String dealerContactName,
            String dealerContactPhone,
            String dealerEmail,
            String dealerFaName,
            String dealerFcName,
            String dealerDmName,
            String dealerFaPhone,
            String dealerFcPhone,
            String dealerDmPhone,
            String isMaintenance,
            String isHelpFind,
            String isHelpGps,
            String isHelpCollection,
            String isHelpReturn,
            String isHelpPhone,
            String isHelpFv,
            String isHelpFile,
            String isHelpCollectionInfo) {
    }
}
