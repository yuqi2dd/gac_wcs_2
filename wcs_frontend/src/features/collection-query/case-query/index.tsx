import {
  DownloadOutlined,
  ReloadOutlined,
  SafetyCertificateOutlined,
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
  Form,
  Input,
  Modal,
  message,
  Row,
  Select,
  Space,
} from 'antd';
import type { SortOrder } from 'antd/es/table/interface';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  batchApplyCaseDesensitization,
  exportCollectionCases,
  getCaseQueryOptions,
  queryCollectionCases,
  restoreCollectionCase,
} from './api';
import {
  buildCaseQueryColumns,
  type CaseQueryFieldConfig,
  caseQueryFields,
  initialOperatorValues,
} from './config';
import type {
  CaseQueryOperator,
  CaseQueryOptionsResponse,
  CaseQueryRequest,
  CaseQueryRow,
} from './types';

type QueryFormValues = Partial<CaseQueryRequest>;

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

const integerRule = {
  pattern: /^\d+$/,
  message: '请输入整数',
};

const moneyRule = {
  pattern: /^\d+(\.\d{1,2})?$/,
  message: '请输入金额，最多两位小数',
};

const cleanPayload = (values: QueryFormValues): CaseQueryRequest => {
  const payload: CaseQueryRequest = {};
  Object.entries(values).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    payload[key as keyof CaseQueryRequest] = value as never;
  });
  return payload;
};

const normalizeSort = (
  sorter: Record<string, SortOrder> | undefined,
): Pick<CaseQueryRequest, 'orderBy' | 'orderSort'> => {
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
  options: CaseQueryOptionsResponse['options'],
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

const CollectionCaseQueryPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const navigate = useNavigate();
  const [form] = Form.useForm<QueryFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [selectedRows, setSelectedRows] = useState<CaseQueryRow[]>([]);
  const [queryOptions, setQueryOptions] = useState<
    CaseQueryOptionsResponse['options']
  >({});

  useEffect(() => {
    void getCaseQueryOptions().then((response) => {
      setQueryOptions(response.options ?? {});
    });
  }, []);

  const visibleFields = useMemo(
    () => caseQueryFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const onView = (record: CaseQueryRow) => {
    const params = new URLSearchParams();
    if (record.contractNo) params.set('contractNo', record.contractNo);
    if (record.contractId) params.set('contractId', record.contractId);
    if (record.businessPartnerName) {
      params.set('businessPartnerName', record.businessPartnerName);
    }
    params.set('backPath', '/collection-query/case-query');
    navigate(
      `/collection-query/case-query/detail/${encodeURIComponent(record.caseId)}?${params.toString()}`,
    );
  };

  const onRestore = (record: CaseQueryRow) => {
    Modal.confirm({
      title: t('确认恢复归档案件？'),
      content: record.contractNo,
      onOk: async () => {
        await restoreCollectionCase({
          caseId: record.caseId,
          contractId: record.contractId,
          contractNo: record.contractNo,
        });
        message.success(t('恢复申请已提交'));
        actionRef.current?.reload();
      },
    });
  };

  const columns = useMemo(
    () => buildCaseQueryColumns(t, onView, onRestore),
    [t],
  );

  const renderFieldInput = (field: CaseQueryFieldConfig) => {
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
        <Select<CaseQueryOperator>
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
        placeholder={`${t('请输入')}${t(field.label)}`}
      />
    );
  };

  const renderQueryField = (field: CaseQueryFieldConfig) => {
    const rules =
      field.type === 'integer'
        ? [integerRule]
        : field.type === 'money'
          ? [moneyRule]
          : undefined;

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
    setSelectedRows([]);
    actionRef.current?.reloadAndRest?.();
  };

  const buildCurrentPayload = async () => {
    const values = await form.validateFields();
    return cleanPayload(values);
  };

  const handleExport = async () => {
    const payload = await buildCurrentPayload();
    await exportCollectionCases(payload);
    message.success(t('导出已开始'));
  };

  const handleBatchDesensitization = () => {
    const contractNos = selectedRows
      .map((record) => record.contractNo)
      .filter((contractNo): contractNo is string => !!contractNo);
    Modal.confirm({
      title: t('确认提交批量脱敏申请？'),
      content: t('已选择{{count}}个合同', { count: contractNos.length }),
      onOk: async () => {
        const response = await batchApplyCaseDesensitization(contractNos);
        const failMessages = response.failMessages?.filter(Boolean) ?? [];
        if (response.failCount > 0) {
          Modal.warning({
            title:
              response.successCount > 0
                ? t('部分脱敏申请失败')
                : t('脱敏申请失败'),
            content: (
              <div>
                <div>
                  {t('脱敏申请已提交：成功{{success}}条，失败{{fail}}条', {
                    success: response.successCount,
                    fail: response.failCount,
                  })}
                </div>
                {/* 失败原因由后端按合同号返回，逐条展示方便业务人员直接定位。 */}
                {failMessages.length > 0 && (
                  <ul
                    style={{
                      marginBlock: 12,
                      paddingInlineStart: 20,
                      maxHeight: 240,
                      overflow: 'auto',
                    }}
                  >
                    {failMessages.map((item) => (
                      <li key={item}>{item}</li>
                    ))}
                  </ul>
                )}
              </div>
            ),
          });
        } else {
          message.success(
            t('脱敏申请已提交：成功{{success}}条，失败{{fail}}条', {
              success: response.successCount,
              fail: response.failCount,
            }),
          );
        }
        setSelectedRows([]);
      },
    });
  };

  return (
    <PageContainer title={t('案件查询')}>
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

      <ProTable<CaseQueryRow>
        actionRef={actionRef}
        rowKey="caseId"
        size="small"
        search={false}
        columns={columns}
        scroll={{ x: 1680 }}
        pagination={{
          defaultPageSize: 20,
          showSizeChanger: true,
        }}
        rowSelection={{
          selectedRowKeys: selectedRows.map((record) => record.caseId),
          onChange: (_, rows) => setSelectedRows(rows),
          getCheckboxProps: (record) => ({
            disabled: !record.contractNo,
          }),
        }}
        toolBarRender={() => [
          <Button
            key="export"
            icon={<DownloadOutlined />}
            onClick={() => void handleExport()}
          >
            {t('导出')}
          </Button>,
          <Button
            key="desensitization"
            type="primary"
            icon={<SafetyCertificateOutlined />}
            disabled={selectedRows.length === 0}
            onClick={handleBatchDesensitization}
          >
            {t('批量脱敏申请')}({selectedRows.length})
          </Button>,
        ]}
        request={async (params, sorter) => {
          const values = cleanPayload(form.getFieldsValue());
          const response = await queryCollectionCases({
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

export default CollectionCaseQueryPage;
