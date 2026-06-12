<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<%@ page contentType="text/html;charset=GBK"%>
<script>
	var TABLE_NAME = "编辑自动派案规则";
</script>

<form name="form1" id="form1" action="list.jsp?objectName=OutAutoAssignConf&objectEvent=Edit" method="post">
<input type="hidden" name="id" value="<c:out value="${conf.id}"/>"/>
<table class="dataTable table-border">
	<tbody>
		<tr>
			<td width="20%">规则编号</td>
			<td><c:out value="${conf.id}"/></td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>逾期天数始</td>
			<td>
				<input type="text" name="overdueDdStart" id="overdueDdStart" 
					value="<c:choose><c:when test="${overdueDdStart != null}"><c:out value="${overdueDdStart}"/></c:when><c:otherwise><c:out value="${conf.overdueDdStart}"/></c:otherwise></c:choose>" 
					maxlength="5" style="width:100px;"/>
				<span style="color:#999;font-size:12px;">天</span>
			</td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>逾期天数止</td>
			<td>
				<input type="text" name="overdueDdEnd" id="overdueDdEnd" 
					value="<c:choose><c:when test="${overdueDdEnd != null}"><c:out value="${overdueDdEnd}"/></c:when><c:otherwise><c:out value="${conf.overdueDdEnd}"/></c:otherwise></c:choose>" 
					maxlength="5" style="width:100px;"/>
				<span style="color:#999;font-size:12px;">天</span>
			</td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>权重条件</td>
			<td>
				<select name="weightCondition" id="weightCondition">
					<option value="">请选择</option>
					<option value="HAND_TYPE" 
						<c:choose>
							<c:when test="${weightCondition != null && weightCondition == 'HAND_TYPE'}">selected</c:when>
							<c:when test="${weightCondition == null && conf.weightCondition == 'HAND_TYPE'}">selected</c:when>
						</c:choose>>手别</option>
					<option value="RISK_LEVEL" 
						<c:choose>
							<c:when test="${weightCondition != null && weightCondition == 'RISK_LEVEL'}">selected</c:when>
							<c:when test="${weightCondition == null && conf.weightCondition == 'RISK_LEVEL'}">selected</c:when>
						</c:choose>>风险等级</option>
					<option value="OUTSRC_AMT" 
						<c:choose>
							<c:when test="${weightCondition != null && weightCondition == 'OUTSRC_AMT'}">selected</c:when>
							<c:when test="${weightCondition == null && conf.weightCondition == 'OUTSRC_AMT'}">selected</c:when>
						</c:choose>>逾期阶段内外包金额总数</option>
					<option value="OUTSRC_CNT" 
						<c:choose>
							<c:when test="${weightCondition != null && weightCondition == 'OUTSRC_CNT'}">selected</c:when>
							<c:when test="${weightCondition == null && conf.weightCondition == 'OUTSRC_CNT'}">selected</c:when>
						</c:choose>>逾期阶段内外包合同总数</option>
				</select>
			</td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>外包方式</td>
			<td>
				<select name="placType" id="placType">
					<option value="">请选择</option>
					<option value="C" 
						<c:choose>
							<c:when test="${placType != null && placType == 'C'}">selected</c:when>
							<c:when test="${placType == null && conf.placType == 'C'}">selected</c:when>
						</c:choose>>外包收车</option>
					<option value="O" 
						<c:choose>
							<c:when test="${placType != null && placType == 'O'}">selected</c:when>
							<c:when test="${placType == null && conf.placType == 'O'}">selected</c:when>
						</c:choose>>外包收逾期款</option>
					<option value="A" 
						<c:choose>
							<c:when test="${placType != null && placType == 'A'}">selected</c:when>
							<c:when test="${placType == null && conf.placType == 'A'}">selected</c:when>
						</c:choose>>外包收全款</option>
				</select>
			</td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>权重口径</td>
			<td>
				<select name="weightScope" id="weightScope">
					<option value="">请选择</option>
					<option value="CURRENT_MONTH" 
						<c:choose>
							<c:when test="${weightScope != null && weightScope == 'CURRENT_MONTH'}">selected</c:when>
							<c:when test="${weightScope == null && conf.weightScope == 'CURRENT_MONTH'}">selected</c:when>
						</c:choose>>当月存量</option>
					<option value="CURRENT_DAY" 
						<c:choose>
							<c:when test="${weightScope != null && weightScope == 'CURRENT_DAY'}">selected</c:when>
							<c:when test="${weightScope == null && conf.weightScope == 'CURRENT_DAY'}">selected</c:when>
						</c:choose>>当日存量</option>
				</select>
			</td>
		</tr>
		<tr>
			<td>退案日期</td>
			<td>
				<input type="text" name="returnDate" id="returnDate"
					   value="<c:choose><c:when test="${returnDate != null}"><c:out value="${returnDate}"/></c:when><c:when test="${conf.returnDate != null}"><fmt:formatDate value="${conf.returnDate}" pattern="yyyy-MM-dd"/></c:when></c:choose>"
					   style="width:120px;" readonly="readonly"/>
				<input type="button" onclick="WdatePicker({el:'returnDate',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-{%d+1}'})" value="选择日期" class="btn btn-mini"/>
				<span style="color:#999;font-size:12px;">可为空，必须大于当前日期</span>
			</td>
		</tr>
		<tr>
			<td><span style="color:red;font-size:12px;">*</span>派案频次</td>
			<td>
				<input type="text" name="assignFrequency" id="assignFrequency" 
					value="<c:choose><c:when test="${assignFrequency != null}"><c:out value="${assignFrequency}"/></c:when><c:otherwise><c:out value="${conf.assignFrequency}"/></c:otherwise></c:choose>" 
					maxlength="3" style="width:100px;"/>
				<span style="color:#999;font-size:12px;">必填，单位：次</span>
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
	<a href="list.jsp?objectName=OutAutoAssignConf&objectEvent=Query" class="btn default">返回</a>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
function save(){
	var overdueDdStart = document.getElementById('overdueDdStart').value;
	var overdueDdEnd = document.getElementById('overdueDdEnd').value;
	var placType = document.getElementById('placType').value;
	var weightCondition = document.getElementById('weightCondition').value;
	var weightScope = document.getElementById('weightScope').value;
	var assignFrequency = document.getElementById('assignFrequency').value;
	var id = document.forms['form1']['id'].value;
	
	if(overdueDdStart == ''){
		alert('请输入逾期天数始');
		return;
	}
	if(overdueDdEnd == ''){
		alert('请输入逾期天数止');
		return;
	}
	if(weightCondition == ''){
		alert('请选择权重条件');
		return;
	}
	if(placType == ''){
		alert('请选择外包方式');
		return;
	}
	if(weightScope == ''){
		alert('请选择权重口径');
		return;
	}
	if(assignFrequency == ''){
		alert('请输入派案频次');
		return;
	}
	
	if(isNaN(parseInt(overdueDdStart)) || parseInt(overdueDdStart) < 0){
		alert('逾期天数始必须为非负整数');
		return;
	}
	if(isNaN(parseInt(overdueDdEnd)) || parseInt(overdueDdEnd) < 0){
		alert('逾期天数止必须为非负整数');
		return;
	}
	if(parseInt(overdueDdStart) > parseInt(overdueDdEnd)){
		alert('逾期天数始不能大于逾期天数止');
		return;
	}
	
	if(assignFrequency != '' && (isNaN(parseInt(assignFrequency)) || parseInt(assignFrequency) <= 0)){
		alert('派案频次必须为正整数');
		return;
	}
	
	// AJAX验证逾期阶段重叠
	$.post("<%=basePath%>base/ajaxpage.jsp?objectName=OutAutoAssignConf&objectEvent=CheckOverdueOverlap&overdueDdStart=" + overdueDdStart + "&overdueDdEnd=" + overdueDdEnd + "&id=" + id, function(result){
		result = result.replace(/\r\n/g, '');
		if (result == 'Y') {
			form1.submit();
		} else {
			alert(result);
			return;
		}
	});
}

function clearDate(){
	document.getElementById('returnDate').value = '';
}
</script>