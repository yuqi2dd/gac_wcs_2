<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
var TABLE_NAME = "新增功能按钮配置";
	
function validateForm(){
	var rules={
		formName:'form1',
		type:{minLength: 1,maxLength:1,type:"string"},
		caseTypeId:{minLength: 0,maxLength:10,type:"string"},
		taskCategoryId:{minLength: 0,maxLength:10,type:"string"},
		position:{minLength: 0,maxLength:10,type:"string"},
		operateCode:{minLength: 1,maxLength:10,type:"string"},
		isSME:{minLength: 1,maxLength:1,type:"string"}
	};
	
	if(!validateField(rules)){
		return false;
	}
	
	return true;
}   

function submitform(){
	if(validateForm()){
		var type=document.getElementById("type").value;
		var taskCategoryId=document.getElementById("taskCategoryId").value;
		var caseTypeId=document.getElementById("caseTypeId").value;
		var position=document.getElementById("position").value;
		var operateCode=document.getElementById("operateCode").value;
		var isSME=document.getElementById("isSME").value;
		if (caseTypeId ==""&&taskCategoryId !=""&&type=='T'){
			alert("已选择了队列，请先选择阶段！");
			return;
		}
//	    if(taskCategoryId ==""&&position !=""&&type=='T'){
//     		alert("已选择了岗位，请先选择队列！");
//     		return;
//     	}
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=OperateLink&objectEvent=CheckAdd"+
			"&type="+type+"&caseTypeId="+caseTypeId+"&taskCategoryId="+taskCategoryId+
			"&position="+position+"&operateCode="+operateCode+"&isSME="+isSME+"&random="+Math.random();;
		$.get(url,function(isExist) {
			isExist = isExist.replace(/\r\n/g, '');
			if (isExist =='A') {
				alert('不能重复提交相同的配置内容');
				return;
			} else if (isExist =='B'){
				alert('该类型上一级已经配置，如果要新增更新详细的配置，请将上一级配置删除。');
				return;
			}else {
				form1.submit();
			}
		});
		
	}
}

//隐藏 下拉选择框
$(function() {
    $('#type').change(function() {
        if (this.value == 'C') {
            $('#caseTypeId').hide();
            $('#taskCategoryId').hide();
        } else {
        	$('#caseTypeId').show();
            $('#taskCategoryId').show();
        }
    });
});

function tabPage(tabPage) {
	
	var value = tabPage.value;
	
	var retailArr = ['CUST_INFO', 'ASSIST', 'REPOSS'];
	var smeArray = ['SMECSTINFO', 'SMEASSIST', 'SMEREPOSS'];
	var retailFLag = jQuery.inArray(value, retailArr);
	var smeFlag = jQuery.inArray(value, smeArray);
	
	if (-1!=smeFlag) { // 是SME
		$('#isSME').hide();
		document.getElementById("isSME").value = '1';
	} else {
		if (-1!=retailFLag) {
			$('#isSME').hide();
			document.getElementById("isSME").value = '0';
		} else {
			$('#isSME').show();
		}
	}
}
</script>
<form name="form1" id="form1" action="operatelinklist.jsp?objectName=OperateLink&objectEvent=Add"  method="post" onsubmit="return validateForm();">
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td class="tdTitle">类型</td>
				<td>
				<select name="type" id="type">
					<option value="">----选择类型----</option>
					<option value="C" <c:if test="${type=='C'}">selected</c:if>>案件类型</option>
					<option value="T" <c:if test="${type=='T'}">selected</c:if>>任务类型</option>
				</select>
				</td>
		    </tr>
		    <tr>
				<td class="tdTitle">功能按钮</td>
				<td>
				<select name="operateCode" id="operateCode" onchange="tabPage(this)">
					<option value="">----选择功能按钮----</option>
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
		    </tr>
			<tr>
				<td class="tdTitle">阶段</td>
				<td>
				<select name="caseTypeId" id="caseTypeId">
					<option value="">----选择阶段----</option>
					<c:forEach var="items" items="${caseTypeList}">
						 <option  <c:if test="${caseTypeId==items['case_type_id']}">selected</c:if> value="<c:out value="${items['case_type_id']}"/>">
						 	<c:out value="${items['case_type_name_cn']}"/>
						 </option>
					</c:forEach>
				</select>
				</td>
		    </tr>
		    <tr>
			    <td>任务队列</td>
				<td>
		   			<select name="taskCategoryId" id="taskCategoryId">
							<option value="">----选择队列----</option>
							<c:forEach var="items" items="${taskCategoryList}">
								 <option  <c:if test="${taskCategoryId==items['task_category_id']}">selected</c:if> value="<c:out value="${items['task_category_id']}"/>">
								 	<c:out value="${items['task_category_name_cn']}"/>
								 </option>
							</c:forEach>
					</select>
		    	</td>
    		</tr>
			<tr>
				<td class="tdTitle">岗位</td>
				<td>
				<select name="position" id="position">
					<option value="">----选择岗位----</option>
					<c:forEach var="items" items="${positionList}">
						 <option <c:if test="${position==items['position_id']}">selected</c:if> value="<c:out value="${items['position_id']}"/>">
						 	<c:out value="${items['position_name']}"/>
						 </option>
					</c:forEach>
				</select>
				</td>
		    </tr>
			<tr>
				<td class="tdTitle">零售/SME</td>
				<td> 
				<select name="isSME" id="isSME" value="" autofocus="autofocus">
					<option value="">----零售/SME----</option>
					<option value="0" <c:if test="${isSME=='0'}">selected</c:if>>零售</option>
					<option value="1" <c:if test="${isSME=='1'}">selected</c:if>>SME</option>
				</select>
				</td>
		    </tr>
		    <tr>
				<td class="tdTitle">排序</td>
				<td>
				 <input type="text" name= "operateOrder"/>
				</td>
		    </tr>
		   
	</table>
	<div class="form-actions">
		<button type="button" onclick="submitform();"
			class="btn">
			<fmt:message key="Save" />
		</button>
		<button type="button"
			onclick="window.location.href='operatelinklist.jsp?objectName=OperateLink&objectEvent=Query'"
			class="btn default">
			<fmt:message key="Back" />
		</button>
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>