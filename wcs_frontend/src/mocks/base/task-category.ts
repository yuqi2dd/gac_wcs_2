import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 查询任务队列（Task Categories）
const getTaskCategories = http.get(`${localUrl}/batch-transfer/task-category/query`, () => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": [
      {
        "name": "AAAAAAA",
        "id": "AAAAAAAAAA"
      },
      {
        "name": "CBS120-149 Bucket",
        "id": "CBS120-149"
      },
      {
        "name": "CBS150-179 Bucket",
        "id": "CBS150-179"
      },
      {
        "name": "CBS180-209 Bucket",
        "id": "CBS180-209"
      },
      {
        "name": "CBSG Disputes Bucket",
        "id": "CBSG-DISPT"
      },
      {
        "name": "CBSG Team Leader Bucket",
        "id": "CBSG-TLEAD"
      },
      {
        "name": "CBSG90-119 Bucket",
        "id": "CBSG90-119"
      },
      {
        "name": "CBSG_01-29 Bucket",
        "id": "CBSG_01-29"
      },
      {
        "name": "CBSG_210 Above Bucket",
        "id": "CBSG_210__"
      },
      {
        "name": "CBSG_30-59 Bucket",
        "id": "CBSG_30-59"
      },
      {
        "name": "CBSG_60-89 Bucket",
        "id": "CBSG_60-89"
      },
      {
        "name": "DWAN",
        "id": "ECAECAECAE"
      },
      {
        "name": "Litigation to closed",
        "id": "LIT_CLOSED"
      },
      {
        "name": "Internal Litigation",
        "id": "LIT_INTRNL"
      },
      {
        "name": "No Match Bucket",
        "id": "NO_MATCHED"
      },
      {
        "name": "To be Litigation",
        "id": "PRE_LITIGA"
      },
      {
        "name": "To Be Outsourced",
        "id": "PRE_OUTSOC"
      },
      {
        "name": "Pre-Write-Off Queque",
        "id": "PRE_WRTOFF"
      },
      {
        "name": "RAM121-150 Bucket",
        "id": "RAM121-150"
      },
      {
        "name": "RAM151-180 Bucket",
        "id": "RAM151-180"
      },
      {
        "name": "RAM181-210 Bucket",
        "id": "RAM181-210"
      },
      {
        "name": "RAMG Disputes Bucket",
        "id": "RAMG-DISPT"
      },
      {
        "name": "RAMG Team leader Bucket",
        "id": "RAMG-INTTL"
      },
      {
        "name": "RAMG91-120 Bucket",
        "id": "RAMG91-120"
      },
      {
        "name": "RAMG OD 1-30 Bucket",
        "id": "RAMG_01-30"
      },
      {
        "name": "RAMG_31-60 Bucket",
        "id": "RAMG_31-60"
      },
      {
        "name": "RAMG_61-90 Bucket",
        "id": "RAMG_61-90"
      }
    ]
  });
});

export const taskCategory = [getTaskCategories];
