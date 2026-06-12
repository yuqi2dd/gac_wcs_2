<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
	var TABLE_NAME = "新增OCA明细";
</script>

<form name="form1" id="form1" action="ocalist.jsp?objectName=OutAutoAssignConf&objectEvent=AddOca" method="post">
<input type="hidden" name="ruleId" value="<c:out value="${ruleId}"/>"/>

<table class="dataTable table-border">
	<tbody>
		<tr>
			<td width="20%">规则编号</td>
			<td><c:out value="${ruleId}"/></td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>OCA公司及岗位</td>
			<td>
				<select name="agentPositionId" id="agentPositionId" style="width:400px;">
					<option value="">请选择OCA公司及岗位</option>
					<c:forEach items="${agentList}" var="row">
						<option value="<c:out value="${row.AGENT_ID}"/>|<c:out value="${row.POSITION_ID}"/>" 
							<c:if test="${selectedAgentId == row.AGENT_ID && selectedPositionId == row.POSITION_ID}">selected</c:if>>
							<c:out value="${row.AGENT_ID}"/> - <c:out value="${row.AGENT_NAME}"/> | <c:out value="${row.POSITION_ID}"/>
						</option>
					</c:forEach>
				</select>
				<span style="color:#999;font-size:12px;">只显示未在当前规则中配置的外包公司及岗位</span>
			</td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>权重</td>
			<td>
				<input type="text" name="weight" id="weight" value="<c:out value="${inputWeight}"/>" maxlength="2" style="width:100px;"/>
				<span style="color:#999;font-size:12px;">必须为正整数</span>
			</td>
		</tr>
	</tbody>
</table>


<c:if test="${errorMsg != null}">
<div class="alert alert-error">
	<button type="button" class="close" data-dismiss="alert">×</button>
	<strong>错误：</strong> <c:out value="${errorMsg}"/>
</div>
</c:if>

<div class="form-actions nobg fluid">   
	<button type="button" onclick="save()" class="btn <%=TABLE_COLOR%>">保存</button>
	<a href="ocalist.jsp?objectName=OutAutoAssignConf&objectEvent=QueryOca&ruleId=<c:out value="${ruleId}"/>" class="btn default">返回</a>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
function save(){
	var agentPositionId = document.getElementById('agentPositionId').value;
	var weight = document.getElementById('weight').value;
	
	if(agentPositionId == ''){
		alert('请选择OCA公司及岗位');
		return;
	}
	if(weight == ''){
		alert('请输入权重');
		return;
	}
	
	if(isNaN(parseInt(weight)) || parseInt(weight) <= 0){
		alert('权重必须为正整数');
		return;
	}
	
	// 解析agentId和positionId
	var parts = agentPositionId.split('|');
	if(parts.length != 2){
		alert('选择的公司岗位信息格式错误');
		return;
	}
	
	// 添加隐藏字段
	var form = document.getElementById('form1');
	var agentIdInput = document.createElement('input');
	agentIdInput.type = 'hidden';
	agentIdInput.name = 'agentId';
	agentIdInput.value = parts[0];
	form.appendChild(agentIdInput);
	
	var positionIdInput = document.createElement('input');
	positionIdInput.type = 'hidden';
	positionIdInput.name = 'positionId';
	positionIdInput.value = parts[1];
	form.appendChild(positionIdInput);
	
	form.submit();
}
</script>