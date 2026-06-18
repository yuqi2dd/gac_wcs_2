package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_PROJECT")
public class Project {

    @Id
    @Column(name = "PROJECT_ID", length = 8)
    private String projectId;

    @Column(name = "PROJECT_CODE", nullable = false, length = 16)
    private String projectCode;

    @Column(name = "PROJECT_NAME", nullable = false, length = 60)
    private String projectName;

    @Column(name = "PROJECT_DESC", length = 90)
    private String projectDesc;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectDesc() {
        return projectDesc;
    }

    public void setProjectDesc(String projectDesc) {
        this.projectDesc = projectDesc;
    }
}
