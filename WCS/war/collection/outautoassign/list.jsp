<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
	var TABLE_NAME = "自动派案规则配置";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr class="<%=TABLE_COLOR%>">
			<th>规则编号</th>
			<th>逾期天数始</th>
			<th>逾期天数止</th>
			<th>外包方式</th>
			<th>权重条件</th>
			<th>权重口径</th>
			<th>退案日期</th>
			<th>派案频次</th>
			<th style="width:200px;">
				<a class="btn blue" href="confnew.jsp?objectName=OutAutoAssignConf&objectEvent=PreAdd"><span class="fa-plus"></span>新增</a>
				<a class="btn green" href="loglist.jsp?objectName=OutAutoAssignLog&objectEvent=Query"><span class="fa-list"></span>派案记录</a>
			</th>
		</tr>
	</thead>
	<tbody>
		<c:forEach items="${confList}" var="row">
			<tr>
				<td><c:out value="${row.ID}"/></td>
				<td><c:out value="${row.OVERDUE_DD_START}"/></td>
				<td><c:out value="${row.OVERDUE_DD_END}"/></td>
				<td>
					<c:choose>
						<c:when test="${row.PLAC_TYPE == 'C'}">外包收车</c:when>
						<c:when test="${row.PLAC_TYPE == 'O'}">外包收逾期款</c:when>
						<c:when test="${row.PLAC_TYPE == 'A'}">外包收全款</c:when>
						<c:otherwise><c:out value="${row.PLAC_TYPE}"/></c:otherwise>
					</c:choose>
				</td>
				<td>
					<c:choose>
						<c:when test="${row.WEIGHT_CONDITION == 'HAND_TYPE'}">手别</c:when>
						<c:when test="${row.WEIGHT_CONDITION == 'RISK_LEVEL'}">风险等级</c:when>
						<c:when test="${row.WEIGHT_CONDITION == 'OUTSRC_AMT'}">逾期阶段内外包金额总数</c:when>
						<c:when test="${row.WEIGHT_CONDITION == 'OUTSRC_CNT'}">逾期阶段内外包合同总数</c:when>
						<c:otherwise><c:out value="${row.WEIGHT_CONDITION}"/></c:otherwise>
					</c:choose>
				</td>
				<td>
					<c:choose>
						<c:when test="${row.WEIGHT_SCOPE == 'CURRENT_MONTH'}">当月存量</c:when>
						<c:when test="${row.WEIGHT_SCOPE == 'CURRENT_DAY'}">当日存量</c:when>
						<c:otherwise><c:out value="${row.WEIGHT_SCOPE}"/></c:otherwise>
					</c:choose>
				</td>
				<td>
					<c:if test="${row.RETURN_DATE != null}">
						<fmt:formatDate value="${row.RETURN_DATE}" pattern="yyyy-MM-dd"/>
					</c:if>
				</td>
				<td><c:out value="${row.ASSIGN_FREQUENCY}"/></td>
				<td>
					<a href="confedit.jsp?objectName=OutAutoAssignConf&objectEvent=PreEdit&id=<c:out value="${row.ID}"/>">编辑</a>
					|
					<a href="list.jsp?objectName=OutAutoAssignConf&objectEvent=Remove&id=<c:out value="${row.ID}"/>" onclick="return window.confirm('确认删除该规则配置吗？删除后相关的OCA配置也将被删除。');">删除</a>
					|
					<a href="ocalist.jsp?objectName=OutAutoAssignConf&objectEvent=QueryOca&ruleId=<c:out value="${row.ID}"/>">OCA</a>
				</td>
			</tr>
		</c:forEach>
		<c:if test="${empty confList}">
			<tr>
				<td colspan="9" style="text-align:center;color:#999;">暂无自动派案规则配置</td>
			</tr>
		</c:if>
	</tbody>
</table>


<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>