import {
  applyCaseDefer,
  checkCaseDefer,
  getCaseDeferOptions,
  preApplyCaseDefer,
  queryCaseDefer,
} from '@/features/outsource/case-defer/api';
import {
  buildCaseDeferColumns,
  type CaseDeferFieldConfig,
  caseDeferFields,
  initialOperatorValues,
} from '@/features/outsource/case-defer/config';
import type {
  CaseDeferOperator,
  CaseDeferOption,
  CaseDeferOptionsResponse,
  CaseDeferQueryRequest,
  CaseDeferRow,
  CaseDeferSelectionRequest,
} from '@/features/outsource/case-defer/types';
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
  Modal,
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

type QueryFormValues = Partial<CaseDeferQueryRequest> & {
  dueDateRange?: [Dayjs, Dayjs] | null;
};

type ApplyFormValues = {
  approver?: string;
  deferReason?: string;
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
  onWayRow: css`
    background: #fffbe6 !important;
  `,
}));

const toSelectOptions = (items?: CaseDeferOption[]) =>
  (items ?? []).map((item) => ({
    label: item.label ?? item.value,
    value: item.value,
  }));

/** 清理空值；退案日期范围拆成 dueDate1/dueDate2。 */
const cleanPayload = (values: QueryFormValues): CaseDeferQueryRequest => {
  const { dueDateRange, ...rest } = values;
  const payload: CaseDeferQueryRequest = {};
  Object.entries(rest).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    (payload as Record<string, unknown>)[key] = value;
  });
  if (dueDateRange?.[0]) {
    payload.dueDate1 = dueDateRange[0].format('YYYY-MM-DD');
    payload.dueDate1Operator = '>=';
  }
  if (dueDateRange?.[1]) {
    payload.dueDate2 = dueDateRange[1].format('YYYY-MM-DD');
    payload.dueDate2Operator = '<=';
  }
  return payload;
};

/**
 * 外包延案页面：查询可延案外包案件，选择后发起延案审批申请。
 * 页面布局对齐案件查询（queryBand + 展开条件 + ProTable toolbar）。
 */
const CaseDeferPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const { styles } = useStyles();
  const [form] = Form.useForm<QueryFormValues>();
  const [applyForm] = Form.useForm<ApplyFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);

  const [options, setOptions] = useState<CaseDeferOptionsResponse>();
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [queried, setQueried] = useState(false);
  const [lastQuery, setLastQuery] = useState<CaseDeferQueryRequest>({});
  const [selectMode, setSelectMode] = useState<'selected' | 'all'>('selected');
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [prolongDate, setProlongDate] = useState<Dayjs | null>(null);
  const [applyOpen, setApplyOpen] = useState(false);
  const [applyLoading, setApplyLoading] = useState(false);
  const [approvers, setApprovers] = useState<CaseDeferOption[]>([]);
  const [pendingCaseIds, setPendingCaseIds] = useState<string[]>([]);
  const [successTip, setSuccessTip] = useState('');
  const autoQueriedRef = useRef(false);

  const runSearch = async (preset?: Partial<QueryFormValues>) => {
    const values = {
      ...form.getFieldsValue(),
      ...preset,
    };
    if (preset?.regionCde === undefined) {
      await form.validateFields(['regionCde']);
    }
    const payload = cleanPayload({
      ...initialOperatorValues,
      ...values,
    });
    if (!payload.regionCde) {
      message.warning(t('区域代码不能为空，请确认已分配专员处理区域！'));
      return;
    }
    form.setFieldsValue({ regionCde: payload.regionCde });
    setLastQuery(payload);
    setQueried(true);
    setSelectedRowKeys([]);
    setSelectMode('selected');
    setSuccessTip('');
    actionRef.current?.reloadAndRest?.();
  };

  const handleSearch = async () => {
    await runSearch();
  };

  useEffect(() => {
    void (async () => {
      const response = await getCaseDeferOptions();
      setOptions(response);
    })();
  }, []);

  // 等区域下拉 options 就绪后再写默认值并自动查询
  useEffect(() => {
    if (!options || autoQueriedRef.current) {
      return;
    }
    const firstRegion = options.options?.cityRegionList?.[0]?.value;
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
    () => caseDeferFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const columns = useMemo(() => buildCaseDeferColumns(t), [t]);

  const optionMap = options?.options ?? {};

  const renderFieldInput = (field: CaseDeferFieldConfig) => {
    if (field.type === 'select') {
      return (
        <Select
          allowClear={!field.required}
          showSearch
          className={styles.fieldInput}
          placeholder={`${t('请选择')}${t(field.labelZh)}`}
          options={toSelectOptions(optionMap[field.optionGroup ?? ''])}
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
        <Select<CaseDeferOperator>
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

  const renderQueryField = (field: CaseDeferFieldConfig) => (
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
    const firstRegion = options?.options?.cityRegionList?.[0]?.value;
    form.resetFields();
    form.setFieldsValue({
      ...initialOperatorValues,
      regionCde: firstRegion,
    });
    setSelectedRowKeys([]);
    setSelectMode('selected');
    setSuccessTip('');
    void runSearch({ regionCde: firstRegion });
  };

  const buildSelectionPayload = (): CaseDeferSelectionRequest | null => {
    if (!prolongDate) {
      message.warning(t('延案日期不可为空'));
      return null;
    }
    if (!prolongDate.isAfter(dayjs(), 'day')) {
      message.warning(t('延案日期必须大于当前日期'));
      return null;
    }
    if (selectMode === 'selected' && selectedRowKeys.length === 0) {
      message.warning(t('请选择合同！'));
      return null;
    }
    if (!lastQuery.regionCde) {
      message.warning(t('请先查询后再申请延案'));
      return null;
    }
    return {
      selectMode,
      caseIds:
        selectMode === 'selected'
          ? selectedRowKeys.map((key) => String(key))
          : undefined,
      prolongDate: prolongDate.format('YYYY-MM-DD'),
      query: lastQuery,
    };
  };

  /** 校验通过后打开申请弹窗。 */
  const onDeferApply = async () => {
    const selection = buildSelectionPayload();
    if (!selection) {
      return;
    }
    try {
      const check = await checkCaseDefer(selection);
      if (!check.passed) {
        message.error(check.message || t('校验失败'));
        return;
      }
      const preApply = await preApplyCaseDefer(selection);
      setApprovers(preApply.approvers ?? []);
      setPendingCaseIds(preApply.caseIds ?? []);
      applyForm.resetFields();
      if (preApply.approvers?.[0]?.value) {
        applyForm.setFieldsValue({ approver: preApply.approvers[0].value });
      }
      setApplyOpen(true);
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('校验失败'));
    }
  };

  const onSubmitApply = async () => {
    const selection = buildSelectionPayload();
    if (!selection) {
      return;
    }
    try {
      const values = await applyForm.validateFields();
      setApplyLoading(true);
      const result = await applyCaseDefer({
        ...selection,
        caseIds: pendingCaseIds.length ? pendingCaseIds : selection.caseIds,
        approver: values.approver!,
        deferReason: values.deferReason,
      });
      setApplyOpen(false);
      setSelectedRowKeys([]);
      setSuccessTip(
        t('已成功申请延案') +
          (result.appliedCount ? `（${result.appliedCount}）` : ''),
      );
      message.success(t('已成功申请延案'));
      actionRef.current?.reload();
    } catch (error) {
      if (error instanceof Error) {
        message.error(error.message);
      }
    } finally {
      setApplyLoading(false);
    }
  };

  return (
    <PageContainer title={t('外包延案')}>
      <div className={styles.queryBand}>
        <Form<QueryFormValues>
          form={form}
          layout="horizontal"
          initialValues={initialOperatorValues}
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
                  <Form.Item label={t('设置排序字段')} name="orderBy">
                    <Select
                      allowClear
                      showSearch
                      optionFilterProp="label"
                      placeholder={t('请选择设置排序字段')}
                      options={toSelectOptions(options?.options?.orderFields)}
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item
                    label={t('排序方式')}
                    name="orderSort"
                    initialValue="asc"
                  >
                    <Select
                      options={toSelectOptions(options?.options?.orderSort)}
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

      <ProTable<CaseDeferRow>
        actionRef={actionRef}
        rowKey="caseId"
        size="small"
        search={false}
        options={false}
        columns={columns}
        scroll={{ x: 1500 }}
        pagination={{
          defaultPageSize: 20,
          showSizeChanger: true,
        }}
        rowSelection={{
          selectedRowKeys,
          onChange: (keys) => {
            setSelectMode('selected');
            setSelectedRowKeys(keys);
          },
          getCheckboxProps: (record) => ({
            disabled: !!record.onWay,
          }),
        }}
        rowClassName={(record) => (record.onWay ? styles.onWayRow : '')}
        toolBarRender={() => [
          <Radio.Group
            key="scope"
            value={selectMode}
            optionType="button"
            buttonStyle="solid"
            onChange={(event) => {
              const mode = event.target.value as 'selected' | 'all';
              setSelectMode(mode);
              if (mode === 'selected') {
                setSelectedRowKeys([]);
              }
            }}
          >
            <Radio.Button value="all">{t('查询结果全选')}</Radio.Button>
            <Radio.Button value="selected">{t('取消全选')}</Radio.Button>
          </Radio.Group>,
          <DatePicker
            key="prolongDate"
            value={prolongDate}
            onChange={setProlongDate}
            format="YYYY-MM-DD"
            placeholder={t('延案日期')}
          />,
          <Button
            key="defer"
            type="primary"
            onClick={() => void onDeferApply()}
          >
            {t('外包延案')}
          </Button>,
        ]}
        headerTitle={
          successTip ? (
            <Typography.Text type="danger">{successTip}</Typography.Text>
          ) : undefined
        }
        request={async (params) => {
          if (!queried || !lastQuery.regionCde) {
            return { data: [], success: true, total: 0 };
          }
          const response = await queryCaseDefer({
            ...lastQuery,
            page: params.current,
            size: params.pageSize,
          });
          return {
            data: response.list ?? [],
            success: true,
            total: response.total ?? 0,
          };
        }}
      />

      <Modal
        title={t('外包延案申请')}
        open={applyOpen}
        onCancel={() => setApplyOpen(false)}
        onOk={() => void onSubmitApply()}
        confirmLoading={applyLoading}
        destroyOnHidden
      >
        <Form form={applyForm} layout="vertical">
          <Form.Item label={t('延案日期')}>
            <Input value={prolongDate?.format('YYYY-MM-DD')} disabled />
          </Form.Item>
          <Form.Item
            label={t('复核人')}
            name="approver"
            rules={[{ required: true, message: t('复核人不可为空') }]}
          >
            <Select
              showSearch
              optionFilterProp="label"
              options={toSelectOptions(approvers)}
            />
          </Form.Item>
          <Form.Item
            label={t('备注')}
            name="deferReason"
            rules={[{ max: 500, message: t('备注不能超过500个字符') }]}
          >
            <Input.TextArea rows={4} maxLength={500} showCount />
          </Form.Item>
          <Form.Item label={t('已选案件数')}>
            <Input
              value={String(
                selectMode === 'all'
                  ? pendingCaseIds.length || t('全部结果')
                  : pendingCaseIds.length || selectedRowKeys.length,
              )}
              disabled
            />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default CaseDeferPage;
