
<%@ include file="/base/IncludeTop.jsp"%>
<script>
	function insertText(){
		var txt = document.getElementById('txtName').value;
		var type = '<c:out value="${type}"/>';
		window.opener.insertText(txt,type);
		window.close();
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
	<tr>
		<td align="center"><input type="button" class="button" name="OK"
			value="<fmt:message key="Submit" />" onClick="insertText()" />&nbsp;&nbsp;<input type="button" class="button" name="Cancel"
			value="<fmt:message key="Cancel" />" onClick="window.close();" /></td>
	</tr>
</table>
</body>
