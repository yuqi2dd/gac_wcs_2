import { type ProColumns, ProTable } from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getApproveProgressTab } from '@/features/tab-page/approveProgress/api';
import type {
  ApproveProgressRow,
  ApproveProgressTabDto,
} from '@/features/tab-page/approveProgress/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { Card, Empty, Skeleton } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const DEFAULT_PAGE_SIZE = 7;

const renderText: ProColumns<ApproveProgressRow>['render'] = (dom) => {
  if (dom === undefined || dom === null || dom === '') {
    return '-';
  }
  return String(dom);
};

const ApproveProgressTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [data, setData] = useState<ApproveProgressTabDto>();
  const [loading, setLoading] = useState(false);

  const load = async (page = 1, size = DEFAULT_PAGE_SIZE) => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    try {
      const result = await getApproveProgressTab(detail.caseId, page, size);
      setData(result);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    void load(1, DEFAULT_PAGE_SIZE);
  }, [detail.caseId]);

  const columns = useMemo<ProColumns<ApproveProgressRow>[]>(
    () => [
      { title: t('当事人'), dataIndex: 'borrowerName', width: 140, render: renderText },
      { title: t('合同号'), dataIndex: 'contractNo', width: 140, render: renderText },
      { title: t('类型'), dataIndex: 'nodeName', width: 140, render: renderText },
      { title: t('申请提交人'), dataIndex: 'applyMan', width: 140, render: renderText },
      { title: t('申请时间'), dataIndex: 'createDate', width: 180, render: renderText },
      { title: t('申请内容'), dataIndex: 'title', width: 260, render: renderText },
      { title: t('审批状态'), dataIndex: 'status', width: 120, render: renderText },
      { title: t('审批人'), dataIndex: 'currentUser', width: 140, render: renderText },
      { title: t('审批时间'), dataIndex: 'lastApproveDate', width: 180, render: renderText },
      { title: t('审批意见'), dataIndex: 'instResult', width: 120, render: renderText },
    ],
    [t],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载审批进度。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 6 }} />;
  }

  return (
    <div className={styles.root}>
      <Card title={t('审批进度')} size="small">
        <ProTable<ApproveProgressRow>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) =>
            `${record.contractNo}-${record.nodeName}-${record.createDate}-${index}`
          }
          loading={loading}
          dataSource={data?.rows ?? []}
          locale={{ emptyText: t('暂无审批进度信息') }}
          pagination={{
            current: data?.page ?? 1,
            pageSize: data?.size ?? DEFAULT_PAGE_SIZE,
            total: data?.total ?? 0,
            showSizeChanger: false,
            onChange: (page, pageSize) => {
              void load(page, pageSize);
            },
          }}
          scroll={{ x: 1400 }}
          columns={columns}
        />
      </Card>
    </div>
  );
};

export default ApproveProgressTab;
