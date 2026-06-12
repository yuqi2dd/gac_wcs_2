<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title>上传文件</title>
    <%@ include file="/basepage/header.jsp" %>
    <style>
        .center {
            text-align: center !important;
        }
        td,.center,.page-bar {
            padding:5px;
        }

        td {
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }

        input,select {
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
            height:28px;
            text-align:center;
            background:#ededed;
            border-top: 1px solid #d3d3d3 !important;
            overflow: hidden;
            padding: 3px;
        }

        .hideTr {
        }
    </style>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body class="easyui-layout" data-options="border:false,fit:true">
    <form name="form1" method="post" action="studyInfoList.jsp?objectName=StudyInfo&objectEvent=Update" enctype="multipart/form-data">
    <div data-options="region:'center',border:false">
    <input type="hidden" id="id" name="id" value="<c:out value="${entity.id}"/>"/>
    <table class="dataTable table-border">
        <tbody>
        <tr>
            <td class="tdTitle"><fmt:message key="study.studyInfo.fileType"/></td>
            <td><select id="fileType" name="fileType">
                <option <c:if test="${entity.fileType == 't1'}">selected</c:if> value="t1"><fmt:message key="study.studyInfo.fileType.t1"/></option>
                <option <c:if test="${entity.fileType == 't2'}">selected</c:if> value="t2"><fmt:message key="study.studyInfo.fileType.t2"/></option>
                <option <c:if test="${entity.fileType == 't3'}">selected</c:if> value="t3"><fmt:message key="study.studyInfo.fileType.t3"/></option>
                <option <c:if test="${entity.fileType == 't4'}">selected</c:if> value="t4"><fmt:message key="study.studyInfo.fileType.t4"/></option>
                <option <c:if test="${entity.fileType == 't5'}">selected</c:if> value="t5"><fmt:message key="study.studyInfo.fileType.t5"/></option>
                <option <c:if test="${entity.fileType == 't6'}">selected</c:if> value="t6"><fmt:message key="study.studyInfo.fileType.t6"/></option>
                <option <c:if test="${entity.fileType == 't7'}">selected</c:if> value="t7"><fmt:message key="study.studyInfo.fileType.t7"/></option>
            </select>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="study.studyInfo.fileAuth"/></td>
            <td>
                <div class="radio-container">
                    <input type="radio" id="fileAuth1" name="fileAuth" <c:if test="${entity.fileAuth == 1}">checked</c:if> value="1" class="radio-item"/>
                    <fmt:message key="study.studyInfo.auth.view"/>
                    <input type="radio" id="fileAuth2" name="fileAuth" <c:if test="${entity.fileAuth == 2}">checked</c:if> value="2" class="radio-item"/>
                    <fmt:message key="study.studyInfo.auth.download"/>
                </div>
            </td>
        </tr>
        <tr>
            <td class="tdTitle" ><fmt:message key="study.studyInfo.isStudy"/></td>
            <td>
                <div class="radio-container">
                    <input type="radio" id="isStudy1"  onclick="$('tr.hideTr').show()" name="isStudy" <c:if test="${entity.isStudy == '1'}">checked</c:if> value="1" class="radio-item"/><fmt:message key="study.studyInfo.yes"/>
                    <input type="radio" id="isStudy0"  onclick="$('tr.hideTr').hide()" name="isStudy" <c:if test="${empty entity.isStudy or entity.isStudy == '0'}">checked</c:if> value="0" class="radio-item"/><fmt:message key="study.studyInfo.no"/>
                </div>
            </td>
        </tr>
        <tr class="hideTr" >
            <td class="tdTitle" ><fmt:message key="study.studyInfo.studyTime"/></td>
            <td>
                <input type="number"  autocomplete="off" min="1" onkeydown="return isNumberKey(event)" id="studyTime" name="studyTime"
                       value="<c:out value="${entity.studyTime}"/>">
            </td>
        </tr>
        <tr>
            <td class="tdTitle">文件</td>
            <td><input type="file" id="file" name="file" accept=".doc,.docx,.ppt,.pdf,.txt,.xlsx,.xls,.pptx"
                       value="<c:out value="${entity.filePath}"/>"/>
            </td>
        </tr>
        </tbody>
    </table>
</div>
<!--布局一：center结束-->
<!--布局一：south开始-->
<div data-options="region:'south',border:false" class="bottom_tool">
    <button type="button" onclick="save()" class="btn"><fmt:message key="Save"/></button>
    <button type="button" onclick="closeWindow()" class="btn default"><fmt:message key="Back"/></button>
</div>
</form>
</body>
<!-- END BODY -->
</html>
<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
<script language="javascript">

    function save() {
        var rules = {
            formName: 'form1'
        }

        if (!validateField(rules)) {
            return false;
        }

        if(!$("#file").val() && !$('#id').val()) {
            $("#file").after($("<font id=\"TIP_file\" class=\"validateRed\">请选择文件</font>"));
            return;
        }else {
            $('#TIP_file').remove();
        }
        if(!validateFileSize()) {
            return;
        }
        submitEasyuiForm();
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

    function isNumberKey(evt) {
        var charCode = (evt.which) ? evt.which : event.keyCode;
        if (charCode > 31 && (charCode < 48 || charCode > 57)) {
            return false;
        }
        return true;
    }
</script>