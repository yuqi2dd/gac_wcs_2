<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
 			var TABLE_NAME = "<fmt:message key="approveInquery"/>";
</script>


<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		<th><fmt:message key="CaseSumNew.bpMain.businessPartnerNme"/></th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<td><c:out value="${borrower}"/></td>	
		<c:forEach var="_hdr" items="${_fields}">
			<c:if test="${_hdr.dataType=='DateTime'}">
				<td>
				<fmt:formatDate value="${_row[_hdr.name]}" pattern="yyyy-MM-dd HH:mm:ss"/> 
				</td>
			</c:if>
			<c:if test="${_hdr.dataType!='DateTime'}">
				<td>
					<c:if test="${_hdr.name=='status'}">
						<c:if test="${_row[_hdr.name]=='1'}">
							已审批
						</c:if>
						<c:if test="${_row[_hdr.name]=='0'}">
							审核中
						</c:if>
						<c:if test="${_row[_hdr.name]=='2'}">
							自动取消
						</c:if>
						<c:if test="${_row[_hdr.name]!='1'&&_row[_hdr.name]!='0'&&_row[_hdr.name]!='2'}">
							<c:out value="${_row[_hdr.name]}" />
						</c:if>
					</c:if>
					<c:if test="${_hdr.name=='INST_RESULT'}">
						<c:if test="${_row[_hdr.name]=='1'}">
							拒绝
						</c:if>
						<c:if test="${_row[_hdr.name]=='0'}">
							通过
						</c:if>
						<c:if test="${_row[_hdr.name]!='1'&&_row[_hdr.name]!='0'}">
							<c:out value="${_row[_hdr.name]}" />
						</c:if>
					</c:if>
					<c:if test="${_hdr.name!='INST_RESULT'&&_hdr.name!='status'}">
						<c:out value="${_row[_hdr.name]}" />
					</c:if>
				</td>
			 </c:if>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
