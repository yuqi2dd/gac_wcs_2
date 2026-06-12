<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<c:if test="${_hdr.name == 'isPtpAmount'}">
				<th><fmt:message key="belongCaseType"/></th>
			</c:if>
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
			<th>
		      <a class="btn blue" href="collectioncodenew.jsp?objectName=CollectionCode&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr <c:if test="${vt.index%2==0}">style="background-color:#F1F1F1;"</c:if>>
		<c:forEach var="_hdr" items="${_fields}">
			<c:if test="${_hdr.name == 'isPtpAmount'}">
				<td NOWRAP="true">
					<input type="checkbox" name="blPhoneColl" value="Y" disabled <c:if test="${_row['blPhoneColl']=='Y'}">checked</c:if>><c:if test="${_row['blPhoneColl']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="tfscollectiongroups.TC"/><c:if test="${_row['blPhoneColl']=='Y'}"></span></c:if>
					<input type="checkbox" name="blFieldColl" value="Y" disabled <c:if test="${_row['blFieldColl']=='Y'}">checked</c:if>><c:if test="${_row['blFieldColl']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="tfscollectiongroups.FC"/><c:if test="${_row['blFieldColl']=='Y'}"></span></c:if>
					<input type="checkbox" name="blOutsrColl" value="Y" disabled <c:if test="${_row['blOutsrColl']=='Y'}">checked</c:if>><c:if test="${_row['blOutsrColl']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="outsourcing"/><c:if test="${_row['blOutsrColl']=='Y'}"></span></c:if>
					<input type="checkbox" name="blLitigColl" value="Y" disabled <c:if test="${_row['blLitigColl']=='Y'}">checked</c:if>><c:if test="${_row['blLitigColl']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="lawsuit.law"/><c:if test="${_row['blLitigColl']=='Y'}"></span></c:if>
					<input type="checkbox" name="blRepossCol" value="Y" disabled <c:if test="${_row['blRepossCol']=='Y'}">checked</c:if>><c:if test="${_row['blRepossCol']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="blRepossCol"/><c:if test="${_row['blRepossCol']=='Y'}"></span></c:if>
					<input type="checkbox" name="blInfRepair" value="Y" disabled <c:if test="${_row['blInfRepair']=='Y'}">checked</c:if>><c:if test="${_row['blInfRepair']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="infoRepair"/><c:if test="${_row['blInfRepair']=='Y'}"></span></c:if>
					<input type="checkbox" name="blOtherBowl" value="Y" disabled <c:if test="${_row['blOtherBowl']=='Y'}">checked</c:if>><c:if test="${_row['blOtherBowl']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="OE_Other"/><c:if test="${_row['blOtherBowl']=='Y'}"></span></c:if>
					<input type="checkbox" name="blPreWrtoff" value="Y" disabled <c:if test="${_row['blPreWrtoff']=='Y'}">checked</c:if>><c:if test="${_row['blPreWrtoff']=='Y'}"><span style="font-weight:bold;color:cornflowerblue;"></c:if><fmt:message key="pendingwriteOff"/><c:if test="${_row['blPreWrtoff']=='Y'}"></span></c:if>
				</td>
			</c:if>
			<td NOWRAP="true">
				<c:out value="${_row[_hdr.name]}" />
			</td>
		</c:forEach>
			<td NOWRAP="true">
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="collectioncodeview.jsp?objectName=CollectionCode&objectEvent=ViewDetail&collectionCodeId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="collectioncodeupdate.jsp?objectName=CollectionCode&objectEvent=PreUpdate&collectionCodeId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del('<c:out value="${_pkValue}"/>');" href="javascript:void(0)"><fmt:message key="delete" /></a>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(id){
	if (confirm("Are you sure delete?")) {
		window.location = "<%=basePath%>base/collectioncode/collectioncodelist.jsp?objectName=CollectionCode&objectEvent=Remove&collectionCodeId=" + id;
	}
  
}
</script>

