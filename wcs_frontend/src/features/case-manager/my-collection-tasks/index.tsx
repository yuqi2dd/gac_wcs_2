import { queryMyCollectionTasks } from '@/features/case-manager/my-collection-tasks/api';
import type {
  MyCollectionTaskListItem,
  MyCollectionTaskQueryRequest,
} from '@/features/case-manager/my-collection-tasks/types';
import type { ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import { Button } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';

const buildDetailUrl = (record: MyCollectionTaskListItem) => {
  const params = new URLSearchParams();
  params.set('taskCategoryId', record.taskCategoryId);
  params.set('type', 'USER');
  params.set('source', 'my-collection-tasks');
  params.set('backPath', '/case-manager/case-entrust-handling');
  if (record.contractNo) {
    params.set('contractNo', record.contractNo);
  }
  const titleParts = ['任务详情', record.contractNo || record.bpName].filter(Boolean);
  params.set('tabTitle', titleParts.join('-'));
  return `/case-manager/collection-tasks/detail/${encodeURIComponent(record.taskId)}?${params.toString()}`;
};

const MyCollectionTasksPage: React.FC = () => {
  const { t } = useTranslation();
  const navigate = useNavigate();

  const columns = useMemo<ProColumns<MyCollectionTaskListItem>[]>(
    () => [
      {
        title: t('操作'),
        valueType: 'option',
        width: 90,
        search: false,
        render: (_, record) => (
          <Button type="link" onClick={() => navigate(buildDetailUrl(record))}>
            {t('处理')}
          </Button>
        ),
      },
      {
        title: t('任务队列'),
        dataIndex: 'taskCategoryName',
        search: false,
        render: (_, record) => record.taskCategoryName || record.taskCategoryId,
      },
      { title: t('客户名称'), dataIndex: 'bpName', search: false },
      { title: t('合同号'), dataIndex: 'contractNo', search: false },
      { title: t('逾期天数'), dataIndex: 'overdueDD', search: false },
      { title: t('逾期金额'), dataIndex: 'totalODAmt', search: false },
      { title: t('省份'), dataIndex: 'stateNme', search: false },
      { title: t('城市'), dataIndex: 'cityNme', search: false },
      { title: t('区域'), dataIndex: 'cityRegion', search: false },
      { title: t('代管人'), dataIndex: 'entrustmentUser', search: false },
      { title: t('创建时间'), dataIndex: 'createTime', search: false, width: 180 },
    ],
    [navigate, t],
  );

  return (
    <PageContainer
      title={t('代管案件处理')}
      subTitle={t('查看当前岗位下分配给当前用户的有效代管任务。')}
    >
      <ProTable<MyCollectionTaskListItem, MyCollectionTaskQueryRequest>
        rowKey="taskId"
        columns={columns}
        size={"small"}
        search={false}
        options={{ reload: true, density: true, setting: true }}
        pagination={{ defaultPageSize: 10, showSizeChanger: true }}
        request={async (params) => {
          const response = await queryMyCollectionTasks({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          });
          return {
            data: response.list,
            success: true,
            total: response.total,
          };
        }}
      />
    </PageContainer>
  );
};

export default MyCollectionTasksPage;
