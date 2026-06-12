<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = '<fmt:message key="agentPhoneCategory" />';
 	
</script>

<table class="dataTable table-striped table-hover table-border " style="">
	<thead>
		<th style="width: 100px"><a class="btn blue" href="phoneCategorynew.jsp?objectName=AgentPhone&objectEvent=PreAddPhoneCategory"><span class="fa-plus"></span>New</a>
		</th>
		<th><fmt:message key='taskCategoryId'/></th>
		<th><fmt:message key='AgentPhone.phoneNo'/></th>
	</thead>
	<tbody>
		<c:forEach var="map" items="${phoneCateList}" varStatus="vs">
			<tr>
				<td>
			 <a onclick="del();"  href="phoneCategoryList.jsp?objectName=AgentPhone&objectEvent=DelPhoneCategory&id=<c:out value="${map['id']}"/>"><fmt:message key="delete" />
				</td>
				<td><c:out value="${map['task_category_name_cn']}"/></td>
				<td><c:out value="${map['PHONE']}"/>	</td>
			</tr>
		</c:forEach>
	</tbody>
</table>
<a class="btn blue" href="agentPhonelists.jsp?objectName=AgentPhone&objectEvent=ViewList"><<<fmt:message key="backToagentPhone" /></a>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>