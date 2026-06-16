import {
  type ActionType,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import { App, Button, Drawer, Popconfirm, Space } from 'antd';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { EntityModal } from './EntityModal';
import type {
  EntityPageConfig,
  EntityRecord,
  EntityRemovePayload,
  EntitySavePayload,
} from '../types';

type EntityCrudPageProps<
  TRecord extends EntityRecord,
  TSavePayload extends EntitySavePayload,
  TRemovePayload extends EntityRemovePayload,
> = {
  config: EntityPageConfig<TRecord, TSavePayload, TRemovePayload>;
  canManage: boolean;
};

export const EntityCrudPage = <
  TRecord extends EntityRecord,
  TSavePayload extends EntitySavePayload,
  TRemovePayload extends EntityRemovePayload,
>({
  config,
  canManage,
}: EntityCrudPageProps<TRecord, TSavePayload, TRemovePayload>) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<TRecord>();
  const [viewRecord, setViewRecord] = useState<TRecord>();
  const [viewOpen, setViewOpen] = useState(false);

  const reloadTable = () => actionRef.current?.reload();

  return (
    <>
      <ProTable<TRecord>
        rowKey={(record) => String(record[config.idKey])}
        actionRef={actionRef}
        search={false}
        columns={[
          ...config.columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 180,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  onClick={async () => {
                    const detail = await config.detail(String(record[config.idKey]));
                    setViewRecord(detail);
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {canManage ? (
                  <Button
                    type="link"
                    onClick={async () => {
                      const detail = await config.detail(String(record[config.idKey]));
                      setCurrentRecord(detail);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {canManage ? (
                  <Popconfirm
                    title={(() => {
                      const raw = config.getDeleteConfirmText(record);
                      const [key, value] = raw.split('|');
                      const variableName =
                        key.match(/\{\{(.+?)\}\}/)?.[1] ?? 'value';
                      return t(key, { [variableName]: value });
                    })()}
                    onConfirm={async () => {
                      await config.remove(config.toRemovePayload(record));
                      message.success(t('删除成功'));
                      reloadTable();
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
        ]}
        request={async (params) => {
          const response = await config.query({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          });

          return {
            data: response.items,
            success: true,
            total: response.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
        toolBarRender={() =>
          canManage
            ? [
                <Button
                  key="create"
                  type="primary"
                  onClick={() => {
                    setCurrentRecord(undefined);
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  {t(`新增${config.entityName}`)}
                </Button>,
              ]
            : []
        }
      />

      {canManage ? (
        <EntityModal<TRecord, TSavePayload>
          entityName={config.entityName}
          mode={modalMode}
          open={modalOpen}
          fields={config.fields}
          initialValues={{
            ...(config.defaultValues ?? {}),
            ...(currentRecord ?? {}),
          } as Partial<TRecord>}
          onOpenChange={setModalOpen}
          onSubmit={async (values) => {
            const payload = config.toSavePayload(values as Partial<TRecord>);
            if (modalMode === 'create') {
              await config.create(payload);
              message.success(t(config.createSuccessText ?? '创建成功'));
            } else {
              await config.update(payload);
              message.success(t(config.updateSuccessText ?? '更新成功'));
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}

      <Drawer
        title={t(`查看${config.entityName}`)}
        width={640}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<TRecord>
            column={2}
            dataSource={viewRecord}
            columns={config.fields
              .filter((field) => !field.hideInDetail)
              .map((field) => ({
                title: t(field.title),
                dataIndex: field.dataIndex,
                renderText:
                  field.component === 'select'
                    ? (value: string | null | undefined) =>
                        field.options?.find((option) => option.value === value)?.label ??
                        value ??
                        ''
                    : undefined,
              }))}
          />
        ) : null}
      </Drawer>
    </>
  );
};
