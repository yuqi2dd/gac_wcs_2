export interface TreeNode {
  id: string;
  parentId: string | null;
  name: string;
  disabled?: boolean;
  children?: TreeNode[];
}

export class FilteredTreeResult {
  constructor(
    public treeData: TreeNode[],
    public needsToExpanded: TreeNode[] = []
  ) {}
}
