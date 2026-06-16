export type TaskCategoryOptionDto = {
  taskCategoryId: string;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
};

export type CategoryPositionItemDto = {
  taskCategoryId: string;
  taskCategoryName?: string | null;
  positionId: string;
  positionName?: string | null;
  power: number;
};

export type CategoryPositionCandidateDto = {
  positionId: string;
  positionName?: string | null;
};

export type CategoryPositionPreAddResponse = {
  taskCategoryId: string;
  taskCategoryName?: string | null;
  candidates: CategoryPositionCandidateDto[];
};

export type CategoryPositionDetailDto = {
  taskCategoryId: string;
  taskCategoryName?: string | null;
  positionId: string;
  positionName?: string | null;
  power: number;
};

export type CategoryPositionCreateRequest = {
  taskCategoryId: string;
  positionId: string;
  power: number;
};

export type CategoryPositionUpdateRequest = {
  power: number;
};
