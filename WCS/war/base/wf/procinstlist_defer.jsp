<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<fmt:setLocale value='zh_CN'/>
<script>

 	var TABLE_NAME = "<fmt:message key="approvalList"/>";
	function checkAll(obj,target){
		var val = obj.checked;
		var selIndex = document.getElementsByName(target);
		var sel = false;
		for(var i=0;i<selIndex.length;i++){
			selIndex[i].checked = val;
		}
	}

	function approve(){
		var chk = document.getElementsByName("procInstIdList");
		var chkStatus=false;
		for(var i=0;i<chk.length;i++){
			if(chk[i].checked ==true){
				chkStatus=true;
			}
		}
		if(chkStatus==true){
			var url = "<%=basePath%>base/waiveOff/import/preApproveWaiveOff.jsp?objectName=FeeWaiveoff&objectEvent=PreBatchWaiverImportApprove";
			form1.action = url;
			form1.submit();
		}
		else{
			alert("请至少勾选一条审批件");
		}
	}

	function viewCaseInfo(caseId,contractNo){

		var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
		// window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
		url = url + "&caseId="+caseId +"&contractNo="+contractNo;
		parent.showDialog(window,1100,680,"caseInfo",url);
	}

</script>

<form name="form1" action="accountexportlist.jsp?objectName=WriteOff&objectEvent=PreExportAccount" method="post">
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<c:if test="${isImport=='Y'}">
				<th style="width:30px;"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'procInstIdList');" /></th>
			</c:if>
			<th>#</th>
			<th><fmt:message key="title"/></th>
			<th><fmt:message key="contractNo"/></th>
			<th><fmt:message key="applyMan"/></th>
			<th>外包日期</th>
			<th>退案日期</th>
			<th><fmt:message key="createDate"/></th>
			<th><fmt:message key="lastApproveDate"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<std:urlencode var="_pkValue" value="${_row[0][thisObj.dsMeta.pkField]}" />
			<c:if test="${isImport=='Y'}">
				<td><input type="checkbox" id="<c:out value="${_pkValue}"/>" name="procInstIdList" value="<c:out value="${_pkValue}"/>"></td>
			</c:if>
			<td>
			<a href="<%=basePath%><c:out value="${procDefMap[_row[0].procDefKey].approveUrl}"/>&procInstId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			</td>
			<td><c:out value="${_row[0].title}"/></td>
			<%--<td><c:out value="${_row.contractNo}"/></td>--%>
			<td>&nbsp;<a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
			<td><c:out value="${_row[0].applyMan}"/></td>
			<td><c:out value="${_row[1]}"/></td>
			<td><c:out value="${_row[0].memo}"/></td>
			<td><c:out value="${_row[0].createDate}"/></td>
			<td><c:out value="${_row[0].lastApproveDate}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
</form>
<%@ include file="/basepage/module/datalist_footer.jsp" %>