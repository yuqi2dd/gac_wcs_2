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
    SELECT '2000000505' MODEL_ID, '用户登录日志' MODEL_NAME, '/system/logon-his' MODEL_URL, 'history' ICON FROM DUAL UNION ALL
    SELECT '0000000107' MODEL_ID, '短信日志记录' MODEL_NAME, '/system/sms-record' MODEL_URL, 'message' ICON FROM DUAL UNION ALL
    SELECT '0000000201' MODEL_ID, '任务处理' MODEL_NAME, '/case-manager/collection-tasks' MODEL_URL, 'check-circle' ICON FROM DUAL UNION ALL
    SELECT '2000004012' MODEL_ID, '案件代管' MODEL_NAME, '/case-manager/case-entrust-setting' MODEL_URL, 'deployment-unit' ICON FROM DUAL UNION ALL
    SELECT '2000004013' MODEL_ID, '代管案件处理' MODEL_NAME, '/case-manager/case-entrust-handling' MODEL_URL, 'profile' ICON FROM DUAL UNION ALL
    SELECT '0000000819' MODEL_ID, '专员外包案件处理' MODEL_NAME, '/case-manager/agent-outsource-cases' MODEL_URL, 'profile' ICON FROM DUAL UNION ALL
    SELECT '2000004020' MODEL_ID, '新增强制入催' MODEL_NAME, '/case-manager/mandatory-coll/create' MODEL_URL, 'plus-circle' ICON FROM DUAL UNION ALL
    SELECT '2000004021' MODEL_ID, '强制入催管理' MODEL_NAME, '/case-manager/mandatory-coll/manage' MODEL_URL, 'setting' ICON FROM DUAL UNION ALL
    SELECT '2000004022' MODEL_ID, '并行操作记录' MODEL_NAME, '/case-manager/parallel-records' MODEL_URL, 'history' ICON FROM DUAL UNION ALL
    SELECT '2000004026' MODEL_ID, '任务跟进人重分配' MODEL_NAME, '/case-manager/task-reassign' MODEL_URL, 'swap' ICON FROM DUAL UNION ALL
    SELECT '2000004057' MODEL_ID, '敏感信息审批' MODEL_NAME, '/case-manager/sensitive-info-approval' MODEL_URL, 'safety-certificate' ICON FROM DUAL UNION ALL
    SELECT '0100000009' MODEL_ID, '任务提醒' MODEL_NAME, '/case-manager/task-reminder' MODEL_URL, 'bell' ICON FROM DUAL UNION ALL
    SELECT '0100000004' MODEL_ID, '催收任务查询' MODEL_NAME, '/collection-query/task-query' MODEL_URL, 'table' ICON FROM DUAL UNION ALL
    SELECT '0000000820' MODEL_ID, '合同查询' MODEL_NAME, '/collection-query/contract-query' MODEL_URL, 'file-search' ICON FROM DUAL UNION ALL
    SELECT '0100000005' MODEL_ID, '催收案件查询' MODEL_NAME, '/collection-query/case-query' MODEL_URL, 'file-search' ICON FROM DUAL UNION ALL
    SELECT '3000000107' MODEL_ID, '外包查询' MODEL_NAME, '/collection-query/agent-case-query' MODEL_URL, 'file-search' ICON FROM DUAL UNION ALL
    SELECT '3000000118' MODEL_ID, '诉讼案件查询' MODEL_NAME, '/collection-query/litigation-query' MODEL_URL, 'file-search' ICON FROM DUAL UNION ALL
    SELECT '0000000102' MODEL_ID, '岗位管理' MODEL_NAME, '/system/position' MODEL_URL, 'cluster' ICON FROM DUAL UNION ALL
    SELECT '0000000103' MODEL_ID, '用户管理' MODEL_NAME, '/system/user' MODEL_URL, 'user' ICON FROM DUAL UNION ALL
    SELECT '0000000104' MODEL_ID, '岗位用户分配' MODEL_NAME, '/system/position-user' MODEL_URL, 'user-add' ICON FROM DUAL UNION ALL
    SELECT '0000000115' MODEL_ID, '实地工作区域管理' MODEL_NAME, '/system/field-city' MODEL_URL, 'environment' ICON FROM DUAL UNION ALL
    SELECT '0000000117' MODEL_ID, '征信员工作区域管理' MODEL_NAME, '/system/controller-city' MODEL_URL, 'environment' ICON FROM DUAL UNION ALL
    SELECT '0000000108' MODEL_ID, '角色管理' MODEL_NAME, '/system/role-manager' MODEL_URL, 'idcard' ICON FROM DUAL UNION ALL
    SELECT '0000000121' MODEL_ID, '岗位角色分配' MODEL_NAME, '/system/position-role' MODEL_URL, 'deployment-unit' ICON FROM DUAL UNION ALL
    SELECT '0000000205' MODEL_ID, '队列岗位权重' MODEL_NAME, '/system/category-position' MODEL_URL, 'rise' ICON FROM DUAL UNION ALL
    SELECT '0000000105' MODEL_ID, '模块类型' MODEL_NAME, '/system-admin/model-type' MODEL_URL, 'appstore' ICON FROM DUAL UNION ALL
    SELECT '0000000106' MODEL_ID, '模块管理' MODEL_NAME, '/system-admin/model' MODEL_URL, 'build' ICON FROM DUAL UNION ALL
    SELECT '0000000109' MODEL_ID, '系统参数' MODEL_NAME, '/system-admin/system-param' MODEL_URL, 'control' ICON FROM DUAL UNION ALL
    SELECT '2000000502' MODEL_ID, '审批流程管理' MODEL_NAME, '/system-admin/process-definition' MODEL_URL, 'node-index' ICON FROM DUAL UNION ALL
    SELECT '2000000503' MODEL_ID, '终端用户管理' MODEL_NAME, '/system-admin/terminal-user' MODEL_URL, 'desktop' ICON FROM DUAL UNION ALL
    SELECT '2000000504' MODEL_ID, '敏感操作管理' MODEL_NAME, '/system-admin/sensitive-operation' MODEL_URL, 'alert' ICON FROM DUAL UNION ALL
    SELECT '4000000208' MODEL_ID, '参数维护日志' MODEL_NAME, '/system-admin/maintain-history' MODEL_URL, 'file-search' ICON FROM DUAL UNION ALL
    SELECT '0000000111' MODEL_ID, '代码表管理' MODEL_NAME, '/biz-parameters/system-entity-manage' MODEL_URL, 'code' ICON FROM DUAL UNION ALL
    SELECT '0100000002' MODEL_ID, '城市区域映射管理' MODEL_NAME, '/biz-parameters/city-region' MODEL_URL, 'aim' ICON FROM DUAL UNION ALL
    SELECT '0100000003' MODEL_ID, '催收员坐席映射管理' MODEL_NAME, '/biz-parameters/user-agent' MODEL_URL, 'customer-service' ICON FROM DUAL UNION ALL
    SELECT '0000000118' MODEL_ID, '催收代码管理' MODEL_NAME, '/biz-parameters/collection-code' MODEL_URL, 'thunderbolt' ICON FROM DUAL UNION ALL
    SELECT '0000000301' MODEL_ID, '外呼号码配置' MODEL_NAME, '/biz-parameters/outbound-phone' MODEL_URL, 'phone' ICON FROM DUAL UNION ALL
    SELECT '0000000302' MODEL_ID, '会计事件配置' MODEL_NAME, '/biz-parameters/account-event-code' MODEL_URL, 'calculator' ICON FROM DUAL UNION ALL
    SELECT '2000030002' MODEL_ID, 'Portfolio频率设置' MODEL_NAME, '/biz-parameters/portfolio-rate' MODEL_URL, 'clock-circle' ICON FROM DUAL UNION ALL
    SELECT '5000000100' MODEL_ID, '专员区域管理' MODEL_NAME, '/biz-parameters/cs-user-area' MODEL_URL, 'environment' ICON FROM DUAL UNION ALL
    SELECT '2012010617' MODEL_ID, '外包公司费率管理' MODEL_NAME, '/biz-parameters/agent-rate' MODEL_URL, 'percentage' ICON FROM DUAL UNION ALL
    SELECT '2022022601' MODEL_ID, '提前还款补偿金规则配置' MODEL_NAME, '/biz-parameters/prepayment-charge-percentage-rule' MODEL_URL, 'percentage' ICON FROM DUAL UNION ALL
    SELECT '1220000003' MODEL_ID, '费用减免审批配置' MODEL_NAME, '/biz-parameters/waive-off-approval' MODEL_URL, 'interaction' ICON FROM DUAL UNION ALL
    SELECT '2000000517' MODEL_ID, '功能按钮配置' MODEL_NAME, '/biz-parameters/operation-link' MODEL_URL, 'api' ICON FROM DUAL UNION ALL
    SELECT '2000000518' MODEL_ID, '案件Tab页配置' MODEL_NAME, '/biz-parameters/tab-page-link' MODEL_URL, 'appstore' ICON FROM DUAL UNION ALL
    SELECT '2000050001' MODEL_ID, '案件类型配置' MODEL_NAME, '/biz-parameters/case-type' MODEL_URL, 'profile' ICON FROM DUAL UNION ALL
    SELECT '2000000109' MODEL_ID, '经销商信息维护' MODEL_NAME, '/biz-parameters/dealer' MODEL_URL, 'shop' ICON FROM DUAL UNION ALL
    SELECT '2000050002' MODEL_ID, '任务类型配置' MODEL_NAME, '/biz-parameters/collection-que-define' MODEL_URL, 'unordered-list' ICON FROM DUAL UNION ALL
    SELECT '0000000208' MODEL_ID, '渠道模板权限管理' MODEL_NAME, '/template-management/channel-template-auth' MODEL_URL, 'safety-certificate' ICON FROM DUAL UNION ALL
    SELECT '0000000901' MODEL_ID, '短信模板' MODEL_NAME, '/template-management/sms-template' MODEL_URL, 'message' ICON FROM DUAL UNION ALL
    SELECT '4000000101' MODEL_ID, '话术管理' MODEL_NAME, '/template-management/script-management' MODEL_URL, 'message' ICON FROM DUAL UNION ALL
    SELECT '0000001102' MODEL_ID, '消息管理' MODEL_NAME, '/message-notice/message-manage' MODEL_URL, 'message' ICON FROM DUAL UNION ALL
    SELECT '0000001104' MODEL_ID, '公告管理' MODEL_NAME, '/message-notice/notice-manage' MODEL_URL, 'notification' ICON FROM DUAL UNION ALL
    SELECT '0000000701' MODEL_ID, '规则查询' MODEL_NAME, '/rule-manager/rule-query' MODEL_URL, 'eye' ICON FROM DUAL UNION ALL
    SELECT '0000000702' MODEL_ID, '规则维护' MODEL_NAME, '/rule-manager/rule-maintain' MODEL_URL, 'edit' ICON FROM DUAL UNION ALL
    SELECT '0000000703' MODEL_ID, '规则审批与发布' MODEL_NAME, '/rule-manager/rule-approve' MODEL_URL, 'audit' ICON FROM DUAL UNION ALL
    SELECT '0000000704' MODEL_ID, '短信规则' MODEL_NAME, '/rule-manager/sms-rule' MODEL_URL, 'message' ICON FROM DUAL UNION ALL
    SELECT '0000000705' MODEL_ID, '信函规则' MODEL_NAME, '/rule-manager/letter-rule' MODEL_URL, 'mail' ICON FROM DUAL UNION ALL
    SELECT '0000000126' MODEL_ID, '枚举值管理' MODEL_NAME, '/biz-parameters/enum-setting' MODEL_URL, 'ordered-list' ICON FROM DUAL UNION ALL
    SELECT '1000000120' MODEL_ID, '外包公司信息管理' MODEL_NAME, '/outsource/agent-info' MODEL_URL, 'team' ICON FROM DUAL UNION ALL
    SELECT '2011122217' MODEL_ID, '批量外包派案' MODEL_NAME, '/outsource/assign-batch' MODEL_URL, 'cluster' ICON FROM DUAL UNION ALL
    SELECT '3000000108' MODEL_ID, '外包延案' MODEL_NAME, '/outsource/case-defer' MODEL_URL, 'clock-circle' ICON FROM DUAL UNION ALL
    SELECT '1000000106' MODEL_ID, '外包案件手工退案' MODEL_NAME, '/outsource/case-quit' MODEL_URL, 'rollback' ICON FROM DUAL UNION ALL
    SELECT '3000000110' MODEL_ID, '外包案件转派' MODEL_NAME, '/outsource/case-transmit' MODEL_URL, 'swap' ICON FROM DUAL UNION ALL
    SELECT '3000000111' MODEL_ID, '外包金额类型修改' MODEL_NAME, '/outsource/amount-type-modify' MODEL_URL, 'edit' ICON FROM DUAL UNION ALL
    SELECT '1000000109' MODEL_ID, '外部催收行动导入' MODEL_NAME, '/outsource/collection-action-import' MODEL_URL, 'upload' ICON FROM DUAL UNION ALL
    SELECT '3000000109' MODEL_ID, '外包案件导出' MODEL_NAME, '/outsource/case-export' MODEL_URL, 'download' ICON FROM DUAL UNION ALL
    SELECT '1000000108' MODEL_ID, '外包佣金' MODEL_NAME, '/outsource/agent-commission-info' MODEL_URL, 'money-collect' ICON FROM DUAL UNION ALL
    SELECT '1000000107' MODEL_ID, '外包佣金发票管理' MODEL_NAME, '/outsource/commission-invoice' MODEL_URL, 'file-text' ICON FROM DUAL UNION ALL
    SELECT '5000000200' MODEL_ID, '佣金计算基数设定' MODEL_NAME, '/outsource/commission-rate' MODEL_URL, 'percentage' ICON FROM DUAL UNION ALL
    SELECT '2000007218' MODEL_ID, '外包自动派案规则' MODEL_NAME, '/outsource/auto-assign-rules' MODEL_URL, 'setting' ICON FROM DUAL UNION ALL
    SELECT '2000007219' MODEL_ID, '外包自动派案记录' MODEL_NAME, '/outsource/auto-assign-logs' MODEL_URL, 'history' ICON FROM DUAL
) migrated ON migrated.MODEL_ID = TRIM(m.MODEL_ID);

COMMIT;
