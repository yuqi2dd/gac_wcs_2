<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
	var TABLE_NAME = "OCA明细配置";
</script>



<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr class="<%=TABLE_COLOR%>">
			<th>规则ID</th>
			<th>OCA公司ID</th>
			<th>OCA公司名称</th>
			<th>岗位ID</th>
			<th>权重</th>
			<th style="width:120px;">
				<a class="btn blue" href="ocanew.jsp?objectName=OutAutoAssignConf&objectEvent=PreAddOca&ruleId=<c:out value="${ruleId}"/>"><span class="fa-plus"></span>新增OCA</a>
			</th>
		</tr>
	</thead>
	<tbody>
		<c:forEach items="${ocaList}" var="row">
			<tr>
				<td><c:out value="${row.RULE_ID}"/></td>
				<td><c:out value="${row.AGENT_ID}"/></td>
				<td><c:out value="${row.AGENT_NAME}"/></td>
				<td><c:out value="${row.POSITION_ID}"/></td>
				<td><c:out value="${row.WEIGHT}"/></td>
				<td>
					<a href="ocaedit.jsp?objectName=OutAutoAssignConf&objectEvent=PreEditOca&ruleId=<c:out value="${row.RULE_ID}"/>&agentId=<c:out value="${row.AGENT_ID}"/>&positionId=<c:out value="${row.POSITION_ID}"/>">编辑</a>
					|
					<a href="ocalist.jsp?objectName=OutAutoAssignConf&objectEvent=RemoveOca&ruleId=<c:out value="${row.RULE_ID}"/>&agentId=<c:out value="${row.AGENT_ID}"/>&positionId=<c:out value="${row.POSITION_ID}"/>" onclick="return window.confirm('确认删除该OCA配置吗？');">删除</a>
				</td>
			</tr>
		</c:forEach>
		<c:if test="${empty ocaList}">
			<tr>
				<td colspan="6" style="text-align:center;color:#999;">暂无OCA配置</td>
			</tr>
		</c:if>
	</tbody>
</table>


<div class="form-actions nobg fluid">   
	<a href="list.jsp?objectName=OutAutoAssignConf&objectEvent=Query" class="btn default">返回规则列表</a>                              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>