<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="litigationQuery"/>";
 function goPage(data)
{
	var caseId=data.split(",")[0].split("=")[1];
	var contractNo=data.split(",")[6].split("=")[1];
	var url = "<%=basePath%>base/SMECaseQuery/caseview.jsp?objectName=SMECase&objectEvent=CaseView";
    window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
}
 	
 	
</script>

<%@ include file="/basepage/module/datalist_footer.jsp" %>
<!-- <div style="height:30px;float:right;">
 <a class="btn blue" href="./caseQuery.jsp?objectName=TeleCaseQuery&objectEvent=View&queryType=CollectionCase"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
</div> -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 120px">		    
		    </th>
	    <c:set var="_fields" value="${resultFields}" />
	    <c:forEach var="_hdr" items="${resultFields}">
			<th style="width: 325px;"><fmt:message key="${_hdr}"/></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="javascript:goPage('<c:out value="${_row}" />')"><fmt:message key="View" /></a>
			</td>
		<c:forEach var="_hdr" items="${_row}" varStatus="rowLine">		
	 	<c:if test="${rowLine.index>=1}">
		  <td style="word-break:break-all;word-wrap:break-word;">
		   <c:out value="${_hdr.value}"/>
		  </td>
		  </c:if>
		</c:forEach>
		</tr>
	</c:forEach>
	
</tbody>
<tr >
 <td style="align:right;" colspan="2" >
  <a class="btn blue" href="./SMELitigationQueryResult.jsp?objectName=SMELitigationQuery&objectEvent=DoQuery&queryType=SMELitigationCase"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
 </td>
</tr>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>


