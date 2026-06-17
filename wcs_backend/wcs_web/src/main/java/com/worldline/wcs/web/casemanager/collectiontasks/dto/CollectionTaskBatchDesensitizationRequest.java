package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

public class CollectionTaskBatchDesensitizationRequest {

    private List<String> contractNos;

    public List<String> getContractNos() { return contractNos; }
    public void setContractNos(List<String> contractNos) { this.contractNos = contractNos; }
}
