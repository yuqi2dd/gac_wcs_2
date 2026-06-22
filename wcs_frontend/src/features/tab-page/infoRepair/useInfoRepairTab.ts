import { Form, message } from 'antd';
import type { FormInstance } from 'antd';
import { useCallback, useEffect, useMemo, useState } from 'react';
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
  InfoRepairTabDto,
  OutsocSavePayload,
  PhoneSavePayload,
  RecordKind,
} from '@/features/tab-page/infoRepair/types';

export type InfoRepairTabState = ReturnType<typeof useInfoRepairTab>;

/**
 * 信息修复页签的业务状态与提交逻辑。
 * 页面视图与弹窗表单通过返回值消费数据与回调，避免 index 混入请求细节。
 */
export function useInfoRepairTab(detail: CollectionTaskDetailDto) {
  const { t } = useTranslation();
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

  const closeRecordModal = () => {
    setRecordModalOpen(false);
    setEditingRecord(undefined);
    recordForm.resetFields();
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

  return {
    caseId,
    data,
    loading,
    compactTableLocale,
    carRemark,
    setCarRemark,
    savingCarRemark,
    handleSaveCarRemark,
    repairStatus,
    setRepairStatus,
    savingStatus,
    handleSaveStatus,
    phoneExpanded,
    setPhoneExpanded,
    addressExpanded,
    setAddressExpanded,
    outsocExpanded,
    setOutsocExpanded,
    openRecordModal,
    openFeedbackModal,
    provinces,
    cities,
    towns,
    selectedState,
    selectedCity,
    selectedTown,
    setSelectedTown,
    villageStreet,
    setVillageStreet,
    adminSearchResult,
    adminSearching,
    handleStateChange,
    handleCityChange,
    handleSearchAdminArea,
    recordModal: {
      open: recordModalOpen,
      kind: recordKind,
      editingRecord,
      form: recordForm as FormInstance,
      saving: recordSaving,
      onClose: closeRecordModal,
      onSubmit: handleRecordSubmit,
    },
    feedbackModal: {
      open: feedbackModalOpen,
      target: feedbackTarget,
      detail: feedbackDetail,
      form: feedbackForm as FormInstance,
      saving: feedbackSaving,
      onClose: closeFeedbackModal,
      onSubmit: handleFeedbackSubmit,
    },
  };
}
