<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
    String TABLE_COLOR = "purple"; //green red blue yellow purple
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
    var TABLE_NAME = "归档统计信息";
    
    function closeWindow() {
        window.close();
    }
    
    function refreshStatistics() {
        window.location.reload();
    }
    
    // 计算百分比
    function calculatePercent(part, total) {
        if (total == 0) return 0;
        return Math.round((part / total) * 100);
    }
</script>

<!-- 统计信息头部 -->
<table class="dataTable table-border">
    <tbody>
        <tr>
            <td width="20%">统计时间</td>
            <td width="30%"><fmt:formatDate value="${now}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
            <td width="20%">数据来源</td>
            <td width="30%">归档系统数据库</td>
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
    <button type="button" onclick="refreshStatistics()" class="btn <%=TABLE_COLOR%>">刷新</button>
    <button type="button" onclick="closeWindow()" class="btn default">关闭</button>                              
</div>

<!-- 总体统计信息 -->
<c:if test="${empty errorMsg and not empty statistics}">
<table class="dataTable table-border">
    <tbody>
        <tr>
            <td width="20%" style="text-align:center;">
                <strong style="color:#337ab7;font-size:20px;"><c:out value="${statistics.TOTAL_CASES}"/></strong><br/>
                <span style="color:#666;font-size:12px;">总案件数</span>
            </td>
            <td width="20%" style="text-align:center;">
                <strong style="color:#5bc0de;font-size:20px;"><c:out value="${statistics.ARCHIVED_CASES}"/></strong><br/>
                <span style="color:#666;font-size:12px;">已归档案件</span><br/>
                <c:set var="archivePercent" value="${statistics.TOTAL_CASES > 0 ? (statistics.ARCHIVED_CASES * 100 / statistics.TOTAL_CASES) : 0}"/>
                <span style="color:#999;font-size:11px;">(<fmt:formatNumber value="${archivePercent}" pattern="#.#"/>%)</span>
            </td>
            <td width="20%" style="text-align:center;">
                <strong style="color:#5cb85c;font-size:20px;"><c:out value="${statistics.RESTORED_CASES}"/></strong><br/>
                <span style="color:#666;font-size:12px;">已恢复案件</span><br/>
                <c:set var="restorePercent" value="${statistics.TOTAL_CASES > 0 ? (statistics.RESTORED_CASES * 100 / statistics.TOTAL_CASES) : 0}"/>
                <span style="color:#999;font-size:11px;">(<fmt:formatNumber value="${restorePercent}" pattern="#.#"/>%)</span>
            </td>
            <td width="20%" style="text-align:center;">
                <strong style="color:#f0ad4e;font-size:20px;"><c:out value="${statistics.SUCCESS_ARCHIVE_CASES}"/></strong><br/>
                <span style="color:#666;font-size:12px;">归档成功案件</span><br/>
                <c:set var="archiveSuccessPercent" value="${statistics.ARCHIVED_CASES > 0 ? (statistics.SUCCESS_ARCHIVE_CASES * 100 / statistics.ARCHIVED_CASES) : 0}"/>
                <span style="color:#999;font-size:11px;">成功率: <fmt:formatNumber value="${archiveSuccessPercent}" pattern="#.#"/>%</span>
            </td>
            <td width="20%" style="text-align:center;">
                <strong style="color:#d9534f;font-size:20px;"><c:out value="${statistics.SUCCESS_RESTORE_CASES}"/></strong><br/>
                <span style="color:#666;font-size:12px;">恢复成功案件</span><br/>
                <c:set var="restoreSuccessPercent" value="${statistics.RESTORED_CASES > 0 ? (statistics.SUCCESS_RESTORE_CASES * 100 / statistics.RESTORED_CASES) : 0}"/>
                <span style="color:#999;font-size:11px;">成功率: <fmt:formatNumber value="${restoreSuccessPercent}" pattern="#.#"/>%</span>
            </td>
        </tr>
    </tbody>
</table>

<!-- 最近7天操作趋势 -->
<table class="dataTable table-striped table-hover table-border">
    <thead>
        <tr class="<%=TABLE_COLOR%>">
            <th width="20%">日期</th>
            <th width="20%">操作类型</th>
            <th width="20%">操作次数</th>
            <th width="20%">恢复方式</th>
            <th width="20%">操作量分布</th>
        </tr>
    </thead>
    <tbody>
        <c:choose>
            <c:when test="${not empty recentOperations}">
                <c:set var="maxCount" value="0"/>
                <c:forEach items="${recentOperations}" var="row">
                    <c:if test="${row.OPERATION_COUNT > maxCount}">
                        <c:set var="maxCount" value="${row.OPERATION_COUNT}"/>
                    </c:if>
                </c:forEach>
                
                <c:forEach items="${recentOperations}" var="row" varStatus="status">
                    <tr>
                        <td><c:out value="${row.OPERATION_DATE}"/></td>
                        <td>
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
                            <span class="badge badge-info"><c:out value="${row.OPERATION_COUNT}"/></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${row.RESTORE_TYPE == 'MANUAL'}">
                                    <span class="label label-warning">手工</span>
                                </c:when>
                                <c:when test="${row.RESTORE_TYPE == 'BATCH'}">
                                    <span class="label label-info">批次</span>
                                </c:when>
                                <c:otherwise>
                                    <c:out value="${row.RESTORE_TYPE}"/>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:set var="barWidth" value="${maxCount > 0 ? (row.OPERATION_COUNT * 100 / maxCount) : 0}"/>
                            <div class="progress" style="margin-bottom: 0;">
                                <div class="progress-bar 
                                    <c:choose>
                                        <c:when test="${row.ARCHIVE_RESTORE_FLAG == 'ARCHIVE'}">progress-bar-primary</c:when>
                                        <c:when test="${row.ARCHIVE_RESTORE_FLAG == 'RESTORE'}">progress-bar-success</c:when>
                                        <c:otherwise>progress-bar-info</c:otherwise>
                                    </c:choose>" 
                                    style="width: <fmt:formatNumber value="${barWidth}" pattern="#.#"/>%">
                                    <fmt:formatNumber value="${barWidth}" pattern="#.#"/>%
                                </div>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <tr>
                    <td colspan="5" style="text-align:center;color:#999;padding:20px;">
                        <i class="fa fa-info-circle"></i> 最近7天内无归档/恢复操作记录
                    </td>
                </tr>
            </c:otherwise>
        </c:choose>
    </tbody>
</table>

<!-- 系统建议 -->
<table class="dataTable table-border">
    <tbody>
        <tr>
            <td width="50%">
                <strong>系统健康度：</strong><br/>
                <c:choose>
                    <c:when test="${statistics.SUCCESS_ARCHIVE_CASES >= statistics.ARCHIVED_CASES * 0.95}">
                        <span style="color:green;">? 归档成功率良好 (≥95%)</span><br/>
                    </c:when>
                    <c:when test="${statistics.SUCCESS_ARCHIVE_CASES >= statistics.ARCHIVED_CASES * 0.90}">
                        <span style="color:orange;">? 归档成功率一般 (90-95%)</span><br/>
                    </c:when>
                    <c:otherwise>
                        <span style="color:red;">? 归档成功率偏低 (<90%)</span><br/>
                    </c:otherwise>
                </c:choose>
                <c:choose>
                    <c:when test="${statistics.SUCCESS_RESTORE_CASES >= statistics.RESTORED_CASES * 0.95}">
                        <span style="color:green;">? 恢复成功率良好 (≥95%)</span>
                    </c:when>
                    <c:when test="${statistics.SUCCESS_RESTORE_CASES >= statistics.RESTORED_CASES * 0.90}">
                        <span style="color:orange;">? 恢复成功率一般 (90-95%)</span>
                    </c:when>
                    <c:otherwise>
                        <span style="color:red;">? 恢复成功率偏低 (<90%)</span>
                    </c:otherwise>
                </c:choose>
            </td>
            <td width="50%">
                <strong>维护建议：</strong><br/>
                <c:if test="${statistics.TOTAL_CASES > 10000}">
                    <span style="color:#666;">? 案件数量较多，建议定期清理历史数据</span><br/>
                </c:if>
                <c:if test="${statistics.ARCHIVED_CASES < statistics.TOTAL_CASES * 0.1}">
                    <span style="color:#666;">? 归档比例较低，建议制定归档策略</span><br/>
                </c:if>
                <c:if test="${statistics.RESTORED_CASES > statistics.ARCHIVED_CASES * 0.5}">
                    <span style="color:#666;">? 恢复比例较高，建议检查归档策略</span><br/>
                </c:if>
                <span style="color:#666;">? 建议定期查看系统运行日志</span>
            </td>
        </tr>
    </tbody>
</table>
</c:if>


<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
