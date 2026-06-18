package com.worldline.wcs.web.casemanager.mandatorycoll.dto;

public class MandatoryCollManageQueryRequest {

    private String contractNo;
    private String stageTag;
    private String isOut;
    private String inCase;

    public String getContractNo() { return contractNo; }
    public void setContractNo(String contractNo) { this.contractNo = contractNo; }
    public String getStageTag() { return stageTag; }
    public void setStageTag(String stageTag) { this.stageTag = stageTag; }
    public String getIsOut() { return isOut; }
    public void setIsOut(String isOut) { this.isOut = isOut; }
    public String getInCase() { return inCase; }
    public void setInCase(String inCase) { this.inCase = inCase; }
}
