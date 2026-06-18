package com.worldline.wcs.base.jpa.study;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "STUDY_STUDY_INFO")
public class StudyInfo {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "FILE_TITLE", length = 256)
    private String fileTitle;

    @Column(name = "STUDY_TIME")
    private Integer studyTime;

    @Column(name = "IS_STUDY", length = 2)
    private String isStudy;

    @Column(name = "FILE_TYPE", length = 32)
    private String fileType;

    @Column(name = "FILE_PATH", length = 256)
    private String filePath;

    @Column(name = "FILE_SIZE")
    private Integer fileSize;

    @Column(name = "FILE_EXT", length = 32)
    private String fileExt;

    @Column(name = "UPDATE_USER_NAME", length = 64)
    private String updateUserName;

    @Column(name = "UPDATE_USER", length = 64)
    private String updateUser;

    @Column(name = "CREATE_USER_NAME", length = 64)
    private String createUserName;

    @Column(name = "CREATE_USER", length = 64)
    private String createUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DELETE_TIME")
    private Date deleteTime;

    @Column(name = "CREATE_POSITION", length = 32)
    private String createPosition;

    @Column(name = "IS_DELETE", length = 2)
    private String isDelete;

    @Column(name = "FILE_AUTH")
    private Integer fileAuth;

    @Column(name = "IS_FEEDBACK", length = 2)
    private String isFeedback;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFileTitle() {
        return fileTitle;
    }

    public void setFileTitle(String fileTitle) {
        this.fileTitle = fileTitle;
    }

    public Integer getStudyTime() {
        return studyTime;
    }

    public void setStudyTime(Integer studyTime) {
        this.studyTime = studyTime;
    }

    public String getIsStudy() {
        return isStudy;
    }

    public void setIsStudy(String isStudy) {
        this.isStudy = isStudy;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Integer getFileSize() {
        return fileSize;
    }

    public void setFileSize(Integer fileSize) {
        this.fileSize = fileSize;
    }

    public String getFileExt() {
        return fileExt;
    }

    public void setFileExt(String fileExt) {
        this.fileExt = fileExt;
    }

    public String getUpdateUserName() {
        return updateUserName;
    }

    public void setUpdateUserName(String updateUserName) {
        this.updateUserName = updateUserName;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public String getCreateUserName() {
        return createUserName;
    }

    public void setCreateUserName(String createUserName) {
        this.createUserName = createUserName;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Date getDeleteTime() {
        return deleteTime;
    }

    public void setDeleteTime(Date deleteTime) {
        this.deleteTime = deleteTime;
    }

    public String getCreatePosition() {
        return createPosition;
    }

    public void setCreatePosition(String createPosition) {
        this.createPosition = createPosition;
    }

    public String getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(String isDelete) {
        this.isDelete = isDelete;
    }

    public Integer getFileAuth() {
        return fileAuth;
    }

    public void setFileAuth(Integer fileAuth) {
        this.fileAuth = fileAuth;
    }

    public String getIsFeedback() {
        return isFeedback;
    }

    public void setIsFeedback(String isFeedback) {
        this.isFeedback = isFeedback;
    }
}
