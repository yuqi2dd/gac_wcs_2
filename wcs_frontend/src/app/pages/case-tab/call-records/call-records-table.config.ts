import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 通话记录表格配置
 */
export const callRecordsTableConfig: AntTableConfig = {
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
    },
    {
      title: '手动拨号',
      field: 'isManualDial',
      width: 100
    }
    // recordingUrl 列将使用自定义模板
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 20,
  pageIndex: 1,
  xScroll: 1200
};
