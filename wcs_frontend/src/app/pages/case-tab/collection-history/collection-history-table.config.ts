import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 催收日志表格配置
 */
export const collectionLogTableConfig: AntTableConfig = {
  headers: [
    {
      title: '业务',
      field: 'TASK_CATEGORY_NAME_CN',
      width: 120
    },
    {
      title: '联系人类型',
      field: 'contact_type',
      width: 120
    },
    {
      title: '催收行动',
      field: 'collection_code1',
      width: 150
    },
    {
      title: '催收结果',
      field: 'collection_code2',
      width: 150
    },
    {
      title: '日期',
      field: 'commit_Date',
      width: 120
    },
    {
      title: '金额',
      field: 'commit_amount',
      width: 120
    },
    {
      title: '催收员',
      field: 'COLLECTION_USER',
      width: 120
    },
    {
      title: '记录时间',
      field: 'time',
      width: 160
    }
    // reminderContent 列将使用自定义模板
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1,
  xScroll: 1400
};

/**
 * 短信记录表格配置
 */
export const smsRecordTableConfig: AntTableConfig = {
  headers: [
    // sequence 列将使用自定义模板
    {
      title: '发送类型',
      field: 'sendType',
      width: 120
    },
    {
      title: '电话号码',
      field: 'smsPhone',
      width: 140
    },
    {
      title: '联系人姓名',
      field: 'bpFullname',
      width: 120
    },
    {
      title: '发送时间',
      field: 'sendTime',
      width: 160
    },
    {
      title: '发送结果',
      field: 'sendResult',
      width: 120
    }
    // sendContent 列将使用自定义模板
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1,
  xScroll: 1400
};

/**
 * 外访日志表格配置
 */
export const fieldVisitLogTableConfig: AntTableConfig = {
  headers: [
    // sequence 列将使用自定义模板
    {
      title: '地址类型',
      field: 'addressType',
      width: 120
    },
    {
      title: '访问地址',
      field: 'visitAddress',
      width: 200
    },
    {
      title: '催收员',
      field: 'collector',
      width: 120
    },
    {
      title: '访问人1',
      field: 'visitor1',
      width: 120
    },
    {
      title: '访问人2',
      field: 'visitor2',
      width: 120
    },
    {
      title: '访问开始时间',
      field: 'visitStartTime',
      width: 160
    },
    {
      title: '访问结束时间',
      field: 'visitEndTime',
      width: 160
    },
    {
      title: '外访结果',
      field: 'visitResults',
      width: 150
    },
    {
      title: '外访提醒',
      field: 'externalReminder',
      width: 200
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1,
  xScroll: 1600
};

/**
 * 电话记录表格配置
 */
export const callRecordTableConfig: AntTableConfig = {
  headers: [
    {
      title: '拨打号码',
      field: 'destination',
      width: 140
    },
    {
      title: '坐席',
      field: 'agentName',
      width: 120
    },
    {
      title: '通话状态',
      field: 'callStatus',
      width: 120
    },
    {
      title: '通话时长(秒)',
      field: 'conversationTime',
      width: 130
    },
    {
      title: '拨号时间',
      field: 'dialBegin',
      width: 160
    },
    {
      title: '挂机时间',
      field: 'hangupTime',
      width: 160
    }
    // recordingUrl 列将使用自定义模板
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1,
  xScroll: 1200
};

/**
 * 案件追踪表格配置
 */
export const caseTrackTableConfig: AntTableConfig = {
  headers: [
    {
      title: '操作类型',
      field: 'operateType',
      width: 150
    },
    {
      title: '操作人',
      field: 'operator',
      width: 120
    },
    {
      title: '操作人岗位',
      field: 'operatorPosition',
      width: 150
    },
    {
      title: '操作时间',
      field: 'operateTime',
      width: 160
    },
    {
      title: '催收行动',
      field: 'collectionAction',
      width: 150
    },
    {
      title: '操作内容',
      field: 'operationContent',
      width: 180
    }
    // operationContent 列将使用自定义模板
  ],
  total: 0,
  showCheckbox: false,
  showPagination: true,
  loading: false,
  pageSize: 10,
  pageIndex: 1,
  xScroll: 1200
};
