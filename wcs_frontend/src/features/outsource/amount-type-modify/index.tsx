import {
  getAmountTypeModifyInit,
  queryAmountTypeModifyList,
  submitAmountTypeModify,
} from '@/features/outsource/amount-type-modify/api';
import {
  amountTypeModifyFields,
  buildAmountTypeModifyColumns,
  type AmountTypeModifyFieldConfig,
  type AmountTypeModifyOperator,
  initialOperatorValues,
} from '@/features/outsource/amount-type-modify/config';
import type {
  AmountTypeModifyFilters,
  AmountTypeModifyInit,
  AmountTypeModifyRecord,
  OptionItem,
} from '@/features/outsource/amount-type-modify/types';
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
import type { Dayjs } from 'dayjs';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type SelectScope = 'PAGE' | 'ALL' | 'NONE';

type QueryFormValues = Partial<AmountTypeModifyFilters> & {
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

const toSelectOptions = (items?: OptionItem[]) =>
  (items ?? []).map((item) => ({
    label: item.label ?? item.value,
    value: item.value,
  }));

/** 清理空值；退案日期范围拆成 dueDate1/dueDate2。 */
const cleanPayload = (values: QueryFormValues): AmountTypeModifyFilters => {
  const { dueDateRange, ...rest } = values;
  const payload: AmountTypeModifyFilters = {};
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
 * 外包金额类型修改页。
 * 流程：筛选在案外包案件 → 本页/全部勾选 → 选择目标委外金额类型 → 批量确认修改。
 * 页面布局对齐外包案件转派（queryBand + 展开条件 + ProTable toolbar）。
 */
const AmountTypeModifyPage: React.FC = () => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const { styles } = useStyles();
  const [form] = Form.useForm<QueryFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const latestFiltersRef = useRef<AmountTypeModifyFilters>({});
  const pageRowsRef = useRef<AmountTypeModifyRecord[]>([]);

  const [initData, setInitData] = useState<AmountTypeModifyInit | null>(null);
  const [initLoading, setInitLoading] = useState(true);
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [queried, setQueried] = useState(false);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectScope, setSelectScope] = useState<SelectScope>('NONE');
  const [targetPlacType, setTargetPlacType] = useState<string>();
  const [submitting, setSubmitting] = useState(false);
  const autoQueriedRef = useRef(false);

  /** 执行查询；可传入已知区域，避免 Select options 未就绪时表单值丢失。 */
  const runSearch = async (preset?: Partial<QueryFormValues>) => {
    const values = {
      ...form.getFieldsValue(),
      ...preset,
    };
    if (preset?.regionCode === undefined) {
      await form.validateFields(['regionCode']);
    }
    const filters = cleanPayload({
      ...initialOperatorValues,
      ...values,
    });
    if (!filters.regionCode) {
      message.warning(t('区域代码不能为空，请确认已分配专员处理区域！'));
      return;
    }
    form.setFieldsValue({ regionCode: filters.regionCode });
    latestFiltersRef.current = {
      ...filters,
      orderSort: filters.orderSort || 'ASC',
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
    let cancelled = false;
    (async () => {
      setInitLoading(true);
      try {
        const data = await getAmountTypeModifyInit();
        if (cancelled) {
          return;
        }
        setInitData(data);
        setTargetPlacType(data.placTypes[0]?.value);
      } catch (error) {
        if (!cancelled) {
          message.error(
            error instanceof Error ? error.message : t('初始化失败'),
          );
        }
      } finally {
        if (!cancelled) {
          setInitLoading(false);
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [message, t]);

  // 等 init 结束、区域下拉 options 渲染后再写默认值并自动查询，避免空 Select 冲掉 regionCode
  useEffect(() => {
    if (initLoading || !initData || autoQueriedRef.current) {
      return;
    }
    const firstRegion = initData.regions?.[0]?.value;
    const orderSort = initData.orderSorts?.[0]?.value || 'ASC';
    form.setFieldsValue({
      ...initialOperatorValues,
      regionCode: firstRegion,
      orderSort,
    });
    if (!firstRegion) {
      return;
    }
    autoQueriedRef.current = true;
    void runSearch({ regionCode: firstRegion, orderSort });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [initLoading, initData, form]);

  const visibleFields = useMemo(
    () =>
      amountTypeModifyFields.filter(
        (field) => advancedOpen || !field.advanced,
      ),
    [advancedOpen],
  );

  const columns = useMemo(() => buildAmountTypeModifyColumns(t), [t]);

  const getOptionList = (group?: AmountTypeModifyFieldConfig['optionGroup']) => {
    if (!initData || !group) {
      return [];
    }
    return initData[group] ?? [];
  };

  const refreshSelectionByScope = (scope: SelectScope) => {
    if (scope === 'NONE') {
      setSelectedRowKeys([]);
      return;
    }
    if (scope === 'ALL') {
      setSelectedRowKeys(pageRowsRef.current.map((item) => item.caseId));
    }
  };

  useEffect(() => {
    refreshSelectionByScope(selectScope);
  }, [selectScope]);

  const renderFieldInput = (field: AmountTypeModifyFieldConfig) => {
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
        <Select<AmountTypeModifyOperator>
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

  const renderQueryField = (field: AmountTypeModifyFieldConfig) => (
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
    const firstRegion = initData?.regions?.[0]?.value;
    const orderSort = initData?.orderSorts?.[0]?.value || 'ASC';
    form.resetFields();
    form.setFieldsValue({
      ...initialOperatorValues,
      regionCode: firstRegion,
      orderSort,
    });
    setSelectedRowKeys([]);
    setSelectScope('NONE');
    void runSearch({ regionCode: firstRegion, orderSort });
  };

  const ensureSelection = () => {
    if (selectScope === 'NONE' || selectedRowKeys.length === 0) {
      message.warning(t('请选择需要处理的案件'));
      return false;
    }
    if (!targetPlacType) {
      message.warning(t('请选择委外金额类型'));
      return false;
    }
    return true;
  };

  const runModify = async () => {
    if (!ensureSelection()) {
      return;
    }
    if (!latestFiltersRef.current.regionCode) {
      message.warning(t('请先查询后再修改'));
      return;
    }
    const isAll = selectScope === 'ALL';
    modal.confirm({
      title: isAll
        ? t('确认修改当前查询结果全部案件的委外金额类型吗')
        : t('确认修改选中案件的委外金额类型吗'),
      content: isAll
        ? t('系统将按当前筛选条件处理全部命中记录。')
        : undefined,
      onOk: async () => {
        setSubmitting(true);
        try {
          const result = await submitAmountTypeModify({
            caseIds:
              selectScope === 'PAGE'
                ? selectedRowKeys.map(String)
                : undefined,
            selectScope: isAll ? 'ALL' : 'PAGE',
            placType: targetPlacType!,
            filters: latestFiltersRef.current,
          });
          message.success(`${t('金额类型修改成功')}：${result.updatedCount}`);
          setSelectScope('NONE');
          actionRef.current?.reload();
        } finally {
          setSubmitting(false);
        }
      },
    });
  };

  return (
    <PageContainer
      title={t('外包金额类型修改')}
      subTitle={t('查询在案外包案件并批量修改委外金额类型。')}
      loading={initLoading}
    >
      <div className={styles.queryBand}>
        <Form<QueryFormValues>
          form={form}
          layout="horizontal"
          initialValues={{ ...initialOperatorValues, orderSort: 'ASC' }}
        >
          <Row gutter={12}>
            {visibleFields.map(renderQueryField)}
            {advancedOpen ? (
              <>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('用户')}>
                    <Input value={initData?.userId} disabled />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('岗位')}>
                    <Input value={initData?.positionId} disabled />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('排序方向')} name="orderSort">
                    <Select
                      options={
                        initData?.orderSorts?.length
                          ? toSelectOptions(initData.orderSorts)
                          : [
                              { label: t('升序'), value: 'ASC' },
                              { label: t('降序'), value: 'DESC' },
                            ]
                      }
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

      <ProTable<AmountTypeModifyRecord>
        actionRef={actionRef}
        rowKey="caseId"
        size="small"
        search={false}
        options={false}
        columns={columns}
        scroll={{ x: 1700 }}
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
            key="placType"
            style={{ minWidth: 180 }}
            allowClear
            showSearch
            optionFilterProp="label"
            placeholder={t('请选择委外金额类型')}
            value={targetPlacType}
            onChange={setTargetPlacType}
            options={toSelectOptions(initData?.placTypes)}
          />,
          <Button
            key="modify"
            type="primary"
            loading={submitting}
            onClick={() => void runModify()}
          >
            {t('确定')}
          </Button>,
        ]}
        headerTitle={
          <Typography.Text type="secondary">
            {selectScope === 'ALL'
              ? t(
                  '当前操作范围为全部查询结果，执行时将按当前筛选条件处理全部命中记录。',
                )
              : t('当前操作范围为勾选记录。')}
          </Typography.Text>
        }
        request={async (params) => {
          if (!queried || !latestFiltersRef.current.regionCode) {
            return { data: [], success: true, total: 0 };
          }
          const page = await queryAmountTypeModifyList({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 20,
            filters: latestFiltersRef.current,
          });
          pageRowsRef.current = page.list;
          if (selectScope === 'ALL') {
            setSelectedRowKeys(page.list.map((item) => item.caseId));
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

export default AmountTypeModifyPage;
