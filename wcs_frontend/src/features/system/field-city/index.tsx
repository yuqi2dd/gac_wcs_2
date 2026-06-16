import { EditOutlined, PlusOutlined } from '@ant-design/icons';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Card, Popconfirm, Select, Space } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createFieldCityMapping,
  deleteFieldCityMapping,
  getFieldCityDetail,
  getFieldCityInit,
  getFieldCityPreAdd,
  queryFieldCityMappings,
  updateFieldCityMapping,
} from './api';
import { FIELD_CITY_TEXT } from './constants';
import { FieldCityModal } from './components/FieldCityModal';
import type {
  FieldCityCity,
  FieldCityCreatePayload,
  FieldCityItem,
  FieldCityDetail,
  FieldCityMappingType,
  FieldCityPositionOption,
  FieldCityState,
  FieldCityTableRecord,
  FieldCityUpdatePayload,
} from './types';

type FieldCityPageProps = {
  mappingType: FieldCityMappingType;
};

const FieldCityPage: React.FC<FieldCityPageProps> = ({ mappingType }) => {
  const { t } = useTranslation();
  const access = useAccess();
  const { message } = App.useApp();
  const text = FIELD_CITY_TEXT[mappingType];

  const [loading, setLoading] = useState(false);
  const [states, setStates] = useState<FieldCityState[]>([]);
  const [cities, setCities] = useState<FieldCityCity[]>([]);
  const [selectedStateCode, setSelectedStateCode] = useState<string>();
  const [selectedCityCode, setSelectedCityCode] = useState<string>();
  const [records, setRecords] = useState<FieldCityTableRecord[]>([]);
  const [allCityMode, setAllCityMode] = useState(true);
  const [pageIndex, setPageIndex] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [total, setTotal] = useState(0);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<
    Partial<FieldCityDetail & FieldCityCreatePayload>
  >();
  const [modalStateCode, setModalStateCode] = useState<string>();
  const [modalCityCode, setModalCityCode] = useState<string>();
  const [positionOptions, setPositionOptions] = useState<FieldCityPositionOption[]>(
    [],
  );

  const stateNameMap = useMemo(
    () => new Map(states.map((item) => [item.stateCode, item.stateName])),
    [states],
  );
  const cityMap = useMemo(
    () => new Map(cities.map((item) => [item.cityCode, item])),
    [cities],
  );
  const filteredCities = useMemo(
    () =>
      selectedStateCode
        ? cities.filter((item) => item.stateCode === selectedStateCode)
        : cities,
    [cities, selectedStateCode],
  );
  const modalCities = useMemo(
    () =>
      modalStateCode
        ? cities.filter((item) => item.stateCode === modalStateCode)
        : cities,
    [cities, modalStateCode],
  );

  const toTableRecord = (
    record: FieldCityItem | FieldCityDetail | FieldCityTableRecord,
  ): FieldCityTableRecord => {
    const city = cityMap.get(record.cityCode);
    const stateCode = city?.stateCode ?? '';
    return {
      ...record,
      stateCode,
      stateName: stateNameMap.get(stateCode) ?? '',
    };
  };

  const loadRecords = async (
    cityCode?: string,
    nextPageIndex = 1,
    nextPageSize = pageSize,
  ) => {
    setLoading(true);
    try {
      const response = await queryFieldCityMappings({
        mappingType,
        cityCode,
        pageIndex: nextPageIndex,
        pageSize: nextPageSize,
      });

      if (response.allCityMode) {
        setAllCityMode(true);
        setRecords((response.page?.list ?? []).map(toTableRecord));
        setTotal(response.page?.total ?? 0);
        setPageIndex(response.page?.pageIndex ?? nextPageIndex);
        setPageSize(response.page?.pageSize ?? nextPageSize);
      } else {
        setAllCityMode(false);
        setRecords((response.list ?? []).map(toTableRecord));
        setTotal(response.list.length);
        setPageIndex(1);
      }
    } finally {
      setLoading(false);
    }
  };

  const loadCandidates = async (cityCode?: string) => {
    if (!cityCode) {
      setPositionOptions([]);
      return;
    }

    const response = await getFieldCityPreAdd(mappingType, cityCode);
    setPositionOptions(response.candidates ?? []);
  };

  useEffect(() => {
    const initialize = async () => {
      const response = await getFieldCityInit(mappingType);
      setStates(response.stateList);
      setCities(response.cityList);
      await loadRecords(undefined, 1, 10);
    };

    void initialize();
  }, [mappingType]);

  const columns: ProColumns<FieldCityTableRecord>[] = [
    { title: t('省份'), dataIndex: 'stateName', width: 140 },
    { title: t('城市编码'), dataIndex: 'cityCode', width: 140 },
    { title: t('城市'), dataIndex: 'cityName', width: 160 },
    { title: t('岗位ID'), dataIndex: 'positionId', width: 140 },
    { title: t('岗位名称'), dataIndex: 'positionName', width: 180 },
    { title: t('权重'), dataIndex: 'power', width: 100 },
    {
      title: t('操作'),
      valueType: 'option',
      width: 160,
      render: (_, record) => (
        <Space size={0}>
          {((mappingType === 'FIELD' && access.canManageFieldCities) ||
            (mappingType === 'CONTROLLER' &&
              access.canManageControllerCities)) ? (
            <Button
              type="link"
              icon={<EditOutlined />}
              onClick={async () => {
                const detail = await getFieldCityDetail(
                  mappingType,
                  record.cityCode,
                  record.positionId,
                );
                setCurrentRecord(detail);
                setModalMode('edit');
                setModalOpen(true);
              }}
            >
              {t('编辑')}
            </Button>
          ) : null}
          {((mappingType === 'FIELD' && access.canManageFieldCities) ||
            (mappingType === 'CONTROLLER' &&
              access.canManageControllerCities)) ? (
            <Popconfirm
              title={t(
                '确认删除城市 {{cityCode}} 下岗位 {{positionId}} 的工作区域映射吗？',
                {
                  cityCode: record.cityCode,
                  positionId: record.positionId,
                },
              )}
              onConfirm={async () => {
                await deleteFieldCityMapping(
                  mappingType,
                  record.cityCode,
                  record.positionId,
                );
                message.success(t('删除成功'));
                await loadRecords(selectedCityCode, pageIndex, pageSize);
              }}
            >
              <Button type="link" danger>
                {t('删除')}
              </Button>
            </Popconfirm>
          ) : null}
        </Space>
      ),
    },
  ];

  const canManageCurrentPage =
    (mappingType === 'FIELD' && access.canManageFieldCities) ||
    (mappingType === 'CONTROLLER' && access.canManageControllerCities);

  return (
    <PageContainer
      title={t(text.title)}
      subTitle={t('支持所有区域列表、单城市岗位映射、新增、编辑和删除。')}
    >
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Button
            onClick={() => {
              setSelectedCityCode(undefined);
              void loadRecords(undefined, 1, pageSize);
            }}
          >
            {t('所有区域')}
          </Button>
          <Select
            allowClear
            placeholder={t('请选择省份')}
            style={{ width: 180 }}
            value={selectedStateCode}
            options={states.map((item) => ({
              label: item.stateName,
              value: item.stateCode,
            }))}
            onChange={(value) => {
              setSelectedStateCode(value);
              setSelectedCityCode(undefined);
            }}
          />
          <Select
            allowClear
            placeholder={t('请选择城市')}
            style={{ width: 220 }}
            value={selectedCityCode}
            options={filteredCities.map((item) => ({
              label: item.cityName,
              value: item.cityCode,
            }))}
            onChange={(value) => {
              setSelectedCityCode(value);
              void loadRecords(value, 1, pageSize);
            }}
          />
        </Space>
      </Card>

      <ProTable<FieldCityTableRecord>
        rowKey={(record) => `${record.cityCode}-${record.positionId}`}
        loading={loading}
        columns={columns}
        search={false}
        dataSource={records}
        headerTitle={t(text.tableTitle)}
        toolBarRender={() =>
          canManageCurrentPage
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const nextStateCode =
                      selectedStateCode ?? states[0]?.stateCode;
                    const nextCityCode =
                      selectedCityCode ??
                      cities.find((item) => item.stateCode === nextStateCode)
                        ?.cityCode;
                    setModalStateCode(nextStateCode);
                    setModalCityCode(nextCityCode);
                    setCurrentRecord({
                      mappingType,
                      stateCode: nextStateCode,
                      cityCode: nextCityCode,
                      power: 0,
                    } as Partial<FieldCityDetail & FieldCityCreatePayload>);
                    await loadCandidates(nextCityCode);
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  {t(text.createTitle)}
                </Button>,
              ]
            : []
        }
        pagination={
          allCityMode
            ? {
                current: pageIndex,
                pageSize,
                total,
                showSizeChanger: true,
                onChange: (current, size) => {
                  void loadRecords(undefined, current, size);
                },
              }
            : false
        }
      />

      {canManageCurrentPage ? (
        <FieldCityModal
          mode={modalMode}
          open={modalOpen}
          title={modalMode === 'create' ? text.createTitle : '编辑工作区域映射'}
          initialValues={currentRecord}
          stateOptions={states}
          cityOptions={modalCities}
          positionOptions={positionOptions}
          onOpenChange={setModalOpen}
          onStateChange={(value) => {
            setModalStateCode(value);
            const nextCityCode = cities.find((item) => item.stateCode === value)?.cityCode;
            setModalCityCode(nextCityCode);
            setCurrentRecord((record) => ({
              ...record,
              stateCode: value,
              cityCode: nextCityCode,
              positionId: undefined,
            }));
            void loadCandidates(nextCityCode);
          }}
          onCityChange={(value) => {
            setModalCityCode(value);
            setCurrentRecord((record) => ({
              ...record,
              cityCode: value,
              positionId: undefined,
            }));
            void loadCandidates(value);
          }}
          onSubmit={async (values) => {
            if (modalMode === 'create') {
              const payload = values as FieldCityCreatePayload & {
                stateCode?: string;
              };
              await createFieldCityMapping({
                mappingType,
                cityCode: String(payload.cityCode),
                positionId: String(payload.positionId),
                power: Number(payload.power),
              });
              message.success(t('创建成功'));
            } else if (currentRecord?.cityCode && currentRecord.positionId) {
              await updateFieldCityMapping(
                currentRecord.cityCode,
                currentRecord.positionId,
                {
                  mappingType,
                  power: Number((values as FieldCityUpdatePayload).power),
                },
              );
              message.success(t('更新成功'));
            }
            setModalOpen(false);
            await loadRecords(selectedCityCode, pageIndex, pageSize);
          }}
        />
      ) : null}
    </PageContainer>
  );
};

export default FieldCityPage;
