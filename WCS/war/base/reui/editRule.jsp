<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script>
	var TABLE_NAME = "<fmt:message key='Edit'/> <fmt:message key='Rulesets'/>";
</script>
<script language="javascript">
	function script(ruleType) {
		window.open("./testRuleScript.jsp?objectName=RuleSetEdit&objectEvent=ViewScript&ruleType="
						+ ruleType);
	}
	function rtn() {
		document.form1.action = "./editRules.jsp?objectName=RuleEngine&objectEvent=ViewRules";
		form1.submit();
	}
	function view() {
		document.form1.action = "./editRule.jsp?objectName=RuleSetEdit&objectEvent=ViewRuleDetail";
		form1.submit();
	}

	function createTable() {
		var str = document.form1.tableNote.value;
		if (str == null || str == '')
			alert('<fmt:message key='EnterTableName'/>!');
		else {
			document.form1.action = "./editRule.jsp?objectName=RuleSetEdit&objectEvent=CreateTable";
			form1.submit();
		}
	}
	function viewTableConditionDef(key) {
		document.form1.action = "./editTableCondition.jsp?objectName=RuleSetEdit&objectEvent=ViewTableConditionDef&tableName="
				+ key;
		form1.submit();
	}
	function editTable(table) {
		document.form1.action = "./editTable.jsp?objectName=RuleSetEdit&objectEvent=ViewTable&tableName="
				+ table;
		form1.submit();
	}
	function removeTable(table) {
		if (confirm('<fmt:message key='delete'/>?')) {
			document.form1.action = "./editRule.jsp?objectName=RuleSetEdit&objectEvent=RemoveTable&tableName="
					+ table;
			form1.submit();
		}
	}
	function syn() {
		if (!confirm('<fmt:message key='Cancel'/>?'))
			return;
		document.form1.action = "./editRules.jsp?objectName=RuleEngine&objectEvent=Reset";
		form1.submit();
	}
	function deployApply() {
		var dpDate = document.form1.deployDate.value;
		var dpMethod = document.form1.deployMethod.value;
		if (dpMethod == '1' && dpDate == '') {
			alert('<fmt:message key='ChooseDeployTime'/>!');
			return;
		}
		if (!confirm('<fmt:message key='Apply'/>?'))
			return;
		document.form1.action = "./editRule.jsp?objectName=RuleSetEdit&objectEvent=DeployApply";
		form1.submit();
	}
	function cancelDeployApply() {
		if (!confirm('<fmt:message key='Cancel'/>?'))
			return;
		document.form1.action = "./editRule.jsp?objectName=RuleSetEdit&objectEvent=CancelDeployApply";
		form1.submit();
	}
</script>

<form name="form1" method="post" action="">
	<table class="dataTable table-striped table-hover table-border">
		<tr>
			<td><div align="right">
					<a class="btn blue"
						onClick="script('<c:out value="${ruleType}" />')"><fmt:message
							key='TestScript' /> </a>
					<c:if test="${status == RULE_STATUS_UNMODIFIED}">
						<a class="btn blue" onClick="syn()"><fmt:message key='Cancel' />
							<fmt:message key='modify' /> </a>
					</c:if>
					<c:if test="${status == RULE_STATUS_MODIFIED}">
						<select name="deployMethod">
							<option value="0" selected>
								<fmt:message key='rule.notSpecifyTime' />
							</option>
							<option value="1">
								<fmt:message key='rule.specifyTime' />
							</option>
						</select>
						<input name="deployDate" type="text"
							onclick="calendar_dt('deployDate','date')" readonly>
						<a class="btn blue" onClick="syn()"><fmt:message key='Cancel' />
						</a>
						<a class="btn blue" onClick="deployApply()"><fmt:message
								key='Apply' /> </a>
					</c:if>
					<c:if test="${status == RULE_STATUS_DEPLOY}">
						<a class="btn blue" onClick="cancelDeployApply()"><fmt:message
								key='CancelDeployment' /> </a>
					</c:if>
					<a class="btn blue" onClick="rtn()"><fmt:message key='Mainmenu' />
					</a>
				</div></td>
		</tr>
	</table>
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr class="tableTitle1">
				<th colspan="2"><div align="left">
						<fmt:message key='RulesetInfo' />
					</div>
				</td>
			</tr>
		</thead>
		<tr>
			<td width="40%" class="tableContentlist1"><div align="center">
					<fmt:message key='name' />
				</div></td>
			<td class="tableContent"><div align="center">
					<c:out value="${note}" />
				</div></td>
		</tr>
		<tr>
			<td class="tableContentlist1"><div align="center">
					<fmt:message key='description' />
				</div></td>
			<td class="tableContent"><div align="center">
					<c:out value="${Description}" />
				</div></td>
		</tr>
		<tr>
			<td class="tableContentlist1"><div align="center">
					<fmt:message key='Status' />
				</div></td>
			<td class="tableContent"><div align="center">
					<fmt:message key="${status}" />
				</div></td>
		</tr>
		<tr>
			<td class="tableContentlist1"><div align="center">
					<fmt:message key='modificationInfo' />
				</div></td>
			<td class="tableContent"><div align="center">
					<c:out value="${modifyInfo}" />
				</div></td>
		</tr>
		<tr>
			<td class="tableContentlist1"><div align="center">
					<fmt:message key='ApprovalInfo' />
				</div></td>
			<td class="tableContent"><div align="center">
					<c:out value="${approveInfo}" />
				</div></td>
		</tr>
		<tr>
			<td class="tableContentlist1"><div align="center">
					<fmt:message key='deployType' />
				</div></td>
			<td class="tableContent"><div align="center">
					<c:out value="${deployMethod}" />
				</div></td>
		</tr>
		<tr>
			<td class="tableContentlist1"><div align="center">
					<fmt:message key='deployTime' />
				</div></td>
			<td class="tableContent"><div align="center">
					<c:out value="${preDeployTime}" />
				</div></td>
		</tr>
	</table>
	<BR>
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr class="tableTitle1">
				<th colspan="5"><div align="left">
						<fmt:message key='Attribute' />
					</div>
				</td>
			</tr>
		</thead>
		<tbody>
			<tr class="tableContentlist1">
				<td width="5%"><div align="center"></div></td>
				<td width="35%"><div align="center">
						<fmt:message key='Entity' />
					</div></td>
				<td width="40%"><div align="center">
						<fmt:message key='Attribute' />
					</div></td>
				<td width="10%"><div align="center">
						<fmt:message key='Type' />
					</div></td>
				<td width="10%"><div align="center">
						<fmt:message key='Unit' />
					</div></td>
			</tr>
			<c:set var="seq" value="0" />
			<c:forEach items="${entities}" var="item">
				<c:forEach items="${item.attrList}" var="attr">
					<c:set var="seq" value="${seq + 1}" />
					<tr class="tableContent">
						<td><div align="center">
								<c:out value="${seq}" />
							</div></td>
						<td><div align="center">
								<fmt:message key="${attr.entity.note}" />
							</div></td>
						<td><div align="center">
								<fmt:message key="${attr.note}" />
							</div></td>
						<td><div align="center">
								<fmt:message key="${attr.paramType.note}" />
							</div></td>
						<td><div align="center">
								<fmt:message key="${attr.unit}" />
							</div></td>
					</tr>
				</c:forEach>
			</c:forEach>
		</tbody>
	</table>
	<BR>
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr class="tableTitle1">
				<th colspan="6"><div align="left">
						<fmt:message key='ConditionColumn' />
					</div>
				</td>
			</tr>
		</thead>
		<tr class="tableContentlist1">
			<td width="5%"><div align="center"></div></td>
			<td width="35%"><div align="center">
					<fmt:message key='RuleResult' />
				</div></td>
			<td width="50%"><div align="center">
					<fmt:message key='Script' />
				</div></td>
			<td width="10%"><div align="center">
					<fmt:message key='Unit' />
				</div></td>
		</tr>
		<c:set var="seq" value="0" />
		<c:forEach items="${results}" var="item">
			<c:set var="seq" value="${seq + 1}" />
			<tr class="tableContent">
				<td><div align="center">
						<c:out value="${item.seq}" />
					</div></td>
				<td><div align="center">
						<fmt:message key="${item.note}" />
					</div></td>
				<td><div align="center">
						<c:out value="${item.script}" />
					</div></td>
				<td><div align="center">
						<fmt:message key="${item.unit}" />
					</div></td>
			</tr>
		</c:forEach>
	</table>
	<BR>
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr class="tableTitle1">
				<th colspan="3"><div align="left">
						<fmt:message key='decisionTable' />
					</div>
				</td>
			</tr>
		</thead>
		<tbody>
		<tr class="tableContentlist1">
			<td></td>
			<td><div align="center">
					<fmt:message key='name' />
				</div></td>
			<td><div align="center">
					<fmt:message key='Status' />
				</div></td>
		</tr>
		<c:set var="seq" value="0" />
		<c:forEach items="${tables}" var="item">
			<c:set var="seq" value="${seq + 1}" />
			<tr class="tableContent">
				<td><div align="center">
						<a
							href="javascript:viewTableConditionDef('<c:out value="${item.key}" />')"><fmt:message
								key='condition' /> </a> | <a
							href="javascript:editTable('<c:out value="${item.key}" />')"><fmt:message
								key='rule' /> </a> | <a
							href="javascript:removeTable('<c:out value="${item.key}" />')"><fmt:message
								key='delete' /> </a>
					</div></td>
				<td><div align="center">
						<c:out value="${item.name}" />
					</div></td>
				<td><div align="center">
						<fmt:message key="${item.status}" />
					</div></td>
			</tr>
		</c:forEach>
		<tr>
			<td colspan="3"><div align="right">
					<fmt:message key='TableName' />
					: <input type="text" name="tableNote"> <a class="btn blue"
						onClick="createTable()"><fmt:message key='Add' /> </a>
				</div></td>
		</tr>
		</tbody>
	</table>
	<input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>
