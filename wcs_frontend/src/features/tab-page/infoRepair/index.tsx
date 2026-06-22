import {
  type ProColumns,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import {
  Button,
  Card,
  Empty,
  Form,
  Input,
  Modal,
  message,
  Select,
  Skeleton,
  Space,
} from 'antd';
import { createStyles } from 'antd-style';
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  createInfoRepairAddress,
  createInfoRepairOutsoc,
  createInfoRepairPhone,
  getInfoRepairCities,
  getInfoRepairFeedback,
  getInfoRepairProvinces,
  getInfoRepairTab,
  getInfoRepairTowns,
  saveInfoRepairCarRemark,
  saveInfoRepairFeedback,
  saveInfoRepairStatus,
  searchInfoRepairAdminArea,
  updateInfoRepairAddress,
  updateInfoRepairOutsoc,
  updateInfoRepairPhone,
} from '@/features/tab-page/infoRepair/api';
import type {
  AddressSavePayload,
  FeedbackTarget,
  InfoRepairAddressRow,
  InfoRepairAdminAreaRow,
  InfoRepairFeedbackDetail,
  InfoRepairOutsocRow,
  InfoRepairPhoneRow,
  InfoRepairRegionOption,
  InfoRepairSecurityRow,
  InfoRepairTabDto,
  OutsocSavePayload,
  PhoneSavePayload,
  RecordKind,
} from '@/features/tab-page/infoRepair/types';

const ROLE_LABELS: Record<string, string> = {
  A: '主申',
  B: '共申',
  C: '担保人',
  R: '其他',
};

const VALID_LABELS: Record<string, string> = {
  Y: '有效',
  N: '无效',
  F: '不确定',
};

const OUTSOC_VALID_LABELS: Record<string, string> = {
  'OSTP-Y': '修复电话有效',
  'OSTP-N': '修复电话无效',
  'OSTP-F': '修复电话不确定',
  'OSTA-Y': '修复地址有效',
  'OSTA-N': '修复地址无效',
  'OSTA-F': '修复地址不确定',
};

const REPAIR_STATUS_OPTIONS = [
  { value: 'A', label: '一次修复成功' },
  { value: 'B', label: '一次修复失败' },
  { value: 'C', label: '二次修复成功' },
  { value: 'D', label: '二次修复失败' },
  { value: 'E', label: '外包修复' },
];

const SECURITY_TYPE_LABELS: Record<string, string> = {
  AA: '行政区域',
  SS: '社保',
  AF: '公积金',
};

const ROLE_OPTIONS = Object.entries(ROLE_LABELS).map(([value, label]) => ({
  value,
  label,
}));
const VALID_OPTIONS = Object.entries(VALID_LABELS).map(([value, label]) => ({
  value,
  label,
}));
const OUTSOC_VALID_OPTIONS = Object.entries(OUTSOC_VALID_LABELS).map(
  ([value, label]) => ({
    value,
    label,
  }),
);

const useStyles = createStyles(({ css, token }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 2px;
  `,
  sectionHeader: css`
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-size: 15px;
    font-weight: 600;
    color: ${token.colorTextHeading};
  `,
  sectionActions: css`
    display: flex;
    gap: 8px;
    align-items: center;
  `,
}));

const formatLabel = (
  value?: string | null,
  labels?: Record<string, string>,
) => {
  if (!value) {
    return '-';
  }
  return labels?.[value] ?? value;
};

/**
 * 信息修复页签。
 */
const InfoRepairTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({
  detail,
}) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const [data, setData] = useState<InfoRepairTabDto>();
  const [loading, setLoading] = useState(false);
  const [carRemark, setCarRemark] = useState('');
  const [repairStatus, setRepairStatus] = useState<string>();
  const [savingCarRemark, setSavingCarRemark] = useState(false);
  const [savingStatus, setSavingStatus] = useState(false);
  const [phoneExpanded, setPhoneExpanded] = useState(false);
  const [addressExpanded, setAddressExpanded] = useState(false);
  const [outsocExpanded, setOutsocExpanded] = useState(false);
  const [recordModalOpen, setRecordModalOpen] = useState(false);
  const [recordKind, setRecordKind] = useState<RecordKind>('phone');
  const [editingRecord, setEditingRecord] = useState<
    InfoRepairPhoneRow | InfoRepairAddressRow | InfoRepairOutsocRow
  >();
  const [recordSaving, setRecordSaving] = useState(false);
  const [recordForm] = Form.useForm<
    PhoneSavePayload | AddressSavePayload | OutsocSavePayload
  >();
  const [feedbackModalOpen, setFeedbackModalOpen] = useState(false);
  const [feedbackTarget, setFeedbackTarget] = useState<FeedbackTarget>();
  const [feedbackDetail, setFeedbackDetail] =
    useState<InfoRepairFeedbackDetail>();
  const [feedbackSaving, setFeedbackSaving] = useState(false);
  const [feedbackForm] = Form.useForm<{ isValid: string; remark?: string }>();
  const [provinces, setProvinces] = useState<InfoRepairRegionOption[]>([]);
  const [cities, setCities] = useState<InfoRepairRegionOption[]>([]);
  const [towns, setTowns] = useState<InfoRepairRegionOption[]>([]);
  const [selectedState, setSelectedState] = useState<string>();
  const [selectedCity, setSelectedCity] = useState<string>();
  const [selectedTown, setSelectedTown] = useState<string>();
  const [villageStreet, setVillageStreet] = useState('');
  const [adminSearchResult, setAdminSearchResult] = useState<
    InfoRepairAdminAreaRow[]
  >([]);
  const [adminSearching, setAdminSearching] = useState(false);

  const caseId = detail.caseId ?? undefined;
  const contractNo = detail.contractNo ?? undefined;

  const compactTableLocale = useMemo(
    () => ({
      emptyText: t('暂无数据'),
    }),
    [t],
  );

  const loadData = useCallback(async () => {
    if (!caseId) {
      return;
    }
    setLoading(true);
    try {
      const result = await getInfoRepairTab(caseId, contractNo);
      setData(result);
      setCarRemark(result.carRemark ?? '');
      setRepairStatus(result.repairStatus ?? undefined);
      setAdminSearchResult(result.adminAreas ?? []);
    } finally {
      setLoading(false);
    }
  }, [caseId, contractNo]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  useEffect(() => {
    void getInfoRepairProvinces().then(setProvinces);
  }, []);

  const handleStateChange = async (stateCde?: string) => {
    setSelectedState(stateCde);
    setSelectedCity(undefined);
    setSelectedTown(undefined);
    setTowns([]);
    if (!stateCde) {
      setCities([]);
      return;
    }
    setCities(await getInfoRepairCities(stateCde));
  };

  const handleCityChange = async (cityCode?: string) => {
    setSelectedCity(cityCode);
    setSelectedTown(undefined);
    if (!selectedState || !cityCode) {
      setTowns([]);
      return;
    }
    setTowns(await getInfoRepairTowns(selectedState, cityCode));
  };

  const handleSearchAdminArea = async () => {
    if (!selectedState || !selectedCity) {
      message.warning(t('请选择省份和城市'));
      return;
    }
    setAdminSearching(true);
    try {
      const rows = await searchInfoRepairAdminArea({
        stateCde: selectedState,
        cityCode: selectedCity,
        townName: selectedTown,
        villageStreet,
      });
      setAdminSearchResult(rows);
    } finally {
      setAdminSearching(false);
    }
  };

  const openRecordModal = (
    kind: RecordKind,
    record?: InfoRepairPhoneRow | InfoRepairAddressRow | InfoRepairOutsocRow,
  ) => {
    setRecordKind(kind);
    setEditingRecord(record);
    recordForm.resetFields();
    if (record) {
      if (kind === 'phone') {
        const phone = record as InfoRepairPhoneRow;
        recordForm.setFieldsValue({
          caseId,
          role: phone.role ?? 'A',
          businessName: phone.businessName ?? '',
          phoneType: phone.phoneType ?? '',
          phoneNbr: phone.phoneNbr ?? '',
          source: phone.source ?? '',
          isValid: phone.isValid ?? 'Y',
          remark: phone.remark ?? '',
        });
      } else if (kind === 'address') {
        const address = record as InfoRepairAddressRow;
        recordForm.setFieldsValue({
          caseId,
          role: address.role ?? 'A',
          businessName: address.businessName ?? '',
          addressType: address.addressType ?? '',
          addressDetail: address.addressDetail ?? '',
          source: address.source ?? '',
          isValid: address.isValid ?? 'Y',
          remark: address.remark ?? '',
        });
      } else {
        const outsoc = record as InfoRepairOutsocRow;
        recordForm.setFieldsValue({
          caseId,
          outsocName: outsoc.outsocName ?? '',
          isValid: outsoc.isValid ?? 'OSTP-Y',
          remark: outsoc.remark ?? '',
        });
      }
    } else {
      recordForm.setFieldsValue({
        caseId,
        role: 'A',
        isValid: kind === 'outsoc' ? 'OSTP-Y' : 'Y',
      });
    }
    setRecordModalOpen(true);
  };

  const handleRecordSubmit = async () => {
    const values = await recordForm.validateFields();
    if (!caseId) {
      return;
    }
    setRecordSaving(true);
    try {
      if (recordKind === 'phone') {
        const payload = values as PhoneSavePayload;
        if (editingRecord) {
          await updateInfoRepairPhone(editingRecord.id, payload);
        } else {
          await createInfoRepairPhone(payload);
        }
      } else if (recordKind === 'address') {
        const payload = values as AddressSavePayload;
        if (editingRecord) {
          await updateInfoRepairAddress(editingRecord.id, payload);
        } else {
          await createInfoRepairAddress(payload);
        }
      } else {
        const payload = values as OutsocSavePayload;
        if (editingRecord) {
          await updateInfoRepairOutsoc(editingRecord.id, payload);
        } else {
          await createInfoRepairOutsoc(payload);
        }
      }
      message.success(t('保存成功'));
      setRecordModalOpen(false);
      await loadData();
    } finally {
      setRecordSaving(false);
    }
  };

  const openFeedbackModal = async (target: FeedbackTarget) => {
    if (!caseId) {
      return;
    }
    setFeedbackTarget(target);
    setFeedbackModalOpen(true);
    const result = await getInfoRepairFeedback(
      caseId,
      target.feedbackId,
      target.feedbackType,
    );
    setFeedbackDetail(result);
    feedbackForm.setFieldsValue({
      isValid: result.isValid ?? (target.feedbackType === 'O' ? 'OSTP-Y' : 'Y'),
      remark: result.remark ?? '',
    });
  };

  const handleFeedbackSubmit = async () => {
    if (!caseId || !feedbackTarget) {
      return;
    }
    const values = await feedbackForm.validateFields();
    setFeedbackSaving(true);
    try {
      await saveInfoRepairFeedback({
        caseId,
        feedbackId: feedbackTarget.feedbackId,
        feedbackType: feedbackTarget.feedbackType,
        isValid: values.isValid,
        remark: values.remark,
      });
      message.success(t('保存成功'));
      setFeedbackModalOpen(false);
      await loadData();
    } finally {
      setFeedbackSaving(false);
    }
  };

  const handleSaveCarRemark = async () => {
    if (!caseId) {
      return;
    }
    setSavingCarRemark(true);
    try {
      await saveInfoRepairCarRemark({ caseId, contractNo, carRemark });
      message.success(t('保存成功'));
      await loadData();
    } finally {
      setSavingCarRemark(false);
    }
  };

  const handleSaveStatus = async () => {
    if (!caseId || !repairStatus) {
      message.warning(t('请选择信息修复状态'));
      return;
    }
    setSavingStatus(true);
    try {
      await saveInfoRepairStatus({ caseId, contractNo, status: repairStatus });
      message.success(t('保存成功'));
      await loadData();
    } finally {
      setSavingStatus(false);
    }
  };

  const renderRecordActions = (
    id: string,
    feedbackType: 'P' | 'A' | 'O',
    onEdit: () => void,
  ) => (
    <Space size={4}>
      <Button
        type="link"
        size="small"
        onClick={() => void openFeedbackModal({ feedbackId: id, feedbackType })}
      >
        {t('使用反馈')}
      </Button>
      <Button type="link" size="small" onClick={onEdit}>
        {t('编辑')}
      </Button>
    </Space>
  );

  const phoneColumns = useMemo<ProColumns<InfoRepairPhoneRow>[]>(
    () => [
      {
        title: t('角色'),
        dataIndex: 'role',
        render: (_, row) => formatLabel(row.role, ROLE_LABELS),
      },
      { title: t('名称'), dataIndex: 'businessName' },
      { title: t('电话类型'), dataIndex: 'phoneType' },
      { title: t('电话号码'), dataIndex: 'phoneNbr' },
      { title: t('信息来源'), dataIndex: 'source' },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => formatLabel(row.isValid, VALID_LABELS),
      },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true },
      {
        title: t('操作用户/时间'),
        render: (_, row) =>
          `${row.updateUser ?? '-'} ${row.updateTime ?? ''}`.trim(),
      },
      {
        title: t('操作'),
        render: (_, row) =>
          renderRecordActions(row.id, 'P', () => openRecordModal('phone', row)),
      },
    ],
    [t],
  );

  const addressColumns = useMemo<ProColumns<InfoRepairAddressRow>[]>(
    () => [
      {
        title: t('角色'),
        dataIndex: 'role',
        render: (_, row) => formatLabel(row.role, ROLE_LABELS),
      },
      { title: t('名称'), dataIndex: 'businessName' },
      { title: t('地址类型'), dataIndex: 'addressType' },
      { title: t('联系地址'), dataIndex: 'addressDetail', ellipsis: true },
      { title: t('信息来源'), dataIndex: 'source' },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => formatLabel(row.isValid, VALID_LABELS),
      },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true },
      {
        title: t('操作用户/时间'),
        render: (_, row) =>
          `${row.updateUser ?? '-'} ${row.updateTime ?? ''}`.trim(),
      },
      {
        title: t('操作'),
        render: (_, row) =>
          renderRecordActions(row.id, 'A', () =>
            openRecordModal('address', row),
          ),
      },
    ],
    [t],
  );

  const outsocColumns = useMemo<ProColumns<InfoRepairOutsocRow>[]>(
    () => [
      { title: t('外包公司'), dataIndex: 'outsocName' },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => formatLabel(row.isValid, OUTSOC_VALID_LABELS),
      },
      {
        title: t('操作用户/时间'),
        render: (_, row) =>
          `${row.updateUser ?? '-'} ${row.updateTime ?? ''}`.trim(),
      },
      {
        title: t('操作'),
        render: (_, row) =>
          renderRecordActions(row.id, 'O', () =>
            openRecordModal('outsoc', row),
          ),
      },
    ],
    [t],
  );

  const adminColumns = useMemo<ProColumns<InfoRepairAdminAreaRow>[]>(
    () => [
      { title: t('省份'), dataIndex: 'stateName' },
      { title: t('城市'), dataIndex: 'cityName' },
      { title: t('区/镇'), dataIndex: 'townArea' },
      { title: t('村委/街道'), dataIndex: 'villageStreet', ellipsis: true },
      { title: t('电话'), dataIndex: 'data' },
    ],
    [t],
  );

  const securityColumns = useMemo<ProColumns<InfoRepairSecurityRow>[]>(
    () => [
      {
        title: t('类型'),
        dataIndex: 'dataType',
        render: (_, row) =>
          formatLabel(row.dataType ?? undefined, SECURITY_TYPE_LABELS),
      },
      { title: t('省份'), dataIndex: 'stateName' },
      { title: t('城市'), dataIndex: 'cityName' },
      { title: t('网页'), dataIndex: 'data', ellipsis: true },
    ],
    [t],
  );

  if (!caseId) {
    return <Empty description={t('缺少案件信息，无法加载信息修复页签。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  const loanInfo = data?.loanInfo;
  const vehicleInfo = data?.vehicleInfo;

  return (
    <div className={styles.root}>
      <Card>
        <div className={styles.sectionHeader}>{t('贷款信息')}</div>
        <ProDescriptions
          column={5}
          bordered
          size="small"
          dataSource={{
            businessPartnerName: loanInfo?.businessPartnerName,
            contractNo: loanInfo?.contractNo,
            nidNbr: loanInfo?.nidNbr,
            proposalNbr: loanInfo?.proposalNbr,
            cityName: loanInfo?.cityName,
          }}
          columns={[
            { title: t('姓名'), dataIndex: 'businessPartnerName' },
            { title: t('合同号'), dataIndex: 'contractNo' },
            { title: t('身份证'), dataIndex: 'nidNbr' },
            { title: t('申请编号'), dataIndex: 'proposalNbr' },
            { title: t('城市'), dataIndex: 'cityName' },
          ]}
        />
      </Card>

      {!data?.smeMode ? (
        <Card>
          <div className={styles.sectionHeader}>{t('车辆信息')}</div>
          <ProDescriptions
            column={5}
            bordered
            size="small"
            dataSource={{
              vehicleRegNbr: vehicleInfo?.vehicleRegNbr,
              carColour: vehicleInfo?.carColour,
              vinNbr: vehicleInfo?.vinNbr,
              engineNbr: vehicleInfo?.engineNbr,
              assetModelDsc: vehicleInfo?.assetModelDsc,
            }}
            columns={[
              { title: t('车牌号'), dataIndex: 'vehicleRegNbr' },
              { title: t('颜色'), dataIndex: 'carColour' },
              { title: t('车架号'), dataIndex: 'vinNbr' },
              { title: t('发动机'), dataIndex: 'engineNbr' },
              { title: t('车型'), dataIndex: 'assetModelDsc', span: 2 },
            ]}
          />
          <Space direction="vertical" style={{ width: '100%', marginTop: 12 }}>
            <Input.TextArea
              rows={3}
              value={carRemark}
              onChange={(event) => setCarRemark(event.target.value)}
            />
            <Button
              type="primary"
              loading={savingCarRemark}
              onClick={() => void handleSaveCarRemark()}
            >
              {t('保存')}
            </Button>
          </Space>
        </Card>
      ) : null}

      <Card>
        <div className={styles.sectionHeader}>
          <span>{t('电话栏')}</span>
          <div className={styles.sectionActions}>
            <Button type="primary" onClick={() => openRecordModal('phone')}>
              {t('添加')}
            </Button>
            <Button
              type="link"
              onClick={() => setPhoneExpanded((value) => !value)}
            >
              {phoneExpanded ? t('收起') : t('展开')}
            </Button>
          </div>
        </div>
        {phoneExpanded ? (
          <ProTable<InfoRepairPhoneRow>
            rowKey="id"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={compactTableLocale}
            columns={phoneColumns}
            dataSource={data?.phones ?? []}
          />
        ) : null}
      </Card>

      <Card>
        <div className={styles.sectionHeader}>
          <span>{t('地址栏')}</span>
          <div className={styles.sectionActions}>
            <Button type="primary" onClick={() => openRecordModal('address')}>
              {t('添加')}
            </Button>
            <Button
              type="link"
              onClick={() => setAddressExpanded((value) => !value)}
            >
              {addressExpanded ? t('收起') : t('展开')}
            </Button>
          </div>
        </div>
        {addressExpanded ? (
          <ProTable<InfoRepairAddressRow>
            rowKey="id"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={compactTableLocale}
            columns={addressColumns}
            dataSource={data?.addresses ?? []}
          />
        ) : null}
      </Card>

      <Card>
        <div className={styles.sectionHeader}>
          <span>{t('外包栏')}</span>
          <div className={styles.sectionActions}>
            <Button type="primary" onClick={() => openRecordModal('outsoc')}>
              {t('添加')}
            </Button>
            <Button
              type="link"
              onClick={() => setOutsocExpanded((value) => !value)}
            >
              {outsocExpanded ? t('收起') : t('展开')}
            </Button>
          </div>
        </div>
        {outsocExpanded ? (
          <ProTable<InfoRepairOutsocRow>
            rowKey="id"
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={compactTableLocale}
            columns={outsocColumns}
            dataSource={data?.outsocs ?? []}
          />
        ) : null}
      </Card>

      <Card>
        <div className={styles.sectionHeader}>{t('行政区域')}</div>
        <Space wrap style={{ marginBottom: 12 }}>
          <Select
            style={{ width: 140 }}
            placeholder={t('省份')}
            allowClear
            value={selectedState}
            options={provinces.map((item) => ({
              value: item.code,
              label: item.name ?? item.code,
            }))}
            onChange={(value) => void handleStateChange(value)}
          />
          <Select
            style={{ width: 140 }}
            placeholder={t('城市')}
            allowClear
            value={selectedCity}
            options={cities.map((item) => ({
              value: item.code,
              label: item.name ?? item.code,
            }))}
            onChange={(value) => void handleCityChange(value)}
          />
          <Select
            style={{ width: 140 }}
            placeholder={t('区/镇')}
            allowClear
            value={selectedTown}
            options={towns.map((item) => ({
              value: item.code,
              label: item.name ?? item.code,
            }))}
            onChange={setSelectedTown}
          />
          <Input
            style={{ width: 180 }}
            placeholder={t('村委/街道')}
            value={villageStreet}
            onChange={(event) => setVillageStreet(event.target.value)}
          />
          <Button
            type="primary"
            loading={adminSearching}
            onClick={() => void handleSearchAdminArea()}
          >
            {t('查询')}
          </Button>
        </Space>
        <ProTable<InfoRepairAdminAreaRow>
          rowKey={(row) =>
            `${row.stateName}-${row.cityName}-${row.townArea}-${row.villageStreet}`
          }
          search={false}
          options={false}
          pagination={false}
          size="small"
          locale={compactTableLocale}
          columns={adminColumns}
          dataSource={adminSearchResult}
        />
      </Card>

      <Card>
        <div className={styles.sectionHeader}>{t('社保、公积金')}</div>
        <ProTable
          rowKey={(row) =>
            `${row.dataType}-${row.stateName}-${row.cityName}-${row.data}`
          }
          search={false}
          options={false}
          pagination={false}
          size="small"
          locale={compactTableLocale}
          columns={securityColumns}
          dataSource={data?.securityList ?? []}
        />
      </Card>

      <Card>
        <div className={styles.sectionHeader}>{t('信息修复状态')}</div>
        <Space>
          <Select
            style={{ width: 220 }}
            placeholder={t('请选择')}
            value={repairStatus}
            options={REPAIR_STATUS_OPTIONS}
            onChange={setRepairStatus}
          />
          <Button
            type="primary"
            loading={savingStatus}
            onClick={() => void handleSaveStatus()}
          >
            {t('保存')}
          </Button>
        </Space>
      </Card>

      <Modal
        open={recordModalOpen}
        title={
          recordKind === 'phone'
            ? editingRecord
              ? t('编辑电话栏信息')
              : t('添加电话栏信息')
            : recordKind === 'address'
              ? editingRecord
                ? t('编辑地址栏信息')
                : t('添加地址栏信息')
              : editingRecord
                ? t('编辑外包公司栏信息')
                : t('添加外包公司栏信息')
        }
        onCancel={() => {
          setRecordModalOpen(false);
          setEditingRecord(undefined);
          recordForm.resetFields();
        }}
        onOk={() => void handleRecordSubmit()}
        confirmLoading={recordSaving}
        destroyOnClose
      >
        <Form form={recordForm} layout="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 24 }}>
          <Form.Item name="caseId" hidden>
            <Input />
          </Form.Item>
          {recordKind === 'phone' || recordKind === 'address' ? (
            <>
              <Form.Item
                name="role"
                label={t('角色')}
                rules={[{ required: true }]}
              >
                <Select options={ROLE_OPTIONS} />
              </Form.Item>
              <Form.Item
                name="businessName"
                label={t('名称')}
                rules={[{ required: true }]}
              >
                <Input />
              </Form.Item>
              <Form.Item
                name={recordKind === 'phone' ? 'phoneType' : 'addressType'}
                label={recordKind === 'phone' ? t('电话类型') : t('地址类型')}
                rules={[{ required: true }]}
              >
                <Input />
              </Form.Item>
              <Form.Item
                name={recordKind === 'phone' ? 'phoneNbr' : 'addressDetail'}
                label={recordKind === 'phone' ? t('电话号码') : t('联系地址')}
                rules={[{ required: true }]}
              >
                <Input />
              </Form.Item>
              <Form.Item
                name="source"
                label={t('来源')}
                rules={[{ required: true }]}
              >
                <Input />
              </Form.Item>
              <Form.Item
                name="isValid"
                label={t('是否有效')}
                rules={[{ required: true }]}
              >
                <Select options={VALID_OPTIONS} />
              </Form.Item>
            </>
          ) : (
            <>
              <Form.Item
                name="outsocName"
                label={t('外包公司')}
                rules={[{ required: true }]}
              >
                <Input />
              </Form.Item>
              <Form.Item
                name="isValid"
                label={t('是否有效')}
                rules={[{ required: true }]}
              >
                <Select options={OUTSOC_VALID_OPTIONS} />
              </Form.Item>
            </>
          )}
          <Form.Item name="remark" label={t('备注')}>
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        open={feedbackModalOpen}
        title={t('使用反馈')}
        width={900}
        onCancel={() => {
          setFeedbackModalOpen(false);
          setFeedbackTarget(undefined);
          setFeedbackDetail(undefined);
          feedbackForm.resetFields();
        }}
        onOk={() => void handleFeedbackSubmit()}
        confirmLoading={feedbackSaving}
        destroyOnClose
      >
        <Form form={feedbackForm} layout="vertical">
          <Form.Item
            name="isValid"
            label={t('是否有效')}
            rules={[{ required: true }]}
          >
            <Select
              options={
                feedbackTarget?.feedbackType === 'O'
                  ? OUTSOC_VALID_OPTIONS
                  : VALID_OPTIONS
              }
            />
          </Form.Item>
          <Form.Item name="remark" label={t('备注')}>
            <Input.TextArea rows={3} />
          </Form.Item>
        </Form>
        <ProTable
          rowKey={(row, index) => `${row.updateTime}-${index}`}
          search={false}
          options={false}
          pagination={false}
          size="small"
          locale={compactTableLocale}
          style={{ marginTop: 16 }}
          columns={[
            {
              title: t('是否有效'),
              dataIndex: 'isValid',
              render: (_, row) =>
                formatLabel(
                  row.isValid ?? undefined,
                  feedbackTarget?.feedbackType === 'O'
                    ? OUTSOC_VALID_LABELS
                    : VALID_LABELS,
                ),
            },
            { title: t('备注'), dataIndex: 'remark' },
            { title: t('操作用户'), dataIndex: 'updateUser' },
            { title: t('操作时间'), dataIndex: 'updateTime' },
          ]}
          dataSource={feedbackDetail?.history ?? []}
        />
      </Modal>
    </div>
  );
};

export default InfoRepairTab;
