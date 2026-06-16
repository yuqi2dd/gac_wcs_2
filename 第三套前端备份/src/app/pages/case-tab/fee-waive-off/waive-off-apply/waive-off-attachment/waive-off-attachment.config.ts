import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 获取减免凭证配置
 */
export const getWaiveOffAttachmentConfig: AntTableConfig = {
  headers: [
    {
      title: '附件类型',
      field: 'atmtType',
      width: 120
    },
    {
      title: '附件备注',
      field: 'annexRemarks'
      // width: 120
    },
    {
      title: '上传用户ID',
      field: 'uploadUserId',
      width: 120
    },
    {
      title: '上传用户组',
      field: 'uploadingUserGroup',
      width: 120
    },
    {
      title: '上传时间',
      field: 'uploadTime',
      width: 120
    },
    {
      title: '附件名称',
      field: 'fileName',
      width: 120
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: true,
  showSizeChanger: false,
  loading: false,
  pageSize: 20,
  pageIndex: 1
};
