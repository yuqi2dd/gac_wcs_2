
<%@ include file="/base/IncludeTop.jsp"%>
<script>
	function getReturnData(){
		var txt = document.getElementById('txtName').value;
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
				<td><span><fmt:message key="List" /></span><br>
				<select id="txtName" name="txtName">
					<option value="PEER">peer</option>
					<option value="POSITION">Assigned Position</option>
					<option value="USER">Assigned User</option>
					<option value="HIGHER">Higher Level</option>
				</select></td>
			</tr>
		</table>
		</td>
	</tr>
</table>
</body>
