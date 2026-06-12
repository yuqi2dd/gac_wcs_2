<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="javascript">
		function getReturnData(){
			if("<c:out value="${hasApplied}"/>"=="true"){
				alert('<fmt:message key="ApplicationHasBeenSubmited"/>');
				return false;
			}
			else{
				form1.submit();
			}
		}
		
		function submitForm(){
			form1.submit();
		}
	</script>
</head>

<body>
<!-- BEGIN Category Title-->
<div class="portlet-row">
<form name="form1" id="form1"  method="post"
	action="<%=basePath%>collection/litiga/litiCloseApply.jsp?objectName=LitigaCaseQuit&objectEvent=ApplyCloseLiti">
	<input type="hidden" id="caseId"  name="caseId" value="<c:out value="${caseId}"/>"/>
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
			<tr>
				<td><fmt:message key="CaseSum.contractNo"/></td>
				<td><c:out value="${contractNo}"/></td>
			</tr>
			<tr>
				<td><fmt:message key="Approver"/></td>
				<td>
					<select name="approver" id="approver">
				    <c:forEach items="${userList}" var="user">
				    	<option value="<c:out value="${user.userId}"/>"><c:out value="${user.userNameI18N}"/></option>
				    </c:forEach>
				    </select>
				</td>
			</tr>
			<tr>
				<td><fmt:message key="closeReason"/></td>
				<td>
					<select id="reason" name="reason">
						<option value="调解结案"/>调解结案</option>
						<option value="撤诉结案"/>撤诉结案</option>
						<option value="执行结案"/>执行结案</option>
						<option value="保全结案">保全结案</option>
						<option value="其他"/>其他</option>
					</select>
				</td>
			</tr>
			
			<!-- 备注AddByChaiLinglu20150504 -->
			<tr>
				<td><fmt:message key="memo"/></td>
				<td>
					<textarea rows="3" cols="20" id="memo" name="memo"></textarea>
				</td>
			</tr>
		</tbody>
	</table>
</div>
</form>
	<script>
		jQuery(document).ready(function() {    
	         var t = "<c:out value="${type}"/>";
	         if(t=="saved"){
	         	parent.closeDialog();
	         	parent.handleReturn("Refresh");
	         }else if(t=="hasApplied"){
	        	 if(confirm('<fmt:message key="ApplicationHasBeenSubmited"/>')){
	        		 parent.closeDialog();
	 	         	parent.handleReturn("Refresh");
	        	 }else{
	        		parent.closeDialog();
	 	         	parent.handleReturn("Refresh");
	        	 }
	         }
	      });
	</script>
</body>
</html>