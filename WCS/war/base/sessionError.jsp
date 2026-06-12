<%@ page import="workbench.utils.ResourceBundleUtil, workbench.exceptions.global.exceptions.CommonException"%>
<%
 	String TABLE_COLOR= "red"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "404";
 	
 	function goLogin(){
		var o = window.parent;
		if(o == null)
			window.location.href="<%=basePath%>";
		else
			window.parent.location.href="<%=basePath%>";
	}
	jQuery(document).ready(function() {
			var i = 4;             
			setInterval(function(){
			 if(i == 0) {                     
			      goLogin();              
			 }                 
			document.getElementById("seconds").innerHTML = i--;
			},1000);
	   	});
</script>
<table class="dataTable table-striped table-hover table-border">
	<tbody align="center">
		<tr>
			<td>
			<br/>
			<fmt:message key="sessionLost"/><a href='javascript:goLogin()'><fmt:message key="Login"/></a>
			<br/>
			<span id="seconds">5</span><fmt:message key="countSeconds"/>
			</td>
		</tr>
	</tbody>
</table>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>