<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title>诉讼编辑</title>
    <%@ include file="/basepage/header.jsp" %>
    <style>
        .center {
            text-align: center !important;
        }

        td, .center, .page-bar {
            padding: 3px;
        }


        input, select {
            min-height: 25px;
        }

        .radio-container {
            display: table-cell;
            vertical-align: middle;
            height: 30px;
        }

        .radio-item {
            vertical-align: middle;
            margin: 0 2px;
        }

        .bottom_tool {
            height: 28px;
            text-align: center;
            background: #ededed;
            border-top: 1px solid #d3d3d3 !important;
            overflow: hidden;
            padding: 3px;
        }

        .hideTr {
        }

        td, .center, .page-bar {
            padding: 5px;
        }

        input, select {
            min-height: 25px;
            width: 100%;

        }
       textarea {
            padding:3px;
            width: 97%;

        }
        thead th {
            text-align: center !important;
        }

    </style>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body class="easyui-layout" data-options="border:false,fit:true">
<div data-options="region:'center',border:false">
    <colgroup>
        <col width="10%">
        <col width="23%">
        <col width="10%">
        <col width="23%">
        <col width="10%">
        <col width="24%">
    </colgroup>
    <form name="form1" method="post" action="<%=basePath%>/base/ajaxpage.jsp?objectName=KcssLitigation&objectEvent=Update">
        <input type="hidden" id="dealerId" name="dealerId" value="<c:out value="${param.dealerId}"/>"/>
        <table class="dataTable table-border">
        <tbody>
        <tr>
            <td  class="tdTitle" colspan="6"><b style="font-size: 1.2em;">基本信息</b></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.distributorName"/></td>
            <td><input type="text" id="distributorName" name="distributorName"
                       value="<c:out value="${entity.distributorName}"/>"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.distributorDealerCode"/></td>
            <td><input type="text" id="distributorDealerCode" name="distributorDealerCode"
                       value="<c:out value="${entity.distributorDealerCode}"/>"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.dealerNameInChinese"/></td>
            <td><input type="text" id="dealerNameInChinese" name="dealerNameInChinese"
                       value="<c:out value="${entity.dealerNameInChinese}"/>"/></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.portfolioFlag"/></td>
            <td><input type="text" id="portfolioFlag" name="portfolioFlag"
                       value="<c:out value="${entity.portfolioFlag}"/>"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.contractCount"/></td>
            <td><input type="text" id="contractCount" name="contractCount"
                       value="<c:out value="${entity.contractCount}"/>"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td  class="tdTitle" colspan="6"><b style="font-size: 1.2em;">一审/仲裁信息</b></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.arbitrateOrNot"/></td>
            <td><input type="text" id="arbitrateOrNot" name="arbitrateOrNot"
                       value="<c:out value="${entity.arbitrateOrNot}"/>"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.materialSubmitDate"/></td>
            <td>
                <input type="text" name="materialSubmitDate" id="materialSubmitDate" value="<fmt:formatDate pattern="yyyy-MM-dd" value='${entity.materialSubmitDate }'/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/>
            </td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.subjectAmount"/></td>
            <td><input type="text" id="subjectAmount" name="subjectAmount"
                       value="<c:out value="${entity.subjectAmount}"/>"/></td>
        </tr>
        <tr>

            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.caseAcceptanceDate"/></td>
            <td><input type="text" id="caseAcceptanceDate" name="caseAcceptanceDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.caseAcceptanceDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check1CaseNo"/></td>
            <td><input type="text" id="check1CaseNo" name="check1CaseNo"
                       value="<c:out value="${entity.check1CaseNo}"/>"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check1HearingTime1"/></td>
            <td><input type="text" id="check1HearingTime1" name="check1HearingTime1"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check1HearingTime1}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check1HearingTime2"/></td>
            <td><input type="text" id="check1HearingTime2" name="check1HearingTime2"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check1HearingTime2}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check1JudgmentTime"/></td>
            <td><input type="text" id="check1JudgmentTime" name="check1JudgmentTime"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check1JudgmentTime}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check1DocSignDate"/></td>
            <td><input type="text" id="check1DocSignDate" name="check1DocSignDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check1DocSignDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check1DocEffectiveDate"/></td>
            <td><input type="text" id="check1DocEffectiveDate" name="check1DocEffectiveDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check1DocEffectiveDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
        </tr>
        <tr>
            <td  class="tdTitle" colspan="6"><b style="font-size: 1.2em;">财产保全信息</b></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.propPreservationApplyDate"/></td>
            <td><input type="text" id="propPreservationApplyDate" name="propPreservationApplyDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.propPreservationApplyDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.propPreservationCaseNo"/></td>
            <td><input type="text" id="propPreservationCaseNo" name="propPreservationCaseNo"
                       value="<c:out value="${entity.propPreservationCaseNo}"/>"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td  class="tdTitle" colspan="6"><b style="font-size: 1.2em;">二审信息</b></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.appellant"/></td>
            <td><input type="text" id="appellant" name="appellant"
                       value="<c:out value="${entity.appellant}"/>"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.appealSubmitDate"/></td>
            <td><input type="text" id="appealSubmitDate" name="appealSubmitDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.appealSubmitDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.appealReceiveDate"/></td>
            <td><input type="text" id="appealReceiveDate" name="appealReceiveDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.appealReceiveDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check2CaseNo"/></td>
            <td><input type="text" id="check2CaseNo" name="check2CaseNo"
                       value="<c:out value="${entity.check2CaseNo}"/>"/></td>
            <td colspan="4"></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check2HearingDate1"/></td>
            <td><input type="text" id="check2HearingDate1" name="check2HearingDate1"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check2HearingDate1}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check2HearingDate2"/></td>
            <td><input type="text" id="check2HearingDate2" name="check2HearingDate2"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check2HearingDate2}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check2JudgmentTime"/></td>
            <td><input type="text" id="check2JudgmentTime" name="check2JudgmentTime"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check2JudgmentTime}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.check2DocSignDate"/></td>
            <td><input type="text" id="check2DocSignDate" name="check2DocSignDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.check2DocSignDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td  class="tdTitle" colspan="6"><b style="font-size: 1.2em;">再审信息</b></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.retrialApplicant"/></td>
            <td><input type="text" id="retrialApplicant" name="retrialApplicant"
                       value="<c:out value="${entity.retrialApplicant}"/>"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.retrialApplicationDate"/></td>
            <td><input type="text" id="retrialApplicationDate" name="retrialApplicationDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.retrialApplicationDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.retrialCaseNo"/></td>
            <td><input type="text" id="retrialCaseNo" name="retrialCaseNo"
                       value="<c:out value="${entity.retrialCaseNo}"/>"/></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.retrialFirstHearingDate"/></td>
            <td><input type="text" id="retrialFirstHearingDate" name="retrialFirstHearingDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.retrialFirstHearingDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.retrialSecondHearingDate"/></td>
            <td><input type="text" id="retrialSecondHearingDate" name="retrialSecondHearingDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.retrialSecondHearingDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.retrialJudgmentTime"/></td>
            <td><input type="text" id="retrialJudgmentTime" name="retrialJudgmentTime"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.retrialJudgmentTime}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.retrialDocSignDate"/></td>
            <td><input type="text" id="retrialDocSignDate" name="retrialDocSignDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.retrialDocSignDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td  class="tdTitle" colspan="6"><b style="font-size: 1.2em;">执行相关信息</b></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.enforcementApplyDate"/></td>
            <td><input type="text" id="enforcementApplyDate" name="enforcementApplyDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.enforcementApplyDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.enforcementCaseNo"/></td>
            <td><input type="text" id="enforcementCaseNo" name="enforcementCaseNo"
                       value="<c:out value="${entity.enforcementCaseNo}"/>"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.enforcementRulingDate"/></td>
            <td><input type="text" id="enforcementRulingDate" name="enforcementRulingDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.enforcementRulingDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>

            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.enforcementRulingSignDate"/></td>
            <td><input type="text" id="enforcementRulingSignDate" name="enforcementRulingSignDate"
                       value="<fmt:formatDate pattern="yyyy-MM-dd" value="${entity.enforcementRulingSignDate}"/>" class="Wdate" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})"/></td>
            <td colspan="2"></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.memo"/></td>
            <td colspan="5"><textarea  rows="10" id="memo" name="memo" aria-multiline="true" ><c:out value="${entity.memo}"/></textarea>
        </tr>
        </tbody>
    </table>
    </form>
</div>
<!--布局一：center结束-->
<!--布局一：south开始-->
<div data-options="region:'south',border:false" class="bottom_tool">
    <button type="button" onclick="downloadTemplate()" class="btn">下载进度模版</button>
    <button type="button" onclick="importTemplate()" class="btn">导入进度</button>
    <button type="button" onclick="save(this)" class="btn">保存</button>
    <button type="button" onclick="parent.pClose()" class="btn default"><fmt:message key="Back"/></button>
    <div style=" display: none">
    <form name="formImport" id="formImport" method="post" action="<%=basePath%>base/ajaxpage.jsp?objectName=KcssLitigation&objectEvent=ImportTemplate"
          enctype="multipart/form-data">
            <input type="hidden" name="dealerId" value="<c:out value="${param.dealerId}" />" >
            <input type="file" onchange="fileChange(this)" id="file" name="file"
                   accept="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel"
                   value=""/>
    </form>
    </div>
</div>

</body>
<!-- END BODY -->
</html>
<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">
    $(function () {
        $('input').attr("autocomplete", "off")
    });

    function isNumberKey(evt) {
        var charCode = (evt.which) ? evt.which : event.keyCode;
        if (charCode > 31 && (charCode < 48 || charCode > 57)) {
            return false;
        }
        return true;
    }


    function downloadTemplate() {
        window.open('<%=basePath%>base/blank.jsp?objectName=KcssLitigation&objectEvent=DownloadTemplate','_self');
    }

    function importTemplate() {
        $("#file").click();
    }

    function fileChange(thisObj) {
        if($(thisObj).val()) {
            if(!validateFileSize()) {
                return;
            }
            if(!validateFileType()) {
                return;
            }
            submitEasyuiFormById('formImport',function(){
                //_dialogOpenerRefresh();
                window.location.href = window.location.href;
            });
        }
        $(thisObj).val('');
    }

    function validateFileSize() {
        var fileInput = document.getElementById("file");
        if (fileInput && fileInput.files && fileInput.files.length > 0) {
            var fileSize = fileInput.files[0].size; // in bytes
            var maxSize = 50 * 1024 * 1024; // 80MB
            if (fileSize > maxSize) {
                alert("文件大小不能超过 50MB，当前文件大小：" + (fileSize / 1024 / 1024).toFixed(2) + "MB");
                return false;
            }
        }
        return true;
    }

    //检查文件类型是不是xls和xlsx
    function validateFileType() {
        var fileInput = document.getElementById("file");
        if (fileInput && fileInput.files && fileInput.files.length > 0) {
            var fileName = fileInput.files[0].name;
            var fileExt = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
            if (fileExt != 'xls' && fileExt != 'xlsx') {
                alert("文件类型必须是xls或xlsx");
                return false;
            }
        }
        return true;
    }



    function save(thisObj) {
        if(thisObj.disabled) {
            return;
        }
        thisObj.disabled=true;
        var rules = {
            formName: 'form1'
            /*,"dealerId":{minLength: 0, maxLength: 32, type: "string"}
            ,"distributorName":{minLength: 0, maxLength: 100, type: "string"}
            ,"distributorDealerCode":{minLength: 0, maxLength: 50, type: "string"}
            ,"dealerNameInChinese":{minLength: 0, maxLength: 100, type: "string"}
            ,"portfolioFlag":{minLength: 0, maxLength: 10, type: "string"}
            ,"arbitrateOrNot":{minLength: 0, maxLength: 50, type: "string"}
            ,"check1CaseNo":{minLength: 0, maxLength: 50, type: "string"}
            ,"subjectAmount":{minLength: 0, maxLength: 50, type: "string"}
            ,"propPreservationCaseNo":{minLength: 0, maxLength: 50, type: "string"}
            ,"appellant":{minLength: 0, maxLength: 50, type: "string"}
            ,"check2CaseNo":{minLength: 0, maxLength: 50, type: "string"}
            ,"retrialApplicant":{minLength: 0, maxLength: 50, type: "string"}
            ,"retrialCaseNo":{minLength: 0, maxLength: 50, type: "string"}
            ,"enforcementCaseNo":{minLength: 0, maxLength: 50, type: "string"}
            ,"memo":{minLength: 0, maxLength: 8, type: "string"}
            ,"isDelete":{minLength: 0, maxLength: 2, type: "string"}
            ,"updateUserName":{minLength: 0, maxLength: 64, type: "string"}
            ,"updateUser":{minLength: 0, maxLength: 64, type: "string"}
            ,"createUserName":{minLength: 0, maxLength: 64, type: "string"}
            ,"createUser":{minLength: 0, maxLength: 64, type: "string"}
            ,"tagCode":{minLength: 0, maxLength: 64, type: "string"}*/
        };

        if (!validateField(rules)) {
            thisObj.disabled=false;
            return false;
        }
        submitEasyuiForm(function(data){
            thisObj.disabled=false;
        });
    }
</script>

