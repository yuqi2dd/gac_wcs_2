<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ page contentType="text/html;charset=GBK" %>
<fmt:setLocale value='${sessionScope.language }'/>

<%
    String TABLE_COLOR = "blue"; // green red blue yellow purple 
%>

<script>
    var TABLE_NAME = "审批历史记录";
</script>

<style>
    .approval-actions {
        text-align: center;
        margin-bottom: 5px;
    }

    .approval-actions {
        text-align: center;
        margin: 10px 0;
    }

    .approval-actions button {
        margin: 0 5px;
    }

    .status-pending {
        color: #856404;
        background-color: #fff3cd;
        border-color: #ffeaa7;
        padding: 2px 6px;
        border-radius: 3px;
        font-size: 12px;
    }

    .status-approved {
        color: #155724;
        background-color: #d4edda;
        border-color: #c3e6cb;
        padding: 2px 6px;
        border-radius: 3px;
        font-size: 12px;
    }

    .status-rejected {
        color: #721c24;
        background-color: #f8d7da;
        border-color: #f5c6cb;
        padding: 2px 6px;
        border-radius: 3px;
        font-size: 12px;
    }
</style>

<!-- 查询条件 -->
<form action="approval_history.jsp?objectName=DesensitizationApproval&objectEvent=ApprovalHistory" method="post">
    <input type="hidden" name="objectName" value="DesensitizationApproval"/>
    <input type="hidden" name="objectEvent" value="ApprovalHistory"/>

    <table class="queryTable dataTable">
        <tbody>
        <tr>
            <td width="10%">申请用户姓名</td>
            <td width="15%">
                <input type="text" name="applyUserName" value="<c:out value="${applyUserName}"/>" style="width:150px;"
                       placeholder="请输入用户姓名"/>
            </td>
            <td width="10%">合同号</td>
            <td width="15%">
                <input type="text" name="contractNo" value="<c:out value="${contractNo}"/>" style="width:150px;"
                       placeholder="请输入合同号"/>
            </td>
            <td width="10%">审批状态</td>
            <td width="15%">
                <select name="approvalStatus" style="width:120px;">
                    <option value="">全部</option>
                    <option value="APPROVED" <c:if test="${approvalStatus == 'APPROVED'}">selected</c:if>>审批通过</option>
                    <option value="REJECTED" <c:if test="${approvalStatus == 'REJECTED'}">selected</c:if>>拒绝</option>
                </select>
                <button type="submit" class="btn btnSmall <%=TABLE_COLOR%>">查询</button>
            </td>
        </tr>
        </tbody>
    </table>
</form>

<!-- 错误信息显示 -->
<c:if test="${errorMsg != null}">
    <div class="alert alert-error">
        <button type="button" class="close" data-dismiss="alert">×</button>
        <strong>错误：</strong> <c:out value="${errorMsg}"/>
    </div>
</c:if>

<!-- 成功信息显示 -->
<c:if test="${message != null}">
    <div class="alert alert-success">
        <button type="button" class="close" data-dismiss="alert">×</button>
        <strong>成功：</strong> <c:out value="${message}"/>
    </div>
</c:if>

<!-- 操作区域 -->
<div class="approval-actions">
    <a class="btn blue"
       href="<%=basePath%>base/desensitization/approval_list.jsp?objectName=DesensitizationApproval&objectEvent=Query"><span
            class="fa-arrow-left"></span>返回审批列表</a>
</div>

<!-- 数据列表 -->
<form name="historyForm" id="historyForm">
    <table class="dataTable table-striped table-hover table-border">
        <thead>
        <tr>
            <th>申请用户ID</th>
            <th>申请用户</th>
            <th>合同号</th>
            <th>客户姓名</th>
            <th>审批状态</th>
            <th>申请时间</th>
            <th>审批人</th>
            <th>审批时间</th>
            <th>审批意见</th>
            <th>有效期起</th>
            <th>有效期止</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="approval" items="${thisObj.pager.pageData}">
            <tr>
                <td><c:out value="${approval.USER_ID}"/></td>
                <td><c:out value="${approval.USER_NAME}"/></td>
                <td><c:out value="${approval.CONTRACT_NO}"/></td>
                <td><c:out value="${approval.CUSTOMER_NAME}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${approval.APPROVAL_STATUS == 'APPROVED'}">
                            <span class="status-approved">审批通过</span>
                        </c:when>
                        <c:when test="${approval.APPROVAL_STATUS == 'REJECTED'}">
                            <span class="status-rejected">拒绝</span>
                        </c:when>
                    </c:choose>
                </td>
                <td>
                    <fmt:formatDate value="${approval.APPLY_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                </td>
                <td><c:out value="${approval.APPROVER_NAME}"/></td>
                <td>
                    <fmt:formatDate value="${approval.APPROVAL_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                </td>
                <td style="max-width: 120px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; cursor: pointer;"
                    title="<c:out value="${approval.APPROVAL_REASON}"/>"
                    onmouseover="showFullContent(this)"
                    onmouseout="hideFullContent(this)">
                    <c:out value="${approval.APPROVAL_REASON}"/>
                </td>
                <td>
                    <fmt:formatDate value="${approval.VALID_START_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                </td>
                <td>
                    <fmt:formatDate value="${approval.VALID_END_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty thisObj.pager.pageData}">
            <tr>
                <td colspan="11" style="text-align:center;color:#999;">暂无已审批记录</td>
            </tr>
        </c:if>
        </tbody>
    </table>
</form>

<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script type="text/javascript">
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
            showTimer = setTimeout(function () {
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
        hideTimer = setTimeout(function () {
            if (tooltip) {
                document.body.removeChild(tooltip);
                tooltip = null;
            }
        }, 100); // 100ms延迟隐藏
    }

    // 页面加载完成后的初始化
    $(document).ready(function () {
        // 可以在这里添加页面初始化逻辑
    });
</script>
