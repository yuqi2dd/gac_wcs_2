<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title>查看详情</title>
    <%@ include file="/basepage/header.jsp" %>
    <style>
        .center {
            text-align: center !important;
        }

        td, .center, .page-bar {
            padding: 3px;
        }


        input, select {
            min-height: 25px;
        }

        .radio-container {
            display: table-cell;
            vertical-align: middle;
            height: 30px;
        }

        .radio-item {
            vertical-align: middle;
            margin: 0 2px;
        }

        .bottom_tool {
            height: 28px;
            text-align: center;
            background: #ededed;
            border-top: 1px solid #d3d3d3 !important;
            overflow: hidden;
            padding: 3px;
        }

        .hideTr {
        }

        td, .center, .page-bar {
            padding: 5px;
        }

        input, select {
            min-height: 25px;
        }

        thead th {
            text-align: center !important;
        }

        td {
            word-wrap: break-word;
            word-break: break-all;
            white-space: normal;
        }
    </style>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body class="easyui-layout" data-options="border:false,fit:true">
    <div data-options="region:'center',border:false">
        <input type="hidden" id="id" name="id" value="<c:out value="${entity.id}"/>"/>
        <colgroup>
            <col width="10%">
            <col width="15%">
            <col width="10%">
            <col width="15%">
            <col width="10%">
            <col width="15%">
            <col width="10%">
            <col width="15%">
        </colgroup>
        <table class="dataTable table-border">
            <tbody>
            <tr>
                <td  class="tdTitle" colspan="8"><b style="font-size: 1.2em;">经销商信息</b></td>
            </tr>
            <tr>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.dealerName"/></td>
                <td><c:out value="${entity.dlrName}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.unifiedCreditCode"/></td>
                <td><c:out value="${entity.unifiedSocialCreditCode}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.registrationAddress"/></td>
                <td><c:out value="${entity.registeredAddress}"/></td>

                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.contactPhone"/></td>
                <td><c:out value="${entity.contactPhone}"/></td>
            </tr>
            <tr>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.legalRepresentative"/></td>
                <td><c:out value="${entity.corporateRepresentative}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.legalRepCertNo"/></td>
                <td><c:out value="${entity.idNo}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.legalRepPhone"/></td>
                <td><c:out value="${entity.corContactPhone}"/></td>
                <td colspan="2"></td>
            </tr>
            <tr>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.dealerCode"/></td>
                <td><c:out value="${entity.dlrCode}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.hostFactoryName"/></td>
                <td><c:out value="${entity.distName}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.tagCode"/></td>
                <td>
                    <c:if test="${kcssLitigation.tagCode == 'Y'}">√</c:if>
                </td>
                <td class="tdTitle"><fmt:message key="kcss.kcssLitigation.tagTime"/></td>
                <td><fmt:formatDate value="${kcssLitigation.tagTime}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
            </tr>
            <tr>

                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.groupName"/></td>
                <td><c:out value="${entity.name}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.groupCode"/></td>
                <td><c:out value="${entity.groupCode}"/></td>
                <td class="tdTitle"><fmt:message key="kcss.kcssDealer.deposit"/></td>
                <td><c:out value="${entity.suretyBalance}"/></td>
                <td colspan="2"></td>
            </tr>

            <tr>
                <td  class="tdTitle" colspan="8"><b style="font-size: 1.2em;">保证人信息</b></td>
            </tr>
            </tbody>
        </table>
        <table class="dataTable table-striped table-hover table-border" style="border-top: 0px !important;">
            <thead class="flip-content">
                <th><fmt:message key="kcss.kcssUgarantorOrg.orgName"/></th>
                <th width="20%"><fmt:message key="kcss.kcssUgarantorOrg.orgNo"/></th>
                <th width="20%"><fmt:message key="kcss.kcssUgarantorOrg.orgAddr"/></th>
                <th width="10%"><fmt:message key="kcss.kcssUgarantorOrg.orgAdminName"/></th>
                <th width="15%"><fmt:message key="kcss.kcssUgarantorOrg.orgAdminNo"/></th>
                <th width="15%"><fmt:message key="kcss.kcssUgarantorOrg.orgAdminPhone"/></th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${orgLists}">
                <tr>
                    <td><c:out value="${list['enterpriseName']}"/></td>
                    <td><c:out value="${list['unifiedSocialCreditCode']}"/></td>
                    <td><c:out value="${list['address']}"/></td>
                    <td><c:out value="${list['name']}"/></td>
                    <td><c:out value="${list['idNo']}"/></td>
                    <td><c:out value="${list['contactPhone']}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <br/>
        <br/>
        <table class="dataTable table-striped table-hover table-border">
            <thead class="flip-content">
            <th><fmt:message key="kcss.kcssUgarantorUser.userName"/></th>
            <th><fmt:message key="kcss.kcssUgarantorUser.userNo"/></th>
            <th><fmt:message key="kcss.kcssUgarantorUser.userBirthday"/></th>
            <th><fmt:message key="kcss.kcssUgarantorUser.usdrAddr"/></th>
            <th><fmt:message key="kcss.kcssUgarantorUser.userPhone"/></th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${userLists}">
                <tr>
                    <td><c:out value="${list['name']}"/></td>
                    <td><c:out value="${list['idNo']}"/></td>
                    <td><c:out value="${list['birthday']}"/></td>
                    <td><c:out value="${list['address']}"/></td>
                    <td><c:out value="${list['phone']}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <br/>
        <br/>
        <table class="dataTable table-border">
            <tbody>
            <tr>
                <td  class="tdTitle"><b style="font-size: 1.2em;">贷款信息</b></td>
            </tr>
            </tbody>
        </table>
        <table class="dataTable table-striped table-hover table-border">
            <thead class="flip-content">
            <th width="5%"><fmt:message key="kcss.kcssVin.vin"/></th>
            <th><fmt:message key="kcss.kcssVin.dealerChineseName"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.portfolio"/></th>
            <th width="7%"><fmt:message key="kcss.kcssVin.financeAmount"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.status"/></th>
            <th width="8%"><fmt:message key="kcss.kcssVin.disbursmentDate"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.disbursmentAmount"/></th>
            <th width="10%"><fmt:message key="kcss.kcssVin.disbursmentBank"/></th>
            <th width="10%"><fmt:message key="kcss.kcssVin.disbursmentAccount"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.interestRate"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.overdueDay"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.outstandingPrinciple"/></th>
            <th width="7%"><fmt:message key="kcss.kcssVin.outstandingInterest"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.outstandingPenalty"/></th>
            <th width="5%"><fmt:message key="kcss.kcssVin.totalOutstandingAmount"/></th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${vinLists}">
                <tr>
                    <td><c:out value="${list['vinNo']}"/></td>
                    <td><c:out value="${list['dlrName']}"/></td>
                    <td><c:out value="${list['jlFlag']}"/></td>
                    <td><c:out value="${list['paidAmt']}"/></td>
                    <td><c:out value="${list['loanStatus']}"/></td>
                    <td><fmt:formatDate value="${list['loanGivenDate']}" pattern="yyyy-MM-dd" /></td>
                    <td><c:out value="${list['payableAmount']}"/></td>
                    <td><c:out value="${list['payerBank']}"/></td>
                    <td><c:out value="${list['payerAccountNumber']}"/></td>
                    <td><c:out value="${list['interestRate']}"/></td>
                    <td><c:out value="${list['overdueDay']}"/></td>
                    <td><c:out value="${list['principalOutstanding']}"/></td>
                    <td><c:out value="${list['dspUnpaidAmt']}"/></td>
                    <td><c:out value="${list['penUnpaidAmt']}"/></td>
                    <td><c:out value="${list['unpaidAmt']}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>




        <br/>
        <br/>
        <table class="dataTable table-border">
            <tbody>
            <tr>
                <td  class="tdTitle"><b style="font-size: 1.2em;">协议编号信息</b></td>
            </tr>
            </tbody>
        </table>
        <table class="dataTable table-striped table-hover table-border">
            <thead class="flip-content">
            <th><fmt:message key="kcss.kcssProtocol.protocolCode"/></th>
            <th><fmt:message key="kcss.kcssProtocol.signCompleteDate"/></th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${protocolLists}">
                <tr>
                    <td><c:out value="${list['protocolCode']}"/></td>
                    <td><fmt:formatDate value="${list['signCompleteDate']}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <br/>
        <br/>
        <table class="dataTable table-border">
            <tbody>
            <tr>
                <td  class="tdTitle"><b style="font-size: 1.2em;">经销商品牌信息</b></td>
            </tr>
            </tbody>
        </table>
        <table class="dataTable table-striped table-hover table-border">
            <thead class="flip-content">
            <th><fmt:message key="kcss.kcssDealerBrand.dealerCode"/></th>
            <th><fmt:message key="kcss.kcssDealerBrand.latestActiveDate"/></th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${dealerBrandLists}">
                <tr>
                    <td><c:out value="${list['dlrCode']}"/></td>
                    <td><fmt:formatDate value="${list['latestActiveDate']}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>



        <br/>
        <br/>
        <table class="dataTable table-border">
            <tbody>
            <tr>
                <td  class="tdTitle"><b style="font-size: 1.2em;">附件信息</b></td>
            </tr>
            </tbody>
        </table>
        <table class="dataTable table-striped table-hover table-border">
            <thead class="flip-content">
            <th width="30px"  class="center"><fmt:message key="seq"/></th>
            <th class="center"><fmt:message key="kcss.kcssFiles.fileTitle"/></th>
            <th width="80px"  class="center"><fmt:message key="kcss.kcssFiles.fileTitle"/></th>
            <th  width="100px">
                <form name="form1" method="post" action="<%=basePath%>base/ajaxpage.jsp?objectName=KcssFiles&objectEvent=Update"
                      enctype="multipart/form-data">
                <div style=" display: none">
                    <input type="hidden" name="dealerId" value="<c:out value="${param.id}" />" >
                    <input type="file" onchange="fileChange(this)" id="file" name="file" <%--accept=".doc,.docx,.ppt,.pdf,.txt,.xlsx,.xls,.pptx"--%>
                           value=""/>
                </div>
                </form>
                <a class="btn blue" href="javascript:upload()"><span class="fa-plus"></span><fmt:message key="Upload"/></a>
            </th>
            </thead>
            <tbody>
            <c:forEach var="list" items="${fileLists}" varStatus="status">
                <tr>
                    <td class="center"><c:out value="${status.count}"/></td>
                    <td><c:out value="${list['fileTitle']}"/>.<c:out value="${list['fileExt']}"/></td>
                    <td  class="center"><fmt:formatDate value="${list['createTime']}" pattern="yyyy-MM-dd" /></td>
                    <td class="center">
                        <a onclick="del('<c:out value="${list['id']}"/>')"
                           href="javascript:void(0)"><fmt:message
                                key="delete"/></a>
                        <a href="<%=basePath%>base/blank.jsp?objectName=KcssFiles&objectEvent=Download&id=<c:out value="${list['id']}"/>" target="_self"><fmt:message
                                key="downLoad"  /> </a>

                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <br/>
        <br/>
    </div>
    <!--布局一：center结束-->
    <!--布局一：south开始-->
    <div data-options="region:'south',border:false" class="bottom_tool">
        <button type="button" onclick="addTag('<c:out value="${kcssLitigation.tagCode}" />',this)" class="btn">诉讼标识</button>
        <button type="button" onclick="exportTemplate(1,this)" class="btn">报表导出</button>
        <button type="button" onclick="exportTemplate(2,this)" class="btn">文书导出</button>
        <button type="button" onclick="parent.pClose()" class="btn default"><fmt:message key="Back"/></button>
    </div>
</body>
<!-- END BODY -->
</html>
<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
<script language="javascript">

    function save() {
        var rules = {
            formName: 'form1'
        };

        if (!validateField(rules)) {
            return false;
        }

        submitEasyuiForm();
    }

    function isNumberKey(evt) {
        var charCode = (evt.which) ? evt.which : event.keyCode;
        if (charCode > 31 && (charCode < 48 || charCode > 57)) {
            return false;
        }
        return true;
    }

    function fileChange(thisObj) {
        if($(thisObj).val()) {
            if(!validateFileSize()) {
                return;
            }
            submitEasyuiForm(function(){
                _dialogOpenerRefresh();
                window.location.href = window.location.href;
            });
        }
    }

    function upload() {
        $("#file").click();
    }

    function validateFileSize() {
        var fileInput = document.getElementById("file");
        if (fileInput && fileInput.files && fileInput.files.length > 0) {
            var fileSize = fileInput.files[0].size; // in bytes
            var maxSize = 50 * 1024 * 1024; // 80MB
            if (fileSize > maxSize) {
                alert("文件大小不能超过 50MB，当前文件大小：" + (fileSize / 1024 / 1024).toFixed(2) + "MB");
                return false;
            }
        }
        return true;
    }

    function del(id) {
        if (!confirm("<fmt:message key="isDelete"/>")) {
            window.event.returnValue = false;
            return;
        }

        var url = '<%=basePath%>base/ajaxpage.jsp?objectName=KcssFiles&objectEvent=Remove&id=' + id;
        $.ajax({
            url : url,
            type : 'POST',
            dataType : 'json',
            success : function(data) {
                alert(data.msg);
                _dialogOpenerRefresh();
                window.location.href = window.location.href;
            }
        });
    }

    function exportTemplate(_type,thisObj) {
        if(thisObj.disabled) {
            return;
        }
        this.disabled = true;
        openWindow('<%=basePath%>base/kcss/kcssTemplateList.jsp?objectName=KcssDealer&objectEvent=ExportTemplate&id=<c:out value="${param.id}" />&type=' + _type,600,400);
        this.disabled = false;
    }


    function addTag(tagCode,thisObj) {

        if (!confirm(tagCode == 'Y' ? "确定取消诉讼标识？":"确定添加诉讼标识？")) {
            return;
        }

        if(thisObj.disabled) {
            return;
        }
        this.disabled = true;
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'post',
            dataType: 'json',
            data: {
                objectName: 'KcssLitigation',
                objectEvent: 'AddTag',
                tagCode:tagCode == 'Y' ? 'N': 'Y',
                dealerIds: '<c:out value="${entity.id}"/>'
            },
            success: function (data) {
                alert(data.msg);
                window.location.href = window.location.href;
            },
            error: function (xhr, status, error) {
                // 错误处理（如果需要）
                this.disabled = false;
                console.error('Error sending Kcss request:', error);
            }
        });
    }
</script>