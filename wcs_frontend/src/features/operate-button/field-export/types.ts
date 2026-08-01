/** 实地文书模板下拉项 */
export type CollectionFieldExportOption = {
  value: string;
  label?: string | null;
};

/** 任务详情实地文书导出弹窗候选项 */
export type CollectionFieldExportOptionsResponse = {
  taskId: string;
  caseId?: string | null;
  contractNo?: string | null;
  noTemplate: boolean;
  templates: CollectionFieldExportOption[];
  selectedTemplateId?: string | null;
};

/** 实地文书导出请求 */
export type CollectionFieldExportRequest = {
  templateId: string;
};

/** 导出结果：相对路径供下载 */
export type CollectionFieldExportSubmitResponse = {
  fileName: string;
  relativePath: string;
};
