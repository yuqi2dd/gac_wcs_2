<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME = "<fmt:message key="CsUserArea" />";
</script>
<form id="form1" action="csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser" method="post">
<table class="dataTable table-striped table-hover">
	<tr>
		<td>用户</td>
		<td>
			<select name="userId" id="userId">
					<option value="">---选择用户---</option>
					<c:forEach var="items" items="${userlists}">
						 <option  value="<c:out value="${items['user_id']}"/>">
						 	<c:out value="${items['user_name_cn']}"/>
						 </option>
					</c:forEach>
			</select>
    	</td>
    	<td>
		<input type="submit" class="btn btnSmall colors" value="<fmt:message key='Search'/>" />
		</td>
	</tr>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead class="flip-content">
		<th><fmt:message key="CSUser" /></th>
		<th><fmt:message key="CityRegion" /></th>
		<th><fmt:message key="CSUserType" /></th>
		<th><fmt:message key="PositionName"/></th>
		<th><fmt:message key="outsourceLitigaFlag"/></th>
		<th><fmt:message key="Type"/></th>
		<th><fmt:message key="odStart"/></th>
		<th><fmt:message key="odEnd"/></th>
		<th >
		    <a class="btn blue" href="csuserareanew.jsp?objectName=CsUserArea&objectEvent=PreAddCsuserarea"><span class="fa-plus"></span>New</a>
		</th>
	</thead>
	<tbody>
	<c:forEach var="list" items="${lists}">
	<tr>
		<td><c:out value="${list['U']}"/></td>
		
		<td><c:out value="${list['A']}"/></td>
		<td><c:if test="${list['T']=='OUTSR_COLL'}" ><fmt:message key="CSOutsource"/></c:if>
			<c:if test="${list['T']=='LITIG_COLL'}" ><fmt:message key="CSLitigation"/></c:if>
			<c:if test="${list['T']=='FIELD_COLL'}" ><fmt:message key="SCFVC"/></c:if>
			<c:if test="${list['T']=='REPOSS_COL'}" ><fmt:message key="remarketName"/></c:if>
			<c:if test="${list['T']=='INF_REPAIR'}" ><fmt:message key="infRepairColl"/></c:if>
			<c:if test="${list['T']=='INF_REPAIR_OUT'}" ><fmt:message key="infRepairOut"/></c:if>
		</td>
		<td><c:out value="${list['N']}"/></td>
		<td><c:out value="${list['F']}"/></td>
		<td><c:if test="${list['TYPE'] == 'Y'}">SME</c:if>
		    <c:if test="${list['TYPE'] == 'N'}"><fmt:message key="retail"/></c:if>
		</td>
		<td><c:out value="${list['odDaysStart']}"/></td>
		<td><c:out value="${list['odDaysEnd']}"/></td>
		<td>
		    <a href="csuserareaedit.jsp?objectName=CsUserArea&objectEvent=EditCsuserarea&userId=<c:out value="${list['UI']}"/>&areaCode=<c:out value="${list['A']}"/>&taskCategory=<c:out value="${list['T']}"/>&positionId=<c:out value="${list['P']}"/>&type=<c:out value="${list['TYPE']}"/>&outsourceLitigaFlag=<c:out value="${list['F']}"/>" ><fmt:message key="Edit" /></a>
			<a onclick="del();" href="csarealist.jsp?objectName=CsUserArea&objectEvent=RemoveCsuserarea&userId=<c:out value="${list['UI']}"/>&areaCode=<c:out value="${list['A']}"/>
			&taskCategory=<c:out value="${list['T']}"/>&odDaysStart=<c:out value="${list['odDaysStart']}"/>&odDaysEnd=<c:out value="${list['odDaysEnd']}"/>&positionId=<c:out value="${list['P']}"/>&type=<c:out value="${list['TYPE']}"/>"><fmt:message key="delete" /></a>
		</td>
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
