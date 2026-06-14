package com.worldline.wcs.web.system.maintainhistory.logger;

import com.worldline.wcs.web.system.maintainhistory.entity.MaintainHistory;
import java.util.UUID;

public class MaintainLogger {

    public static final String NEW = "新增";
    public static final String USER = "用户管理";
    public static final String POSITION = "岗位管理";

    private final MaintainLoggerSupport support;
    private final String operator;
    private final String modelType;

    public MaintainLogger(MaintainLoggerSupport support, String operator, String modelType) {
        this.support = support;
        this.operator = operator;
        this.modelType = modelType;
    }

    public void recordNew(String recordId) {
        MaintainHistory history = new MaintainHistory();
        history.setLogId(UUID.randomUUID().toString().replace("-", ""));
        history.setModleType(modelType);
        history.setOperateType(NEW);
        history.setOperator(operator);
        history.setOperateTime(support.now());
        history.setContent("新增记录." + recordId + ".");
        support.save(history);
    }
}
