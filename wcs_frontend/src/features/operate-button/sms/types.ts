/** 短信模板下拉项 */
export type CollectionSmsOption = {
  value: string;
  label?: string | null;
};

/** 短信收件人候选项；receiverKey 对齐旧 roleCode,roleDsc,bpId,bpName,phoneNbr */
export type CollectionSmsReceiver = {
  receiverKey: string;
  roleCode?: string | null;
  roleDsc?: string | null;
  bpId?: string | null;
  bpName?: string | null;
  phoneNbr?: string | null;
  label?: string | null;
};

/** 任务详情短信弹窗候选项与预览 */
export type CollectionSmsOptionsResponse = {
  taskId: string;
  caseId?: string | null;
  contractNo?: string | null;
  noTemplate: boolean;
  noPhoneNbr: boolean;
  templates: CollectionSmsOption[];
  selectedTemplateId?: string | null;
  receivers: CollectionSmsReceiver[];
  selectedReceiverKey?: string | null;
  smsContent?: string | null;
};

/** 人工发送短信请求；receiverMode: 0=下拉 / 1=自定义 */
export type CollectionSmsRequest = {
  templateId: string;
  receiverMode: string;
  receiverKey?: string;
  customPhone?: string;
  smsContent: string;
};
