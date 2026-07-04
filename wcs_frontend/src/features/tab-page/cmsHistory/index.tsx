import { type ProColumns, ProTable } from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCmsHistoryTab } from '@/features/tab-page/cmsHistory/api';
import type {
  CmsHistorySection,
  CmsHistoryTabDto,
} from '@/features/tab-page/cmsHistory/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { Alert, Card, Empty, Skeleton } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const formatAmount = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : value;
};

const renderText: ProColumns<any>['render'] = (dom) => {
  if (dom === undefined || dom === null || dom === '') {
    return '-';
  }
  return String(dom);
};

const renderAmount: ProColumns<any>['render'] = (dom) => {
  if (dom === undefined || dom === null || dom === '') {
    return '-';
  }
  return formatAmount(String(dom));
};

type SectionConfig = {
  key: keyof CmsHistoryTabDto;
  title: string;
  columns: ProColumns<any>[];
  rowKey: (record: any, index?: number) => React.Key;
  scrollX: number;
};

const SectionTable: React.FC<{
  title: string;
  section?: CmsHistorySection<any>;
  columns: ProColumns<any>[];
  rowKey: (record: any, index?: number) => React.Key;
  scrollX: number;
}> = ({ title, section, columns, rowKey, scrollX }) => {
  const { t } = useTranslation();
  if (section && section.visible === false) {
    return null;
  }

  return (
    <Card title={title} size="small">
      {section?.missingDependency ? (
        <Alert
          style={{ marginBottom: 12 }}
          type="warning"
          showIcon
          message={t('当前任务缺少页签所需参数，暂时无法加载该区块。')}
          description={`${t('缺少参数')}: ${section.missingDependency}`}
        />
      ) : null}
      <ProTable<any>
        size="small"
        search={false}
        options={false}
        rowKey={rowKey}
        pagination={false}
        dataSource={section?.rows ?? []}
        locale={{ emptyText: t('暂无数据') }}
        scroll={{ x: scrollX }}
        columns={columns}
      />
    </Card>
  );
};

const CmsHistoryTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [data, setData] = useState<CmsHistoryTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    getCmsHistoryTab(detail.caseId, detail.contractId, detail.contractNo)
      .then(setData)
      .finally(() => setLoading(false));
  }, [detail.caseId, detail.contractId, detail.contractNo]);

  const sections = useMemo<SectionConfig[]>(
    () => [
      {
        key: 'collectionFollowInfo',
        title: t('催收历史明细表'),
        scrollX: 2260,
        rowKey: (record, index) => `${record.executionDate ?? 'row'}-${index}`,
        columns: [
          { title: t('处理日期'), dataIndex: 'executionDate', width: 160, render: renderText },
          { title: t('催收结果'), dataIndex: 'collectionResult', width: 140, render: renderText },
          { title: t('承诺日期'), dataIndex: 'commitDate', width: 140, render: renderText },
          { title: t('复催日期'), dataIndex: 'reviewDate', width: 140, render: renderText },
          { title: t('处理人'), dataIndex: 'handler', width: 120, render: renderText },
          { title: t('承诺金额'), dataIndex: 'commitAmount', width: 120, render: renderAmount },
          { title: t('实地状态'), dataIndex: 'fieldVisitStatus', width: 120, render: renderText },
          { title: t('实地日期'), dataIndex: 'fieldVisitDate', width: 140, render: renderText },
          { title: t('特殊案件标识'), dataIndex: 'specialCaseFlag', width: 140, render: renderText },
          { title: t('代购标识'), dataIndex: 'strawBuyerFlag', width: 120, render: renderText },
          { title: t('代购人姓名'), dataIndex: 'strawBuyerName', width: 140, render: renderText },
          { title: t('代购人证件号'), dataIndex: 'strawBuyerIdNumber', width: 160, render: renderText },
          { title: t('催收备注'), dataIndex: 'collectionComment', width: 220, render: renderText },
          { title: t('特殊备注'), dataIndex: 'specialMemo', width: 220, render: renderText },
        ],
      },
      {
        key: 'transDetailInfo',
        title: t('罚息减免明细表'),
        scrollX: 760,
        rowKey: (record, index) => `${record.executionDate ?? 'row'}-${index}`,
        columns: [
          { title: t('减免金额'), dataIndex: 'creditAmount', width: 140, render: renderAmount },
          { title: t('减免期数'), dataIndex: 'rentalId', width: 120, render: renderText },
          { title: t('减免日期'), dataIndex: 'executionDate', width: 140, render: renderText },
          { title: t('减免描述'), dataIndex: 'transactionDescription', width: 260, render: renderText },
        ],
      },
      {
        key: 'repossInfo',
        title: t('收车信息表'),
        scrollX: 1160,
        rowKey: (record, index) => `${record.assetId ?? 'row'}-${index}`,
        columns: [
          { title: t('车辆ID'), dataIndex: 'assetId', width: 120, render: renderText },
          { title: t('收车方ID'), dataIndex: 'repossessionPartnerId', width: 140, render: renderText },
          { title: t('收车日期'), dataIndex: 'repossessionDate', width: 140, render: renderText },
          { title: t('收车地点'), dataIndex: 'repossessionPlace', width: 180, render: renderText },
          { title: t('评估价格'), dataIndex: 'estimateValueAmount', width: 120, render: renderAmount },
          { title: t('返还价格'), dataIndex: 'estimateRefundAmount', width: 120, render: renderAmount },
          { title: t('处置费用'), dataIndex: 'storageFeeAmount', width: 120, render: renderAmount },
        ],
      },
      {
        key: 'repossAgentInfo',
        title: t('放车信息表'),
        scrollX: 760,
        rowKey: (record, index) => `${record.customerName ?? 'row'}-${index}`,
        columns: [
          { title: t('姓名'), dataIndex: 'customerName', width: 140, render: renderText },
          { title: t('角色'), dataIndex: 'customerRole', width: 140, render: renderText },
          { title: t('收车日期'), dataIndex: 'assignDate', width: 140, render: renderText },
          { title: t('代理费用'), dataIndex: 'agentFee', width: 120, render: renderAmount },
        ],
      },
      {
        key: 'fieldHisInfo',
        title: t('实地历史信息表'),
        scrollX: 920,
        rowKey: (record, index) => `${record.customerName ?? 'row'}-${index}`,
        columns: [
          { title: t('姓名'), dataIndex: 'customerName', width: 140, render: renderText },
          { title: t('角色'), dataIndex: 'customerRole', width: 140, render: renderText },
          { title: t('指派日期'), dataIndex: 'appointmentDate', width: 140, render: renderText },
          { title: t('优先级'), dataIndex: 'priority', width: 120, render: renderText },
          { title: t('备注'), dataIndex: 'memo', width: 240, render: renderText },
        ],
      },
      {
        key: 'litHearHistory',
        title: t('案件诉讼开庭信息表'),
        scrollX: 860,
        rowKey: (record, index) => `${record.litigationId ?? 'row'}-${index}`,
        columns: [
          { title: t('诉讼ID'), dataIndex: 'litigationId', width: 120, render: renderText },
          { title: t('开庭日期'), dataIndex: 'hearingDate', width: 160, render: renderText },
          { title: t('下一次开庭日期'), dataIndex: 'nextHearingDate', width: 180, render: renderText },
          { title: t('开庭内容'), dataIndex: 'hearingDescription', width: 260, render: renderText },
        ],
      },
      {
        key: 'litHearDetailHistory',
        title: t('案件诉讼明细信息表'),
        scrollX: 1120,
        rowKey: (record, index) => `${record.litigationId ?? 'row'}-${index}`,
        columns: [
          { title: t('诉讼ID'), dataIndex: 'litigationId', width: 120, render: renderText },
          { title: t('法院ID'), dataIndex: 'bpCourtId', width: 120, render: renderText },
          { title: t('案件编号'), dataIndex: 'caseNumber', width: 160, render: renderText },
          { title: t('案件文书日期'), dataIndex: 'caseFileDate', width: 160, render: renderText },
          { title: t('诉讼金额'), dataIndex: 'petitionAmount', width: 120, render: renderAmount },
          { title: t('案件状态'), dataIndex: 'caseStatus', width: 140, render: renderText },
          { title: t('传案日期'), dataIndex: 'claimSentDate', width: 160, render: renderText },
        ],
      },
      {
        key: 'agentReceivable',
        title: t('外包收款历史记录表'),
        scrollX: 4060,
        rowKey: (record, index) => `${record.contractNumber ?? 'row'}-${index}`,
        columns: [
          { title: t('外包日期'), dataIndex: 'outsourcingDate', width: 140, render: renderText },
          { title: t('合同号'), dataIndex: 'contractNumber', width: 140, render: renderText },
          { title: t('客户名称'), dataIndex: 'customerName', width: 140, render: renderText },
          { title: t('外包类型'), dataIndex: 'outsourcingType', width: 140, render: renderText },
          { title: t('外包金额'), dataIndex: 'outsourcingAmount', width: 120, render: renderAmount },
          { title: t('外包公司'), dataIndex: 'ocaName', width: 160, render: renderText },
          { title: t('职业'), dataIndex: 'occupation', width: 120, render: renderText },
          { title: t('逾期天数'), dataIndex: 'overdueDays', width: 100, render: renderText },
          { title: t('第几手'), dataIndex: 'whichHand', width: 100, render: renderText },
          { title: t('车牌号'), dataIndex: 'vehicleIdentificationNumber', width: 160, render: renderText },
          { title: t('车辆颜色/申请号'), dataIndex: 'carColorOrContractNumber', width: 180, render: renderText },
          { title: t('结清时间'), dataIndex: 'terDate', width: 140, render: renderText },
          { title: t('是否发送'), dataIndex: 'isSend', width: 100, render: renderText },
          { title: t('7天报告日期'), dataIndex: 'sevenDayReportDate', width: 140, render: renderText },
          { title: t('7天报告'), dataIndex: 'sevenDayReportComment', width: 220, render: renderText },
          { title: t('30天报告日期'), dataIndex: 'thirtyDayReportDate', width: 140, render: renderText },
          { title: t('30天报告'), dataIndex: 'thirtyDayReportComment', width: 220, render: renderText },
          { title: t('45天报告日期'), dataIndex: 'fourtyfiveDayReportDate', width: 140, render: renderText },
          { title: t('45天报告'), dataIndex: 'fourtyfiveDayReportComment', width: 220, render: renderText },
          { title: t('45天后报告'), dataIndex: 'fourtyfiveDayAfterComment', width: 220, render: renderText },
          { title: t('到期日期'), dataIndex: 'dueDate', width: 140, render: renderText },
          { title: t('收回金额'), dataIndex: 'amountCollected', width: 120, render: renderAmount },
          { title: t('回款日期'), dataIndex: 'paymentCollectedDate', width: 140, render: renderText },
          { title: t('回款耗时'), dataIndex: 'howTimeCollectMoney', width: 120, render: renderText },
          { title: t('佣金率'), dataIndex: 'commissionRate', width: 100, render: renderText },
          { title: t('应付佣金'), dataIndex: 'commissionPaid', width: 120, render: renderAmount },
          { title: t('最终结果'), dataIndex: 'finalOutcome', width: 140, render: renderText },
          { title: t('跟进状态'), dataIndex: 'followStatus', width: 140, render: renderText },
          { title: t('跟进人'), dataIndex: 'followName', width: 120, render: renderText },
        ],
      },
      {
        key: 'agentResposs',
        title: t('外包收车历史记录表'),
        scrollX: 4460,
        rowKey: (record, index) => `${record.contractNumber ?? 'row'}-${index}`,
        columns: [
          { title: t('外包日期'), dataIndex: 'outsourcingDate', width: 140, render: renderText },
          { title: t('合同号'), dataIndex: 'contractNumber', width: 140, render: renderText },
          { title: t('客户名称'), dataIndex: 'customerName', width: 140, render: renderText },
          { title: t('外包类型'), dataIndex: 'outsourcingType', width: 140, render: renderText },
          { title: t('外包金额'), dataIndex: 'outsourcingAmount', width: 120, render: renderAmount },
          { title: t('外包公司'), dataIndex: 'ocaName', width: 160, render: renderText },
          { title: t('职业'), dataIndex: 'occupation', width: 120, render: renderText },
          { title: t('逾期天数'), dataIndex: 'overdueDays', width: 100, render: renderText },
          { title: t('第几手'), dataIndex: 'whichHand', width: 100, render: renderText },
          { title: t('车牌号'), dataIndex: 'vehicleIdentificationNumber', width: 160, render: renderText },
          { title: t('车辆颜色/申请号'), dataIndex: 'carColorOrContractNumber', width: 180, render: renderText },
          { title: t('结清时间'), dataIndex: 'terDate', width: 140, render: renderText },
          { title: t('收车时间'), dataIndex: 'repossessionDate', width: 140, render: renderText },
          { title: t('7天报告日期'), dataIndex: 'sevenDayReportDate', width: 140, render: renderText },
          { title: t('7天报告'), dataIndex: 'sevenDayReportComment', width: 220, render: renderText },
          { title: t('30天报告日期'), dataIndex: 'thirtyDayReportDate', width: 140, render: renderText },
          { title: t('30天报告'), dataIndex: 'thirtyDayReportComment', width: 220, render: renderText },
          { title: t('45天报告日期'), dataIndex: 'fourtyfiveDayReportDate', width: 140, render: renderText },
          { title: t('45天报告'), dataIndex: 'fourtyfiveDayReportComment', width: 220, render: renderText },
          { title: t('45天后报告'), dataIndex: 'fourtyfiveDayAfterComment', width: 220, render: renderText },
          { title: t('收回金额'), dataIndex: 'amountCollected', width: 120, render: renderAmount },
          { title: t('回款日期'), dataIndex: 'paymentCollectedDate', width: 140, render: renderText },
          { title: t('回款耗时'), dataIndex: 'howTimeCollectMoney', width: 120, render: renderText },
          { title: t('佣金率'), dataIndex: 'commissionRate', width: 100, render: renderText },
          { title: t('应付佣金'), dataIndex: 'commissionPaid', width: 120, render: renderAmount },
          { title: t('跟进状态'), dataIndex: 'followStatus', width: 140, render: renderText },
          { title: t('跟进人'), dataIndex: 'followName', width: 120, render: renderText },
          { title: t('支付佣金日期'), dataIndex: 'payDate', width: 140, render: renderText },
          { title: t('收回车辆时间'), dataIndex: 'repossessionTime', width: 140, render: renderText },
          { title: t('存放地点'), dataIndex: 'storageAddress', width: 180, render: renderText },
          { title: t('交接人及电话'), dataIndex: 'handOverContact', width: 180, render: renderText },
          { title: t('联系人'), dataIndex: 'contactName', width: 140, render: renderText },
          { title: t('钥匙'), dataIndex: 'keyValue', width: 120, render: renderText },
          { title: t('备注'), dataIndex: 'remark', width: 220, render: renderText },
        ],
      },
      {
        key: 'disposalVehicleType',
        title: t('处置车辆分类表'),
        scrollX: 1720,
        rowKey: (record, index) => `${record.orderSeq ?? 'row'}-${index}`,
        columns: [
          { title: t('序号'), dataIndex: 'orderSeq', width: 80, render: renderText },
          { title: t('客户姓名'), dataIndex: 'customerName', width: 140, render: renderText },
          { title: t('合同编号'), dataIndex: 'contractId', width: 140, render: renderText },
          { title: t('车牌号码'), dataIndex: 'vehicleNo', width: 140, render: renderText },
          { title: t('车型'), dataIndex: 'carType', width: 140, render: renderText },
          { title: t('上牌/注册时间'), dataIndex: 'assetRegistDate', width: 160, render: renderText },
          { title: t('收回时间'), dataIndex: 'repossessedDate', width: 140, render: renderText },
          { title: t('当前状态'), dataIndex: 'currentStatus', width: 140, render: renderText },
          { title: t('执行情况'), dataIndex: 'executeInfo', width: 220, render: renderText },
          { title: t('销售进展'), dataIndex: 'salesProgress', width: 220, render: renderText },
          { title: t('预计完成'), dataIndex: 'expectedCompleted', width: 140, render: renderText },
          { title: t('跟进说明'), dataIndex: 'followInfo', width: 240, render: renderText },
        ],
      },
      {
        key: 'disposalVehicleDetail',
        title: t('处置车辆详细信息表'),
        scrollX: 5020,
        rowKey: (record, index) => `${record.orderSeq ?? 'row'}-${index}`,
        columns: [
          { title: t('序号'), dataIndex: 'orderSeq', width: 80, render: renderText },
          { title: t('客户姓名'), dataIndex: 'customerName', width: 140, render: renderText },
          { title: t('合同编号'), dataIndex: 'contractId', width: 140, render: renderText },
          { title: t('车牌号码'), dataIndex: 'vehicleNo', width: 140, render: renderText },
          { title: t('车型'), dataIndex: 'carType', width: 140, render: renderText },
          { title: t('上牌/注册时间'), dataIndex: 'assetRegistDate', width: 160, render: renderText },
          { title: t('收回时间'), dataIndex: 'repossessedDate', width: 140, render: renderText },
          { title: t('车辆价格'), dataIndex: 'carPrice', width: 120, render: renderAmount },
          { title: t('贷款金额'), dataIndex: 'amountFinanced', width: 120, render: renderAmount },
          { title: t('还车日期'), dataIndex: 'returnClientDate', width: 140, render: renderText },
          { title: t('评估价格'), dataIndex: 'estimatePrice', width: 120, render: renderAmount },
          { title: t('第三方评估价'), dataIndex: 'thirdpartyEstimatedPrice', width: 140, render: renderAmount },
          { title: t('评估问题'), dataIndex: 'estimatingProblem', width: 220, render: renderText },
          { title: t('买家报价1'), dataIndex: 'quotation1', width: 120, render: renderAmount },
          { title: t('买家报价2'), dataIndex: 'quotation2', width: 120, render: renderAmount },
          { title: t('买家报价3'), dataIndex: 'quotation3', width: 120, render: renderAmount },
          { title: t('收到金额'), dataIndex: 'receivedAmount', width: 120, render: renderAmount },
          { title: t('ET日期'), dataIndex: 'etDate', width: 140, render: renderText },
          { title: t('OS本金'), dataIndex: 'principalAmount', width: 120, render: renderAmount },
          { title: t('未到期本金'), dataIndex: 'principalOutstanding', width: 120, render: renderAmount },
          { title: t('逾期本息'), dataIndex: 'overdueRentals', width: 120, render: renderAmount },
          { title: t('下月应收利息'), dataIndex: 'interestReceivables', width: 140, render: renderAmount },
          { title: t('提前结清5%'), dataIndex: 'etPct', width: 120, render: renderText },
          { title: t('罚息'), dataIndex: 'outstandingOverdueInterest', width: 120, render: renderAmount },
          { title: t('欠款总额'), dataIndex: 'totalAmount', width: 120, render: renderAmount },
          { title: t('催收费'), dataIndex: 'sundryCharges', width: 120, render: renderAmount },
          { title: t('车辆停放地点'), dataIndex: 'storageAddress', width: 180, render: renderText },
          { title: t('收车方'), dataIndex: 'repossessionAgency', width: 140, render: renderText },
          { title: t('交接人'), dataIndex: 'handoverPerson', width: 140, render: renderText },
          { title: t('钥匙保管人'), dataIndex: 'keyKeeper', width: 140, render: renderText },
          { title: t('逾期原因'), dataIndex: 'overdueReason', width: 220, render: renderText },
          { title: t('下一步措施'), dataIndex: 'nextStep', width: 220, render: renderText },
          { title: t('状态'), dataIndex: 'status', width: 140, render: renderText },
          { title: t('处理方式说明'), dataIndex: 'notes', width: 220, render: renderText },
          { title: t('备注'), dataIndex: 'remark', width: 220, render: renderText },
        ],
      },
      {
        key: 'litHisRecordDetail',
        title: t('诉讼历史记录表'),
        scrollX: 3320,
        rowKey: (record, index) => `${record.orderSeq ?? 'row'}-${index}`,
        columns: [
          { title: t('序号'), dataIndex: 'orderSeq', width: 80, render: renderText },
          { title: t('外包日期'), dataIndex: 'outsourcingDate', width: 140, render: renderText },
          { title: t('合同编号'), dataIndex: 'contractId', width: 140, render: renderText },
          { title: t('申请合同编号'), dataIndex: 'applicationNo', width: 160, render: renderText },
          { title: t('客户姓名'), dataIndex: 'customerName', width: 140, render: renderText },
          { title: t('法院/仲裁机构'), dataIndex: 'courtInstitution', width: 180, render: renderText },
          { title: t('外包律所'), dataIndex: 'outsourcingFirms', width: 180, render: renderText },
          { title: t('律所跟催状态'), dataIndex: 'firmsFollowStatus', width: 160, render: renderText },
          { title: t('案件状态'), dataIndex: 'caseStatus', width: 140, render: renderText },
          { title: t('结清日期'), dataIndex: 'terDate', width: 140, render: renderText },
          { title: t('送院/送仲裁时间'), dataIndex: 'arbitrationTime', width: 160, render: renderText },
          { title: t('立案日期'), dataIndex: 'registrationDate', width: 140, render: renderText },
          { title: t('一审案号'), dataIndex: 'oneCaseNo', width: 160, render: renderText },
          { title: t('首次预交诉讼费时间'), dataIndex: 'firstTimeLitfeesTime', width: 180, render: renderText },
          { title: t('预交诉讼费金额'), dataIndex: 'preLitfeesAmount', width: 140, render: renderAmount },
          { title: t('补交诉讼费时间'), dataIndex: 'payCourtCostsTime', width: 160, render: renderText },
          { title: t('补交诉讼费金额'), dataIndex: 'payCourtCosts', width: 140, render: renderAmount },
          { title: t('裁决/调解日期'), dataIndex: 'arbitrationMediationDate', width: 160, render: renderText },
          { title: t('申请执行日期'), dataIndex: 'applicationDate', width: 160, render: renderText },
          { title: t('执行案号'), dataIndex: 'executeCaseNo', width: 160, render: renderText },
          { title: t('执行法院'), dataIndex: 'executeCourt', width: 160, render: renderText },
          { title: t('备注'), dataIndex: 'remark', width: 220, render: renderText },
        ],
      },
      {
        key: 'cmsMemoHistory',
        title: t('CMS备注'),
        scrollX: 760,
        rowKey: (record, index) => `${record.executionDate ?? 'row'}-${index}`,
        columns: [
          { title: t('CMS备注'), dataIndex: 'memoContent', width: 320, render: renderText },
          { title: t('录入人'), dataIndex: 'insertedBy', width: 120, render: renderText },
          { title: t('录入时间'), dataIndex: 'executionDate', width: 140, render: renderText },
        ],
      },
    ],
    [t],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载 CMS 历史。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 12 }} />;
  }

  return (
    <div className={styles.root}>
      <Card size="small">
        <div style={{ fontSize: 12, color: 'rgba(0,0,0,0.45)' }}>
          {t('案件ID')}: {data?.caseId || detail.caseId || '-'} | {t('合同ID')}: {data?.contractId || detail.contractId || '-'} |{' '}
          {t('合同号')}: {data?.contractNo || detail.contractNo || '-'}
        </div>
      </Card>
      {sections.map((section) => (
        <SectionTable
          key={String(section.key)}
          title={section.title}
          section={data?.[section.key] as CmsHistorySection<any> | undefined}
          columns={section.columns}
          rowKey={section.rowKey}
          scrollX={section.scrollX}
        />
      ))}
    </div>
  );
};

export default CmsHistoryTab;
