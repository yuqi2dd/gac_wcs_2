import {
  queryMandatoryCollCreatePage,
  queryMandatoryCollStages,
  submitMandatoryCollCreate,
} from '@/features/case-manager/mandatory-coll/api';
import type {
  MandatoryCollCreateFilters,
  MandatoryCollCreateRow,
  MandatoryCollStageOption,
} from '@/features/case-manager/mandatory-coll/types';
import { ReloadOutlined, SearchOutlined, UpOutlined } from '@ant-design/icons';
import type { ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ActionType } from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import { App, Button, Col, Form, Input, Row, Select, Space, Tooltip } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

const buildDetailUrl = (record: MandatoryCollCreateRow) => {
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
  params.set('tabTitle', ['任务详情', record.contractNo].filter(Boolean).join('-'));
  return `/case-manager/collection-tasks/detail/${encodeURIComponent(taskId)}?${params.toString()}`;
};

type CreateQueryFieldConfig = {
  name: keyof MandatoryCollCreateFilters;
  operatorName?: keyof MandatoryCollCreateFilters;
  label: string;
  operators?: string[];
  defaultOperator?: string;
  advanced?: boolean;
};

const createQueryFields: CreateQueryFieldConfig[] = [
  {
    name: 'contractNo',
    operatorName: 'contractNoOperator',
    label: '合同号',
    operators: ['=', 'like', 'in'],
    defaultOperator: '=',
  },
  {
    name: 'customerName',
    operatorName: 'customerNameOperator',
    label: '借款人',
    operators: ['=', 'like'],
    defaultOperator: 'like',
  },
  {
    name: 'phoneNo',
    operatorName: 'phoneNoOperator',
    label: '手机号',
    operators: ['='],
    defaultOperator: '=',
  },
  {
    name: 'proposalNo',
    operatorName: 'proposalNoOperator',
    label: '合同申请号',
    operators: ['=', 'like', 'in'],
    defaultOperator: '=',
    advanced: true,
  },
  { name: 'idType', label: '证件类型', advanced: true },
  {
    name: 'idNumber',
    operatorName: 'idNumberOperator',
    label: '证件号码',
    operators: ['='],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'plateNumber',
    operatorName: 'plateNumberOperator',
    label: '车牌号',
    operators: ['=', 'like'],
    defaultOperator: '=',
    advanced: true,
  },
  { name: 'cityCode', label: '城市代码', advanced: true },
  {
    name: 'requestStatusCode',
    operatorName: 'requestStatusOperator',
    label: '合同状态',
    operators: ['=', '>'],
    defaultOperator: '=',
    advanced: true,
  },
];

const initialOperatorValues = Object.fromEntries(
  createQueryFields
    .filter((field) => field.operatorName)
    .map((field) => [field.operatorName, field.defaultOperator ?? '=']),
);

const cleanFilters = (values: Partial<MandatoryCollCreateFilters>): MandatoryCollCreateFilters => {
  const filters: MandatoryCollCreateFilters = {};
  Object.entries(values).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    filters[key as keyof MandatoryCollCreateFilters] = value as never;
  });
  return filters;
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

const CreateMandatoryCollPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const navigate = useNavigate();
  const { message } = App.useApp();
  const [form] = Form.useForm<Partial<MandatoryCollCreateFilters>>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [stageOptions, setStageOptions] = useState<MandatoryCollStageOption[]>([]);
  const [selectedStage, setSelectedStage] = useState<string>();
  const [selectedRows, setSelectedRows] = useState<MandatoryCollCreateRow[]>([]);
  const [advancedOpen, setAdvancedOpen] = useState(false);

  useEffect(() => {
    void queryMandatoryCollStages().then((options) => {
      setStageOptions(options);
      setSelectedStage(options[0]?.value);
    });
  }, []);

  const visibleFields = useMemo(
    () => createQueryFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const columns = useMemo<ProColumns<MandatoryCollCreateRow>[]>(
    () => [
      {
        title: t('查看'),
        key: 'action',
        width: 70,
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
          return disabled ? <Tooltip title={t('未找到可查看的当前任务')}><span>{button}</span></Tooltip> : button;
        },
      },
      { title: t('合同号'), dataIndex: 'contractNo', width: 140 },
      { title: t('客户名称'), dataIndex: 'businessPartnerName', width: 180 },
      { title: t('合同状态'), dataIndex: 'requestStatusDesc', width: 140 },
      { title: t('金融产品名称'), dataIndex: 'financialProductName', width: 180 },
    ],
    [navigate, t],
  );

  const renderFieldInput = (field: CreateQueryFieldConfig) => {
    const addonBefore = field.operatorName ? (
      <Form.Item name={field.operatorName} noStyle>
        <Select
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

  const renderQueryField = (field: CreateQueryFieldConfig) => (
    <Col key={field.name} xs={24} sm={12} lg={8} xl={6}>
      <Form.Item name={field.name} label={t(field.label)}>
        {renderFieldInput(field)}
      </Form.Item>
    </Col>
  );

  const handleSearch = () => {
    actionRef.current?.reloadAndRest?.();
  };

  const handleReset = () => {
    form.resetFields();
    form.setFieldsValue(initialOperatorValues);
    setSelectedRows([]);
    actionRef.current?.reloadAndRest?.();
  };

  return (
    <PageContainer title={t('新增强制入催')} subTitle={t('查询合同并批量发起强制入催。')}>
      <div className={styles.queryBand}>
        <Form<Partial<MandatoryCollCreateFilters>>
          form={form}
          layout="horizontal"
          initialValues={initialOperatorValues}
        >
          <Row gutter={12}>{visibleFields.map(renderQueryField)}</Row>
          <div className={styles.actionRow}>
            <Space>
              <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>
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

      <ProTable<MandatoryCollCreateRow>
        rowKey={(record) => record.contractNo ?? record.contractId ?? ''}
        size="small"
        columns={columns}
        search={false}
        pagination={{ showSizeChanger: true, defaultPageSize: 100 }}
        actionRef={actionRef}
        rowSelection={{
          onChange: (_, rows) => setSelectedRows(rows),
        }}
        toolBarRender={() => [
          <Space key="toolbar">
            <Select
              style={{ width: 180 }}
              value={selectedStage}
              onChange={setSelectedStage}
              placeholder={t('请选择入催阶段')}
              options={stageOptions.map((item) => ({
                value: item.value,
                label: item.label,
              }))}
            />
            <Button
              type="primary"
              disabled={selectedRows.length === 0 || !selectedStage}
              onClick={async () => {
                if (!selectedStage) {
                  message.warning(t('请选择入催阶段'));
                  return;
                }
                const result = await submitMandatoryCollCreate(
                  selectedRows.map((item) => item.contractNo).filter(Boolean) as string[],
                  selectedStage,
                );
                message.success(
                  t('强制入催提交成功') +
                    `：${result.successCount}${t('条成功')}`,
                );
                setSelectedRows([]);
                actionRef.current?.reload();
              }}
            >
              {t('强制入催')}
            </Button>
          </Space>,
        ]}
        request={async (params) => {
          const filters = cleanFilters(form.getFieldsValue());
          const page = await queryMandatoryCollCreatePage({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              ...filters,
              orderByField: 'contract.CONTRACT_ID',
              orderSort: 'ASC',
            },
          });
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

export default CreateMandatoryCollPage;
