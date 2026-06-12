<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
    String TABLE_COLOR= "blue";
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
    var TABLE_NAME = "手工同步BP数据";
    
    var isSubmitting = false;

    function setSyncButtonState(disabled) {
        var btn = document.getElementById('syncBtn');
        if (!btn) {
            return;
        }
        btn.disabled = disabled;
        btn.innerHTML = disabled ? '同步中...' : '执行同步';
    }

    function manualBpSync() {
        if (isSubmitting) {
            return;
        }
        var bpIds = document.getElementById('bpIds').value;
        
        // 参数验证
        if (!bpIds || bpIds.trim() === '') {
            alert("请输入BP_ID");
            return;
        }
        
        // 验证BP_ID格式（数字和逗号）
        var bpIdPattern = /^[0-9,\s]+$/;
        if (!bpIdPattern.test(bpIds.trim())) {
            alert("BP_ID格式不正确，只能包含数字和英文逗号");
            return;
        }
        
        // 处理BP_ID列表
        var bpIdArray = bpIds.split(',');
        var validBpIds = [];
        for (var i = 0; i < bpIdArray.length; i++) {
            var bpId = bpIdArray[i].replace(/\s/g, '');
            if (bpId !== '' && !isNaN(bpId)) {
                validBpIds.push(bpId);
            }
        }
        
        if (validBpIds.length === 0) {
            alert("请输入有效的BP_ID");
            return;
        }
        
        var confirmMsg = "确认同步以下BP_ID的数据吗？\n" + validBpIds.join(', ') + "\n\n操作说明：\n";
        confirmMsg += "1. 从WCSMD_OLF库查询指定BP_ID的数据\n";
        confirmMsg += "2. 直接同步到WCSMD库（使用Hibernate保存）\n";
        confirmMsg += "3. 涉及7张BP表的数据同步";
        
        if (confirm(confirmMsg)) {
            isSubmitting = true;
            setSyncButtonState(true);
            document.getElementById('form1').submit();
        }
    }
    
    function reset() {
        document.getElementById('bpIds').value = '';
    }
    
    function formatBpIds() {
        var bpIds = document.getElementById('bpIds').value;
        if (bpIds) {
            // 移除多余空格，统一使用英文逗号
            var formatted = bpIds.replace(/\s+/g, '').replace(/，/g, ',');
            document.getElementById('bpIds').value = formatted;
        }
    }

    // 页面加载/返回时恢复按钮状态
    window.onpageshow = function() {
        isSubmitting = false;
        setSyncButtonState(false);
    };
</script>

<!-- 操作表单 -->
<form name="form1" id="form1" action="manualBpSync.jsp?objectName=ArchiveRestore&objectEvent=ManualBpDataSync" method="post">

<table class="dataTable table-border">
    <tbody>
        <tr>
            <td width="20%"><span style="color:red;font-size:12px;">*</span>BP_ID</td>
            <td>
                <textarea id="bpIds" name="bpIds" rows="3" style="width:400px;"
                          placeholder="请输入BP_ID，多个ID用英文逗号分隔，例如：1001,1002,1003"
                          onblur="formatBpIds()"></textarea>
                <br/>
                <span style="color:#999;font-size:12px;">支持多个BP_ID，用英文逗号分隔。</span>
            </td>
        </tr>
        <tr>
            <td>同步说明</td>
            <td>
                    1. 从WCSMD_OLF库查询指定BP_ID的数据<br/>
                    2. 涉及7张BP表：BP_EMAIL, BP_EMPLOYMENT, BP_INDIVIDUAL, BP_MAIN, BP_BANK, BP_PHONE, BP_OTHR_CNCT_PRSN<br/>
                    3. 直接同步到WCSMD库（使用Hibernate保存）<br/>
                    4. 所有操作都会记录在系统日志中
            </td>
        </tr>
    </tbody>
</table>
<!-- 操作结果显示区域 -->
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
    <button type="button" onclick="manualBpSync()" id="syncBtn" class="btn <%=TABLE_COLOR%>">执行同步</button>
    <button type="button" onclick="reset()" class="btn default">清空</button>
    <button type="button" onclick="formatBpIds()" class="btn yellow">格式化</button>                              
</div>
</form>





<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
