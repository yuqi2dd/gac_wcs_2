import {
  cancelTaskReassign,
  getTaskReassignAssignees,
  queryTaskReassignList,
  submitTaskReassign,
} from '@/features/case-manager/task-reassign/api';
import type {
  TaskReassignAssigneeOption,
  TaskReassignFilters,
  TaskReassignRecord,
} from '@/features/case-manager/task-reassign/types';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { App, Button, Form, Modal, Radio, Select, Space, Typography } from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type SelectScope = 'PAGE' | 'ALL' | 'NONE';

const DEFAULT_CASE_TYPE = 'OUTSR_COLL';

const TaskReassignPage: React.FC = () => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const latestFiltersRef = useRef<TaskReassignFilters>({ caseType: DEFAULT_CASE_TYPE });
  const pageRowsRef = useRef<TaskReassignRecord[]>([]);

  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectScope, setSelectScope] = useState<SelectScope>('NONE');
  const [assigneeOptions, setAssigneeOptions] = useState<TaskReassignAssigneeOption[]>([]);
  const [assigneeLoading, setAssigneeLoading] = useState(false);
  const [reassignOpen, setReassignOpen] = useState(false);
  const [reassignForm] = Form.useForm<{ targetPsUserId: string }>();

  const refreshSelectionByScope = (scope: SelectScope) => {
    if (scope === 'NONE') {
      setSelectedRowKeys([]);
      return;
    }
    setSelectedRowKeys(pageRowsRef.current.map((item) => item.taskId));
  };

  useEffect(() => {
    refreshSelectionByScope(selectScope);
  }, [selectScope]);

  const openReassignModal = async () => {
    if (selectScope === 'NONE' || selectedRowKeys.length === 0) {
      message.warning(t('请选择需要处理的任务'));
      return;
    }
    setAssigneeLoading(true);
    try {
      const options = await getTaskReassignAssignees(
        latestFiltersRef.current.caseType || DEFAULT_CASE_TYPE,
      );
      setAssigneeOptions(options);
      setReassignOpen(true);
    } finally {
      setAssigneeLoading(false);
    }
  };

  const handleScopeChange = (nextScope: SelectScope) => {
    setSelectScope(nextScope);
  };

  const buildFilters = (params: Partial<TaskReassignFilters>) => ({
    caseType: params.caseType || DEFAULT_CASE_TYPE,
    bpName: params.bpName || undefined,
    province: params.province || undefined,
    city: params.city || undefined,
    region: params.region || undefined,
    taskUser: params.taskUser || undefined,
    psName: params.psName || undefined,
    overdueDaysStart: params.overdueDaysStart || undefined,
    overdueDaysEnd: params.overdueDaysEnd || undefined,
    overdueAmountStart: params.overdueAmountStart || undefined,
    overdueAmountEnd: params.overdueAmountEnd || undefined,
    lastActionCode: params.lastActionCode || undefined,
    contractNo: params.contractNo || undefined,
  });

  const ensureSelection = () => {
    if (selectScope === 'NONE' || selectedRowKeys.length === 0) {
      message.warning(t('请选择需要处理的任务'));
      return false;
    }
    return true;
  };

  const runCancel = async () => {
    if (!ensureSelection()) {
      return;
    }
    const isAll = selectScope === 'ALL';
    modal.confirm({
      title: isAll ? t('确认取消当前查询结果全部任务的跟进专员吗') : t('确认取消选中任务的跟进专员吗'),
      content: isAll ? t('系统将按当前筛选条件处理全部命中记录。') : undefined,
      onOk: async () => {
        const result = await cancelTaskReassign({
          taskIds: selectScope === 'PAGE' ? selectedRowKeys.map(String) : undefined,
          selectScope: isAll ? 'ALL' : 'PAGE',
          filters: latestFiltersRef.current,
        });
        message.success(`${t('取消重分配成功')}：${result.updatedCount}`);
        setSelectScope('NONE');
        actionRef.current?.reload();
      },
    });
  };

  const columns = useMemo<ProColumns<TaskReassignRecord>[]>(
    () => [
      {
        title: t('案件类型'),
        dataIndex: 'caseType',
        hideInTable: true,
        initialValue: DEFAULT_CASE_TYPE,
        valueType: 'select',
        valueEnum: {
          OUTSR_COLL: { text: t('外包') },
          LITIG_COLL: { text: t('诉讼') },
        },
      },
      { title: t('当事人'), dataIndex: 'bpName', hideInTable: true },
      { title: t('省份'), dataIndex: 'province', hideInTable: true },
      { title: t('城市'), dataIndex: 'city', hideInTable: true },
      { title: t('区域'), dataIndex: 'region', hideInTable: true },
      { title: t('处理人/处理岗位'), dataIndex: 'taskUser', hideInTable: true },
      { title: t('专员'), dataIndex: 'psName', hideInTable: true },
      { title: t('逾期天数从'), dataIndex: 'overdueDaysStart', hideInTable: true },
      { title: t('逾期天数到'), dataIndex: 'overdueDaysEnd', hideInTable: true },
      { title: t('逾期金额从'), dataIndex: 'overdueAmountStart', hideInTable: true },
      { title: t('逾期金额到'), dataIndex: 'overdueAmountEnd', hideInTable: true },
      { title: t('最近动作代码'), dataIndex: 'lastActionCode', hideInTable: true },
      { title: t('合同号'), dataIndex: 'contractNo', hideInTable: true },
      {
        title: t('当事人'),
        dataIndex: 'businessPartnerName',
        search: false,
        width: 140,
        ellipsis: true,
      },
      {
        title: t('逾期天数'),
        dataIndex: 'overdueDays',
        search: false,
        width: 100,
      },
      {
        title: t('逾期金额'),
        dataIndex: 'totalOverdueAmount',
        search: false,
        width: 120,
      },
      {
        title: t('合同号'),
        dataIndex: 'contractNo',
        search: false,
        width: 140,
        ellipsis: true,
      },
      {
        title: t('队列名称'),
        dataIndex: 'taskCategoryName',
        search: false,
        width: 140,
        ellipsis: true,
      },
      {
        title: t('省份'),
        dataIndex: 'stateName',
        search: false,
        width: 120,
      },
      {
        title: t('城市'),
        dataIndex: 'cityName',
        search: false,
        width: 120,
      },
      {
        title: t('区域'),
        dataIndex: 'regionName',
        search: false,
        width: 120,
      },
      {
        title: t('处理人/处理岗位'),
        dataIndex: 'taskUserOrPositionName',
        search: false,
        width: 180,
        ellipsis: true,
      },
      {
        title: t('最近动作代码'),
        dataIndex: 'lastCollectionCode',
        search: false,
        width: 120,
      },
      {
        title: t('跟进专员'),
        dataIndex: 'followUpPsName',
        search: false,
        width: 140,
        ellipsis: true,
      },
    ],
    [t],
  );

  return (
    <PageContainer
      title={t('任务跟进人重分配')}
      subTitle={t('按旧系统菜单能力迁移，支持筛选任务、批量重分配专员和批量取消重分配。')}
    >
      <ProTable<TaskReassignRecord, TaskReassignFilters>
        actionRef={actionRef}
        size={"small"}
        rowKey="taskId"
        columns={columns}
        request={async (params) => {
          const filters = buildFilters(params);
          latestFiltersRef.current = filters;
          const page = await queryTaskReassignList({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 100,
            filters,
          });
          pageRowsRef.current = page.list;
          if (selectScope !== 'NONE') {
            setSelectedRowKeys(page.list.map((item) => item.taskId));
          }
          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
        rowSelection={{
          selectedRowKeys,
          onChange: (keys) => {
            setSelectedRowKeys(keys);
            setSelectScope(keys.length > 0 ? 'PAGE' : 'NONE');
          },
        }}
        search={{ labelWidth: 110, defaultCollapsed: false }}
        options={{ reload: true, density: true, setting: true }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
        scroll={{ x: 1500 }}
        tableAlertRender={false}
        toolbar={{
          actions: [
            <Radio.Group
              key="scope"
              value={selectScope}
              onChange={(event) => handleScopeChange(event.target.value as SelectScope)}
              optionType="button"
              buttonStyle="solid"
              options={[
                { label: t('本页全选'), value: 'PAGE' },
                { label: t('查询结果全选'), value: 'ALL' },
                { label: t('取消全选'), value: 'NONE' },
              ]}
            />,
            <Button
              key="reassign"
              type="primary"
              loading={assigneeLoading}
              onClick={openReassignModal}
            >
              {t('重分配')}
            </Button>,
            <Button key="cancel" onClick={runCancel}>
              {t('取消重分配')}
            </Button>,
          ],
        }}
      />

      <Typography.Paragraph type="secondary">
        {selectScope === 'ALL'
          ? t('当前操作范围为全部查询结果，执行时将按当前筛选条件处理全部命中记录。')
          : t('当前操作范围为本页勾选记录。')}
      </Typography.Paragraph>

      <Modal
        title={t('任务跟进人重分配')}
        open={reassignOpen}
        onCancel={() => {
          setReassignOpen(false);
          reassignForm.resetFields();
        }}
        onOk={() => reassignForm.submit()}
        destroyOnClose
      >
        <Form
          form={reassignForm}
          layout="vertical"
          onFinish={async (values) => {
            const isAll = selectScope === 'ALL';
            const submit = async () => {
              const result = await submitTaskReassign({
                taskIds: selectScope === 'PAGE' ? selectedRowKeys.map(String) : undefined,
                selectScope: isAll ? 'ALL' : 'PAGE',
                filters: latestFiltersRef.current,
                targetPsUserId: values.targetPsUserId,
              });
              message.success(`${t('任务重分配成功')}：${result.updatedCount}`);
              setReassignOpen(false);
              reassignForm.resetFields();
              setSelectScope('NONE');
              actionRef.current?.reload();
            };
            if (isAll) {
              modal.confirm({
                title: t('确认重分配当前查询结果全部任务吗'),
                content: t('系统将按当前筛选条件处理全部命中记录。'),
                onOk: submit,
              });
              return;
            }
            await submit();
          }}
        >
          <Form.Item
            label={t('目标专员')}
            name="targetPsUserId"
            rules={[{ required: true, message: t('请选择目标专员') }]}
          >
            <Select
              showSearch
              optionFilterProp="label"
              placeholder={t('请选择目标专员')}
              options={assigneeOptions}
            />
          </Form.Item>
          <Space>
            <Button
              onClick={() => {
                setReassignOpen(false);
                reassignForm.resetFields();
              }}
            >
              {t('取消')}
            </Button>
            <Button type="primary" htmlType="submit">
              {t('确认分配')}
            </Button>
          </Space>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default TaskReassignPage;
