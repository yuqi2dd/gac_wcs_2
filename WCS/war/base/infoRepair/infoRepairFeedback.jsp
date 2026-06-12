<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
	function getReturnData(){
 		parent.closeDialog();
 	}
 	function validateForm(){
	   var rules = {
 				  formName:'form1',
				  remark:{minLength: 0,maxLength:500,type:"string"},
			  };
			
		if(!validateField(rules)){
		   return false;
		}
		return true;
	 }   
	 function submitForm(){
		 var isSme = document.getElementById("SME").value;
	 		var contractNo = document.getElementById("contractNo").value;
	 		if ("Y" == isSme) {
	 			form1.action = "infoRepairFeedback.jsp?objectName=SMEInfoRepairPro&objectEvent=Feedback"+"&contractNo="+contractNo;
	 		} else {
	 			form1.action = "infoRepairFeedback.jsp?objectName=InfoRepairPro&objectEvent=Feedback"
	 		}
	 	if(validateForm()==true){
 			form1.submit();
		}
	 }
</script>
<script>
	
</script>
<form name="form1" id="form1"  action="infoRepairFeedback.jsp?objectName=InfoRepairPro&objectEvent=Feedback" method="post" >
<input type="hidden"  name="caseId" id="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="feedbackId" id="feedbackId" value="<c:out value="${feedbackId}"/>"/>
<input type="hidden"  name="feedbackType" id="feedbackType" value="<c:out value="${feedbackType}"/>"/>
<input type="hidden"  name="contractNo" id="contractNo" value="<c:out value="${irp.contractNo}"/>"/>
<input type="hidden"  name="SME" id="SME" value="<c:out value="${SME}"/>"/>
<table class="dataTable table-border">
   <tbody>
	  <tr>
		<td class="tdTitle">是否有效</td>
		<td>
			<c:if test="${feedbackType!='O'}">
				<select id="isValid" name="isValid">
					<option value="Y"  >有效</option>
					<option value="N"  >无效</option>
					<option value="F"  >不确定</option>
				</select>
			</c:if>
			<c:if test="${feedbackType=='O'}">
				<select id="isValid" name="isValid">
					<option value="OSTP-Y"  >修复电话有效</option>
					<option value="OSTP-N"  >修复电话无效</option>
					<option value="OSTP-F"  >修复电话不确定</option>
					<option value="OSTA-Y"  >修复地址有效</option>
					<option value="OSTA-N"  >修复地址无效</option>
					<option value="OSTA-F"  >修复地址不确定</option>
				</select>
			</c:if>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">备注</td>
		<td>
			<textarea name="remark" id="remark" ><c:out value="${feedbackMap['remark']}"/></textarea>
		</td>
	  </tr>
   </tbody>
</table>
		<div class="form-actions nobg fluid">
   			<button type="button" onclick="submitForm()" class="btn default"><fmt:message key="Save"/></button>
		</div>
</form>
<br>
<table class="dataTable table-striped table-hover table-border">
	<thead>
			<tr>
				<th>是否有效</th>
				<th>备注</th>
				<th>操作用户</th>
				<th>操作时间</th>
			</tr>
		</thead>
	<tbody>
		<c:forEach  var="feedback" items="${feedbackList}" varStatus="vs">
			<tr>
			<td>
				<c:if test="${feedback['is_valid']=='Y'}">有效</c:if>
				<c:if test="${feedback['is_valid']=='N'}">无效</c:if>
				<c:if test="${feedback['is_valid']=='F'}">不确定</c:if>
			</td>
			<td><c:out value="${feedback['remark']}"/></td>
			<td><c:out value="${feedback['update_User']}"/></td>
			<td><c:out value="${feedback['update_time']}"/></td>
			</tr>
		</c:forEach>
	</tbody>
</table>
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.handleParentReturn("Refresh");
         }
      });
</script>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>