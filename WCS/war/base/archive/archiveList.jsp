<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
    String TABLE_COLOR= "blue";
%>
<%@ page contentType="text/html;charset=GBK"%>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
    var TABLE_NAME = "归档日志查询";
    
    function search(){
        var contractNo = $('#contractNo').val();
        var archiveTimeStart = $('#archiveTimeStart').val();
        var archiveTimeEnd = $('#archiveTimeEnd').val();
        var restoreTimeStart = $('#restoreTimeStart').val();
        var restoreTimeEnd = $('#restoreTimeEnd').val();
        var operationType = $('#operationType').val();
        
        // 验证时间范围
        if (archiveTimeStart && archiveTimeEnd && archiveTimeStart > archiveTimeEnd) {
            alert("归档开始时间不能大于结束时间");
            return;
        }
        
        if (restoreTimeStart && restoreTimeEnd && restoreTimeStart > restoreTimeEnd) {
            alert("恢复开始时间不能大于结束时间");
            return;
        }
        
        window.location.href='archiveList.jsp?objectName=ArchiveLog&objectEvent=Query'
                +'&contractNo='+encodeURIComponent(contractNo)
                +'&archiveTimeStart='+archiveTimeStart
                +'&archiveTimeEnd='+archiveTimeEnd
                +'&restoreTimeStart='+restoreTimeStart
                +'&restoreTimeEnd='+restoreTimeEnd
                +'&operationType='+operationType;
    }
    
    function reset() {
        document.getElementById("contractNo").value = "";
        document.getElementById("archiveTimeStart").value = "";
        document.getElementById("archiveTimeEnd").value = "";
        document.getElementById("restoreTimeStart").value = "";
        document.getElementById("restoreTimeEnd").value = "";
        document.getElementById("operationType").value = "ALL";
    }
    
    function viewDetail(caseId) {
        if (!caseId) {
            alert("案件ID不能为空");
            return;
        }
        window.open('archiveDetail.jsp?objectName=ArchiveLog&objectEvent=QueryDetail&caseId='+caseId, 
                   '_blank', 'width=1500,height=600,scrollbars=yes,resizable=yes');
    }
    
    function viewStatistics() {
        window.open('archiveStatistics.jsp?objectName=ArchiveLog&objectEvent=Statistics', 
                   '_blank', 'width=800,height=500,scrollbars=yes,resizable=yes');
    }
    
    // 格式化日期显示
    function formatDateTime(dateStr) {
        if (!dateStr) return '';
        var date = new Date(dateStr);
        return date.getFullYear() + '-' + 
               String(date.getMonth() + 1).padStart(2, '0') + '-' + 
               String(date.getDate()).padStart(2, '0') + ' ' +
               String(date.getHours()).padStart(2, '0') + ':' + 
               String(date.getMinutes()).padStart(2, '0') + ':' + 
               String(date.getSeconds()).padStart(2, '0');
    }
    
    // 状态显示格式化
    function formatStatus(status) {
        switch(status) {
            case 'SUCCESS': return '<span style="color:green;">成功</span>';
            case 'FAILED': return '<span style="color:red;">失败</span>';
            case 'PARTIAL': return '<span style="color:orange;">部分成功</span>';
            case 'RUNNING': return '<span style="color:blue;">运行中</span>';
            default: return status || '';
        }
    }
</script>

<!-- 查询条件 -->
<table class="dataTable table-border">
    <tbody>
        <tr>
            <td width="15%">合同号</td>
            <td width="35%">
                <input type="text" id="contractNo" name="contractNo" style="width:200px;"
                       value="<c:out value="${contractNo}"/>" placeholder="支持模糊查询"/>
            </td>
            <td width="15%">最后操作类型</td>
            <td width="35%">
                <select id="operationType" name="operationType" style="width:120px;">
                    <option value="ALL" <c:if test="${operationType == 'ALL' || empty operationType}">selected</c:if>>全部</option>
                    <option value="ARCHIVE" <c:if test="${operationType == 'ARCHIVE'}">selected</c:if>>归档</option>
                    <option value="RESTORE" <c:if test="${operationType == 'RESTORE'}">selected</c:if>>恢复</option>
                </select>
            </td>
        </tr>
        <tr>
            <td>归档时间</td>
            <td>
                <input type="text" class="Wdate" id="archiveTimeStart" name="archiveTimeStart" style="width:90px;"
                       value="<c:out value="${archiveTimeStart}"/>"
                       onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
                至
                <input type="text" class="Wdate" id="archiveTimeEnd" name="archiveTimeEnd" style="width:90px;"
                       value="<c:out value="${archiveTimeEnd}"/>"
                       onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
            </td>
            <td>恢复时间</td>
            <td>
                <input type="text" class="Wdate" id="restoreTimeStart" name="restoreTimeStart" style="width:90px;"
                       value="<c:out value="${restoreTimeStart}"/>"
                       onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
                至
                <input type="text" class="Wdate" id="restoreTimeEnd" name="restoreTimeEnd" style="width:90px;"
                       value="<c:out value="${restoreTimeEnd}"/>"
                       onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
            </td>
        </tr>
    </tbody>
</table>

<c:if test="${not empty errorMsg}">
<div class="alert alert-error">
    <button type="button" class="close" data-dismiss="alert">×</button>
    <strong>错误：</strong> <c:out value="${errorMsg}"/>
</div>
</c:if>

<div class="form-actions nobg fluid" style="text-align: center;">   
    <button type="button" onclick="search()" class="btn <%=TABLE_COLOR%>">查询</button>
    <button type="button" onclick="reset()" class="btn default">重置</button>
    <!-- <button type="button" onclick="viewStatistics()" class="btn purple">统计信息</button>  -->
</div>

<!-- 数据表格 -->
<table class="dataTable table-striped table-hover table-border">
    <thead>
        <tr class="<%=TABLE_COLOR%>">
            <th width="6%">合同号</th>
            <th width="10%">案件号</th>
            <th width="6%">合同ID</th>
            <th width="6%">最后操作</th>
            <th width="6%">归档状态</th>
            <th width="6%">恢复状态</th>
            <th width="10%">归档时间</th>
            <th width="10%">恢复时间</th>
            <th width="8%">恢复方式</th>
            <th width="25%">备注</th>
            <th width="6%">操作</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach items="${thisObj.pager.pageData}" var="row" varStatus="status">
            <tr>
                <td title="<c:out value="${row.CONTRACT_NO}"/>">
                    <c:out value="${row.CONTRACT_NO}"/>
                </td>
                <td title="<c:out value="${row.CASE_ID}"/>">
                    <c:out value="${row.CASE_ID}"/>
                </td>
                <td title="<c:out value="${row.CONTRACT_ID}"/>">
                    <c:out value="${row.CONTRACT_ID}"/>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${row.LAST_ARCHIVE_RESTORE_FLAG == 'ARCHIVE'}">
                            <span class="label label-primary">归档</span>
                        </c:when>
                        <c:when test="${row.LAST_ARCHIVE_RESTORE_FLAG == 'RESTORE'}">
                            <span class="label label-success">恢复</span>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${row.LAST_ARCHIVE_RESTORE_FLAG}"/>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${row.ARCHIVE_STATUS == 'SUCCESS'}">
                            <span style="color:green;">成功</span>
                        </c:when>
                        <c:when test="${row.ARCHIVE_STATUS == 'FAILED'}">
                            <span style="color:red;">失败</span>
                        </c:when>
                        <c:when test="${row.ARCHIVE_STATUS == 'PARTIAL'}">
                            <span style="color:orange;">部分成功</span>
                        </c:when>
                        <c:when test="${row.ARCHIVE_STATUS == 'RUNNING'}">
                            <span style="color:blue;">运行中</span>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${row.ARCHIVE_STATUS}"/>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${row.RESTORE_STATUS == 'SUCCESS'}">
                            <span style="color:green;">成功</span>
                        </c:when>
                        <c:when test="${row.RESTORE_STATUS == 'FAILED'}">
                            <span style="color:red;">失败</span>
                        </c:when>
                        <c:when test="${row.RESTORE_STATUS == 'PARTIAL'}">
                            <span style="color:orange;">部分成功</span>
                        </c:when>
                        <c:when test="${row.RESTORE_STATUS == 'RUNNING'}">
                            <span style="color:blue;">运行中</span>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${row.RESTORE_STATUS}"/>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:if test="${not empty row.LAST_ARCHIVE_TIME}">
                        <fmt:formatDate value="${row.LAST_ARCHIVE_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    </c:if>
                </td>
                <td>
                    <c:if test="${not empty row.LAST_RESTORE_TIME}">
                        <fmt:formatDate value="${row.LAST_RESTORE_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    </c:if>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${row.RESTORE_TYPE == 'MANUAL'}">
                            <span class="label label-warning">手工</span>
                        </c:when>
                        <c:when test="${row.RESTORE_TYPE == 'BATCH'}">
                            <span class="label label-info">批次自动</span>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${row.RESTORE_TYPE}"/>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:out value="${row.REMARK}"/>
                </td>
                <td>
                    <a href="javascript:void(0)" onclick="viewDetail('<c:out value="${row.CASE_ID}"/>')" 
                       class="btn btn-xs btn-primary" title="查看详细记录">
                        <i class="fa fa-eye"></i> 详情
                    </a>
                </td>
            </tr>
        </c:forEach>
        
        <c:if test="${empty thisObj.pager.pageData}">
            <tr>
                <td colspan="10" style="text-align:center;color:#999;padding:20px;">
                    <i class="fa fa-info-circle"></i> 暂无归档日志记录
                </td>
            </tr>
        </c:if>
    </tbody>
</table>

<%@ include file="/basepage/module/datalist_footer.jsp" %>
