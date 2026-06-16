package com.worldline.wcs.web.bizparameters.etconfig;

import java.math.BigDecimal;

record EtChargeRuleDto(
        String id,
        String etConfigType,
        String etConfigTypeLabel,
        Integer priorityId,
        Integer rentalIdStart,
        Integer rentalIdEnd,
        BigDecimal customerRteStart,
        BigDecimal customerRteEnd,
        Integer overdueDdStart,
        Integer overdueDdEnd,
        String requestStatusDsc,
        String financialProductNme,
        BigDecimal etChargePercentage,
        String remark) {
}

record EtChargeRuleCreateRequest(
        String etConfigType,
        Integer priorityId,
        Integer rentalIdStart,
        Integer rentalIdEnd,
        BigDecimal customerRteStart,
        BigDecimal customerRteEnd,
        Integer overdueDdStart,
        Integer overdueDdEnd,
        String requestStatusDsc,
        String financialProductNme,
        BigDecimal etChargePercentage,
        String remark) {
}

record EtChargeRuleUpdateRequest(
        String id,
        String etConfigType,
        Integer priorityId,
        Integer rentalIdStart,
        Integer rentalIdEnd,
        BigDecimal customerRteStart,
        BigDecimal customerRteEnd,
        Integer overdueDdStart,
        Integer overdueDdEnd,
        String requestStatusDsc,
        String financialProductNme,
        BigDecimal etChargePercentage,
        String remark) {
}
