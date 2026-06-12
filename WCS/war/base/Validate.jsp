<%
	if(!request.getLocale().getLanguage().equals("")){
		String en = request.getLocale().getLanguage();

	%>
		<script language="JavaScript" src="<%=basePath%>base/js/Validate/validate_zh.js"></script>
	<%}else{%>
		<script language="JavaScript" src="<%=basePath%>base/js/Validate/validate_zh.js"></script>
	<%}
%>

<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>