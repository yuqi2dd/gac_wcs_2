<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key='infoRepairList'/>";
 	
function validateForm(){
	   var rules = {
 				  formName:'form1',
				  dataType:{minLength: 1,maxLength:5,type:"string"},
				  stateName:{minLength: 1,maxLength:10,type:"string"},
				  cityName:{minLength: 1,maxLength:10,type:"string"},
				  townArea:{minLength: 1,maxLength:10,type:"string"},
				  villageStreet:{minLength: 1,maxLength:50,type:"string"},
				  data:{minLength: 1,maxLength:250,type:"string"},
				  remark:{minLength: 0,maxLength:500,type:"string"},
			  };
			
		if(!validateField(rules)){
		   return false;
		}
		
		return true;
	 }   
	 
	 function submitform(){
		 if(validateForm()){
			 form1.submit();
		 }
	 }
	 
	 
$( function() {
   		init();
  	}
 	);
 	 function init() {
	 	var url = "<%=basePath%>base/ajaxpage.jsp?objectName=CustomerInfo&objectEvent=LoadProvince";
		url = url + "&r="+Math.random();
		
		$.get(url, function(data){
		var data = eval("(" + data + ")");
  		var stateName = $("#stateName");
 		stateName.empty();
 	 	stateName.append("<option value=<c:out value="${InfoRepairData['state_name']}"/>><c:out value="${InfoRepairData['state_nme']}"/></option>");
 	 	var cityName = $("#cityName");
 		 	cityName.empty();
 	 		cityName.append("<option value=<c:out value="${InfoRepairData['city_name']}"/>><c:out value="${InfoRepairData['city_nme']}"/></option>");
  		for ( var i = 0; i < data.length; i++) {
   			stateName.append("<option value=" + data[i].stateCde + "  id="+  data[i].py+">"+ data[i].stateNme + "</option>");
 	 	}
	 	});     
 	}
 	 //当选中一个省份后，查询对应的市区名称
 function sel1(){
  var stateName = $("#stateName");
  if(stateName.val() != "0"){
    var url = "<%=basePath%>base/ajaxpage.jsp?objectName=CustomerInfo&objectEvent=LoadCity";
	url = url+"&stateCde="+stateName.val()+"&r="+Math.random();
	$.get(url, function(data){
	var data = eval("(" + data + ")");
  	var cityName = $("#cityName");
 	 cityName.empty();
 	 cityName.append("<option value=<c:out value="${InfoRepairData['city_name']}"/>><c:out value="${InfoRepairData['city_nme']}"/></option>");
  	for ( var i = 0; i < data.length; i++) {
   		cityName.append("<option value=" + data[i].cityCde + "  id="+  data[i].py+">"+ data[i].cityNme + "</option>");
 	 }
	 }
	 );  
  }else{
   //当用户没有选择省份的时候，就将市区下拉列表框中原有的“请选择”字样删除。
   $("#cityName").empty();
  }
 
 }
 
 function provincePYSel(){
	 var currentVal = $("#stateNamePy").val();
	 var select = document.getElementById("stateName");
	 for(var i=0; i<select.options.length; i++){
	 	if(select.options[i].id == currentVal){
	 		select.options[i].selected = true;
	 		//select.options[i].value = true;
	 		 sel1();
	 		break;
	 	}
	 }
	
 }
 
 function cityPYSel(){
	 var currentVal = $("#cityNamepy").val();
	 var select = document.getElementById("cityName");
	 for(var i=0; i<select.options.length; i++){
	 	if(select.options[i].id == currentVal){
	 		select.options[i].selected = true;
	 		//select.options[i].value = true;
	 		 sel2();
	 		break;
	 	}
	 }
	
 }
</script>
<form id="form1" name="form1" action="infoRepairList.jsp?objectName=InfoRepair&objectEvent=Edit&seqId=<c:out value="${InfoRepairData['seq_id']}"/>" method="post"  onsubmit="return validateForm();">
<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle"><fmt:message key='dataType'/></td>
		<td>
			<select id="dataType" name="dataType">
				<option value="AA" <c:if test="${InfoRepairData['data_type']=='AA'}">selected</c:if>><fmt:message key='administrativeArea'/></option>
				<option value="SS" <c:if test="${InfoRepairData['data_type']=='SS'}">selected</c:if>><fmt:message key='socialSecurity'/></option>
				<option value="AF" <c:if test="${InfoRepairData['data_type']=='AF'}">selected</c:if>><fmt:message key='accumulationFund'/></option>
			</select><span style="color: red;">*</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key='stateName'/></td>
		<td>
			<input type="text" id="stateNamePy" name="stateNamePy" onkeyup="provincePYSel()"  size="5"/>
		 	<select id="stateName" name="stateName" onchange="sel1()" style="width: 70px">
 			</select><font color="red">*</font>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key='cityName'/></td>
		<td>
			<input type="text" id="cityNamepy" name="cityNamepy" onkeyup="cityPYSel()" value="" size="5"/>
			<select id="cityName" name="cityName" style="width: 70px">
 			</select><font color="red">*</font>
			
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key='townArea'/></td>
		<td>
			<input type="text" id="townArea" name="townArea" value="<c:out value="${InfoRepairData['town_area']}"/>" />
			<font color="red">*</font>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key='villageStreet'/></td>
		<td>
			<input type="text" id="villageStreet" name="villageStreet" value="<c:out value="${InfoRepairData['village_street']}"/>" />
			<font color="red">*</font>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key='data'/></td>
		<td>
			<input type="text" id="data" name="data" value="<c:out value="${InfoRepairData['data']}"/>" />
			<font color="red">*</font>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key='remark'/></td>
		<td>
			<input type="text" id="remark" name="remark" value="<c:out value="${InfoRepairData['remark']}"/>" />
		</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="submit" onclick="submitForm()" class="btn default"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='infoRepairList.jsp?objectName=InfoRepair&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>