import {
  deleteCollectionTaskAttachment,
  downloadCollectionTaskAttachment,
  getCollectionTaskAttachOptions,
  uploadCollectionTaskAttachment,
} from './api';
import type {
  AttachDrawerMode,
  CollectionAttachOptionsResponse,
  CollectionAttachmentRow,
} from './types';
import { DeleteOutlined, DownloadOutlined, UploadOutlined } from '@ant-design/icons';
import type { ProColumns } from '@ant-design/pro-components';
import { ProTable } from '@ant-design/pro-components';
import { App, Button, Drawer, Select, Space, Upload } from 'antd';
import type { UploadFile } from 'antd/es/upload/interface';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type AttachDrawerProps = {
  open: boolean;
  taskId: string;
  /** edit=ATTACH 可上传删除；view=ATTACHVIEW 只读列表 */
  mode?: AttachDrawerMode;
  onClose: () => void;
};

const MAX_FILE_BYTES = 15 * 1024 * 1024;
const PBOC_TYPE = '0021';

/**
 * 任务详情「附件 / 附件查看」抽屉。
 * edit：选类型 + 上传 + 列表下载/删除；view：仅列表与下载。
 */
const AttachDrawer: React.FC<AttachDrawerProps> = ({
  open,
  taskId,
  mode = 'edit',
  onClose,
}) => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const editable = mode === 'edit';
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [options, setOptions] = useState<CollectionAttachOptionsResponse>();
  const [selectedAtmtType, setSelectedAtmtType] = useState<string>();
  const [uploadFiles, setUploadFiles] = useState<UploadFile[]>([]);

  const loadOptions = async () => {
    setLoading(true);
    try {
      const response = await getCollectionTaskAttachOptions(taskId);
      setOptions(response);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!open) {
      setOptions(undefined);
      setSelectedAtmtType(undefined);
      setUploadFiles([]);
      return;
    }
    void loadOptions();
  }, [open, taskId]);

  const typeOptions = useMemo(
    () =>
      (options?.attachmentTypes ?? []).map((item) => ({
        value: item.value,
        label: item.label,
      })),
    [options?.attachmentTypes],
  );

  const handleUpload = async () => {
    if (!selectedAtmtType) {
      message.warning(t('附件类型为空,请选择附件类型？'));
      return;
    }
    const file = uploadFiles[0]?.originFileObj;
    if (!file) {
      message.warning(t('请选择文件'));
      return;
    }
    const fileName = uploadFiles[0]?.name || file.name;
    if (
      selectedAtmtType === PBOC_TYPE &&
      !fileName.toLowerCase().endsWith('.pdf')
    ) {
      message.warning(t('PBOC类型只能上传PDF文件'));
      return;
    }
    if (file.size > MAX_FILE_BYTES) {
      message.warning(t('文件大小不能超过 15 M'));
      return;
    }

    const confirmed = await new Promise<boolean>((resolve) => {
      modal.confirm({
        title: t('是否确认上传此文件？'),
        onOk: () => resolve(true),
        onCancel: () => resolve(false),
      });
    });
    if (!confirmed) {
      return;
    }

    setUploading(true);
    try {
      await uploadCollectionTaskAttachment(
        taskId,
        selectedAtmtType,
        file as File,
        fileName,
      );
      message.success(t('附件上传成功'));
      setUploadFiles([]);
      await loadOptions();
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('附件上传失败'));
    } finally {
      setUploading(false);
    }
  };

  const handleDownload = async (row: CollectionAttachmentRow) => {
    try {
      await downloadCollectionTaskAttachment(taskId, row.atmtId, row.realName);
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('附件下载失败'));
    }
  };

  const handleDelete = async (row: CollectionAttachmentRow) => {
    const confirmed = await new Promise<boolean>((resolve) => {
      modal.confirm({
        title: t('是否确认删除此文件？'),
        onOk: () => resolve(true),
        onCancel: () => resolve(false),
      });
    });
    if (!confirmed) {
      return;
    }
    try {
      await deleteCollectionTaskAttachment(taskId, row.atmtId);
      message.success(t('附件已删除'));
      await loadOptions();
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('附件删除失败'));
    }
  };

  const columns: ProColumns<CollectionAttachmentRow>[] = [
    { title: t('附件类型'), dataIndex: 'atmtTypeName', ellipsis: true, width: 120 },
    { title: t('文件名'), dataIndex: 'realName', ellipsis: true },
    { title: t('上传用户ID'), dataIndex: 'uploadUserId', width: 100 },
    { title: t('上传时间'), dataIndex: 'uploadTime', width: 160 },
    {
      title: t('操作'),
      valueType: 'option',
      width: editable ? 140 : 80,
      render: (_, row) => [
        <Button
          key="download"
          type="link"
          size="small"
          icon={<DownloadOutlined />}
          onClick={() => void handleDownload(row)}
        >
          {t('下载')}
        </Button>,
        editable ? (
          <Button
            key="delete"
            type="link"
            size="small"
            danger
            icon={<DeleteOutlined />}
            onClick={() => void handleDelete(row)}
          >
            {t('删除')}
          </Button>
        ) : null,
      ],
    },
  ];

  return (
    <Drawer
      title={editable ? t('附件') : t('附件查看')}
      width={800}
      open={open}
      onClose={onClose}
      destroyOnClose
    >
      {editable ? (
        <Space wrap style={{ marginBottom: 16 }}>
          <Select
            allowClear
            style={{ width: 240 }}
            value={selectedAtmtType}
            onChange={setSelectedAtmtType}
            placeholder={t('请选择附件类型')}
            options={typeOptions}
          />
          <Upload
            beforeUpload={() => false}
            fileList={uploadFiles}
            maxCount={1}
            onChange={(info) => setUploadFiles(info.fileList)}
          >
            <Button icon={<UploadOutlined />}>{t('选择文件')}</Button>
          </Upload>
          <Button type="primary" loading={uploading} onClick={() => void handleUpload()}>
            {t('上传')}
          </Button>
        </Space>
      ) : null}
      <ProTable<CollectionAttachmentRow>
        rowKey="atmtId"
        search={false}
        options={false}
        pagination={{ pageSize: 20 }}
        size="small"
        loading={loading}
        locale={{ emptyText: t('暂无附件') }}
        columns={columns}
        dataSource={options?.attachments ?? []}
      />
    </Drawer>
  );
};

export default AttachDrawer;
