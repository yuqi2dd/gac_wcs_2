/**
 * 外部催收行动导入接口契约。
 */
export type CollectionActionImportResult = {
  /** 是否全部行导入成功 */
  success: boolean;
  /** 页面展示的结果文案 */
  message: string;
};
