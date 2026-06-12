<%
    String TABLE_COLOR= "blue"; //green red blue yellow purple
    String PAGE_TITLE = "Model";
%>
<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<!-- 引入水印功能 -->
<%@include file="/basepage/module/watermark.jsp"%>
<!-- 引入脱敏，但无小眼睛组件 -->
<%@include file="/basepage/module/desensitization_no_eye.jsp" %>
<script>

    var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
    var TABLE_NAME = "<fmt:message key="collectionCaseQuery"/>";

    function goPage(caseId,contractNo)
    {
        var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
        window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
    }

    var isRestoring = false;

    function setRestoreLinkState(linkEl, restoring) {
        if (!linkEl) {
            return;
        }
        if (restoring) {
            linkEl.setAttribute('data-restoring', '1');
            linkEl.innerHTML = '恢复中...';
        } else {
            linkEl.removeAttribute('data-restoring');
            linkEl.innerHTML = '恢复';
        }
    }

    function restoreCase(linkEl, caseId, contractNo) {
        if (isRestoring || (linkEl && linkEl.getAttribute('data-restoring') === '1')) {
            return;
        }
        if (!confirm('确定恢复该案件吗？')) {
            return;
        }
        isRestoring = true;
        setRestoreLinkState(linkEl, true);
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'ArchiveRestore',
                objectEvent: 'AjaxRestoreCase',
                caseId: caseId,
                contractNo: contractNo
            },
            success: function(result) {
                result = result.replace(/\r\n/g, '');
                try {
                    var response = JSON.parse(result);
                    if (response.success) {
                        alert('恢复成功');
                        goPage(caseId, contractNo);
                    } else {
                        alert('恢复失败：' + (response.message || '未知错误'));
                        isRestoring = false;
                        setRestoreLinkState(linkEl, false);
                    }
                } catch (e) {
                    alert('恢复失败：' + result);
                    isRestoring = false;
                    setRestoreLinkState(linkEl, false);
                }
            },
            error: function() {
                alert('网络请求失败，请稍后重试');
                isRestoring = false;
                setRestoreLinkState(linkEl, false);
            }
        });
    }

    function ExportResult(){
        var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
        var url=formURLForExport();
        var newW=window.open(url,"",windowFeatures);
        newW.focus();
    }
    function formURLForExport(){
        var url="<%=request.getContextPath()%>/base/blank.jsp?objectName=TeleCaseQuery&objectEvent=Export&queryType=CollectionCase";
        return url;
    }

    // 全选/取消全选功能
    function toggleSelectAll() {
        var selectAll = document.getElementById('selectAll');
        var checkboxes = document.querySelectorAll('.case-checkbox');

        for (var i = 0; i < checkboxes.length; i++) {
            checkboxes[i].checked = selectAll.checked;
        }

        updateBatchButton();
    }

    // 更新批量按钮状态
    function updateBatchButton() {
        var checkedBoxes = document.querySelectorAll('.case-checkbox:checked');
        var batchBtn = document.getElementById('batchApplyBtn');

        if (checkedBoxes.length > 0) {
            batchBtn.disabled = false;
            batchBtn.value = '批量脱敏申请 (' + checkedBoxes.length + ')';
        } else {
            batchBtn.disabled = true;
            batchBtn.value = '批量脱敏申请';
        }
    }

    // 批量脱敏申请
    function batchDesensitizationApply() {
        var checkedBoxes = document.querySelectorAll('.case-checkbox:checked');

        if (checkedBoxes.length === 0) {
            alert('请先选择要申请脱敏的案例');
            return;
        }

        // 收集选中的合同号
        var contractNos = [];
        for (var i = 0; i < checkedBoxes.length; i++) {
            var contractNo = checkedBoxes[i].getAttribute('data-contract-no');
            if (contractNo && contractNo.trim() !== '') {
                contractNos.push(contractNo);
            }
        }

        if (contractNos.length === 0) {
            alert('选中的案例中没有有效的合同号');
            return;
        }

        // 显示确认对话框
        if (!confirm('确定要为 ' + contractNos.length + ' 个合同申请脱敏吗？\n合同号：' + contractNos.join(', '))) {
            return;
        }

        // 发送批量申请请求
        submitBatchApplication(contractNos);
    }

    // 提交批量申请
    function submitBatchApplication(contractNos) {
        // 显示加载提示
        var batchBtn = document.getElementById('batchApplyBtn');
        var originalText = batchBtn.value;
        batchBtn.disabled = true;
        batchBtn.value = '申请中...';
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'DesensitizationAuth',
                objectEvent: 'BatchApply',
                contractNos: contractNos.join(','),
            },
            success: function(result) {
                result = result.replace(/\r\n/g, '');
                console.log('批量申请结果:', result);

                try {
                    var response = JSON.parse(result);
                    if (response.success) {
                        alert('批量申请成功！\n成功：' + response.successCount + ' 个\n失败：' + response.failCount + ' 个' +
                            (response.failMessages ? '\n失败原因：' + response.failMessages.join(', ') : ''));

                        // 清除选中状态
                        clearAllSelections();
                    } else {
                        alert('批量申请失败：' + (response.message || '未知错误'));
                    }
                } catch (e) {
                    console.error('解析响应失败:', e, result);
                    // 简单处理：如果包含SUCCESS就认为成功
                    if (result.indexOf('SUCCESS') !== -1) {
                        alert('批量申请已提交，请等待审批');
                        clearAllSelections();
                    } else {
                        alert('批量申请失败：' + result);
                    }
                }
            },
            error: function() {
                alert('网络请求失败，请稍后重试');
            },
            complete: function() {
                // 恢复按钮状态
                batchBtn.disabled = false;
                batchBtn.value = originalText;
                updateBatchButton();
            }
        });
    }

    // 清除所有选中状态
    function clearAllSelections() {
        document.getElementById('selectAll').checked = false;
        var checkboxes = document.querySelectorAll('.case-checkbox');
        for (var i = 0; i < checkboxes.length; i++) {
            checkboxes[i].checked = false;
        }
        updateBatchButton();
    }

    // 页面加载完成后绑定事件
    $(document).ready(function() {
        // 绑定全选按钮事件
        $('#selectAll').change(toggleSelectAll);

        // 绑定单个复选框事件
        $(document).on('change', '.case-checkbox', function() {
            // 检查是否所有复选框都被选中
            var totalCheckboxes = $('.case-checkbox').length;
            var checkedCheckboxes = $('.case-checkbox:checked').length;

            $('#selectAll').prop('checked', totalCheckboxes === checkedCheckboxes);

            updateBatchButton();
        });

        // 初始化按钮状态
        updateBatchButton();
    });
</script>

<form id="form1" method="post">
    <table width="100%">
        <tr>
            <c:choose>
                <c:when test="${empty param.phoneNum}">
                    <td width="10%"><INPUT type="button" name="commit" value="<fmt:message key="export"/>" onclick="ExportResult()" class="button"></td>
                    <td width="10%"><INPUT type="button" name="batchApply" value="批量脱敏申请" onclick="batchDesensitizationApply()" id="batchApplyBtn" disabled class="button"></td>
                    <td width="25%"><font color="red"><fmt:message key="BatchExpTips"/></font></td>
                </c:when>
                <c:otherwise>
                    <td width="25%"><fmt:message key="ccbar.phoneNum"/><c:out value="${param.phoneNum}"/></td>
                    <td width="25%"><fmt:message key="ccbar.phoneArea"/><c:out value="${phoneArea}"/></td>
                    <td><fmt:message key="ccbar.phoneMemo"/><c:out value="${phoneMemo}"/></td>
                    <td width="10%"><INPUT type="button" name="batchApply" value="批量脱敏申请" onclick="batchDesensitizationApply()" id="batchApplyBtn" disabled class="button"></td>
                </c:otherwise>
            </c:choose>
        </tr>
    </table>
    <%@ include file="/basepage/module/datalist_footer.jsp" %>
    <table class="dataTable table-striped table-hover table-border">
        <thead>
        <tr>
            <th style="text-align:center;font-weight:normal;font-size:12px;width:30px;">
                <input type="checkbox" id="selectAll" title="全选/取消全选"/>
            </th>
            <th style="width: 120px">
            </th>
            <c:set var="_fields" value="${resultFields1}" />
            <c:forEach var="_hdr" items="${resultFields1}" begin="2">
                <c:if test="${_hdr != 'SmArchiveCaseStatus.lastArchiveRestoreFlag'}">
                    <th ><fmt:message key="${_hdr}"/></th>
                </c:if>
            </c:forEach>
        </tr>
        </thead>
        <tbody>
        <c:set var="url" value="../userview/user-view.re?uid="/>
        <c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
            <c:set var="isArchived" value="${_row['LAST_ARCHIVE_RESTORE_FLAG'] eq 'ARCHIVE'}"/>
            <tr>
                <td width=30 height=25 align="center">
                    <input type="checkbox" name="caseCheckbox" class="case-checkbox"
                           value="<c:out value="${_row['CONTRACT_NO']}" />"
                           data-contract-no="<c:out value="${_row['CONTRACT_NO']}" />"
                           data-case-id="<c:out value="${_row['CASE_ID']}" />"/>
                </td>
                <td>
                    <std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
                    <c:choose>
                        <c:when test="${isArchived}">
                            <a href="javascript:void(0);" onclick="restoreCase(this,'<c:out value="${_row['CASE_ID']}" />','<c:out value="${_row['CONTRACT_NO']}" />')">恢复</a>
                        </c:when>
                        <c:otherwise>
                            <a href="javascript:goPage('<c:out value="${_row['CASE_ID']}" />','<c:out value="${_row['CONTRACT_NO']}" />')"><fmt:message key="View" /></a>
                        </c:otherwise>
                    </c:choose>
                </td>
                <c:forEach var="_hdr" items="${_row}" varStatus="rowLine" begin="1">
                    <c:if test="${rowLine.index>=0 && _hdr.key != 'LAST_ARCHIVE_RESTORE_FLAG'}">
                        <td style="word-break:break-all;word-wrap:break-word;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
                            <c:choose>
                                <c:when test="${isArchived}">
                                    <c:choose>
                                        <c:when test="${_hdr.key == 'CONTRACT_NO'}">
                                            <c:out value="${_hdr.value}"/>
                                        </c:when>
                                        <c:otherwise>
                                            &nbsp;
                                        </c:otherwise>
                                    </c:choose>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${rowLine.index==8&&not empty _hdr.value}">
                                        <fmt:message key="${_hdr.value}"/>
                                    </c:if>

                                    <c:if test="${rowLine.index!=8||empty _hdr.value}">
                                        <c:choose>
                                            <c:when test="${_hdr.key == 'BUSINESS_PARTNER_NME'}">
                                                <!--脱敏字段-->
                                                <span class="desensitized-field"
                                                      data-field-type="name"
                                                      data-enable-toggle="false">
								   <c:out value="${_hdr.value}"/>
								</span>
                                            </c:when>
                                            <c:otherwise>
                                                <c:out value="${_hdr.value}"/>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                </c:otherwise>
                            </c:choose>

                        </td>
                    </c:if>
                </c:forEach>
            </tr>
        </c:forEach>

        </tbody>
        <tr >
            <td colspan="11" align="center">
                <a class="btn blue" href="./caseQuery.jsp?objectName=TeleCaseQuery&objectEvent=View&queryType=CollectionCase"><span class="fa-arrow-left"></span><fmt:message key="returnBackCaseQuery"/></a>
            </td>
        </tr>
    </table>
</form>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript">
    function del(){
        if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }

    }
</script>


