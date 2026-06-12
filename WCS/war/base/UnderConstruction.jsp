<%
 	String TABLE_COLOR= "red"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "404";
 	var TABLE_NAME = "Oops! You're lost.";
</script>
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td style="line-height:100px;">
				<div style="font-size:50px;">404 ! </div>
				<div style="font-size:30px;">ERROR: page not found!</div>
			</td>
		</tr>
	</tbody>
</table>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
