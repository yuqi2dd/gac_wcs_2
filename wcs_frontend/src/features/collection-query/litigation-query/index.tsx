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
import {
  exportLitigationCases,
  getLitigationQueryOptions,
  queryLitigationCases,
} from './api';
import {
  type LitigationQueryFieldConfig,
  buildLitigationQueryColumns,
  initialOperatorValues,
  litigationQueryFields,
} from './config';
import type {
  LitigationQueryOperator,
  LitigationQueryOptionsResponse,
  LitigationQueryRequest,
  LitigationQueryRow,
} from './types';

type QueryFormValues = Partial<LitigationQueryRequest>;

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

const moneyRule = {
  pattern: /^\d+(\.\d{1,2})?$/,
  message: '请输入金额，最多两位小数',
};

/** 去掉空值，避免把空字符串带到后端条件里。 */
const cleanPayload = (values: QueryFormValues): LitigationQueryRequest => {
  const payload: LitigationQueryRequest = {};
  Object.entries(values).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    // DatePicker 可能返回 dayjs；导出/查询统一转 yyyy-MM-dd。
    if (dayjs.isDayjs(value)) {
      payload[key as keyof LitigationQueryRequest] = value.format(
        'YYYY-MM-DD',
      ) as never;
      return;
    }
    payload[key as keyof LitigationQueryRequest] = value as never;
  });
  return payload;
};

const normalizeSort = (
  sorter: Record<string, SortOrder> | undefined,
): Pick<LitigationQueryRequest, 'orderBy' | 'orderSort'> => {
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
  options: LitigationQueryOptionsResponse['options'],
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
 * 诉讼案件查询页：紧凑条件表单 + ProTable 结果，详情复用催收案件查询只读详情。
 */
const LitigationQueryPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const navigate = useNavigate();
  const [form] = Form.useForm<QueryFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [queryOptions, setQueryOptions] = useState<
    LitigationQueryOptionsResponse['options']
  >({});

  useEffect(() => {
    void getLitigationQueryOptions().then((response) => {
      setQueryOptions(response.options ?? {});
    });
  }, []);

  const visibleFields = useMemo(
    () =>
      litigationQueryFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const onView = (record: LitigationQueryRow) => {
    const params = new URLSearchParams();
    if (record.contractNo) params.set('contractNo', record.contractNo);
    if (record.contractId) params.set('contractId', record.contractId);
    if (record.businessPartnerName) {
      params.set('businessPartnerName', record.businessPartnerName);
    }
    params.set('backPath', '/collection-query/litigation-query');
    // 使用本菜单独立详情路由，避免仅有诉讼查询权限时被 case-query access 拦截。
    navigate(
      `/collection-query/litigation-query/detail/${encodeURIComponent(record.caseId)}?${params.toString()}`,
    );
  };

  const columns = useMemo(() => buildLitigationQueryColumns(t, onView), [t]);

  const renderFieldInput = (field: LitigationQueryFieldConfig) => {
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
        <Select<LitigationQueryOperator>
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
        <Form.Item name={field.name} noStyle>
          <DatePicker
            className={styles.fieldInput}
            allowClear
            format="YYYY-MM-DD"
            placeholder={`${t('请选择')}${t(field.label)}`}
          />
        </Form.Item>
      );
    }

    return (
      <Input
        allowClear
        className={styles.fieldInput}
        addonBefore={addonBefore}
        maxLength={field.maxLength}
        placeholder={`${t('请输入')}${t(field.label)}`}
      />
    );
  };

  const renderQueryField = (field: LitigationQueryFieldConfig) => {
    const rules = field.type === 'money' ? [moneyRule] : undefined;

    if (field.type === 'date') {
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
    await exportLitigationCases(cleanPayload(values));
    message.success(t('导出已开始'));
  };

  return (
    <PageContainer title={t('诉讼案件查询')}>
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

      <ProTable<LitigationQueryRow>
        actionRef={actionRef}
        rowKey={(record) => record.caseId}
        size="small"
        search={false}
        columns={columns}
        scroll={{ x: 1400 }}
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
          const response = await queryLitigationCases({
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

export default LitigationQueryPage;
