<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
    var TABLE_NAME = "导出/下载操作日志查询";
    
    function search(){
        var functionCode = $('#functionCode').val();
        var operatorId = $('#operatorId').val();
        var operationTimeStart = $('#operationTimeStart').val();
        var operationTimeEnd = $('#operationTimeEnd').val();
        
        if (operationTimeStart && operationTimeEnd && operationTimeStart > operationTimeEnd) {
            alert("操作开始日期不能大于结束日期");
            return;
        }
        
        window.location.href='exportloglist.jsp?objectName=ExportDownloadLog&objectEvent=Query'
                +'&functionCode='+functionCode
                +'&operatorId='+operatorId
                +'&operationTimeStart='+operationTimeStart
                +'&operationTimeEnd='+operationTimeEnd;
    }
    
    function reset() {
        document.getElementById("functionCode").value = "";
        document.getElementById("operatorId").value = "";
        document.getElementById("operationTimeStart").value = "<c:out value="${operationTimeStart}"/>";
        document.getElementById("operationTimeEnd").value = "<c:out value="${operationTimeEnd}"/>";
    }
</script>

<!-- 查询条件 -->
<table class="dataTable table-striped table-hover table-border" style="margin-bottom: 15px;">
    <tr>
        <td>
            <font color="#1E90FF">功能代码：</font>
            <select id='functionCode'>
                <option value=""> 全部 </option>
                <option value='AUTO_ASSIGN_LOG_EXPORT' <c:if test='${functionCode == "AUTO_ASSIGN_LOG_EXPORT"}'>selected='selected'</c:if>>自动派案记录导出</option>
            </select>
            &nbsp;&nbsp;&nbsp;&nbsp;
            <font color="#1E90FF">操作用户ID：</font>
            <input type="text" id="operatorId" name="operatorId" value="<c:out value="${operatorId}"/>" style="width:120px;"/>
            &nbsp;&nbsp;&nbsp;&nbsp;
            <font color="#1E90FF">操作时间：</font>
            <input type="text" id="operationTimeStart" name="operationTimeStart" value="<c:out value="${operationTimeStart}"/>"
                   onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
            &nbsp;&nbsp;至&nbsp;&nbsp;
            <input type="text" id="operationTimeEnd" name="operationTimeEnd" value="<c:out value="${operationTimeEnd}"/>"
                   onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
            &nbsp;&nbsp;&nbsp;&nbsp;
            <input type='button' value='查询' onclick="search()" class="btn btn-primary"/>
            &nbsp;&nbsp;
            <input type='button' value='重置' onclick="reset()" class="btn"/>
        </td>
    </tr>
</table>

<table class="dataTable table-striped table-hover table-border">
    <thead>
        <tr>
            <th>操作时间</th>
            <th>功能名称</th>
            <th>功能代码</th>
            <th>文件名</th>
            <th>操作用户</th>
            <th>岗位名称</th>
            <th>IP地址</th>
            <th>用户代理</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach var="row" items="${thisObj.pager.pageData}">
            <tr>
                <td>
                    <c:if test="${not empty row.OPERATION_TIME}">
                        <fmt:formatDate value="${row.OPERATION_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    </c:if>
                </td>
                <td><c:out value="${row.FUNCTION_NAME}"/></td>
                <td><c:out value="${row.FUNCTION_CODE}"/></td>
                <td><c:out value="${row.FILE_NAME}"/></td>
                <td><c:out value="${row.OPERATOR_NAME}"/></td>
                <td><c:out value="${row.POSITION_NAME}"/></td>
                <td><c:out value="${row.IP_ADDRESS}"/></td>
                <td style="max-width: 200px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;" 
                    title="<c:out value="${row.USER_AGENT}"/>">
                    <c:out value="${row.USER_AGENT}"/>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
