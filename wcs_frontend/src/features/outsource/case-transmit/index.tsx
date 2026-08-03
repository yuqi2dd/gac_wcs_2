import {
  checkCaseTransmit,
  getCaseTransmitOptions,
  queryCaseTransmitList,
  submitCaseTransmit,
} from '@/features/outsource/case-transmit/api';
import {
  buildCaseTransmitColumns,
  type CaseTransmitFieldConfig,
  type CaseTransmitOperator,
  caseTransmitFields,
  initialOperatorValues,
} from '@/features/outsource/case-transmit/config';
import type {
  CaseTransmitFilters,
  CaseTransmitOption,
  CaseTransmitOptions,
  CaseTransmitRecord,
} from '@/features/outsource/case-transmit/types';
import {
  ReloadOutlined,
  SearchOutlined,
  UpOutlined,
} from '@ant-design/icons';
import type { ActionType } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import {
  App,
  Button,
  Col,
  DatePicker,
  Form,
  Input,
  Radio,
  Row,
  Select,
  Space,
  Typography,
} from 'antd';
import { createStyles } from 'antd-style';
import dayjs, { type Dayjs } from 'dayjs';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type SelectScope = 'PAGE' | 'ALL' | 'NONE';

type QueryFormValues = Partial<CaseTransmitFilters> & {
  dueDateRange?: [Dayjs, Dayjs] | null;
};

const useStyles = createStyles(({ token, css }) => ({
  queryBand: css`
    margin-block-end: ${token.marginMD}px;
    padding: ${token.paddingMD}px ${token.paddingLG}px ${token.paddingSM}px;
    background: ${token.colorBgContainer};
    border: 1px solid ${token.colorBorderSecondary};
    border-radius: ${token.borderRadius}px;
  `,
  fieldInput: css`
    width: 100%;
  `,
  operatorSelect: css`
    width: 74px;
  `,
  actionRow: css`
    display: flex;
    justify-content: space-between;
    gap: ${token.marginSM}px;
    flex-wrap: wrap;
  `,
}));

const toSelectOptions = (items?: CaseTransmitOption[]) =>
  (items ?? []).map((item) => ({
    label: item.label ?? item.value,
    value: item.value,
  }));

/** 清理空值；退案日期范围拆成 dueDate1/dueDate2。 */
const cleanPayload = (values: QueryFormValues): CaseTransmitFilters => {
  const { dueDateRange, ...rest } = values;
  const payload: CaseTransmitFilters = {};
  Object.entries(rest).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    (payload as Record<string, unknown>)[key] = value;
  });
  if (dueDateRange?.[0]) {
    payload.dueDate1 = dueDateRange[0].format('YYYY-MM-DD');
    payload.dueDate1Op = '>=';
  }
  if (dueDateRange?.[1]) {
    payload.dueDate2 = dueDateRange[1].format('YYYY-MM-DD');
    payload.dueDate2Op = '<=';
  }
  return payload;
};

/**
 * 外包案件转派页：查询活动外包案并批量转派到目标队列/外包公司。
 * 页面布局对齐案件查询（queryBand + 展开条件 + ProTable toolbar）。
 */
const CaseTransmitPage: React.FC = () => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const { styles } = useStyles();
  const [form] = Form.useForm<QueryFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const latestFiltersRef = useRef<CaseTransmitFilters>({});
  const pageRowsRef = useRef<CaseTransmitRecord[]>([]);

  const [options, setOptions] = useState<CaseTransmitOptions | null>(null);
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [queried, setQueried] = useState(false);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectScope, setSelectScope] = useState<SelectScope>('NONE');
  const [taskTypeId, setTaskTypeId] = useState<string>();
  const [agentPosition, setAgentPosition] = useState<string>();
  const [submitting, setSubmitting] = useState(false);
  const autoQueriedRef = useRef(false);

  const runSearch = async (preset?: Partial<QueryFormValues>) => {
    const values = {
      ...form.getFieldsValue(),
      ...preset,
    };
    if (preset?.regionCde === undefined) {
      await form.validateFields(['regionCde']);
    }
    const filters = cleanPayload({
      ...initialOperatorValues,
      ...values,
    });
    if (!filters.regionCde) {
      message.warning(t('区域代码不能为空，请确认已分配专员处理区域！'));
      return;
    }
    form.setFieldsValue({ regionCde: filters.regionCde });
    latestFiltersRef.current = {
      ...filters,
      orderBy: 'OutsourceCase.dueDate',
      orderSort: filters.orderSort || 'A',
      regionCdeOp: filters.regionCdeOp || '=',
      agentIdOp: filters.agentIdOp || '=',
      taskCategoryIdOp: filters.taskCategoryIdOp || '=',
    };
    setQueried(true);
    setSelectedRowKeys([]);
    setSelectScope('NONE');
    actionRef.current?.reloadAndRest?.();
  };

  const handleSearch = async () => {
    await runSearch();
  };

  useEffect(() => {
    void getCaseTransmitOptions()
      .then((data) => {
        setOptions(data);
      })
      .catch(() => message.error(t('加载选项失败')));
  }, [message, t]);

  // 等区域下拉 options 就绪后再写默认值并自动查询
  useEffect(() => {
    if (!options || autoQueriedRef.current) {
      return;
    }
    const firstRegion = options.regions?.[0]?.value;
    form.setFieldsValue({
      ...initialOperatorValues,
      regionCde: firstRegion,
    });
    if (!firstRegion) {
      return;
    }
    autoQueriedRef.current = true;
    void runSearch({ regionCde: firstRegion });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [options, form]);

  const visibleFields = useMemo(
    () => caseTransmitFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const columns = useMemo(() => buildCaseTransmitColumns(t), [t]);

  const getOptionList = (group?: CaseTransmitFieldConfig['optionGroup']) => {
    if (!options || !group) {
      return [];
    }
    return options[group] ?? [];
  };

  const refreshSelectionByScope = (scope: SelectScope) => {
    if (scope === 'NONE') {
      setSelectedRowKeys([]);
      return;
    }
    if (scope === 'ALL') {
      setSelectedRowKeys(pageRowsRef.current.map((item) => item.taskId));
    }
  };

  useEffect(() => {
    refreshSelectionByScope(selectScope);
  }, [selectScope]);

  const renderFieldInput = (field: CaseTransmitFieldConfig) => {
    if (field.type === 'select') {
      return (
        <Select
          allowClear={!field.required}
          showSearch
          className={styles.fieldInput}
          placeholder={`${t('请选择')}${t(field.labelZh)}`}
          options={toSelectOptions(getOptionList(field.optionGroup))}
          optionFilterProp="label"
        />
      );
    }

    if (field.type === 'dateRange') {
      return (
        <DatePicker.RangePicker
          allowClear
          className={styles.fieldInput}
          format="YYYY-MM-DD"
          placeholder={[t('开始日期'), t('结束日期')]}
        />
      );
    }

    const addonBefore = field.operatorName ? (
      <Form.Item name={field.operatorName} noStyle>
        <Select<CaseTransmitOperator>
          className={styles.operatorSelect}
          options={(field.operators ?? ['=']).map((operator) => ({
            label: operator,
            value: operator,
          }))}
        />
      </Form.Item>
    ) : undefined;

    return (
      <Input
        allowClear
        className={styles.fieldInput}
        addonBefore={addonBefore}
        placeholder={`${t('请输入')}${t(field.labelZh)}`}
      />
    );
  };

  const renderQueryField = (field: CaseTransmitFieldConfig) => (
    <Col
      key={field.name}
      xs={24}
      sm={12}
      lg={field.type === 'dateRange' ? 12 : 8}
      xl={field.type === 'dateRange' ? 8 : 6}
    >
      <Form.Item
        name={field.name}
        label={t(field.labelZh)}
        rules={
          field.required
            ? [
                {
                  required: true,
                  message: t('区域代码不能为空，请确认已分配专员处理区域！'),
                },
              ]
            : undefined
        }
      >
        {renderFieldInput(field)}
      </Form.Item>
    </Col>
  );

  const handleReset = () => {
    const firstRegion = options?.regions?.[0]?.value;
    form.resetFields();
    form.setFieldsValue({
      ...initialOperatorValues,
      regionCde: firstRegion,
      orderSort: 'A',
    });
    setSelectedRowKeys([]);
    setSelectScope('NONE');
    void runSearch({ regionCde: firstRegion, orderSort: 'A' });
  };

  const ensureSelection = () => {
    if (selectScope === 'NONE' || selectedRowKeys.length === 0) {
      message.warning(t('请选择需要转派的任务'));
      return false;
    }
    return true;
  };

  const runTransmit = async () => {
    if (!ensureSelection()) {
      return;
    }
    if (!taskTypeId) {
      message.warning(`${t('目标外包队列')}${t('不可为空')}`);
      return;
    }
    if (!agentPosition) {
      message.warning(`${t('目标外包公司')}${t('不可为空')}`);
      return;
    }
    if (!latestFiltersRef.current.regionCde) {
      message.warning(t('请先查询后再转派'));
      return;
    }

    const payload = {
      taskIds: selectScope === 'PAGE' ? selectedRowKeys.map(String) : undefined,
      selectScope: (selectScope === 'ALL' ? 'ALL' : 'PAGE') as 'PAGE' | 'ALL',
      filters: latestFiltersRef.current,
      taskTypeId,
      agentPosition,
    };

    setSubmitting(true);
    try {
      const check = await checkCaseTransmit(payload);
      if (!check.passed) {
        message.error(check.message);
        return;
      }

      const doSubmit = async () => {
        const result = await submitCaseTransmit(payload);
        message.success(`${t('转派成功')}：${result.transmitCount}`);
        setSelectScope('NONE');
        actionRef.current?.reload();
      };

      if (selectScope === 'ALL') {
        modal.confirm({
          title: t('确认转派当前查询结果全部任务吗'),
          content: t('系统将按当前筛选条件处理全部命中记录。'),
          onOk: doSubmit,
        });
        return;
      }
      await doSubmit();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <PageContainer
      title={t('外包案件转派')}
      subTitle={t('查询活动外包案件并批量转派到目标外包队列与外包公司。')}
    >
      <div className={styles.queryBand}>
        <Form<QueryFormValues>
          form={form}
          layout="horizontal"
          initialValues={{ ...initialOperatorValues, orderSort: 'A' }}
        >
          <Row gutter={12}>
            {visibleFields.map(renderQueryField)}
            {advancedOpen ? (
              <>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('用户')}>
                    <Input value={options?.userId} disabled />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('岗位')}>
                    <Input value={options?.positionId} disabled />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('排序')} name="orderSort">
                    <Select
                      options={[
                        { label: t('升序'), value: 'A' },
                        { label: t('降序'), value: 'D' },
                      ]}
                    />
                  </Form.Item>
                </Col>
              </>
            ) : null}
          </Row>
          <div className={styles.actionRow}>
            <Space>
              <Button
                type="primary"
                icon={<SearchOutlined />}
                onClick={() => void handleSearch()}
              >
                {t('查询')}
              </Button>
              <Button icon={<ReloadOutlined />} onClick={handleReset}>
                {t('重置')}
              </Button>
            </Space>
            <Button
              type="link"
              icon={<UpOutlined rotate={advancedOpen ? 0 : 180} />}
              onClick={() => setAdvancedOpen((open) => !open)}
            >
              {advancedOpen ? t('收起更多条件') : t('展开更多条件')}
            </Button>
          </div>
        </Form>
      </div>

      <ProTable<CaseTransmitRecord>
        actionRef={actionRef}
        rowKey="taskId"
        size="small"
        search={false}
        options={false}
        columns={columns}
        scroll={{ x: 1600 }}
        pagination={{
          defaultPageSize: 20,
          showSizeChanger: true,
        }}
        tableAlertRender={false}
        rowSelection={{
          selectedRowKeys,
          onChange: (keys) => {
            setSelectedRowKeys(keys);
            setSelectScope(keys.length > 0 ? 'PAGE' : 'NONE');
          },
        }}
        toolBarRender={() => [
          <Radio.Group
            key="scope"
            value={
              selectScope === 'ALL' || selectScope === 'NONE'
                ? selectScope
                : undefined
            }
            optionType="button"
            buttonStyle="solid"
            onChange={(event) =>
              setSelectScope(event.target.value as SelectScope)
            }
          >
            <Radio.Button value="ALL">{t('查询结果全选')}</Radio.Button>
            <Radio.Button value="NONE">{t('取消全选')}</Radio.Button>
          </Radio.Group>,
          <Select
            key="taskType"
            style={{ width: 180 }}
            allowClear
            showSearch
            optionFilterProp="label"
            placeholder={t('目标外包队列')}
            value={taskTypeId}
            onChange={setTaskTypeId}
            options={toSelectOptions(options?.transmitTaskTypes)}
          />,
          <Select
            key="agent"
            style={{ width: 200 }}
            allowClear
            showSearch
            optionFilterProp="label"
            placeholder={t('目标外包公司')}
            value={agentPosition}
            onChange={setAgentPosition}
            options={toSelectOptions(options?.transmitAgents)}
          />,
          <Button
            key="transmit"
            type="primary"
            loading={submitting}
            onClick={() => void runTransmit()}
          >
            {t('转派')}
          </Button>,
        ]}
        headerTitle={
          <Typography.Text type="secondary">
            {selectScope === 'ALL'
              ? t('当前操作范围为全部查询结果，执行时将按当前筛选条件处理全部命中记录。')
              : t('当前操作范围为勾选记录。')}
          </Typography.Text>
        }
        request={async (params) => {
          if (!queried || !latestFiltersRef.current.regionCde) {
            return { data: [], success: true, total: 0 };
          }
          const page = await queryCaseTransmitList({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 20,
            filters: latestFiltersRef.current,
          });
          pageRowsRef.current = page.list;
          if (selectScope === 'ALL') {
            setSelectedRowKeys(page.list.map((item) => item.taskId));
          }
          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
      />
    </PageContainer>
  );
};

export default CaseTransmitPage;
