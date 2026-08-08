export type MenuSearchItem = {
  name?: string | number;
  key?: string | number;
  path?: string;
  children?: MenuSearchItem[];
  [key: string]: unknown;
};

/**
 * 按菜单名称过滤树：父级命中保留整棵子树；仅子级命中则保留祖先与匹配分支。
 */
export const filterMenuByKeyword = <T extends MenuSearchItem>(
  menus: T[] | undefined,
  keyword: string,
): T[] => {
  const kw = keyword.trim().toLowerCase();
  if (!kw || !menus?.length) {
    return menus ?? [];
  }

  return menus
    .map((item) => {
      const name = String(item.name ?? '').toLowerCase();
      const selfMatch = name.includes(kw);
      if (selfMatch) {
        return item;
      }
      const children = item.children
        ? filterMenuByKeyword(item.children as T[], keyword)
        : undefined;
      if (children && children.length > 0) {
        return { ...item, children };
      }
      return null;
    })
    .filter(Boolean) as T[];
};

/** 收集过滤后树中所有有子节点的 key（用于搜索时展开父级）。 */
export const collectOpenKeys = (menus: MenuSearchItem[] | undefined): string[] => {
  const keys: string[] = [];
  const walk = (items: MenuSearchItem[] | undefined) => {
    for (const item of items ?? []) {
      const children = item.children;
      if (children && children.length > 0) {
        const key = item.key ?? item.path;
        if (key != null && key !== '') {
          keys.push(String(key));
        }
        walk(children);
      }
    }
  };
  walk(menus);
  return keys;
};
