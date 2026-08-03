import {
  downloadCollectionActionImportTemplate,
  importCollectionAction,
} from '@/features/outsource/collection-action-import/api';
import { PageContainer } from '@ant-design/pro-components';
import { DownloadOutlined, UploadOutlined } from '@ant-design/icons';
import { App, Button, Card, Space, Typography, Upload } from 'antd';
import type { UploadFile } from 'antd/es/upload/interface';
import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';

/**
 * 外部催收行动导入页：下载模板、选择 Excel、提交导入并展示结果。
 */
const CollectionActionImportPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [fileList, setFileList] = useState<UploadFile[]>([]);
  const [submitting, setSubmitting] = useState(false);
  const [downloading, setDownloading] = useState(false);
  const [resultMessage, setResultMessage] = useState<string | null>(null);
  const [resultSuccess, setResultSuccess] = useState<boolean | null>(null);

  /** 下载标准导入模板到本地。 */
  const handleDownloadTemplate = async () => {
    setDownloading(true);
    try {
      await downloadCollectionActionImportTemplate();
      message.success(t('模板已下载'));
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('模板下载失败'));
    } finally {
      setDownloading(false);
    }
  };

  /** 校验扩展名后上传并导入；结果文案展示在页面中，可返回继续导入。 */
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
    setResultMessage(null);
    setResultSuccess(null);
    try {
      const result = await importCollectionAction(file);
      setResultSuccess(result.success);
      setResultMessage(result.message);
      if (result.success) {
        message.success(t('导入成功！'));
        setFileList([]);
      } else {
        message.error(t('导入失败'));
      }
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('导入失败'));
    } finally {
      setSubmitting(false);
    }
  };

  /** 清空结果区，回到上传表单。 */
  const handleBack = () => {
    setResultMessage(null);
    setResultSuccess(null);
  };

  return (
    <PageContainer title={t('外部催收行动导入')}>
      <Card>
        <Space direction="vertical" style={{ width: '100%' }} size="middle">
          <div style={{ textAlign: 'right' }}>
            <Button
              type="link"
              icon={<DownloadOutlined />}
              loading={downloading}
              onClick={() => void handleDownloadTemplate()}
            >
              {t('下载模板')}
            </Button>
          </div>

          {resultMessage == null ? (
            <Space align="start" wrap>
              <Typography.Text>
                <Typography.Text type="danger">*</Typography.Text>
                {t('选择文件')}
              </Typography.Text>
              <Upload
                accept=".xls,.xlsx"
                maxCount={1}
                fileList={fileList}
                beforeUpload={() => false}
                onChange={({ fileList: next }) => setFileList(next)}
              >
                <Button icon={<UploadOutlined />}>{t('选择文件')}</Button>
              </Upload>
              <Button type="primary" loading={submitting} onClick={() => void handleImport()}>
                {t('导入')}
              </Button>
            </Space>
          ) : (
            <Space direction="vertical" style={{ width: '100%' }}>
              <Typography.Paragraph
                style={{
                  marginBottom: 0,
                  whiteSpace: 'pre-wrap',
                  color: resultSuccess === false ? '#cf1322' : undefined,
                }}
              >
                {resultMessage}
              </Typography.Paragraph>
              <Button type="link" onClick={handleBack}>
                {t('返回')}
              </Button>
            </Space>
          )}
        </Space>
      </Card>
    </PageContainer>
  );
};

export default CollectionActionImportPage;
