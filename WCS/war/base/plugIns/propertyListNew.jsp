
<%@ include file="/base/IncludeTop.jsp"%>
<script>
	function getReturnData(){
		var txt = document.getElementById('txtName').value;
		var type = '<c:out value="${type}"/>';
		return txt;
	}
</script>
<body topmargin="0" leftmargin="0" >
<table height="100%" cellSpacing="0" cellPadding="0" width="100%"
	border="0" align="top">
	<tr>
		<td>
		<table cellSpacing="0" cellPadding="0" align="center" border="0">
			<tr>
				<td><span><fmt:message key="EntityProperty" /></span><br>
				<select id="txtName" name="txtName">
					<c:forEach items="${props}" var="prop">
						<option value="<c:out value="${prop.name}" />"><c:out
							value="${prop.showName}" /></option>
					</c:forEach>
				</select></td>
			</tr>
		</table>
		</td>
	</tr>
</table>
</body>
