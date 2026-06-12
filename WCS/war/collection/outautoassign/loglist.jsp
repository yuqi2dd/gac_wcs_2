<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
    var TABLE_NAME = "自动派案记录查询";
    
    function search(){
        var assignDateStart = $('#assignDateStart').val();
        var assignDateEnd = $('#assignDateEnd').val();
        var isSuccess = $('#isSuccess').val();
        
        if (assignDateStart && assignDateEnd && assignDateStart > assignDateEnd) {
            alert("派案开始日期不能大于结束日期");
            return;
        }
        
        window.location.href='loglist.jsp?objectName=OutAutoAssignLog&objectEvent=Query'
                +'&assignDateStart='+assignDateStart
                +'&assignDateEnd='+assignDateEnd
                +'&isSuccess='+isSuccess;
    }
    
    function exportData() {
        var assignDateStart = $('#assignDateStart').val();
        var assignDateEnd = $('#assignDateEnd').val();
        var isSuccess = $('#isSuccess').val();
        
        if (assignDateStart && assignDateEnd && assignDateStart > assignDateEnd) {
            alert("派案开始日期不能大于结束日期");
            return;
        }
        
        window.open('<%=basePath%>base/blank.jsp?objectName=OutAutoAssignLog&objectEvent=Export'
                +'&assignDateStart='+assignDateStart
                +'&assignDateEnd='+assignDateEnd
                +'&isSuccess='+isSuccess, '_blank');
    }
    
    function reset() {
        document.getElementById("assignDateStart").value = "<c:out value="${assignDateStart}"/>";
        document.getElementById("assignDateEnd").value = "<c:out value="${assignDateEnd}"/>";
        document.getElementById("isSuccess").value = "";
    }
    
    // 失败原因悬停显示完整内容
    var tooltip = null;
    var showTimer = null;
    var hideTimer = null;
    var currentElement = null;
    
    function showFullContent(element) {
        // 清除隐藏定时器
        if (hideTimer) {
            clearTimeout(hideTimer);
            hideTimer = null;
        }
        
        // 如果已经有tooltip显示且是同一个元素，不重复创建
        if (tooltip && currentElement === element) {
            return;
        }
        
        // 清除之前的显示定时器
        if (showTimer) {
            clearTimeout(showTimer);
        }
        
        currentElement = element;
        var fullText = element.getAttribute('title');
        
        if (fullText && fullText.trim() !== '' && element.scrollWidth > element.clientWidth) {
            // 延迟显示，避免快速移动鼠标时的闪烁
            showTimer = setTimeout(function() {
                // 先清除现有的tooltip
                if (tooltip) {
                    document.body.removeChild(tooltip);
                    tooltip = null;
                }
                
                // 创建浮动提示框
                tooltip = document.createElement('div');
                tooltip.innerHTML = fullText;
                tooltip.style.position = 'absolute';
                tooltip.style.backgroundColor = '#ffffcc';
                tooltip.style.border = '1px solid #999';
                tooltip.style.borderRadius = '4px';
                tooltip.style.padding = '8px 12px';
                tooltip.style.maxWidth = '300px';
                tooltip.style.wordWrap = 'break-word';
                tooltip.style.whiteSpace = 'normal';
                tooltip.style.zIndex = '9999';
                tooltip.style.fontSize = '12px';
                tooltip.style.lineHeight = '1.4';
                tooltip.style.boxShadow = '0 4px 8px rgba(0,0,0,0.2)';
                tooltip.style.color = '#333';
                tooltip.style.pointerEvents = 'none'; // 避免tooltip阻挡鼠标事件
                
                // 计算位置
                var rect = element.getBoundingClientRect();
                var scrollTop = window.pageYOffset || document.documentElement.scrollTop;
                var scrollLeft = window.pageXOffset || document.documentElement.scrollLeft;
                
                tooltip.style.left = (rect.left + scrollLeft + 10) + 'px';
                tooltip.style.top = (rect.top + scrollTop - 10) + 'px';
                
                // 添加到页面
                document.body.appendChild(tooltip);
                
                // 调整位置，避免超出屏幕
                var tooltipRect = tooltip.getBoundingClientRect();
                if (tooltipRect.right > window.innerWidth) {
                    tooltip.style.left = (rect.right + scrollLeft - tooltipRect.width - 10) + 'px';
                }
                if (tooltipRect.top < 0) {
                    tooltip.style.top = (rect.bottom + scrollTop + 10) + 'px';
                }
            }, 200); // 200ms延迟显示
        }
    }
    
    function hideFullContent(element) {
        // 清除显示定时器
        if (showTimer) {
            clearTimeout(showTimer);
            showTimer = null;
        }
        
        currentElement = null;
        
        // 延迟隐藏，避免鼠标快速移动时的闪烁
        hideTimer = setTimeout(function() {
            if (tooltip) {
                document.body.removeChild(tooltip);
                tooltip = null;
            }
        }, 100); // 100ms延迟隐藏
    }
</script>
<!-- 查询条件 -->
<table class="dataTable table-striped table-hover table-border" style="margin-bottom: 15px;">
    <tr>
        <td>
            <font color="#1E90FF">派案日期：</font>
            <input type="text" id="assignDateStart" name="assignDateStart" value="<c:out value="${assignDateStart}"/>"
                   onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
            &nbsp;&nbsp;至&nbsp;&nbsp;
            <input type="text" id="assignDateEnd" name="assignDateEnd" value="<c:out value="${assignDateEnd}"/>"
                   onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" style="width:120px;"/>
            &nbsp;&nbsp;&nbsp;&nbsp;
            是否成功：
            <select id='isSuccess'>
                <option value=""> 全部 </option>
                <option value='1' <c:if test='${isSuccess == "1"}'>selected='selected'</c:if>>成功</option>
                <option value='0' <c:if test='${isSuccess == "0"}'>selected='selected'</c:if>>失败</option>
            </select>
            &nbsp;&nbsp;&nbsp;&nbsp;
            <input type='button' value='查询' onclick="search()" class="btn btn-primary"/>
            &nbsp;&nbsp;
            <input type='button' value='重置' onclick="reset()" class="btn"/>
            &nbsp;&nbsp;
            <input type='button' value='导出' onclick="exportData()" class="btn btn-success"/>
        </td>
    </tr>
</table>

<table class="dataTable table-striped table-hover table-border">
    <thead>
        <tr>
            <th>委案日期</th>
            <th>合同号</th>
            <th>逾期天数</th>
            <th>BR号</th>
            <th>省份</th>
            <th>外包类型</th>
            <th>外包金额</th>
            <th>岗位ID</th>
            <th>OCA公司名称</th>
            <th>手别</th>
            <th>命中层级</th>
            <th>命中描述</th>
            <th>是否成功</th>
            <th>失败原因</th>
            <th>退案日期</th>
            <th>派案人</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach var="row" items="${thisObj.pager.pageData}">
            <tr>
                <td>
                    <c:if test="${not empty row.ASSIGN_DATE}">
                        <fmt:formatDate value="${row.ASSIGN_DATE}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    </c:if>
                </td>
                <td><c:out value="${row.CONTRACT_NO}"/></td>
                <td style="text-align:center;"><c:out value="${row.OVERDUE_DD}"/></td>
                <td><c:out value="${row.PROPOSAL_NBR}"/></td>
                <td><c:out value="${row.STATE_NME}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${row.PLAC_TYPE == 'O'}">逾期外包</c:when>
                        <c:when test="${row.PLAC_TYPE == 'A'}">全额外包</c:when>
                        <c:when test="${row.PLAC_TYPE == 'C'}">部分外包</c:when>
                        <c:otherwise><c:out value="${row.PLAC_TYPE}"/></c:otherwise>
                    </c:choose>
                </td>
                <td style="text-align:right;">
                    <c:if test="${not empty row.PLAC_AMOUNT}">
                        <fmt:formatNumber value="${row.PLAC_AMOUNT}" pattern="#,##0.00"/>
                    </c:if>
                </td>
                <td><c:out value="${row.POSITION_ID}"/></td>
                <td style="max-width: 120px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; cursor: pointer;"
                    title="<c:out value="${row.AGENT_NAME}"/>" 
                    onmouseover="showFullContent(this)" 
                    onmouseout="hideFullContent(this)">
                    <c:out value="${row.AGENT_NAME}"/>
                </td>
                <td><c:out value="${row.HAND}"/></td>
                <td style="text-align:center;"><c:out value="${row.HIT_LEVEL}"/></td>
                <td style="max-width: 180px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; cursor: pointer;"
                    title="<c:out value="${row.REMARK}"/>"
                    onmouseover="showFullContent(this)"
                    onmouseout="hideFullContent(this)">
                    <c:out value="${row.REMARK}"/>
                </td>
                <td style="text-align:center;">
                    <c:choose>
                        <c:when test="${row.IS_SUCCESS == '1'}">
                            <span style="color:green;">成功</span>
                        </c:when>
                        <c:when test="${row.IS_SUCCESS == '0'}">
                            <span style="color:red;">失败</span>
                        </c:when>
                        <c:otherwise><c:out value="${row.IS_SUCCESS}"/></c:otherwise>
                    </c:choose>
                </td>
                <td style="max-width: 120px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; cursor: pointer;"
                    title="<c:out value="${row.FAIL_REASON}"/>" 
                    onmouseover="showFullContent(this)" 
                    onmouseout="hideFullContent(this)">
                    <c:out value="${row.FAIL_REASON}"/>
                </td>
                <td>
                    <c:if test="${not empty row.DUE_DATE}">
                        <fmt:formatDate value="${row.DUE_DATE}" pattern="yyyy-MM-dd"/>
                    </c:if>
                </td>
                <td><c:out value="${row.ASSIGN_PERSON}"/></td>
            </tr>
        </c:forEach>
    </tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
