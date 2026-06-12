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
			if(document.getElementById("approver").value == ''){
				alert('<fmt:message key="checkUser" /><fmt:message key="NotNull" />');
				return false;
			}
			var rules = {
				formName:'form1',
				deferReason:{minLength: 0,maxLength:500,type:"string"}
			};
			if(!validateField(rules)){
				alert("rules false");
				return false;
			}

			form1.submit();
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
	action="<%=basePath%>collection/outsorc/outsourceDeferApply.jsp?objectName=OutCaseDefer&objectEvent=Apply">
	<input type="hidden" id="deferDate"  name="deferDate" value="<c:out value="${deferDate}"/>"/>
	<input type="hidden" id="caseIds"  name="caseIds" value="<c:out value="${caseIds}"/>"/>
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
			<tr>
				<td><fmt:message key="ProlongDate"/></td>
				<td><c:out value="${deferDate}"/></td>
			</tr>
			<tr>
				<td><fmt:message key="checkUser" /></td>
				<td>
					<select name="approver"  id="approver">
						<c:forEach items="${userList}" var="user">
							<option value="<c:out value="${user.userId}"/>"><c:out value="${user.userNameI18N}"/></option>
						</c:forEach>
					</select>
				</td>
			</tr>
			<tr>
				<td>±¸×¢</td>
				<td><textarea name="deferReason" rows="4" cols="40" id="deferReason"></textarea></td>
			</tr>
		</tbody>
	</table>
</form>
</div>
	<script>
		jQuery(document).ready(function() {
			var t = "<c:out value="${type}"/>";
			if(t=="saved"){
				parent.closeDialog();
				parent.handleReturn("success");
			}
		});
	</script>
</body>
</html>