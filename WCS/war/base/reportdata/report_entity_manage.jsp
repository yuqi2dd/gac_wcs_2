<%@ include file="/basepage/module/datalist_header.jsp" %>
  <style>
	#orgIframe {margin-left: 10px;}
  </style>
<script type="text/javascript">
var TABLE_NAME = "";
function getDiv(divName){
var divID = divName + "_div";
        if(document.getElementById(divID).style.display == 'none'){
			document.getElementById(divID).style.display = 'block';
		}else{
			document.getElementById(divID).style.display = 'none';
		}
}
</script>
<TABLE class="dataTable table-striped table-hover">
	<TR>
		<TD width=30% align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">
			<c:forEach items="${reportCategorys}" var="reportCategory">
			<c:set var="reportCategoryId" value="${reportCategory.reportCategoryId}" ></c:set>
			<li style="margin-left: 10px;font-size: 15px">
			<button type="button" onclick="getDiv('<c:out value="${reportCategoryId}"/>')" style="border-width: 0;
					margin-left:1px;padding: 2px 4px;font-size: 11px;color: white;background-color: #1da0fe;" >>></button>                              
			<c:out value="${reportCategory.reportCategoryNameI18N}" /></li>
			<div id="<c:out value="${reportCategoryId}"/>_div">
				<c:forEach  items="${reportTypes}"  var="reportType">
					<c:set var="rcId" value="${reportType.reportCategoryId}" ></c:set>
			   		<c:if test="${reportCategoryId == rcId}">
			   		<li><A href="<%=basePath %>base/reportdata/conditions.jsp?objectName=Report&objectEvent=ReportPeriod&reportTypeId=<c:out value="${reportType.reportTypeId}" />&reportCategoryId=<c:out value="${reportType.reportCategoryId}"/>" target="orgIframe" style="text-decoration:none;color: #4d90fe;font-size: 13px"><span style="margin-left: 35px; "><c:out value="${reportType.reportTypeNameI18N}"/></span></A></li>
				 	</c:if>
				</c:forEach>
				</div>
			</c:forEach>
		</TD>
		<TD  width=70%  align=left valign=top><IFRAME ID="orgIframe" Name="orgIframe" FRAMEBORDER=0 SCROLLING=NO width=100%  height=580px SRC="" ></IFRAME></TD>
	</TR>
</TABLE>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
