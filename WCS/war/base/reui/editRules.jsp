
<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script>
	var TABLE_NAME = '<fmt:message key='Edit'/> <fmt:message key='Rulesets'/>';
</script>


<script language="javascript">
	function edit(key) {
		document.form1.action = "./editRule.jsp?objectName=RuleSetEdit&objectEvent=ViewRuleDetail&ruleType="
				+ key;
		form1.submit();
	}
	function history(key) {
		document.form1.action = "./ruleHistory.jsp?objectName=RuleSetEdit&objectEvent=ViewHistoriedRules&ruleKey="
				+ key;
		form1.submit();
	}
</script>

<form name="form1" method="post" action="">
	<table class="dataTable table-striped table-hover" >
		<thead>
			<tr>
				<th></th>
				<th><div align="center">
						<fmt:message key='name' />
					</div>
				</td>
				<th><div align="center">
						<fmt:message key='version' />
					</div>
				</td>
				<th><div align="center">
						<fmt:message key='Description' />
					</div>
				</td>
			</tr>
		</thead>
		<tbody>
			<c:set var="seq" value="0" />
			<c:forEach items="${rules}" var="item">
				<c:set var="seq" value="${seq + 1}" />
				<tr class="tableContent">
					<td><div align="center">
							<a href="javascript:edit('<c:out value="${item.seq}" />')"><fmt:message
									key='Edit' /> </a> | <a
								href="javascript:history('<c:out value="${item.seq}" />')"><fmt:message
									key='history' /> </a>
						</div></td>
					<td><div align="center">
							<c:out value="${item.ruleSetName}" />
						</div>
					</td>
					<td><div align="center">
							<c:out value="${item.curRuleSetSeq}" />
						</div>
					</td>
					<td><div align="center">
							<c:out value="${item.descriptionI18N}" />
						</div>
					</td>
				</tr>
			</c:forEach>
		</tbody>
	</table>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>