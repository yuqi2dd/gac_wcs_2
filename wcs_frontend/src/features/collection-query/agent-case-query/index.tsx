import {
  DownloadOutlined,
  ReloadOutlined,
  SearchOutlined,
  UpOutlined,
} from '@ant-design/icons';
import {
  type ActionType,
  PageContainer,
  ProTable,
} from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import {
  Button,
  Col,
  DatePicker,
  Form,
  Input,
  InputNumber,
  message,
  Row,
  Select,
  Space,
} from 'antd';
import type { SortOrder } from 'antd/es/table/interface';
import { createStyles } from 'antd-style';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { exportAgentCases, getAgentCaseQueryOptions, queryAgentCases } from './api';
import {
  type AgentCaseQueryFieldConfig,
  agentCaseQueryFields,
  buildAgentCaseQueryColumns,
  initialOperatorValues,
} from './config';
import type {
  AgentCaseQueryOperator,
  AgentCaseQueryOptionsResponse,
  AgentCaseQueryRequest,
  AgentCaseQueryRow,
} from './types';

type QueryFormValues = Partial<AgentCaseQueryRequest> & {
  /** 前端 range：[下限, 上限]，提交时映射 overdueDD / overdueDD1 */
  overdueDDRange?: [number | null | undefined, number | null | undefined];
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
  rangeInput: css`
    width: 100%;
  `,
  rangeNumber: css`
    width: 100%;
  `,
  rangeSeparator: css`
    display: inline-flex;
    align-items: center;
    padding-inline: ${token.paddingXXS}px;
    color: ${token.colorTextSecondary};
  `,
  actionRow: css`
    display: flex;
    justify-content: space-between;
    gap: ${token.marginSM}px;
    flex-wrap: wrap;
  `,
}));

const integerRule = {
  pattern: /^\d+$/,
  message: '请输入整数',
};

const moneyRule = {
  pattern: /^\d+(\.\d{1,2})?$/,
  message: '请输入金额，最多两位小数',
};

/** InputNumber range 端点：允许空，填写时必须为非负整数。 */
const integerRangeEndpointRule = {
  validator: async (_: unknown, value: unknown) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    if (typeof value === 'number' && Number.isInteger(value) && value >= 0) {
      return;
    }
    throw new Error('请输入整数');
  },
};

const toIntegerText = (value: unknown): string | undefined => {
  if (value === undefined || value === null || value === '') {
    return undefined;
  }
  return String(value);
};

/** 去掉空值，避免把空字符串带到后端条件里。 */
const cleanPayload = (values: QueryFormValues): AgentCaseQueryRequest => {
  const payload: AgentCaseQueryRequest = {};
  Object.entries(values).forEach(([key, value]) => {
    if (key === 'overdueDDRange') {
      return;
    }
    if (value === undefined || value === null || value === '') {
      return;
    }
    // DatePicker 可能返回 dayjs；导出/查询统一转 yyyy-MM-dd。
    if (dayjs.isDayjs(value)) {
      payload[key as keyof AgentCaseQueryRequest] = value.format(
        'YYYY-MM-DD',
      ) as never;
      return;
    }
    payload[key as keyof AgentCaseQueryRequest] = value as never;
  });

  // 逾期天数 range → 后端 overdueDD(>=) / overdueDD1(<=)
  const [from, to] = values.overdueDDRange ?? [];
  const overdueFrom = toIntegerText(from);
  const overdueTo = toIntegerText(to);
  if (overdueFrom !== undefined) {
    payload.overdueDD = overdueFrom;
    payload.overdueDDOperator = '>=';
  }
  if (overdueTo !== undefined) {
    payload.overdueDD1 = overdueTo;
    payload.overdueDD1Operator = '<=';
  }
  return payload;
};

const normalizeSort = (
  sorter: Record<string, SortOrder> | undefined,
): Pick<AgentCaseQueryRequest, 'orderBy' | 'orderSort'> => {
  const firstSort = Object.entries(sorter ?? {}).find(([, order]) => !!order);
  if (!firstSort) {
    return {};
  }
  const [orderBy, order] = firstSort;
  return {
    orderBy,
    orderSort: order === 'ascend' ? 'asc' : 'desc',
  };
};

const toSelectOptions = (
  options: AgentCaseQueryOptionsResponse['options'],
  optionGroup?: string,
) => {
  if (!optionGroup) {
    return [];
  }
  return (options[optionGroup] ?? []).map((item) => ({
    label: item.label,
    value: item.value,
  }));
};

/**
 * 外包查询页：紧凑条件表单 + ProTable 结果，详情复用催收案件查询详情路由。
 */
const AgentCaseQueryPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const navigate = useNavigate();
  const [form] = Form.useForm<QueryFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [queryOptions, setQueryOptions] = useState<
    AgentCaseQueryOptionsResponse['options']
  >({});

  useEffect(() => {
    void getAgentCaseQueryOptions().then((response) => {
      setQueryOptions(response.options ?? {});
    });
  }, []);

  const visibleFields = useMemo(
    () => agentCaseQueryFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const onView = (record: AgentCaseQueryRow) => {
    const params = new URLSearchParams();
    if (record.contractNo) params.set('contractNo', record.contractNo);
    if (record.contractId) params.set('contractId', record.contractId);
    if (record.businessPartnerName) {
      params.set('businessPartnerName', record.businessPartnerName);
    }
    params.set('backPath', '/collection-query/agent-case-query');
    // 使用本菜单独立详情路由，避免仅有外包查询权限时被 case-query access 拦截。
    navigate(
      `/collection-query/agent-case-query/detail/${encodeURIComponent(record.caseId)}?${params.toString()}`,
    );
  };

  const columns = useMemo(
    () => buildAgentCaseQueryColumns(t, onView),
    [t],
  );

  const renderFieldInput = (field: AgentCaseQueryFieldConfig) => {
    if (field.type === 'select') {
      return (
        <Select
          allowClear
          showSearch
          placeholder={`${t('请选择')}${t(field.label)}`}
          options={toSelectOptions(queryOptions, field.optionGroup)}
          optionFilterProp="label"
        />
      );
    }

    const addonBefore = field.operatorName ? (
      <Form.Item name={field.operatorName} noStyle>
        <Select<AgentCaseQueryOperator>
          className={styles.operatorSelect}
          options={(field.operators ?? ['=']).map((operator) => ({
            label: operator,
            value: operator,
          }))}
        />
      </Form.Item>
    ) : undefined;

    if (field.type === 'date') {
      return (
        <Space.Compact className={styles.fieldInput}>
          {field.operatorName ? (
            <Form.Item name={field.operatorName} noStyle>
              <Select<AgentCaseQueryOperator>
                className={styles.operatorSelect}
                options={(field.operators ?? ['=']).map((operator) => ({
                  label: operator,
                  value: operator,
                }))}
              />
            </Form.Item>
          ) : null}
          <Form.Item name={field.name} noStyle>
            <DatePicker
              style={{ width: 'calc(100% - 74px)' }}
              allowClear
              format="YYYY-MM-DD"
              placeholder={`${t('请选择')}${t(field.label)}`}
            />
          </Form.Item>
        </Space.Compact>
      );
    }

    if (field.type === 'integerRange') {
      // 单字段 range：下界/上界写入二元组，提交时再映射后端 >= / <= 条件。
      return (
        <Space.Compact className={styles.rangeInput}>
          <Form.Item
            name={[field.name, 0]}
            noStyle
            rules={[integerRangeEndpointRule]}
          >
            <InputNumber
              className={styles.rangeNumber}
              min={0}
              precision={0}
              controls={false}
              placeholder={t('最小')}
            />
          </Form.Item>
          <span className={styles.rangeSeparator}>{t('至')}</span>
          <Form.Item
            name={[field.name, 1]}
            noStyle
            rules={[integerRangeEndpointRule]}
          >
            <InputNumber
              className={styles.rangeNumber}
              min={0}
              precision={0}
              controls={false}
              placeholder={t('最大')}
            />
          </Form.Item>
        </Space.Compact>
      );
    }

    return (
      <Input
        allowClear
        className={styles.fieldInput}
        addonBefore={addonBefore}
        placeholder={`${t('请输入')}${t(field.label)}`}
      />
    );
  };

  const renderQueryField = (field: AgentCaseQueryFieldConfig) => {
    const rules =
      field.type === 'integer'
        ? [integerRule]
        : field.type === 'money'
          ? [moneyRule]
          : undefined;

    if (field.type === 'date' || field.type === 'integerRange') {
      return (
        <Col key={field.name} xs={24} sm={12} lg={8} xl={6}>
          <Form.Item label={t(field.label)}>{renderFieldInput(field)}</Form.Item>
        </Col>
      );
    }

    return (
      <Col key={field.name} xs={24} sm={12} lg={8} xl={6}>
        <Form.Item name={field.name} label={t(field.label)} rules={rules}>
          {renderFieldInput(field)}
        </Form.Item>
      </Col>
    );
  };

  const handleSearch = async () => {
    await form.validateFields();
    actionRef.current?.reloadAndRest?.();
  };

  const handleReset = () => {
    form.resetFields();
    form.setFieldsValue(initialOperatorValues);
    actionRef.current?.reloadAndRest?.();
  };

  const handleExport = async () => {
    const values = await form.validateFields();
    await exportAgentCases(cleanPayload(values));
    message.success(t('导出已开始'));
  };

  return (
    <PageContainer title={t('外包案件查询')}>
      <div className={styles.queryBand}>
        <Form<QueryFormValues>
          form={form}
          layout="horizontal"
          initialValues={initialOperatorValues}
        >
          <Row gutter={12}>{visibleFields.map(renderQueryField)}</Row>
          <div className={styles.actionRow}>
            <Space>
              <Button
                type="primary"
                icon={<SearchOutlined />}
                onClick={handleSearch}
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

      <ProTable<AgentCaseQueryRow>
        actionRef={actionRef}
        rowKey={(record) => record.taskId || record.caseId}
        size="small"
        search={false}
        columns={columns}
        scroll={{ x: 2100 }}
        pagination={{
          defaultPageSize: 20,
          showSizeChanger: true,
        }}
        toolBarRender={() => [
          <Button
            key="export"
            icon={<DownloadOutlined />}
            onClick={() => void handleExport()}
          >
            {t('导出')}
          </Button>,
        ]}
        request={async (params, sorter) => {
          const values = cleanPayload(form.getFieldsValue());
          const response = await queryAgentCases({
            ...values,
            ...normalizeSort(sorter as Record<string, SortOrder> | undefined),
            page: params.current,
            size: params.pageSize,
          });
          return {
            data: response.list,
            total: response.total,
            success: true,
          };
        }}
      />
    </PageContainer>
  );
};

export default AgentCaseQueryPage;
