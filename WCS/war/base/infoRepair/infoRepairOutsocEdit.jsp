<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	function getReturnData(){
 		var isSme = document.getElementById("SME").value;
 		var contractNo = document.getElementById("contractNo").value;
 		if ("Y" == isSme) {
 			form1.action = "<%=basePath%>base/infoRepair/infoRepairOutsocEdit.jsp?objectName=SMEInfoRepairPro&objectEvent=EditOutsoc"+"&contractNo="+contractNo;
 		} else {
 			form1.action = "<%=basePath%>base/infoRepair/infoRepairOutsocEdit.jsp?objectName=InfoRepairPro&objectEvent=EditOutsoc"
 		}
 		if(validateForm()==false){
 			return false;
 		}
 		if(validateForm()==true){
 			form1.submit();
		}
 	}
 	function validateForm(){
	   var rules = {
 				  formName:'form1',
				  outsocName:{minLength: 1,maxLength:50,type:"string"},
				  remark:{minLength: 0,maxLength:500,type:"string"},
			  };
			
		if(!validateField(rules)){
		   return false;
		}
		
		return true;
	 }
	 
	 
</script>
<script>
	
</script>
<form name="form1" id="form1"  action="<%=basePath%>base/infoRepair/infoRepairOutsocEdit.jsp?objectName=InfoRepairPro&objectEvent=EditOutsoc" method="post" >
<input type="hidden"  name="id" id="id" value="<c:out value="${iro.id}"/>"/>
<input type="hidden"  name="caseId" id="caseId" value="<c:out value="${iro.caseId}"/>"/>
<input type="hidden"  name="contractNo" id="contractNo" value="<c:out value="${iro.contractNo}"/>"/>
<input type="hidden"  name="SME" id="SME" value="<c:out value="${SME}"/>"/>
<table class="dataTable table-border">
   <tbody>
	  <tr>
		<td class="tdTitle">外包公司</td>
		<td>
			<input type="text" id="outsocName" name="outsocName" value="<c:out value="${iro.outsocName}"/>"/>
		 	<span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">是否有效</td>
		<td>
			<select id="isValid" name="isValid">
				<option value="OSTP-Y"  <c:if test="${iro.isValid=='OSTP-Y'}">selected</c:if>>修复电话有效</option>
				<option value="OSTP-N"  <c:if test="${iro.isValid=='OSTP-N'}">selected</c:if>>修复电话无效</option>
				<option value="OSTP-F"  <c:if test="${iro.isValid=='OSTP-F'}">selected</c:if>>修复电话不确定</option>
				<option value="OSTA-Y"  <c:if test="${iro.isValid=='OSTA-Y'}">selected</c:if>>修复地址有效</option>
				<option value="OSTA-N"  <c:if test="${iro.isValid=='OSTA-N'}">selected</c:if>>修复地址无效</option>
				<option value="OSTA-F"  <c:if test="${iro.isValid=='OSTA-F'}">selected</c:if>>修复地址不确定</option>
			</select>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">备注</td>
		<td>
			<textarea name="remark" id="remark" ><c:out value="${iro.remark}"/></textarea>
		</td>
	  </tr>
   </tbody>
</table>
</form>
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.handleParentReturn("Refresh");
         }
      });
</script>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>