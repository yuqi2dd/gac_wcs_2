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
function getReturnData(){
	form1.submit();
}
</script>
</head>
  
<body>
<form name="form1" action="<%=basePath%>base/task/flagmaintain.jsp?objectName=FlagMaintain&objectEvent=SetFlag" method="post">
	<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
	<input type="hidden" name="seqId" value="<c:out value="${CaseFlag.seqId}"/>">
	<input type="hidden" name="fromPage" value="<c:out value="${fromPage}"/>">

<table class="dataTable table-striped table-hover table-border">
	<thead><fmt:message key="addrConCode"/></thead>
	<tbody>
		<tr>
			<td width="20%" colspan="2"><fmt:message key="Project"/></td>
			<c:forEach items="${addrConCode}" var="row">
				<td width="10%"><c:out value="${row['VALUE']}"/></td>
			</c:forEach>
		</tr>
		<tr>
			<td rowspan="3"><fmt:message key="HomeAddress"/></td>
			<td><input class="cb1" type="checkbox" name="homeaddr1_avl" id="homeaddr1_avl"><fmt:message key="CaseSumNew.bpMain.businessPartnerNme"/></td>
			<c:forEach items="${addrConCode}" var="row">
				<td><input type="radio" name="ha1" id="ha1" class="ha1" value="<c:out value="${row['ID']}"/>"/></td>
			</c:forEach>
		</tr>
		<tr>
			<td><input class="cb1" type="checkbox" name="homeaddr2_avl" id="homeaddr2_avl"><fmt:message key="coborrower"/></td>
			<c:forEach items="${addrConCode}" var="row">
				<td><input type="radio" name="ha2" id="ha2" class="ha2" value="<c:out value="${row['ID']}"/>"/></td>
			</c:forEach>
		</tr>
		<tr>
			<td><input class="cb1" type="checkbox" name="homeaddr3_avl" id="homeaddr3_avl"><fmt:message key="guarantor"/></td>
			<c:forEach items="${addrConCode}" var="row">
				<td><input type="radio" name="ha3" id="ha3" class="ha3" value="<c:out value="${row['ID']}"/>"/></td>
			</c:forEach>
		</tr>
		
		<tr>
			<td rowspan="3"><fmt:message key="UnitAddress"/></td>
			<td><input class="cb1" type="checkbox" name="workaddr1_avl" id="workaddr1_avl"><fmt:message key="CaseSumNew.bpMain.businessPartnerNme"/></td>
			<c:forEach items="${addrConCode}" var="row">
				<td><input type="radio" name="wa1" id="wa1" class="wa1" value="<c:out value="${row['ID']}"/>"/></td>
			</c:forEach>
		</tr>
		<tr>
			<td><input class="cb1" type="checkbox" name="workaddr2_avl" id="workaddr2_avl"><fmt:message key="coborrower"/></td>
			<c:forEach items="${addrConCode}" var="row">
				<td><input type="radio" name="wa2" id="wa2" class="wa2" value="<c:out value="${row['ID']}"/>"/></td>
			</c:forEach>
		</tr>
		<tr>
			<td><input class="cb1" type="checkbox" name="workaddr3_avl" id="workaddr3_avl" ><fmt:message key="guarantor"/></td>
			<c:forEach items="${addrConCode}" var="row">
				<td><input type="radio" name="wa3" id="wa3" class="wa3" value="<c:out value="${row['ID']}"/>"/></td>
			</c:forEach>
		</tr>
	</tbody>
	</table>
	
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td width="20%"><input class="cb2" type="checkbox" name="fraud_avl" id="fraud_avl"><fmt:message key="fraudCode"/></td>
			<td>
				<c:forEach items="${fraudCodeList}" var="row">
					<input type="checkbox" name="fraudcode" id="fraudcode" class="fraudcode" value="<c:out value="${row['ID']}"/>"/>
					<c:out value="${row['VALUE']}"/>
				</c:forEach>
				<input type="hidden" name="sendData" id="sendData"/>
			</td>
		</tr>
		
		<tr>
			<td><input class="cb1" type="checkbox" name="sensitive_avl" id="sensitive_avl"><fmt:message key="ClientGroupCode"/></td>
			<td>
				<c:forEach items="${clientCodeList}" var="row">
					<input type="radio" name="clientcode"  class="clientcode" value="<c:out value="${row['ID']}"/>"/>
					<c:out value="${row['VALUE']}"/>
				</c:forEach>
			</td>
		</tr>
		
		<tr>
			<td><input class="cb1" type="checkbox" name="sbcon_avl" id="sbcon_avl"><fmt:message key="strawbuyercon"/></td>
			<td>
				<c:forEach items="${strawbuyerConCode}" var="row">
					<input type="radio" name="strawbuyercon" class="strawbuyercon" value="<c:out value="${row['ID']}"/>"/>
					<c:out value="${row['VALUE']}"/>
				</c:forEach>
			</td>
		</tr>
		
		<tr>
			<td><input class="cb1" type="checkbox" name="fieldcon_avl" id="fieldcon_avl"><fmt:message key="fieldConCode"/></td>
			<td>
				<c:forEach items="${fieldConCode}" var="row">
					<input type="radio" name="fieldcon" class="fieldcon" id="fieldcon" value="<c:out value="${row['ID']}"/>"/>
					<c:out value="${row['VALUE']}"/>
				</c:forEach>
			</td>
		</tr>
		
		<tr>
			<td><input class="cb1" type="checkbox" name="vehicon_avl" id="vehicon_avl"><fmt:message key="vehicleConCode"/></td>
			<td>
				<c:forEach items="${vehicleConCode}" var="row">
					<input type="radio" name="vehicon" class="vehicon" value="<c:out value="${row['ID']}"/>"/>
					<c:out value="${row['VALUE']}"/>
				</c:forEach>
			</td>
		</tr>
</tbody>
</table>
<table class="dataTable table-striped table-hover table-border" >
	<tbody>
		<tr>
			<td width="30%"><input type="checkbox" name="GPS" id="GPS"><fmt:message key="collectorGPS"/></td>
			<td width="30%"><input type="checkbox" name="collectionPauseFlag" id="collectionPauseFlag"><fmt:message key="collectionPauseFlag"/></td>
			<td width="40%"><input type="checkbox" name="signJurisdictionFlag" id="signJurisdictionFlag"/><fmt:message key="signJurisdictionFlag"/></td>
		</tr>
		<tr>
			<td><input type="checkbox" name="manualRiskFlag" id="manualRiskFlag"><fmt:message key="manualRisk"/></td>
			<td><input type="checkbox" name="lostContactFlag" id="lostContactFlag"><fmt:message key="lostContactFlag"/></td>
			<td><input type="checkbox" name="outsourceLitigaFlag" id="outsourceLitigaFlag"><fmt:message key="outsourceLitigaFlag"/></td>
		</tr>
		<tr>
			<td>
				<c:if test="${editPower=='Y'}">
					<input type="checkbox" name="odLBFlag" id="odLBFlag" value='W'/><fmt:message key="CaseSumNew.litigaFlag"/>
				</c:if>
			</td>
			<td>
				<c:if test="${not empty ncaWriteoffFlag}">
					<input type="checkbox" name="ncaWriteoffFlag" id="ncaWriteoffFlag"><fmt:message key="ncaWriteoffFlag"/>
				</c:if>
			</td>
			<td>
				<c:if test="${editPower=='Y'}">
					<input type="checkbox" name="deathFlag" id="deathFlag"><fmt:message key="deathFlag"/>
				</c:if>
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
         	 parent.handleReturn("Refresh");
         }else if(t=="taskview"){//"外包诉讼标识"变更时会触发任务队列的流转，需要重新刷新【任务处理】的任务列表
			 var page = "tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList";
			 parent.closeDialogRefresh(page);
		 }else if(t=="caseview"){//"外包诉讼标识"变更时会触发任务队列的流转，需要重新刷新【专员外包案件处理】的任务列表
			 var page = "../../collection/agent/cs/caselist.jsp?objectName=AgentCaseManager&objectEvent=Query";
			 parent.closeDialogRefresh(page);
		 }
      });
      
      jQuery(document).ready(function() {
		$(".cb1").click(function(){
			var r=$(this).parent().parent().find("input:radio");
			if ($(this).attr("checked")!="checked"){
				r.attr("disabled","disabled");
			}else{
				r.removeAttr("disabled");
			}
	});});
	
      
      jQuery(document).ready(function() {
  		$(".cb2").click(function(){
  			var r=  $("input[name='fraudcode']");
  			if ($(this).attr("checked")!="checked"){
  				r.attr("disabled","disabled");
  			}else{
  				r.removeAttr("disabled");
  			}
  	});});
      
	jQuery(document).ready(function() { 
	
     	  if("<c:out value="${CaseFlag.homeAddr1FlagOn}"/>"=="Y"){	
     	   $("#homeaddr1_avl").attr("checked","checked");
     	   $(".ha1[value='<c:out value="${CaseFlag.homeAddr1Flag}"/>']").attr("checked","checked");
     	   }else 
     	   $(".ha1").attr("disabled","disabled");
     	  	      
      	  if("<c:out value="${CaseFlag.homeAddr2FlagOn}"/>"=="Y"){
     	     $("#homeaddr2_avl").attr("checked","checked");
     	 	 $(".ha2[value='<c:out value="${CaseFlag.homeAddr2Flag}"/>']").attr("checked","checked");
     	 }else 
   	  	 $(".ha2").attr("disabled","disabled");
   	  	 
	       if("<c:out value="${CaseFlag.homeAddr3FlagOn}"/>"=="Y"){
         $("#homeaddr3_avl").attr("checked","checked");
         $(".ha3[value='<c:out value="${CaseFlag.homeAddr3Flag}"/>']").attr("checked","checked");
       }else 
       	$(".ha3").attr("disabled","disabled");
	      
      	  
      	 if("<c:out value="${CaseFlag.workAddr1FlagOn}"/>"=="Y"){
     	  	$("input[name='workaddr1_avl']").attr("checked","checked");
     	  	$(".wa1[value='<c:out value="${CaseFlag.workAddr1Flag}"/>']").attr("checked","checked");
     	  	} else 
     	  	$(".wa1").attr("disabled","disabled");

     	  if("<c:out value="${CaseFlag.workAddr2FlagOn}"/>"=="Y"){
     	  	$("input[name='workaddr2_avl']").attr("checked","checked");
     	  	$(".wa2[value='<c:out value="${CaseFlag.workAddr2Flag}"/>']").attr("checked","checked");
     	  	} else 
     	  	$(".wa2").attr("disabled","disabled");
     	  	
     	  if("<c:out value="${CaseFlag.workAddr3FlagOn}"/>"=="Y"){
     	  	$("input[name='workaddr3_avl']").attr("checked","checked");
     	  	$(".wa3[value='<c:out value="${CaseFlag.workAddr3Flag}"/>']").attr("checked","checked");
     	  	} else 
     	  	$(".wa3").attr("disabled","disabled");
      	  
      	   if("<c:out value="${fraud_avl}"/>"=="Y"){
     	       $("#fraud_avl").attr("checked","checked");
     	      var arr = "<c:out value="${fraudCode}"/>".split(',');
	     	     for(var i in arr){
	 	   	    	$("input[name='fraudcode'][value='"+arr[i]+"']").attr("checked","checked");
	 	   	     }
   	       		//$(".fraudcode[value='<c:out value="${fraudCode}"/>']").attr("checked","checked");
   	       	 	//$("input[name='fraudcode'][value='20003']").attr("checked","checked");
   	       	//var arr = '123,abc,xy,hi'.split(',');
	   	     
  	       }else
			$(".fraudcode").attr("disabled","disabled");
			
     	  if("<c:out value="${sensitive_avl}"/>"=="Y"){
     	       $("#sensitive_avl").attr("checked","checked");
     	  	   $(".clientcode[value='<c:out value="${clientGroupCode}"/>']").attr("checked","checked");
     	  }else 
     	  	   $(".clientcode").attr("disabled","disabled");
     	  
     	  if("<c:out value="${CaseFlag.strawBuyerOn}"/>"=="Y"){
     	       $("#sbcon_avl").attr("checked","checked");
     	       $(".strawbuyercon[value='<c:out value="${CaseFlag.strawBuyer}"/>']").attr("checked","checked");
   	   }else 
   	   	$(".strawbuyercon").attr("disabled","disabled");
     	  
     	  if("<c:out value="${CaseFlag.fieldFlagOn}"/>"=="Y"){
     	       $("#fieldcon_avl").attr("checked","checked");
     	       $(".fieldcon[value='<c:out value="${CaseFlag.fieldFlag}"/>']").attr("checked","checked");
     	       }else 
     	       $(".fieldcon").attr("disabled","disabled");
     	  
     	  if("<c:out value="${CaseFlag.vehicleFlagOn}"/>"=="Y"){
     	       $("#vehicon_avl").attr("checked","checked");
     	  	   $(".vehicon[value='<c:out value="${CaseFlag.vehicleFlag}"/>']").attr("checked","checked");
     	  	   }else 
     	  	   $(".vehicon").attr("disabled","disabled");
     	  
     	  if("<c:out value="${CaseFlag.gpsFlag}"/>"=="Y")     $("#GPS").attr("checked","checked");
     	  if("<c:out value="${collectionPauseFlag}"/>"=="Y")     $("#collectionPauseFlag").attr("checked","checked");
     	  <c:if test="${not empty ncaWriteoffFlag}">
     	  if("<c:out value="${ncaWriteoffFlag}"/>"=="Y")     $("#ncaWriteoffFlag").attr("checked","checked");
     	  </c:if>
     	  if("<c:out value="${manualRiskFlag}"/>"=="Y")     $("#manualRiskFlag").attr("checked","checked");
     	  if("<c:out value="${signJurisdictionFlag}"/>"=="Y")     $("#signJurisdictionFlag").attr("checked","checked");
     	  if("<c:out value="${lostContactFlag}"/>"=="Y")     $("#lostContactFlag").attr("checked","checked");
		  if("<c:out value="${outsourceLitigaFlag}"/>"=="Y")     $("#outsourceLitigaFlag").attr("checked","checked");
		  if("<c:out value="${deathFlag}"/>"=="Y")     $("#deathFlag").attr("checked","checked");
     	  
     	 // alert("<c:out value="${odLBFlag}"/>");
     	  //如果是诉讼标识是Y，则不能再修改；
     	  if("<c:out value="${odLBFlag}"/>"=="W"||"<c:out value="${odLBFlag}"/>"=="Y") {
     	     // alert(("<c:out value="${odLBFlag}"/>"=="W"||"<c:out value="${odLBFlag}"/>"=="Y"));
     		  $("#odLBFlag").attr("checked","checked");
     		  if("<c:out value="${odLBFlag}"/>"=="Y"){
     			 $("#odLBFlag").attr("disabled","disabled");
     		  }
     	  }
   	  });

	jQuery(document).ready(function() { 
		$("#ha1,#ha2,#ha3,#wa1,#wa2,#wa3,#homeaddr1_avl,#homeaddr2_avl,#homeaddr3_avl,workaddr1_avl,#workaddr2_avl,#workaddr3_avl").click(function(){
				var isCheck = false;
			 if($("#homeaddr1_avl").attr("checked") && $("input[name='ha1']:checked").val() == '00003'){
				// if($("input[name='ha1']:checked").val() == '00003'){}
					 isCheck = true;
				 
			 }else if($("#homeaddr2_avl").attr("checked") && $("input[name='ha2']:checked").val() == '00003'){
				 //if($("input[name='ha2']:checked").val() == '00003'){ }
					 isCheck = true;
				
			 }else if($("#homeaddr3_avl").attr("checked") && $("input[name='ha3']:checked").val() == '00003'){
				// if($("input[name='ha3']:checked").val() == '00003'){ }
					 isCheck = true;
				
			 }else if($("#workaddr1_avl").attr("checked") && $("input[name='wa1']:checked").val() == '00003'){
				 ///if($("input[name='wa1']:checked").val() == '00003'){}
					 isCheck = true;
				 
			 }else if($("#workaddr2_avl").attr("checked") &&  $("input[name='wa2']:checked").val() == '00003'){
				// if( $("input[name='wa2']:checked").val() == '00003'){}
				 	isCheck = true;
				 
			 }else if($("#workaddr3_avl").attr("checked") && $("input[name='wa3']:checked").val() == '00003'){
				// if($("input[name='wa3']:checked").val() == '00003'){}
				 	isCheck = true;
				 
			 }else{
				 isCheck = false;
			 }
			 if(isCheck == true){
				 $("input[name='fraud_avl']").each(function () {
		                $(this).attr("checked", "checked");
		            });
					var r=  $("input[name='fraudcode']");
		  			if ($("#fraud_avl").attr("checked")){
		  				//r.attr("disabled","disabled");
		  				r.removeAttr("disabled");
		  			}
				    $("input[name='fraudcode'][value='10005']").each(function () {
		                $(this).attr("checked", "checked");
		            });
			 }else{
				 $("input[name='fraudcode'][value='10005']").each(function () {
		                $(this).attr("checked", false);
		           });
			 }
		});
	});

	jQuery(document).ready(function() { 
		$("input[name='fraudcode'][value='10005']").click(function(){
				var isCheck = false;
			 if($("#homeaddr1_avl").attr("checked")){
				 if($("input[name='ha1']:checked").val() == '00003'){
					 isCheck = true;
				 }
			 }else if($("#homeaddr2_avl").attr("checked")){
				 if($("input[name='ha2']:checked").val() == '00003'){
					 isCheck = true;
				 }
			 }else if($("#homeaddr3_avl").attr("checked")){
				 if($("input[name='ha3']:checked").val() == '00003'){
					 isCheck = true;
				 }
			 }else if($("#workaddr1_avl").attr("checked")){
				 if($("input[name='wa1']:checked").val() == '00003'){
					 isCheck = true;
				 }
			 }else if($("#workaddr2_avl").attr("checked")){
				 if( $("input[name='wa2']:checked").val() == '00003'){
				 	isCheck = true;
				 }
			 }else if($("#workaddr3_avl").attr("checked")){
				 if($("input[name='wa3']:checked").val() == '00003'){
				 	isCheck = true;
				 }
			 }else{
				 isCheck = false;
			 }
			 if(isCheck == true){
				 	alert('家庭地址或单位地址存在虚假不能取消	该标识！');
				 	$("input[name='fraudcode'][value='10005']").each(function () {
		                $(this).attr("checked", "checked");
		            });
			 }else{
				 alert('请先选中家庭地址或单位地址存在虚假标识！');
				 $("input[name='fraudcode'][value='10005']").each(function () {
		                $(this).attr("checked", false);
		           });
			 }
		});
	});
	
	jQuery(document).ready(function() { 
		$("#fraud_avl").click(function(){
			var isCheck = false;
			 if($("input[name='fraudcode'][value='10005']").attr("checked")){
				 isCheck = true;
			 }
			 if(isCheck == true){
				 	alert('【高级】虚假申请材料标识存在依赖，请先移除该标识！');
				 	$("#fraud_avl").each(function () {
		                $(this).attr("checked", "checked");
		            });
				 	var r=  $("input[name='fraudcode']").removeAttr("disabled");
		  			//r.removeAttr("disabled");
			 }
		});
	});
 </script>
</body>
</html>
