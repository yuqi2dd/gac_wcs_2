import {
  type ProColumns,
  ProForm,
  ProFormDatePicker,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import { FieldGrid } from '@/components/FieldGrid';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { BuyerPriceFormModal } from '@/features/tab-page/repossHandleInfo/BuyerPriceFormModal';
import { EstimateFormModal } from '@/features/tab-page/repossHandleInfo/EstimateFormModal';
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
  MemoRow,
  RepossEntryForm,
  RepossHandleInfoOption,
  RepossHandleInfoTabDto,
  RepossProcessForm,
  RepossPutForm,
  SaveBuyerPriceRequest,
  SaveEstimateRequest,
} from '@/features/tab-page/repossHandleInfo/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { saveBlob } from '@/utils/file';
import type { UploadFile } from 'antd/es/upload/interface';
import {
  Button,
  Card,
  Empty,
  Form,
  Input,
  Select,
  Skeleton,
  Space,
  Tag,
  Upload,
  message,
} from 'antd';
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const EMPTY_OPTIONS = {
  carSourceOptions: [],
  idTypeOptions: [],
  parkingStationProOptions: [],
  carHandleModeOptions: [],
  assessModeOptions: [],
  buyerPriceModeOptions: [],
  assessCompanyOptions: [],
  attachmentTypeOptions: [],
  booleanOptions: [],
};

const optionItems = (options?: RepossHandleInfoOption[]) =>
  (options ?? []).map((option) => ({
    value: option.value,
    label: option.label,
  }));

const RepossHandleInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({
  detail,
}) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [entryForm] = Form.useForm<RepossEntryForm>();
  const [processForm] = Form.useForm<RepossProcessForm>();
  const [putForm] = Form.useForm<RepossPutForm>();
  const [estimateForm] = Form.useForm<SaveEstimateRequest>();
  const [buyerPriceForm] = Form.useForm<SaveBuyerPriceRequest>();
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

  const caseId = detail.caseId ?? undefined;
  const positionId = detail.positionId ?? undefined;
  const tableLocale = useMemo(() => ({ emptyText: t('暂无数据') }), [t]);

  const loadData = useCallback(async () => {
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
  }, [caseId, positionId]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const editable = data?.editable ?? false;
  const options = data?.options ?? EMPTY_OPTIONS;

  const openEstimateModal = (row?: EstimateRow) => {
    setEditingEstimate(row);
    estimateForm.resetFields();
    estimateForm.setFieldsValue({
      assessCompany: row?.assessCompany ?? undefined,
      assessPrice: row?.assessPrice ?? undefined,
      estimateDate: row?.estimateDate ?? undefined,
      assessRecord:
        row?.assessRecord === '是' ? 'Y' : row?.assessRecord === '否' ? 'N' : undefined,
      assessMode: row?.assessMode ?? undefined,
    });
    setEstimateModalOpen(true);
  };

  const closeEstimateModal = () => {
    setEstimateModalOpen(false);
    setEditingEstimate(undefined);
    estimateForm.resetFields();
  };

  const openBuyerPriceModal = (row?: BuyerPriceRow) => {
    setEditingBuyerPrice(row);
    buyerPriceForm.resetFields();
    buyerPriceForm.setFieldsValue({
      buyerName: row?.buyerName ?? undefined,
      buyerPrice: row?.buyerPrice ?? undefined,
      buyerPhone: row?.buyerPhone ?? undefined,
      buyerPriceDate: row?.buyerPriceDate ?? undefined,
      buyerPriceMode: row?.buyerPriceMode ?? undefined,
    });
    setBuyerPriceModalOpen(true);
  };

  const closeBuyerPriceModal = () => {
    setBuyerPriceModalOpen(false);
    setEditingBuyerPrice(undefined);
    buyerPriceForm.resetFields();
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
    const payload: SaveEstimateRequest = {
      caseId,
      assessCompany: values.assessCompany,
      assessPrice: values.assessPrice,
      estimateDate: values.estimateDate,
      assessRecord: values.assessRecord,
      assessMode: values.assessMode,
    };
    setSavingSection('estimate');
    try {
      if (editingEstimate?.estimateId) {
        await updateEstimate(editingEstimate.estimateId, payload);
      } else {
        await createEstimate(payload);
      }
      message.success(t('评估记录已保存'));
      closeEstimateModal();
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
    const payload: SaveBuyerPriceRequest = {
      caseId,
      buyerName: values.buyerName,
      buyerPrice: values.buyerPrice,
      buyerPhone: values.buyerPhone,
      buyerPriceDate: values.buyerPriceDate,
      buyerPriceMode: values.buyerPriceMode,
    };
    setSavingSection('buyerPrice');
    try {
      if (editingBuyerPrice?.buyerPriceId) {
        await updateBuyerPrice(editingBuyerPrice.buyerPriceId, payload);
      } else {
        await createBuyerPrice(payload);
      }
      message.success(t('报价记录已保存'));
      closeBuyerPriceModal();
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

  const estimateColumns = useMemo<ProColumns<EstimateRow>[]>(
    () => [
      { title: t('评估公司'), dataIndex: 'assessCompany' },
      { title: t('评估价格'), dataIndex: 'assessPrice' },
      { title: t('评估日期'), dataIndex: 'estimateDate' },
      { title: t('有无评估报告'), dataIndex: 'assessRecord' },
      { title: t('评估方式'), dataIndex: 'assessMode' },
      {
        title: t('操作'),
        render: (_, row) =>
          editable ? (
            <Space size={4}>
              <Button type="link" size="small" onClick={() => openEstimateModal(row)}>
                {t('编辑')}
              </Button>
              <Button
                type="link"
                size="small"
                danger
                onClick={() => void handleDeleteEstimate(row)}
              >
                {t('删除')}
              </Button>
            </Space>
          ) : null,
      },
    ],
    [editable, t],
  );

  const buyerPriceColumns = useMemo<ProColumns<BuyerPriceRow>[]>(
    () => [
      { title: t('报价人'), dataIndex: 'buyerName' },
      { title: t('报价'), dataIndex: 'buyerPrice' },
      { title: t('联系电话'), dataIndex: 'buyerPhone' },
      { title: t('报价日期'), dataIndex: 'buyerPriceDate' },
      { title: t('报价模式'), dataIndex: 'buyerPriceModeLabel' },
      {
        title: t('操作'),
        render: (_, row) =>
          editable ? (
            <Space size={4}>
              <Button type="link" size="small" onClick={() => openBuyerPriceModal(row)}>
                {t('编辑')}
              </Button>
              <Button
                type="link"
                size="small"
                danger
                onClick={() => void handleDeleteBuyerPrice(row)}
              >
                {t('删除')}
              </Button>
            </Space>
          ) : null,
      },
    ],
    [editable, t],
  );

  const memoColumns = useMemo<ProColumns<MemoRow>[]>(
    () => [
      { title: t('操作用户'), dataIndex: 'operator', width: 160 },
      { title: t('操作时间'), dataIndex: 'createTime', width: 180 },
      { title: t('备注内容'), dataIndex: 'memoContent', ellipsis: true },
    ],
    [t],
  );

  const attachmentColumns = useMemo<ProColumns<AttachmentRow>[]>(
    () => [
      { title: t('附件类型'), dataIndex: 'atmtTypeName' },
      { title: t('文件名'), dataIndex: 'realName', ellipsis: true },
      { title: t('上传人'), dataIndex: 'uploadUserId' },
      { title: t('岗位'), dataIndex: 'uploadPosition' },
      { title: t('上传时间'), dataIndex: 'uploadTime', width: 180 },
      {
        title: t('操作'),
        render: (_, row) => (
          <Space size={4}>
            <Button
              type="link"
              size="small"
              onClick={() => void handleDownloadAttachment(row)}
            >
              {t('下载')}
            </Button>
            {editable ? (
              <Button
                type="link"
                size="small"
                danger
                onClick={() => void handleDeleteAttachment(row)}
              >
                {t('删除')}
              </Button>
            ) : null}
          </Space>
        ),
      },
    ],
    [editable, t],
  );

  if (!caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载车辆处置。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <>
      <div className={styles.root}>
        <Card
          title={t('基本信息')}
          size="small"
          extra={
            editable ? (
              <Tag color="processing">{t('可编辑')}</Tag>
            ) : (
              <Tag>{t('只读')}</Tag>
            )
          }
        >
          <FieldGrid
            fields={[
              { label: '客户姓名', value: data?.basicInfo.customerName },
              { label: '合同号', value: data?.basicInfo.contractNo },
              { label: '职业', value: data?.basicInfo.occupation },
              { label: '融资额', value: data?.basicInfo.financedAmt },
              { label: '首付款', value: data?.basicInfo.cashDepositAmt },
              { label: '首付比例', value: data?.basicInfo.cashDepositPct },
              { label: '租赁期数', value: data?.basicInfo.rentalTerms },
              { label: '已还期数', value: data?.basicInfo.paidTerms },
              { label: '剩余本金', value: data?.basicInfo.totalPrincipalOut },
              { label: '拖欠利息', value: data?.basicInfo.debtInt },
              { label: '罚息', value: data?.basicInfo.etPenaltyEt },
              { label: '提前结清费用', value: data?.basicInfo.earlyPayoutCharges },
              { label: '催收费', value: data?.basicInfo.chargeAmt },
              { label: '诉讼费', value: data?.basicInfo.litigationFee },
              { label: '剩余总欠款', value: data?.basicInfo.residueTotalAmt },
            ]}
          />
        </Card>

        <Card title={t('汇总信息')} size="small">
          <FieldGrid
            fields={[
              { label: '红皮书价格', value: data?.summary.redBookPrice },
              { label: '平均评估价', value: data?.summary.averageEstimate },
              { label: '成交价差额', value: data?.summary.distanceAmt },
              { label: '价差比例', value: data?.summary.distancePercent },
            ]}
          />
        </Card>

        <Card
          title={t('收车信息')}
          size="small"
          extra={
            editable ? (
              <Button
                type="primary"
                size="small"
                loading={savingSection === 'entry'}
                onClick={() => void handleSaveEntry()}
              >
                {t('保存')}
              </Button>
            ) : null
          }
        >
          <ProForm<RepossEntryForm>
            form={entryForm}
            submitter={false}
            disabled={!editable}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={{ xs: 12, md: 8, xl: 4 }}
          >
            <ProFormText name="vehicleRegNbr" label={t('车牌号')} />
            <ProFormText name="carStyle" label={t('车型')} />
            <ProFormText name="vinNbr" label={t('车架号')} />
            <ProFormText name="color" label={t('颜色')} />
            <ProFormText name="carEngineNbr" label={t('发动机号')} />
            <ProFormSelect
              name="carSource"
              label={t('车辆来源')}
              options={optionItems(options.carSourceOptions)}
              fieldProps={{ allowClear: true }}
            />
            <ProFormDatePicker name="signDate" label={t('签收日期')} />
            <ProFormText name="keliometer" label={t('公里数')} />
            <ProFormText name="carPrice" label={t('车辆价格')} />
            <ProFormSelect
              name="idType"
              label={t('证件类型')}
              options={optionItems(options.idTypeOptions)}
              fieldProps={{ allowClear: true }}
            />
            <ProFormText name="quantityKey" label={t('钥匙数量')} />
            <ProFormText name="keyManager" label={t('钥匙保管人')} />
            <ProFormText name="keyManagerPhone" label={t('保管人电话')} />
            <ProFormText name="parkingFees" label={t('停车费')} />
            <ProFormText name="repossPerson" label={t('收车人')} />
            <ProFormText name="parkingLocation" label={t('停放地点')} />
            <ProFormText name="parkingCity" label={t('停放城市')} />
            <ProFormSelect
              name="parkingStationPro"
              label={t('停放属性')}
              options={optionItems(options.parkingStationProOptions)}
              fieldProps={{ allowClear: true }}
            />
            <ProFormText name="parkingStationInfo" label={t('停放点说明')} />
            <ProFormDatePicker name="repossDate" label={t('收车日期')} />
            <ProFormText name="repossDays" label={t('收车天数')} />
            <ProFormTextArea
              name="carSituation"
              label={t('车辆状况')}
              colProps={{ xs: 24, md: 8, xl: 8 }}
              fieldProps={{ rows: 3 }}
            />
            <ProFormTextArea
              name="custRemainGoods"
              label={t('客户遗留物品')}
              colProps={{ xs: 24, md: 8, xl: 8 }}
              fieldProps={{ rows: 3 }}
            />
          </ProForm>
        </Card>

        <Card
          title={t('车辆处置信息')}
          size="small"
          extra={
            editable ? (
              <Button
                type="primary"
                size="small"
                loading={savingSection === 'process'}
                onClick={() => void handleSaveProcess()}
              >
                {t('保存')}
              </Button>
            ) : null
          }
        >
          <ProForm<RepossProcessForm>
            form={processForm}
            submitter={false}
            disabled={!editable}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={{ xs: 12, md: 8, xl: 4 }}
          >
            <ProFormText name="collectionPart" label={t('收车部位')} />
            <ProFormText name="collectionPartInfo" label={t('收车部位说明')} />
            <ProFormText name="repossInfoOperator" label={t('经办人')} />
            <ProFormText name="clinchPrice" label={t('成交价')} />
            <ProFormText
              name="highestPrice"
              label={t('最高报价')}
              fieldProps={{ disabled: true }}
            />
            <ProFormDatePicker name="carSellTime" label={t('卖车时间')} />
            <ProFormText
              name="sellVehicleDays"
              label={t('卖车天数')}
              fieldProps={{ disabled: true }}
            />
            <ProFormText
              name="daysFromStandardSell"
              label={t('偏离标准卖车天数')}
              fieldProps={{ disabled: true }}
            />
            <ProFormSelect
              name="carHandleMode"
              label={t('处置方式')}
              options={optionItems(options.carHandleModeOptions)}
              fieldProps={{ allowClear: true }}
            />
            <ProFormDatePicker name="carPutTime" label={t('车辆停放时间')} />
            <ProFormText name="dischargeMode" label={t('清偿方式')} />
            <ProFormText name="buyerName" label={t('买方姓名')} />
            <ProFormText name="buyerPhone" label={t('买方电话')} />
            <ProFormText name="buyerId" label={t('买方证件号')} />
            <ProFormText name="buyerWorkUnit" label={t('买方工作单位')} />
            <ProFormText name="reduceFees" label={t('减免费用')} />
            <ProFormText name="reduceInt" label={t('减免利息')} />
            <ProFormText name="writeOffInt" label={t('核销利息')} />
            <ProFormText name="writeOffBalance" label={t('核销本金')} />
            <ProFormText
              name="distanceAmt"
              label={t('成交价差额')}
              fieldProps={{ disabled: true }}
            />
            <ProFormSelect
              name="isSeal"
              label={t('是否封存')}
              options={optionItems(options.booleanOptions)}
              fieldProps={{ allowClear: true }}
            />
            <ProFormSelect
              name="handoverWish"
              label={t('是否愿意交车')}
              options={optionItems(options.booleanOptions)}
              fieldProps={{ allowClear: true }}
            />
            <ProFormText name="signContract" label={t('是否签约')} />
            <ProFormText name="debtExpect" label={t('债务预期')} />
            <ProFormText name="sellDebtAgio" label={t('卖车债务折让')} />
            <ProFormText name="estimateValue" label={t('评估结论')} />
            <ProFormTextArea
              name="sealPartInfo"
              label={t('封存说明')}
              colProps={{ xs: 24, md: 8, xl: 8 }}
              fieldProps={{ rows: 3 }}
            />
            <ProFormTextArea
              name="violateRegulationInfo"
              label={t('违章信息')}
              colProps={{ xs: 24, md: 8, xl: 8 }}
              fieldProps={{ rows: 3 }}
            />
          </ProForm>
        </Card>

        <Card
          title={t('停放信息')}
          size="small"
          extra={
            editable ? (
              <Button
                type="primary"
                size="small"
                loading={savingSection === 'put'}
                onClick={() => void handleSavePut()}
              >
                {t('保存')}
              </Button>
            ) : null
          }
        >
          <ProForm<RepossPutForm>
            form={putForm}
            submitter={false}
            disabled={!editable}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={{ xs: 12, md: 8, xl: 4 }}
          >
            <ProFormText name="takerName" label={t('接收人')} />
            <ProFormText name="takerId" label={t('接收人工号')} />
            <ProFormText name="takerPhone" label={t('接收人电话')} />
            <ProFormText name="approver" label={t('审批人')} />
            <ProFormText name="stopStation" label={t('停放站点')} />
            <ProFormText name="vehicleKeyQuantity" label={t('车辆钥匙数量')} />
            <ProFormText name="keyStation" label={t('钥匙停放地点')} />
            <ProFormText name="vehicleColor" label={t('车辆颜色')} />
            <ProFormText name="kilometer" label={t('里程')} />
            <ProFormTextArea
              name="vehicleSituation"
              label={t('车辆情况')}
              colProps={{ xs: 24, md: 8, xl: 8 }}
              fieldProps={{ rows: 3 }}
            />
          </ProForm>
          <div
            style={{
              marginTop: 12,
              padding: '8px 12px',
              color: 'rgba(0,0,0,0.45)',
              background: 'rgba(0,0,0,0.02)',
              borderRadius: 6,
            }}
          >
            {t('签约情况')}: {data?.repossPut.signContract || '-'} | {t('违章信息')}:{' '}
            {data?.repossPut.violateRegulationInfo || '-'}
          </div>
        </Card>

        <Card
          title={t('第三方评估')}
          size="small"
          extra={
            editable ? (
              <Button type="primary" size="small" onClick={() => openEstimateModal()}>
                {t('新增评估')}
              </Button>
            ) : null
          }
        >
          <ProTable<EstimateRow>
            rowKey="estimateId"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={{ ...tableLocale, emptyText: t('暂无评估记录') }}
            columns={estimateColumns}
            dataSource={data?.estimates ?? []}
          />
        </Card>

        <Card
          title={t('买家报价')}
          size="small"
          extra={
            editable ? (
              <Button type="primary" size="small" onClick={() => openBuyerPriceModal()}>
                {t('新增报价')}
              </Button>
            ) : null
          }
        >
          <ProTable<BuyerPriceRow>
            rowKey="buyerPriceId"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={{ ...tableLocale, emptyText: t('暂无买家报价') }}
            columns={buyerPriceColumns}
            dataSource={data?.buyerPrices ?? []}
          />
        </Card>

        <Card title={t('备注')} size="small">
          {editable ? (
            <Form form={memoForm} layout="vertical" style={{ marginBottom: 16 }}>
              <Form.Item
                name="repossMemo"
                label={t('新增备注')}
                rules={[{ required: true, message: t('请输入备注内容') }]}
              >
                <Input.TextArea rows={4} maxLength={500} showCount />
              </Form.Item>
              <Button
                type="primary"
                size="small"
                loading={savingSection === 'memo'}
                onClick={() => void handleCreateMemo()}
              >
                {t('提交备注')}
              </Button>
            </Form>
          ) : null}
          <ProTable<MemoRow>
            rowKey="repossMemoId"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={{ ...tableLocale, emptyText: t('暂无备注') }}
            columns={memoColumns}
            dataSource={data?.memos ?? []}
          />
        </Card>

        <Card title={t('附件')} size="small">
          {editable ? (
            <Space wrap style={{ marginBottom: 12 }}>
              <Select
                allowClear
                style={{ width: 240 }}
                value={selectedAtmtType}
                onChange={setSelectedAtmtType}
                placeholder={t('请选择附件类型')}
                options={optionItems(options.attachmentTypeOptions)}
              />
              <Upload
                beforeUpload={() => false}
                fileList={uploadFiles}
                maxCount={1}
                onChange={(info) => setUploadFiles(info.fileList)}
              >
                <Button size="small">{t('选择文件')}</Button>
              </Upload>
              <Button
                type="primary"
                size="small"
                loading={uploading}
                onClick={() => void handleUploadAttachment()}
              >
                {t('上传附件')}
              </Button>
            </Space>
          ) : null}
          <ProTable<AttachmentRow>
            rowKey="atmtId"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={{ ...tableLocale, emptyText: t('暂无附件') }}
            columns={attachmentColumns}
            dataSource={data?.attachments ?? []}
          />
        </Card>
      </div>

      <EstimateFormModal
        open={estimateModalOpen}
        editingRecord={editingEstimate}
        form={estimateForm}
        saving={savingSection === 'estimate'}
        options={options}
        onClose={closeEstimateModal}
        onSubmit={handleSubmitEstimate}
      />

      <BuyerPriceFormModal
        open={buyerPriceModalOpen}
        editingRecord={editingBuyerPrice}
        form={buyerPriceForm}
        saving={savingSection === 'buyerPrice'}
        options={options}
        onClose={closeBuyerPriceModal}
        onSubmit={handleSubmitBuyerPrice}
      />
    </>
  );
};

export default RepossHandleInfoTab;
