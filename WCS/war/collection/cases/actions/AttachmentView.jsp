<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
		function getReturnData(rDiag){
		form1.submit();
		rDiag.type="SUBMIT"; 

	}
</script>
	<table width="100%" border="0">
		<tr VALIGN="top" height=30>
			<td VALIGN="top" height="10">
				<table width="100%" border="0">
					<tr>
			        	<td>
					        <iframe marginWidth="0" marginheight="0" frameborder="0"
					    		src="<%=basePath%>collection/cases/actions/AttachmentList.jsp?objectName=Attachment&objectEvent=Attachment&caseId=<c:out value='${caseId}'/>";
						 		width="100%" height="560" scrolling="auto" name="listFrame" id="listFrame" >
						 	</iframe>
					 	</td>
				 	</tr>
				</table>
			</td>
		</tr>
	</table>
<form id="form1" name="form1"   action="<%=basePath%>collection/cases/actions/AttachmentView.jsp?objectName=Attachment&objectEvent=ConfirmClose" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
</form>	
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         }
      });
</script>


<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>