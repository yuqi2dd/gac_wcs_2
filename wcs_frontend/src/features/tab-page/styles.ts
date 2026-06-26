import { createStyles } from 'antd-style';

/** Tab 页签公共布局样式（与 caseInfo 区块风格一致） */
export const useTabPageStyles = createStyles(({ css, token }) => ({
  /** 页签根容器：纵向堆叠多个区块 */
  root: css`
    display: flex;
    flex-direction: column;
    gap: 2px;
  `,
  /** 通用区块外框：边框、圆角、背景 */
  section: css`
    border: 1px solid ${token.colorBorderSecondary};
    border-radius: 6px;
    overflow: hidden;
    background: ${token.colorBgContainer};
  `,
  /** 区块标题栏：标题与右侧操作并排 */
  sectionTitle: css`
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 12px;
    font-weight: 800;
    background: ${token.colorFillAlter};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  /** 标题栏右侧操作区 */
  sectionActions: css`
    display: flex;
    gap: 8px;
    align-items: center;
  `,
  /** 区块工具栏：通常放筛选、按钮等 */
  sectionToolbar: css`
    padding: 10px 12px;
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  /** 区块正文内边距 */
  sectionBody: css`
    padding: 10px 12px;
  `,
  /** 5 列字段网格：用于只读信息展示 */
  grid: css`
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    border-top: 1px solid ${token.colorBorderSecondary};

    @media (max-width: 1200px) {
      grid-template-columns: repeat(3, minmax(0, 1fr));
    }

    @media (max-width: 720px) {
      grid-template-columns: 1fr;
    }
  `,
  /** 单个字段格子：左侧标签，右侧值 */
  cell: css`
    min-width: 0;
    display: grid;
    grid-template-columns: 132px minmax(0, 1fr);
    border-right: 1px solid ${token.colorBorderSecondary};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  /** 字段标签区域 */
  label: css`
    padding: 8px 10px;
    background: ${token.colorFillQuaternary};
    color: ${token.colorTextSecondary};
  `,
  /** 字段值区域 */
  value: css`
    min-width: 0;
    padding: 8px 10px;
    word-break: break-word;
  `,
  /** 高亮字段值：用于风险/提醒信息 */
  valueHighlight: css`
    background: #ffdddd;
    color: #a61d24;
    font-weight: 600;
  `,
}));
