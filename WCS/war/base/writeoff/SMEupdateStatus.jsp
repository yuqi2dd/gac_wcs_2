<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">

<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp" %>
<script>
jQuery(function() {
	$("#writeoffStatus").each(function() {
	var val = <c:out value="${status}"/> - 1;
	$(this).find("option").eq(val).attr("selected", "selected");
	});
})
</script>
<script language="javascript">
function getReturnData(){
	form1.submit();
}
</script>
</head>

<body>
<div class="page-content">
	<div class="portlet colors">
		<div class="portlet-row">
			<form id="form1" name="form1" method="post"
				action="SMEupdateStatus.jsp?objectName=SMEWriteOff&objectEvent=UpdateStatus">
				<input type="hidden" name="writeoffId"
					value="<c:out value="${param['writeoffId']}"/>" />
				<table>
					<td><fmt:message key="WriteoffStatus" />
					</td>
					<td><select name="writeoffStatus" id="writeoffStatus">
							<option value="1"><fmt:message key="writeoff.status1"/></option>
							<option value="2"><fmt:message key="writeoff.status2"/></option>
							<option value="3"><fmt:message key="writeoff.status3"/></option>
							<option value="4"><fmt:message key="writeoff.status4"/></option>
					</select></td>
				</table>
			</form>
		</div>
	</div>
</div>

<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	     	parent.parent.handleReturn("Refresh");
         	
         }
      });
</script>