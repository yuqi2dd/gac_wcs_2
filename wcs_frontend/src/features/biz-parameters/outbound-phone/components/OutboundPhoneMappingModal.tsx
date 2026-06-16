import { DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { ModalForm, ProFormSelect } from '@ant-design/pro-components';
import { App, Button, Modal, Popconfirm, Space, Table } from 'antd';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  addOutboundPhoneMapping,
  deleteOutboundPhoneMapping,
  getOutboundPhoneMappingPreAdd,
  queryOutboundPhoneMappings,
} from '../api';
import type {
  OutboundPhoneCategoryMappingAddRequest,
  OutboundPhoneCategoryMappingPreAddResponse,
  OutboundPhoneCategoryMappingRow,
} from '../types';

type OutboundPhoneMappingModalProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export const OutboundPhoneMappingModal: React.FC<
  OutboundPhoneMappingModalProps
> = ({ open, onOpenChange }) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [mappings, setMappings] = useState<OutboundPhoneCategoryMappingRow[]>(
    [],
  );
  const [preAdd, setPreAdd] =
    useState<OutboundPhoneCategoryMappingPreAddResponse>();
  const [addOpen, setAddOpen] = useState(false);

  const loadData = async () => {
    const [mappingRows, preAddResponse] = await Promise.all([
      queryOutboundPhoneMappings(),
      getOutboundPhoneMappingPreAdd(),
    ]);
    setMappings(mappingRows);
    setPreAdd(preAddResponse);
  };

  useEffect(() => {
    if (!open) {
      return;
    }

    void loadData();
  }, [open]);

  return (
    <>
      <Modal
        title={t('外呼号码队列配置')}
        open={open}
        width={760}
        onCancel={() => onOpenChange(false)}
        onOk={() => onOpenChange(false)}
        destroyOnHidden
      >
        <Space style={{ marginBottom: 16 }}>
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => setAddOpen(true)}
          >
            {t('新增映射')}
          </Button>
        </Space>
        <Table<OutboundPhoneCategoryMappingRow>
          rowKey="id"
          pagination={false}
          dataSource={mappings}
          columns={[
            { title: t('外呼号码'), dataIndex: 'phoneNo' },
            { title: t('任务队列'), dataIndex: 'taskCategoryId' },
            {
              title: t('任务队列名称'),
              render: (_, record) =>
                record.taskCategoryNameCn ||
                record.taskCategoryNameEn ||
                record.taskCategoryId,
            },
            {
              title: t('操作'),
              width: 120,
              render: (_, record) => (
                <Popconfirm
                  title={t('确认删除映射 {{phoneNo}} / {{taskCategoryId}}？', {
                    phoneNo: record.phoneNo,
                    taskCategoryId: record.taskCategoryId,
                  })}
                  onConfirm={async () => {
                    await deleteOutboundPhoneMapping(record.id);
                    message.success(t('删除成功'));
                    await loadData();
                  }}
                >
                  <Button type="link" danger icon={<DeleteOutlined />}>
                    {t('删除')}
                  </Button>
                </Popconfirm>
              ),
            },
          ]}
        />
      </Modal>

      <ModalForm<OutboundPhoneCategoryMappingAddRequest>
        title={t('新增外呼号码队列映射')}
        open={addOpen}
        modalProps={{
          destroyOnHidden: true,
          maskClosable: false,
          width: 680,
        }}
        onOpenChange={setAddOpen}
        onFinish={async (values) => {
          await addOutboundPhoneMapping(values);
          message.success(t('创建成功'));
          setAddOpen(false);
          await loadData();
          return true;
        }}
      >
        <ProFormSelect
          name="phoneNo"
          label={t('外呼号码')}
          options={(preAdd?.phoneOptions ?? []).map((item) => ({
            value: item.value,
            label: item.labelCn || item.labelEn || item.value,
          }))}
          rules={[{ required: true, message: t('请选择外呼号码') }]}
        />
        <ProFormSelect
          name="taskCategoryId"
          label={t('任务队列')}
          options={(preAdd?.taskCategoryOptions ?? []).map((item) => ({
            value: item.taskCategoryId,
            label:
              item.taskCategoryNameCn ||
              item.taskCategoryNameEn ||
              item.taskCategoryId,
          }))}
          rules={[{ required: true, message: t('请选择任务队列') }]}
        />
      </ModalForm>
    </>
  );
};
