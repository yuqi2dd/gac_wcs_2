import { type ActionType, PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { history, useAccess } from '@umijs/max';
import { App, Button, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  checkOverdueOverlap,
  createAutoAssignRule,
  deleteAutoAssignRule,
  getAutoAssignRuleOptions,
  queryAutoAssignRules,
  updateAutoAssignRule,
} from './api';
import { OcaDrawer } from './components/OcaDrawer';
import { RuleModal } from './components/RuleModal';
import type {
  AutoAssignRuleDto,
  AutoAssignRuleSaveRequest,
  OptionItem,
} from './types';

/**
 * 外包自动派案规则页：规则列表 CRUD、逾期重叠校验、OCA 子表维护。
 * 「派案记录」仅跳转已有菜单路由，不维护记录页本身。
 */
const AutoAssignRulesPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);

  const [placTypes, setPlacTypes] = useState<OptionItem[]>([]);
  const [weightConditions, setWeightConditions] = useState<OptionItem[]>([]);
  const [weightScopes, setWeightScopes] = useState<OptionItem[]>([]);

  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] = useState<AutoAssignRuleDto>();
  const [ocaOpen, setOcaOpen] = useState(false);
  const [ocaRule, setOcaRule] = useState<AutoAssignRuleDto>();

  useEffect(() => {
    void getAutoAssignRuleOptions().then((response) => {
      setPlacTypes(response.placTypes ?? []);
      setWeightConditions(response.weightConditions ?? []);
      setWeightScopes(response.weightScopes ?? []);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  /** 保存前复用旧系统 AJAX 重叠检查；不通过则阻断提交。 */
  const ensureNoOverlap = async (values: AutoAssignRuleSaveRequest, id?: string) => {
    const result = await checkOverdueOverlap({
      overdueDdStart: values.overdueDdStart,
      overdueDdEnd: values.overdueDdEnd,
      id,
    });
    if (!result.passed) {
      throw new Error(result.message || t('逾期阶段与现存规则有重叠，请重新设置'));
    }
  };

  const handleSubmit = async (values: AutoAssignRuleSaveRequest) => {
    if (values.overdueDdStart > values.overdueDdEnd) {
      throw new Error(t('逾期天数始不能大于逾期天数止'));
    }
    if (modalMode === 'edit' && currentRecord?.id) {
      await ensureNoOverlap(values, currentRecord.id);
      await updateAutoAssignRule(currentRecord.id, values);
    } else {
      await ensureNoOverlap(values);
      await createAutoAssignRule(values);
    }
    message.success(t('保存成功'));
    reloadTable();
  };

  const columns: ProColumns<AutoAssignRuleDto>[] = [
    { title: t('规则编号'), dataIndex: 'id', search: false },
    { title: t('逾期天数始'), dataIndex: 'overdueDdStart', search: false },
    { title: t('逾期天数止'), dataIndex: 'overdueDdEnd', search: false },
    {
      title: t('外包方式'),
      dataIndex: 'placTypeLabel',
      search: false,
      renderText: (_, record) => record.placTypeLabel || record.placType,
    },
    {
      title: t('权重条件'),
      dataIndex: 'weightConditionLabel',
      search: false,
      renderText: (_, record) =>
        record.weightConditionLabel || record.weightCondition,
    },
    {
      title: t('权重口径'),
      dataIndex: 'weightScopeLabel',
      search: false,
      renderText: (_, record) => record.weightScopeLabel || record.weightScope,
    },
    {
      title: t('退案日期'),
      dataIndex: 'returnDate',
      search: false,
      renderText: (value) => value || '-',
    },
    { title: t('派案频次'), dataIndex: 'assignFrequency', search: false },
    {
      title: t('操作'),
      valueType: 'option',
      width: 180,
      render: (_, record) => (
        <Space size={0}>
          {access.canManageAutoAssignRules ? (
            <>
              <Button
                type="link"
                onClick={() => {
                  setCurrentRecord(record);
                  setModalMode('edit');
                  setModalOpen(true);
                }}
              >
                {t('编辑')}
              </Button>
              <Popconfirm
                title={t(
                  '确认删除该规则配置吗？删除后相关的OCA配置也将被删除。',
                )}
                onConfirm={async () => {
                  await deleteAutoAssignRule(record.id);
                  message.success(t('删除成功'));
                  reloadTable();
                }}
              >
                <Button type="link" danger>
                  {t('删除')}
                </Button>
              </Popconfirm>
            </>
          ) : null}
          <Button
            type="link"
            onClick={() => {
              setOcaRule(record);
              setOcaOpen(true);
            }}
          >
            {t('OCA')}
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer
      title={t('外包自动派案规则')}
      subTitle={t('维护自动派案规则及 OCA 权重明细。')}
    >
      <ProTable<AutoAssignRuleDto>
        rowKey="id"
        actionRef={actionRef}
        columns={columns}
        search={false}
        pagination={false}
        toolBarRender={() =>
          [
            access.canManageAutoAssignRules ? (
              <Button
                key="create"
                type="primary"
                onClick={() => {
                  setCurrentRecord(undefined);
                  setModalMode('create');
                  setModalOpen(true);
                }}
              >
                {t('新增')}
              </Button>
            ) : null,
            <Button
              key="logs"
              onClick={() => history.push('/outsource/auto-assign-logs')}
            >
              {t('派案记录')}
            </Button>,
          ].filter(Boolean)
        }
        request={async () => {
          const data = await queryAutoAssignRules();
          return { data, success: true, total: data.length };
        }}
        locale={{ emptyText: t('暂无自动派案规则配置') }}
        scroll={{ x: 1100 }}
      />

      {access.canManageAutoAssignRules ? (
        <RuleModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          placTypes={placTypes}
          weightConditions={weightConditions}
          weightScopes={weightScopes}
          onOpenChange={setModalOpen}
          onSubmit={handleSubmit}
        />
      ) : null}

      <OcaDrawer
        open={ocaOpen}
        canManage={!!access.canManageAutoAssignRules}
        rule={ocaRule}
        onClose={() => {
          setOcaOpen(false);
          setOcaRule(undefined);
        }}
      />
    </PageContainer>
  );
};

export default AutoAssignRulesPage;
