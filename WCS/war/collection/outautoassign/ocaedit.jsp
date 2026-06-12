<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
	var TABLE_NAME = "编辑OCA明细";
</script>

<form name="form1" id="form1" action="ocalist.jsp?objectName=OutAutoAssignConf&objectEvent=EditOca" method="post">
<input type="hidden" name="ruleId" value="<c:out value="${oca.id.ruleId}"/>"/>
<input type="hidden" name="agentId" value="<c:out value="${oca.id.agentId}"/>"/>
<input type="hidden" name="positionId" value="<c:out value="${oca.id.positionId}"/>"/>

<table class="dataTable table-border">
	<tbody>
		<tr>
			<td width="20%">规则编号</td>
			<td><c:out value="${oca.id.ruleId}"/></td>
		</tr>
		<tr>
			<td>OCA公司ID</td>
			<td><c:out value="${oca.id.agentId}"/></td>
		</tr>
		<tr>
			<td>岗位ID</td>
			<td><c:out value="${oca.id.positionId}"/></td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>权重</td>
			<td>
				<input type="text" name="weight" id="weight" 
					value="<c:choose><c:when test="${inputWeight != null}"><c:out value="${inputWeight}"/></c:when><c:otherwise><c:out value="${oca.weight}"/></c:otherwise></c:choose>" 
					maxlength="2" style="width:100px;"/>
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
	<a href="ocalist.jsp?objectName=OutAutoAssignConf&objectEvent=QueryOca&ruleId=<c:out value="${oca.id.ruleId}"/>" class="btn default">返回</a>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
function save(){
	var weight = document.getElementById('weight').value;
	
	if(weight == ''){
		alert('请输入权重');
		return;
	}
	
	if(isNaN(parseInt(weight)) || parseInt(weight) <= 0){
		alert('权重必须为正整数');
		return;
	}
	
	document.getElementById('form1').submit();
}
</script>