import { exportCaseExport, initCaseExport, queryCaseExport } from './api';
import {
  buildCaseExportColumns,
  caseExportFields,
  initialOperatorValues,
  type CaseExportFieldConfig,
  type CaseExportQueryFormValues,
} from './config';
import type {
  CaseExportInitResponse,
  CaseExportOperator,
  CaseExportOption,
  CaseExportQueryRequest,
  CaseExportRow,
  CaseExportSelectMode,
} from './types';
import {
  DownloadOutlined,
  ReloadOutlined,
  SearchOutlined,
  UpOutlined,
} from '@ant-design/icons';
import type { ActionType } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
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
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

/** 与转派页一致的选择范围：ALL=查询结果全选，PAGE=勾选，NONE=取消。 */
type SelectScope = 'PAGE' | 'ALL' | 'NONE';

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

const toSelectOptions = (items?: CaseExportOption[]) =>
  (items ?? []).map((item) => ({
    label: item.label ?? item.value,
    value: item.value,
  }));

/** 清理空值；退案日期范围拆成 dueDate1/dueDate2。 */
const cleanPayload = (
  values: CaseExportQueryFormValues,
): CaseExportQueryRequest => {
  const { dueDateRange, ...rest } = values;
  const payload: CaseExportQueryRequest = {};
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

const toExportSelectMode = (scope: SelectScope): CaseExportSelectMode =>
  scope === 'ALL' ? 'all' : 'selected';

/**
 * 外包案件导出页。
 * 覆盖旧 exportQuery + processExportResult：条件查询、勾选/全部导出。
 * 页面布局对齐外包案件转派（queryBand + 展开条件 + ProTable toolbar）。
 */
const CaseExportPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const access = useAccess();
  const { message } = App.useApp();
  const [form] = Form.useForm<CaseExportQueryFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const pageRowsRef = useRef<CaseExportRow[]>([]);

  const [initData, setInitData] = useState<CaseExportInitResponse>();
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectScope, setSelectScope] = useState<SelectScope>('NONE');
  const [lastQuery, setLastQuery] = useState<CaseExportQueryRequest>({});
  const [exporting, setExporting] = useState(false);
  const [queried, setQueried] = useState(false);
  const autoQueriedRef = useRef(false);

  const runSearch = async (preset?: Partial<CaseExportQueryFormValues>) => {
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
    setLastQuery({
      ...payload,
      orderBy: payload.orderBy || 'dueDate',
      orderSort: payload.orderSort || 'asc',
    });
    setQueried(true);
    setSelectedRowKeys([]);
    setSelectScope('NONE');
    actionRef.current?.reloadAndRest?.();
  };

  const handleSearch = async () => {
    await runSearch();
  };

  useEffect(() => {
    void initCaseExport()
      .then((response) => {
        setInitData(response);
      })
      .catch((error: unknown) => {
        message.error(
          error instanceof Error ? error.message : t('初始化失败'),
        );
      });
  }, [message, t]);

  // 等区域下拉 options 就绪后再写默认值并自动查询
  useEffect(() => {
    if (!initData || autoQueriedRef.current) {
      return;
    }
    const firstRegion = initData.regions?.[0]?.value;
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
  }, [initData, form]);

  const visibleFields = useMemo(
    () => caseExportFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const columns = useMemo(() => buildCaseExportColumns(t), [t]);

  const getOptionList = (group?: CaseExportFieldConfig['optionGroup']) => {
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
      setSelectedRowKeys(pageRowsRef.current.map((row) => row.caseId));
    }
  };

  useEffect(() => {
    refreshSelectionByScope(selectScope);
  }, [selectScope]);

  const renderFieldInput = (field: CaseExportFieldConfig) => {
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
        <Select<CaseExportOperator>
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
        maxLength={1000}
      />
    );
  };

  const renderQueryField = (field: CaseExportFieldConfig) => (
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
    form.resetFields();
    form.setFieldsValue({
      ...initialOperatorValues,
      regionCde: firstRegion,
    });
    setSelectedRowKeys([]);
    setSelectScope('NONE');
    void runSearch({ regionCde: firstRegion });
  };

  const handleExport = async () => {
    if (!access.canManageCaseExport && !access.canViewCaseExport) {
      message.warning(t('无导出权限'));
      return;
    }
    if (!queried || !lastQuery.regionCde) {
      message.warning(t('请先查询后再导出'));
      return;
    }
    if (selectScope === 'NONE' || selectedRowKeys.length === 0) {
      message.warning(t('请先选择需要导出的案件'));
      return;
    }

    try {
      setExporting(true);
      await exportCaseExport({
        selectMode: toExportSelectMode(selectScope),
        caseIds:
          selectScope === 'PAGE' ? selectedRowKeys.map(String) : undefined,
        query: lastQuery,
      });
      message.success(t('导出成功'));
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('导出失败'));
    } finally {
      setExporting(false);
    }
  };

  return (
    <PageContainer
      title={t('外包案件导出')}
      subTitle={t('查询在案外包案件并按勾选或全部结果导出。')}
    >
      <div className={styles.queryBand}>
        <Form<CaseExportQueryFormValues>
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
                    <Input value={initData?.userId} disabled />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('岗位')}>
                    <Input value={initData?.positionId} disabled />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('设置排序字段')} name="orderBy">
                    <Select
                      options={[
                        { label: t('退案日期'), value: 'dueDate' },
                        { label: t('外包日期'), value: 'placDate' },
                        { label: t('逾期天数'), value: 'overdueDD' },
                        { label: t('合同号'), value: 'contractNo' },
                        { label: t('案件ID'), value: 'caseId' },
                      ]}
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12} lg={8} xl={6}>
                  <Form.Item label={t('排序')} name="orderSort">
                    <Select
                      options={[
                        { label: t('升序'), value: 'asc' },
                        { label: t('降序'), value: 'desc' },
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

      <ProTable<CaseExportRow>
        rowKey="caseId"
        actionRef={actionRef}
        size="small"
        columns={columns}
        search={false}
        options={false}
        scroll={{ x: 1700 }}
        pagination={{ defaultPageSize: 20, showSizeChanger: true }}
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
          <Button
            key="export"
            type="primary"
            icon={<DownloadOutlined />}
            loading={exporting}
            onClick={() => void handleExport()}
          >
            {t('导出')}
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
          if (!queried || !lastQuery.regionCde) {
            return { data: [], success: true, total: 0 };
          }
          const response = await queryCaseExport({
            ...lastQuery,
            page: params.current,
            size: params.pageSize,
          });
          pageRowsRef.current = response.list ?? [];
          if (selectScope === 'ALL') {
            setSelectedRowKeys(
              (response.list ?? []).map((row) => row.caseId),
            );
          }
          return {
            data: response.list ?? [],
            success: true,
            total: response.total ?? 0,
          };
        }}
      />
    </PageContainer>
  );
};

export default CaseExportPage;
