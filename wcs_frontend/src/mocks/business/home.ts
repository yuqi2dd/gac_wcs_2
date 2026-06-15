import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const homeData_OUT1000000 = {
      position: {
        positionId: 'OUT1000000',
        org: null,
        parentPosition: null,
        positionName: 'CBSG collection manager-1',
        positionNameEn: 'CBSG collection manager-1',
        positionDesc: 'CBSG collection manager-1',
        positionDescEn: 'Agent A BD',
        phase: null,
        region: null,
        isOutsource: 'N',
        assignPattern: null,
        lmDelegOrgName: null,
        lmDelegOrgPhone: null,
        lmDelegOrgContact: null,
        positionNameI18N: 'CBSG collection manager-1',
        positionDescI18N: 'CBSG collection manager-1'
      },
      positions: [
        {
          positionId: 'DIS0000000',
          org: null,
          parentPosition: null,
          positionName: 'CBSG Collection Manager-4',
          positionNameEn: 'CBSG Collection Manager-4',
          positionDesc: ' CBSG Collection Manager-4',
          positionDescEn: null,
          phase: null,
          region: null,
          isOutsource: 'N',
          assignPattern: null,
          lmDelegOrgName: null,
          lmDelegOrgPhone: null,
          lmDelegOrgContact: null,
          positionNameI18N: 'CBSG Collection Manager-4',
          positionDescI18N: ' CBSG Collection Manager-4'
        },
        {
          positionId: 'OUT1000000',
          org: null,
          parentPosition: null,
          positionName: 'CBSG collection manager-1',
          positionNameEn: 'CBSG collection manager-1',
          positionDesc: 'CBSG collection manager-1',
          positionDescEn: 'Agent A BD',
          phase: null,
          region: null,
          isOutsource: 'N',
          assignPattern: null,
          lmDelegOrgName: null,
          lmDelegOrgPhone: null,
          lmDelegOrgContact: null,
          positionNameI18N: 'CBSG collection manager-1',
          positionDescI18N: 'CBSG collection manager-1'
        },
        {
          positionId: 'OUT1010101',
          org: null,
          parentPosition: null,
          positionName: 'WriteOff Collection Team',
          positionNameEn: 'WriteOff Collection Team',
          positionDesc: 'WriteOff Collection Team',
          positionDescEn: 'Collector One',
          phase: null,
          region: null,
          isOutsource: 'N',
          assignPattern: null,
          lmDelegOrgName: null,
          lmDelegOrgPhone: null,
          lmDelegOrgContact: null,
          positionNameI18N: 'WriteOff Collection Team',
          positionDescI18N: 'WriteOff Collection Team'
        },
        {
          positionId: 'OUT9000992',
          org: null,
          parentPosition: null,
          positionName: 'CBSG collector-3',
          positionNameEn: 'CBSG collector-3',
          positionDesc: 'CBSG collector-3',
          positionDescEn: null,
          phase: null,
          region: null,
          isOutsource: 'N',
          assignPattern: null,
          lmDelegOrgName: null,
          lmDelegOrgPhone: null,
          lmDelegOrgContact: null,
          positionNameI18N: 'CBSG collector-3',
          positionDescI18N: 'CBSG collector-3'
        },
        {
          positionId: 'OUT9000999',
          org: null,
          parentPosition: null,
          positionName: 'CBSG Admin',
          positionNameEn: 'CBSG Admin',
          positionDesc: 'CBSG Admin',
          positionDescEn: null,
          phase: null,
          region: null,
          isOutsource: 'N',
          assignPattern: null,
          lmDelegOrgName: null,
          lmDelegOrgPhone: null,
          lmDelegOrgContact: null,
          positionNameI18N: 'CBSG Admin',
          positionDescI18N: 'CBSG Admin'
        },
        {
          positionId: 'VIVOCONALL',
          org: null,
          parentPosition: null,
          positionName: 'XXX PNB General',
          positionNameEn: 'XXX PNB General',
          positionDesc: 'XXX PNB General',
          positionDescEn: 'XXX financial Institute',
          phase: null,
          region: null,
          isOutsource: 'N',
          assignPattern: null,
          lmDelegOrgName: null,
          lmDelegOrgPhone: null,
          lmDelegOrgContact: null,
          positionNameI18N: 'XXX PNB General',
          positionDescI18N: 'XXX PNB General'
        }
      ],
      menuMap: {
        '20000055': {
          id: '20000055',
          name: '作业监控',
          url: null,
          icon: 'dashboard',
          soft: null,
          subMenus: [
            {
              id: '4000000100',
              name: '催收任务分布',
              url: '/default/collection-monitor/task-dispatching',
              icon: 'pie-chart',
              soft: null,
              subMenus: null
            },
            {
              id: '4000000200',
              name: '催收任务统计',
              url: '/default/collection-monitor/task-statistics',
              icon: 'bar-chart',
              soft: null,
              subMenus: null
            },
            {
              id: '4000000201',
              name: '实时催收趋势',
              url: '/default/collection-monitor/progress-trend',
              icon: 'line-chart',
              soft: null,
              subMenus: null
            },
            {
              id: '4000000202',
              name: '实时催款查看',
              url: '/default/collection-monitor/user-task-monitor',
              icon: 'eye',
              soft: null,
              subMenus: null
            }
          ]
        },
        '20000060': {
          id: '20000060',
          name: '催收查询',
          url: null,
          icon: 'search',
          soft: null,
          subMenus: [
            {
              id: '0100000004',
              name: '催收任务查询',
              url: '/default/collection-query/task-query',
              icon: 'ordered-list',
              soft: null,
              subMenus: null
            },
            {
              id: '0100000005',
              name: '全量案件查询',
              url: '/default/collection-query/case-query',
              icon: 'database',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000820',
              name: '账户查询',
              url: '/default/collection-query/account-query',
              icon: 'account-book',
              soft: null,
              subMenus: null
            },
          ]
        },
        '20000040': {
          id: '20000040',
          name: '催收管理',
          url: null,
          icon: 'folder-open',
          soft: null,
          subMenus: [
            {
              id: '0000000201',
              name: '任务处理',
              url: '/default/case-manager/my-collection-tasks',
              icon: 'check-circle',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000212',
              name: '审批件处理',
              url: '/default/case-manager/case-approve',
              icon: 'audit',
              soft: null,
              subMenus: null
            },
            {
              id: '0100000007',
              name: '批量转队列',
              url: '/default/case-manager/task-queue-transfer',
              icon: 'swap',
              soft: null,
              subMenus: null
            },
            {
              id: '0100000008',
              name: '任务重分配',
              url: '/default/case-manager/task-reassign',
              icon: 'share-alt',
              soft: null,
              subMenus: null
            },
            {
              id: '2000004012',
              name: '代管案件设置',
              url: '/default/case-manager/case-entrustment-setting',
              icon: 'setting',
              soft: null,
              subMenus: null
            },
            {
              id: '2000004013',
              name: '代管案件处理',
              url: '/default/case-manager/case-entrustment-handling',
              icon: 'solution',
              soft: null,
              subMenus: null
            },
          ]
        },
        '20000010': {
          id: '20000010',
          name: '系统权限',
          url: null,
          icon: 'safety',
          soft: null,
          subMenus: [
            {
              id: '0000000102',
              name: '岗位管理',
              url: '/default/system/position',
              icon: 'cluster',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000103',
              name: '用户管理',
              url: '/default/system/user',
              icon: 'user',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000104',
              name: '岗位用户分配',
              url: '/default/system/position-user',
              icon: 'user-add',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000108',
              name: '角色管理',
              url: '/default/system/role-manager',
              icon: 'idcard',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000121',
              name: '岗位角色分配',
              url: '/default/system/position-role',
              icon: 'deployment-unit',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000205',
              name: '队列岗位权重',
              url: '/default/system/category-position',
              icon: 'rise',
              soft: null,
              subMenus: null
            },
          ]
        },
        '20000096': {
          id: '20000096',
          name: '规则管理',
          url: null,
          icon: 'branches',
          soft: null,
          subMenus: [
            {
              id: '0000000701',
              name: '规则查询',
              url: '/default/rule-manager/rule-query',
              icon: 'file-search',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000702',
              name: '规则维护',
              url: '/default/rule-manager/rule-edit',
              icon: 'tool',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000703',
              name: '规则审批与发布',
              url: '/default/rule-manager/rule-approve',
              icon: 'check-circle',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000705',
              name: '短信规则',
              url: '/default/rule-manager/sms-rule',
              icon: 'message',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000706',
              name: '信函规则',
              url: '/default/rule-manager/letter-rule',
              icon: 'mail',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000707',
              name: '推送规则',
              url: '/default/rule-manager/push-rule',
              icon: 'notification',
              soft: null,
              subMenus: null
            }
          ]
        },
        '20000005': {
          id: '20000005',
          name: '系统管理',
          url: null,
          icon: 'setting',
          soft: null,
          subMenus: [
            {
              id: '0000000105',
              name: '模块类型',
              url: '/default/system-admin/model-type',
              icon: 'appstore',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000106',
              name: '模块管理',
              url: '/default/system-admin/model',
              icon: 'build',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000109',
              name: '系统参数',
              url: '/default/system-admin/system-param',
              icon: 'control',
              soft: null,
              subMenus: null
            },
            {
              id: '2000000502',
              name: '审批流程定义',
              url: '/default/system-admin/process-definition',
              icon: 'node-index',
              soft: null,
              subMenus: null
            }
          ]
        },
        '20000030': {
          id: '20000030',
          name: '业务参数',
          url: null,
          icon: 'control',
          soft: null,
          subMenus: [
            {
              id: '0000000111',
              name: '代码表管理',
              url: '/default/biz-parameters/system-entity-manage',
              icon: 'code',
              soft: null,
              subMenus: null
            },
            // {
            //   id: '0000000116',
            //   name: '敏感数据表管理（弃用）',
            //   url: 'base/tablelog/tableloglist.jsp?objectName=TableLog&objectEvent=Query ',
            //   icon: 'stop',
            //   soft: null,
            //   subMenus: null
            // },
            {
              id: '0000000118',
              name: '催收代码管理',
              url: '/default/biz-parameters/collection-code',
              icon: 'thunderbolt',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000301',
              name: '外呼号码配置',
              url: '/default/biz-parameters/outbound-phone',
              icon: 'phone',
              soft: null,
              subMenus: null
            },
            // {
            //   id: '0000000302',
            //   name: '会计事件配置',
            //   url: 'base/acoountEventCode/accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList',
            //   icon: 'calculator',
            //   soft: null,
            //   subMenus: null
            // },
            // {
            //   id: '0100000002',
            //   name: '城市区域映射管理',
            //   url: 'base/cityinfo/cityinfolist.jsp?objectName=CityInfo&objectEvent=Query',
            //   icon: 'aim',
            //   soft: null,
            //   subMenus: null
            // },
            // {
            //   id: '0100000003',
            //   name: '催收员坐席映射管理',
            //   url: 'base/useragent/useragentlist.jsp?objectName=UserAgent&objectEvent=Query',
            //   icon: 'user-switch',
            //   soft: null,
            //   subMenus: null
            // },
            {
              id: '1220000003',
              name: '费用减免审批配置',
              url: '/default/biz-parameters/waive-off-approval',
              icon: 'interaction',
              soft: null,
              subMenus: null
            },
            {
              id: '2000000517',
              name: '功能按钮配置',
              url: '/default/biz-parameters/operation-link',
              icon: 'api',
              soft: null,
              subMenus: null
            },
            {
              id: '2000000518',
              name: '案件Tab页配置',
              url: '/default/biz-parameters/tab-page-link',
              icon: 'appstore',
              soft: null,
              subMenus: null
            },
            // {
            //   id: '2000050001',
            //   name: '催收方式配置',
            //   url: 'base/casetype/casetypelist.jsp?objectName=TaskCaseType&objectEvent=Query',
            //   icon: 'build',
            //   soft: null,
            //   subMenus: null
            // },
            {
              id: '2000050002',
              name: '催收队列配置',
              url: '/default/biz-parameters/collection-que-define',
              icon: 'unordered-list',
              soft: null,
              subMenus: null
            },
            // {
            //   id: '2000050003',
            //   name: '任务提醒渠道配置',
            //   url: 'collection/remind/roleChannelList.jsp?objectName=PositionChannel&objectEvent=Query',
            //   icon: 'message',
            //   soft: null,
            //   subMenus: null
            // },
            {
              id: '6000000100',
              name: '邮箱管理',
              url: '/default/biz-parameters/email-setting',
              icon: 'mail',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000126',
              name: '枚举值管理',
              url: '/default/biz-parameters/enum-setting',
              icon: 'ordered-list',
              soft: null,
              subMenus: null
            }
          ]
        },
        '20000092': {
          id: '20000092',
          name: '报表管理',
          url: null,
          icon: 'fund',
          soft: null,
          subMenus: [
            // {
            //   id: '0000000502',
            //   name: '报表实体维护',
            //   url: '/default/reports/report-entity',
            //   icon: 'edit',
            //   soft: null,
            //   subMenus: null
            // },
            {
              id: '0000000503',
              name: '报表类型查看',
              url: '/default/reports/report-type',
              icon: 'tags',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000504',
              name: '报表大类查看',
              url: '/default/reports/report-category',
              icon: 'folder',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000505',
              name: '报表权限查看',
              url: '/default/reports/report-access-control',
              icon: 'safety-certificate',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000506',
              name: '报表数据查看',
              url: '/default/reports/report-view',
              icon: 'radar-chart',
              soft: null,
              subMenus: null
            },
            {
              id: '0000000507',
              name: '报表实体定义',
              url: '/default/reports/report-define',
              icon: 'form',
              soft: null,
              subMenus: null
            }
          ]
        },
        '20000098': {
          id: '20000098',
          name: '模板管理',
          url: null,
          icon: 'layout',
          soft: null,
          subMenus: [
            {
              id: '0000000208',
              name: '模板权限',
              url: '/default/template/template-auth',
              icon: 'lock',
              soft: null,
              subMenus: null
            },
            {
              id: '4000000103',
              name: '文档模板',
              url: '/default/template/file-template',
              icon: 'file-word',
              soft: null,
              subMenus: null
            },
            {
              id: '4000000102',
              name: '文本模板',
              url: '/default/template/text-template',
              icon: 'file-text',
              soft: null,
              subMenus: null
            }
          ]
        },
        '20000105': {
          id: '20000105',
          name: '消息公告',
          url: null,
          icon: 'notification',
          soft: null,
          subMenus: [
            {
              id: '0000001102',
              name: '消息管理',
              url: '/default/message/message-management',
              icon: 'mail',
              soft: null,
              subMenus: null
            },
            {
              id: '0000001104',
              name: '公告管理',
              url: '/default/message/notice-management',
              icon: 'sound',
              soft: null,
              subMenus: null
            }
          ]
        },
        '20000094': {
          id: '20000094',
          name: '批次处理',
          url: null,
          icon: 'schedule',
          soft: null,
          subMenus: [
            {
              id: '0000000601',
              name: '批处理监控',
              url: '/default/batch/batch-monitor',
              icon: 'monitor',
              soft: null,
              subMenus: null
            },
          ]
        },
      },
  businessDate: '2021-09-01'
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

