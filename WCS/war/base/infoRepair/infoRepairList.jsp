<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<fmt:message key='infoRepairList'/>";
 	
</script>

<table class="dataTable table-striped table-hover table-border " style="">
	<thead>
		<th style="width: 100px"><a class="btn blue" href="infoRepairNew.jsp"><span class="fa-plus"></span>New</a>
		</th>
		<th><fmt:message key='dataType'/></th>
		<th><fmt:message key='stateName'/></th>
		<th><fmt:message key='cityName'/></th>
		<th><fmt:message key='townArea'/></th>
		<th><fmt:message key='villageStreet'/></th>
		<th><fmt:message key='data'/></th>
		<th><fmt:message key='remark'/></th>
		<th><fmt:message key='updateTime'/></th>
		<th><fmt:message key='updateUser'/></th>
	</thead>
	<tbody>
		<c:forEach var="map" items="${thisObj.pager.pageData}" varStatus="vs">
			<tr>
				<td>
				<a href="infoRepairEdit.jsp?objectName=InfoRepair&objectEvent=PreEdit&seqId=<c:out value="${map['seq_id']}"/>"><fmt:message key="Edit" />
				|<a onclick="del();"  href="infoRepairList.jsp?objectName=InfoRepair&objectEvent=Remove&seqId=<c:out value="${map['seq_id']}"/>"><fmt:message key="delete" />
				</td>
				<td>
				<c:if test="${map['data_type']=='AA'}"><fmt:message key='administrativeArea'/></c:if>
				<c:if test="${map['data_type']=='SS'}"><fmt:message key='socialSecurity'/></c:if>
				<c:if test="${map['data_type']=='AF'}"><fmt:message key='accumulationFund'/></c:if>
				</td>
				<td><c:out value="${map['state_nme']}"/></td>
				<td><c:out value="${map['city_nme']}"/></td>
				<td><c:out value="${map['town_area']}"/></td>
				<td><c:out value="${map['village_street']}"/></td>
				<td><c:out value="${map['data']}"/></td>
				<td><c:out value="${map['remark']}"/></td>
				<td><c:out value="${map['update_time']}"/></td>
				<td><c:out value="${map['update_user']}"/></td>
			</tr>
		</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>


