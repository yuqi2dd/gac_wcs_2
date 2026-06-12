<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title>反馈自查结果</title>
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
            border-top: 1px solid #d3d3d3;
            overflow: hidden;
            padding: 3px;
        }
    </style>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body class="easyui-layout" data-options="border:false,fit:true">
<form name="form1" method="post" action="studyInfoList.jsp?objectName=StudyFeedback&objectEvent=Update" enctype="multipart/form-data">
    <div data-options="region:'center',border:false">
        <input type="hidden" name="siId" value="<c:out value="${entity.siId}"/>"/>
        <input type="hidden" name="spId" value="<c:out value="${entity.spId}"/>"/>
        <input type="hidden" name="id" value="<c:out value="${entity.id}"/>"/>
        <div style=" display: none">
            <input type="file" onchange="fileChange(this)" id="file" name="file" accept=".doc,.docx,.ppt,.pdf,.txt,.xlsx,.xls,.pptx"
                   value="<c:out value="${entity.filePath}"/>"/>
        </div>
        <table class="dataTable table-striped table-hover table-border">
            <thead class="flip-content">
            <th width="30px"  class="center"><fmt:message key="seq"/></th>
            <th class="center"><fmt:message key="study.studyFeedback.fileTitle"/></th>
            <th width="80px"  class="center"><fmt:message key="study.studyFeedback.createTime"/></th>
            <th  width="100px">
                <a class="btn blue" href="javascript:upload()"><span class="fa-plus"></span><fmt:message key="study.studyInfo.upload"/></a>
            </th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${lists}" varStatus="status">
                <tr>
                    <td class="center"><c:out value="${status.count}"/></td>
                    <td><c:out value="${list['fileTitle']}"/>.<c:out value="${list['fileExt']}"/></td>
                    <td  class="center"><fmt:formatDate value="${list['createTime']}" pattern="yyyy-MM-dd" /></td>
                    <td class="center">
                        <a onclick="del('<c:out value="${list['id']}"/>')"
                           href="javascript:void(0)"><fmt:message
                                key="delete"/></a>
                        <a href="<%=basePath%>base/blank.jsp?objectName=StudyFeedback&objectEvent=Download&id=<c:out value="${list['id']}"/>" target="_self"><fmt:message
                                key="downLoad"  /> </a>

                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
    <!--布局一：center结束-->
    <!--布局一：south开始-->
    <div data-options="region:'south',border:false" class="bottom_tool">
        <button type="button" onclick="closeWindow()" class="btn default"><fmt:message key="CLSOUT"/></button>
    </div>
</form>
</body>
<!-- END BODY -->
</html>
<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
<script language="javascript">



    function fileChange(thisObj) {
        if($(thisObj).val()) {
            if(!validateFileSize()) {
                return;
            }
            submitEasyuiForm(function(){
                _dialogOpenerRefresh();
                window.location.href = window.location.href;
            });
        }
    }

    function upload() {
        $("#file").click();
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

    function del(id) {
        if (!confirm("<fmt:message key="isDelete"/>")) {
            window.event.returnValue = false;
            return;
        }

        var url = '<%=basePath%>base/ajaxpage.jsp?objectName=StudyFeedback&objectEvent=Remove&id=' + id;
        $.ajax({
            url : url,
            type : 'POST',
            dataType : 'json',
            success : function(data) {
                //alert(data.msg);
                _dialogOpenerRefresh();
                window.location.href = window.location.href;
            }
        });
    }
</script>