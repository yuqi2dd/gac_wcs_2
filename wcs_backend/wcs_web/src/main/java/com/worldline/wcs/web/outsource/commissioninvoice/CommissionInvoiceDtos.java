package com.worldline.wcs.web.outsource.commissioninvoice;

import java.util.List;

/**
 * 外包佣金发票管理接口契约。
 */
record CommissionInvoiceDto(
        String seq,
        String companyId,
        String companyName,
        Double settlementAmt,
        String settlementMonth,
        String createDt,
        String createUser,
        String atmtName,
        boolean canDelete) {
}

record CommissionInvoiceOption(String value, String label) {
}

record CommissionInvoiceQueryResponse(
        List<CommissionInvoiceDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record CommissionInvoicePreAddResponse(List<CommissionInvoiceOption> agents) {
}
