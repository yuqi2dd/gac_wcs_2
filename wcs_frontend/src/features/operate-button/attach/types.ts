export type CollectionAttachTypeOption = {
  value: string;
  label: string;
};

export type CollectionAttachmentRow = {
  atmtId: string;
  atmtType: string;
  atmtTypeName: string;
  realName: string;
  uploadUserId: string;
  uploadPosition: string;
  uploadTime: string;
};

/** 附件弹窗初始化：类型 + 列表 */
export type CollectionAttachOptionsResponse = {
  taskId: string;
  caseId: string;
  contractNo?: string;
  attachmentTypes: CollectionAttachTypeOption[];
  attachments: CollectionAttachmentRow[];
};

export type AttachDrawerMode = 'edit' | 'view';
