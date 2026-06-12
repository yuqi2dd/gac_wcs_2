<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="功能按钮配置列表";
 	
 	function del(id){
		if (confirm("确认是否删除?")) {
            var url = "operatelinklist.jsp?objectName=OperateLink&objectEvent=Delete";
	    	window.location = url + "&id="+id;
        }
 	}
 	
</script>
<form id="form1" action="operatelinklist.jsp?objectName=OperateLink&objectEvent=Query" method="post">
<table class="dataTable table-striped table-hover">
	<tr>
		<td>类型</td>
		<td>
			<select name="type" id="type">
					<option value="">---选择类型---</option>
					<option value="C" <c:if test="${type=='C'}">selected</c:if>>案件类型</option>
					<option value="T" <c:if test="${type=='T'}">selected</c:if>>任务类型</option>
			</select>
		</td>
		<%-- <td>阶段</td>
		<td>
   			<select name="caseTypeId" id="caseTypeId">
					<option value="">-选择阶段-</option>
					<c:forEach var="items" items="${caseTypeList}">
						 <option  <c:if test="${caseTypeId==items['case_type_id']}">selected</c:if> value="<c:out value="${items['case_type_id']}"/>">
						 	<c:out value="${items['case_type_name_cn']}"/>
						 </option>
					</c:forEach>
			</select>
    	</td>
    	<td>任务队列</td>
		<td>
   			<select name="taskCategoryId" id="taskCategoryId">
					<option value="">-选择队列-</option>
					<c:forEach var="items" items="${taskCategoryList}">
						 <option  <c:if test="${taskCategoryId==items['task_category_id']}">selected</c:if> value="<c:out value="${items['task_category_id']}"/>">
						 	<c:out value="${items['task_category_name_cn']}"/>
						 </option>
					</c:forEach>
			</select>
    	</td>--%>
    	<td>岗位</td>
		<td>
			<select name="position" id="position">
					<option value="">---选择岗位---</option>
					<c:forEach var="items" items="${positionList}">
						 <option <c:if test="${position==items['position_id']}">selected</c:if> value="<c:out value="${items['position_id']}"/>">
						 	<c:out value="${items['position_name']}"/>
						 </option>
					</c:forEach>
			</select>
    	</td> 
    	<td>功能按钮</td>
		<td>
			<select name="operateCode" id="operateCode">
					<option value="">---选择功能按钮---</option>
					<c:forEach var="items" items="${operateList}">
						 <option <c:if test="${operateCode==items['operate_code']}">selected</c:if> value="<c:out value="${items['operate_code']}"/>">
						 	<c:choose>
								<c:when test="${items['display_flag']=='1'}"><c:out value="SME${items['operate_name']}"/></c:when>
								<c:otherwise><c:out value="${items['operate_name']}"/></c:otherwise>
							</c:choose>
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
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th>类型</th>
			<th>功能按钮</th>
			<th>阶段</th>
			<th>任务队列</th>
			<th>岗位</th>
			<th>排序</th>
			<th>
			<a class="btn blue" href="operateLinkNew.jsp?objectName=OperateLink&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
	 	<td><c:out value="${_row['type_name_cn']}" /></td>
	 	<c:choose>
				<c:when test="${_row['is_sme']=='1'}"><td>SME<c:out value="${_row['operate_name']}" /></td></c:when>
				<c:otherwise><td><c:out value="${_row['operate_name']}" /></td></c:otherwise>
			</c:choose>
	 	<td><c:out value="${_row['case_type_name_cn']}" /></td>
	 	<td><c:out value="${_row['task_category_name_cn']}" /></td>
	 	<td><c:out value="${_row['position_name']}" /></td>
	 	<td><c:out value="${_row['operate_order']}" /></td>
	 	<td><a href="javascript:del('<c:out value="${_row['id']}" />')">
	 	<fmt:message key='Delete'/></a></td>
	 	</tr>
	 </c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

