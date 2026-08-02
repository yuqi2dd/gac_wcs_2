import {
  AppstoreOutlined,
  CarOutlined,
  CloseCircleOutlined,
  DownloadOutlined,
  ExportOutlined,
  FlagOutlined,
  MailOutlined,
  MessageOutlined,
  PaperClipOutlined,
  PartitionOutlined,
  SaveOutlined,
  SwapOutlined,
  TagOutlined,
  TeamOutlined,
  ToolOutlined,
  UserOutlined,
} from '@ant-design/icons';
import { Alert, App, Drawer, List, Space, Typography, theme } from 'antd';
import type { ReactNode } from 'react';
import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { CollectionTaskOperation } from '@/features/case-manager/collection-tasks/types';
import AttachDrawer from '@/features/operate-button/attach';
import type { AttachDrawerMode } from '@/features/operate-button/attach/types';
import FieldExportDrawer from '@/features/operate-button/field-export';
import FlagDrawer from '@/features/operate-button/flag';
import LetterDrawer from '@/features/operate-button/letter';
import ParallelDrawer from '@/features/operate-button/parallel';
import SmsDrawer from '@/features/operate-button/sms';
import StageTransferDrawer from '@/features/operate-button/stage-transfer';
import StrawDrawer from '@/features/operate-button/straw';
import TransferDrawer from '@/features/operate-button/transfer';

type TaskOperationDrawerProps = {
  open: boolean;
  taskId: string;
  operations: CollectionTaskOperation[];
  onClose: () => void;
  /** 转发成功后的导航（应对齐 getNextTask，勿刷新已关闭旧任务） */
  onTransferred?: () => Promise<void> | void;
  /** 并行催收成功后刷新详情（源任务仍打开） */
  onParallelSaved?: () => Promise<void> | void;
  /** 短信/信函等操作成功后刷新详情（源任务仍打开） */
  onOperateSaved?: () => Promise<void> | void;
};

/** 已迁移到新系统的操作码 */
const MIGRATED_OPERATE_CODES = new Set([
  'TRANS',
  'ASSIST',
  'SMS',
  'LETTER',
  'ATTACH',
  'ATTACHVIEW',
  'STAG_TRANS',
  'FLAG',
  'STRAW',
  'EXPORT',
]);

/** 按 OPERATE_CODE 映射图标，对齐旧 BUTTON_ICON 语义 */
const OPERATE_ICON_MAP: Record<string, ReactNode> = {
  TRANS: <SwapOutlined />,
  ASSIST: <PartitionOutlined />,
  SMEASSIST: <PartitionOutlined />,
  SMS: <MessageOutlined />,
  LETTER: <MailOutlined />,
  ATTACH: <PaperClipOutlined />,
  ATTACHVIEW: <PaperClipOutlined />,
  STAG_TRANS: <ExportOutlined />,
  CUST_INFO: <UserOutlined />,
  SMECSTINFO: <UserOutlined />,
  STRAW: <TeamOutlined />,
  FLAG: <FlagOutlined />,
  EXPORT: <DownloadOutlined />,
  EXPLITIGA: <DownloadOutlined />,
  SKIP: <ToolOutlined />,
  OUTREPAIR: <ToolOutlined />,
  REPOSS: <CarOutlined />,
  SMEREPOSS: <CarOutlined />,
  SAVELITIGA: <SaveOutlined />,
  CLSLITIGA: <CloseCircleOutlined />,
  CLSOUT: <CloseCircleOutlined />,
  MEMO: <TagOutlined />,
};

/**
 * 任务详情「功能操作」抽屉：按 operateCode 分发已迁移按钮。
 */
const TaskOperationDrawer: React.FC<TaskOperationDrawerProps> = ({
  open,
  taskId,
  operations,
  onClose,
  onTransferred,
  onParallelSaved,
  onOperateSaved,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const { token } = theme.useToken();
  const [transferOpen, setTransferOpen] = useState(false);
  const [parallelOpen, setParallelOpen] = useState(false);
  const [smsOpen, setSmsOpen] = useState(false);
  const [letterOpen, setLetterOpen] = useState(false);
  const [attachOpen, setAttachOpen] = useState(false);
  const [attachMode, setAttachMode] = useState<AttachDrawerMode>('edit');
  const [stageTransferOpen, setStageTransferOpen] = useState(false);
  const [flagOpen, setFlagOpen] = useState(false);
  const [strawOpen, setStrawOpen] = useState(false);
  const [fieldExportOpen, setFieldExportOpen] = useState(false);

  const handleOperateClick = (operateCode: string) => {
    if (operateCode === 'TRANS') {
      setTransferOpen(true);
      return;
    }
    if (operateCode === 'ASSIST') {
      setParallelOpen(true);
      return;
    }
    if (operateCode === 'SMS') {
      setSmsOpen(true);
      return;
    }
    if (operateCode === 'LETTER') {
      setLetterOpen(true);
      return;
    }
    if (operateCode === 'ATTACH') {
      setAttachMode('edit');
      setAttachOpen(true);
      return;
    }
    if (operateCode === 'ATTACHVIEW') {
      setAttachMode('view');
      setAttachOpen(true);
      return;
    }
    if (operateCode === 'STAG_TRANS') {
      setStageTransferOpen(true);
      return;
    }
    if (operateCode === 'FLAG') {
      setFlagOpen(true);
      return;
    }
    if (operateCode === 'STRAW') {
      setStrawOpen(true);
      return;
    }
    if (operateCode === 'EXPORT') {
      setFieldExportOpen(true);
      return;
    }
    message.info(t('该功能按钮已识别，暂未迁移到新系统。'));
  };

  const handleTransferSuccess = async () => {
    setTransferOpen(false);
    onClose();
    // 源任务已关闭，由详情页走 next-task 导航
    await onTransferred?.();
  };

  const handleParallelSuccess = async () => {
    setParallelOpen(false);
    onClose();
    await onParallelSaved?.();
  };

  const handleSmsSuccess = async () => {
    setSmsOpen(false);
    onClose();
    await onOperateSaved?.();
  };

  const handleLetterSuccess = async () => {
    setLetterOpen(false);
    onClose();
    await onOperateSaved?.();
  };

  const handleFlagSuccess = async () => {
    setFlagOpen(false);
    onClose();
    await onOperateSaved?.();
  };

  const handleStrawSuccess = async () => {
    setStrawOpen(false);
    onClose();
    await onOperateSaved?.();
  };

  const handleFieldExportSuccess = async () => {
    setFieldExportOpen(false);
    onClose();
    await onOperateSaved?.();
  };

  /** 申请成功仅关弹窗，不刷新详情、不 getNextTask（对齐旧 closeDialog） */
  const handleStageTransferSuccess = async () => {
    setStageTransferOpen(false);
    onClose();
  };

  return (
    <>
      <Drawer
        title={
          <Space size={8}>
            <span>{t('功能操作')}</span>
          </Space>
        }
        width={180}
        open={open}
        onClose={onClose}
        destroyOnClose
        styles={{ body: { paddingTop: 8, paddingBottom: 8 } }}
      >
        {operations.length > 0 ? (
          <List
            dataSource={operations}
            split={false}
            renderItem={(item) => {
              const migrated = MIGRATED_OPERATE_CODES.has(item.operateCode);
              const label =
                item.operateName || item.operateNameEn || item.operateCode;
              return (
                <List.Item style={{ padding: '6px 0', border: 'none' }}>
                  <button
                    type="button"
                    onClick={() => handleOperateClick(item.operateCode)}
                    style={{
                      width: '100%',
                      display: 'flex',
                      alignItems: 'center',
                      gap: 12,
                      height: 48,
                      padding: '0 14px',
                      border: `${migrated ? '1px solid' : '1px dashed'} ${token.colorBorder}`,
                      borderRadius: token.borderRadiusLG,
                      background: migrated
                        ? token.colorBgContainer
                        : token.colorFillAlter,
                      cursor: 'pointer',
                      textAlign: 'left',
                    }}
                  >
                    <span
                      style={{
                        width: 28,
                        height: 28,
                        borderRadius: token.borderRadiusSM,
                        display: 'inline-flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        background: migrated
                          ? token.colorPrimaryBg
                          : token.colorFillSecondary,
                        color: migrated
                          ? token.colorPrimary
                          : token.colorTextSecondary,
                        fontSize: 15,
                        flexShrink: 0,
                      }}
                    >
                      {OPERATE_ICON_MAP[item.operateCode] ?? (
                        <AppstoreOutlined />
                      )}
                    </span>
                    <Typography.Text
                      style={{
                        flex: 1,
                        fontSize: 14,
                        color: migrated
                          ? token.colorText
                          : token.colorTextSecondary,
                      }}
                    >
                      {label}
                    </Typography.Text>
                  </button>
                </List.Item>
              );
            }}
          />
        ) : (
          <Alert
            showIcon
            type="info"
            message={t('当前任务没有可用功能操作。')}
          />
        )}
      </Drawer>
      <TransferDrawer
        open={transferOpen}
        taskId={taskId}
        onClose={() => setTransferOpen(false)}
        onSuccess={handleTransferSuccess}
      />
      <ParallelDrawer
        open={parallelOpen}
        taskId={taskId}
        onClose={() => setParallelOpen(false)}
        onSuccess={handleParallelSuccess}
      />
      <SmsDrawer
        open={smsOpen}
        taskId={taskId}
        onClose={() => setSmsOpen(false)}
        onSuccess={handleSmsSuccess}
      />
      <LetterDrawer
        open={letterOpen}
        taskId={taskId}
        onClose={() => setLetterOpen(false)}
        onSuccess={handleLetterSuccess}
      />
      <AttachDrawer
        open={attachOpen}
        taskId={taskId}
        mode={attachMode}
        onClose={() => setAttachOpen(false)}
      />
      <StageTransferDrawer
        open={stageTransferOpen}
        taskId={taskId}
        onClose={() => setStageTransferOpen(false)}
        onSuccess={handleStageTransferSuccess}
      />
      <FlagDrawer
        open={flagOpen}
        taskId={taskId}
        onClose={() => setFlagOpen(false)}
        onSuccess={handleFlagSuccess}
      />
      <StrawDrawer
        open={strawOpen}
        taskId={taskId}
        onClose={() => setStrawOpen(false)}
        onSuccess={handleStrawSuccess}
      />
      <FieldExportDrawer
        open={fieldExportOpen}
        taskId={taskId}
        onClose={() => setFieldExportOpen(false)}
        onSuccess={handleFieldExportSuccess}
      />
    </>
  );
};

export default TaskOperationDrawer;
