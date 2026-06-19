package com.worldline.wcs.web.casemanager.collectiontasks.tabs.collectionhistory;

public class CollectionHistoryMemoSaveRequest {

    private String caseId;
    private String memoContent;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getMemoContent() {
        return memoContent;
    }

    public void setMemoContent(String memoContent) {
        this.memoContent = memoContent;
    }
}
