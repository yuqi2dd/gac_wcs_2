import {
  type ActionType,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import { App, Button, Drawer, Popconfirm, Space } from 'antd';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { adaptItemsPage } from '@/shared/http';
import { CrudModal } from './CrudModal';
import type {
  CrudPageConfig,
  CrudRecord,
  CrudRemovePayload,
  CrudSavePayload,
} from './types';

type CrudPageProps<
  TRecord extends CrudRecord,
  TSavePayload extends CrudSavePayload,
  TRemovePayload extends CrudRemovePayload,
> = {
  config: CrudPageConfig<TRecord, TSavePayload, TRemovePayload>;
  canManage: boolean;
};

/**
 * L1 配置驱动 CRUD 页。新业务参数/系统配置类菜单应优先复用本组件。
 */
export const CrudPage = <
  TRecord extends CrudRecord,
  TSavePayload extends CrudSavePayload,
  TRemovePayload extends CrudRemovePayload,
>({
  config,
  canManage,
}: CrudPageProps<TRecord, TSavePayload, TRemovePayload>) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<TRecord>();
  const [viewRecord, setViewRecord] = useState<TRecord>();
  const [viewOpen, setViewOpen] = useState(false);

  const enableCreate = config.enableCreate !== false;
  const enableDelete = config.enableDelete !== false;
  const enableSearch = config.enableSearch === true;

  const reloadTable = () => actionRef.current?.reload();

  return (
    <>
      <ProTable<TRecord>
        rowKey={(record) => String(record[config.idKey])}
        actionRef={actionRef}
        search={enableSearch ? undefined : false}
        columns={[
          ...config.columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 180,
            search: false,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  onClick={async () => {
                    const detail = await config.detail(
                      String(record[config.idKey]),
                    );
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
                      const detail = await config.detail(
                        String(record[config.idKey]),
                      );
                      setCurrentRecord(detail);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {canManage && enableDelete ? (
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
          const { current, pageSize, ...filters } = params;
          return adaptItemsPage(
            await config.query({
              page: current ?? 1,
              size: pageSize ?? 20,
              ...filters,
            }),
          );
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 20 }}
        toolBarRender={() =>
          canManage && enableCreate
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
        <CrudModal<TRecord, TSavePayload>
          entityName={config.entityName}
          mode={modalMode}
          open={modalOpen}
          fields={config.fields}
          formLayout={config.formLayout}
          initialValues={
            {
              ...(config.defaultValues ?? {}),
              ...(currentRecord ?? {}),
            } as Partial<TRecord>
          }
          onOpenChange={setModalOpen}
          onSubmit={async (values) => {
            // 合并当前记录，确保主键等未出现在表单控件中的字段仍能提交
            const payload = config.toSavePayload({
              ...(currentRecord ?? {}),
              ...(values as Partial<TRecord>),
            } as Partial<TRecord>);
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
        width={720}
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
                tooltip: field.tooltip ? t(field.tooltip) : undefined,
                dataIndex: field.dataIndex,
                renderText:
                  field.component === 'select'
                    ? (value: string | null | undefined) =>
                        field.options?.find((option) => option.value === value)
                          ?.label ??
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
