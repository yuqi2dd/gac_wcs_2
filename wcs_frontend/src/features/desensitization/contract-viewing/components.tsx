import type { ContractDesensitizationState } from './types';
import { EyeOutlined, LockOutlined } from '@ant-design/icons';
import { Alert, Button, Tag } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';

type SharedProps = {
  state: ContractDesensitizationState;
};

/** 详情页顶部统一提示当前合同的脱敏查看状态。 */
export const ContractDesensitizationStatusAlert: React.FC<SharedProps> = ({
  state,
}) => {
  const { t } = useTranslation();

  if (!state.contractNo) {
    return (
      <Alert
        showIcon
        type="warning"
        title={t('当前详情缺少合同号')}
        description={t('敏感字段保持脱敏展示，暂不可申请或开始查看。')}
      />
    );
  }

  if (state.mode === 'direct') {
    return (
      <Alert
        showIcon
        type="success"
        title={t('当前用户可直接查看敏感字段')}
        description={t('脱敏审批关闭或当前用户命中白名单，已直接展示敏感信息。')}
      />
    );
  }

  if (state.mode === 'viewing') {
    return (
      <Alert
        showIcon
        type="success"
        title={t('敏感字段查看中')}
        description={t('当前剩余查看时间：{{seconds}} 秒', {
          seconds: state.remainingSeconds ?? 0,
        })}
      />
    );
  }

  if (state.mode === 'pending') {
    return (
      <Alert
        showIcon
        type="warning"
        title={t('当前合同已有待审批申请')}
        description={t('待审批期间保持脱敏展示，审批通过后可开始查看。')}
      />
    );
  }

  if (state.approvalStatus?.status === 'REJECTED') {
    return (
      <Alert
        showIcon
        type="error"
        title={t('当前合同的脱敏申请已被拒绝')}
        description={t('如需再次查看，请重新提交脱敏申请。')}
      />
    );
  }

  if (state.approvalStatus?.status === 'APPROVED_EXPIRED') {
    return (
      <Alert
        showIcon
        type="info"
        title={t('审批已通过，但查看有效期已过期')}
        description={t('请重新开始查看，以开启新的查看时段。')}
      />
    );
  }

  if (state.mode === 'approved') {
    return (
      <Alert
        showIcon
        type="info"
        title={t('审批已通过')}
        description={t('点击“开始查看”后，页面会在有效期内展示敏感字段。')}
      />
    );
  }

  return (
    <Alert
      showIcon
      type="info"
      title={t('敏感字段默认脱敏展示')}
      description={t('如需查看相关敏感信息，请先提交脱敏申请。')}
    />
  );
};

/** 顶部主操作按钮根据统一状态在“申请查看 / 开始查看 / 待审批”之间切换。 */
export const ContractDesensitizationActionButton: React.FC<SharedProps> = ({
  state,
}) => {
  const { t } = useTranslation();

  if (state.mode === 'direct' || state.mode === 'viewing') {
    return null;
  }

  if (state.mode === 'pending') {
    return (
      <Button icon={<LockOutlined />} disabled>
        {t('待审批')}
      </Button>
    );
  }

  return (
    <Button
      type="primary"
      icon={<EyeOutlined />}
      disabled={!state.contractNo || state.loading}
      loading={state.actionLoading}
      onClick={() => void state.runPrimaryAction()}
    >
      {state.mode === 'approved' ? t('开始查看') : t('申请查看')}
    </Button>
  );
};

/** 只有处于查看中时才展示倒计时，避免各页面重复维护剩余秒数展示。 */
export const ContractDesensitizationCountdownTag: React.FC<SharedProps> = ({
  state,
}) => {
  const { t } = useTranslation();
  if (state.mode !== 'viewing') {
    return null;
  }
  return (
    <Tag color="processing">
      {t('剩余 {{seconds}} 秒', { seconds: state.remainingSeconds ?? 0 })}
    </Tag>
  );
};
