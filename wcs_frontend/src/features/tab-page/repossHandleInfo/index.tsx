import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  createBuyerPrice,
  createEstimate,
  createMemo,
  deleteAttachment,
  deleteBuyerPrice,
  deleteEstimate,
  downloadAttachment,
  getRepossHandleInfoTab,
  saveRepossEntry,
  saveRepossProcess,
  saveRepossPut,
  updateBuyerPrice,
  updateEstimate,
  uploadAttachment,
} from '@/features/tab-page/repossHandleInfo/api';
import type {
  AttachmentRow,
  BuyerPriceRow,
  EstimateRow,
  RepossEntryForm,
  RepossHandleInfoOption,
  RepossHandleInfoTabDto,
  RepossProcessForm,
  RepossPutForm,
} from '@/features/tab-page/repossHandleInfo/types';
import {
  Button,
  Card,
  Descriptions,
  Empty,
  Form,
  Input,
  List,
  Modal,
  Select,
  Skeleton,
  Space,
  Table,
  Tag,
  Upload,
  message,
} from 'antd';
import type { UploadFile } from 'antd/es/upload/interface';
import { createStyles } from 'antd-style';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const { TextArea } = Input;

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  cardBody: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  formGrid: css`
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 0 16px;
  `,
  wideItem: css`
    grid-column: 1 / -1;
  `,
  toolbar: css`
    display: flex;
    justify-content: space-between;
    gap: 12px;
    flex-wrap: wrap;
  `,
  summaryGrid: css`
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 12px;
  `,
  summaryBlock: css`
    padding: 12px;
    border-radius: 8px;
    border: 1px solid ${token.colorBorderSecondary};
    background: ${token.colorFillAlter};
  `,
  summaryLabel: css`
    color: ${token.colorTextSecondary};
    margin-bottom: 6px;
  `,
  summaryValue: css`
    font-size: 18px;
    font-weight: 600;
  `,
  uploadBar: css`
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    align-items: center;
  `,
  readonlyBox: css`
    padding: 8px 12px;
    border-radius: 6px;
    background: ${token.colorFillQuaternary};
    color: ${token.colorTextSecondary};
  `,
}));

type EstimateModalValues = {
  assessCompany?: string;
  assessPrice?: string;
  estimateDate?: string;
  assessRecord?: string;
  assessMode?: string;
};

type BuyerPriceModalValues = {
  buyerName?: string;
  buyerPrice?: string;
  buyerPhone?: string;
  buyerPriceDate?: string;
  buyerPriceMode?: string;
};

const optionItems = (options?: RepossHandleInfoOption[]) =>
  (options ?? []).map((option) => ({
    value: option.value,
    label: option.label,
  }));

const saveBlob = (blob: Blob, fileName: string) => {
  const url = window.URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = fileName;
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  window.URL.revokeObjectURL(url);
};

const RepossHandleInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles, cx } = useStyles();
  const [entryForm] = Form.useForm<RepossEntryForm>();
  const [processForm] = Form.useForm<RepossProcessForm>();
  const [putForm] = Form.useForm<RepossPutForm>();
  const [estimateForm] = Form.useForm<EstimateModalValues>();
  const [buyerPriceForm] = Form.useForm<BuyerPriceModalValues>();
  const [memoForm] = Form.useForm<{ repossMemo: string }>();
  const [data, setData] = useState<RepossHandleInfoTabDto>();
  const [loading, setLoading] = useState(false);
  const [savingSection, setSavingSection] = useState<string>();
  const [estimateModalOpen, setEstimateModalOpen] = useState(false);
  const [editingEstimate, setEditingEstimate] = useState<EstimateRow>();
  const [buyerPriceModalOpen, setBuyerPriceModalOpen] = useState(false);
  const [editingBuyerPrice, setEditingBuyerPrice] = useState<BuyerPriceRow>();
  const [uploading, setUploading] = useState(false);
  const [selectedAtmtType, setSelectedAtmtType] = useState<string>();
  const [uploadFiles, setUploadFiles] = useState<UploadFile[]>([]);

  const caseId = detail.caseId;
  const positionId = detail.positionId ?? undefined;

  const loadData = async () => {
    if (!caseId) {
      return;
    }
    setLoading(true);
    try {
      const result = await getRepossHandleInfoTab(caseId, positionId);
      setData(result);
      entryForm.setFieldsValue(result.repossEntry);
      processForm.setFieldsValue(result.repossProcess);
      putForm.setFieldsValue(result.repossPut);
      memoForm.resetFields();
      setSelectedAtmtType(undefined);
      setUploadFiles([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData();
  }, [caseId, positionId]);

  const editable = data?.editable ?? false;

  const basicItems = useMemo(
    () => [
      { key: 'customerName', label: t('客户姓名'), children: data?.basicInfo.customerName || '-' },
      { key: 'contractNo', label: t('合同号'), children: data?.basicInfo.contractNo || '-' },
      { key: 'occupation', label: t('职业'), children: data?.basicInfo.occupation || '-' },
      { key: 'financedAmt', label: t('融资额'), children: data?.basicInfo.financedAmt || '-' },
      { key: 'cashDepositAmt', label: t('首付款'), children: data?.basicInfo.cashDepositAmt || '-' },
      { key: 'cashDepositPct', label: t('首付比例'), children: data?.basicInfo.cashDepositPct || '-' },
      { key: 'rentalTerms', label: t('租赁期数'), children: data?.basicInfo.rentalTerms || '-' },
      { key: 'paidTerms', label: t('已还期数'), children: data?.basicInfo.paidTerms || '-' },
      { key: 'totalPrincipalOut', label: t('剩余本金'), children: data?.basicInfo.totalPrincipalOut || '-' },
      { key: 'debtInt', label: t('拖欠利息'), children: data?.basicInfo.debtInt || '-' },
      { key: 'etPenaltyEt', label: t('罚息'), children: data?.basicInfo.etPenaltyEt || '-' },
      { key: 'earlyPayoutCharges', label: t('提前结清费用'), children: data?.basicInfo.earlyPayoutCharges || '-' },
      { key: 'chargeAmt', label: t('催收费'), children: data?.basicInfo.chargeAmt || '-' },
      { key: 'litigationFee', label: t('诉讼费'), children: data?.basicInfo.litigationFee || '-' },
      { key: 'residueTotalAmt', label: t('剩余总欠款'), children: data?.basicInfo.residueTotalAmt || '-' },
    ],
    [data?.basicInfo, t],
  );

  const openEstimateModal = (row?: EstimateRow) => {
    setEditingEstimate(row);
    estimateForm.setFieldsValue({
      assessCompany: row?.assessCompany ?? undefined,
      assessPrice: row?.assessPrice ?? undefined,
      estimateDate: row?.estimateDate ?? undefined,
      assessRecord: row?.assessRecord === '是' ? 'Y' : row?.assessRecord === '否' ? 'N' : undefined,
      assessMode: row?.assessMode ?? undefined,
    });
    setEstimateModalOpen(true);
  };

  const openBuyerPriceModal = (row?: BuyerPriceRow) => {
    setEditingBuyerPrice(row);
    buyerPriceForm.setFieldsValue({
      buyerName: row?.buyerName ?? undefined,
      buyerPrice: row?.buyerPrice ?? undefined,
      buyerPhone: row?.buyerPhone ?? undefined,
      buyerPriceDate: row?.buyerPriceDate ?? undefined,
      buyerPriceMode: row?.buyerPriceMode ?? undefined,
    });
    setBuyerPriceModalOpen(true);
  };

  const handleSaveEntry = async () => {
    const values = await entryForm.validateFields();
    setSavingSection('entry');
    try {
      const saved = await saveRepossEntry({ ...values, caseId: caseId! });
      entryForm.setFieldsValue(saved);
      message.success(t('收车信息已保存'));
      await loadData();
    } finally {
      setSavingSection(undefined);
    }
  };

  const handleSaveProcess = async () => {
    const values = await processForm.validateFields();
    setSavingSection('process');
    try {
      const saved = await saveRepossProcess({ ...values, caseId: caseId! });
      processForm.setFieldsValue(saved);
      message.success(t('车辆处置信息已保存'));
      await loadData();
    } finally {
      setSavingSection(undefined);
    }
  };

  const handleSavePut = async () => {
    const values = await putForm.validateFields();
    setSavingSection('put');
    try {
      const saved = await saveRepossPut({ ...values, caseId: caseId! });
      putForm.setFieldsValue(saved);
      message.success(t('停放信息已保存'));
      await loadData();
    } finally {
      setSavingSection(undefined);
    }
  };

  const handleSubmitEstimate = async () => {
    const values = await estimateForm.validateFields();
    if (!caseId) {
      return;
    }
    setSavingSection('estimate');
    try {
      if (editingEstimate?.estimateId) {
        await updateEstimate(editingEstimate.estimateId, { caseId, ...values });
      } else {
        await createEstimate({ caseId, ...values });
      }
      message.success(t('评估记录已保存'));
      setEstimateModalOpen(false);
      estimateForm.resetFields();
      setEditingEstimate(undefined);
      await loadData();
    } finally {
      setSavingSection(undefined);
    }
  };

  const handleDeleteEstimate = async (row: EstimateRow) => {
    await deleteEstimate(row.estimateId);
    message.success(t('评估记录已删除'));
    await loadData();
  };

  const handleSubmitBuyerPrice = async () => {
    const values = await buyerPriceForm.validateFields();
    if (!caseId) {
      return;
    }
    setSavingSection('buyerPrice');
    try {
      if (editingBuyerPrice?.buyerPriceId) {
        await updateBuyerPrice(editingBuyerPrice.buyerPriceId, { caseId, ...values });
      } else {
        await createBuyerPrice({ caseId, ...values });
      }
      message.success(t('报价记录已保存'));
      setBuyerPriceModalOpen(false);
      buyerPriceForm.resetFields();
      setEditingBuyerPrice(undefined);
      await loadData();
    } finally {
      setSavingSection(undefined);
    }
  };

  const handleDeleteBuyerPrice = async (row: BuyerPriceRow) => {
    await deleteBuyerPrice(row.buyerPriceId);
    message.success(t('报价记录已删除'));
    await loadData();
  };

  const handleCreateMemo = async () => {
    const values = await memoForm.validateFields();
    if (!caseId) {
      return;
    }
    setSavingSection('memo');
    try {
      await createMemo({ caseId, repossMemo: values.repossMemo });
      message.success(t('备注已新增'));
      memoForm.resetFields();
      await loadData();
    } finally {
      setSavingSection(undefined);
    }
  };

  const handleUploadAttachment = async () => {
    if (!caseId) {
      return;
    }
    if (!selectedAtmtType) {
      message.error(t('请选择附件类型'));
      return;
    }
    const file = uploadFiles[0]?.originFileObj;
    if (!file) {
      message.error(t('请选择上传文件'));
      return;
    }
    setUploading(true);
    try {
      await uploadAttachment(caseId, selectedAtmtType, file as File, uploadFiles[0]?.name);
      message.success(t('附件上传成功'));
      setSelectedAtmtType(undefined);
      setUploadFiles([]);
      await loadData();
    } finally {
      setUploading(false);
    }
  };

  const handleDownloadAttachment = async (row: AttachmentRow) => {
    const result = await downloadAttachment(row.atmtId);
    saveBlob(result.blob, result.fileName || row.realName || 'attachment');
  };

  const handleDeleteAttachment = async (row: AttachmentRow) => {
    await deleteAttachment(row.atmtId);
    message.success(t('附件已删除'));
    await loadData();
  };

  if (!caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载车辆处置。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 12 }} />;
  }

  return (
    <div className={styles.root}>
      <Card
        title={t('基本信息')}
        extra={editable ? <Tag color="processing">{t('可编辑')}</Tag> : <Tag>{t('只读')}</Tag>}
      >
        <Descriptions column={3} items={basicItems} />
      </Card>

      <Card title={t('汇总信息')}>
        <div className={styles.summaryGrid}>
          <div className={styles.summaryBlock}>
            <div className={styles.summaryLabel}>{t('红皮书价格')}</div>
            <div className={styles.summaryValue}>{data?.summary.redBookPrice || '-'}</div>
          </div>
          <div className={styles.summaryBlock}>
            <div className={styles.summaryLabel}>{t('平均评估价')}</div>
            <div className={styles.summaryValue}>{data?.summary.averageEstimate || '-'}</div>
          </div>
          <div className={styles.summaryBlock}>
            <div className={styles.summaryLabel}>{t('成交价差额')}</div>
            <div className={styles.summaryValue}>{data?.summary.distanceAmt || '-'}</div>
          </div>
          <div className={styles.summaryBlock}>
            <div className={styles.summaryLabel}>{t('价差比例')}</div>
            <div className={styles.summaryValue}>{data?.summary.distancePercent || '-'}</div>
          </div>
        </div>
      </Card>

      <Card title={t('收车信息')} extra={editable ? <Button type="primary" loading={savingSection === 'entry'} onClick={() => void handleSaveEntry()}>{t('保存')}</Button> : null}>
        <div className={styles.cardBody}>
          <Form form={entryForm} layout="vertical" disabled={!editable}>
            <div className={styles.formGrid}>
              <Form.Item name="vehicleRegNbr" label={t('车牌号')}><Input /></Form.Item>
              <Form.Item name="carStyle" label={t('车型')}><Input /></Form.Item>
              <Form.Item name="vinNbr" label={t('车架号')}><Input /></Form.Item>
              <Form.Item name="color" label={t('颜色')}><Input /></Form.Item>
              <Form.Item name="carEngineNbr" label={t('发动机号')}><Input /></Form.Item>
              <Form.Item name="carSource" label={t('车辆来源')}><Select allowClear options={optionItems(data?.options.carSourceOptions)} /></Form.Item>
              <Form.Item name="signDate" label={t('签收日期')}><Input placeholder="YYYY-MM-DD" /></Form.Item>
              <Form.Item name="keliometer" label={t('公里数')}><Input /></Form.Item>
              <Form.Item name="carPrice" label={t('车辆价格')}><Input /></Form.Item>
              <Form.Item name="idType" label={t('证件类型')}><Select allowClear options={optionItems(data?.options.idTypeOptions)} /></Form.Item>
              <Form.Item name="quantityKey" label={t('钥匙数量')}><Input /></Form.Item>
              <Form.Item name="keyManager" label={t('钥匙保管人')}><Input /></Form.Item>
              <Form.Item name="keyManagerPhone" label={t('保管人电话')}><Input /></Form.Item>
              <Form.Item name="parkingFees" label={t('停车费')}><Input /></Form.Item>
              <Form.Item name="repossPerson" label={t('收车人')}><Input /></Form.Item>
              <Form.Item name="parkingLocation" label={t('停放地点')}><Input /></Form.Item>
              <Form.Item name="parkingCity" label={t('停放城市')}><Input /></Form.Item>
              <Form.Item name="parkingStationPro" label={t('停放属性')}><Select allowClear options={optionItems(data?.options.parkingStationProOptions)} /></Form.Item>
              <Form.Item name="parkingStationInfo" label={t('停放点说明')}><Input /></Form.Item>
              <Form.Item name="repossDate" label={t('收车日期')}><Input placeholder="YYYY-MM-DD" /></Form.Item>
              <Form.Item name="repossDays" label={t('收车天数')}><Input /></Form.Item>
              <Form.Item name="carSituation" label={t('车辆状况')} className={styles.wideItem}><TextArea rows={3} /></Form.Item>
              <Form.Item name="custRemainGoods" label={t('客户遗留物品')} className={styles.wideItem}><TextArea rows={3} /></Form.Item>
            </div>
          </Form>
        </div>
      </Card>

      <Card title={t('车辆处置信息')} extra={editable ? <Button type="primary" loading={savingSection === 'process'} onClick={() => void handleSaveProcess()}>{t('保存')}</Button> : null}>
        <div className={styles.cardBody}>
          <Form form={processForm} layout="vertical" disabled={!editable}>
            <div className={styles.formGrid}>
              <Form.Item name="collectionPart" label={t('收车部位')}><Input /></Form.Item>
              <Form.Item name="collectionPartInfo" label={t('收车部位说明')}><Input /></Form.Item>
              <Form.Item name="repossInfoOperator" label={t('经办人')}><Input /></Form.Item>
              <Form.Item name="clinchPrice" label={t('成交价')}><Input /></Form.Item>
              <Form.Item label={t('最高报价')}><Input value={processForm.getFieldValue('highestPrice') || ''} disabled /></Form.Item>
              <Form.Item name="carSellTime" label={t('卖车时间')}><Input placeholder="YYYY-MM-DD" /></Form.Item>
              <Form.Item label={t('卖车天数')}><Input value={processForm.getFieldValue('sellVehicleDays') || ''} disabled /></Form.Item>
              <Form.Item label={t('偏离标准卖车天数')}><Input value={processForm.getFieldValue('daysFromStandardSell') || ''} disabled /></Form.Item>
              <Form.Item name="carHandleMode" label={t('处置方式')}><Select allowClear options={optionItems(data?.options.carHandleModeOptions)} /></Form.Item>
              <Form.Item name="carPutTime" label={t('车辆停放时间')}><Input placeholder="YYYY-MM-DD" /></Form.Item>
              <Form.Item name="dischargeMode" label={t('清偿方式')}><Input /></Form.Item>
              <Form.Item name="buyerName" label={t('买方姓名')}><Input /></Form.Item>
              <Form.Item name="buyerPhone" label={t('买方电话')}><Input /></Form.Item>
              <Form.Item name="buyerId" label={t('买方证件号')}><Input /></Form.Item>
              <Form.Item name="buyerWorkUnit" label={t('买方工作单位')}><Input /></Form.Item>
              <Form.Item name="reduceFees" label={t('减免费用')}><Input /></Form.Item>
              <Form.Item name="reduceInt" label={t('减免利息')}><Input /></Form.Item>
              <Form.Item name="writeOffInt" label={t('核销利息')}><Input /></Form.Item>
              <Form.Item name="writeOffBalance" label={t('核销本金')}><Input /></Form.Item>
              <Form.Item label={t('成交价差额')}><Input value={processForm.getFieldValue('distanceAmt') || ''} disabled /></Form.Item>
              <Form.Item name="isSeal" label={t('是否封存')}><Select allowClear options={optionItems(data?.options.booleanOptions)} /></Form.Item>
              <Form.Item name="handoverWish" label={t('是否愿意交车')}><Select allowClear options={optionItems(data?.options.booleanOptions)} /></Form.Item>
              <Form.Item name="signContract" label={t('是否签约')}><Input /></Form.Item>
              <Form.Item name="debtExpect" label={t('债务预期')}><Input /></Form.Item>
              <Form.Item name="sellDebtAgio" label={t('卖车债务折让')}><Input /></Form.Item>
              <Form.Item name="estimateValue" label={t('评估结论')}><Input /></Form.Item>
              <Form.Item name="sealPartInfo" label={t('封存说明')} className={styles.wideItem}><TextArea rows={3} /></Form.Item>
              <Form.Item name="violateRegulationInfo" label={t('违章信息')} className={styles.wideItem}><TextArea rows={3} /></Form.Item>
            </div>
          </Form>
        </div>
      </Card>

      <Card title={t('停放信息')} extra={editable ? <Button type="primary" loading={savingSection === 'put'} onClick={() => void handleSavePut()}>{t('保存')}</Button> : null}>
        <div className={styles.cardBody}>
          <Form form={putForm} layout="vertical" disabled={!editable}>
            <div className={styles.formGrid}>
              <Form.Item name="takerName" label={t('接收人')}><Input /></Form.Item>
              <Form.Item name="takerId" label={t('接收人工号')}><Input /></Form.Item>
              <Form.Item name="takerPhone" label={t('接收人电话')}><Input /></Form.Item>
              <Form.Item name="approver" label={t('审批人')}><Input /></Form.Item>
              <Form.Item name="stopStation" label={t('停放站点')}><Input /></Form.Item>
              <Form.Item name="vehicleKeyQuantity" label={t('车辆钥匙数量')}><Input /></Form.Item>
              <Form.Item name="keyStation" label={t('钥匙停放地点')}><Input /></Form.Item>
              <Form.Item name="vehicleColor" label={t('车辆颜色')}><Input /></Form.Item>
              <Form.Item name="kilometer" label={t('里程')}><Input /></Form.Item>
              <Form.Item name="vehicleSituation" label={t('车辆情况')} className={styles.wideItem}><TextArea rows={3} /></Form.Item>
            </div>
          </Form>
          <div className={styles.readonlyBox}>
            {t('签约情况')}: {data?.repossPut.signContract || '-'} | {t('违章信息')}: {data?.repossPut.violateRegulationInfo || '-'}
          </div>
        </div>
      </Card>

      <Card
        title={t('第三方评估')}
        extra={editable ? <Button type="primary" onClick={() => openEstimateModal()}>{t('新增评估')}</Button> : null}
      >
        <Table<EstimateRow>
          size="small"
          pagination={false}
          rowKey="estimateId"
          dataSource={data?.estimates ?? []}
          locale={{ emptyText: t('暂无评估记录') }}
          columns={[
            { title: t('评估公司'), dataIndex: 'assessCompany' },
            { title: t('评估价格'), dataIndex: 'assessPrice' },
            { title: t('评估日期'), dataIndex: 'estimateDate' },
            { title: t('有无评估报告'), dataIndex: 'assessRecord' },
            { title: t('评估方式'), dataIndex: 'assessMode' },
            {
              title: t('操作'),
              render: (_, row) =>
                editable ? (
                  <Space>
                    <Button type="link" onClick={() => openEstimateModal(row)}>{t('编辑')}</Button>
                    <Button type="link" danger onClick={() => void handleDeleteEstimate(row)}>{t('删除')}</Button>
                  </Space>
                ) : '-',
            },
          ]}
        />
      </Card>

      <Card
        title={t('买家报价')}
        extra={editable ? <Button type="primary" onClick={() => openBuyerPriceModal()}>{t('新增报价')}</Button> : null}
      >
        <Table<BuyerPriceRow>
          size="small"
          pagination={false}
          rowKey="buyerPriceId"
          dataSource={data?.buyerPrices ?? []}
          locale={{ emptyText: t('暂无买家报价') }}
          columns={[
            { title: t('报价人'), dataIndex: 'buyerName' },
            { title: t('报价'), dataIndex: 'buyerPrice' },
            { title: t('联系电话'), dataIndex: 'buyerPhone' },
            { title: t('报价日期'), dataIndex: 'buyerPriceDate' },
            { title: t('报价模式'), dataIndex: 'buyerPriceModeLabel' },
            {
              title: t('操作'),
              render: (_, row) =>
                editable ? (
                  <Space>
                    <Button type="link" onClick={() => openBuyerPriceModal(row)}>{t('编辑')}</Button>
                    <Button type="link" danger onClick={() => void handleDeleteBuyerPrice(row)}>{t('删除')}</Button>
                  </Space>
                ) : '-',
            },
          ]}
        />
      </Card>

      <Card title={t('备注')}>
        <div className={styles.cardBody}>
          {editable ? (
            <Form form={memoForm} layout="vertical">
              <Form.Item name="repossMemo" label={t('新增备注')} rules={[{ required: true, message: t('请输入备注内容') }]}>
                <TextArea rows={4} maxLength={500} showCount />
              </Form.Item>
              <Button type="primary" loading={savingSection === 'memo'} onClick={() => void handleCreateMemo()}>
                {t('提交备注')}
              </Button>
            </Form>
          ) : null}
          <List
            dataSource={data?.memos ?? []}
            locale={{ emptyText: t('暂无备注') }}
            renderItem={(item) => (
              <List.Item>
                <List.Item.Meta
                  title={`${item.operator || '-'} · ${item.createTime || '-'}`}
                  description={item.memoContent || '-'}
                />
              </List.Item>
            )}
          />
        </div>
      </Card>

      <Card title={t('附件')}>
        <div className={styles.cardBody}>
          {editable ? (
            <div className={styles.uploadBar}>
              <Select
                allowClear
                style={{ width: 240 }}
                value={selectedAtmtType}
                onChange={setSelectedAtmtType}
                placeholder={t('请选择附件类型')}
                options={optionItems(data?.options.attachmentTypeOptions)}
              />
              <Upload
                beforeUpload={() => false}
                fileList={uploadFiles}
                maxCount={1}
                onChange={(info) => setUploadFiles(info.fileList)}
              >
                <Button>{t('选择文件')}</Button>
              </Upload>
              <Button type="primary" loading={uploading} onClick={() => void handleUploadAttachment()}>
                {t('上传附件')}
              </Button>
            </div>
          ) : null}
          <Table<AttachmentRow>
            size="small"
            pagination={false}
            rowKey="atmtId"
            dataSource={data?.attachments ?? []}
            locale={{ emptyText: t('暂无附件') }}
            columns={[
              { title: t('附件类型'), dataIndex: 'atmtTypeName' },
              { title: t('文件名'), dataIndex: 'realName' },
              { title: t('上传人'), dataIndex: 'uploadUserId' },
              { title: t('岗位'), dataIndex: 'uploadPosition' },
              { title: t('上传时间'), dataIndex: 'uploadTime' },
              {
                title: t('操作'),
                render: (_, row) => (
                  <Space>
                    <Button type="link" onClick={() => void handleDownloadAttachment(row)}>{t('下载')}</Button>
                    {editable ? <Button type="link" danger onClick={() => void handleDeleteAttachment(row)}>{t('删除')}</Button> : null}
                  </Space>
                ),
              },
            ]}
          />
        </div>
      </Card>

      <Modal
        open={estimateModalOpen}
        title={editingEstimate ? t('编辑评估') : t('新增评估')}
        onCancel={() => {
          setEstimateModalOpen(false);
          setEditingEstimate(undefined);
          estimateForm.resetFields();
        }}
        onOk={() => void handleSubmitEstimate()}
        confirmLoading={savingSection === 'estimate'}
      >
        <Form form={estimateForm} layout="vertical">
          <Form.Item name="assessCompany" label={t('评估公司')} rules={[{ required: true, message: t('请选择评估公司') }]}>
            <Select showSearch options={optionItems(data?.options.assessCompanyOptions)} />
          </Form.Item>
          <Form.Item name="assessPrice" label={t('评估价格')}>
            <Input />
          </Form.Item>
          <Form.Item name="estimateDate" label={t('评估日期')}>
            <Input placeholder="YYYY-MM-DD" />
          </Form.Item>
          <Form.Item name="assessRecord" label={t('有无评估报告')}>
            <Select allowClear options={optionItems(data?.options.booleanOptions)} />
          </Form.Item>
          <Form.Item name="assessMode" label={t('评估方式')}>
            <Select allowClear options={optionItems(data?.options.assessModeOptions)} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        open={buyerPriceModalOpen}
        title={editingBuyerPrice ? t('编辑报价') : t('新增报价')}
        onCancel={() => {
          setBuyerPriceModalOpen(false);
          setEditingBuyerPrice(undefined);
          buyerPriceForm.resetFields();
        }}
        onOk={() => void handleSubmitBuyerPrice()}
        confirmLoading={savingSection === 'buyerPrice'}
      >
        <Form form={buyerPriceForm} layout="vertical">
          <Form.Item name="buyerName" label={t('报价人')} rules={[{ required: true, message: t('请输入报价人') }]}>
            <Input />
          </Form.Item>
          <Form.Item name="buyerPrice" label={t('报价')}>
            <Input />
          </Form.Item>
          <Form.Item name="buyerPhone" label={t('联系电话')}>
            <Input />
          </Form.Item>
          <Form.Item name="buyerPriceDate" label={t('报价日期')}>
            <Input placeholder="YYYY-MM-DD" />
          </Form.Item>
          <Form.Item name="buyerPriceMode" label={t('报价模式')}>
            <Select allowClear options={optionItems(data?.options.buyerPriceModeOptions)} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default RepossHandleInfoTab;
