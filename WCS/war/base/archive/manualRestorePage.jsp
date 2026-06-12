<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
    String TABLE_COLOR= "blue";
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
    var TABLE_NAME = "手工归档与恢复";
    
    var isSubmitting = false;

    function setActionButtonsState(disabled, activeLabel) {
        var restoreBtn = document.getElementById('restoreBtn');
        var archiveBtn = document.getElementById('archiveBtn');
        if (restoreBtn) {
            restoreBtn.disabled = disabled;
            restoreBtn.innerHTML = disabled && activeLabel ? activeLabel : '执行恢复';
        }
        if (archiveBtn) {
            archiveBtn.disabled = disabled;
            archiveBtn.innerHTML = disabled && activeLabel ? activeLabel : '执行归档';
        }
    }

    function manualRestore() {
        if (isSubmitting) {
            return;
        }
        var caseId = document.getElementById('caseId').value;
        
        // 参数验证
        if (!caseId || caseId.trim() === '') {
            alert("请输入案件ID");
            return;
        }
        
        if (confirm("确认执行手工恢复吗？\n将执行WCS库数据恢复和中间库BP表同步。")) {
            isSubmitting = true;
            setActionButtonsState(true, '恢复中...');
            document.getElementById('form1').action = 'manualRestorePage.jsp?objectName=ArchiveRestore&objectEvent=ManualFullRestore';
            document.getElementById('form1').submit();
        }
    }
    
    function manualArchive() {
        if (isSubmitting) {
            return;
        }
        var caseId = document.getElementById('caseId').value;
        
        // 参数验证
        if (!caseId || caseId.trim() === '') {
            alert("请输入案件ID");
            return;
        }
        
        if (confirm("确认执行手工归档吗？\n将执行WCS库数据归档到归档库。")) {
            isSubmitting = true;
            setActionButtonsState(true, '归档中...');
            document.getElementById('form1').action = 'manualRestorePage.jsp?objectName=ArchiveRestore&objectEvent=ManualArchive';
            document.getElementById('form1').submit();
        }
    }
    
    function reset() {
        document.getElementById('caseId').value = '';
    }
    
    function viewArchiveLog() {
        window.open('archiveList.jsp?objectName=ArchiveLog&objectEvent=Query', '_blank');
    }

    // 页面加载/返回时恢复按钮状态
    window.onpageshow = function() {
        isSubmitting = false;
        setActionButtonsState(false);
    };
</script>

<!-- 操作表单 -->
<form name="form1" id="form1" action="manualRestorePage.jsp?objectName=ArchiveRestore&objectEvent=ManualFullRestore" method="post">

<table class="dataTable table-border">
    <tbody>
        <tr>
            <td width="20%"><span style="color:red;font-size:12px;">*</span>案件ID</td>
            <td>
                <input type="text" id="caseId" name="caseId" style="width:300px;"
                       placeholder="请输入案件ID"/>
                <br/>
                <span style="color:#999;font-size:12px;">请输入需要恢复的案件ID，系统会自动执行WCS库数据恢复和中间库BP表同步</span>
            </td>
        </tr>
        <tr>
            <td>恢复说明</td>
            <td>
                    1. WCS库数据恢复：将归档库中的数据恢复到WCS生产库<br/>
                    2. 中间库BP表同步：同步指定合同对应的7张BP表数据<br/>
                    3. 恢复操作不可逆，请谨慎操作
            </td>
        </tr>
        <tr>
            <td>归档说明</td>
            <td>
                    1. WCS库数据归档：将WCS生产库中的数据归档到归档库<br/>
                    2. 归档操作不可逆，请谨慎操作<br/>
                    3. 归档完成后可在归档日志中查看记录
            </td>
        </tr>
    </tbody>
</table>

<%-- 错误信息显示 --%>
<c:if test="${not empty errorMsg}">
<table class="dataTable table-border" style="margin-top: 10px;">
    <tbody>
        <tr>
            <td width="20%" style="background-color: #f2dede; color: #a94442; font-weight: bold;">操作结果</td>
            <td style="background-color: #f2dede; color: #a94442;">
                <strong>错误：</strong> <c:out value="${errorMsg}"/>
            </td>
        </tr>
    </tbody>
</table>
</c:if>

<%-- 成功信息显示 --%>
<c:if test="${not empty successMsg}">
<table class="dataTable table-border" style="margin-top: 10px;">
    <tbody>
        <tr>
            <td width="20%" style="background-color: #dff0d8; color: #3c763d; font-weight: bold;">操作结果</td>
            <td style="background-color: #dff0d8; color: #3c763d;">
                <strong>成功：</strong> <c:out value="${successMsg}"/>
            </td>
        </tr>
    </tbody>
</table>
</c:if>

<div class="form-actions nobg fluid" style="text-align: center;">   
    <button type="button" onclick="manualRestore()" id="restoreBtn" class="btn <%=TABLE_COLOR%>">执行恢复</button>
    <button type="button" onclick="manualArchive()" id="archiveBtn" class="btn <%=TABLE_COLOR%>">执行归档</button>
    <button type="button" onclick="reset()" class="btn default">清空</button>
    <button type="button" onclick="viewArchiveLog()" class="btn blue">查看归档日志</button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
