import { ProForm, ProFormSelect, ProFormText, ProFormTextArea } from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCarInfoTab, saveCarInfoTab } from '@/features/tab-page/carInfo/api';
import type { CarInfoForm, CarInfoOption, CarInfoRow, CarInfoTabDto } from '@/features/tab-page/carInfo/types';
import { Button, Card, Empty, Form, Skeleton, Space, Table, Tag, message } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const useStyles = createStyles(({ css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  toolbar: css`
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  `,
}));

const QUARTER_WIDTH = { xs: 24, md: 12, xl: 6 };
const HALF_WIDTH = { xs: 24, md: 12, xl: 12 };

/**
 * 车辆信息页签。
 * 该组件按旧 JSP 的布局保留“最近三条记录 + 查看回填 + 下方编辑表单”的交互语义，但使用新系统本地表单和接口承接。
 */
const CarInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const [form] = Form.useForm<CarInfoForm>();
  const [data, setData] = useState<CarInfoTabDto>();
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [selectedCarInfoId, setSelectedCarInfoId] = useState<string>();

  const caseId = detail.caseId;
  const contractNo = detail.contractNo ?? undefined;

  const optionItems = (options?: CarInfoOption[]) =>
    (options ?? []).map((option) => ({
      value: option.value,
      label: option.label,
    }));

  /**
   * 加载页签数据。
   * 默认选中后端返回的当前表单记录；如果没有历史记录，则保持空选中状态并展示后端组装的空表单。
   */
  const loadData = async () => {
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
  };

  useEffect(() => {
    void loadData();
  }, [caseId, contractNo]);

  const editable = data?.editable ?? false;

  /**
   * 顶部历史记录点击“查看”后，直接用该行数据覆盖表单。
   * 这样可以保持与旧页签 `showDetail(...)` 一致的交互，不需要重新请求后端。
   */
  const handleViewRow = (row: CarInfoRow) => {
    if (!caseId) {
      return;
    }
    setSelectedCarInfoId(row.carInfoId ?? undefined);
    form.setFieldsValue({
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
  };

  /**
   * 保存当前表单。
   * 保存成功后直接使用接口返回的完整页签数据刷新列表和当前表单，避免额外一次 GET 请求。
   */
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

  const historyColumns = useMemo(
    () => [
      { title: t('车牌号码'), dataIndex: 'vehicleNo' },
      { title: t('车辆颜色'), dataIndex: 'carColor' },
      { title: t('是否代购'), dataIndex: 'isStrawbuyer' },
      { title: t('是否粘贴GPS'), dataIndex: 'isGps' },
      { title: t('车架号'), dataIndex: 'vinNbr' },
      { title: t('发动机号'), dataIndex: 'engineNo' },
      { title: t('车型'), dataIndex: 'assetModelDsc' },
      { title: t('车的年份'), dataIndex: 'carYear' },
      { title: t('是否已收车'), dataIndex: 'isReposs' },
      {
        title: t('操作'),
        render: (_: unknown, row: CarInfoRow) => (
          <Button type="link" onClick={() => handleViewRow(row)}>
            {t('查看')}
          </Button>
        ),
      },
    ],
    [t],
  );

  if (!caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载车辆信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 10 }} />;
  }

  return (
    <div className={styles.root}>
      <Card title={t('车辆信息')} extra={editable ? <Tag color="processing">{t('可编辑')}</Tag> : <Tag>{t('只读')}</Tag>}>
        <Table<CarInfoRow>
          size="small"
          rowKey={(row) => row.carInfoId || `${row.caseId}-${row.contractNo}-${row.createTime}`}
          pagination={false}
          dataSource={data?.rows ?? []}
          locale={{ emptyText: t('暂无车辆信息记录') }}
          rowClassName={(row) => (row.carInfoId && row.carInfoId === selectedCarInfoId ? 'ant-table-row-selected' : '')}
          columns={historyColumns}
        />
      </Card>

      <Card
        title={t('编辑车辆信息')}
        extra={
          <div className={styles.toolbar}>
            <span>{selectedCarInfoId ? t('当前正在编辑历史记录') : t('当前正在编辑默认表单')}</span>
            {editable ? (
              <Space>
                <Button
                  onClick={() => {
                    if (data?.form) {
                      form.setFieldsValue(data.form);
                      setSelectedCarInfoId(data.form.carInfoId ?? undefined);
                    }
                  }}
                >
                  {t('恢复默认')}
                </Button>
                <Button type="primary" loading={saving} onClick={() => void handleSave()}>
                  {t('保存')}
                </Button>
              </Space>
            ) : null}
          </div>
        }
      >
        <ProForm<CarInfoForm>
          form={form}
          submitter={false}
          disabled={!editable}
          layout="vertical"
          grid
          rowProps={{ gutter: 16 }}
        >
          <ProFormText name="carInfoId" hidden />
          <ProFormText name="caseId" hidden initialValue={caseId} />
          <ProFormText name="contractNo" hidden initialValue={contractNo} />

          <ProFormText
            name="vehicleNo"
            label={t('车牌号码')}
            colProps={QUARTER_WIDTH}
            rules={[{ max: 12, message: t('车牌号码长度不能超过12') }]}
          />
          <ProFormText name="carColor" label={t('车辆颜色')} colProps={QUARTER_WIDTH} />
          <ProFormSelect
            name="isStrawbuyer"
            label={t('是否代购')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.yesNoOptions)}
            fieldProps={{ allowClear: true }}
          />
          <ProFormSelect
            name="isGps"
            label={t('是否粘贴GPS')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.yesNoOptions)}
            fieldProps={{ allowClear: true }}
          />

          <ProFormText name="vinNbr" label={t('车架号')} colProps={QUARTER_WIDTH} />
          <ProFormText name="engineNo" label={t('发动机号')} colProps={QUARTER_WIDTH} />
          <ProFormText name="assetModelDsc" label={t('车型')} colProps={QUARTER_WIDTH} />
          <ProFormText name="carYear" label={t('车的年份')} colProps={QUARTER_WIDTH} />

          <ProFormSelect
            name="isReposs"
            label={t('是否已收车')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.yesNoOptions)}
            fieldProps={{ allowClear: true }}
          />
          <ProFormText name="repossPerson" label={t('收车人')} colProps={QUARTER_WIDTH} />
          <ProFormSelect
            name="isSell"
            label={t('是否已售')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.yesNoOptions)}
            fieldProps={{ allowClear: true }}
          />
          <ProFormSelect
            name="beforeRepossStatus"
            label={t('收车前状态')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.beforeRepossStatusOptions)}
            fieldProps={{ allowClear: true }}
          />

          <ProFormText name="carLocation" label={t('车辆存放地点')} colProps={QUARTER_WIDTH} />
          <ProFormSelect
            name="carAppearance"
            label={t('车辆外观')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.carAppearanceOptions)}
            fieldProps={{ allowClear: true }}
          />
          <ProFormSelect
            name="carStatus"
            label={t('车辆状态')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.carStatusOptions)}
            fieldProps={{ allowClear: true }}
          />
          <ProFormSelect
            name="carControlman"
            label={t('车辆控制人')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.carControlmanOptions)}
            fieldProps={{ allowClear: true }}
          />

          <ProFormSelect
            name="carControlmanRel"
            label={t('与客户的关系')}
            colProps={QUARTER_WIDTH}
            options={optionItems(data?.options.carControlmanRelOptions)}
            fieldProps={{ allowClear: true }}
          />
          <ProFormText name="carControlmanPhone" label={t('联系方式')} colProps={QUARTER_WIDTH} />
          <ProFormText name="carControlmanName" label={t('姓名')} colProps={QUARTER_WIDTH} />
          <ProFormText
            name="drivingDistance"
            label={t('行驶里程,单位(万公里)')}
            colProps={QUARTER_WIDTH}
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

          <ProFormTextArea name="carStatusInfo" label={t('车辆状态说明')} colProps={HALF_WIDTH} fieldProps={{ rows: 4 }} />
          <ProFormTextArea
            name="carControlmanAddr"
            label={t('车辆控制人车地址')}
            colProps={HALF_WIDTH}
            fieldProps={{ rows: 4 }}
          />
        </ProForm>
      </Card>
    </div>
  );
};

export default CarInfoTab;
