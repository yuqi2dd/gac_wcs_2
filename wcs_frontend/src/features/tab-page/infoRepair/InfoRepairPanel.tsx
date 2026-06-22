import {
  type ProColumns,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import { Button, Card, Input, Select, Space } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { RecordTableSection } from '@/features/tab-page/infoRepair/components/RecordTableSection';
import type {
  InfoRepairAddressRow,
  InfoRepairAdminAreaRow,
  InfoRepairOutsocRow,
  InfoRepairPhoneRow,
  InfoRepairSecurityRow,
} from '@/features/tab-page/infoRepair/types';
import { useInfoRepairLabels } from '@/features/tab-page/infoRepair/useInfoRepairLabels';
import type { InfoRepairTabState } from '@/features/tab-page/infoRepair/useInfoRepairTab';
import { useTabPageStyles } from '@/features/tab-page/styles';

const formatLabel = (
  value?: string | null,
  labels?: Record<string, string>,
) => {
  if (!value) {
    return '-';
  }
  return labels?.[value] ?? value;
};

type InfoRepairPanelProps = {
  tab: InfoRepairTabState;
};

/**
 * 信息修复页签主体视图：只读信息、三栏列表、行政区查询与修复状态。
 */
export const InfoRepairPanel: React.FC<InfoRepairPanelProps> = ({ tab }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const labels = useInfoRepairLabels();
  const {
    data,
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
  } = tab;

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
        render: (_, row) => formatLabel(row.role, labels.roleLabels),
      },
      { title: t('名称'), dataIndex: 'businessName' },
      { title: t('电话类型'), dataIndex: 'phoneType' },
      { title: t('电话号码'), dataIndex: 'phoneNbr' },
      { title: t('信息来源'), dataIndex: 'source' },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => formatLabel(row.isValid, labels.validLabels),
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
    [t, labels, openFeedbackModal, openRecordModal],
  );

  const addressColumns = useMemo<ProColumns<InfoRepairAddressRow>[]>(
    () => [
      {
        title: t('角色'),
        dataIndex: 'role',
        render: (_, row) => formatLabel(row.role, labels.roleLabels),
      },
      { title: t('名称'), dataIndex: 'businessName' },
      { title: t('地址类型'), dataIndex: 'addressType' },
      { title: t('联系地址'), dataIndex: 'addressDetail', ellipsis: true },
      { title: t('信息来源'), dataIndex: 'source' },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => formatLabel(row.isValid, labels.validLabels),
      },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true, width: 300  },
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
    [t, labels, openFeedbackModal, openRecordModal],
  );

  const outsocColumns = useMemo<ProColumns<InfoRepairOutsocRow>[]>(
    () => [
      { title: t('外包公司'), dataIndex: 'outsocName' },
      { title: t('备注'), dataIndex: 'remark', ellipsis: true, width: 300  },
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_, row) => formatLabel(row.isValid, labels.outsocValidLabels),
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
    [t, labels, openFeedbackModal, openRecordModal],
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
          formatLabel(row.dataType ?? undefined, labels.securityTypeLabels),
      },
      { title: t('省份'), dataIndex: 'stateName' },
      { title: t('城市'), dataIndex: 'cityName' },
      { title: t('网页'), dataIndex: 'data', ellipsis: true },
    ],
    [t, labels.securityTypeLabels],
  );

  const loanInfo = data?.loanInfo;
  const vehicleInfo = data?.vehicleInfo;

  return (
    <div className={styles.rootDense}>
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
            { title: t('客户名称'), dataIndex: 'businessPartnerName' },
            { title: t('合同号'), dataIndex: 'contractNo' },
            { title: t('证件号'), dataIndex: 'nidNbr' },
            { title: t('申请号'), dataIndex: 'proposalNbr' },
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

      <RecordTableSection
        title={t('电话栏')}
        expanded={phoneExpanded}
        onToggle={() => setPhoneExpanded((value) => !value)}
        onAdd={() => openRecordModal('phone')}
        columns={phoneColumns}
        dataSource={data?.phones ?? []}
        locale={compactTableLocale}
      />

      <RecordTableSection
        title={t('地址栏')}
        expanded={addressExpanded}
        onToggle={() => setAddressExpanded((value) => !value)}
        onAdd={() => openRecordModal('address')}
        columns={addressColumns}
        dataSource={data?.addresses ?? []}
        locale={compactTableLocale}
      />

      <RecordTableSection
        title={t('外包栏')}
        expanded={outsocExpanded}
        onToggle={() => setOutsocExpanded((value) => !value)}
        onAdd={() => openRecordModal('outsoc')}
        columns={outsocColumns}
        dataSource={data?.outsocs ?? []}
        locale={compactTableLocale}
      />

      <Card>
        <div className={styles.sectionHeader}>{t('行政区域')}</div>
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
          locale={compactTableLocale}
          columns={adminColumns}
          dataSource={adminSearchResult}
        />
      </Card>

      <Card>
        <div className={styles.sectionHeader}>{t('社保、公积金')}</div>
        <ProTable<InfoRepairSecurityRow>
          rowKey={(row, index) => `${row.dataType}-${row.data}-${index}`}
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
            placeholder={t('请选择信息修复状态')}
            value={repairStatus}
            onChange={setRepairStatus}
            options={labels.repairStatusOptions}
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
  );
};
