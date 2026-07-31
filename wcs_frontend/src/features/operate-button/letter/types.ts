/** 信函模板下拉项 */
export type CollectionLetterOption = {
  value: string;
  label?: string | null;
};

/** 信函地址收件人 */
export type CollectionLetterReceiver = {
  receiverKey: string;
  roleCode?: string | null;
  roleDsc?: string | null;
  bpId?: string | null;
  bpName?: string | null;
  province?: string | null;
  city?: string | null;
  building?: string | null;
  postalCde?: string | null;
  label?: string | null;
};

/** 任务详情信函弹窗候选项 */
export type CollectionLetterOptionsResponse = {
  taskId: string;
  caseId?: string | null;
  contractNo?: string | null;
  noTemplate: boolean;
  noAddress: boolean;
  templates: CollectionLetterOption[];
  selectedTemplateId?: string | null;
  receivers: CollectionLetterReceiver[];
  selectedReceiverKey?: string | null;
};

/** 发送信函请求 */
export type CollectionLetterRequest = {
  templateId: string;
  receiverKey: string;
};

/** 发送结果：相对路径供下载 */
export type CollectionLetterSendResponse = {
  fileName: string;
  relativePath: string;
};
