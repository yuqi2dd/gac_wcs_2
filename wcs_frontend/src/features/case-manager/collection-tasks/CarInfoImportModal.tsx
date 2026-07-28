import {
  downloadCarInfoImportTemplate,
  importCarInfo,
} from '@/features/case-manager/collection-tasks/api';
import { App, Button, Modal, Space, Typography, Upload } from 'antd';
import type { UploadFile } from 'antd/es/upload/interface';
import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';

type CarInfoImportModalProps = {
  open: boolean;
  taskCategoryId?: string | null;
  type?: string | null;
  onClose: () => void;
  onImported?: () => void;
};

/**
 * 任务处理「导入车辆信息」弹窗：模板下载 + Excel 上传 + 结果明细。
 */
const CarInfoImportModal: React.FC<CarInfoImportModalProps> = ({
  open,
  taskCategoryId,
  type,
  onClose,
  onImported,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [fileList, setFileList] = useState<UploadFile[]>([]);
  const [submitting, setSubmitting] = useState(false);
  const [downloading, setDownloading] = useState(false);
  const [resultMessages, setResultMessages] = useState<string[]>([]);
  const [resultSuccess, setResultSuccess] = useState<boolean | null>(null);

  const resetState = () => {
    setFileList([]);
    setSubmitting(false);
    setDownloading(false);
    setResultMessages([]);
    setResultSuccess(null);
  };

  const handleClose = () => {
    resetState();
    onClose();
  };

  const handleDownloadTemplate = async () => {
    setDownloading(true);
    try {
      await downloadCarInfoImportTemplate();
      message.success(t('模板已下载'));
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('模板下载失败'));
    } finally {
      setDownloading(false);
    }
  };

  const handleImport = async () => {
    const file = fileList[0]?.originFileObj;
    if (!file) {
      message.warning(t('请选择文件'));
      return;
    }
    if (!taskCategoryId || !type) {
      message.warning(t('请先选择任务队列后再导入'));
      return;
    }
    const lowerName = file.name.toLowerCase();
    if (!lowerName.endsWith('.xls') && !lowerName.endsWith('.xlsx')) {
      message.error(t('文件格式错误'));
      return;
    }

    setSubmitting(true);
    setResultMessages([]);
    setResultSuccess(null);
    try {
      const result = await importCarInfo(file, taskCategoryId, type);
      setResultSuccess(result.success);
      setResultMessages(result.messages ?? []);
      if (result.success) {
        message.success(t('导入成功！'));
        onImported?.();
      } else {
        message.error(t('导入失败'));
      }
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('车辆信息导入失败'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      title={t('车辆信息导入')}
      open={open}
      onCancel={handleClose}
      destroyOnHidden
      footer={[
        <Button key="cancel" onClick={handleClose}>
          {t('关闭')}
        </Button>,
        <Button key="import" type="primary" loading={submitting} onClick={() => void handleImport()}>
          {t('导入')}
        </Button>,
      ]}
    >
      <Space direction="vertical" style={{ width: '100%' }} size="middle">
        <div style={{ textAlign: 'right' }}>
          <Button type="link" loading={downloading} onClick={() => void handleDownloadTemplate()}>
            {t('下载模板')}
          </Button>
        </div>
        <Space align="start">
          <Typography.Text>
            <Typography.Text type="danger">*</Typography.Text>
            {t('请选择文件')}
          </Typography.Text>
          <Upload
            accept=".xls,.xlsx"
            maxCount={1}
            fileList={fileList}
            beforeUpload={() => false}
            onChange={({ fileList: next }) => setFileList(next)}
          >
            <Button>{t('选择文件')}</Button>
          </Upload>
        </Space>
        {resultMessages.length > 0 ? (
          <div>
            {resultMessages.map((item) => (
              <Typography.Paragraph
                key={item}
                style={{ marginBottom: 4, color: resultSuccess === false ? '#cf1322' : undefined }}
              >
                {item}
              </Typography.Paragraph>
            ))}
          </div>
        ) : null}
      </Space>
    </Modal>
  );
};

export default CarInfoImportModal;
