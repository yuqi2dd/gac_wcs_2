import {
  type ProColumns,
  ProForm,
  ProFormDatePicker,
  ProFormDateTimePicker,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import { FieldGrid } from '@/components/FieldGrid';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { CfvRecordFormModal } from '@/features/tab-page/cfvInfo/CfvRecordFormModal';
import {
  createCfvInfoRecord,
  deleteCfvInfoRecord,
  getCfvInfoTab,
  saveCfvInfoTab,
  updateCfvInfoRecord,
} from '@/features/tab-page/cfvInfo/api';
import type {
  CfvInfoOptionItem,
  CfvInfoFormData,
  CfvInfoRecordRow,
  CfvInfoRecordSavePayload,
  CfvInfoSavePayload,
  CfvInfoTabDto,
} from '@/features/tab-page/cfvInfo/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import {
  Alert,
  Button,
  Card,
  Empty,
  Form,
  Skeleton,
  Space,
  Tag,
  message,
} from 'antd';
import dayjs from 'dayjs';
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const FORM_COL_PROPS = { xs: 12, md: 8, xl: 4 };
const WIDE_COL_PROPS = { xs: 24, md: 12, xl: 8 };

const CfvInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [form] = Form.useForm<CfvInfoFormData>();
  const [recordForm] = Form.useForm<CfvInfoRecordSavePayload>();

  const [data, setData] = useState<CfvInfoTabDto>();
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [recordSaving, setRecordSaving] = useState(false);
  const [recordModalOpen, setRecordModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState<CfvInfoRecordRow>();

  const caseId = detail.caseId ?? undefined;
  const taskId = detail.taskId;
  const taskCategoryId = detail.taskCategoryId;
  const tableLocale = useMemo(() => ({ emptyText: t('暂无数据') }), [t]);

  const loadData = useCallback(async () => {
    if (!caseId) {
      return;
    }
    setLoading(true);
    try {
      const next = await getCfvInfoTab(caseId, taskId, taskCategoryId);
      setData(next);
      form.setFieldsValue(
        {
          ...(next.form ?? {}),
          ptpDueDate: next.form?.ptpDueDate ? dayjs(next.form.ptpDueDate) : undefined,
          timeLocatedCar: next.form?.timeLocatedCar ? dayjs(next.form.timeLocatedCar) : undefined,
        } as unknown as Partial<CfvInfoFormData>,
      );
    } finally {
      setLoading(false);
    }
  }, [caseId, taskCategoryId, taskId]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const readonly = data?.readonly ?? true;

  const getOptions = useCallback(
    (key?: string) => data?.options?.[key ?? ''] ?? [],
    [data?.options],
  );
  const selectOptions = useCallback(
    (key: string): CfvInfoOptionItem[] =>
      getOptions(key).map((item) => ({ value: item.value, label: item.label })),
    [getOptions],
  );

  const openRecordModal = (record?: CfvInfoRecordRow) => {
    setEditingRecord(record);
    recordForm.resetFields();
    if (record) {
      recordForm.setFieldsValue(
        {
          caseId: caseId!,
          contactedBfVisit: record.contactedBfVisit ?? '',
          visitDate: record.visitDate ? dayjs(record.visitDate) : undefined,
          visitType: record.visitType ?? '',
          odAmountWhenVisit: record.odAmountWhenVisit ?? undefined,
          nextAction: record.nextAction ?? '',
          detailOfNextAction: record.detailOfNextAction ?? '',
          nextReviewDate: record.nextReviewDate ? dayjs(record.nextReviewDate) : undefined,
        } as unknown as Partial<CfvInfoRecordSavePayload>,
      );
    } else {
      recordForm.setFieldsValue({ caseId });
    }
    setRecordModalOpen(true);
  };

  const closeRecordModal = () => {
    setRecordModalOpen(false);
    setEditingRecord(undefined);
    recordForm.resetFields();
  };

  const handleSave = async () => {
    if (!caseId) {
      return;
    }
    const values = await form.validateFields();
    const payload: CfvInfoSavePayload = {
      ...values,
      caseId,
      ptpDueDate: values.ptpDueDate ? dayjs(values.ptpDueDate).format('YYYY-MM-DD') : undefined,
      timeLocatedCar: values.timeLocatedCar ? dayjs(values.timeLocatedCar).format('YYYY-MM-DD HH:mm') : undefined,
    };
    setSaving(true);
    try {
      const next = await saveCfvInfoTab(payload, taskId, taskCategoryId);
      setData(next);
      form.setFieldsValue(
        {
          ...(next.form ?? {}),
          ptpDueDate: next.form?.ptpDueDate ? dayjs(next.form.ptpDueDate) : undefined,
          timeLocatedCar: next.form?.timeLocatedCar ? dayjs(next.form.timeLocatedCar) : undefined,
        } as unknown as Partial<CfvInfoFormData>,
      );
      message.success(t('保存成功'));
    } finally {
      setSaving(false);
    }
  };

  const handleRecordSubmit = async () => {
    const values = await recordForm.validateFields();
    const payload: CfvInfoRecordSavePayload = {
      ...values,
      visitDate: dayjs(values.visitDate).format('YYYY-MM-DD HH:mm'),
      nextReviewDate: dayjs(values.nextReviewDate).format('YYYY-MM-DD'),
    };
    setRecordSaving(true);
    try {
      if (editingRecord?.cfvRecordId) {
        await updateCfvInfoRecord(editingRecord.cfvRecordId, payload);
        message.success(t('家访记录更新成功'));
      } else {
        await createCfvInfoRecord(payload);
        message.success(t('家访记录新增成功'));
      }
      closeRecordModal();
      await loadData();
    } finally {
      setRecordSaving(false);
    }
  };

  const handleDeleteRecord = async (record: CfvInfoRecordRow) => {
    if (!caseId) {
      return;
    }
    await deleteCfvInfoRecord(caseId, record.cfvRecordId);
    message.success(t('删除成功'));
    await loadData();
  };

  const recordColumns = useMemo<ProColumns<CfvInfoRecordRow>[]>(
    () => [
      { title: t('家访前已联系'), dataIndex: 'contactedBfVisitLabel' },
      { title: t('家访时间'), dataIndex: 'visitDate' },
      { title: t('家访地址类型'), dataIndex: 'visitTypeLabel' },
      { title: t('家访日逾期金额'), dataIndex: 'odAmountWhenVisit' },
      { title: t('下一步行动建议'), dataIndex: 'nextActionLabel' },
      {
        title: t('详细行动方案'),
        dataIndex: 'detailOfNextAction',
        ellipsis: true,
        width: 300,
      },
      { title: t('行动效果检验日期'), dataIndex: 'nextReviewDate' },
      {
        title: t('操作'),
        render: (_, record) =>
          readonly ? null : (
            <Space size={4}>
              <Button
                type="link"
                size="small"
                onClick={() => openRecordModal(record)}
              >
                {t('编辑')}
              </Button>
              <Button
                type="link"
                size="small"
                danger
                onClick={() => void handleDeleteRecord(record)}
              >
                {t('删除')}
              </Button>
            </Space>
          ),
      },
    ],
    [readonly, t],
  );

  if (!caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载实地信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <>
      <div className={styles.root}>
        {data?.warningMessage ? (
          <Alert type="warning" showIcon message={t(data.warningMessage)} />
        ) : null}

        <Card
          title={t('基本信息')}
          size="small"
          extra={
            readonly ? (
              <Tag>{t('只读')}</Tag>
            ) : (
              <Tag color="processing">{t('可编辑')}</Tag>
            )
          }
        >
          <FieldGrid
            fields={[
              { label: 'CFV人员', value: data?.summary?.cfvUserName },
              { label: '借款人', value: data?.summary?.borrowerName },
              { label: '合同号', value: data?.summary?.contractNo },
              {
                label: '是否有共申人',
                value:
                  data?.summary?.hasCoApplicant === null ||
                  data?.summary?.hasCoApplicant === undefined
                    ? undefined
                    : data.summary.hasCoApplicant
                      ? t('是')
                      : t('否'),
              },
              {
                label: '是否有担保人',
                value:
                  data?.summary?.hasGuarantor === null ||
                  data?.summary?.hasGuarantor === undefined
                    ? undefined
                    : data.summary.hasGuarantor
                      ? t('是')
                      : t('否'),
              },
              { label: 'CFV分配时间', value: data?.summary?.allocationDate },
            ]}
          />
        </Card>

        <Card title={t('一般信息')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormDigit name="odAmountWhenAlloc" label={t('分配时逾期金额')} fieldProps={{ style: { width: '100%' } }} />
            <ProFormDigit name="odDaysWhenAlloc" label={t('分配时逾期天数')} fieldProps={{ style: { width: '100%' } }} />
          </ProForm>
        </Card>

        <Card title={t('电话号码信息')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="custMobileVerifyRslt" label={t('客户手机核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custHmPhoneVerifyRslt" label={t('客户家庭电话核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custWkPhoneVerifyRslt" label={t('客户单位电话核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="coAplcMobileVerifyRslt" label={t('共申人手机核实结果')} options={selectOptions('phoneVerifyMap1')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="coAplcHmPhoneVerifyRslt" label={t('共申人家庭电话核实结果')} options={selectOptions('phoneVerifyMap1')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="coAplcWkPhoneVerifyRslt" label={t('共申人单位电话核实结果')} options={selectOptions('phoneVerifyMap1')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="guarantorMobileVerifyRslt" label={t('担保人手机核实结果')} options={selectOptions('phoneVerifyMap2')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="guarantorHmPhoneVerifyRslt" label={t('担保人家庭电话核实结果')} options={selectOptions('phoneVerifyMap2')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="guarantorWkPhoneVerifyRslt" label={t('担保人单位电话核实结果')} options={selectOptions('phoneVerifyMap2')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="parentMobileVerifyRslt" label={t('父母手机核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="parentHmPhoneVerifyRslt" label={t('父母家庭电话核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="parentWkPhoneVerifyRslt" label={t('父母单位电话核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="otherMobilesVerifyRslt" label={t('其他联系人手机核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="otherHmPhoneVerifyRslt" label={t('其他联系人家庭电话核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="otherWkPhoneVerifyRslt" label={t('其他联系人单位电话核实结果')} options={selectOptions('phoneVerifyMap0')} fieldProps={{ allowClear: true }} />
          </ProForm>
        </Card>

        <Card title={t('地址状态')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="addtnlStatusOnGmap" label={t('Google Map 是否可精确定位')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custAddrConfirmedOnPhone" label={t('电话确认借款人地址')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custAddrConfirmedOnCfv" label={t('CFV 确认借款人地址')} options={selectOptions('addrVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custLivesInTheAddr" label={t('借款人当前居住状态')} options={selectOptions('livingAddrMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="metCustAtTheAddr" label={t('地址见人情况')} options={selectOptions('meetingStatusMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custLivedInTheAddr" label={t('申请时是否住在该地址')} options={selectOptions('commonMap1')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="aplcWkAddrConfirmedOnCfv" label={t('借款人单位地址确认')} options={selectOptions('addrVerifyMap1')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="coAplcWkAddrCfmOnCfv" label={t('共申人单位地址确认')} options={selectOptions('addrVerifyMap3')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="aplcParentHmAddrCollected" label={t('借款人父母家庭地址获取')} options={selectOptions('addrVerifyMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="aplcParentWkAddrCollected" label={t('借款人父母单位地址获取')} options={selectOptions('addrVerifyMap1')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="coAplcParentHmAddrClct" label={t('共申人父母家庭地址获取')} options={selectOptions('addrVerifyMap2')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="coAplcParentWkAddrClct" label={t('共申人父母单位地址获取')} options={selectOptions('addrVerifyMap3')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="guarantorWkAddrConfirmed" label={t('担保人单位地址确认')} options={selectOptions('addrVerifyMap5')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="guarantorHmAddrConfirmed" label={t('担保人家庭地址确认')} options={selectOptions('addrVerifyMap4')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="guarantorContacted" label={t('是否联系到担保人')} options={selectOptions('commonMap2')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="otherContactsHmAddrClct" label={t('其他联系人家庭地址确认/获取')} options={selectOptions('addrSureMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="otherContactsWkAddrClct" label={t('其他联系人单位地址确认/获取')} options={selectOptions('addrSureMap')} fieldProps={{ allowClear: true }} />
            <ProFormTextArea name="addrOtherInfo" label={t('地址其他信息')} colProps={WIDE_COL_PROPS} fieldProps={{ rows: 3 }} />
          </ProForm>
        </Card>

        <Card title={t('家庭状况')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="maritalStatus" label={t('婚姻状况')} options={selectOptions('maritalStatusMap')} fieldProps={{ allowClear: true }} />
            <ProFormDigit name="peopleInFamily" label={t('家庭人数')} fieldProps={{ style: { width: '100%' } }} />
            <ProFormSelect name="customerSituation" label={t('客户当前情况')} options={selectOptions('customerStatusMap')} fieldProps={{ allowClear: true }} />
          </ProForm>
        </Card>

        <Card title={t('财务状况')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormDigit name="aplcSalary" label={t('借款人月收入')} fieldProps={{ style: { width: '100%' } }} />
            <ProFormDigit name="coAplcSalary" label={t('共申人月收入')} fieldProps={{ style: { width: '100%' } }} />
            <ProFormSelect name="housingStatus" label={t('借款人住房状况')} options={selectOptions('housingStatusMap')} fieldProps={{ allowClear: true }} />
            <ProFormDigit name="monthlyOutgo4OtherLoan" label={t('其他贷款月供金额')} fieldProps={{ style: { width: '100%' } }} />
            <ProFormDigit name="monthlyAvaiIncome" label={t('可支配月收入')} fieldProps={{ style: { width: '100%' } }} />
            <ProFormDigit name="monthlyOutgo4Gsafc" label={t('我司贷款月供金额')} fieldProps={{ style: { width: '100%' } }} />
          </ProForm>
        </Card>

        <Card title={t('PTP承诺还款')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="custType4PhPtp" label={t('电话承诺还款当事人类型')} options={selectOptions('customerTypeMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custPtpOnPhone" label={t('电话承诺还款')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custType4CfvPtp" label={t('实地承诺还款当事人类型')} options={selectOptions('customerTypeMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custPtpOnCfv" label={t('实地承诺还款')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="custRefusedToPay" label={t('是否明确拒绝还款')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormDatePicker name="ptpDueDate" label={t('承诺还款日期')} />
            <ProFormDigit name="ptpAmount" label={t('承诺还款金额')} fieldProps={{ style: { width: '100%' } }} />
          </ProForm>
        </Card>

        <Card title={t('车辆情况')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="carAtHmAddr" label={t('车辆是否在住宅地址')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="carAtWkAddr" label={t('车辆是否在单位地址')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="carIsInHandOfDebtor" label={t('车辆是否在贷款人手上')} options={selectOptions('commonMap1')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="carSituation" label={t('车辆现状')} options={selectOptions('carStatusMap')} fieldProps={{ allowClear: true }} />
            <ProFormDigit name="days3rdPartyCtrlCar" label={t('被第三方控制天数')} fieldProps={{ style: { width: '100%' } }} />
            <ProFormSelect name="cfvLocatedCar" label={t('是否确认车辆位置')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="cfvCfmStickGps" label={t('是否确认已贴 GPS')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormText name="cfvConfirmedCarLctn" label={t('确认车辆确切位置')} />
            <ProFormText name="cfvConfirmedCarKcode" label={t('确认车辆 K 码')} />
            <ProFormDateTimePicker
              name="timeLocatedCar"
              label={t('确认车辆位置时间')}
              fieldProps={{ format: 'YYYY-MM-DD HH:mm' }}
            />
            <ProFormSelect name="custCarEvaluation" label={t('客户目测车辆状况')} options={selectOptions('carEvalMarkMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="cfvCarEvaluation" label={t('CFV目测车辆状况')} options={selectOptions('carEvalMarkMap')} fieldProps={{ allowClear: true }} />
          </ProForm>
        </Card>

        <Card title={t('逾期原因')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="custReasonOfNotPay" label={t('客户自身逾期原因')} options={selectOptions('reasonNotPayMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="cfvReasonOfNotPay" label={t('CFV判断逾期原因')} options={selectOptions('reasonNotPayMap')} fieldProps={{ allowClear: true }} />
            <ProFormTextArea name="detailOfNotPay" label={t('CFV具体逾期原因')} colProps={WIDE_COL_PROPS} fieldProps={{ rows: 4 }} />
          </ProForm>
        </Card>

        <Card title={t('地方仲裁')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="signedAgrChgJrdtn" label={t('是否已签署异地诉讼/仲裁协议')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
          </ProForm>
        </Card>

        <Card title={t('欺诈')} size="small">
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="fraudFlag" label={t('是否欺诈')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="fraudType" label={t('欺诈类型')} options={selectOptions('fraudTypeMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="fraudObjects" label={t('欺诈主体')} options={selectOptions('fraudObjMap')} fieldProps={{ allowClear: true, mode: 'multiple' }} />
            <ProFormSelect name="borrowerWkUnitFake" label={t('申请人工作单位虚假')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="fakeAddrInAplcnForm" label={t('申请时填写地址虚假')} options={selectOptions('commonMap0')} fieldProps={{ allowClear: true }} />
          </ProForm>
        </Card>

        <Card
          title={t('紧急程度')}
          size="small"
          extra={
            !readonly ? (
              <Button
                type="primary"
                size="small"
                loading={saving}
                onClick={() => void handleSave()}
              >
                {t('保存')}
              </Button>
            ) : null
          }
        >
          <ProForm<CfvInfoFormData>
            form={form}
            submitter={false}
            disabled={readonly}
            layout="vertical"
            grid
            rowProps={{ gutter: 16 }}
            colProps={FORM_COL_PROPS}
          >
            <ProFormSelect name="confidenceLevel" label={t('还款信心程度')} options={selectOptions('confidenceLvlMap')} fieldProps={{ allowClear: true }} />
            <ProFormSelect name="emergencyLevel" label={t('案件紧急程度')} options={selectOptions('emergencyLvlMap')} fieldProps={{ allowClear: true }} />
          </ProForm>
        </Card>

        <Card
          title={t('家访情况')}
          size="small"
          extra={
            readonly ? null : (
              <Button
                type="primary"
                size="small"
                onClick={() => openRecordModal()}
              >
                {t('新增家访记录')}
              </Button>
            )
          }
        >
          <ProTable<CfvInfoRecordRow>
            rowKey="cfvRecordId"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={tableLocale}
            columns={recordColumns}
            dataSource={data?.records ?? []}
          />
        </Card>
      </div>

      <CfvRecordFormModal
        open={recordModalOpen}
        editingRecord={editingRecord}
        form={recordForm}
        saving={recordSaving}
        getOptions={getOptions}
        onClose={closeRecordModal}
        onSubmit={handleRecordSubmit}
      />
    </>
  );
};

export default CfvInfoTab;
