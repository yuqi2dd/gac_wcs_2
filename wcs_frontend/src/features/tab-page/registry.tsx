import React from 'react';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import ApproveProgressTab from '@/features/tab-page/approveProgress';
import CarInfoTab from '@/features/tab-page/carInfo';
import CaseFlagTab from '@/features/tab-page/caseFlag';
import CaseInfoTab from '@/features/tab-page/caseInfo';
import CfvInfoTab from '@/features/tab-page/cfvInfo';
import CmsHistoryTab from '@/features/tab-page/cmsHistory';
import CollectionHistoryTab from '@/features/tab-page/collectionHistory';
import DdPaymentTab from '@/features/tab-page/ddPayment';
import FeeWaiveoffTab from '@/features/tab-page/feeWaiveoff';
import InfoRepairTab from '@/features/tab-page/infoRepair';
import OutsourcingInfoTab from '@/features/tab-page/outsourcingInfo';
import RepaymentPlanTab from '@/features/tab-page/repaymentPlan';
import RepossHandleInfoTab from '@/features/tab-page/repossHandleInfo';
import ViewLitigationInfoTab from '@/features/tab-page/viewLitigationInfo';
import WriteoffRepaymentTab from '@/features/tab-page/writeoffRepayment';

export type TaskDetailTabComponent = React.ComponentType<{
  detail: CollectionTaskDetailDto;
}>;

export const taskDetailTabRegistry: Record<string, TaskDetailTabComponent> = {
  tab_approveInquery: ApproveProgressTab,
  tab_CaseFlag: CaseFlagTab,
  tab_CMSHistory: CmsHistoryTab,
  tab_carInfo: CarInfoTab,
  tab_caseInfo: CaseInfoTab,
  tab_collectionHistory: CollectionHistoryTab,
  tab_cfvInfo: CfvInfoTab,
  tab_Ddpayment: DdPaymentTab,
  tab_feeWaiveoff: FeeWaiveoffTab,
  tab_infoRepair: InfoRepairTab,
  tab_outsourcingInfo: OutsourcingInfoTab,
  tab_RepossHandleInfo: RepossHandleInfoTab,
  tab_repaymentPlan: RepaymentPlanTab,
  tab_viewLitigaInfo: ViewLitigationInfoTab,
  tab_WriteOffRepmentInfo: WriteoffRepaymentTab,
};

export const getTaskDetailTabComponent = (tabPageCode?: string | null) => {
  if (!tabPageCode) {
    return undefined;
  }
  return taskDetailTabRegistry[tabPageCode];
};
