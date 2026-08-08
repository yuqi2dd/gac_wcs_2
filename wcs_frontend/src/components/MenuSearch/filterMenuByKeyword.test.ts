import { describe, expect, it } from 'vitest';
import {
  collectOpenKeys,
  filterMenuByKeyword,
} from './filterMenuByKeyword';

const sampleMenus = [
  {
    name: '催收查询',
    key: '/collection-query',
    path: '/collection-query',
    children: [
      {
        name: '任务查询',
        key: '/collection-query/task-query',
        path: '/collection-query/task-query',
      },
      {
        name: '合同查询',
        key: '/collection-query/contract-query',
        path: '/collection-query/contract-query',
      },
    ],
  },
  {
    name: '首页',
    key: '/home',
    path: '/home',
    children: [
      {
        name: '催收工作台',
        key: '/home/workbench',
        path: '/home/workbench',
      },
    ],
  },
];

describe('filterMenuByKeyword', () => {
  it('returns original menus for empty keyword', () => {
    expect(filterMenuByKeyword(sampleMenus, '  ')).toEqual(sampleMenus);
  });

  it('keeps full subtree when parent matches', () => {
    const result = filterMenuByKeyword(sampleMenus, '催收查询');
    expect(result).toHaveLength(1);
    expect(result[0]?.name).toBe('催收查询');
    expect(result[0]?.children).toHaveLength(2);
  });

  it('keeps ancestors when only child matches', () => {
    const result = filterMenuByKeyword(sampleMenus, '任务');
    expect(result).toHaveLength(1);
    expect(result[0]?.name).toBe('催收查询');
    expect(result[0]?.children).toEqual([
      {
        name: '任务查询',
        key: '/collection-query/task-query',
        path: '/collection-query/task-query',
      },
    ]);
  });
});

describe('collectOpenKeys', () => {
  it('collects keys of nodes that have children', () => {
    expect(collectOpenKeys(sampleMenus)).toEqual([
      '/collection-query',
      '/home',
    ]);
  });
});
