<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<script type="text/javascript">
	
	function getReturnData(){
 		if(document.getElementById("psAssignTo").value == ''){
 			alert('请选择专员!');
 			return false;
 		}
 		
		form1.submit();
	}
</script>
<body>
<form name="form1" action="<%=basePath%>base/task/reassign/reassignPS.jsp?objectName=ReassignTask&objectEvent=ReassignPS" method="post">

<input type="hidden"  name="caseType" value="<c:out value="${caseType}"/>"/>
<input type="hidden"  name="bpName" value="<c:out value="${bpName}"/>"/>
<input type="hidden"  name="province" value="<c:out value="${province}"/>"/>
<input type="hidden"  name="city" value="<c:out value="${city}"/>"/>
<input type="hidden"  name="region" value="<c:out value="${region}"/>"/>
<input type="hidden"  name="taskUser" value="<c:out value="${taskUser}"/>"/>
<input type="hidden"  name="psName" value="<c:out value="${psName}"/>"/>

<input type="hidden"  name="taskIds" value="<c:out value="${taskIds}"/>"/>
<input type="hidden"  name="selectAll" value="<c:out value="${selectAll}"/>"/>


<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td width="20%">重分配给专员:</td>
			<td>
				<select name="psAssignTo" id="psAssignTo">
			    <c:forEach items="${psList}" var="ps">
			    	<option value='<c:out value="${ps[0]}"/>'><c:out value="${ps[1]}"/></option>
			    </c:forEach>
			    </select>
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
         	parent.parent.handleReturn("Refresh");
         }
      });
</script>
</body>
</html>