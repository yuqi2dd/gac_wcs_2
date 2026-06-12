<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = '<fmt:message key="approvalList"/>';
 	function reject(){
 		if(window.confirm('<fmt:message key="Reject"/>?')){
 		    form1.action="<%=basePath%>process.jsp?objectName=OutCaseDefer&objectEvent=Reject";
 			form1.submit();
 		}
 	}
 	
 	function approve(){
		var isCheck='<c:out value="${isCheck}"/>';
		if("Y"==isCheck){
			var approver=document.getElementById("approver").value;
			if(approver==null||""==approver){
				alert('审批人不可为空。如无法选择审批人，请联系系统管理员！');
				return;
			}
		}
 		if(window.confirm('<fmt:message key="Approve"/>?')){
 			form1.action="<%=basePath%>process.jsp?objectName=OutCaseDefer&objectEvent=Approve";
 			form1.submit();
 		}
 	}
 	
 	function viewCaseInfo(caseId,contractNo){
 	
	   var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
      // window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
      	url = url + "&caseId="+caseId +"&contractNo="+contractNo;
       parent.showDialog(window,1100,680,"caseInfo",url);
    }
</script>
<form name="form1" action="" method="post">
<input type="hidden" name="procInstId" value="<c:out value="${procInst.procInstId}"/>"/>
<input type="hidden" id="caseId"  name="caseId" value="<c:out value="${procInst.caseId}"/>"/>
<input type="hidden" id="isCheck"  name="isCheck" value="<c:out value="${isCheck}"/>"/>

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>	
			<td width="200" align="right">合同号：</td>
			<td>&nbsp;<a  href="javascript:viewCaseInfo('<c:out value="${procInst.caseId}"/>', '<c:out value="${procInst.contractNo}"/>')"><c:out value="${procInst.contractNo}"/></a></td>
		</tr>
		<tr>
			<td width="200" align="right">退案日期：</td>
			<td>&nbsp;<c:out value="${procInst.memo}"/></td>
		</tr>
		<c:if test="${isCheck == 'Y'}">
			<tr>
				<td width="200" align="right">审批人：</td>
				<td>
					<select name="approver"  id="approver">
						<c:forEach items="${userList}" var="user">
							<option value="<c:out value="${user.userId}"/>"><c:out value="${user.userNameI18N}"/></option>
						</c:forEach>
					</select>
				</td>
			</tr>
		</c:if>
		<tr>
			<td width="200" align="right"><fmt:message key="ApprovalMemo"/>：</td>
			<td>&nbsp;<textarea name="comments" rows="10" cols="45" id="comments"></textarea> </td>
		</tr>
</tbody>
</table>
</form>
<div class="form-actions">
   <%-- <button type="button" class="btn colors" onclick="window.location.href='orgnew.jsp?objectName=Org&objectEvent=PreAdd&parentOrgId=<c:out value="${record.orgId}"/>'"><fmt:message key="Add"/></button>   --%> 
  <button type="submit" onclick="approve();" class="btn colors"><fmt:message key="Approve"/></button>
  <button type="button" onclick="reject();" class="btn colors"><fmt:message key="Reject"/></button>
  <a class="btn colors" href="<%=basePath %>base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=OutDeferQuery"><fmt:message key="Back"/></a>
</div>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th width="20%"><fmt:message key="NodeName"/></th>
			<th width="20%"><fmt:message key="UserID"/></th>
			<th width="20%"><fmt:message key="applyDd"/></th>
			<th>备注</th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="trace" items="${traceList}" varStatus="vt">
		<tr>
			<td><c:out value="${trace.nodeDefName }"/></td>
			<td><c:out value="${trace.handleUser}"/></td>
			<td><c:out value="${trace.handleTime}"/></td>
			<td><c:out value="${trace.comments}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>