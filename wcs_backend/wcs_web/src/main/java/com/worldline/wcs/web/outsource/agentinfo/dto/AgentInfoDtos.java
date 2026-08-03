package com.worldline.wcs.web.outsource.agentinfo.dto;

import java.util.List;

/**
 * 外包公司信息管理接口的请求/响应 DTO 集合。
 */
public final class AgentInfoDtos {

    private AgentInfoDtos() {
    }

    /** 下拉选项：value 为存储值，label 为展示文案。 */
    public record OptionItem(String value, String label) {
    }

    /**
     * 列表与详情共用的外包公司字段。
     *
     * @param positionName 岗位名称（由枚举解析，仅展示）
     */
    public record AgentInfoDto(
            String agentId,
            String agentName,
            String shortName,
            String isKey,
            String agentType,
            String positionId,
            String positionName,
            String partnerShip,
            String partnerStartDate,
            String partnerEndDate,
            String area,
            String state,
            String city,
            String phone,
            String contactPerson,
            String director,
            String directorPhone,
            String currentPartner,
            String advantageRegional,
            String skilled,
            String isIntroducer,
            String evaluate,
            String remark) {
    }

    /** 分页查询请求。 */
    public record AgentInfoQueryRequest(
            Integer page,
            Integer size,
            String agentId,
            String agentName,
            String partnerEndDateFrom,
            String partnerEndDateTo,
            String agentType,
            String partnerShip,
            String isKey,
            String orderField,
            String orderSort) {
    }

    /** 分页查询响应。 */
    public record AgentInfoQueryResponse(
            List<AgentInfoDto> list,
            long total,
            int page,
            int size) {
    }

    /** 新增/编辑表单下拉与回填数据。 */
    public record AgentInfoOptionsResponse(
            List<OptionItem> agents,
            List<OptionItem> agentTypes,
            List<OptionItem> partnerShips,
            List<OptionItem> yesOrNo,
            List<OptionItem> positions,
            AgentInfoDto record) {
    }

    /** 岗位唯一性检查结果。 */
    public record PositionCheckResponse(boolean available, String agentName) {
    }

    /** 新增/更新请求体。 */
    public record AgentInfoSaveRequest(
            String agentId,
            String agentName,
            String shortName,
            String isKey,
            String agentType,
            String positionId,
            String partnerShip,
            String partnerStartDate,
            String partnerEndDate,
            String area,
            String state,
            String city,
            String phone,
            String contactPerson,
            String director,
            String directorPhone,
            String currentPartner,
            String advantageRegional,
            String skilled,
            String isIntroducer,
            String evaluate,
            String remark) {
    }
}
