<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="collectionCaseQuery"/>";
 	
 	function goPage(caseId,contractNo)
 	{
 		var url = "<%=basePath%>base/SMECaseQuery/caseview.jsp?objectName=SMECase&objectEvent=CaseView";
 	    window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
 	}
</script>
<!-- <div style="height:30px;float:right;">
 <a class="btn blue" href="./caseQuery.jsp?objectName=TeleCaseQuery&objectEvent=View&queryType=CollectionCase"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
</div> -->
<%@ include file="/basepage/module/datalist_footer.jsp" %>
<table class="dataTable table-striped table-hover table-border" style="text-align:center;">
	<thead>
		<tr>
		<th width='325px'>#</th>
	    <c:set var="_fields" value="${resultFields}" />
	    <c:forEach var="_hdr" items="${resultFields}" begin="3">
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
			<a href="javascript:goPage('<c:out value="${_row['CASE_ID']}" />', '<c:out value="${_row['CONTRACT_NO']}" />')"><fmt:message key="View" /></a>
			</td>
		<c:forEach var="_hdr" items="${_row}" varStatus="rowLine" begin="3">		
	 	<c:if test="${rowLine.index>=0}">
		  <td>
						<div title="<c:out value="${_hdr.value}"/>" 
								<c:if test="${rowLine.index==2||rowLine.index==9||rowLine.index==11||rowLine.index==12||rowLine.index==17}"> 
									style="white-space:nowrap;width:60px;overflow:hidden;text-overflow:ellipsis;"
								</c:if>>
		  							<c:out value="${_hdr.value}"/>
			  			</div>
		  			</td>
		  </c:if>
		</c:forEach>
		</tr>
	</c:forEach>
	
</tbody>
<tr >
 <td style="align:right;" colspan="4" >
  <a class="btn blue" href="./SMEAgentCaseQuery.jsp?objectName=SMEAgentCaseQuery&objectEvent=View&queryType=SMEAgentCase"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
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


