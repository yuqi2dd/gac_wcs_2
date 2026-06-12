<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title><fmt:message key="kcss.kcssDealer"/></title>
    <%@ include file="/basepage/header.jsp" %>
    <script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
    <link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
    <script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
    <script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
    <style>
        .center {
            text-align: center !important;
        }

        td, .center, .page-bar {
            padding: 5px;
        }

        input, select {
            min-height: 25px;
        }

        thead th {
            text-align: center !important;
        }

        .radio-container {
            display: table-cell;
            vertical-align: middle;
            height: 100%;
        }

        .radio-item {
            vertical-align: middle;
            margin: 0 2px;
            min-height: 0px;
        }
    </style>
    <script>
        var TABLE_NAME = "<fmt:message key="kcss.kcssDealer" />";
    </script>
    <script language="javascript">
        function del(id) {
            if (!confirm("<fmt:message key="isDelete"/>")) {
                window.event.returnValue = false;
                return;
            }

            var url = '<%=basePath%>base/blank.jsp?objectName=StudyInfo&objectEvent=Remove&id=' + id;
            $.ajax({
                url: url,
                type: 'POST',
                dataType: 'json',
                success: function (data) {
                    //alert(data.msg);
                    form1.submit();
                }
            });
        }

        function upload(id) {
            var url = '<%=basePath%>base/study/studyInfoEdit.jsp?objectName=StudyInfo&objectEvent=Edit';
            if (id) {
                url += '&id=' + id;
            }
            openWindow(url, 500, 300, 'studyUpload');
        }

        function reload() {
            form1.submit();
        }

        function view(id) {
            openFullWindow('<%=basePath%>base/study/studyInfoPreview.jsp?objectName=StudyPerson&objectEvent=View&onlyView=true&id=' + id);
        }

        $(function () {
            $('input').attr("autocomplete", "off")
        });

        function selectCheckBox(ischeck) {
            if (ischeck) {
                $("input[name='selectCheckbox']:not([disabled])").attr('checked', "checked");
            } else {
                $("input[name='selectCheckbox']:not([disabled])").removeAttr('checked');
            }
        }

        function selectTag(ischeck) {
            if (ischeck) {
                $("input[name='liTagCode']:not([disabled])").attr('checked', "checked");
            } else {
                $("input[name='liTagCode']:not([disabled])").removeAttr('checked');
            }
        }

        function addTag() {
            var checkboxs = $("input[name='liTagCode']:not([disabled]):checked");
            if (checkboxs.length == 0) {
                return alert("至少选择一条记录");
            }
            if (!confirm("确定诉讼标记？")) {
                return;
            }

            var ids = [];
            $.each(checkboxs, function (i, c) {
                ids.push($(c).attr("dealerId") || "");
            });


            $.ajax({
                url: '<%=basePath%>base/ajaxpage.jsp',
                type: 'post',
                dataType: 'json',
                data: {
                    objectName: 'KcssLitigation',
                    objectEvent: 'AddTag',
                    dealerIds: ids.join(",")
                },
                success: function (data) {
                    // 请求成功后的处理逻辑（如果需要）
                    if (data.success) {
                        form1.submit();
                    }
                    alert(data.msg);
                },
                error: function (xhr, status, error) {
                    // 错误处理（如果需要）
                    console.error('Error sending Kcss request:', error);
                }
            });
        }

        function batchImport() {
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

        function exportLitigation() {
            const $form = $(form1);
            $form.attr("queryAction",$form.attr("action"));
            $form.attr("action",$form.attr("actionExport"));
            form1.submit();
            $form.attr("action",$form.attr("queryAction"));
        }
    </script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<form name="form1" id="form1" action="kcssDealerList.jsp?objectName=KcssDealer&objectEvent=Query" actionExport="kcssDealerList.jsp?objectName=KcssDealer&objectEvent=ExportLitigation"
      method="post">
    <div class="page-content" style="padding:5px;">
        <!-- BEGIN portlet -->
        <div class="portlet colors">
            <div class="portlet-row">
                <!-- TASK LIST BEGIN -->

                <div class="queryarea" style="font-size:12px">
                    <table class="dataTable table-striped table-hover table-border">
                        <tr>
                            <td width="160px">
                                <label for="dealerName"><fmt:message key="kcss.kcssDealer.dealerName"/></label>
                                <input type="text" name="dealerName" id="dealerName" style="width:80px;"
                                       value="<c:out value='${dealerName }'/>" maxlength="200"/>
                            </td>
                            <td width="160px">
                                <label for="dealerCode"><fmt:message key="kcss.kcssDealer.dealerCode"/></label>
                                <input type="text" name="dealerCode" id="dealerCode" style="width:80px;"
                                       value="<c:out value='${dealerCode }'/>" maxlength="200"/>
                            </td>
                            <td width="160px">
                                <label for="hostFactoryName"><fmt:message
                                        key="kcss.kcssDealer.hostFactoryName"/></label>
                                <input type="text" name="hostFactoryName" id="hostFactoryName" style="width:80px;"
                                       value="<c:out value='${hostFactoryName }'/>" maxlength="200"/>
                            </td>
                            <td width="180px">
                                <label for="hostFactoryName"><fmt:message
                                        key="kcss.kcssDealer.groupName"/></label>
                                <input type="text" name="groupName" id="groupName" style="width:80px;"
                                       value="<c:out value='${groupName }'/>" maxlength="200"/>
                            </td>
                            <td>
                                <input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>"/>
                                <input type="button" class="btn btnSmall colors" onclick="addTag(this)"
                                       value="<fmt:message key='kcss.kcssLitigation.tagCode'/>"/>
                                <input type="button" class="btn btnSmall colors" onclick="batchImport()"
                                       value="<fmt:message key='kcss.kcssLitigation.batchImport'/>"/>
                                <input type="button" class="btn btnSmall colors" onclick="exportLitigation()"
                                       value="<fmt:message key='kcss.kcssLitigation.exportLitigation'/>"/>
                            </td>
                        </tr>
                    </table>
                </div>
            </div>
            <div class="portlet-row page-bar">
                <%@ include file="/basepage/pagination.jsp" %>
            </div>
            <table class="dataTable table-striped table-hover table-border">
                <thead class="flip-content">
                <th width="3%">
                    <input type="checkbox" class="radio-item" name="selectCheckboxAll" value="1" onclick="selectCheckBox(this.checked)">
                </th>
                <th width="5%"><fmt:message key="seq"/></th>
                <th width="15%"><fmt:message key="kcss.kcssDealer.dealerCode"/></th>
                <th><fmt:message key="kcss.kcssDealer.dealerName"/></th>
                <th width="15%"><fmt:message key="kcss.kcssDealer.hostFactoryName"/></th>
                <th width="15%"><fmt:message key="kcss.kcssDealer.groupName"/></th>
                <th width="8%" class="radio-container"><fmt:message key="kcss.kcssLitigation.tagCode"/>
                    <input type="checkbox" class="radio-item" onclick="selectTag(this.checked)">
                </th>
                <th width="8%"><fmt:message key="Operation"/></th>
                </thead>
                <tbody>
                <c:forEach var="list" items="${lists}" varStatus="status">
                    <tr>
                        <td class="center radio-container"  >
                            <input type="checkbox" name="selectCheckbox" class="radio-item" value="<c:out value="${list['dealerId']}"/>"  >
                        </td>
                        <td class="center"><c:out value="${status.count}"/></td>
                        <td><c:out value="${list['dealerCode']}"/></td>
                        <td><c:out value="${list['dealerName']}"/></td>
                        <td><c:out value="${list['hostFactoryName']}"/></td>
                        <td><c:out value="${list['groupName']}"/></td>
                        <td class="center"  >
                            <input type="checkbox" name="liTagCode"  class="radio-item" dealerId="<c:out value="${list['dealerId']}"/>"
                                <c:out value="${list['liTagCode']}"/>
                                   <c:if test="${list['liTagCode'] == 'Y'}">checked disabled liTagCode="Y" </c:if>
                            >
                        </td>
                        <td class="center">
                            <a href="javascript:openFullWindow('<%=basePath%>base/kcss/kcssAllEdit.jsp?id=<c:out value="${list['id']}"/>')"><fmt:message
                                    key="View"/><fmt:message
                                    key="Detail"/></a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <div class="portlet-row page-bar">
                <%@ include file="/basepage/pagination.jsp" %>
            </div>
        </div>
    </div>

</form>
<div style=" display: none">
    <form name="formImport" id="formImport" method="post" action="<%=basePath%>base/ajaxpage.jsp?objectName=KcssLitigation&objectEvent=BatchImport"
          enctype="multipart/form-data">
        <input type="file" onchange="fileChange(this)" id="file" name="file"
               accept="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel"
               value=""/>
    </form>
</div>
</body>
</html>