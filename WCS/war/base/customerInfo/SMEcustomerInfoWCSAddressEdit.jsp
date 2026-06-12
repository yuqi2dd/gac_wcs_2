<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css" type="text/css" />
  <script type="text/javascript" src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
<script language="javascript">


 var params1 = "&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&contractId=<c:out value="${contractId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random();
var params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
function getReturnData(rDiag){
	params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
	var role=$('#role').val();
	var roleDsc=$("#role").find("option:selected").text();
	var name=$('#name').val();
	var addressType=$('#addressType').val();
	var addressTypeDsc=$("#addressType").find("option:selected").text();
	
	var cityCde=$('#cityName').val();
	var cityName=$("#cityName").find("option:selected").text();
	var stateCde=$('#stateName').val();
	var stateName=$("#stateName").find("option:selected").text();
	var addressDetail=$('#addressDetail').val();
	var isValid=$('#isValid').val();
	var postCode=$('#postCode').val();
	document.getElementById("roleDsc").value=roleDsc;
	document.getElementById("cityNameValue").value=cityName;
	document.getElementById("stateNameValue").value=stateName;
	document.getElementById("addressTypeDsc").value=addressTypeDsc;
	var url="";
	var id="<c:out value="${wcsAddress.id}"/>";
	if(name==null||name==""){
		alert("<fmt:message key="alertBpNameNull"/>");
	}
	else if(role!=null&&role!=""&&addressType!=null&&addressType!=""){
	submitform();
	//parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/SMEcustomerInfoAlter.jsp?objectName=SMECustomerInfo&objectEvent=CustomerInfoView"+params1);
	}else{		
		alert("<fmt:message key="alertInsertMsg"/>");
	}
	rDiag.type="SUBMIT";
}
function roleSelectChanged(){
	    var index = window.form1.role.selectedIndex;
	    var text = window.form1.role.options[index].value;
	     if((text=="00004") || (text=="00005")||(text=="00000")){
	       window.form1.name.value="<c:out value="${wcsAddress.bpName}"/>";
	       document.getElementById("bpNameDiv").style.display ="block"; 
	    }
	    else {
	      window.form1.name.value="<c:out value="${bpName}"/>";
	      document.getElementById("bpNameDiv").style.display ="none"; 
	    }
	}




 $( 
  function() {
   init();
  }
 );
 function init() {
  //第一次加载页面的时候，加载省份
 var cityCde="<c:out value="${cityCode}"/>";
 var stateCde="<c:out value="${stateCode}"/>";
	 var url = "<%=basePath%>base/ajaxpage.jsp?objectName=SMECustomerInfo&objectEvent=LoadProvinceByCde&stateCde="+stateCde;
	var url = url + "&r="+Math.random();
	$.get(url, function(data){
	var data = eval("(" + data + ")");
  	var stateName = $("#stateName");
 	 stateName.empty();
 	 stateName.append("<option >请选择</option>");
  	for ( var i = 0; i < data.length; i++) {
  		if( data[i].selected =='selected'){
  		
   			stateName.append("<option value=" + data[i].stateCde + " id="+  data[i].py+" selected='true'>"+ data[i].stateNme + "</option>");
   		}else{
   			//stateName.append("<option value=" + data[i].stateCde +" >"+ data[i].stateNme + "</option>");
   			stateName.append("<option value=" + data[i].stateCde + " id="+  data[i].py+">"+ data[i].stateNme + "</option>");
   		}
 	 }
	 });      
	    
  var urlCity = "<%=basePath%>base/ajaxpage.jsp?objectName=SMECustomerInfo&objectEvent=LoadCityByCde&cityCde="+cityCde+"&stateCde="+stateCde;
	 urlCity = urlCity + "&r="+Math.random();
	$.get(urlCity, function(data){
	var data = eval("(" + data + ")");
  	var cityName = $("#cityName");
 	 cityName.empty();
 	 cityName.append("<option >请选择</option>");
  	 for ( var i = 0; i < data.length; i++) {
  		 if( data[i].selected =='selected'){
   			cityName.append("<option value=" + data[i].cityCde + "  id="+  data[i].py+" selected='true' >"+ data[i].cityNme + "</option>");
 		}else{
 				//cityName.append("<option value=" + data[i].cityCde +"  >"+ data[i].cityNme + "</option>");
 				cityName.append("<option value=" + data[i].cityCde + "  id="+  data[i].py+">"+ data[i].cityNme + "</option>");
 		}
 	 }
	 }
	 );      
	  roleSelectChanged();  
 }
 
 //当选中一个省份后，查询对应的市区名称
 function sel1(){
  var stateName = $("#stateName");
  if(stateName.val() != "0"){
    var url = "<%=basePath%>base/ajaxpage.jsp?objectName=SMECustomerInfo&objectEvent=LoadCity";
	var url = url+"&stateCde='"+stateName.val()+"'&r="+Math.random();
	$.get(url, function(data){
	var data = eval("(" + data + ")");
  	var cityName = $("#cityName");
 	 cityName.empty();
 	 cityName.append("<option value=0>请选择</option>");
  	for ( var i = 0; i < data.length; i++) {
   		cityName.append("<option value=" + data[i].cityCde + "  id="+  data[i].py+" selected=" + data[i].selected + ">"+ data[i].cityNme + "</option>");
   		//cityName.append("<option value=" + data[i].cityCde + "  id="+  data[i].py+">"+ data[i].cityNme + "</option>");
 	 }
	 }
	 );  
  }else{
   //当用户没有选择省份的时候，就将市区下拉列表框中原有的“请选择”字样删除。
   $("#cityName").empty();
  }
 
 }
 function submitform()
{		
		var rules = {
 				  formName:'form1',
 				  addressDetail:{minLength: 1,maxLength:255,type:"string"},
 				  postCode:{minLength:0,maxLength: 20,type:"string"},
 				  name:{minLength: 0,maxLength:255,type:"string"}
			  };
		validateForm(rules,"","");  
	
}
 
 function provincePYSel(){
	 var currentVal = $("#stateNamePy").val();
	 var select = document.getElementById("stateName");
	 for(var i=0; i<select.options.length; i++){
	 	if(select.options[i].id == currentVal){
	 		var serv = $("#stateName").find("option:selected").text();
	 		$("#stateName").find("option[text='"+serv+"']").attr("selected",false);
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
</head>
  
<body>
<form name="form1" id="form1" action="<%=basePath%>base/customerInfo/SMEcustomerInfoAlter.jsp?objectName=SMECustomerInfo&objectEvent=CustomerInfoAddressAddSave" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="taskId" value="<c:out value="${taskId}"/>"/>
<input type="hidden"  name="currStage" value="<c:out value="${caseType.caseTypeNameCn}"/>"/>
<input type="hidden"  name="roleDsc" id="roleDsc" value=""/>
<input type="hidden"  name="stateName" id="stateNameValue" value=""/>
<input type="hidden"  name="cityName" id="cityNameValue" value=""/>
<input type="hidden"  name="id" value="<c:out value="${wcsAddress.id}"/>"/>
<input type="hidden"  name="addressTypeDsc" id="addressTypeDsc" value=""/>
<input type="hidden"  name="contractId" value="<c:out value="${contractId}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">
	
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="Role"/></td>
			<td>
			<select id="role" name="role" size="1" onchange="javascript:roleSelectChanged()" >
			   <option value=""></option>
			   <c:forEach items="${roleList}" var="list">
			   				<c:if test="${list['selected']!=''}" >
			   					<option selected="true" value="<c:out value="${list['id']}"/>"  ><c:out value="${list['value']}" /></option>
							</c:if>
							<c:if test="${list['selected']!='selected'}" >
							<option  value="<c:out value="${list['id']}"/>"  ><c:out value="${list['value']}" /></option>
							</c:if>
				</c:forEach>
			 </select><font color="red">*</font>
			</td>
		</tr>
		<tr id="bpNameDiv" <c:if test="${wcsAddress.bpRoleCde=='00003'}" >style="display:none;"</c:if>>
			<td><fmt:message key="name"/></td>
			<td>
				<input type="text" id="name" name="name" maxlength="255" value="<c:out value="${bpName}"/>"> <font color="red">*</font>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="addressType"/></td>
			<td>
			<select id="addressType" name="addressType" size="1" >
			   <option value=""></option>
			   <c:forEach items="${addressTypeList}" var="list">
			   				<c:if test="${list['selected']!=''}" >
			   					<option selected="true" value="<c:out value="${list['id']}"/>"  >
			   					<c:out value="${list['value']}" /></option>
							</c:if>
							<c:if test="${list['selected']!='selected'}" >
							<option  value="<c:out value="${list['id']}"/>"  >
		   					<c:out value="${list['value']}" /></option>
							</c:if>
				</c:forEach>
			 </select><font color="red">*</font>
			</td>
		</tr>
		<tr>
		<td><fmt:message key="CaseSumNew.stateNme"/></td>
		<td>
		<input type="text" id="stateNamePy" name="stateNamePy" onkeyup="provincePYSel()" value="" size="5"/>
		 <select id="stateName" name="stateCde" onchange="sel1()" style="width: 70px">
 		</select><font color="red">*</font>
		</td>
		</tr>
		<tr>
		<td><fmt:message key="CaseSumNew.cityNme"/></td>
		<td>
		<input type="text" id="cityNamepy" name="cityNamepy" onkeyup="cityPYSel()" value="" size="5"/>
		 	<select id="cityName" name="cityCde" onchange="sel2()" style="width: 70px">
 			</select><font color="red">*</font>
		</td>
		</tr>
		
		<tr>
		
		<tr>
		<td><fmt:message key="ContactAddress"/></td>
		<td>
			<input type="text" name="addressDetail" id="addressDetail" value="<c:out value="${wcsAddress.addressDetail}"/>"/><font color="red">*</font>
		</td>
		</tr>
		<tr>
		<td><fmt:message key="Postcode"/></td>
		<td>
			<input type="text" name="postCode" id="postCode" value="<c:out value="${wcsAddress.postCode}"/>"/>
		</td>
		</tr>
		<tr>
		<tr>
		<td><fmt:message key="isValid"/></td>
		<td>
		<select id="isValid" name="isValid" size="1" >
		   <option value=""></option>
		   <c:forEach items="${validList}" var="list">
		   				<c:if test="${list['selected']!=''}" >
		   					<option selected="true" value="<c:out value="${list['id']}"/>"  >
		   					<c:out value="${list['value']}" /></option>
						</c:if>
						<c:if test="${list['selected']!='selected'}" >
						<option  value="<c:out value="${list['id']}"/>"  >
	   					<c:out value="${list['value']}" /></option>
						</c:if>
			</c:forEach>
		 </select>
		</td>
		</tr>
	</tbody>
	<tr>
		<td style="align: right;" colspan="2">
				<a class="btn blue"
								href="SMEcustomerInfoAlter.jsp?objectName=SMECustomerInfo&objectEvent=CustomerInfoView&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&contractId=<c:out value="${contractId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random()><fmt:message
									key="returnBackPre" />
				</a>
		</td>
	</tr>
	</table>

</div>
</form>
<script>
      jQuery(document).ready(function() {    
  
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         }
      });
    </script>
</body>
</html>
