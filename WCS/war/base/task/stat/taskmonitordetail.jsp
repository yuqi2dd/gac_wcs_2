<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script>
	jQuery(function(){
	$("#categoryList").hover(function(){
		$(this).addClass("selected");
		$(this).children("a:eq(0)").addClass("h2-tit");
		$(this).children("ul").show();
	},function(){
		$(this).removeClass("selected");
		$(this).children(".tit").removeClass("h2-tit");
		$(this).children("ul").hide();
	})

})

function goPage(taskId,caseId,categoryId,contractNo,contractId)
{
	var url = "<%=basePath%>base/task/stat/caseview.jsp?objectName=AgentCaseManager&objectEvent=QueryCase"
   	url = url + "&taskId="+taskId +"&caseId="+caseId 
    	+ "&categoryId="+categoryId +"&contractNo="+contractNo+"&contractId="+contractId;
    
    window.open(url);
}
function beforeGoPage(search){
	var taskCategoryId = search.getQuery("taskCategoryId");
    if(taskCategoryId == null)
    	search = search + "&taskCategoryId="+$("#taskCategoryId").val();
	return search;
}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content" style="padding:0px;">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
   <div class="portlet-row page-bar">
         <%@ include file="/basepage/bar/pager_bar.jsp" %>
    </div>
	<div class="portlet-row">
    <!-- TASK LIST BEGIN -->                    
	<table class="dataTable table-striped table-hover table-border" >
		<thead>
			<tr>
			    <th style="font-weight:normal;font-size:12px;">#</th>
				<th align="center"><fmt:message key="CaseSum.bpMain.businessPartnerNme"/></th>
				<th align="center"><fmt:message key="jlFlag"/></th>
				<th align="center"><fmt:message key="overdueDD"/></th>
				<th align="center"><fmt:message key="riskCode"/></th>
				<th align="center"><fmt:message key="CaseSumNew.scoreCard"/></th>
				<th align="center"><fmt:message key="CaseSum.totalOdAmt"/></th>
				<th align="center" style="width:60px;"><fmt:message key="AssetStyle"/></th>
				<th align="center"><fmt:message key="contractNo"/></th>
				<th align="center"><fmt:message key="stateCde"/></th>
				<th align="center"><fmt:message key="CaseSum.cityNme"/></th>
				<th align="center"><fmt:message key="ActionCode"/></th>
				<th align="center"><fmt:message key="handler"/></th>
				<th align="center"><fmt:message key="RuTask.userId"/></th>
				<th align="center"><fmt:message key="CaseSum.lstActionTime"/></th>
				<th align="center"><fmt:message key="FinancedAmt"/></th>
				<th align="center"><fmt:message key="principalOsAmt"/></th>
				<th align="center"><fmt:message key="Task.createTime"/></th>
				<th align="center"><fmt:message key="CashDepositPct"/></th>
				<th align="center"><fmt:message key="CaseSumNew.ptpResult"/></th>
				<th align="center" style="width:24px;"><fmt:message key="repossStatus"/></th>
				<th align="center"><fmt:message key="absFlag"/></th>
				<c:if test="${outsflag== 'Y'}">
				<th align="center"><fmt:message key="OutsourcingFlag"/></th>
				</c:if>
				<c:if test="${ptpTimeFlag== 'Y'}">
				<th align="center"><fmt:message key="ptpTime"/></th>
				</c:if>
			</tr>
			
		</thead>
		<tbody>
    	<c:forEach var="_row" items="${thisObj.pager.pageData}"  varStatus="vt">
			<tr>
				<td width=30 height=25 align="center">
					<a href="javascript:goPage('<c:out value="${_row.taskId}" />','<c:out value="${_row.caseId}" />','<c:out value="${_row.taskCategoryId}" />','<c:out value="${_row.contractNbr}" />','<c:out value="${_row.contractId}" />')">
						<fmt:message key="doTask"/>
					</a>
				</td>
				<td align="center">
				<div title="<c:out value="${_row['bpName'] }"/>" align="center" style="width:55px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				<c:out value="${_row['bpName'] }"/></div>
				</td>
				<td align="center" <c:if test="${_row['jlFlag']== 'Y'}">class="tdRed"</c:if>><c:out value="${_row['jlFlag'] }"/></td>
				<td align="center"><c:out value="${_row['totalODDays'] }"/></td>
				<td align="center"><c:out value="${_row['riskLevel'] }"/></td>
				<td align="center"><c:out value="${_row['scoreCard'] }"/></td>
				<td align="center"><c:out value="${_row['totalODAmt'] }"/></td>
				<td align="center">
					<div title="<c:out value="${_row['carStyle'] }"/>" align="center" style="width:60px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
					<c:out value="${_row['carStyle'] }"/>
					</div>
				</td>
				<td align="center"><c:out value="${_row['contractNbr'] }"/></td>
				<td align="center">
				    <div title="<c:out value="${_row['provinceNme'] }"/>" align="center" style="width:42px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				    <c:out value="${_row['provinceNme'] }"/></div></td>
				<td align="center">
				   <div title="<c:out value="${_row['cityNme'] }"/>" align="center" style="width:42px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				    <c:out value="${_row['cityNme'] }"/></div></td>
				<td align="center">
				   <div title="<c:out value="${_row['lstActionName'] }"/>" align="center" style="width:42px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"><c:out value="${_row['lstActionName'] }"/></div></td>
				<td align="center"><c:out value="${_row['handler'] }"/></td>
				<td align="center"><c:out value="${_row['userId'] }"/></td>
				<td align="center">
				<div title="<c:out value="${_row['lstActionTime'] }"/>" align="center" style="width:78px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				 <fmt:formatDate value="${_row['lstActionTime']}" pattern="MM-dd HH:mm" /></div>
				</td>
				<td align="center"><c:out value="${_row['financialAmt'] }"/></td>
				<td align="center"><c:out value="${_row['NonreceivablePrin'] }"/></td>
				<td align="center">
					<div title="<c:out value="${_row['createTime'] }"/>" align="center" style="width:78px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
						<fmt:formatDate value="${_row['createTime']}" pattern="MM-dd HH:mm" /></div>
				</td>
				<td align="center"><c:out value="${_row['DownpaymentPro'] }"/></td>
				<td align="center"><c:out value="${_row['KPTPFlag'] }"/></td>
				<td <c:if test="${_row['repossStatus']== 'ÒÑÊÕ³µ'}">class="tdRed"</c:if>>
				<div title="<c:out value="${_row['repossStatus'] }"/>" align="center" style="width:26px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				<c:out value="${_row['repossStatus'] }"/>
				</div>
				</td>
				<c:choose>
				<c:when test="${_row['absFlag']=='Y'}">
				  <td align="center" class="tdRed"><c:out value="${_row['absFlag'] }"/></td>
				</c:when>
				 <c:otherwise>
				   <td align="center"><c:out value="${_row['absFlag'] }"/></td>
				</c:otherwise> 
				 </c:choose> 
				<c:if test="${outsflag== 'Y'}">
				   <c:choose>
			         <c:when test="${_row['outsourceFlag']=='A'}">
					   <td align="center" class="tdRed">Y</td>
					 </c:when>
					 <c:otherwise>
					   <td align="center">N</td> 
					 </c:otherwise>
					 </c:choose>
				</c:if>
				
				<c:if test="${ptpTimeFlag== 'Y'}">
				   <td align="center"><c:out value="${_row['ptpTime'] }"/></td>
				</c:if>
			</tr>
		</c:forEach>
		</tbody>
	</table>
    <!-- TASK LIST END -->    
	</div>
	<!-- Pager bat BEGIN -->
    <div class="portlet-row page-bar">
         <%@ include file="/basepage/bar/pager_bar.jsp" %>
    </div>
	<!-- Pager bat END -->
    <!-- END PAGE -->
   </div>
</div>
   <!-- END CONTAINER -->
</body>
<!-- END BODY -->
</html>
    
