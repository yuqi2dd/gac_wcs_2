import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const reportType = http.post(`${localUrl}/reporttype/query`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data:
    {
    list:[ {
      "reportType" : {
        "reportTypeId" : "1000",
        "reportTypeName" : "Collector Ranking Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "Collector Ranking Report",
        "reportTypeDescEn" : null,
        "filterField" : "CollectorRanking",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1001",
        "reportTypeName" : "Repayment Ratio Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1002",
        "reportTypeName" : "Organization Ranking Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1003",
        "reportTypeName" : "Operational Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1004",
        "reportTypeName" : "Business Change Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1005",
        "reportTypeName" : "Customer Group Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1007",
        "reportTypeName" : "Delinquency Times Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1008",
        "reportTypeName" : "Collect Cases Quantity Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1009",
        "reportTypeName" : "Repayment Detail Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    }, {
      "reportType" : {
        "reportTypeId" : "1010",
        "reportTypeName" : "Collection Result Report",
        "reportTypeNameEn" : null,
        "reportCategoryId" : "RSST",
        "rpHtmlpxPath" : "\\reports\\images\\CaseAssignResult\\",
        "rpTemplatePath" : "\\reports\\zh\\",
        "reportTypeDesc" : "",
        "reportTypeDescEn" : null,
        "filterField" : "",
        "isExport" : 0
      },
      "reportCategoryList" : [ {
        "reportTypeId" : "CGBS",
        "reportTypeName" : "Card Group"
      }, {
        "reportTypeId" : "RSST",
        "reportTypeName" : "Default Reports"
      } ]
    } ],
    pageIndex: 1,
    pageSize: 10,
    pages: 1,
    total: 10
    }

  });
});

const preAddReportTypes = http.post(`${localUrl}/reporttype/preAdd`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data:
    {
     reportType: null,
      reportCategoryList: [
      {
        reportTypeId: "CGBS",
        reportTypeName: "Card Group"
      },
      {
        reportTypeId: "RSST",
        reportTypeName: "Default Reports"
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

const detailReportTypes = http.get(`${localUrl}/reporttype/detail/1000`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data:
    {
     reportType: {
         reportTypeId: "1000",
          reportTypeName: "Collector Ranking Report",
          reportTypeNameEn: null,
          reportCategoryId: "RSST",
          rpHtmlpxPath: "\\reports\\images\\CaseAssignResult\\",
          rpTemplatePath: "\\reports\\zh\\",
          reportTypeDesc: "Collector Ranking Report",
          reportTypeDescEn: null,
          filterField: "CollectorRanking",
          isExport: 0,
     },
    reportCategoryList: [
      {
        reportTypeId: "CGBS",
        reportTypeName: "Card Group"
      },
      {
        reportTypeId: "RSST",
        reportTypeName: "Default Reports"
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

export const MockReportType = [reportType, preAddReportTypes, detailReportTypes];
