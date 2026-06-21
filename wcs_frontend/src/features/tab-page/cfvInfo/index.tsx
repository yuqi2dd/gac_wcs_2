import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  createCfvInfoRecord,
  deleteCfvInfoRecord,
  getCfvInfoTab,
  saveCfvInfoTab,
  updateCfvInfoRecord,
} from '@/features/tab-page/cfvInfo/api';
import type {
  CfvInfoFormData,
  CfvInfoOptionItem,
  CfvInfoRecordRow,
  CfvInfoRecordSavePayload,
  CfvInfoSavePayload,
  CfvInfoTabDto,
} from '@/features/tab-page/cfvInfo/types';
import {
  ProDescriptions,
  ProTable,
  type ProColumns,
  type ProDescriptionsItemProps,
} from '@ant-design/pro-components';
import {
  Alert,
  Button,
  Card,
  Col,
  Empty,
  Form,
  Input,
  InputNumber,
  Modal,
  Row,
  Select,
  Skeleton,
  message,
} from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type FieldType = 'select' | 'text' | 'textarea' | 'number' | 'multi-select';

type FieldConfig = {
  name: keyof CfvInfoFormData;
  label: string;
  type: FieldType;
  optionsKey?: string;
  span?: number;
};

type SectionConfig = {
  title: string;
  fields: FieldConfig[];
};

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  sectionTitle: css`
    margin-bottom: 12px;
    font-size: 15px;
    font-weight: 600;
    color: ${token.colorTextHeading};
  `,
  actions: css`
    display: flex;
    justify-content: center;
  `,
}));

const SECTION_CONFIGS: SectionConfig[] = [
  {
    title: '一般信息',
    fields: [
      { name: 'odAmountWhenAlloc', label: '分配时逾期金额', type: 'number' },
      { name: 'odDaysWhenAlloc', label: '分配时逾期天数', type: 'number' },
    ],
  },
  {
    title: '电话号码信息',
    fields: [
      { name: 'custMobileVerifyRslt', label: '客户手机核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'custHmPhoneVerifyRslt', label: '客户家庭电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'custWkPhoneVerifyRslt', label: '客户单位电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'coAplcMobileVerifyRslt', label: '共申人手机核实结果', type: 'select', optionsKey: 'phoneVerifyMap1' },
      { name: 'coAplcHmPhoneVerifyRslt', label: '共申人家庭电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap1' },
      { name: 'coAplcWkPhoneVerifyRslt', label: '共申人单位电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap1' },
      { name: 'guarantorMobileVerifyRslt', label: '担保人手机核实结果', type: 'select', optionsKey: 'phoneVerifyMap2' },
      { name: 'guarantorHmPhoneVerifyRslt', label: '担保人家庭电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap2' },
      { name: 'guarantorWkPhoneVerifyRslt', label: '担保人单位电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap2' },
      { name: 'parentMobileVerifyRslt', label: '父母手机核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'parentHmPhoneVerifyRslt', label: '父母家庭电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'parentWkPhoneVerifyRslt', label: '父母单位电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'otherMobilesVerifyRslt', label: '其他联系人手机核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'otherHmPhoneVerifyRslt', label: '其他联系人家庭电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
      { name: 'otherWkPhoneVerifyRslt', label: '其他联系人单位电话核实结果', type: 'select', optionsKey: 'phoneVerifyMap0' },
    ],
  },
  {
    title: '地址状态',
    fields: [
      { name: 'addtnlStatusOnGmap', label: 'Google Map 是否可精确定位', type: 'select', optionsKey: 'commonMap0' },
      { name: 'custAddrConfirmedOnPhone', label: '电话确认借款人地址', type: 'select', optionsKey: 'commonMap0' },
      { name: 'custAddrConfirmedOnCfv', label: 'CFV 确认借款人地址', type: 'select', optionsKey: 'addrVerifyMap0' },
      { name: 'custLivesInTheAddr', label: '借款人当前居住状态', type: 'select', optionsKey: 'livingAddrMap' },
      { name: 'metCustAtTheAddr', label: '地址见人情况', type: 'select', optionsKey: 'meetingStatusMap' },
      { name: 'custLivedInTheAddr', label: '申请时是否住在该地址', type: 'select', optionsKey: 'commonMap1' },
      { name: 'aplcWkAddrConfirmedOnCfv', label: '借款人单位地址确认', type: 'select', optionsKey: 'addrVerifyMap1' },
      { name: 'coAplcWkAddrCfmOnCfv', label: '共申人单位地址确认', type: 'select', optionsKey: 'addrVerifyMap3' },
      { name: 'aplcParentHmAddrCollected', label: '借款人父母家庭地址获取', type: 'select', optionsKey: 'addrVerifyMap0' },
      { name: 'aplcParentWkAddrCollected', label: '借款人父母单位地址获取', type: 'select', optionsKey: 'addrVerifyMap1' },
      { name: 'coAplcParentHmAddrClct', label: '共申人父母家庭地址获取', type: 'select', optionsKey: 'addrVerifyMap2' },
      { name: 'coAplcParentWkAddrClct', label: '共申人父母单位地址获取', type: 'select', optionsKey: 'addrVerifyMap3' },
      { name: 'guarantorWkAddrConfirmed', label: '担保人单位地址确认', type: 'select', optionsKey: 'addrVerifyMap5' },
      { name: 'guarantorHmAddrConfirmed', label: '担保人家庭地址确认', type: 'select', optionsKey: 'addrVerifyMap4' },
      { name: 'guarantorContacted', label: '是否联系到担保人', type: 'select', optionsKey: 'commonMap2' },
      { name: 'otherContactsHmAddrClct', label: '其他联系人家庭地址确认/获取', type: 'select', optionsKey: 'addrSureMap' },
      { name: 'otherContactsWkAddrClct', label: '其他联系人单位地址确认/获取', type: 'select', optionsKey: 'addrSureMap' },
      { name: 'addrOtherInfo', label: '地址其他信息', type: 'textarea', span: 24 },
    ],
  },
  {
    title: '家庭状况',
    fields: [
      { name: 'maritalStatus', label: '婚姻状况', type: 'select', optionsKey: 'maritalStatusMap' },
      { name: 'peopleInFamily', label: '家庭人数', type: 'number' },
      { name: 'customerSituation', label: '客户当前情况', type: 'select', optionsKey: 'customerStatusMap' },
    ],
  },
  {
    title: '财务状况',
    fields: [
      { name: 'aplcSalary', label: '借款人月收入', type: 'number' },
      { name: 'coAplcSalary', label: '共申人月收入', type: 'number' },
      { name: 'housingStatus', label: '借款人住房状况', type: 'select', optionsKey: 'housingStatusMap' },
      { name: 'monthlyOutgo4OtherLoan', label: '其他贷款月供金额', type: 'number' },
      { name: 'monthlyAvaiIncome', label: '可支配月收入', type: 'number' },
      { name: 'monthlyOutgo4Gsafc', label: '我司贷款月供金额', type: 'number' },
    ],
  },
  {
    title: 'PTP承诺还款',
    fields: [
      { name: 'custType4PhPtp', label: '电话承诺还款当事人类型', type: 'select', optionsKey: 'customerTypeMap' },
      { name: 'custPtpOnPhone', label: '电话承诺还款', type: 'select', optionsKey: 'commonMap0' },
      { name: 'custType4CfvPtp', label: '实地承诺还款当事人类型', type: 'select', optionsKey: 'customerTypeMap' },
      { name: 'custPtpOnCfv', label: '实地承诺还款', type: 'select', optionsKey: 'commonMap0' },
      { name: 'custRefusedToPay', label: '是否明确拒绝还款', type: 'select', optionsKey: 'commonMap0' },
      { name: 'ptpDueDate', label: '承诺还款日期', type: 'text' },
      { name: 'ptpAmount', label: '承诺还款金额', type: 'number' },
    ],
  },
  {
    title: '车辆情况',
    fields: [
      { name: 'carAtHmAddr', label: '车辆是否在住宅地址', type: 'select', optionsKey: 'commonMap0' },
      { name: 'carAtWkAddr', label: '车辆是否在单位地址', type: 'select', optionsKey: 'commonMap0' },
      { name: 'carIsInHandOfDebtor', label: '车辆是否在贷款人手上', type: 'select', optionsKey: 'commonMap1' },
      { name: 'carSituation', label: '车辆现状', type: 'select', optionsKey: 'carStatusMap' },
      { name: 'days3rdPartyCtrlCar', label: '被第三方控制天数', type: 'number' },
      { name: 'cfvLocatedCar', label: '是否确认车辆位置', type: 'select', optionsKey: 'commonMap0' },
      { name: 'cfvCfmStickGps', label: '是否确认已贴 GPS', type: 'select', optionsKey: 'commonMap0' },
      { name: 'cfvConfirmedCarLctn', label: '确认车辆确切位置', type: 'text' },
      { name: 'cfvConfirmedCarKcode', label: '确认车辆 K 码', type: 'text' },
      { name: 'timeLocatedCar', label: '确认车辆位置时间', type: 'text' },
      { name: 'custCarEvaluation', label: '客户目测车辆状况', type: 'select', optionsKey: 'carEvalMarkMap' },
      { name: 'cfvCarEvaluation', label: 'CFV目测车辆状况', type: 'select', optionsKey: 'carEvalMarkMap' },
    ],
  },
  {
    title: '逾期原因',
    fields: [
      { name: 'custReasonOfNotPay', label: '客户自身逾期原因', type: 'select', optionsKey: 'reasonNotPayMap' },
      { name: 'cfvReasonOfNotPay', label: 'CFV判断逾期原因', type: 'select', optionsKey: 'reasonNotPayMap' },
      { name: 'detailOfNotPay', label: 'CFV具体逾期原因', type: 'textarea', span: 24 },
    ],
  },
  {
    title: '地方仲裁',
    fields: [{ name: 'signedAgrChgJrdtn', label: '是否已签署异地诉讼/仲裁协议', type: 'select', optionsKey: 'commonMap0' }],
  },
  {
    title: '欺诈',
    fields: [
      { name: 'fraudFlag', label: '是否欺诈', type: 'select', optionsKey: 'commonMap0' },
      { name: 'fraudType', label: '欺诈类型', type: 'select', optionsKey: 'fraudTypeMap' },
      { name: 'fraudObjects', label: '欺诈主体', type: 'multi-select', optionsKey: 'fraudObjMap', span: 24 },
      { name: 'borrowerWkUnitFake', label: '申请人工作单位虚假', type: 'select', optionsKey: 'commonMap0' },
      { name: 'fakeAddrInAplcnForm', label: '申请时填写地址虚假', type: 'select', optionsKey: 'commonMap0' },
    ],
  },
  {
    title: '紧急程度',
    fields: [
      { name: 'confidenceLevel', label: '还款信心程度', type: 'select', optionsKey: 'confidenceLvlMap' },
      { name: 'emergencyLevel', label: '案件紧急程度', type: 'select', optionsKey: 'emergencyLvlMap' },
    ],
  },
];

const CfvInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const [form] = Form.useForm<CfvInfoFormData>();
  const [recordForm] = Form.useForm<CfvInfoRecordSavePayload>();
  const [data, setData] = useState<CfvInfoTabDto>();
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [recordSaving, setRecordSaving] = useState(false);
  const [recordModalOpen, setRecordModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState<CfvInfoRecordRow>();

  const loadData = async () => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    try {
      const next = await getCfvInfoTab(detail.caseId, detail.taskId, detail.taskCategoryId);
      setData(next);
      form.setFieldsValue(next.form ?? {});
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData();
  }, [detail.caseId, detail.taskCategoryId, detail.taskId]);

  const summaryColumns = useMemo<ProDescriptionsItemProps<Record<string, unknown>>[]>(
    () => [
      { title: t('CFV人员'), dataIndex: 'cfvUserName' },
      { title: t('借款人'), dataIndex: 'borrowerName' },
      { title: t('合同号'), dataIndex: 'contractNo' },
      {
        title: t('是否有共申人'),
        dataIndex: 'hasCoApplicant',
        renderText: (value) => ((value as boolean) ? t('是') : t('否')),
      },
      {
        title: t('是否有担保人'),
        dataIndex: 'hasGuarantor',
        renderText: (value) => ((value as boolean) ? t('是') : t('否')),
      },
      { title: t('CFV分配时间'), dataIndex: 'allocationDate' },
    ],
    [t],
  );

  const getOptions = (key?: string) => data?.options?.[key ?? ''] ?? [];

  const recordColumns = useMemo<ProColumns<CfvInfoRecordRow>[]>(
    () => [
      { title: t('家访前已联系'), dataIndex: 'contactedBfVisitLabel' },
      { title: t('家访时间'), dataIndex: 'visitDate' },
      { title: t('家访地址类型'), dataIndex: 'visitTypeLabel' },
      { title: t('家访日逾期金额'), dataIndex: 'odAmountWhenVisit' },
      { title: t('下一步行动建议'), dataIndex: 'nextActionLabel' },
      { title: t('详细行动方案'), dataIndex: 'detailOfNextAction', ellipsis: true },
      { title: t('行动效果检验日期'), dataIndex: 'nextReviewDate' },
      {
        title: t('操作'),
        valueType: 'option',
        render: (_, record) =>
          data?.readonly
            ? []
            : [
                <a
                  key="edit"
                  onClick={() => {
                    setEditingRecord(record);
                    recordForm.setFieldsValue({
                      caseId: detail.caseId!,
                      contactedBfVisit: record.contactedBfVisit ?? '',
                      visitDate: record.visitDate ?? '',
                      visitType: record.visitType ?? '',
                      odAmountWhenVisit: record.odAmountWhenVisit ?? undefined,
                      nextAction: record.nextAction ?? '',
                      detailOfNextAction: record.detailOfNextAction ?? '',
                      nextReviewDate: record.nextReviewDate ?? '',
                    });
                    setRecordModalOpen(true);
                  }}
                >
                  {t('编辑')}
                </a>,
                <a
                  key="delete"
                  onClick={async () => {
                    await deleteCfvInfoRecord(detail.caseId!, record.cfvRecordId);
                    message.success(t('删除成功'));
                    await loadData();
                  }}
                >
                  {t('删除')}
                </a>,
              ],
      },
    ],
    [data?.readonly, detail.caseId, recordForm, t],
  );

  const renderField = (field: FieldConfig) => {
    switch (field.type) {
      case 'select':
        return (
          <Select
            allowClear
            disabled={data?.readonly}
            options={getOptions(field.optionsKey).map((item: CfvInfoOptionItem) => ({
              label: item.label,
              value: item.value,
            }))}
          />
        );
      case 'multi-select':
        return (
          <Select
            mode="multiple"
            allowClear
            disabled={data?.readonly}
            options={getOptions(field.optionsKey).map((item: CfvInfoOptionItem) => ({
              label: item.label,
              value: item.value,
            }))}
          />
        );
      case 'textarea':
        return <Input.TextArea rows={4} disabled={data?.readonly} />;
      case 'number':
        return <InputNumber style={{ width: '100%' }} disabled={data?.readonly} />;
      default:
        return <Input disabled={data?.readonly} />;
    }
  };

  const handleSave = async () => {
    if (!detail.caseId) {
      return;
    }
    const values = await form.validateFields();
    setSaving(true);
    try {
      const next = await saveCfvInfoTab(
        {
          caseId: detail.caseId,
          ...values,
        } as CfvInfoSavePayload,
        detail.taskId,
        detail.taskCategoryId,
      );
      setData(next);
      form.setFieldsValue(next.form ?? {});
      message.success(t('保存成功'));
    } finally {
      setSaving(false);
    }
  };

  const handleRecordSubmit = async () => {
    const values = await recordForm.validateFields();
    setRecordSaving(true);
    try {
      if (editingRecord?.cfvRecordId) {
        await updateCfvInfoRecord(editingRecord.cfvRecordId, values);
        message.success(t('家访记录更新成功'));
      } else {
        await createCfvInfoRecord(values);
        message.success(t('家访记录新增成功'));
      }
      setRecordModalOpen(false);
      setEditingRecord(undefined);
      recordForm.resetFields();
      await loadData();
    } finally {
      setRecordSaving(false);
    }
  };

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载实地信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 10 }} />;
  }

  return (
    <div className={styles.root}>
      {data?.warningMessage ? <Alert type="warning" showIcon message={t(data.warningMessage)} /> : null}

      <Card>
        <ProDescriptions
          column={3}
          bordered
          size="small"
          columns={summaryColumns}
          dataSource={data?.summary ?? {}}
        />
      </Card>

      <Form form={form} layout="vertical">
        {SECTION_CONFIGS.map((section) => (
          <Card key={section.title}>
            <div className={styles.sectionTitle}>{t(section.title)}</div>
            <Row gutter={16}>
              {section.fields.map((field) => (
                <Col span={field.span ?? 8} key={String(field.name)}>
                  <Form.Item name={field.name} label={t(field.label)}>
                    {renderField(field)}
                  </Form.Item>
                </Col>
              ))}
            </Row>
          </Card>
        ))}
      </Form>

      <Card>
        <div className={styles.sectionTitle}>{t('家访情况')}</div>
        <ProTable<CfvInfoRecordRow>
          rowKey="cfvRecordId"
          search={false}
          options={false}
          pagination={false}
          columns={recordColumns}
          dataSource={data?.records ?? []}
          toolBarRender={() =>
            data?.readonly
              ? []
              : [
                  <Button
                    key="add"
                    type="primary"
                    onClick={() => {
                      setEditingRecord(undefined);
                      recordForm.setFieldsValue({ caseId: detail.caseId ?? undefined });
                      setRecordModalOpen(true);
                    }}
                  >
                    {t('新增家访记录')}
                  </Button>,
                ]
          }
        />
      </Card>

      {!data?.readonly ? (
        <div className={styles.actions}>
          <Button type="primary" loading={saving} onClick={() => void handleSave()}>
            {t('保存')}
          </Button>
        </div>
      ) : null}

      <Modal
        open={recordModalOpen}
        title={editingRecord ? t('编辑家访记录') : t('新增家访记录')}
        onCancel={() => {
          setRecordModalOpen(false);
          setEditingRecord(undefined);
          recordForm.resetFields();
        }}
        onOk={() => void handleRecordSubmit()}
        confirmLoading={recordSaving}
        destroyOnClose
      >
        <Form form={recordForm} layout="vertical">
          <Form.Item name="caseId" hidden>
            <Input />
          </Form.Item>
          <Form.Item name="contactedBfVisit" label={t('家访前已联系')} rules={[{ required: true }]}>
            <Select
              options={getOptions('commonMap0').map((item: CfvInfoOptionItem) => ({
                label: item.label,
                value: item.value,
              }))}
            />
          </Form.Item>
          <Form.Item name="visitDate" label={t('家访时间')} rules={[{ required: true }]}>
            <Input placeholder="YYYY-MM-DD HH:mm" />
          </Form.Item>
          <Form.Item name="visitType" label={t('家访地址类型')} rules={[{ required: true }]}>
            <Select
              options={getOptions('visitAddrTypeMap').map((item: CfvInfoOptionItem) => ({
                label: item.label,
                value: item.value,
              }))}
            />
          </Form.Item>
          <Form.Item name="odAmountWhenVisit" label={t('家访日逾期金额')}>
            <InputNumber style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="nextAction" label={t('下一步行动建议')} rules={[{ required: true }]}>
            <Select
              options={getOptions('cfvNextActionMap').map((item: CfvInfoOptionItem) => ({
                label: item.label,
                value: item.value,
              }))}
            />
          </Form.Item>
          <Form.Item name="detailOfNextAction" label={t('详细行动方案')}>
            <Input.TextArea rows={4} />
          </Form.Item>
          <Form.Item name="nextReviewDate" label={t('行动效果检验日期')} rules={[{ required: true }]}>
            <Input placeholder="YYYY-MM-DD" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default CfvInfoTab;
