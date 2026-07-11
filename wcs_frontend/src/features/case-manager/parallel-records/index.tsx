import { queryParallelRecords } from '@/features/case-manager/parallel-records/api';
import type {
  ParallelRecordFilters,
  ParallelRecordRecord,
} from '@/features/case-manager/parallel-records/types';
import type { ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import { Button, Tooltip } from 'antd';
import dayjs from 'dayjs';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';

const DATE_TIME_FORMAT = 'YYYY-MM-DD HH:mm:ss';

const formatDateTime = (value: unknown) => {
  if (!value) {
    return '--';
  }
  const next = dayjs(value as dayjs.ConfigType);
  return next.isValid() ? next.format(DATE_TIME_FORMAT) : String(value);
};

const buildDetailUrl = (record: ParallelRecordRecord) => {
  const taskId = record.viewTaskId ?? '';
  const params = new URLSearchParams();
  if (record.viewTaskCategoryId) {
    params.set('taskCategoryId', record.viewTaskCategoryId);
  }
  if (record.viewType) {
    params.set('type', record.viewType);
  }
  if (record.contractNo) {
    params.set('contractNo', record.contractNo);
  }
  const titleParts = ['任务详情', record.contractNo].filter(Boolean);
  params.set('tabTitle', titleParts.join('-'));
  return `/case-manager/collection-tasks/detail/${encodeURIComponent(taskId)}?${params.toString()}`;
};

const ParallelRecordsPage: React.FC = () => {
  const { t } = useTranslation();
  const navigate = useNavigate();

  const columns = useMemo<ProColumns<ParallelRecordRecord>[]>(
    () => [
      {
        title: t('合同号'),
        dataIndex: 'contractNo',
        hideInTable: true,
      },
      {
        title: t('查看'),
        key: 'action',
        width: 60,
        search: false,
        render: (_, record) => {
          const disabled = !record.viewable || !record.viewTaskId;
          const button = (
            <Button
              type="link"
              disabled={disabled}
              onClick={() => {
                if (!disabled) {
                  navigate(buildDetailUrl(record));
                }
              }}
            >
              {t('查看')}
            </Button>
          );

          return disabled ? (
            <Tooltip title={t('未找到可查看的当前任务')}>
              <span>{button}</span>
            </Tooltip>
          ) : (
            button
          );
        },
      },
      {
        title: t('合同号'),
        dataIndex: 'contractNo',
        width: 120,
        search: false,
      },
      {
        title: t('原任务所在阶段'),
        dataIndex: 'oldCasetype',
        width: 180,
        search: false,
        ellipsis: true,
      },
      {
        title: t('并行目标阶段'),
        dataIndex: 'newCasetype',
        width: 120,
        search: false,
        ellipsis: true,
      },
      {
        title: t('目标任务队列'),
        dataIndex: 'newCategoryId',
        width: 120,
        search: false,
      },
      {
        title: t('目标岗位'),
        dataIndex: 'newPositionId',
        width: 120,
        search: false,
      },
      {
        title: t('目标用户'),
        dataIndex: 'newUserId',
        width: 120,
        search: false,
      },
      {
        title: t('并行发起人'),
        dataIndex: 'parallelUser',
        width: 120,
        search: false,
      },
      {
        title: t('并行发起时间'),
        dataIndex: 'parallelTime',
        width: 180,
        search: false,
        renderText: (value: string) => formatDateTime(value),
      },
      {
        title: t('备注'),
        dataIndex: 'memo',
        width: 400,
        search: false,
        ellipsis: true,
      },
    ],
    [navigate, t],
  );

  return (
    <PageContainer
      title={t('并行操作记录')}
      subTitle={t('并行操作记录仅支持合同号查询、分页浏览和跳转任务详情。')}
    >
      <ProTable<ParallelRecordRecord, ParallelRecordFilters>
        rowKey={(record) =>
          [record.caseId, record.procInstId, record.parallelTime].filter(Boolean).join('-')
        }
        size={"small"}
        columns={columns}
        request={async (params) => {
          const page = await queryParallelRecords({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              contractNo: params.contractNo,
            },
          });

          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
        search={{ labelWidth: 90 }}
        options={{ reload: true, density: true, setting: true }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
        scroll={{ x: 1500 }}
      />
    </PageContainer>
  );
};

export default ParallelRecordsPage;
