import { DownOutlined, UpOutlined } from '@ant-design/icons';
import { type ProColumns, ProTable } from '@ant-design/pro-components';
import {
  Button,
  Card,
  Empty,
  Form,
  Input,
  message,
  Select,
  Skeleton,
  Space,
} from 'antd';
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { FieldGrid } from '@/components/FieldGrid';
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
import {
  OUTSOC_VALID_LABEL_KEYS,
  REPAIR_STATUS_LABEL_KEYS,
  REPAIR_STATUS_VALUES,
  ROLE_LABEL_KEYS,
  SECURITY_TYPE_LABEL_KEYS,
  toLabelMap,
  VALID_LABEL_KEYS,
} from '@/features/tab-page/infoRepair/constants';
import { FeedbackModal } from '@/features/tab-page/infoRepair/FeedbackModal';
import { RecordFormModal } from '@/features/tab-page/infoRepair/RecordFormModal';
import type {
  InfoRepairAddressRow,
  InfoRepairAdminAreaRow,
  InfoRepairFeedbackDetail,
  InfoRepairOutsocRow,
  InfoRepairPhoneRow,
  InfoRepairRegionOption,
  InfoRepairSecurityRow,
  InfoRepairTabDto,
  RecordKind,
} from '@/features/tab-page/infoRepair/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { displayCodeLabel } from '@/utils';

const InfoRepairTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({
  detail,
}) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [form] = Form.useForm();
  const [feedbackForm] = Form.useForm<{ isValid: string; remark?: string }>();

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
  const [feedbackModalOpen, setFeedbackModalOpen] = useState(false);
  const [feedbackTarget, setFeedbackTarget] = useState<{
    feedbackId: string;
    feedbackType: 'P' | 'A' | 'O';
  }>();
  const [feedbackDetail, setFeedbackDetail] =
    useState<InfoRepairFeedbackDetail>();
  const [feedbackLoading, setFeedbackLoading] = useState(false);
  const [feedbackSaving, setFeedbackSaving] = useState(false);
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
  const tableLocale = useMemo(() => ({ emptyText: t('暂无数据') }), [t]);

  const roleLabels = useMemo(() => toLabelMap(ROLE_LABEL_KEYS, t), [t]);
  const validLabels = useMemo(() => toLabelMap(VALID_LABEL_KEYS, t), [t]);
  const outsocValidLabels = useMemo(
    () => toLabelMap(OUTSOC_VALID_LABEL_KEYS, t),
    [t],
  );
  const securityTypeLabels = useMemo(
    () => toLabelMap(SECURITY_TYPE_LABEL_KEYS, t),
    [t],
  );
  const repairStatusOptions = useMemo(
    () =>
      REPAIR_STATUS_VALUES.map((value) => ({
        value,
        label: t(REPAIR_STATUS_LABEL_KEYS[value]),
      })),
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
    form.resetFields();
    if (record) {
      if (kind === 'phone') {
        const phone = record as InfoRepairPhoneRow;
        form.setFieldsValue({
          caseId,
          contractNo,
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
        form.setFieldsValue({
          caseId,
          contractNo,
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
        form.setFieldsValue({
          caseId,
          contractNo,
          outsocName: outsoc.outsocName ?? '',
          isValid: outsoc.isValid ?? 'OSTP-Y',
          remark: outsoc.remark ?? '',
        });
      }
    } else {
      form.setFieldsValue({
        caseId,
        contractNo,
        role: 'A',
        isValid: kind === 'outsoc' ? 'OSTP-Y' : 'Y',
      });
    }
    setRecordModalOpen(true);
  };

  const closeRecordModal = () => {
    setRecordModalOpen(false);
    setEditingRecord(undefined);
    form.resetFields();
  };

  const handleRecordSubmit = async () => {
    const values = await form.validateFields();
    if (!caseId) {
      return;
    }
    setRecordSaving(true);
    try {
      if (recordKind === 'phone') {
        const payload = { ...values, caseId, contractNo };
        if (editingRecord) {
          await updateInfoRepairPhone(editingRecord.id, payload);
        } else {
          await createInfoRepairPhone(payload);
        }
      } else if (recordKind === 'address') {
        const payload = { ...values, caseId, contractNo };
        if (editingRecord) {
          await updateInfoRepairAddress(editingRecord.id, payload);
        } else {
          await createInfoRepairAddress(payload);
        }
      } else {
        const payload = { ...values, caseId, contractNo };
        if (editingRecord) {
          await updateInfoRepairOutsoc(editingRecord.id, payload);
        } else {
          await createInfoRepairOutsoc(payload);
        }
      }
      message.success(t('保存成功'));
      closeRecordModal();
      await loadData();
    } finally {
      setRecordSaving(false);
    }
  };

  const openFeedbackModal = async (target: {
    feedbackId: string;
    feedbackType: 'P' | 'A' | 'O';
  }) => {
    if (!caseId) {
      return;
    }
    setFeedbackTarget(target);
    setFeedbackDetail(undefined);
    feedbackForm.resetFields();
    setFeedbackModalOpen(true);
    setFeedbackLoading(true);
    try {
      const result = await getInfoRepairFeedback(
        caseId,
        target.feedbackId,
        target.feedbackType,
      );
      setFeedbackDetail(result);
      feedbackForm.setFieldsValue({
        isValid:
          result.isValid ?? (target.feedbackType === 'O' ? 'OSTP-Y' : 'Y'),
        remark: result.remark ?? '',
      });
    } finally {
      setFeedbackLoading(false);
    }
  };

  const closeFeedbackModal = () => {
    setFeedbackModalOpen(false);
    setFeedbackTarget(undefined);
    setFeedbackDetail(undefined);
    feedbackForm.resetFields();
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
      closeFeedbackModal();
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
        render: (_, row) => displayCodeLabel(row.role, roleLabels),
      },
      { title: t('名称'), dataIndex: 'businessName' },
      { title: t('电话类型'), dataIndex: 'phoneType' },
      { title: t('电话号码'), dataIndex: 'phoneNbr' },
      { title: t('信息来源'), dataIndex: 'source' },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => displayCodeLabel(row.isValid, validLabels),
      },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true, width: 300 },
      { title: t('操作用户'), dataIndex: 'updateUser' },
      { title: t('操作时间'), dataIndex: 'updateTime' },
      {
        title: t('操作'),
        render: (_, row) =>
          renderRecordActions(row.id, 'P', () => openRecordModal('phone', row)),
      },
    ],
    [t, roleLabels, validLabels],
  );

  const addressColumns = useMemo<ProColumns<InfoRepairAddressRow>[]>(
    () => [
      {
        title: t('角色'),
        dataIndex: 'role',
        render: (_, row) => displayCodeLabel(row.role, roleLabels),
      },
      { title: t('名称'), dataIndex: 'businessName' },
      { title: t('地址类型'), dataIndex: 'addressType' },
      { title: t('联系地址'), dataIndex: 'addressDetail', ellipsis: true },
      { title: t('信息来源'), dataIndex: 'source' },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => displayCodeLabel(row.isValid, validLabels),
      },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true, width: 300 },
      { title: t('操作用户'), dataIndex: 'updateUser' },
      { title: t('操作时间'), dataIndex: 'updateTime' },
      {
        title: t('操作'),
        render: (_, row) =>
          renderRecordActions(row.id, 'A', () =>
            openRecordModal('address', row),
          ),
      },
    ],
    [t, roleLabels, validLabels],
  );

  const outsocColumns = useMemo<ProColumns<InfoRepairOutsocRow>[]>(
    () => [
      { title: t('外包公司'), dataIndex: 'outsocName' },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true, width: 300 },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => displayCodeLabel(row.isValid, outsocValidLabels),
      },
      { title: t('操作用户'), dataIndex: 'updateUser' },
      { title: t('操作时间'), dataIndex: 'updateTime' },
      {
        title: t('操作'),
        render: (_, row) =>
          renderRecordActions(row.id, 'O', () =>
            openRecordModal('outsoc', row),
          ),
      },
    ],
    [t, outsocValidLabels],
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
          displayCodeLabel(row.dataType ?? undefined, securityTypeLabels),
      },
      { title: t('省份'), dataIndex: 'stateName' },
      { title: t('城市'), dataIndex: 'cityName' },
      { title: t('网页'), dataIndex: 'data', ellipsis: true },
    ],
    [t, securityTypeLabels],
  );

  const sectionExtra = (
    onAdd: () => void,
    expanded: boolean,
    onToggle: () => void,
  ) => (
    <Space>
      <Button type="primary" size="small" onClick={onAdd}>
        {t('添加')}
      </Button>
      <Button
        type="link"
        size="small"
        onClick={onToggle}
        icon={expanded ? <UpOutlined /> : <DownOutlined />}
      >
        {expanded ? t('收起') : t('展开')}
      </Button>
    </Space>
  );

  if (!caseId) {
    return <Empty description={t('缺少案件信息，无法加载信息修复页签。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <>
      <div className={styles.root}>
        <Card title={t('贷款信息')} size="small">
          <FieldGrid
            fields={[
              { label: '客户名称', value: data?.loanInfo?.businessPartnerName },
              { label: '合同号', value: data?.loanInfo?.contractNo },
              { label: '证件号', value: data?.loanInfo?.nidNbr },
              { label: '申请号', value: data?.loanInfo?.proposalNbr },
              { label: '城市', value: data?.loanInfo?.cityName },
            ]}
          />
        </Card>

        {!data?.smeMode ? (
          <Card title={t('车辆信息')} size="small">
            <FieldGrid
              fields={[
                { label: '车牌号', value: data?.vehicleInfo?.vehicleRegNbr },
                { label: '颜色', value: data?.vehicleInfo?.carColour },
                { label: '车架号', value: data?.vehicleInfo?.vinNbr },
                { label: '发动机', value: data?.vehicleInfo?.engineNbr },
                { label: '车型', value: data?.vehicleInfo?.assetModelDsc },
              ]}
            />
            <Space
              direction="vertical"
              style={{ width: '100%', marginTop: 12 }}
            >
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

        <Card
          title={t('电话栏')}
          size="small"
          extra={sectionExtra(
            () => openRecordModal('phone'),
            phoneExpanded,
            () => setPhoneExpanded((value) => !value),
          )}
        >
          {phoneExpanded ? (
            <ProTable<InfoRepairPhoneRow>
              rowKey="id"
              search={false}
              options={false}
              pagination={false}
              size="small"
              locale={tableLocale}
              columns={phoneColumns}
              dataSource={data?.phones ?? []}
            />
          ) : null}
        </Card>

        <Card
          title={t('地址栏')}
          size="small"
          extra={sectionExtra(
            () => openRecordModal('address'),
            addressExpanded,
            () => setAddressExpanded((value) => !value),
          )}
        >
          {addressExpanded ? (
            <ProTable<InfoRepairAddressRow>
              rowKey="id"
              search={false}
              options={false}
              pagination={false}
              size="small"
              locale={tableLocale}
              columns={addressColumns}
              dataSource={data?.addresses ?? []}
            />
          ) : null}
        </Card>

        <Card
          title={t('外包栏')}
          size="small"
          extra={sectionExtra(
            () => openRecordModal('outsoc'),
            outsocExpanded,
            () => setOutsocExpanded((value) => !value),
          )}
        >
          {outsocExpanded ? (
            <ProTable<InfoRepairOutsocRow>
              rowKey="id"
              search={false}
              options={false}
              pagination={false}
              size="small"
              locale={tableLocale}
              columns={outsocColumns}
              dataSource={data?.outsocs ?? []}
            />
          ) : null}
        </Card>

        <Card title={t('行政区域')} size="small">
          <Space wrap style={{ marginBottom: 12 }}>
            <Select
              style={{ width: 140 }}
              placeholder={t('省份')}
              allowClear
              value={selectedState}
              onChange={(value) => void handleStateChange(value)}
              options={provinces.map((item) => ({
                value: item.code,
                label: item.name ?? item.code,
              }))}
            />
            <Select
              style={{ width: 140 }}
              placeholder={t('城市')}
              allowClear
              value={selectedCity}
              onChange={(value) => void handleCityChange(value)}
              options={cities.map((item) => ({
                value: item.code,
                label: item.name ?? item.code,
              }))}
            />
            <Select
              style={{ width: 140 }}
              placeholder={t('区/镇')}
              allowClear
              value={selectedTown}
              onChange={setSelectedTown}
              options={towns.map((item) => ({
                value: item.code,
                label: item.name ?? item.code,
              }))}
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
            rowKey={(row, index) =>
              `${row.stateName}-${row.townArea}-${row.villageStreet}-${index}`
            }
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={tableLocale}
            columns={adminColumns}
            dataSource={adminSearchResult}
          />
        </Card>

        <Card title={t('社保、公积金')} size="small">
          <ProTable<InfoRepairSecurityRow>
            rowKey={(row, index) => `${row.dataType}-${row.data}-${index}`}
            search={false}
            options={false}
            pagination={false}
            size="small"
            locale={tableLocale}
            columns={securityColumns}
            dataSource={data?.securityList ?? []}
          />
        </Card>

        <Card title={t('信息修复状态')} size="small">
          <Space>
            <Select
              style={{ width: 220 }}
              placeholder={t('请选择信息修复状态')}
              value={repairStatus}
              onChange={setRepairStatus}
              options={repairStatusOptions}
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
      </div>

      <RecordFormModal
        open={recordModalOpen}
        kind={recordKind}
        editingRecord={editingRecord}
        form={form}
        saving={recordSaving}
        onClose={closeRecordModal}
        onSubmit={handleRecordSubmit}
      />
      <FeedbackModal
        open={feedbackModalOpen}
        target={feedbackTarget}
        detail={feedbackDetail}
        form={feedbackForm}
        loading={feedbackLoading}
        saving={feedbackSaving}
        onClose={closeFeedbackModal}
        onSubmit={handleFeedbackSubmit}
      />
    </>
  );
};

export default InfoRepairTab;
