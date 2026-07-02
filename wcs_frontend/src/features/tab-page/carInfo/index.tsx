import {
  type ProColumns,
  ProForm,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCarInfoTab, saveCarInfoTab } from '@/features/tab-page/carInfo/api';
import type {
  CarInfoForm,
  CarInfoOptions,
  CarInfoOption,
  CarInfoRow,
  CarInfoTabDto,
} from '@/features/tab-page/carInfo/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { displayCodeLabel } from '@/utils';
import type { FormInstance } from 'antd';
import { Button, Card, Empty, Form, Skeleton, Space, Tag, message } from 'antd';
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const toLabelMap = (options?: CarInfoOption[]) =>
  Object.fromEntries((options ?? []).map((option) => [option.value, option.label]));

const rowToFormValues = (
  row: CarInfoRow,
  caseId: string,
  contractNo?: string,
): CarInfoForm => ({
  carInfoId: row.carInfoId ?? undefined,
  caseId,
  contractNo: row.contractNo ?? contractNo ?? undefined,
  vehicleNo: row.vehicleNo ?? undefined,
  carColor: row.carColor ?? undefined,
  isStrawbuyer: row.isStrawbuyer ?? undefined,
  isGps: row.isGps ?? undefined,
  vinNbr: row.vinNbr ?? undefined,
  engineNo: row.engineNo ?? undefined,
  assetModelDsc: row.assetModelDsc ?? undefined,
  carYear: row.carYear ?? undefined,
  isReposs: row.isReposs ?? undefined,
  repossPerson: row.repossPerson ?? undefined,
  isSell: row.isSell ?? undefined,
  beforeRepossStatus: row.beforeRepossStatus ?? undefined,
  carLocation: row.carLocation ?? undefined,
  carAppearance: row.carAppearance ?? undefined,
  carStatus: row.carStatus ?? undefined,
  carStatusInfo: row.carStatusInfo ?? undefined,
  carControlman: row.carControlman ?? undefined,
  carControlmanRel: row.carControlmanRel ?? undefined,
  carControlmanPhone: row.carControlmanPhone ?? undefined,
  carControlmanName: row.carControlmanName ?? undefined,
  carControlmanAddr: row.carControlmanAddr ?? undefined,
  drivingDistance: row.drivingDistance ?? undefined,
});

const optionItems = (options: CarInfoOptions['yesNoOptions']) =>
  options.map((option) => ({
    value: option.value,
    label: option.label,
  }));

type CarInfoEditFormProps = {
  form: FormInstance<CarInfoForm>;
  options: CarInfoOptions;
  editable: boolean;
  caseId: string;
  contractNo?: string;
};

const CarInfoEditForm: React.FC<CarInfoEditFormProps> = ({
  form,
  options,
  editable,
  caseId,
  contractNo,
}) => {
  const { t } = useTranslation();

  return (
    <ProForm<CarInfoForm>
      form={form}
      submitter={false}
      disabled={!editable}
      layout="vertical"
      grid
      rowProps={{ gutter: 16 }}
      colProps={{ xs: 12, md: 8, xl: 4 }}
    >
      <div style={{ display: 'none' }}>
        <ProFormText name="carInfoId" hidden />
        <ProFormText name="caseId" hidden initialValue={caseId} />
        <ProFormText name="contractNo" hidden initialValue={contractNo} />
      </div>

      <ProFormText
        name="vehicleNo"
        label={t('车牌号码')}
        rules={[{ max: 12, message: t('车牌号码长度不能超过12') }]}
      />
      <ProFormText name="carColor" label={t('车辆颜色')} />
      <ProFormSelect
        name="isStrawbuyer"
        label={t('是否代购')}
        options={optionItems(options.yesNoOptions)}
        fieldProps={{ allowClear: true }}
      />
      <ProFormSelect
        name="isGps"
        label={t('是否粘贴GPS')}
        options={optionItems(options.yesNoOptions)}
        fieldProps={{ allowClear: true }}
      />

      <ProFormText name="vinNbr" label={t('车架号')} />
      <ProFormText name="engineNo" label={t('发动机号')} />
      <ProFormText name="assetModelDsc" label={t('车型')} />
      <ProFormText name="carYear" label={t('车的年份')} />

      <ProFormSelect
        name="isReposs"
        label={t('是否已收车')}
        options={optionItems(options.yesNoOptions)}
        fieldProps={{ allowClear: true }}
      />
      <ProFormText name="repossPerson" label={t('收车人')} />
      <ProFormSelect
        name="isSell"
        label={t('是否已售')}
        options={optionItems(options.yesNoOptions)}
        fieldProps={{ allowClear: true }}
      />
      <ProFormSelect
        name="beforeRepossStatus"
        label={t('收车前状态')}
        options={optionItems(options.beforeRepossStatusOptions)}
        fieldProps={{ allowClear: true }}
      />

      <ProFormText name="carLocation" label={t('车辆存放地点')} />
      <ProFormSelect
        name="carAppearance"
        label={t('车辆外观')}
        options={optionItems(options.carAppearanceOptions)}
        fieldProps={{ allowClear: true }}
      />
      <ProFormSelect
        name="carStatus"
        label={t('车辆状态')}
        options={optionItems(options.carStatusOptions)}
        fieldProps={{ allowClear: true }}
      />
      <ProFormSelect
        name="carControlman"
        label={t('车辆控制人')}
        options={optionItems(options.carControlmanOptions)}
        fieldProps={{ allowClear: true }}
      />

      <ProFormSelect
        name="carControlmanRel"
        label={t('与客户的关系')}
        options={optionItems(options.carControlmanRelOptions)}
        fieldProps={{ allowClear: true }}
      />
      <ProFormText name="carControlmanPhone" label={t('联系方式')} />
      <ProFormText name="carControlmanName" label={t('姓名')} />
      <ProFormText
        name="drivingDistance"
        label={t('行驶里程,单位(万公里)')}
        rules={[
          {
            validator: async (_rule, value?: string) => {
              if (!value) {
                return;
              }
              const parsed = Number(value);
              if (Number.isNaN(parsed) || parsed < 0) {
                throw new Error(t('行驶里程必须为非负数字'));
              }
            },
          },
        ]}
      />

      <ProFormTextArea
        name="carStatusInfo"
        label={t('车辆状态说明')}
        fieldProps={{ rows: 4 }}
        colProps={{ xs: 24, md: 8, xl: 8 }}
      />
      <ProFormTextArea
        name="carControlmanAddr"
        label={t('车辆控制人车地址')}
        fieldProps={{ rows: 4 }}
        colProps={{ xs: 24, md: 8, xl: 8 }}
      />
    </ProForm>
  );
};

/**
 * 车辆信息页签。
 * 保留“最近三条记录 + 查看回填 + 下方编辑表单”的交互语义，使用 ProTable 与统一页签样式承接。
 */
const CarInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [form] = Form.useForm<CarInfoForm>();

  const [data, setData] = useState<CarInfoTabDto>();
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [selectedCarInfoId, setSelectedCarInfoId] = useState<string>();

  const caseId = detail.caseId ?? undefined;
  const contractNo = detail.contractNo ?? undefined;
  const tableLocale = useMemo(() => ({ emptyText: t('暂无车辆信息记录') }), [t]);

  const yesNoLabels = useMemo(
    () => toLabelMap(data?.options.yesNoOptions),
    [data?.options.yesNoOptions],
  );

  const loadData = useCallback(async () => {
    if (!caseId) {
      return;
    }
    setLoading(true);
    try {
      const result = await getCarInfoTab(caseId, contractNo);
      setData(result);
      form.setFieldsValue(result.form);
      setSelectedCarInfoId(result.form.carInfoId ?? undefined);
    } finally {
      setLoading(false);
    }
  }, [caseId, contractNo]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const editable = data?.editable ?? false;
  const options = data?.options ?? {
    yesNoOptions: [],
    beforeRepossStatusOptions: [],
    carAppearanceOptions: [],
    carStatusOptions: [],
    carControlmanOptions: [],
    carControlmanRelOptions: [],
  };

  const handleViewRow = (row: CarInfoRow) => {
    if (!caseId) {
      return;
    }
    setSelectedCarInfoId(row.carInfoId ?? undefined);
    form.setFieldsValue(rowToFormValues(row, caseId, contractNo));
  };

  const handleRestoreDefault = () => {
    if (!data?.form) {
      return;
    }
    form.setFieldsValue(data.form);
    setSelectedCarInfoId(data.form.carInfoId ?? undefined);
  };

  const handleSave = async () => {
    if (!caseId) {
      return;
    }
    const values = await form.validateFields();
    setSaving(true);
    try {
      const result = await saveCarInfoTab({
        ...values,
        caseId,
        contractNo: values.contractNo ?? contractNo ?? undefined,
      });
      setData(result);
      form.setFieldsValue(result.form);
      setSelectedCarInfoId(result.form.carInfoId ?? undefined);
      message.success(t('车辆信息已保存'));
    } finally {
      setSaving(false);
    }
  };

  const historyColumns = useMemo<ProColumns<CarInfoRow>[]>(
    () => [
      { title: t('车牌号码'), dataIndex: 'vehicleNo' },
      { title: t('车辆颜色'), dataIndex: 'carColor' },
      {
        title: t('是否代购'),
        dataIndex: 'isStrawbuyer',
        render: (_, row) => displayCodeLabel(row.isStrawbuyer, yesNoLabels),
      },
      {
        title: t('是否粘贴GPS'),
        dataIndex: 'isGps',
        render: (_, row) => displayCodeLabel(row.isGps, yesNoLabels),
      },
      { title: t('车架号'), dataIndex: 'vinNbr' },
      { title: t('发动机号'), dataIndex: 'engineNo' },
      { title: t('车型'), dataIndex: 'assetModelDsc' },
      { title: t('车的年份'), dataIndex: 'carYear' },
      {
        title: t('是否已收车'),
        dataIndex: 'isReposs',
        render: (_, row) => displayCodeLabel(row.isReposs, yesNoLabels),
      },
      {
        title: t('操作'),
        render: (_, row) => (
          <Button type="link" size="small" onClick={() => handleViewRow(row)}>
            {t('查看')}
          </Button>
        ),
      },
    ],
    [t, yesNoLabels],
  );

  if (!caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载车辆信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <div className={styles.root}>
      <Card
        title={t('车辆信息')}
        size="small"
        extra={
          editable ? (
            <Tag color="processing">{t('可编辑')}</Tag>
          ) : (
            <Tag>{t('只读')}</Tag>
          )
        }
      >
        <ProTable<CarInfoRow>
          rowKey={(row) =>
            row.carInfoId || `${row.caseId}-${row.contractNo}-${row.createTime}`
          }
          search={false}
          options={false}
          pagination={false}
          size="small"
          locale={tableLocale}
          columns={historyColumns}
          dataSource={data?.rows ?? []}
          rowClassName={(row) =>
            row.carInfoId && row.carInfoId === selectedCarInfoId
              ? 'ant-table-row-selected'
              : ''
          }
        />
      </Card>

      <Card
        title={t('编辑车辆信息')}
        size="small"
        extra={
          <Space>
            <span>
              {selectedCarInfoId
                ? t('当前正在编辑历史记录')
                : t('当前正在编辑默认表单')}
            </span>
            {editable ? (
              <Space>
                <Button size="small" onClick={handleRestoreDefault}>
                  {t('恢复默认')}
                </Button>
                <Button
                  type="primary"
                  size="small"
                  loading={saving}
                  onClick={() => void handleSave()}
                >
                  {t('保存')}
                </Button>
              </Space>
            ) : null}
          </Space>
        }
      >
        <CarInfoEditForm
          form={form}
          options={options}
          editable={editable}
          caseId={caseId}
          contractNo={contractNo}
        />
      </Card>
    </div>
  );
};

export default CarInfoTab;
