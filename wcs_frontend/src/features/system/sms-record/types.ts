export type SmsRecordRow = {
  recordId: string;
  contractNo?: string | null;
  sendTime?: string | null;
  bpFullname?: string | null;
  templateId?: string | null;
  templateName?: string | null;
  smsPhone?: string | null;
  /** 派生展示值：自动 / 人工 */
  sendType?: string | null;
};

/** 对应旧 JSP 三个模糊查询条件 */
export type SmsRecordFilters = {
  contractNo?: string;
  bpFullname?: string;
  phoneNo?: string;
};
