import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 审批表格配置
 */
export const stageTransferInfoTableConfig: DataTableConfig = {
  cardTitle: '审批信息',
  column: 2,
  bordered: true,
  fields: [
    {
      title: '案件ID',
      field: '_caseIdLinkTpl',
      template: undefined
    },
    {
      title: '当前催收阶段',
      field: 'currentStage',
      isTranslatable: true
    },
    {
      title: '目标阶段',
      field: 'targetStage',
      isTranslatable: true
    },
    {
      title: '申请人',
      field: 'applyMan'
    },
    {
      title: '最终目标阶段',
      field: '_finalTargetStage_control',
      template: undefined,
      span: 2
    },
    {
      title: '备注',
      field: '_comments_control',
      template: undefined,
      span: 2
    }
  ]
};
