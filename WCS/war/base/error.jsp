<%@ page import="workbench.utils.ResourceBundleUtil, workbench.exceptions.global.exceptions.CommonException"%>
<%
 	String TABLE_COLOR= "red"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "404";
 	var TABLE_NAME = "<fmt:message key="ErrorPoint"/>";
 	
 	function goLogin(){
		var o = window.parent;
		if(o == null)
			window.location.href="<%=basePath%>";
		else
			window.parent.location.href="<%=basePath%>";
	}
	jQuery(document).ready(function() {
	   		try{
	   			parent.showWait(false);
	   		}catch(err){}
	   	});
</script>
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td style="line-height:50px;">
	<%

	Exception exception = (Exception) request.getAttribute("ex");
    String title = ResourceBundleUtil.getErrorCode("message.error.title");
 
 
	out.write(title);
	out.write("<br/>");
	out.write(ResourceBundleUtil.getErrorCode("message.error.root_cause"));
	out.write(": ");
	out.write(ResourceBundleUtil.getErrorMessage(exception));
	if(exception != null){
		if(exception.getMessage()!=null && exception.getMessage().equals("auth.err_invalid_user")){
			out.write("<br/><a href='javascript:goLogin()'>Return</a>");
		}
	}
%>
			</td>
		</tr>
	</tbody>
</table>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>


<body onload="init();">

</body>