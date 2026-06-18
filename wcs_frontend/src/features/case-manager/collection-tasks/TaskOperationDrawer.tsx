import type { CollectionTaskOperation } from '@/features/case-manager/collection-tasks/types';
import TransferDrawer from '@/features/operate-button/transfer';
import { MenuUnfoldOutlined } from '@ant-design/icons';
import { Alert, App, Button, Drawer, Space } from 'antd';
import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';

type TaskOperationDrawerProps = {
  open: boolean;
  taskId: string;
  operations: CollectionTaskOperation[];
  onClose: () => void;
  onTransferred?: () => Promise<void> | void;
};

const TaskOperationDrawer: React.FC<TaskOperationDrawerProps> = ({
  open,
  taskId,
  operations,
  onClose,
  onTransferred,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [transferOpen, setTransferOpen] = useState(false);

  const handleOperateClick = (operateCode: string) => {
    if (operateCode === 'TRANS') {
      setTransferOpen(true);
      return;
    }
    message.info(t('该功能按钮已识别，暂未迁移到新系统。'));
  };

  const handleTransferSuccess = async () => {
    setTransferOpen(false);
    onClose();
    await onTransferred?.();
  };

  return (
    <>
      <Drawer
        title={t('功能操作')}
        width={320}
        open={open}
        onClose={onClose}
        destroyOnClose
      >
        <Space direction="vertical" style={{ width: '100%' }}>
          {operations.length > 0 ? (
            operations.map((item) => (
              <Button
                block
                key={item.operateCode}
                icon={<MenuUnfoldOutlined />}
                onClick={() => handleOperateClick(item.operateCode)}
              >
                {item.operateName || item.operateNameEn || item.operateCode}
              </Button>
            ))
          ) : (
            <Alert showIcon type="info" message={t('当前任务没有可用功能操作。')} />
          )}
        </Space>
      </Drawer>
      <TransferDrawer
        open={transferOpen}
        taskId={taskId}
        onClose={() => setTransferOpen(false)}
        onSuccess={handleTransferSuccess}
      />
    </>
  );
};

export default TaskOperationDrawer;
