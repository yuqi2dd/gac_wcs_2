<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
    String TABLE_COLOR = "blue";
%>
<script>
    var TABLE_NAME = "归档详细记录";

    function search() {
        var caseId = $('#caseId').val();
        var tableName = $('#tableName').val();
        var batchId = $('#batchId').val();

        window.location.href = 'archiveDetail.jsp?objectName=ArchiveLog&objectEvent=QueryDetail'
                + '&caseId=' + encodeURIComponent(caseId)
                + '&tableName=' + encodeURIComponent(tableName)
                + '&batchId=' + encodeURIComponent(batchId);
    }

    function resetQuery() {
        document.getElementById("tableName").value = "";
        document.getElementById("batchId").value = "";
    }
</script>

<!-- 查询条件 -->
<table class="dataTable table-border">
    <tbody>
        <tr>
            <td width="12%">表名</td>
            <td width="38%">
                <input type="text" id="tableName" name="tableName" style="width:220px;"
                       value="<c:out value="${tableName}"/>" placeholder="精确匹配"/>
            </td>
            <td width="12%">批次ID</td>
            <td width="38%">
                <input type="text" id="batchId" name="batchId" style="width:220px;"
                       value="<c:out value="${batchId}"/>" placeholder="精确匹配"/>
                <input type="hidden" id="caseId" name="caseId" value="<c:out value="${caseId}"/>"/>
            </td>
        </tr>
    </tbody>
</table>

<div class="form-actions nobg fluid" style="text-align: center;">
    <button type="button" onclick="search()" class="btn <%=TABLE_COLOR%>">查询</button>
    <button type="button" onclick="resetQuery()" class="btn default">重置</button>
</div>

<table class="dataTable table-striped table-hover table-border">
    <thead>
        <tr class="<%=TABLE_COLOR%>">
            <th width="4%">序号</th>
            <th width="8%">合同号</th>
            <th width="8%">合同ID</th>
            <th width="8%">操作类型</th>
            <th width="14%">操作时间</th>
            <th width="10%">表名</th>
            <th width="6%">记录数量</th>
            <th width="6%">恢复类型</th>
            <th width="12%">批次ID</th>
            <th width="24%">备注</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach items="${thisObj.pager.pageData}" var="row" varStatus="status">
            <tr>
                <td class="text-center">
                    <c:out value="${status.index + 1}"/>
                </td>
                <td title="<c:out value="${row.CONTRACT_NO}"/>">
                    <c:out value="${row.CONTRACT_NO}"/>
                </td>
                <td title="<c:out value="${row.CONTRACT_ID}"/>">
                    <c:out value="${row.CONTRACT_ID}"/>
                </td>
                <td class="text-center">
                    <c:choose>
                        <c:when test="${row.ARCHIVE_RESTORE_FLAG == 'ARCHIVE'}">
                            <span class="label label-primary">归档</span>
                        </c:when>
                        <c:when test="${row.ARCHIVE_RESTORE_FLAG == 'RESTORE'}">
                            <span class="label label-success">恢复</span>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${row.ARCHIVE_RESTORE_FLAG}"/>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:if test="${not empty row.ARCHIVE_RESTORE_DATE}">
                        <fmt:formatDate value="${row.ARCHIVE_RESTORE_DATE}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    </c:if>
                </td>
                <td title="<c:out value="${row.TABLE_NAME}"/>">
                    <c:out value="${row.TABLE_NAME}"/>
                </td>
                <td class="text-right">
                    <c:out value="${row.ARCHIVE_RESTORE_RECORD_COUNT}"/>
                </td>
                <td class="text-center">
                    <c:choose>
                        <c:when test="${row.RESTORE_TYPE == 'MANUAL'}">
                            <span class="label label-warning">手工</span>
                        </c:when>
                        <c:when test="${row.RESTORE_TYPE == 'BATCH'}">
                            <span class="label label-info">批次</span>
                        </c:when>
                        <c:when test="${not empty row.RESTORE_TYPE}">
                            <c:out value="${row.RESTORE_TYPE}"/>
                        </c:when>
                        <c:otherwise>-</c:otherwise>
                    </c:choose>
                </td>
                <td title="<c:out value="${row.BATCH_ID}"/>">
                    <c:out value="${row.BATCH_ID}"/>
                </td>
                <td title="<c:out value="${row.REMARK}"/>">
                    <c:out value="${row.REMARK}"/>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>


<%@ include file="/basepage/module/datalist_footer.jsp" %>
