import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const homeData_OUT1000000 = {
  "position": {
    "positionId": "GAC01A0000",
    "org": "GAC01CD000",
    "parentPosition": "GAC0000000",
    "positionName": "超级管理员岗",
    "positionNameEn": "test",
    "positionDesc": "全部管理权限",
    "positionDescEn": null,
    "phase": null,
    "region": null,
    "isOutsource": "N",
    "assignPattern": "SYSTEM",
    "lmDelegOrgName": null,
    "lmDelegOrgPhone": null,
    "lmDelegOrgContact": null,
    "positionNameI18N": "超级管理员岗",
    "positionDescI18N": "全部管理权限"
  },
  "positions": [
    {
      "positionId": "GAC01A0000",
      "org": "GAC01CD000",
      "parentPosition": "GAC0000000",
      "positionName": "超级管理员岗",
      "positionNameEn": "test",
      "positionDesc": "全部管理权限",
      "positionDescEn": null,
      "phase": null,
      "region": null,
      "isOutsource": "N",
      "assignPattern": "SYSTEM",
      "lmDelegOrgName": null,
      "lmDelegOrgPhone": null,
      "lmDelegOrgContact": null,
      "positionNameI18N": "超级管理员岗",
      "positionDescI18N": "全部管理权限"
    },
    {
      "positionId": "GAC1040005",
      "org": null,
      "parentPosition": "GAC0000000",
      "positionName": "敏感信息审批专员",
      "positionNameEn": "Sensitive Information Approval Specialist",
      "positionDesc": "敏感信息审批专员",
      "positionDescEn": null,
      "phase": null,
      "region": null,
      "isOutsource": "N",
      "assignPattern": null,
      "lmDelegOrgName": null,
      "lmDelegOrgPhone": null,
      "lmDelegOrgContact": null,
      "positionNameI18N": "敏感信息审批专员",
      "positionDescI18N": "敏感信息审批专员"
    },
    {
      "positionId": "GAC1050004",
      "org": null,
      "parentPosition": "GAC1000000",
      "positionName": "诉讼外包专员",
      "positionNameEn": "Litigation Outsourcing Specialist",
      "positionDesc": "诉讼外包专员",
      "positionDescEn": null,
      "phase": null,
      "region": null,
      "isOutsource": "Y",
      "assignPattern": null,
      "lmDelegOrgName": null,
      "lmDelegOrgPhone": null,
      "lmDelegOrgContact": null,
      "positionNameI18N": "诉讼外包专员",
      "positionDescI18N": "诉讼外包专员"
    }
  ],
  "menuMap": {
    "20000007": {
      "id": "20000007",
      "name": "组织机构管理",
      "nameFallback": "组织机构管理",
      "url": null,
      "icon": "fa-user",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000102",
          "name": "Org",
          "nameFallback": "岗位管理",
          "url": "/default/system/position",
          "icon": "cluster",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000103",
          "name": "User",
          "nameFallback": "用户管理",
          "url": "/default/system/user",
          "icon": "user",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000104",
          "name": "Org",
          "nameFallback": "岗位用户分配",
          "url": "/default/system/position-user",
          "icon": "user-add",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000108",
          "name": "Role",
          "nameFallback": "角色管理",
          "url": "/default/system/role-manager",
          "icon": "idcard",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000121",
          "name": "Org",
          "nameFallback": "岗位角色分配",
          "url": "/default/system/position-role",
          "icon": "deployment-unit",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000205",
          "name": "CategoryPosition",
          "nameFallback": "队列岗位权重维护",
          "url": "/default/system/category-position",
          "icon": "rise",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000005": {
      "id": "20000005",
      "name": "系统管理",
      "nameFallback": "系统管理",
      "url": null,
      "icon": "fa-cogs",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000105",
          "name": "ModelType",
          "nameFallback": "模块类型管理",
          "url": "/default/system-admin/model-type",
          "icon": "appstore",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000106",
          "name": "Model",
          "nameFallback": "模块管理",
          "url": "/default/system-admin/model",
          "icon": "build",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000109",
          "name": "SystemParam",
          "nameFallback": "系统参数管理",
          "url": "/default/system-admin/system-param",
          "icon": "control",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000000502",
          "name": "ProcessDef",
          "nameFallback": "审批流程管理",
          "url": "/default/system-admin/process-definition",
          "icon": "node-index",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000000503",
          "name": "Terminal User",
          "nameFallback": "终端用户管理",
          "url": "/default/system-admin/terminal-user",
          "icon": "desktop",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000000504",
          "name": "敏感操作管理",
          "nameFallback": "敏感操作管理",
          "url": "/default/system-admin/sensitive-operation",
          "icon": "alert",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000000505",
          "name": "用户登录日志",
          "nameFallback": "用户登录日志",
          "url": "/default/system/logon-his",
          "icon": "history",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000000517",
          "name": "OperateLink",
          "nameFallback": "功能按钮配置",
          "url": "/default/biz-parameters/operation-link",
          "icon": "api",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000000518",
          "name": "TabPageLink",
          "nameFallback": "案件Tab页配置",
          "url": "/default/biz-parameters/tab-page-link",
          "icon": "appstore",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "4000000208",
          "name": "参数维护日志",
          "nameFallback": "参数维护日志",
          "url": "/default/system-admin/maintain-history",
          "icon": "file-search",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000040": {
      "id": "20000040",
      "name": "催收管理",
      "nameFallback": "催收管理",
      "url": null,
      "icon": "fa-sitemap",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000201",
          "name": "TaskManager",
          "nameFallback": "任务处理",
          "url": "/default/case-manager/my-collection-tasks",
          "icon": "check-circle",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000212",
          "name": "ProcessInst",
          "nameFallback": "审批件处理",
          "url": "/default/case-manager/case-approve",
          "icon": "audit",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0100000007",
          "name": "批量转队列",
          "nameFallback": "批量转队列",
          "url": "/default/case-manager/task-queue-transfer",
          "icon": "swap",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0100000008",
          "name": "任务重分配",
          "nameFallback": "任务重分配",
          "url": "/default/case-manager/task-reassign",
          "icon": "share-alt",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000004012",
          "name": "案件代管",
          "nameFallback": "案件代管",
          "url": "/default/case-manager/case-entrustment-setting",
          "icon": "setting",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000004013",
          "name": "代管案件处理",
          "nameFallback": "代管案件处理",
          "url": "/default/case-manager/case-entrustment-handling",
          "icon": "solution",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000030": {
      "id": "20000030",
      "name": "业务参数管理",
      "nameFallback": "业务参数管理",
      "url": null,
      "icon": "fa-qrcode",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000111",
          "name": "代码表管理",
          "nameFallback": "代码表管理",
          "url": "/default/biz-parameters/system-entity-manage",
          "icon": "code",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000115",
          "name": "FieldCity",
          "nameFallback": "实地工作区域管理",
          "url": "/default/system/field-city",
          "icon": "environment",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000117",
          "name": "征信员工作区域管理",
          "nameFallback": "征信员工作区域管理",
          "url": "/default/system/controller-city",
          "icon": "environment",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000118",
          "name": "CollectionCode",
          "nameFallback": "催收代码管理",
          "url": "/default/biz-parameters/collection-code",
          "icon": "thunderbolt",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000301",
          "name": "AgentPhone",
          "nameFallback": "外呼号码配置",
          "url": "/default/biz-parameters/outbound-phone",
          "icon": "phone",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000302",
          "name": "AccountEventCode",
          "nameFallback": "会计事件配置",
          "url": "/default/biz-parameters/account-event-code",
          "icon": "calculator",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0100000002",
          "name": "CityInfo",
          "nameFallback": "城市区域映射管理",
          "url": "/default/biz-parameters/city-region",
          "icon": "aim",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "1220000003",
          "name": "Waive-off",
          "nameFallback": "费用减免审批配置",
          "url": "/default/biz-parameters/waive-off-approval",
          "icon": "interaction",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000030002",
          "name": "PortfolioRate",
          "nameFallback": "Portfolio频率设置",
          "url": "/default/biz-parameters/portfolio-rate",
          "icon": "clock-circle",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "5000000100",
          "name": "CsUserArea",
          "nameFallback": "专员区域管理",
          "url": "/default/biz-parameters/cs-user-area",
          "icon": "environment",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2012010617",
          "name": "AgentRate",
          "nameFallback": "外包公司费率管理",
          "url": "/default/biz-parameters/agent-rate",
          "icon": "percentage",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000045": {
      "id": "20000045",
      "name": "渠道管理",
      "nameFallback": "渠道管理",
      "url": null,
      "icon": "fa-th",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000208",
          "name": "渠道模板权限管理",
          "nameFallback": "渠道模板权限管理",
          "url": "/default/template/template-auth",
          "icon": "lock",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000055": {
      "id": "20000055",
      "name": "作业监控",
      "nameFallback": "作业监控",
      "url": null,
      "icon": "fa-filter",
      "soft": null,
      "subMenus": [
        {
          "id": "4000000100",
          "name": "任务分布监控",
          "nameFallback": "任务分布监控",
          "url": "/default/collection-monitor/task-dispatching",
          "icon": "pie-chart",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "4000000200",
          "name": "主管任务监控",
          "nameFallback": "主管任务监控",
          "url": "/default/collection-monitor/task-statistics",
          "icon": "bar-chart",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "4000000201",
          "name": "Monitor",
          "nameFallback": "主管监控",
          "url": "/default/collection-monitor/progress-trend",
          "icon": "line-chart",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "4000000202",
          "name": "任务实时监控",
          "nameFallback": "任务实时监控",
          "url": "/default/collection-monitor/user-task-monitor",
          "icon": "eye",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000060": {
      "id": "20000060",
      "name": "催收查询",
      "nameFallback": "催收查询",
      "url": null,
      "icon": "fa-qrcode",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000820",
          "name": "合同查询",
          "nameFallback": "合同查询",
          "url": "/default/collection-query/account-query",
          "icon": "account-book",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0100000004",
          "name": "催收任务查询",
          "nameFallback": "催收任务查询",
          "url": "/default/collection-query/task-query",
          "icon": "ordered-list",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0100000005",
          "name": "TeleCaseQuery",
          "nameFallback": "催收案件查询",
          "url": "/default/collection-query/case-query",
          "icon": "database",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000092": {
      "id": "20000092",
      "name": "报表管理",
      "nameFallback": "报表管理",
      "url": null,
      "icon": "fa-bookmark-o",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000503",
          "name": "ReportType",
          "nameFallback": "报表类型查看",
          "url": "/default/reports/report-type",
          "icon": "tags",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000504",
          "name": "ReportCategory",
          "nameFallback": "报表大类查看",
          "url": "/default/reports/report-category",
          "icon": "folder",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000505",
          "name": "RoleReport",
          "nameFallback": "报表权限查看",
          "url": "/default/reports/report-access-control",
          "icon": "safety-certificate",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000094": {
      "id": "20000094",
      "name": "批处理管理",
      "nameFallback": "批处理管理",
      "url": null,
      "icon": "fa-file-text",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000601",
          "name": "JobManage",
          "nameFallback": "批处理任务监控",
          "url": "/default/batch/batch-monitor",
          "icon": "monitor",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000096": {
      "id": "20000096",
      "name": "规则管理",
      "nameFallback": "规则管理",
      "url": null,
      "icon": "fa-table",
      "soft": null,
      "subMenus": [
        {
          "id": "0000000701",
          "name": "规则查询",
          "nameFallback": "规则查询",
          "url": "/default/rule-manager/rule-query",
          "icon": "file-search",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000702",
          "name": "规则维护",
          "nameFallback": "规则维护",
          "url": "/default/rule-manager/rule-edit",
          "icon": "tool",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000703",
          "name": "规则审批与发布",
          "nameFallback": "规则审批与发布",
          "url": "/default/rule-manager/rule-approve",
          "icon": "check-circle",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000000705",
          "name": "信函规则",
          "nameFallback": "信函规则",
          "url": "/default/rule-manager/sms-rule",
          "icon": "message",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000105": {
      "id": "20000105",
      "name": "消息公告管理",
      "nameFallback": "消息公告管理",
      "url": null,
      "icon": "fa-bookmark-o",
      "soft": null,
      "subMenus": [
        {
          "id": "0000001102",
          "name": "Message",
          "nameFallback": "消息管理",
          "url": "/default/message/message-management",
          "icon": "mail",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "0000001104",
          "name": "Notice",
          "nameFallback": "公告管理",
          "url": "/default/message/notice-management",
          "icon": "sound",
          "soft": null,
          "subMenus": []
        }
      ]
    },
    "20000500": {
      "id": "20000500",
      "name": "催收任务配置",
      "nameFallback": "催收任务配置",
      "url": null,
      "icon": "fa-th-large",
      "soft": null,
      "subMenus": [
        {
          "id": "2000050001",
          "name": "TaskCaseType",
          "nameFallback": "案件类型配置",
          "url": "/default/biz-parameters/case-type",
          "icon": "profile",
          "soft": null,
          "subMenus": []
        },
        {
          "id": "2000050002",
          "name": "TaskCategory",
          "nameFallback": "任务类型配置",
          "url": "/default/biz-parameters/collection-que-define",
          "icon": "unordered-list",
          "soft": null,
          "subMenus": []
        }
      ]
    }
  },
  "businessDate": "2026-06-15"
};

const homeHandler = http.get(`${localUrl}/home`, ({ request }) => {
  const positionId = request.headers.get('X-Position-Id') ?? 'DIS0000000';
  const data = positionId === 'OUT1000000' ? homeData_OUT1000000 : homeData_OUT1000000;
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data
  });
});

export const home = [homeHandler];

