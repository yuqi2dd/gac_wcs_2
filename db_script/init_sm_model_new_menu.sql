BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GAC_WCS.SM_MODEL_NEW PURGE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN
            RAISE;
        END IF;
END;

CREATE TABLE GAC_WCS.SM_MODEL_NEW (
    MODEL_ID CHAR(10),
    MODEL_TYPE_ID CHAR(8),
    MODEL_NAME VARCHAR2(40),
    MODEL_URL VARCHAR2(120),
    MODEL_NAME_ENG VARCHAR2(40),
    MODEL_KEY VARCHAR2(60),
    ICON VARCHAR2(64),
    CONSTRAINT PK_SM_MODEL_NEW PRIMARY KEY (MODEL_ID),
    CONSTRAINT CK_SM_MODEL_NEW_01 CHECK ("MODEL_ID" IS NOT NULL),
    CONSTRAINT CK_SM_MODEL_NEW_02 CHECK ("MODEL_TYPE_ID" IS NOT NULL),
    CONSTRAINT CK_SM_MODEL_NEW_03 CHECK ("MODEL_NAME" IS NOT NULL),
    CONSTRAINT CK_SM_MODEL_NEW_04 CHECK ("MODEL_URL" IS NOT NULL),
    CONSTRAINT FK_SM_MODEL_NEW_01 FOREIGN KEY (MODEL_TYPE_ID) REFERENCES GAC_WCS.CT_MODEL_TYPE(MODEL_TYPE_ID)
);

CREATE INDEX IX_SMMN_MTI_ID ON GAC_WCS.SM_MODEL_NEW (MODEL_TYPE_ID);

INSERT INTO SM_MODEL_NEW
(MODEL_ID, MODEL_TYPE_ID, MODEL_NAME, MODEL_URL, MODEL_NAME_ENG, MODEL_KEY, ICON)
SELECT
    m.MODEL_ID,
    m.MODEL_TYPE_ID,
    m.MODEL_NAME,
    migrated.MODEL_URL,
    m.MODEL_NAME_ENG,
    m.MODEL_KEY,
    migrated.ICON
FROM SM_MODEL m
JOIN (
    SELECT '2000000505' MODEL_ID, '用户登录日志' MODEL_NAME, '/default/system/logon-his' MODEL_URL, 'history' ICON FROM DUAL UNION ALL
    SELECT '4000000100' MODEL_ID, '催收任务分布' MODEL_NAME, '/default/collection-monitor/task-dispatching' MODEL_URL, 'pie-chart' ICON FROM DUAL UNION ALL
    SELECT '4000000200' MODEL_ID, '催收任务统计' MODEL_NAME, '/default/collection-monitor/task-statistics' MODEL_URL, 'bar-chart' ICON FROM DUAL UNION ALL
    SELECT '4000000201' MODEL_ID, '实时催收趋势' MODEL_NAME, '/default/collection-monitor/progress-trend' MODEL_URL, 'line-chart' ICON FROM DUAL UNION ALL
    SELECT '4000000202' MODEL_ID, '实时催款查看' MODEL_NAME, '/default/collection-monitor/user-task-monitor' MODEL_URL, 'eye' ICON FROM DUAL UNION ALL
    SELECT '0100000004' MODEL_ID, '催收任务查询' MODEL_NAME, '/default/collection-query/task-query' MODEL_URL, 'ordered-list' ICON FROM DUAL UNION ALL
    SELECT '0100000005' MODEL_ID, '全量案件查询' MODEL_NAME, '/default/collection-query/case-query' MODEL_URL, 'database' ICON FROM DUAL UNION ALL
    SELECT '0000000820' MODEL_ID, '账户查询' MODEL_NAME, '/default/collection-query/account-query' MODEL_URL, 'account-book' ICON FROM DUAL UNION ALL
    SELECT '0000000201' MODEL_ID, '任务处理' MODEL_NAME, '/default/case-manager/my-collection-tasks' MODEL_URL, 'check-circle' ICON FROM DUAL UNION ALL
    SELECT '0000000212' MODEL_ID, '审批件处理' MODEL_NAME, '/default/case-manager/case-approve' MODEL_URL, 'audit' ICON FROM DUAL UNION ALL
    SELECT '0100000007' MODEL_ID, '批量转队列' MODEL_NAME, '/default/case-manager/task-queue-transfer' MODEL_URL, 'swap' ICON FROM DUAL UNION ALL
    SELECT '0100000008' MODEL_ID, '任务重分配' MODEL_NAME, '/default/case-manager/task-reassign' MODEL_URL, 'share-alt' ICON FROM DUAL UNION ALL
    SELECT '2000004012' MODEL_ID, '代管案件设置' MODEL_NAME, '/default/case-manager/case-entrustment-setting' MODEL_URL, 'setting' ICON FROM DUAL UNION ALL
    SELECT '2000004013' MODEL_ID, '代管案件处理' MODEL_NAME, '/default/case-manager/case-entrustment-handling' MODEL_URL, 'solution' ICON FROM DUAL UNION ALL
    SELECT '0000000102' MODEL_ID, '岗位管理' MODEL_NAME, '/default/system/position' MODEL_URL, 'cluster' ICON FROM DUAL UNION ALL
    SELECT '0000000103' MODEL_ID, '用户管理' MODEL_NAME, '/default/system/user' MODEL_URL, 'user' ICON FROM DUAL UNION ALL
    SELECT '0000000104' MODEL_ID, '岗位用户分配' MODEL_NAME, '/default/system/position-user' MODEL_URL, 'user-add' ICON FROM DUAL UNION ALL
    SELECT '0000000115' MODEL_ID, '实地工作区域管理' MODEL_NAME, '/default/system/field-city' MODEL_URL, 'environment' ICON FROM DUAL UNION ALL
    SELECT '0000000117' MODEL_ID, '征信员工作区域管理' MODEL_NAME, '/default/system/controller-city' MODEL_URL, 'environment' ICON FROM DUAL UNION ALL
    SELECT '0000000108' MODEL_ID, '角色管理' MODEL_NAME, '/default/system/role-manager' MODEL_URL, 'idcard' ICON FROM DUAL UNION ALL
    SELECT '0000000121' MODEL_ID, '岗位角色分配' MODEL_NAME, '/default/system/position-role' MODEL_URL, 'deployment-unit' ICON FROM DUAL UNION ALL
    SELECT '0000000205' MODEL_ID, '队列岗位权重' MODEL_NAME, '/default/system/category-position' MODEL_URL, 'rise' ICON FROM DUAL UNION ALL
    SELECT '0000000701' MODEL_ID, '规则查询' MODEL_NAME, '/default/rule-manager/rule-query' MODEL_URL, 'file-search' ICON FROM DUAL UNION ALL
    SELECT '0000000702' MODEL_ID, '规则维护' MODEL_NAME, '/default/rule-manager/rule-edit' MODEL_URL, 'tool' ICON FROM DUAL UNION ALL
    SELECT '0000000703' MODEL_ID, '规则审批与发布' MODEL_NAME, '/default/rule-manager/rule-approve' MODEL_URL, 'check-circle' ICON FROM DUAL UNION ALL
    SELECT '0000000705' MODEL_ID, '短信规则' MODEL_NAME, '/default/rule-manager/sms-rule' MODEL_URL, 'message' ICON FROM DUAL UNION ALL
    SELECT '0000000706' MODEL_ID, '信函规则' MODEL_NAME, '/default/rule-manager/letter-rule' MODEL_URL, 'mail' ICON FROM DUAL UNION ALL
    SELECT '0000000707' MODEL_ID, '推送规则' MODEL_NAME, '/default/rule-manager/push-rule' MODEL_URL, 'notification' ICON FROM DUAL UNION ALL
    SELECT '0000000105' MODEL_ID, '模块类型' MODEL_NAME, '/default/system-admin/model-type' MODEL_URL, 'appstore' ICON FROM DUAL UNION ALL
    SELECT '0000000106' MODEL_ID, '模块管理' MODEL_NAME, '/default/system-admin/model' MODEL_URL, 'build' ICON FROM DUAL UNION ALL
    SELECT '0000000109' MODEL_ID, '系统参数' MODEL_NAME, '/default/system-admin/system-param' MODEL_URL, 'control' ICON FROM DUAL UNION ALL
    SELECT '2000000502' MODEL_ID, '审批流程定义' MODEL_NAME, '/default/system-admin/process-definition' MODEL_URL, 'node-index' ICON FROM DUAL UNION ALL
    SELECT '2000000503' MODEL_ID, '终端用户管理' MODEL_NAME, '/default/system-admin/terminal-user' MODEL_URL, 'desktop' ICON FROM DUAL UNION ALL
    SELECT '2000000504' MODEL_ID, '敏感操作管理' MODEL_NAME, '/default/system-admin/sensitive-operation' MODEL_URL, 'alert' ICON FROM DUAL UNION ALL
    SELECT '4000000208' MODEL_ID, '参数维护日志' MODEL_NAME, '/default/system-admin/maintain-history' MODEL_URL, 'file-search' ICON FROM DUAL UNION ALL
    SELECT '0000000111' MODEL_ID, '代码表管理' MODEL_NAME, '/default/biz-parameters/system-entity-manage' MODEL_URL, 'code' ICON FROM DUAL UNION ALL
    SELECT '0100000002' MODEL_ID, '城市区域映射管理' MODEL_NAME, '/default/biz-parameters/city-region' MODEL_URL, 'aim' ICON FROM DUAL UNION ALL
    SELECT '0000000118' MODEL_ID, '催收代码管理' MODEL_NAME, '/default/biz-parameters/collection-code' MODEL_URL, 'thunderbolt' ICON FROM DUAL UNION ALL
    SELECT '0000000301' MODEL_ID, '外呼号码配置' MODEL_NAME, '/default/biz-parameters/outbound-phone' MODEL_URL, 'phone' ICON FROM DUAL UNION ALL
    SELECT '0000000302' MODEL_ID, '会计事件配置' MODEL_NAME, '/default/biz-parameters/account-event-code' MODEL_URL, 'calculator' ICON FROM DUAL UNION ALL
    SELECT '2000030002' MODEL_ID, 'Portfolio频率设置' MODEL_NAME, '/default/biz-parameters/portfolio-rate' MODEL_URL, 'clock-circle' ICON FROM DUAL UNION ALL
    SELECT '5000000100' MODEL_ID, '专员区域管理' MODEL_NAME, '/default/biz-parameters/cs-user-area' MODEL_URL, 'environment' ICON FROM DUAL UNION ALL
    SELECT '2012010617' MODEL_ID, '外包公司费率管理' MODEL_NAME, '/default/biz-parameters/agent-rate' MODEL_URL, 'percentage' ICON FROM DUAL UNION ALL
    SELECT '1220000003' MODEL_ID, '费用减免审批配置' MODEL_NAME, '/default/biz-parameters/waive-off-approval' MODEL_URL, 'interaction' ICON FROM DUAL UNION ALL
    SELECT '2000000517' MODEL_ID, '功能按钮配置' MODEL_NAME, '/default/biz-parameters/operation-link' MODEL_URL, 'api' ICON FROM DUAL UNION ALL
    SELECT '2000000518' MODEL_ID, '案件Tab页配置' MODEL_NAME, '/default/biz-parameters/tab-page-link' MODEL_URL, 'appstore' ICON FROM DUAL UNION ALL
    SELECT '2000050001' MODEL_ID, '案件类型配置' MODEL_NAME, '/default/biz-parameters/case-type' MODEL_URL, 'profile' ICON FROM DUAL UNION ALL
    SELECT '2000050002' MODEL_ID, '任务类型配置' MODEL_NAME, '/default/biz-parameters/collection-que-define' MODEL_URL, 'unordered-list' ICON FROM DUAL UNION ALL
    SELECT '6000000100' MODEL_ID, '邮箱管理' MODEL_NAME, '/default/biz-parameters/email-setting' MODEL_URL, 'mail' ICON FROM DUAL UNION ALL
    SELECT '0000000126' MODEL_ID, '枚举值管理' MODEL_NAME, '/default/biz-parameters/enum-setting' MODEL_URL, 'ordered-list' ICON FROM DUAL UNION ALL
    SELECT '0000000503' MODEL_ID, '报表类型查看' MODEL_NAME, '/default/reports/report-type' MODEL_URL, 'tags' ICON FROM DUAL UNION ALL
    SELECT '0000000504' MODEL_ID, '报表大类查看' MODEL_NAME, '/default/reports/report-category' MODEL_URL, 'folder' ICON FROM DUAL UNION ALL
    SELECT '0000000505' MODEL_ID, '报表权限查看' MODEL_NAME, '/default/reports/report-access-control' MODEL_URL, 'safety-certificate' ICON FROM DUAL UNION ALL
    SELECT '0000000506' MODEL_ID, '报表数据查看' MODEL_NAME, '/default/reports/report-view' MODEL_URL, 'radar-chart' ICON FROM DUAL UNION ALL
    SELECT '0000000507' MODEL_ID, '报表实体定义' MODEL_NAME, '/default/reports/report-define' MODEL_URL, 'form' ICON FROM DUAL UNION ALL
    SELECT '0000000208' MODEL_ID, '模板权限' MODEL_NAME, '/default/template/template-auth' MODEL_URL, 'lock' ICON FROM DUAL UNION ALL
    SELECT '4000000103' MODEL_ID, '文档模板' MODEL_NAME, '/default/template/file-template' MODEL_URL, 'file-word' ICON FROM DUAL UNION ALL
    SELECT '4000000102' MODEL_ID, '文本模板' MODEL_NAME, '/default/template/text-template' MODEL_URL, 'file-text' ICON FROM DUAL UNION ALL
    SELECT '0000001102' MODEL_ID, '消息管理' MODEL_NAME, '/default/message/message-management' MODEL_URL, 'mail' ICON FROM DUAL UNION ALL
    SELECT '0000001104' MODEL_ID, '公告管理' MODEL_NAME, '/default/message/notice-management' MODEL_URL, 'sound' ICON FROM DUAL UNION ALL
    SELECT '0000000601' MODEL_ID, '批处理监控' MODEL_NAME, '/default/batch/batch-monitor' MODEL_URL, 'monitor' ICON FROM DUAL
) migrated ON migrated.MODEL_ID = TRIM(m.MODEL_ID);

COMMIT;
