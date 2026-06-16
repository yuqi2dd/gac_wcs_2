import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const reportEntities = http.post(`${localUrl}/report/query`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data:
    {
      list: [
      {
        report: {
            reportNumber: 'Testing3',
            reportTypeId: '1005',
            reportName: 'Test',
            reportPeriod: '3',
            rpTemplateName: '1',
            isSuccess: 0,
            reportNameEn: null,
            rpTemplateNameEn: null
        },

      reportTypeList: [
        {
          reportTypeId: "1001",
          reportTypeName: "Repayment Ratio Report"
        },
        {
          reportTypeId: "1002",
          reportTypeName: "Organization Ranking Report"
        },
        {
          reportTypeId: "1003",
          reportTypeName: "Operational Report"
        },
        {
          reportTypeId: "1004",
          reportTypeName: "Business Change Report"
        },
        {
          reportTypeId: "1008",
          reportTypeName: "Collect Cases Quantity Report"
        },
        {
          reportTypeId: "1009",
          reportTypeName: "Repayment Detail Report"
        },
        {
          reportTypeId: "1000",
          reportTypeName: "Collector Ranking Report"
        },
        {
          reportTypeId: "1005",
          reportTypeName: "Customer Group Report"
        },
        {
          reportTypeId: "1010",
          reportTypeName: "Collection Result Report"
        },
        {
          reportTypeId: "1011",
          reportTypeName: "Delinquency Reason Report"
        },
        {
          reportTypeId: "1007",
          reportTypeName: "Delinquency Times Report"
        }
      ],
      "reportPeriodList": [
        {
          reportTypeId: "0",
          reportTypeName: "dailyReport"
        },
        {
          reportTypeId: "1",
          reportTypeName: "weeklyReport"
        },
        {
          reportTypeId: "2",
          reportTypeName: "monthlyReport"
        },
        {
          reportTypeId: "3",
          reportTypeName: "durationReport"
        }
      ],
      numOfYesOrNoList: [
        {
          reportTypeId: "0",
          reportTypeName: "Y"
        },
        {
          reportTypeId: "1",
          reportTypeName: "N"
        }
      ]
      },
      {
        report: {
            reportNumber: '33333334',
            reportTypeId: '1010',
            reportName: 'xty11',
            reportPeriod: '2',
            rpTemplateName: 'xty',
            isSuccess: 0,
            reportNameEn: null,
            rpTemplateNameEn: null
        },
      reportTypeList: [
        {
          reportTypeId: "1001",
          reportTypeName: "Repayment Ratio Report"
        },
        {
          reportTypeId: "1002",
          reportTypeName: "Organization Ranking Report"
        },
        {
          reportTypeId: "1003",
          reportTypeName: "Operational Report"
        },
        {
          reportTypeId: "1004",
          reportTypeName: "Business Change Report"
        },
        {
          reportTypeId: "1008",
          reportTypeName: "Collect Cases Quantity Report"
        },
        {
          reportTypeId: "1009",
          reportTypeName: "Repayment Detail Report"
        },
        {
          reportTypeId: "1000",
          reportTypeName: "Collector Ranking Report"
        },
        {
          reportTypeId: "1005",
          reportTypeName: "Customer Group Report"
        },
        {
          reportTypeId: "1010",
          reportTypeName: "Collection Result Report"
        },
        {
          reportTypeId: "1011",
          reportTypeName: "Delinquency Reason Report"
        },
        {
          reportTypeId: "1007",
          reportTypeName: "Delinquency Times Report"
        }
      ],
      "reportPeriodList": [
        {
          reportTypeId: "0",
          reportTypeName: "dailyReport"
        },
        {
          reportTypeId: "1",
          reportTypeName: "weeklyReport"
        },
        {
          reportTypeId: "2",
          reportTypeName: "monthlyReport"
        },
        {
          reportTypeId: "3",
          reportTypeName: "durationReport"
        }
      ],
      numOfYesOrNoList: [
        {
          reportTypeId: "0",
          reportTypeName: "Y"
        },
        {
          reportTypeId: "1",
          reportTypeName: "N"
        }
      ]

      },
      {
        report: {
            reportNumber: '33333377',
            reportTypeId: '1004',
            reportName: '1',
            reportPeriod: '1',
            rpTemplateName: 'xty',
            isSuccess: 0,
            reportNameEn: null,
            rpTemplateNameEn: null
        },
      reportTypeList: [
        {
          reportTypeId: "1001",
          reportTypeName: "Repayment Ratio Report"
        },
        {
          reportTypeId: "1002",
          reportTypeName: "Organization Ranking Report"
        },
        {
          reportTypeId: "1003",
          reportTypeName: "Operational Report"
        },
        {
          reportTypeId: "1004",
          reportTypeName: "Business Change Report"
        },
        {
          reportTypeId: "1008",
          reportTypeName: "Collect Cases Quantity Report"
        },
        {
          reportTypeId: "1009",
          reportTypeName: "Repayment Detail Report"
        },
        {
          reportTypeId: "1000",
          reportTypeName: "Collector Ranking Report"
        },
        {
          reportTypeId: "1005",
          reportTypeName: "Customer Group Report"
        },
        {
          reportTypeId: "1010",
          reportTypeName: "Collection Result Report"
        },
        {
          reportTypeId: "1011",
          reportTypeName: "Delinquency Reason Report"
        },
        {
          reportTypeId: "1007",
          reportTypeName: "Delinquency Times Report"
        }
      ],
      "reportPeriodList": [
        {
          reportTypeId: "0",
          reportTypeName: "dailyReport"
        },
        {
          reportTypeId: "1",
          reportTypeName: "weeklyReport"
        },
        {
          reportTypeId: "2",
          reportTypeName: "monthlyReport"
        },
        {
          reportTypeId: "3",
          reportTypeName: "durationReport"
        }
      ],
      numOfYesOrNoList: [
        {
          reportTypeId: "0",
          reportTypeName: "Y"
        },
        {
          reportTypeId: "1",
          reportTypeName: "N"
        }
      ]
      },
      {
        report: {
            reportNumber: "33333333",
            reportTypeId: "1000",
            reportName: "1",
            reportPeriod: "0",
            rpTemplateName: "xty",
            sqlKey: "crr222",
            isSuccess: 0,
            reportNameEn: null,
            rpTemplateNameEn: null
        },

      reportTypeList: [
        {
          reportTypeId: "1001",
          reportTypeName: "Repayment Ratio Report"
        },
        {
          reportTypeId: "1002",
          reportTypeName: "Organization Ranking Report"
        },
        {
          reportTypeId: "1003",
          reportTypeName: "Operational Report"
        },
        {
          reportTypeId: "1004",
          reportTypeName: "Business Change Report"
        },
        {
          reportTypeId: "1008",
          reportTypeName: "Collect Cases Quantity Report"
        },
        {
          reportTypeId: "1009",
          reportTypeName: "Repayment Detail Report"
        },
        {
          reportTypeId: "1000",
          reportTypeName: "Collector Ranking Report"
        },
        {
          reportTypeId: "1005",
          reportTypeName: "Customer Group Report"
        },
        {
          reportTypeId: "1010",
          reportTypeName: "Collection Result Report"
        },
        {
          reportTypeId: "1011",
          reportTypeName: "Delinquency Reason Report"
        },
        {
          reportTypeId: "1007",
          reportTypeName: "Delinquency Times Report"
        }
      ],
      "reportPeriodList": [
        {
          reportTypeId: "0",
          reportTypeName: "dailyReport"
        },
        {
          reportTypeId: "1",
          reportTypeName: "weeklyReport"
        },
        {
          reportTypeId: "2",
          reportTypeName: "monthlyReport"
        },
        {
          reportTypeId: "3",
          reportTypeName: "durationReport"
        }
      ],
      numOfYesOrNoList: [
        {
          reportTypeId: "0",
          reportTypeName: "Y"
        },
        {
          reportTypeId: "1",
          reportTypeName: "N"
        }
      ]
      }
    ],
    pageIndex: 1,
    pageSize: 10,
    pages: 1,
    total: 4
    }

  });
});

const preAddReportEntities = http.post(`${localUrl}/report/preAdd`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data:
    {
     report: null,
      reportTypeList: [
        {
          reportTypeId: "1001",
          reportTypeName: "Repayment Ratio Report"
        },
        {
          reportTypeId: "1002",
          reportTypeName: "Organization Ranking Report"
        },
        {
          reportTypeId: "1003",
          reportTypeName: "Operational Report"
        },
        {
          reportTypeId: "1004",
          reportTypeName: "Business Change Report"
        },
        {
          reportTypeId: "1008",
          reportTypeName: "Collect Cases Quantity Report"
        },
        {
          reportTypeId: "1009",
          reportTypeName: "Repayment Detail Report"
        },
        {
          reportTypeId: "1000",
          reportTypeName: "Collector Ranking Report"
        },
        {
          reportTypeId: "1005",
          reportTypeName: "Customer Group Report"
        },
        {
          reportTypeId: "1010",
          reportTypeName: "Collection Result Report"
        },
        {
          reportTypeId: "1011",
          reportTypeName: "Delinquency Reason Report"
        },
        {
          reportTypeId: "1007",
          reportTypeName: "Delinquency Times Report"
        }
      ],
      "reportPeriodList": [
        {
          reportTypeId: "0",
          reportTypeName: "dailyReport"
        },
        {
          reportTypeId: "1",
          reportTypeName: "weeklyReport"
        },
        {
          reportTypeId: "2",
          reportTypeName: "monthlyReport"
        },
        {
          reportTypeId: "3",
          reportTypeName: "durationReport"
        }
      ],
      numOfYesOrNoList: [
        {
          reportTypeId: "0",
          reportTypeName: "Y"
        },
        {
          reportTypeId: "1",
          reportTypeName: "N"
        }
      ]
    }
  });
});

const detailReportEntities = http.get(`${localUrl}/report/detail/33333333`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data:
    {
     report: {
          "reportNumber": "33333333",
          "reportTypeId": "1000",
          "reportName": "1",
          "reportPeriod": "0",
          "rpTemplateName": "xty",
          "sqlKey": "crr222",
          "isSuccess": 0,
          "reportNameEn": null,
          "rpTemplateNameEn": null
     },
      reportTypeList: [
        {
          reportTypeId: "1001",
          reportTypeName: "Repayment Ratio Report"
        },
        {
          reportTypeId: "1002",
          reportTypeName: "Organization Ranking Report"
        },
        {
          reportTypeId: "1003",
          reportTypeName: "Operational Report"
        },
        {
          reportTypeId: "1004",
          reportTypeName: "Business Change Report"
        },
        {
          reportTypeId: "1008",
          reportTypeName: "Collect Cases Quantity Report"
        },
        {
          reportTypeId: "1009",
          reportTypeName: "Repayment Detail Report"
        },
        {
          reportTypeId: "1000",
          reportTypeName: "Collector Ranking Report"
        },
        {
          reportTypeId: "1005",
          reportTypeName: "Customer Group Report"
        },
        {
          reportTypeId: "1010",
          reportTypeName: "Collection Result Report"
        },
        {
          reportTypeId: "1011",
          reportTypeName: "Delinquency Reason Report"
        },
        {
          reportTypeId: "1007",
          reportTypeName: "Delinquency Times Report"
        }
      ],
      "reportPeriodList": [
        {
          reportTypeId: "0",
          reportTypeName: "dailyReport"
        },
        {
          reportTypeId: "1",
          reportTypeName: "weeklyReport"
        },
        {
          reportTypeId: "2",
          reportTypeName: "monthlyReport"
        },
        {
          reportTypeId: "3",
          reportTypeName: "durationReport"
        }
      ],
      numOfYesOrNoList: [
        {
          reportTypeId: "0",
          reportTypeName: "Y"
        },
        {
          reportTypeId: "1",
          reportTypeName: "N"
        }
      ]
    }
  });
});

export const MockReportEntity = [reportEntities, preAddReportEntities, detailReportEntities];
