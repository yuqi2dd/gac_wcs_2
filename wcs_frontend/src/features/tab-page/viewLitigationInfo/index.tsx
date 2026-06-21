import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getViewLitigationInfoTab } from '@/features/tab-page/viewLitigationInfo/api';
import type {
  ViewLitigationInfoCourtRow,
  ViewLitigationInfoEstimateRow,
  ViewLitigationInfoFeeRow,
  ViewLitigationInfoTabDto,
} from '@/features/tab-page/viewLitigationInfo/types';
import { formatNumber } from '@/utils/format';
import { Empty, Skeleton, Table } from 'antd';
import { createStyles } from 'antd-style';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type Field = {
  label: string;
  value?: string | null;
};

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  section: css`
    border: 1px solid ${token.colorBorderSecondary};
    border-radius: 6px;
    overflow: hidden;
    background: ${token.colorBgContainer};
  `,
  title: css`
    padding: 10px 12px;
    font-weight: 600;
    background: ${token.colorFillAlter};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  grid: css`
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));

    @media (max-width: 1200px) {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    @media (max-width: 720px) {
      grid-template-columns: 1fr;
    }
  `,
  cell: css`
    min-width: 0;
    display: grid;
    grid-template-columns: 160px minmax(0, 1fr);
    border-right: 1px solid ${token.colorBorderSecondary};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  label: css`
    padding: 8px 10px;
    background: ${token.colorFillQuaternary};
    color: ${token.colorTextSecondary};
  `,
  value: css`
    min-width: 0;
    padding: 8px 10px;
    word-break: break-word;
  `,
}));

const Section: React.FC<{
  title: string;
  fields?: Field[];
  children?: React.ReactNode;
}> = ({ title, fields, children }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  return (
    <section className={styles.section}>
      <div className={styles.title}>{t(title)}</div>
      {fields?.length ? (
        <div className={styles.grid}>
          {fields.map((field, index) => (
            <div className={styles.cell} key={`${field.label}-${index}`}>
              <div className={styles.label}>{t(field.label)}</div>
              <div className={styles.value}>{field.value || '-'}</div>
            </div>
          ))}
        </div>
      ) : null}
      {children}
    </section>
  );
};

const ViewLitigationInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const [data, setData] = useState<ViewLitigationInfoTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    getViewLitigationInfoTab(detail.caseId)
      .then(setData)
      .finally(() => setLoading(false));
  }, [detail.caseId]);

  const formatDisplay = (value?: string | null, mode?: 'yesNo' | 'date' | 'dateTime' | 'propertyProtectType' | 'amount') => {
    if (!value) {
      return value;
    }
    if (mode === 'yesNo') {
      if (value === 'Y') return t('是');
      if (value === 'N') return t('否');
      return value;
    }
    if (mode === 'propertyProtectType') {
      if (value === '1') return t('诉前保全');
      if (value === '2') return t('诉中保全');
      return value;
    }
    if (mode === 'date') {
      const date = dayjs(value);
      return date.isValid() ? date.format('YYYY-MM-DD') : value;
    }
    if (mode === 'dateTime') {
      const date = dayjs(value);
      return date.isValid() ? date.format('YYYY-MM-DD HH:mm:ss') : value;
    }
    if (mode === 'amount') {
      const amount = Number(value);
      return Number.isFinite(amount) ? formatNumber(amount) : value;
    }
    return value;
  };

  const basicInfoFields = useMemo<Field[]>(
    () => [
      { label: '客户名称', value: data?.basicInfo?.customerName },
      { label: '合同号', value: data?.basicInfo?.contractNo },
      { label: '诉讼编号', value: data?.basicInfo?.lawsuitSn },
      { label: '客户证件号', value: data?.basicInfo?.customerIdNo },
      { label: '共同借款人', value: data?.basicInfo?.coborrowerName },
      { label: '诉讼阶段', value: data?.basicInfo?.lawStep },
      { label: '内部合同号', value: data?.basicInfo?.internalContractNbr },
      { label: '共同借款人证件号', value: data?.basicInfo?.coborrowerIdNo },
      { label: '担保人', value: data?.basicInfo?.guaranteeName },
      { label: '担保人证件号', value: data?.basicInfo?.guaranteeIdNo },
      { label: '省份', value: data?.basicInfo?.provinceName },
      { label: '区域', value: data?.basicInfo?.regionName },
      { label: '车牌号', value: data?.basicInfo?.vehicleRegNbr },
      { label: '委外日期', value: formatDisplay(data?.basicInfo?.agentStartDate, 'date') },
      { label: '委外事项', value: data?.basicInfo?.outsourcingEvent },
      { label: '客户房产信息', value: data?.basicInfo?.propertyTypeDescription },
      { label: '有合同原件', value: formatDisplay(data?.basicInfo?.hasContractOrig, 'yesNo') },
      { label: '有合同复印件', value: formatDisplay(data?.basicInfo?.hasContractCopy, 'yesNo') },
      { label: '有转账凭证', value: formatDisplay(data?.basicInfo?.hasTransferVoucher, 'yesNo') },
      { label: '有车辆证书原件', value: formatDisplay(data?.basicInfo?.hasVehicleCertOrig, 'yesNo') },
      { label: '有车辆证书复印件', value: formatDisplay(data?.basicInfo?.hasVehicleCertCopy, 'yesNo') },
    ],
    [data, t],
  );

  const claimInfoFields = useMemo<Field[]>(
    () => [
      { label: '主张时间', value: formatDisplay(data?.claimInfo?.advocateTime, 'date') },
      { label: '主张结果时间', value: formatDisplay(data?.claimInfo?.advocateResultTime, 'date') },
      { label: '催收资料时间', value: formatDisplay(data?.claimInfo?.collDocTime, 'date') },
      { label: '费用到我方账户时间', value: formatDisplay(data?.claimInfo?.fee2MyAccountTime, 'date') },
      { label: '费用到系统时间', value: formatDisplay(data?.claimInfo?.fee2SystemTime, 'date') },
      { label: '主张结果', value: data?.claimInfo?.advocateResult },
    ],
    [data, t],
  );

  const firstTrialFields = useMemo<Field[]>(
    () => [
      { label: '是否约定仲裁', value: formatDisplay(data?.firstTrialInfo?.appointArbitration, 'yesNo') },
      { label: '一审案号', value: data?.firstTrialInfo?.caseNbrFst },
      { label: '材料提交法院时间', value: formatDisplay(data?.firstTrialInfo?.docs2CourtTime, 'date') },
      { label: '仲裁金额', value: data?.firstTrialInfo?.arbitrationMoney },
      { label: '仲裁本金', value: formatDisplay(data?.firstTrialInfo?.arbitrationPrincipal, 'amount') },
      { label: '仲裁利息', value: formatDisplay(data?.firstTrialInfo?.arbitrationInterest, 'amount') },
      { label: '仲裁罚息', value: formatDisplay(data?.firstTrialInfo?.arbitrationPenalty, 'amount') },
      { label: '仲裁费', value: formatDisplay(data?.firstTrialInfo?.arbitrationFee, 'amount') },
      { label: '立案资料时间', value: formatDisplay(data?.firstTrialInfo?.caseDataTime, 'date') },
      { label: '案件受理时间', value: formatDisplay(data?.firstTrialInfo?.caseAcceptedTime, 'date') },
      { label: '第一次开庭时间', value: formatDisplay(data?.firstTrialInfo?.courtOpentimeFst, 'dateTime') },
      { label: '第一次开庭地点', value: data?.firstTrialInfo?.courtOpenAddressFst },
      { label: '第二次开庭时间', value: formatDisplay(data?.firstTrialInfo?.courtOpentimeFst2, 'dateTime') },
      { label: '第二次开庭地点', value: data?.firstTrialInfo?.courtOpenAddressFst2 },
      { label: '判决时间', value: formatDisplay(data?.firstTrialInfo?.judgmentTime, 'date') },
      { label: '调解时间', value: formatDisplay(data?.firstTrialInfo?.adjustTime, 'date') },
      { label: '其他仲裁时间', value: formatDisplay(data?.firstTrialInfo?.otherArbitrationTime, 'date') },
      { label: '判决结果', value: data?.firstTrialInfo?.judgmentResult },
      { label: '调解结果', value: data?.firstTrialInfo?.adjustResult },
      { label: '其他仲裁结果', value: data?.firstTrialInfo?.otherArbitrationResult },
      { label: '调解尾款时间', value: formatDisplay(data?.firstTrialInfo?.adjustFinalPaymentTime, 'date') },
      { label: '调解首款时间', value: formatDisplay(data?.firstTrialInfo?.adjustFirstPaymentTime, 'date') },
      { label: '文书生效时间', value: formatDisplay(data?.firstTrialInfo?.fileEffectTime, 'date') },
      { label: '文书签收时间', value: formatDisplay(data?.firstTrialInfo?.fileSignedTime, 'date') },
      { label: '仲裁/一审结果', value: data?.firstTrialInfo?.arbitrationResultFst },
    ],
    [data, t],
  );

  const secondTrialFields = useMemo<Field[]>(
    () => [
      { label: '二审案号', value: data?.secondTrialInfo?.caseNbrSec },
      { label: '上诉人', value: data?.secondTrialInfo?.appellor },
      { label: '提交上诉时间', value: formatDisplay(data?.secondTrialInfo?.appellatePetitionSubmitedTime, 'date') },
      { label: '收到上诉时间', value: formatDisplay(data?.secondTrialInfo?.appellatePetitionReceivedTime, 'date') },
      { label: '二审第一次开庭时间', value: formatDisplay(data?.secondTrialInfo?.courtOpentimeSec, 'dateTime') },
      { label: '二审第一次开庭地点', value: data?.secondTrialInfo?.courtOpenAddressSec },
      { label: '二审第二次开庭时间', value: formatDisplay(data?.secondTrialInfo?.courtOpentimeSec2, 'dateTime') },
      { label: '二审第二次开庭地点', value: data?.secondTrialInfo?.courtOpenAddressSec2 },
      { label: '二审文书生效时间', value: formatDisplay(data?.secondTrialInfo?.fileEffectTimeSec, 'date') },
      { label: '二审文书签收时间', value: formatDisplay(data?.secondTrialInfo?.fileSignedTimeSec, 'date') },
      { label: '二审结果', value: data?.secondTrialInfo?.arbitrationResultSec },
    ],
    [data, t],
  );

  const retrialFields = useMemo<Field[]>(
    () => [
      { label: '再审案号', value: data?.retrialInfo?.caseNbrRetrial },
      { label: '再审申请人', value: data?.retrialInfo?.retrialAppellor },
      { label: '提交/收到再审申请书时间', value: formatDisplay(data?.retrialInfo?.retrialAppellatePetitionSubmitedTime, 'date') },
      { label: '判后退费', value: data?.retrialInfo?.feeReturnedAfterJudgment },
      { label: '退费资料提交法院时间', value: formatDisplay(data?.retrialInfo?.feeReturnedDoc2CourtTime, 'date') },
      { label: '退费到账时间', value: formatDisplay(data?.retrialInfo?.fee2AccountTime, 'date') },
      { label: '再审第一次开庭时间', value: formatDisplay(data?.retrialInfo?.courtOpentimeRetrial, 'dateTime') },
      { label: '再审第一次开庭地点', value: data?.retrialInfo?.courtOpenAddressRetrial },
      { label: '再审第二次开庭时间', value: formatDisplay(data?.retrialInfo?.courtOpentimeRetrial2, 'dateTime') },
      { label: '再审第二次开庭地点', value: data?.retrialInfo?.courtOpenAddressRetrial2 },
      { label: '再审文书生效时间', value: formatDisplay(data?.retrialInfo?.fileEffectTimeRetrial, 'date') },
      { label: '再审文书签收时间', value: formatDisplay(data?.retrialInfo?.fileSignedTimeRetrial, 'date') },
      { label: '再审结果', value: data?.retrialInfo?.arbitrationResultRetrial },
    ],
    [data, t],
  );

  const awardFields = useMemo<Field[]>(
    () => [
      { label: '我方票据费', value: formatDisplay(data?.awardInfo?.abamMyNoteFee, 'amount') },
      { label: '我方评估费', value: formatDisplay(data?.awardInfo?.abamMyEvaluateFee, 'amount') },
      { label: '我方判决费', value: formatDisplay(data?.awardInfo?.abamMyJudgementFee, 'amount') },
      { label: '我方保全费', value: formatDisplay(data?.awardInfo?.abamMyAPF, 'amount') },
      { label: '我方保管费', value: formatDisplay(data?.awardInfo?.abamMyHoldFee, 'amount') },
      { label: '我方其他费用', value: formatDisplay(data?.awardInfo?.abamMyOtherFee, 'amount') },
      { label: '我方执行费', value: formatDisplay(data?.awardInfo?.abamMyExecuteFee, 'amount') },
      { label: '我方胜诉费', value: formatDisplay(data?.awardInfo?.abamMyWinFee, 'amount') },
    ],
    [data, t],
  );

  const propertyPreservationFields = useMemo<Field[]>(
    () => [
      { label: '申请财产保全时间', value: formatDisplay(data?.propertyPreservationInfo?.applyPropertyProtectTime, 'date') },
      { label: '财产保全类型', value: formatDisplay(data?.propertyPreservationInfo?.propertyProtectType, 'propertyProtectType') },
      { label: '采取财产保全时间', value: formatDisplay(data?.propertyPreservationInfo?.takePropertyProtectTime, 'date') },
      { label: '申请财产保全状态', value: data?.propertyPreservationInfo?.applyPropertyProtectStatus },
      { label: '保全车辆是否控制', value: formatDisplay(data?.propertyPreservationInfo?.propertyProtectCarUnderControl, 'yesNo') },
      { label: '财产保全开始时间', value: formatDisplay(data?.propertyPreservationInfo?.propertyProtectStartTime, 'date') },
      { label: '财产保全结束时间', value: formatDisplay(data?.propertyPreservationInfo?.propertyProtectEndTime, 'date') },
    ],
    [data, t],
  );

  const executionFields = useMemo<Field[]>(
    () => [
      { label: '执行案号', value: data?.executionInfo?.executeCaseNbr },
      { label: '执行款到账时间', value: formatDisplay(data?.executionInfo?.executeMoney2AccountTime, 'date') },
      { label: '申请强制执行时间', value: formatDisplay(data?.executionInfo?.executeArbitrationForceTime, 'date') },
      { label: '执行判决时间', value: formatDisplay(data?.executionInfo?.executeJudgementTime, 'date') },
      { label: '执行调解付款时间', value: formatDisplay(data?.executionInfo?.executeAdjustPaymentTime, 'date') },
      { label: '执行付款到借款人账户时间', value: formatDisplay(data?.executionInfo?.executePayment2BorrowerAccountTime, 'date') },
      { label: '执行调解内容', value: data?.executionInfo?.executeAdjustContent },
      { label: '执行结果', value: data?.executionInfo?.executeResult },
    ],
    [data, t],
  );

  const paymentFields = useMemo<Field[]>(
    () => [
      { label: '还款时间', value: formatDisplay(data?.paymentInfo?.paymentTime, 'date') },
      { label: '还款金额', value: formatDisplay(data?.paymentInfo?.paymentAmount, 'amount') },
      { label: '回款天数', value: data?.paymentInfo?.paymentReturnDays },
    ],
    [data, t],
  );

  const operatorFields = useMemo<Field[]>(
    () => [
      { label: '经办律师姓名', value: data?.operatorInfo?.operatorLawyerName },
      { label: '经办律师电话', value: data?.operatorInfo?.operatorLawyerTel },
      { label: '律师助理姓名', value: data?.operatorInfo?.operatorLawyerAssistantName },
      { label: '律师助理电话', value: data?.operatorInfo?.operatorLawyerAssistantTel },
      { label: '经办专员姓名', value: data?.operatorInfo?.operatorSpecialistName },
      { label: '经办专员电话', value: data?.operatorInfo?.operatorSpecialistTel },
      { label: '备注', value: data?.operatorInfo?.operatorNote },
    ],
    [data],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载查看诉讼信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 10 }} />;
  }

  return (
    <div className={styles.root}>
      <Section title="客户基础信息" fields={basicInfoFields} />
      <Section title="债权主张" fields={claimInfoFields} />
      <Section title="仲裁/一审信息" fields={firstTrialFields} />
      <Section title="二审信息" fields={secondTrialFields} />
      <Section title="再审信息" fields={retrialFields} />
      <Section title="裁决结果" fields={awardFields} />
      <Section title="财产保全相关信息" fields={propertyPreservationFields} />
      <Section title="执行相关信息" fields={executionFields} />
      <Section title="还款情况" fields={paymentFields} />
      <Section title="经办人员信息" fields={operatorFields} />

      <Section title="费用列表">
        <Table<ViewLitigationInfoFeeRow>
          size="small"
          pagination={false}
          rowKey={(record, index) => `${record.feeType}-${record.feeDate}-${index}`}
          dataSource={data?.fees ?? []}
          locale={{ emptyText: t('暂无费用信息') }}
          columns={[
            { title: t('费用类型'), dataIndex: 'feeType' },
            { title: t('金额'), dataIndex: 'feeAmount', align: 'right' as const, render: (value) => formatDisplay(value, 'amount') || '-' },
            { title: t('费用日期'), dataIndex: 'feeDate', render: (value) => formatDisplay(value, 'date') || '-' },
            { title: t('付款人'), dataIndex: 'paymentUser' },
            { title: t('发票报销状态'), dataIndex: 'invoiceReimbursementStatus' },
            { title: t('录入人'), dataIndex: 'enterUserId' },
          ]}
        />
      </Section>

      <Section title="拍卖评估机构信息">
        <Table<ViewLitigationInfoEstimateRow>
          size="small"
          pagination={false}
          rowKey={(record, index) => `${record.orgName}-${record.enterTime}-${index}`}
          dataSource={data?.estimates ?? []}
          locale={{ emptyText: t('暂无评估机构信息') }}
          columns={[
            { title: t('机构名称'), dataIndex: 'orgName' },
            { title: t('机构属性'), dataIndex: 'agencyProperty' },
            { title: t('地址'), dataIndex: 'orgAddress' },
            { title: t('联系人'), dataIndex: 'linkman' },
            { title: t('联系电话'), dataIndex: 'phone' },
            { title: t('评估日期'), dataIndex: 'estimateTime', render: (value) => formatDisplay(value, 'dateTime') || '-' },
            { title: t('评估金额'), dataIndex: 'estimateAmount', align: 'right' as const, render: (value) => formatDisplay(value, 'amount') || '-' },
            { title: t('录入人'), dataIndex: 'enterUserId' },
            { title: t('录入时间'), dataIndex: 'enterTime', render: (value) => formatDisplay(value, 'dateTime') || '-' },
          ]}
        />
      </Section>

      <Section title="法院相关信息">
        <Table<ViewLitigationInfoCourtRow>
          size="small"
          pagination={false}
          rowKey={(record, index) => `${record.courtName}-${record.enterTime}-${index}`}
          dataSource={data?.courts ?? []}
          locale={{ emptyText: t('暂无法院信息') }}
          columns={[
            { title: t('法院名称'), dataIndex: 'courtName' },
            { title: t('法院类型'), dataIndex: 'courtType' },
            { title: t('法官'), dataIndex: 'justice' },
            { title: t('联系电话'), dataIndex: 'phone' },
            { title: t('地址'), dataIndex: 'courtAddress' },
            { title: t('城市'), dataIndex: 'city' },
            { title: t('区域'), dataIndex: 'district' },
            { title: t('录入人'), dataIndex: 'enterUserId' },
            { title: t('录入时间'), dataIndex: 'enterTime', render: (value) => formatDisplay(value, 'dateTime') || '-' },
          ]}
        />
      </Section>
    </div>
  );
};

export default ViewLitigationInfoTab;
