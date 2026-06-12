<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ page contentType="text/html;charset=GBK" %>
<fmt:setLocale value='${sessionScope.language }'/>

<%
    String TABLE_COLOR = "blue"; // green red blue yellow purple 
%>

<script>
    var TABLE_NAME = "敏感信息审批";
</script>

<style>
    .dataTable {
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
<form name="queryForm" action="approval_list.jsp?objectName=DesensitizationApproval&objectEvent=Query" method="post">
    <table class="dataTable table-border">
        <tbody>
        <tr>
            <td width="10%">申请用户ID</td>
            <td width="15%">
                <input type="text" name="applyUserId" value="<c:out value="${applyUserId}"/>" style="width:150px;"
                       placeholder="请输入用户ID"/>
            </td>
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
            <td width="15%" colspan="2">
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
    <a class="btn green"
       href="<%=basePath%>base/desensitization/approval_history.jsp?objectName=DesensitizationApproval&objectEvent=ApprovalHistory"><span
            class="fa-list"></span>审批历史</a>

    <button type="button" onclick="selectAll()" class="btn btnSmall default">全部选择</button>
    <button type="button" onclick="selectNone()" class="btn btnSmall default">取消全部</button>
    <button type="button" onclick="batchApprove()" class="btn btnSmall green">批量通过</button>
    <button type="button" onclick="batchReject()" class="btn btnSmall red">批量拒绝</button>
</div>

<!-- 数据列表 -->
<form name="approvalForm" id="approvalForm">
    <table class="dataTable table-striped table-hover table-border">
        <thead>
        <tr>
            <th style="text-align: center;">
                <input type="checkbox" id="checkAll" onchange="toggleSelectAll(this)"/>
            </th>
            <th width="10%">申请用户ID</th>
            <th width="15%">申请用户</th>
            <th width="15%">合同号</th>
            <th width="15%">客户姓名</th>
            <th width="10%">审批状态</th>
            <th width="15%">申请时间</th>
            <th width="15%">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="approval" items="${thisObj.pager.pageData}">
            <tr>
                <td align="center">
                    <input type="checkbox" name="selectedIds" value="<c:out value="${approval.ID}"/>"/>
                </td>
                <td><c:out value="${approval.USER_ID}"/></td>
                <td><c:out value="${approval.USER_NAME}"/></td>
                <td><c:out value="${approval.CONTRACT_NO}"/></td>
                <td><c:out value="${approval.CUSTOMER_NAME}"/></td>
                <td>
                    <span class="status-pending">待审批</span>
                </td>
                <td>
                    <fmt:formatDate value="${approval.APPLY_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/>
                </td>
                <td>
                    <button type="button" onclick="singleApprove('<c:out value="${approval.ID}"/>')"
                            class="btn btn-mini green">通过
                    </button>
                    <button type="button" onclick="singleReject('<c:out value="${approval.ID}"/>')"
                            class="btn btn-mini red">拒绝
                    </button>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty thisObj.pager.pageData}">
            <tr>
                <td colspan="8" style="text-align:center;color:#999;">暂无待审批列表</td>
            </tr>
        </c:if>
        </tbody>
    </table>
</form>

<!-- 审批理由弹窗 -->
<div id="reasonModal" style="
    display: none;
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    z-index: 1001;
">
    <div style="
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        background: white;
        padding: 20px;
        border-radius: 8px;
        width: 400px;
    ">
        <h4 id="reasonModalTitle">审批意见</h4>
        <div style="margin: 15px 0;">
            <label>审批意见：</label>
            <textarea id="approvalReason" style="width: 100%; height: 80px; padding: 5px;"
                      placeholder="请输入审批意见（可选）"></textarea>
        </div>
        <div style="margin: 20px 0; text-align: right;">
            <button onclick="confirmApproval()" style="
                background: #007bff;
                color: white;
                border: none;
                padding: 8px 16px;
                border-radius: 4px;
                margin-right: 10px;
                cursor: pointer;
            ">确定
            </button>
            <button onclick="closeReasonModal()" style="
                background: #6c757d;
                color: white;
                border: none;
                padding: 8px 16px;
                border-radius: 4px;
                cursor: pointer;
            ">取消
            </button>
        </div>
    </div>
</div>


<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script type="text/javascript">
    var currentApprovalAction = '';
    var currentApprovalIds = '';

    // 全选/全不选
    function toggleSelectAll(checkbox) {
        var checkboxes = document.getElementsByName('selectedIds');
        for (var i = 0; i < checkboxes.length; i++) {
            checkboxes[i].checked = checkbox.checked;
        }
    }

    // 全部选择
    function selectAll() {
        var checkboxes = document.getElementsByName('selectedIds');
        var checkAll = document.getElementById('checkAll');
        for (var i = 0; i < checkboxes.length; i++) {
            checkboxes[i].checked = true;
        }
        if (checkAll) checkAll.checked = true;
    }

    // 取消全部
    function selectNone() {
        var checkboxes = document.getElementsByName('selectedIds');
        var checkAll = document.getElementById('checkAll');
        for (var i = 0; i < checkboxes.length; i++) {
            checkboxes[i].checked = false;
        }
        if (checkAll) checkAll.checked = false;
    }

    // 获取选中的ID
    function getSelectedIds() {
        var checkboxes = document.getElementsByName('selectedIds');
        var selectedIds = [];
        for (var i = 0; i < checkboxes.length; i++) {
            if (checkboxes[i].checked) {
                selectedIds.push(checkboxes[i].value);
            }
        }
        return selectedIds;
    }

    // 审批操作通用核心函数
    function showApprovalModal(action, title, approvalIds) {
        currentApprovalAction = action;
        currentApprovalIds = approvalIds;

        document.getElementById('reasonModalTitle').innerHTML = title;
        document.getElementById('approvalReason').value = '';
        document.getElementById('reasonModal').style.display = 'block';
    }

    // 批量审批操作
    function batchApproval(action, title) {
        var selectedIds = getSelectedIds();
        if (selectedIds.length === 0) {
            alert('请先选择要审批的记录');
            return;
        }
        showApprovalModal(action, title, selectedIds.join(','));
    }

    // 批量通过
    function batchApprove() {
        batchApproval('APPROVED', '批量通过审批');
    }

    // 批量拒绝
    function batchReject() {
        batchApproval('REJECTED', '批量拒绝审批');
    }

    // 单个通过
    function singleApprove(approvalId) {
        showApprovalModal('APPROVED', '审批通过', approvalId);
    }

    // 单个拒绝
    function singleReject(approvalId) {
        showApprovalModal('REJECTED', '拒绝审批', approvalId);
    }

    // 确认审批
    function confirmApproval() {
        var reason = document.getElementById('approvalReason').value;

        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'DesensitizationApproval',
                objectEvent: 'BatchApprove',
                approvalIds: currentApprovalIds,
                approvalAction: currentApprovalAction,
                approvalReason: reason
            },
            success: function (result) {
                result = result.replace(/\r\n/g, '');
                if (result.indexOf('成功') >= 0) {
                    alert(result);
                    window.location.reload();
                } else {
                    alert('审批失败：' + result);
                }
            },
            error: function () {
                alert('审批失败，请稍后再试');
            }
        });

        closeReasonModal();
    }

    // 关闭审批理由弹窗
    function closeReasonModal() {
        document.getElementById('reasonModal').style.display = 'none';
    }


    // 页面加载完成后的初始化
    $(document).ready(function () {
        // 可以在这里添加页面初始化逻辑
    });
</script>
