import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCarInfoTab, saveCarInfoTab } from '@/features/tab-page/carInfo/api';
import type { CarInfoForm, CarInfoOption, CarInfoRow, CarInfoTabDto } from '@/features/tab-page/carInfo/types';
import { Button, Card, Empty, Form, Input, Select, Skeleton, Space, Table, Tag, message } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const { TextArea } = Input;

const CAR_INFO_I18N = {
  tabTitle: { zh: '车辆信息', en: 'Car Info' },
  fields: {
    vehicleNo: { zh: '车牌号码', en: 'vehicleNo' },
    carColor: { zh: '车辆颜色', en: 'car Color' },
    isStrawbuyer: { zh: '是否代购', en: 'is Strawbuyer' },
    isGps: { zh: '是否粘贴GPS', en: 'is Gps' },
    vinNbr: { zh: '车架号', en: 'vinNumber' },
    engineNo: { zh: '发动机号', en: 'engine No' },
    assetModelDsc: { zh: '车型', en: 'asset ModelDsc' },
    carYear: { zh: '车的年份', en: 'car Year' },
    isReposs: { zh: '是否已收车', en: 'is Reposs' },
    repossPerson: { zh: '收车人', en: 'reposs Person' },
    isSell: { zh: '是否已售', en: 'is Sell' },
    beforeRepossStatus: { zh: '收车前状态', en: 'before Reposs Status' },
    carLocation: { zh: '车辆存放地点', en: 'car Location' },
    carAppearance: { zh: '车辆外观', en: 'car Appearance' },
    carStatus: { zh: '车辆状态', en: 'car Status' },
    carStatusInfo: { zh: '车辆状态说明', en: 'car Status Info' },
    carControlman: { zh: '车辆控制人', en: 'car Controlman' },
    carControlmanRel: { zh: '与客户的关系', en: 'car Controlman Rel' },
    carControlmanPhone: { zh: '联系方式', en: 'car Controlman Phone' },
    carControlmanName: { zh: '姓名', en: 'car Controlman Name' },
    carControlmanAddr: { zh: '车辆控制人车地址', en: 'car Controlman Addr' },
    drivingDistance: { zh: '行驶里程,单位(万公里)', en: 'driving Distance' },
  },
} as const;

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  formGrid: css`
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 0 16px;

    @media (max-width: 1200px) {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    @media (max-width: 720px) {
      grid-template-columns: 1fr;
    }
  `,
  wideItem: css`
    grid-column: 1 / span 2;

    @media (max-width: 720px) {
      grid-column: auto;
    }
  `,
  toolbar: css`
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  `,
}));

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

  const optionItems = (options?: CarInfoOption[]) =>
    (options ?? []).map((option) => ({
      value: option.value,
      label: option.label,
    }));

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
      { title: CAR_INFO_I18N.fields.vehicleNo.zh, dataIndex: 'vehicleNo' },
      { title: CAR_INFO_I18N.fields.carColor.zh, dataIndex: 'carColor' },
      { title: CAR_INFO_I18N.fields.isStrawbuyer.zh, dataIndex: 'isStrawbuyer' },
      { title: CAR_INFO_I18N.fields.isGps.zh, dataIndex: 'isGps' },
      { title: CAR_INFO_I18N.fields.vinNbr.zh, dataIndex: 'vinNbr' },
      { title: CAR_INFO_I18N.fields.engineNo.zh, dataIndex: 'engineNo' },
      { title: CAR_INFO_I18N.fields.assetModelDsc.zh, dataIndex: 'assetModelDsc' },
      { title: CAR_INFO_I18N.fields.carYear.zh, dataIndex: 'carYear' },
      { title: CAR_INFO_I18N.fields.isReposs.zh, dataIndex: 'isReposs' },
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
      <Card
        title={CAR_INFO_I18N.tabTitle.zh}
        extra={editable ? <Tag color="processing">{t('可编辑')}</Tag> : <Tag>{t('只读')}</Tag>}
      >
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
        <Form form={form} layout="vertical" disabled={!editable}>
          <div className={styles.formGrid}>
            <Form.Item name="carInfoId" hidden>
              <Input />
            </Form.Item>
            <Form.Item name="caseId" hidden initialValue={caseId}>
              <Input />
            </Form.Item>
            <Form.Item name="contractNo" hidden initialValue={contractNo}>
              <Input />
            </Form.Item>

            <Form.Item
              name="vehicleNo"
              label={CAR_INFO_I18N.fields.vehicleNo.zh}
              rules={[{ max: 12, message: t('车牌号码长度不能超过12') }]}
            >
              <Input />
            </Form.Item>
            <Form.Item name="carColor" label={CAR_INFO_I18N.fields.carColor.zh}>
              <Input />
            </Form.Item>
            <Form.Item name="isStrawbuyer" label={CAR_INFO_I18N.fields.isStrawbuyer.zh}>
              <Select allowClear options={optionItems(data?.options.yesNoOptions)} />
            </Form.Item>
            <Form.Item name="isGps" label={CAR_INFO_I18N.fields.isGps.zh}>
              <Select allowClear options={optionItems(data?.options.yesNoOptions)} />
            </Form.Item>

            <Form.Item name="vinNbr" label={CAR_INFO_I18N.fields.vinNbr.zh}>
              <Input />
            </Form.Item>
            <Form.Item name="engineNo" label={CAR_INFO_I18N.fields.engineNo.zh}>
              <Input />
            </Form.Item>
            <Form.Item name="assetModelDsc" label={CAR_INFO_I18N.fields.assetModelDsc.zh}>
              <Input />
            </Form.Item>
            <Form.Item name="carYear" label={CAR_INFO_I18N.fields.carYear.zh}>
              <Input />
            </Form.Item>

            <Form.Item name="isReposs" label={CAR_INFO_I18N.fields.isReposs.zh}>
              <Select allowClear options={optionItems(data?.options.yesNoOptions)} />
            </Form.Item>
            <Form.Item name="repossPerson" label={CAR_INFO_I18N.fields.repossPerson.zh}>
              <Input />
            </Form.Item>
            <Form.Item name="isSell" label={CAR_INFO_I18N.fields.isSell.zh}>
              <Select allowClear options={optionItems(data?.options.yesNoOptions)} />
            </Form.Item>
            <Form.Item name="beforeRepossStatus" label={CAR_INFO_I18N.fields.beforeRepossStatus.zh}>
              <Select allowClear options={optionItems(data?.options.beforeRepossStatusOptions)} />
            </Form.Item>

            <Form.Item name="carLocation" label={CAR_INFO_I18N.fields.carLocation.zh}>
              <Input />
            </Form.Item>
            <Form.Item name="carAppearance" label={CAR_INFO_I18N.fields.carAppearance.zh}>
              <Select allowClear options={optionItems(data?.options.carAppearanceOptions)} />
            </Form.Item>
            <Form.Item name="carStatus" label={CAR_INFO_I18N.fields.carStatus.zh}>
              <Select allowClear options={optionItems(data?.options.carStatusOptions)} />
            </Form.Item>
            <Form.Item name="carControlman" label={CAR_INFO_I18N.fields.carControlman.zh}>
              <Select allowClear options={optionItems(data?.options.carControlmanOptions)} />
            </Form.Item>

            <Form.Item name="carControlmanRel" label={CAR_INFO_I18N.fields.carControlmanRel.zh}>
              <Select allowClear options={optionItems(data?.options.carControlmanRelOptions)} />
            </Form.Item>
            <Form.Item name="carControlmanPhone" label={CAR_INFO_I18N.fields.carControlmanPhone.zh}>
              <Input />
            </Form.Item>
            <Form.Item name="carControlmanName" label={CAR_INFO_I18N.fields.carControlmanName.zh}>
              <Input />
            </Form.Item>
            <Form.Item
              name="drivingDistance"
              label={CAR_INFO_I18N.fields.drivingDistance.zh}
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
            >
              <Input />
            </Form.Item>

            <Form.Item
              name="carStatusInfo"
              label={CAR_INFO_I18N.fields.carStatusInfo.zh}
              className={styles.wideItem}
            >
              <TextArea rows={4} />
            </Form.Item>
            <Form.Item
              name="carControlmanAddr"
              label={CAR_INFO_I18N.fields.carControlmanAddr.zh}
              className={styles.wideItem}
            >
              <TextArea rows={4} />
            </Form.Item>
          </div>
        </Form>
      </Card>
    </div>
  );
};

export default CarInfoTab;
