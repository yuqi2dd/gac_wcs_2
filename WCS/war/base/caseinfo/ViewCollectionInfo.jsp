<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
    <title>Workbench Collection System Home</title>
    <%@ include file="/basepage/header.jsp" %>
    <!-- 引入水印功能 -->
    <%@include file="/basepage/module/watermark.jsp" %>
    <!-- 引入脱敏小眼睛悬浮组件 -->
    <%@include file="/basepage/module/desensitization_eye.jsp" %>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<script type="text/javascript">
    function strlen(str) {
        var len = 0;
        for (var i = 0; i < str.length; i++) {
            var c = str.charCodeAt(i);
            //单字节加1
            if ((c >= 0x0001 && c <= 0x007e) || (0xff60 <= c && c <= 0xff9f)) {
                len++;
            } else {
                len += 2;
            }
        }
        return len;

    }

    function saveTelMemo(contractId, telNbr) {
        var memo = document.getElementById('input_' + telNbr).value;
        if (strlen(memo) > 20) {
            alert('只能输入10位字符或20位英文字符');
            return;
        }
        memo = encodeURI(memo);
        memo = encodeURI(memo);
        var url = "<%=basePath%>base/ajaxpage.jsp?objectName=Case&objectEvent=SaveTelMemo&contractId=" + contractId + "&telNbr=" + telNbr + "&memo=" + memo;
        //showWait(true);
        $.get(url, function (result) {
            alert(result);
            //	showWait(false);
            //	location.reload(true);
        });
    }

    function viewRelatedContract(contractId) {

        parent.parent.showDialog(window, 600, 400, '<fmt:message key="viewRelatedContract" />', "base/contractquery/relatedContractList.jsp?objectName=ContractQuery&objectEvent=QueryRelatedContract&contractId=" + contractId);

    }

    function makeSoftPhone(phoneNm) {

        //若是新打开的窗口，案件查询、合同查询
        if (window.parent.opener != undefined && window.parent.opener != null) {
            parent.opener.microPhone(phoneNm, '<c:out value="${caseSum.contractNo}" />');
            /*window.parent.opener.CallControl.makeCall(phoneNm);
            $("#showCalling", window.parent.opener.document).html("正在呼叫："+phoneNm);*/
        } else {
            parent.parent.microPhone(phoneNm, '<c:out value="${caseSum.contractNo}" />');
            /*window.parent.parent.CallControl.makeCall(phoneNm);
            $("#showCalling", window.parent.parent.document).html("正在呼叫："+phoneNm);*/
        }
    }

    function viewTBox() {
        var contractNo = "<c:out value="${caseSum.contractNo}" />";
        if (contractNo == "") {
            alert("合同号为空，不能查看");
            return;
        }
        var url = "<%=basePath%>process.jsp?objectName=Case&objectEvent=ViewTBox&vin=" + contractNo;
        window.open(url);
    }

    function viewPbcReport(idType, idNumber) {

        parent.parent.showDialog(window, 600, 400, '<fmt:message key="cbisInformation" />', "base/pbcQuery/pbcListQuery.jsp?objectName=PbcQuery&objectEvent=ListQuery&idType=" + idType + "&idNumber=" + idNumber);

    }

    function queryVirtualAcc() {
        form1.submit();
    }
</script>
<body>
<style type="text/css">
    .AutoNewline {
        Word-break: break-all; /*必须*/
        width: 700px; /*这里是设置多宽就进行换行 */
    }
</style>

<form name="form1" action="ViewCollectionInfo.jsp?objectName=Case&objectEvent=ViewCaseInfo" method="post">
    <input id="caseId" name="caseId" type="hidden" value="<c:out value="${param.caseId}" />"/>
    <input id="taskId" name="taskId" type="hidden" value="<c:out value="${param.taskId}" />"/>
    <input id="taskTypeId" name="taskTypeId" type="hidden" value="<c:out value="${param.taskTypeId}" />"/>
    <input id="queryVA" name="queryVA" type="hidden" value="Y"/>
</form>
<!-- 脱敏按钮位置标记 -->
<div class="desensitization-toggle-area"></div>
<div class="page-content" style="padding:0px;width:100%;height:90%;line-height:100px;overflow:auto;overflow-x:hidden;">
    <!-- BEGIN portlet Customer contact info-->
    <div class="portlet colors">
        <!-- BEGIN Category Title-->
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"><fmt:message key="CustContactInfo"/></span>
            </div>
        </div>
        <!-- END Category Title-->
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <tbody>
                <tr>

                    <td width=5%><fmt:message key="contractNo" /></td>
                    <td width=10%><c:out value="${caseSum.contractNo}" /></td>
                    <td width=5%><fmt:message key="ApplicationNo." /></td>
                    <td width=10%><c:out value="${proposalNbr}" /></td>
                    <td width=5%>产品组</td>
                    <td width=15%><c:out value="${fpGroupNme}" /></td>
                    <td width=5%>联合贷</td>
                    <td width=5%>
                        <c:if test="${caseSum.jlFlag=='Y'}">
                        <span style="background-color: red">
								</c:if>
									<c:out value="${caseSum.jlFlag}"/>
								<c:if test="${caseSum.jlFlag=='Y'}">
									</span>
                        </c:if>
                    </td>
                    <td width=5%>合作银行</td>
                    <td width=10%><c:out value="${jntBank}" /></td>
                    <td width=25%><a href="javascript:viewRelatedContract('<c:out value="${contractId}"/>')"> <fmt:message key="viewRelatedContract" /></a>
                    </td>
                </tr>
                </tbody>
            </table>

            <!-- 客户联系人信息 -->
            <table class="dataTable table-striped table-hover table-border">
                <thead>
                <tr>
                    <th width=5%><fmt:message key="Role"/></th>
                    <th width=6%><fmt:message key="customerName"/></th>
                    <th width=5%><fmt:message key="Gender"/></th>
                    <th width=12%><fmt:message key="ContactType"/></th>
                    <th width=35%><fmt:message key="Contactinfo"/></th>
                </tr>
                </thead>
                <tbody>
                <!-- 联系电话信息 -->
                <c:set var="callcenter" value="${sessionScope.userAgentId}"/>

                <c:forEach var="cusinfolist" items="${custInfoMap}" varStatus="vt1">
                    <tr>
                    <c:set var="custKey" value="${cusinfolist.key}"/>
                    <c:set var="basicCust" value="${basicCustMap[custKey] }"/>
                    <td rowspan="<c:out value = "${basicCustSize[custKey] }"/>">
                        <c:out value="${basicCust[0]}"/>

                    </td>
                    <td rowspan="<c:out value = "${basicCustSize[custKey] }"/>">
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="name"
                              data-enable-toggle="true">
                                    <c:out value="${basicCust[1]}"/>
                            </span>
                    </td>
                    <td rowspan="<c:out value = "${basicCustSize[custKey] }"/>">
                        <c:choose>
                            <c:when test="${basicCust[2] =='M'}">男</c:when>
                            <c:otherwise>女</c:otherwise>
                        </c:choose> <c:set var="infoList" value="${cusinfolist.value }"/>
                    </td>
                    <c:set var="i" value="0"/>
                    <c:forEach var="custInfo" items="${infoList }" varStatus="vt2">
                        <c:if test="${i>0 }">
                            <tr <c:if test="${vt2.index%2==1}">style="background-color:#F1F1F1;"</c:if>>
                        </c:if>
                        <td><c:out value="${custInfo[0]}"/></td>

                        <c:if test="${custInfo[4]=='1' }">
                            <td><c:set var="TYPE_CDE" value="${custInfo[1]}"/> <c:if
                                    test="${TYPE_CDE == '00003'}">
                                <c:set var="Contact" value=""/>
                                <!--脱敏字段-->
                                <span class="desensitized-field"
                                      data-field-type="phone"
                                      data-enable-toggle="true">
                                        <c:out value="${Contact}"/>
                                        <c:out value="${custInfo[2]}"/>
                                    </span>
                                <c:if test="${not empty callcenter}">
                                    <a href="javascript:makeSoftPhone('<c:out value="${custInfo[2]}"/>')">拨号</a>
                                    <input style="width:135px;"
                                           id="input_<c:out value="${custInfo[2]}"/>"
                                           name="input_<c:out value="${custInfo[2]}"/>"
                                           value="<c:out value="${custInfo[5]}"/>"/>
                                    <a href="javascript:saveTelMemo('<c:out value="${contractId}"/>','<c:out value="${custInfo[2]}"/>')"><fmt:message
                                            key="Save"/></a>
                                </c:if>
                            </c:if> <c:if test="${TYPE_CDE != '00003'}">
                                <c:set var="Contact" value="${custInfo[3]}${custInfo[2]}"/>
                                <!--脱敏字段-->
                                <span class="desensitized-field"
                                      data-field-type="landline"
                                      data-enable-toggle="true">
                                        <c:out value="${Contact}"/>
                                    </span>
                                <%-- <c:out value="${cusinfolist.PHONE_NBR}"/> --%>
                                <c:if test="${not empty callcenter}">
                                    <a href="javascript:makeSoftPhone('<c:out value="${Contact}"/>')">拨号</a>
                                    <input style="width:135px;"
                                           id="input_<c:out value="${custInfo[2]}"/>"
                                           name="input_<c:out value="${custInfo[2]}"/>"
                                           value="<c:out value="${custInfo[5]}"/>"/>
                                    <a href="javascript:saveTelMemo('<c:out value="${contractId}"/>','<c:out value="${custInfo[2]}"/>')"><fmt:message
                                            key="Save"/></a>
                                </c:if>
                            </c:if></td>
                        </c:if>

                        <c:if test="${custInfo[4]=='2' }">
                            <td>
                                <div title="<c:out value="${custInfo[1]}"/>"
                                     style="width:350px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
                                    <!--脱敏字段-->
                                    <span class="desensitized-field"
                                          data-field-type="address"
                                          data-enable-toggle="true">
                                            <c:out value="${custInfo[1]}"/>
                                        </span>
                                </div>
                            </td>
                        </c:if>

                        <c:if test="${i>0 }">
                            </tr>
                        </c:if>
                        <c:set var="i" value="${i+1 }"/>
                    </c:forEach>
                    </tr>
                </c:forEach>


                </tbody>
            </table>

        </div>
    </div>
    <!-- end portlet Customer contact info-->

    <!-- 客户信息-客户信息 -->
    <div class="portlet colors">
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"><fmt:message key="tab_customerInfo"/></span>
            </div>
        </div>
        <table class="dataTable table-striped table-hover table-border">
            <thead>
            <tr>
                <th width=6%><fmt:message key="customerName"/></th>
                <th width=8%><fmt:message key="IDType"/></th>
                <th width=13%><fmt:message key="IDNo."/></th>
                <th width=25%><fmt:message key="OCCUPATION"/></th>
                <c:if test="${viewCbis == 'true'}">
                    <th width=8%><fmt:message key="cbisInformation"/></th>
                </c:if>
                <th><fmt:message key="Unit"/></th>
                <th width=10%><fmt:message key="FiveLevel"/></th>
            </tr>
            </thead>
            <tbody>
            <!-- 联系电话信息 -->
            <%--<c:set var="callcenter" value="${sessionScope.userAgentId}" /> 多余，删除--%>

            <c:forEach var="cusinfolist" items="${custInfoMap}" varStatus="vt">
                <tr>
                    <c:set var="custKey" value="${cusinfolist.key}"/>
                    <c:set var="basicCust" value="${basicCustMap[custKey] }"/>
                    <td>
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="name"
                              data-enable-toggle="false">
                            <c:out value="${basicCust[1]}"/>
                        </span>
                    </td>
                    <c:set var="i" value="0"/>
                    <c:forEach var="custInfo" items="${infoList }" varStatus="vt">
                        <c:if test="${i==0 }">
                            <td><c:out value="${basicCust[3]}"/></td>
                            <td>
                                <!--脱敏字段-->
                                <span class="desensitized-field"
                                      data-field-type="idCard"
                                      data-enable-toggle="true">
                                    <c:out value="${basicCust[4]}"/>
                                </span>
                            </td>
                            <td>
                                <div title="<c:out value="${basicCust[5]}"/>"
                                     style="width:300px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
                                    <c:out value="${basicCust[5]}"/></div>
                            </td>
                            <c:if test="${viewCbis == 'true'}">
                                <td>
                                    <a href="javascript:viewPbcReport('<c:out value="${basicCust[8]}"/>','<c:out value="${basicCust[4]}"/>')">
                                        <fmt:message key="View"/></a></td>
                            </c:if>
                            <td>
                                <div title="<c:out value="${basicCust[6]}"/>"
                                     style="width:300px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
                                    <c:out value="${basicCust[6]}"/></div>
                            </td>
                            <td><c:out value="${basicCust[7]}"/></td>
                        </c:if>
                        <c:set var="i" value="${i+1 }"/>
                    </c:forEach>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <!-- end portlet Customer contact info-->
    <!-- 其他合同相关人员信息 -->
    <div class="portlet colors">
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span><fmt:message key="Other"/> <fmt:message
                    key="ContactPhone"/></span>
            </div>
        </div>
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <thead>
                <tr>
                    <th style="text-align: center;"><fmt:message key="Role"/>/<fmt:message
                            key="relationship"/></th>
                    </th>
                    <th style="text-align: center;"><fmt:message key="name"/></th>
                    <!--  <th style="text-align: center;">
										<fmt:message key="relationship" />
									</th>-->
                    <th style="text-align: center;"><fmt:message key="phoneType"/>
                    </th>
                    <th style="text-align: center;"><fmt:message key="areaNo"/>
                    </th>
                    <th style="text-align: center;"><fmt:message key="telphoneNo"/>
                    </th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="row" items="${salesContact}" varStatus="vt3">
                    <tr <c:if test="${vt3.index%2==1}">style="background-color:#F1F1F1;"</c:if>>
                        <td style="text-align: center;"><c:out value="${row['role']}"/></td>
                        <td style="text-align: center;">
                            <!--脱敏字段-->
                            <span class="desensitized-field"
                                  data-field-type="name"
                                  data-enable-toggle="true">
                                    <c:out value="${row['name']}"/>
                            </span>
                        </td>
                        <!-- <td style="text-align: center;">
											<c:out value="${row['relationship']}" />
										</td> -->
                        <td style="text-align: center;"><c:out value="${row['type']}"/></td>
                        <td style="text-align: center;"><c:out value="${row['areaCode']}"/></td>
                        <td style="text-align: center;">
                            <!--脱敏字段-->
                            <span class="desensitized-field"
                                  data-field-type="phone"
                                  data-enable-toggle="true">
                                    <c:out value="${row['phone']}"/>
                            </span>
                            <c:if test="${not empty callcenter}">
                                <a href="javascript:makeSoftPhone('<c:out value="${row['phone']}" />')">拨号</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>


    <!-- BEGIN portlet Overdue info-->
    <div class="portlet colors">
        <!-- BEGIN Category Title-->
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"><fmt:message
                    key="OverdueInfo"/></span>
            </div>
        </div>
        <!-- END Category Title-->
        <div class="portlet-row">

            <table class="dataTable table-striped table-hover table-border">
                <tbody>
                <tr>
                    <td width=10%><fmt:message key="OverdueDate"/></td>
                    <td width=10%><c:if test="${caseSum.displayFlag=='Y' }">
                        <c:out value="${overdueDate}"/>
                    </c:if></td>
                    <td width=10%><fmt:message key="OverdueDd"/></td>

                    <td width=10%><c:if test="${caseSum.displayFlag=='Y' }">
                        <c:out value="${caseSum.overdueDD}"/>
                    </c:if> <c:if test="${caseSum.displayFlag!='Y' }">0</c:if></td>
                    <td width=10%><fmt:message key="CurTrmODDay"/></td>
                    <td width=10%><c:if test="${caseSum.displayFlag=='Y' }">
                        <c:out value="${days}"/>
                    </c:if> <c:if test="${caseSum.displayFlag!='Y' }">0</c:if></td>
                    <td width=10%><fmt:message key="LastPayDate"/></td>
                    <td width=10%><fmt:formatDate value="${caseSum.lastPaidDate}"
                                                  pattern="yyyy-MM-dd"/></td>
                    <td><fmt:message key="LastPayment"/></td>
                    <td><c:out value="${caseSum.lastPaidAmt}"/></td>
                </tr>
                <tr>
                    <!-- 逾期应收款 -->
                    <td><fmt:message key="TotalODAmt"/></td>
                    <td class="tdRed"><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.totalOdAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.totalOdAmt}"/>
                    </c:if></td>
                    <!-- 到期本金 -->
                    <td><fmt:message key="ODPricipalAmt"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.odPricipalAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.odPricipalAmt}"/>
                    </c:if></td>
                    <!-- 到期利息 -->
                    <td><fmt:message key="ODInterestAmt"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.odInterestAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.odInterestAmt}"/>
                    </c:if></td>
                    <!-- 未偿工本费 -->
                    <td><fmt:message key="ODChargeAmt"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.odCollFeeAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.odCollFeeAmt}"/>
                    </c:if></td>
                    <td><fmt:message key="ODPenaltyAmt"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.odPenaltyAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.odPenaltyAmt}"/>
                    </c:if></td>


                </tr>
                <tr>
                    <td width=10%><fmt:message key="RentalAmt"/></td>
                    <td><c:out value="${Mapcurr.RENTAL_AMT}"/></td>


                    <!-- 逾期月还款总额 -->
                    <td><fmt:message key="TotalRentalPay"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.rentalTotalOdAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.rentalTotalOdAmt}"/>
                    </c:if></td>


                    <!-- 未到期本金 -->
                    <td><fmt:message key="PrincipalOut"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.unduePrincipalAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.unduePrincipalAmt}"/>
                    </c:if></td>
                    <td><fmt:message key="TotalPrincipalOut"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${caseSum.residuePrincipalAmt}"/>（<fmt:message
                            key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${caseSum.residuePrincipalAmt}"/>
                    </c:if></td>

                    <td><fmt:message key="preInterest"/></td>
                    <td><c:if test="${caseSum.writeOffFlag == 'Y'}">
                        <c:out value="${preInterest}"/>（<fmt:message key="hasWriteOff"/>）
                    </c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
                        <c:if
                                test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                            0
                        </c:if>
                    </c:if> <c:if
                            test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                        <c:out value="${preInterest}"/>
                    </c:if></td>


                </tr>

                <tr>
                    <!-- 收车费用 -->
                    <td><fmt:message key="RepossFee"/></td>
                    <td>
                        <c:if test="${caseSum.writeOffFlag == 'Y'}">
                            <c:out value="${caseSum.respossFeeAmt}" default="无"/>（<fmt:message key="hasWriteOff"/>）
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'}">
                            <c:out value="${caseSum.respossFeeAmt}" default="无"/>
                        </c:if>
                    </td>
                    <!-- 诉讼费 -->
                    <td width=10%><fmt:message key="LitigationFee"/></td>
                    <td width=10%>
                        <c:if test="${caseSum.writeOffFlag == 'Y'}">
                            <c:out value="${litiFee}" default="无"/>（<fmt:message key="hasWriteOff"/>）
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'}">
                            <c:out value="${litiFee}" default="无"/>
                        </c:if>
                    </td>
                    <td><fmt:message key="unallocatedAmt"/></td>
                    <td>
                        <c:if test="${caseSum.writeOffFlag == 'Y'}">
                            <c:out value="${unallocatedAmt}"/>（<fmt:message key="hasWriteOff"/>）
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'}">
                            <c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                                0
                            </c:if>
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                            <c:out value="${unallocatedAmt}"/>
                        </c:if>
                    </td>
                    <td><fmt:message key="otherFee"/></td>
                    <td>
                        <c:if test="${caseSum.writeOffFlag == 'Y'}">
                            <c:out value="${otherFee}"/>（<fmt:message key="hasWriteOff"/>）
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'}">
                            <c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                                0
                            </c:if>
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                            <c:out value="${otherFee}"/>
                        </c:if>
                    </td>
                    <td><fmt:message key="ETAmt"/></td>
                    <td>
                        <c:if test="${caseSum.writeOffFlag == 'Y'}">
                            <c:out value="${ETAmt}"/>（<fmt:message key="hasWriteOff"/>）
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'}">
                            <c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                                0
                            </c:if>
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                            <c:out value="${ETAmt}"/>
                        </c:if>
                    </td>
                </tr>
                <tr>
                    <td><fmt:message key="eTCharge"/></td>
                    <td>
                        <c:if test="${caseSum.writeOffFlag == 'Y'}">
                            <c:out value="${eTCharge}"/>（<fmt:message key="hasWriteOff"/>）
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'}">
                            <c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                                0
                            </c:if>
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                            <c:out value="${eTCharge}"/>
                        </c:if>
                    </td>
                    <td><fmt:message key="EtChargeReference"/></td>
                    <td>
                        <c:if test="${caseSum.writeOffFlag == 'Y'}">
                            <c:out value="${EtChargeReference}"/>（<fmt:message key="hasWriteOff"/>）
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'}">
                            <c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
                                0
                            </c:if>
                        </c:if>
                        <c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
                            <c:out value="${EtChargeReference}"/>
                        </c:if>
                    </td>
                    <td><fmt:message key="eTCharge"/></td>
                    <td>
                        <c:out value="${eTChargeRate}"/>
                    </td>
                    <td><fmt:message key="EtChargeReference"/></td>
                    <td>
                        <c:out value="${eTChargeReferRate}"/>
                    </td>
                </tr>
                </tbody>
            </table>
        </div>
    </div>
    <!-- end portlet Overdue info -->


    <!-- BEGIN portlet  Straw buyer info-->
    <div class="portlet colors">
        <!-- BEGIN Category Title-->
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"> <fmt:message
                    key="StrawBuyerInfo"/></span>
            </div>
        </div>
        <!-- END Category Title-->
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <tbody>
                <tr>
                    <td width=10%><fmt:message key="StrawBuyerFlag"/></td>
                    <td width=10%><c:out value="${Straw.hasStrawbuyer}"
                                         default="无"/></td>
                    <td width=10%><fmt:message key="StrawBuyerName"/></td>
                    <td width=10%>
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="name"
                              data-enable-toggle="false">
                            <c:out value="${Straw.strawbuyerName}"
                                   default="无"/>
                         </span>
                    </td>
                    <td width=10%><fmt:message key="employeeIdNum"/></td>
                    <td width=15%>
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="phone"
                              data-enable-toggle="false">
                            <c:out value="${Straw.strawbuyerIdNumber}"
                                   default="无"/>
                         </span>
                    </td>
                    <td width=10%><fmt:message key="ContactPhone"/></td>
                    <td>
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="phone"
                              data-enable-toggle="false">
                            <c:out value="${Straw.strawbuyerContactPhone}"
                                   default="无"/>
                         </span>
                    </td>
                </tr>
                <tr>
                    <td><fmt:message key="ResidentialAddress"/></td>
                    <td colspan="2">
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="address"
                              data-enable-toggle="false">
                            <c:out value="${Straw.strawbuyerResidentialAddress}"
                                   default="无"/>
                         </span>
                    </td>
                    <td><fmt:message key="WorkAddress"/></td>
                    <td colspan="2">
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="address"
                              data-enable-toggle="false">
                            <c:out value="${Straw.strawbuyerWorkAddress}"
                                   default="无"/>
                         </span>
                    </td>
                    <td><fmt:message key="UnitAddress"/></td>
                    <td>
                        <!--脱敏字段-->
                        <span class="desensitized-field"
                              data-field-type="address"
                              data-enable-toggle="false">
                            <c:out value="${Straw.strawbuyerUnitAddress}"
                                   default="无"/>
                         </span>
                    </td>
                </tr>
                </tbody>
            </table>
        </div>
    </div>
    <!-- end portlet Case Flag-->


    <!-- 合同信息 -->
    <div class="portlet colors">
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span><fmt:message
                    key="contractDetail"/> </span>
            </div>
        </div>
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <tbody>
                <tr>

                    <td class="tdTitle"><fmt:message key="GacContract.liveSts"/>
                    </td>
                    <td><c:out value="${caseSum.requestStatusDsc}"/></td>
                    <td class="tdTitle"><fmt:message key="financialProductNme"/>
                    </td>
                    <td><c:out value="${caseSum.financialProductNme}"/></td>
                    <td class="tdTitle"><fmt:message key="CaseSum.stateNme"/></td>
                    <td><c:out value="${caseSum.stateNme}"/></td>
                    <td class="tdTitle"><fmt:message key="CaseSum.cityNme"/></td>
                    <td colspan="3"><c:out value="${caseSum.cityNme}"/></td>
                </tr>
                <tr>
                    <td class="tdTitle"><fmt:message key="ContrStart"/></td>
                    <td><fmt:formatDate
                            value="${caseSum.contract.contractStartDte}"
                            pattern="yyyy-MM-dd"/></td>
                    <td class="tdTitle"><fmt:message key="ContrEnd"/></td>
                    <td><fmt:formatDate
                            value="${caseSum.contract.contractEndDte}" pattern="yyyy-MM-dd"/>
                    </td>
                    <td class="tdTitle"><fmt:message key="contractCreationDte"/>
                    </td>
                    <td><fmt:formatDate
                            value="${caseSum.contract.contractCreationDte}"
                            pattern="yyyy-MM-dd"/></td>
                    <%--<td class="tdTitle"><fmt:message key="contractSignDte" /></td>
                    <td><fmt:formatDate
                            value="${caseSum.contract.contractSignDte}" pattern="yyyy-MM-dd" />
                    </td>--%>
                </tr>
                <tr>
                    <td class="tdTitle"><fmt:message key="CaseSumNew.financedAmt"/>
                    </td>
                    <td><c:out value="${caseSum.financedAmt}"/></td>
                    <td class="tdTitle">出资比例</td>
                    <td><c:out value="${jntPcnt}" /></td>
                    <td class="tdTitle"><fmt:message key="CaseSumNew.rentalTerms"/>
                    </td>
                    <td><c:out value="${caseSum.rentalTerms}"/></td>
                    <td class="tdTitle"><fmt:message key="CashDepositPct"/></td>
                    <td><c:out value="${caseSum.cashDepositPct}"/></td>
                </tr>
                <tr>
                    <td class="tdTitle"><fmt:message key="residueTotalAmt"/></td>
                    <td><c:out value="${caseSum.residueTotalAmt}"/></td>
                    <td class="tdTitle"><fmt:message key="totalPaidPrincipal"/>
                    </td>
                    <td><c:out value="${caseSum.totalPaidPrincipal}"/></td>
                    <td class="tdTitle"><fmt:message key="PayDate"/></td>
                    <td><c:out value="${caseSum.paymentDD}"/></td>
                    <td class="tdTitle"><fmt:message key="CreditRate" /></td>
                    <td><c:out value="${creditRate}" /></td>
                </tr>


                <tr>
                    <td class="tdTitle"><fmt:message key="WriteoffStatus"/></td>
                    <td><c:if test="${caseSum.writeOffFlag=='Y'}">已核销</c:if> <c:if
                            test="${caseSum.writeOffFlag=='B'}">正在申请核销</c:if> <c:if
                            test="${caseSum.writeOffFlag=='W'}">待核销</c:if> <c:if
                            test="${caseSum.writeOffFlag==null}">未核销</c:if></td>
                    <td class="tdTitle"><fmt:message key="ResidualAmt"/></td>
                    <td><c:out value="${caseSum.residualAmt}"/></td>
                    <td class="tdTitle"><fmt:message key="cmsFraudCode"/></td>
                    <td>wait cms to provide</td>
                    <td class="tdTitle"><fmt:message
                            key="CaseSumNew.balloonRestructureStatus" /></td>
                    <td><c:out value="${caseSum.balloonRestructureStatus}" /></td>
                </tr>
                </tbody>
            </table>
        </div>
    </div>


    <!-- BEGIN portlet Asset basic info-->
    <div class="portlet colors">
        <!-- BEGIN Category Title-->
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"><fmt:message
                    key="AssetBasicInfo"/></span>
            </div>
        </div>
        <!-- END Category Title-->
        <div class="portlet-row">

            <table class="dataTable table-striped table-hover table-border">
                <tbody>
                <tr>
                    <td width=5%><fmt:message key="AssetStyle"/></td>
                    <td width=20%><c:out value="${caseSum.assetModelDsc}"/></td>
                    <td width=10%><fmt:message key="VinNbr"/></td>
                    <td width=12%><c:out value="${caseSum.vinNbr}"/></td>
                    <td width=5%><fmt:message key="VehicleRegistNbr"/></td>
                    <td width=10%><c:out value="${caseSum.vehicleRegNbr}"/></td>
                    <td width=5%>
                        <div>
                            <fmt:message key="CollectionPart"/>
                        </div>
                    </td>
                    <td width=15%><c:out value="${reposs.collectionPart}"/></td>
                    <td width=5%><fmt:message key="repossDate"/></td>
                    <td width=18%><fmt:formatDate value="${caseSum.repossDate}"
                                                  pattern="yyyy-MM-dd"/></td>

                </tr>
                <tr>
                    <td>发动机号</td>
                    <td><c:out value="${caseSum.engineNo}"/></td>
                    <td>车辆处置状态</td>
                    <td><c:out
                            value="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]}"/></td>

                    <td>
                        <c:if test="${isTBox && pcUserOrOutSr !='pcUserOrOutSr' }">
                            <a href="javascript:viewTBox()">查看车辆监控</a>
                        </c:if>
                    </td>
                    <td><fmt:message key="licenseplate"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${licenseplate=='C'}">公司牌</c:when>
                            <c:otherwise>个人牌</c:otherwise>
                        </c:choose>
                    </td>
                </tr>
                </tbody>
            </table>
        </div>
    </div>
    <!-- end portlet Asset basic info-->


    <!-- BEGIN portlet Dealer info-->
    <div class="portlet colors">
        <!-- BEGIN Category Title-->
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title">经销商信息</span>
            </div>
        </div>
        <!-- END Category Title-->
        <div class="portlet-row">

            <table class="dataTable table-striped table-hover table-border">
                <tbody>
                <tr>
                    <td width=6%>经销商名称</td>
                    <td width=15%><c:out value="${dealerName}"/></td>
                    <td width=6%>经销商地址</td>
                    <td width=24%><c:out value="${dealerAddr}"/></td>
                    <td width=5%>联系电话</td>
                    <td width=7%><c:out value="${dealerPhone}"/></td>
                    <td width=5%>
                        <div>联系人</div>
                    </td>
                    <td width=7%><c:out value="${dealerContractName}"/></td>
                    <td width=6%>
                        <div>联系人电话</div>
                    </td>
                    <td width=7%><c:out value="${dealerContractPhone}"/></td>
                    <td width=10%>是否提供停放车辆</td>
                    <td width=5%><c:out value="${isHelpCollection}"/></td>

                </tr>

                </tbody>
            </table>
        </div>
    </div>
    <!-- end portlet Dealer info-->


    <!-- BEGIN portlet  Straw buyer info-->
    <div class="portlet colors">
        <!-- BEGIN Category Title-->
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"> <fmt:message
                    key="CaseFlag"/></span>
            </div>
        </div>
        <!-- END Category Title-->
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <tbody>
                <tr>
                    <td width=20%><fmt:message key="fraudCode"/>:
                        <c:if
                                test="${fraudmap.FRAUD_NAME!=''&&fraudmap.FRAUD_NAME!=null}">
                        <span style="background-color: red"
                              title=" <c:out value="${fraudmap.FRAUD_NAME}" default="无" />">
								</c:if> <c:out value="${fraudmap.FRAUD_NAME}" default="无"/> <c:if
                                test="${fraudmap.FRAUD_NAME!=''&&fraudmap.FRAUD_NAME!=null}">
									</span>
                        </c:if></td>
                    <td><fmt:message key="LitigationFlag"/>: <c:if
                            test="${caseSum.odLBFlag=='W'}">等待回传</c:if> <c:if
                            test="${caseSum.odLBFlag=='Y'}">
                        <span style="background-color: red">Y</span>
                    </c:if> <c:if test="${caseSum.odLBFlag=='N'}"></c:if></td>
                    <td width=15%><fmt:message key="WriteOffFlag"/>:
                        <c:if
                                test="${caseSum.writeOffFlag=='Y'}">
                        <span style="background-color: red">
								</c:if> <c:out value="${MAP_WRITE_OFF_FLAG_2_DSC[caseSum.writeOffFlag]}"
                                               default="无"/> <c:if test="${caseSum.writeOffFlag=='Y'}">
									</span>
                        </c:if></td>
                    <td width=15%><fmt:message key="OutsourcingFlag"/>: <c:if
                            test="${outsourceFlag=='A' }">
                        <span style="background-color: red">Y</span>
                    </c:if> <c:if test="${outsourceFlag!='A' }">N</c:if></td>
                    <td><fmt:message key="ABSFlag"/>: <c:if
                            test="${caseSum.absFlag!= null && caseSum.absFlag!= '' }">
									<span style="background-color: red"> <c:out
                                            value="${caseSum.absFlag }"/></span>
                    </c:if></td>
                    <td width=16%><fmt:message key="VPSFlag"/>:
                        <c:if
                                test="${vpsShow!= null && vpsShow!= ''}">
                        <span style="background-color: red">
								</c:if> <c:out value="${vpsShow}" default="无"/> <c:if
                                test="${vpsShow!= null && vpsShow!= ''}">
									</span>
                        </c:if></td>
                </tr>
                <tr>
                    <td width=20%><fmt:message key="SensitiveCustomerFlag"/> :
                        <c:if test="${fraudmap.CLIENT_GROUP_NAME!=null}">
                        <span style="background-color: red">
								</c:if> <c:out value="${fraudmap.CLIENT_GROUP_NAME}" default="无"/> <c:if
                                test="${fraudmap.CLIENT_GROUP_NAME!=null}">
									</span>
                        </c:if></td>
                    <td width=16%><fmt:message key="NonCollectionFlag"/>:
                        <c:if
                                test="${caseSum.collectionPauseFlag=='Y'}">
                        <span style="background-color: red">
								</c:if> <c:out value="${caseSum.collectionPauseFlag}" default="无"/> <c:if
                                test="${caseSum.collectionPauseFlag=='Y'}">
									</span>
                        </c:if></td>
                    <td width=16%><fmt:message key="RepossessionFlag"/>:
                        <c:if
                                test="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]=='已收车'}">
                        <span style="background-color: red">
								</c:if> <c:out
                                value="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]}"
                                default="无"/> <c:if
                                test="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]=='已收车'}">
									</span>
                        </c:if></td>
                    <td width=16%><fmt:message
                            key="NoCollectionAfterWriteoffFlag"/>:
                        <c:if
                                test="${caseSum.ncaWriteoffFlag=='Y'}">
                        <span style="background-color: red">
								</c:if> <c:out value="${caseSum.ncaWriteoffFlag}" default="无"/> <c:if
                                test="${caseSum.ncaWriteoffFlag=='Y'}">
									</span>
                        </c:if></td>
                    <td width=16%><fmt:message key="GAPInsuranceFlag"/>:
                        <c:if
                                test="${caseSum.gapInsuranceFlag=='Y'}">
                        <span style="background-color: red">
								</c:if> <c:out value="${caseSum.gapInsuranceFlag}" default="无"/> <c:if
                                test="${caseSum.gapInsuranceFlag=='Y'}">
									</span>
                        </c:if></td>
                    <td width=15%><fmt:message key="CaseSumNew.mortageFlag"/>:
                        <c:if test="${caseSum.mortageFlag=='Y'}">
                        <span style="background-color: red">
								</c:if>
								<c:out value="${caseSum.mortageFlag}" default="无"/>
								<c:if test="${caseSum.mortageFlag=='Y'}">
									</span>
                        </c:if>
                    </td>

                </tr>
                <tr>
                    <td width=15%><fmt:message key="CaseSumNew.reasonCode"/>: <c:if
                            test="${caseSum.reasonCode=='00'}">
                        <span style="background-color: red">Y</span>
                    </c:if></td>
                    <td width=15%><fmt:message key="m1RiskLevel"/>:
                        <c:out value="${caseSum.riskLevel}" default="无"/>
                    </td>
                    <td width=15%><fmt:message key="m1ScoreCard"/>:
                        <c:out value="${caseSum.scoreCard}" default="无"/>
                    </td>
                    <td><fmt:message key="m2RiskLevel"/>:
                        <c:out value="${caseSum.m2RiskLevel}" default="无"/>
                    </td>
                    <td><fmt:message key="m2ScoreCard"/>:
                        <c:out value="${caseSum.m2ScoreCard}" default="无"/>
                    </td>
                    <td><fmt:message key="contract.paytoOtherInd"/>:
                        <c:out value="${paytoOtherInd}"/>
                    </td>
                </tr>
                <tr>
                    <td>
                        <fmt:message key="deathFlag"/>:
                        <c:out value="${caseSum.deathFlag}"/>
                    </td>
                    <td></td>
                    <td></td>
                    <td></td>
                    <td></td>
                    <td></td>
                </tr>
                </tbody>
            </table>
        </div>
    </div>
    <!-- end portlet Case flag-->


    <!-- 还款账号信息 -->
    <div class="portlet colors">
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span><fmt:message
                    key="paymentAccountList"/> </span>
            </div>
        </div>
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <thead>
                <tr>
                    <%--<th style="text-align: center;"><fmt:message key="updateDate" />
                    </th>--%>
                    <th style="text-align: center;"><fmt:message
                            key="repaymentPerson"/></th>
                    <th style="text-align: center;"><fmt:message key="accountNo"/>
                    </th>
                    <th style="text-align: center;"><fmt:message key="bankName"/>
                    </th>
                    <th style="text-align: center;"><fmt:message key="branchName"/>
                    </th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="row" items="${account}">
                    <tr>
                            <%--<td style="text-align: center;"><fmt:formatDate
                                    value="${row['executeDte']}" pattern="yyyy-MM-dd" /></td>--%>
                        <td style="text-align: center;">
                            <!--脱敏字段-->
                            <span class="desensitized-field"
                                  data-field-type="name"
                                  data-enable-toggle="true">
                            <c:out value="${row['pname']}"/>
                            </span>
                        </td>
                        <td style="text-align: center;">
                            <!--脱敏字段-->
                            <span class="desensitized-field"
                                  data-field-type="bankAccount"
                                  data-enable-toggle="true">
                            <c:out value="${row['accountNbr']}"/>
                            </span>
                        </td>
                        <td style="text-align: center;"><c:out
                                value="${row['bank']}"/></td>
                        <td style="text-align: center;"><c:out
                                value="${row['branch']}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <!-- 虚拟账号信息 -->
    <div class="portlet colors">
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span>虚拟账户</span>
                <button type="button" onclick="queryVirtualAcc()"><fmt:message key="View"/></button>
            </div>
        </div>
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <thead>
                <tr>
                    <th style="text-align: center;"><fmt:message key="accountNo"/>
                    </th>
                    <th style="text-align: center;"><fmt:message key="bankName"/>
                    </th>
                    <th style="text-align: center;">账户状态
                    </th>
                </tr>
                </thead>
                <tbody>

                <c:if test="${virtualStatus == '50'}">
                    <tr>
                        <td style="text-align: center;"><c:out value="${virtualAccount}"/></td>
                        <td style="text-align: center;"><c:out value="${accountBankName}"/></td>
                        <td style="text-align: center;">正常</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>


    <div class="portlet colors">
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"><fmt:message
                    key="collectionStatus"/> </span>
            </div>
        </div>
        <div class="portlet-row">
            <table class="dataTable table-striped table-hover table-border">
                <tr>
                    <td><fmt:message key="collectionStatus_${caseSum.displayFlag}"/></td>
                </tr>
            </table>
        </div>
    </div>


    <c:set var="Parallel" value="${isCaseView}"/>
    <c:if test="${Parallel != 'Y'}">
        <!-- BEGIN portlet Case parallel status-->
        <div class="portlet colors">
            <!-- BEGIN Category Title-->
            <div class="portlet-title">
                <div class="caption">
                    <i class="fa-home"></i><span id="table_title"><fmt:message
                        key="CaseParallelStatus"/> </span>
                </div>
            </div>
            <!-- END Category Title-->
            <div class="portlet-row">
                <table class="dataTable table-striped table-hover table-border">
                    <c:if test="${parallelCount==0 }">
                        <tbody>
                        <tr>
                            <td colspan="3"><fmt:message key="noParallelTask"/></td>
                        </tr>
                        </tbody>
                    </c:if>
                    <c:if test="${parallelCount!=0 }">
                        <thead>
                        <tr>
                            <th width=10%><fmt:message key="taskCategoryNameCn"/></th>
                            <th width=10%><fmt:message key="PositionName"/></th>
                            <th width=15%><fmt:message key="UserID"/></th>
                        </tr>
                        </thead>
                        <tbody>

                        <c:forEach var="task" items="${taskList}" varStatus="vt">
                            <tr>
                                <td><c:out value="${task.taskCategory}"/></td>
                                <td><c:out value="${task.position}"/></td>
                                <td><c:out value="${task.userid}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </c:if>
                </table>
            </div>
        </div>
        <!-- end portlet Case parallel status-->
    </c:if>


    <!-- BEGIN portlet Collection script-->
    <div class="portlet colors">
        <!-- BEGIN Category Title-->
        <div class="portlet-title">
            <div class="caption">
                <i class="fa-home"></i><span id="table_title"><fmt:message
                    key="CollectionScript"/></span>
            </div>
        </div>
        <!-- END Category Title-->
        <div class="portlet-row">

            <table class="dataTable table-striped table-hover table-border">
                <thead>
                <tr>
                    <th width=20%><fmt:message key="CollectionScripttemplate"/></th>
                    <th><fmt:message key="CollectionScriptContent"/></th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="scriptList" items="${scriptList}" varStatus="vt">
                    <tr>
                        <td><c:out value="${scriptList.contentTemplateName}"/></td>
                        <td><c:out value="${scriptList.contentTemplateDocument}"/>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <!-- end portlet Collection script-->
</div>
<div style="height:30%"></div>

<!-- END PAGE -->
</div>
<!-- END CONTAINER -->
</body>
<!-- END BODY -->
</html>