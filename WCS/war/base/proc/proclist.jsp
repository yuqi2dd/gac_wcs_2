<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "Process Definition";
 	var nodeId = 0;
 	var procDefKey = "";
 	function selectPriv(procKey,idx){
 		nodeId = idx + 1;
 		procDefKey = procKey;
 		parent.showDialog(window,400,300,"Privilege","<%=basePath%>base/proc/approvalType.jsp");
 	}
 	function handleReturnData(data){
		$("#nodeDefKey").val($("#"+procDefKey+"nodeKey_"+nodeId).val());
		$("#nodePrivilege").val(data);
		parent.closeDialog();
		form1.submit();
	}
</script>
<link href="<%=basePath%>ui/css/proclist.css" rel="stylesheet" type="text/css"/>
<form name="form1" action="proclist.jsp?objectName=Process&objectEvent=Privilege" method="post">
	<input type="hidden" name="nodeDefKey" id="nodeDefKey" value=""/>
	<input type="hidden" name="nodePrivilege" id="nodePrivilege" value=""/>
	<c:forEach var="_row" items="${procList}" varStatus="vt">
	<div class="procdiv">
		<ul class="ulflow">
			<li class="procname"><c:out value="${_row.procDefNameCn}" /><br/>
				<c:out value="${_row.procDefNameEn}" />
			</li>
		<c:forEach var="node" items="${_row.nodeList}" varStatus="vt2">
			<li class="nodename">
				<i class="node-icon" title="<c:out value="${node.nodePrivilege}" />">&nbsp;</i><i class="<c:if test="${!vt2.last}">node-line</c:if><c:if test="${vt2.last}">node-line-end</c:if>"><c:if test="${!vt2.last}"><a style="display:block;color:#27A9E3;" class="fa-key" href="javascript:selectPriv('<c:out value="${_row.procDefKey}"/>',<c:out value="${vt2.index}"/>)">Privilege</a></c:if><c:if test="${vt2.last}">&nbsp;</c:if></i>
				<c:out value="${node.nodeDefNameCn}" /><br/>
				<c:out value="${node.nodeDefNameEn}" /><br/>
				<c:out value="${node.nodePrivilege}" />
				<input type="hidden" id="<c:out value="${_row.procDefKey}"/>nodeKey_<c:out value="${vt2.index}"/>" value="<c:out value="${node.nodeDefKey}"/>"/>
			</li>
		</c:forEach>
		</ul>
		&nbsp;
	</div>
	</c:forEach>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>