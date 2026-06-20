export type ProcessNodeRecord = {
  nodeDefKey: string;
  nodeDefNameCn?: string;
  nodeDefNameEn?: string;
  nodeSort?: number;
  nodeDefDesc?: string;
  nodePrivilege?: string;
};

export type ProcessDefinitionRecord = {
  procDefKey: string;
  procDefNameCn?: string;
  procDefNameEn?: string;
  procDefDesc?: string;
  approveUrl?: string;
  nodes: ProcessNodeRecord[];
};

export type UpdateNodePrivilegePayload = {
  nodePrivilege: string;
};
