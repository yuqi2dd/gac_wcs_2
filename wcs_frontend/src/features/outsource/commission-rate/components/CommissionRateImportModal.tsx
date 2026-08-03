import { App, Button, Modal, Space, Typography, Upload } from 'antd';
import type { UploadFile } from 'antd/es/upload/interface';
import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  downloadCommissionRateTemplate,
  importCommissionRates,
} from '@/features/outsource/commission-rate/api';

type CommissionRateImportModalProps = {
  open: boolean;
  onClose: () => void;
  onImported?: () => void;
};

/**
 * 佣金计算基数 Excel 导入弹窗：模板下载 + 文件上传 + 结果明细。
 * 导入成功会全量替换现有配置，需在列表页二次确认后再打开本弹窗。
 */
const CommissionRateImportModal: React.FC<CommissionRateImportModalProps> = ({
  open,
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
      await downloadCommissionRateTemplate();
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
    const lowerName = file.name.toLowerCase();
    if (!lowerName.endsWith('.xls') && !lowerName.endsWith('.xlsx')) {
      message.error(t('文件格式不符合，请重新下载模板文件！'));
      return;
    }

    setSubmitting(true);
    setResultMessages([]);
    setResultSuccess(null);
    try {
      const result = await importCommissionRates(file);
      setResultSuccess(result.success);
      setResultMessages(result.messages ?? []);
      if (result.success) {
        message.success(t('操作成功！'));
        onImported?.();
      } else {
        message.error(t('导入失败'));
      }
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('导入失败'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      title={t('导入佣金计算基数')}
      open={open}
      onCancel={handleClose}
      destroyOnHidden
      footer={[
        <Button key="cancel" onClick={handleClose}>
          {t('关闭')}
        </Button>,
        <Button
          key="import"
          type="primary"
          loading={submitting}
          onClick={() => void handleImport()}
        >
          {t('导入')}
        </Button>,
      ]}
    >
      <Space direction="vertical" style={{ width: '100%' }} size="middle">
        <Typography.Paragraph type="secondary" style={{ marginBottom: 0 }}>
          {t('导入将先归档现有数据，再清空并写入 Excel 中的全部有效行。')}
        </Typography.Paragraph>
        <div style={{ textAlign: 'right' }}>
          <Button
            type="link"
            loading={downloading}
            onClick={() => void handleDownloadTemplate()}
          >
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
                style={{
                  marginBottom: 4,
                  color: resultSuccess === false ? '#cf1322' : undefined,
                }}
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

export default CommissionRateImportModal;
