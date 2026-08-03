import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
  ProTable,
} from '@ant-design/pro-components';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { App, Button, Drawer, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createAutoAssignOca,
  deleteAutoAssignOca,
  getAutoAssignOcaPreAdd,
  queryAutoAssignOcas,
  updateAutoAssignOca,
} from '../api';
import type {
  AutoAssignOcaDto,
  AutoAssignRuleDto,
  OptionItem,
} from '../types';

type OcaDrawerProps = {
  open: boolean;
  canManage: boolean;
  rule?: AutoAssignRuleDto;
  onClose: () => void;
};

/**
 * 规则 OCA 明细抽屉：列表、新增、编辑权重、删除。
 */
export const OcaDrawer: React.FC<OcaDrawerProps> = ({
  open,
  canManage,
  rule,
  onClose,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [createOpen, setCreateOpen] = useState(false);
  const [editOpen, setEditOpen] = useState(false);
  const [currentOca, setCurrentOca] = useState<AutoAssignOcaDto>();
  const [agentOptions, setAgentOptions] = useState<OptionItem[]>([]);

  const ruleId = rule?.id;

  useEffect(() => {
    if (open) {
      actionRef.current?.reload();
    }
  }, [open, ruleId]);

  /** 打开新增前加载尚未配置到当前规则的公司岗位。 */
  const openCreate = async () => {
    if (!ruleId) {
      return;
    }
    const response = await getAutoAssignOcaPreAdd(ruleId);
    setAgentOptions(response.agents ?? []);
    setCreateOpen(true);
  };

  const columns: ProColumns<AutoAssignOcaDto>[] = [
    { title: t('规则ID'), dataIndex: 'ruleId', search: false },
    { title: t('OCA公司ID'), dataIndex: 'agentId', search: false },
    { title: t('OCA公司名称'), dataIndex: 'agentName', search: false },
    { title: t('岗位ID'), dataIndex: 'positionId', search: false },
    { title: t('权重'), dataIndex: 'weight', search: false },
    {
      title: t('操作'),
      valueType: 'option',
      width: 140,
      render: (_, record) =>
        canManage ? (
          <Space size={0}>
            <Button
              type="link"
              onClick={() => {
                setCurrentOca(record);
                setEditOpen(true);
              }}
            >
              {t('编辑')}
            </Button>
            <Popconfirm
              title={t('确认删除该OCA配置吗？')}
              onConfirm={async () => {
                if (!ruleId) {
                  return;
                }
                await deleteAutoAssignOca(
                  ruleId,
                  record.agentId,
                  record.positionId,
                );
                message.success(t('删除成功'));
                actionRef.current?.reload();
              }}
            >
              <Button type="link" danger>
                {t('删除')}
              </Button>
            </Popconfirm>
          </Space>
        ) : null,
    },
  ];

  return (
    <>
      <Drawer
        title={t('OCA明细配置')}
        width={860}
        open={open}
        onClose={onClose}
        destroyOnHidden
      >
        <ProTable<AutoAssignOcaDto>
          rowKey={(row) => `${row.ruleId}_${row.agentId}_${row.positionId}`}
          actionRef={actionRef}
          columns={columns}
          search={false}
          pagination={false}
          headerTitle={
            ruleId
              ? `${t('规则编号')}：${ruleId}${
                  rule?.overdueDdStart != null
                    ? `（${rule.overdueDdStart}-${rule.overdueDdEnd}）`
                    : ''
                }`
              : undefined
          }
          toolBarRender={() =>
            canManage
              ? [
                  <Button key="create" type="primary" onClick={() => void openCreate()}>
                    {t('新增OCA')}
                  </Button>,
                ]
              : []
          }
          request={async () => {
            if (!ruleId) {
              return { data: [], success: true, total: 0 };
            }
            const data = await queryAutoAssignOcas(ruleId);
            return { data, success: true, total: data.length };
          }}
          locale={{ emptyText: t('暂无OCA配置') }}
        />
      </Drawer>

      <ModalForm<{ agentPositionId: string; weight: number }>
        title={t('新增OCA明细')}
        open={createOpen}
        modalProps={{ destroyOnHidden: true, maskClosable: false }}
        onOpenChange={setCreateOpen}
        onFinish={async (values) => {
          if (!ruleId) {
            return false;
          }
          const parts = String(values.agentPositionId || '').split('|');
          if (parts.length !== 2) {
            message.error(t('选择的公司岗位信息格式错误'));
            return false;
          }
          await createAutoAssignOca(ruleId, {
            agentId: parts[0],
            positionId: parts[1],
            weight: Number(values.weight),
          });
          message.success(t('保存成功'));
          actionRef.current?.reload();
          return true;
        }}
      >
        <ProFormSelect
          name="agentPositionId"
          label={t('OCA公司及岗位')}
          options={agentOptions.map((item) => ({
            value: item.value,
            label: item.label,
          }))}
          rules={[{ required: true, message: t('请选择OCA公司及岗位') }]}
          extra={t('只显示未在当前规则中配置的外包公司及岗位')}
        />
        <ProFormDigit
          name="weight"
          label={t('权重')}
          min={1}
          fieldProps={{ precision: 0, maxLength: 2 }}
          rules={[{ required: true, message: t('请输入权重') }]}
          extra={t('必须为正整数')}
        />
      </ModalForm>

      <ModalForm<{ weight: number }>
        title={t('编辑OCA明细')}
        open={editOpen}
        initialValues={{ weight: currentOca?.weight }}
        modalProps={{ destroyOnHidden: true, maskClosable: false }}
        onOpenChange={setEditOpen}
        onFinish={async (values) => {
          if (!ruleId || !currentOca) {
            return false;
          }
          await updateAutoAssignOca(ruleId, {
            agentId: currentOca.agentId,
            positionId: currentOca.positionId,
            weight: Number(values.weight),
          });
          message.success(t('保存成功'));
          actionRef.current?.reload();
          return true;
        }}
      >
        <ProFormDigit
          name="weight"
          label={t('权重')}
          min={1}
          fieldProps={{ precision: 0, maxLength: 2 }}
          rules={[{ required: true, message: t('请输入权重') }]}
          extra={t('必须为正整数')}
        />
      </ModalForm>
    </>
  );
};
