<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title>导出</title>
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
        <table class="dataTable table-striped table-hover table-border">
            <thead class="flip-content">
            <th width="10px"  class="center radio-container"><input  class="radio-item" type="checkbox" onclick="selectAll(this.checked)"></th>
            <th width="30px"  class="center"><fmt:message key="seq"/></th>
            <th class="center"><fmt:message key="kcss.kcssFiles.fileTitle"/></th>
            <th  width="50px">
                <fmt:message key="Operation"/>
            </th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${lists}" varStatus="status">
                <tr>
                    <td class="center radio-container"><input class="radio-item" type="checkbox" name="checkbox" data-id="<c:out value="${list.id}"/>" ></td>
                    <td class="center"><c:out value="${status.count}"/></td>
                    <td><c:out value="${list['name']}"/></td>
                    <td class="center">
                        <a href="<%=basePath%>base/blank.jsp?objectName=KcssDealer&objectEvent=DoExportTemplate&dealerIds=<c:out value="${param.id}"/>&templateIds=<c:out value="${list['id']}"/>" target="_self"><fmt:message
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
        <button type="button" onclick="exportTemplates()" class="btn">导出</button>
        <button type="button" onclick="closeWindow()" class="btn default"><fmt:message key="Back"/></button>
    </div>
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
        };

        if (!validateField(rules)) {
            return false;
        }

        submitEasyuiForm();
    }

    function selectAll(ischeck) {
        if (ischeck) {
            $("input[name='checkbox']").attr('checked', "checked");
        } else {
            $("input[name='checkbox']").removeAttr('checked');
        }
    }


    function exportTemplates() {
        var checkboxs = $("input[name='checkbox']:checked");
        if (checkboxs.length == 0) {
            return alert("至少选择一条记录");
        }

        var ids = [];
        $.each(checkboxs, function (i, c) {
            ids.push($(c).attr("data-id") || "");
        });
        var  url = '<%=basePath%>base/blank.jsp?objectName=KcssDealer&objectEvent=DoExportTemplate&dealerIds=<c:out value="${param.id}"/>';
        url += '&templateIds=' + ids.join(",")
        window.open(url,'_self');
    }
</script>


</script>