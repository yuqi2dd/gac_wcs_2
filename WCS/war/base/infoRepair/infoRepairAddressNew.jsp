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
 			form1.action = "<%=basePath%>base/infoRepair/infoRepairAddressNew.jsp?objectName=SMEInfoRepairPro&objectEvent=AddAddress"+"&contractNo="+contractNo;
 		} else {
 			form1.action = "<%=basePath%>base/infoRepair/infoRepairAddressNew.jsp?objectName=InfoRepairPro&objectEvent=AddAddress"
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
				  addressType:{minLength: 1,maxLength:50,type:"string"},
				  addressDetail:{minLength: 1,maxLength:50,type:"string"},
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
<form name="form1" id="form1"  action="<%=basePath%>base/infoRepair/infoRepairAddressNew.jsp?objectName=InfoRepairPro&objectEvent=AddAddress" method="post" >
<input type="hidden"  name="caseId" id="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="SME" id="SME" value="<c:out value="${SME}"/>"/>
<input type="hidden"  name="contractNo" id="contractNo" value="<c:out value="${contractNo}"/>"/>
<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle">角色</td>
		<td>
			<select id="role" name="role">
				<option value="A">主申</option>
				<option value="B">共申</option>
				<option value="C">担保人</option>
				<option value="R">其他</option>
			</select><span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">姓名</td>
		<td>
			<input type="text" id="bussinessName" name="bussinessName"/>
		 	<span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">地址类型</td>
		<td>
			<input type="text" id="addressType" name="addressType" />
		 	<font color="red">*</font>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">联系地址</td>
		<td>
			<input type="text"  name="addressDetail" id="addressDetail"/><span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">来源</td>
		<td>
			<input type="text"  name="source" id="source" /><span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">是否有效</td>
		<td>
			<select id="isValid" name="isValid">
				<option value="Y">有效</option>
				<option value="N">无效</option>
				<option value="F">不确定</option>
			</select>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle">备注</td>
		<td>
			<textarea name="remark" id="remark" ></textarea>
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