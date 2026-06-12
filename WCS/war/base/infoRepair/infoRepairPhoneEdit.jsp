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
 			form1.action = "<%=basePath%>base/infoRepair/infoRepairPhoneEdit.jsp?objectName=SMEInfoRepairPro&objectEvent=EditPhone"+"&contractNo="+contractNo;
 		} else {
 			form1.action = "<%=basePath%>base/infoRepair/infoRepairPhoneEdit.jsp?objectName=InfoRepairPro&objectEvent=EditPhone"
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
				  bussinessName:{minLength: 1,maxLength:100,type:"string"},
				  phoneType:{minLength: 1,maxLength:50,type:"string"},
				  phoneNbr:{minLength: 1,maxLength:50,type:"string"},
				  source:{minLength: 1,maxLength:50,type:"string"},
				  isValid:{minLength: 1,maxLength:50,type:"string"},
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
<form name="form1" id="form1"  action="<%=basePath%>base/infoRepair/infoRepairPhoneEdit.jsp?objectName=InfoRepairPro&objectEvent=EditPhone" method="post" >
<input type="hidden"  name="id" id="id" value="<c:out value="${irp.id}"/>"/>
<input type="hidden"  name="caseId" id="caseId" value="<c:out value="${irp.caseId}"/>"/>
<input type="hidden"  name="contractNo" id="contractNo" value="<c:out value="${irp.contractNo}"/>"/>
<input type="hidden"  name="SME" id="SME" value="<c:out value="${SME}"/>"/>
<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle">角色</td>
		<td>
			<select id="role" name="role">
				<option value="A" <c:if test="${irp.role=='A'}">selected</c:if>>主申</option>
				<option value="B" <c:if test="${irp.role=='B'}">selected</c:if>>共申</option>
				<option value="C" <c:if test="${irp.role=='C'}">selected</c:if>>担保人</option>
				<option value="R" <c:if test="${irp.role=='R'}">selected</c:if>>其他</option>
			</select><span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">姓名</td>
		<td>
			<input type="text" id="bussinessName" name="bussinessName" value="<c:out value="${irp.bussinessName}"/>" />
		 	<span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">电话类型</td>
		<td>
			<input type="text" id="phoneType" name="phoneType" value="<c:out value="${irp.phoneType}"/>" />
		 	<font color="red">*</font>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">电话号码</td>
		<td>
			<input type="text"  name="phoneNbr" id="phoneNbr" value="<c:out value="${irp.phoneNbr}"/>" />
			<span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">来源</td>
		<td>
			<input type="text"  name="source" id="source" value="<c:out value="${irp.source}"/>" />
			<span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">是否有效</td>
		<td>
			<select id="isValid" name="isValid"  >
				<option value="Y" <c:if test="${irp.isValid=='Y'}">selected</c:if>>有效</option>
				<option value="N" <c:if test="${irp.isValid=='Y'}">selected</c:if>>无效</option>
				<option value="F" <c:if test="${irp.isValid=='Y'}">selected</c:if>>不确定</option>
			</select>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">备注</td>
		<td>
			<textarea name="remark" id="remark" ><c:out value="${irp.remark}"/></textarea>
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