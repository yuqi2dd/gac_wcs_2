<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<script type="text/javascript">
var hwtypes = '<c:out value="${HWTYPES}"/>';//已经提交减免的类型

var crtypes = '<c:out value="${CRTYPES}"/>';//当天已经审批的费用减免

function waiveOff(contractId,feeCode,seq,settleAmt, waiveoffedAmt,adjustamt){
	if(hwtypes.indexOf(","+contractId+"_1_"+seq+",") >= 0){
		alert("减免顺序为:"+seq+'的费用减负已经申请减免');
		return ;
	 }
	if(crtypes.indexOf(","+contractId+"_1_"+seq+"_0,") >= 0){
		alert("减免顺序为:"+seq+'的费用当天已经审批，无法再次发起');
		return ;
	 }
   //费用减免,ABS标识提示
    if('Y'== '<c:out value="${absFlag}" default="N"/>' && !confirm("该案件为abs案件，是否确认执行费用减免?")){
     return;
    }
	var params = '&caseId=<c:out value="${caseId}"/>&taskId=<c:out value="${taskId}"/>&contractId='+contractId+'&chargeCde='+feeCode+'&chargeSeq='+seq;
	parent.parent.showDialog(window,600,350,"费用减免","<%=basePath%>base/waiveOff/waiveOffApply.jsp?objectName=SMEFeeWaiveoff&objectEvent=PreFeeWaiveOff"+params);
}

function rentalOverIns(contractId,rentalId,seq){
	if(hwtypes.indexOf(","+contractId+"_2_"+seq+"_"+rentalId+",") >= 0){
		alert("月供ID:"+rentalId+"且序列号为:"+seq+'的逾期利息已经申请减免');
		return ;
	 }
	//费用减免,ABS标识提示
	if('Y'== '<c:out value="${absFlag}" default="N"/>' && !confirm("该案件为abs案件，是否确认执行费用减免?")){
		return;
	}
	var params = '&caseId=<c:out value="${caseId}"/>&taskId=<c:out value="${taskId}"/>&contractId='+contractId+'&rentalId='+rentalId+'&seq='+seq;
	parent.parent.showDialog(window,600,400,"逾期利息减免","<%=basePath%>base/waiveOff/rentalOverInstApply.jsp?objectName=SMEFeeWaiveoff&objectEvent=PreWaiveInterest"+params);
}

function rentalInst(contractId,rentalId,amt){
	
	if(hwtypes.indexOf(","+contractId+"_3_"+rentalId+",") >= 0){
	   	alert("月供ID:"+rentalId+'的月供利息已经申请减免');
	   	return ;
   	 }
	//费用减免,ABS标识提示
	if('Y'== '<c:out value="${absFlag}" default="N"/>' && !confirm("该案件为abs案件，是否确认执行费用减免?")){
		return;
	}
	
	
	if(amt <= 0){
	   alert('本金小于等于0,无需减免');
	   return;
	}
	var params = '&caseId=<c:out value="${caseId}"/>&taskId=<c:out value="${taskId}"/>&contractId='+contractId+'&rentalId='+rentalId;
	parent.parent.showDialog(window,600,300,"月供利息减免","<%=basePath%>base/waiveOff/rentalInstApply.jsp?objectName=SMEFeeWaiveoff&objectEvent=PreWaiveRentalInst"+params);
}

function afterWriteOff(contractId,typeId,amt){

	if(typeId=="4"){
		 if(hwtypes.indexOf(","+contractId+"_4,") >= 0){
		   	alert('冲账后本金已经申请减免');
		   	return;
	   	 }
	 }
	 else if(typeId=="5"){
		 if(hwtypes.indexOf(","+contractId+"_5,") >= 0){
		   	alert('冲账后利息已经申请减免');
		   	return;
	   	 }
	 }
	 else if(typeId=="6"){
		 if(hwtypes.indexOf(","+contractId+"_6,") >= 0){
		   	alert('冲账后费用已经申请减免');
		   	return;
	   	 }
	 }
	 else if(typeId=="7"){
		 if(hwtypes.indexOf(","+contractId+"_7,") >= 0){
		   	alert('WCS产生利息已经申请减免');
		   	return;
	   	 }
	 }
	 else if(typeId=="8"){
		 if(hwtypes.indexOf(","+contractId+"_8,") >= 0){
		   	alert('冲账后利息已经申请减免');
		   	return;
	   	 }
	 }
	//费用减免,ABS标识提示
	if('Y'== '<c:out value="${absFlag}" default="N"/>' && !confirm("该案件为abs案件，是否确认执行费用减免?")){
		return;
	}
	
   if(amt <= 0){
	   alert('本金小于等于0,无需减免');
	   return;
   }
   
   	if(hwtypes.indexOf(","+contractId+"_"+typeId) >= 0){
	   	alert('<fmt:message key="havaNoHandler" />');
	   	return;
   	}

	var params = '&caseId=<c:out value="${caseId}"/>&taskId=<c:out value="${taskId}"/>&contractId='+contractId+'&typeId='+typeId+'&amt='+amt;
	parent.parent.showDialog(window,600,350,"核销后费用减免","<%=basePath%>base/waiveOff/afterApply.jsp?objectName=SMEFeeWaiveoff&objectEvent=PreAfterApply"+params);
}

function singleSyn(id){
	var url = "<%=basePath%>base/ajaxpage.jsp?objectName=FeeWaiveoff&objectEvent=SingleSyn&id="+id;
	showWait(true);
	$.get(url, function(result){
		if(result = 'Y'){
			alert('<fmt:message key="hasSyn" />');
		}else{
			alert('<fmt:message key="noSyn" />');
		}
		showWait(false);
		location.reload(true);
	 });
}

function showWait(show)
{
		if(show)
		{
			//alert(show);
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}

// 选中了的费用减免金额
var chargeToWaive = 0;
// 选中了的逾期利息减免金额
var odInt = 0;
// 选中了的月供利息减免金额
var mInt = 0;

var packagePrincipal=0;
var packageInterest = 0;
var packageCharge = 0;
var wcsInterest =0;
var wcsCharge = 0;

// 选中或者未选中 费用减免金额
function  chargeToWaiveChg(objToWaive,seq,contractId){

	if(hwtypes.indexOf(","+contractId+"_1_"+seq+",") >= 0){
		alert("减免顺序为:"+seq+'的费用减负已经申请减免');
		objToWaive.checked = '';
		return false;
	 }
	if(crtypes.indexOf(","+contractId+"_1_"+seq+"_0,") >= 0){
		alert("减免顺序为:"+seq+'的费用当天已经审批，无法再次发起');
		return ;
	 }
   var objValues = objToWaive.value.split("_");
   var amt = objValues[0];

   var settleAmt = objValues[4];
   var waiveAmt = objValues[5];
   var adjustAmt = objValues[6];
   if(objToWaive.checked){
	//   if (settleAmt > 0) {
		//	 chargeToWaive = chargeToWaive + parseFloat(amt) - parseFloat(settleAmt) - parseFloat(waiveAmt);
		// 	alert(chargeToWaive);
	//	 } else {
		//	 chargeToWaive = chargeToWaive + parseFloat(amt);
		// }
	   chargeToWaive = chargeToWaive + (parseFloat(amt) - parseFloat(settleAmt) - parseFloat(waiveAmt) -  parseFloat(adjustAmt) );
   // chargeToWaive = chargeToWaive + parseFloat(amt);
   }
   else{
	   chargeToWaive = chargeToWaive -  (parseFloat(amt) - parseFloat(settleAmt) - parseFloat(waiveAmt) -  parseFloat(adjustAmt) );
	  // if (settleAmt > 0) {
		//   	 chargeToWaive = chargeToWaive - + parseFloat(amt) + parseFloat(settleAmt) + parseFloat(waiveAmt);
		// } else {
		//	 chargeToWaive = chargeToWaive - parseFloat(amt);
	 // }
   }
   
   showSelectedFee();
}

// 选中或者未选中 逾期利息减免金额
function  odIntToWaiveChg(objToWaive,rental,seq,contractId){
	if(hwtypes.indexOf(","+contractId+"_2_"+seq+"_"+rental+",") >= 0){
		alert("月供ID:"+rental+"且序列号为:"+seq+'的逾期利息已经申请减免');
		objToWaive.checked = '';
		return false;
	 }
	
   var objValues = objToWaive.value.split("_");
   var amt = objValues[0];
   
   if(objToWaive.checked){
     odInt = odInt + parseFloat(amt);
   }
   else{
     odInt = odInt - parseFloat(amt);
   }
   
   showSelectedFee();
}

// 选中或者未选中 月供利息减免金额
function  mIntToWaiveChg(objToWaive,rental,contractId){
   	var objValues = objToWaive.value.split("_");
   	var amt = objValues[0];
   	
   	if(hwtypes.indexOf(","+contractId+"_3_"+rental+",") >= 0){
	   	alert("月供ID:"+rental+'的月供利息已经申请减免');
	   	objToWaive.checked = '';
	   	return false;
   	 }
   	
   	
   	if(objToWaive.checked){
     	mInt = mInt + parseFloat(amt);
   	} else {
     	mInt = mInt - parseFloat(amt);
   	}
   
   	showSelectedFee();
}

// 选中或者未选中 核销后的金额
function wOToWaiveChg(objToWaive, amtType,contractId){
	 
	var objValues = objToWaive.value.split("_");
	
	var amt = objValues[0];
	if(amtType=="4"){
		 if(hwtypes.indexOf(","+contractId+"_4,") >= 0){
		   	alert('冲账后本金已经申请减免');
		   	objToWaive.checked = '';
		   	return;
	   	 }
		 
	     if(objToWaive.checked){
		     packagePrincipal = parseFloat(objToWaive.value);
		 }
		 else{
		     packagePrincipal=0;
		 }
	 }
	 else if(amtType=="5"){
		 if(hwtypes.indexOf(","+contractId+"_5,") >= 0){
		   	alert('冲账后利息已经申请减免');
		   	objToWaive.checked = '';
		   	return;
	   	 }
	 
	     if(objToWaive.checked){
		     packageInterest = parseFloat(objToWaive.value);
		 }
		 else{
		     packageInterest=0;
		 }
	 }
	 else if(amtType=="6"){
		 if(hwtypes.indexOf(","+contractId+"_6,") >= 0){
		   	alert('冲账后费用已经申请减免');
		   	objToWaive.checked = '';
		   	return;
	   	 }
	 
	    if(objToWaive.checked){
		     packageCharge = parseFloat(objToWaive.value);
		 }
		 else{
		     packageCharge=0;
		 }
	 }
	 else if(amtType=="7"){
		 if(hwtypes.indexOf(","+contractId+"_7,") >= 0){
		   	alert('WCS产生利息已经申请减免');
		   	objToWaive.checked = '';
		   	return;
	   	 }
	 
	    if(objToWaive.checked){
		     wcsInterest = parseFloat(objToWaive.value);
		 }
		 else{
		     wcsInterest=0;
		 }
	 }
	 else if(amtType=="8"){
		 if(hwtypes.indexOf(","+contractId+"_8,") >= 0){
		   	alert('冲账后利息已经申请减免');
		   	objToWaive.checked = '';
		   	return;
	   	 }
	 
	    if(objToWaive.checked){
		     wcsCharge = parseFloat(objToWaive.value);
		 }
		 else{
		     wcsCharge=0;
		 }
	 }
	 showSelectedFee();
}

// 设置全部减免项为选中或者不选中状态
function seleAll(obj, feeType){
   // 各减免项的Checkbox对象
   var feeItems;
   
   if(feeType==1){// 费用减免类
     chargeToWaive = 0;
     feeItems = $("input[name='chargeToWaive']");
   }
   else if(feeType==2){// 逾期利息类
     odInt = 0;
     feeItems = $("input[name='odIntToWaive']");
   }
   else if(feeType==3){// 月供利息类
     mInt = 0;
     feeItems = $("input[name='mIntToWaive']");
   }

  if(obj.checked){
       // 设置checkbox为选中状态并累加相关金额
       for(var i=0; i< feeItems.length;i++){
           var objToWaive = feeItems[i];
           var objValues = objToWaive.value.split("_");
		   var amt = objValues[0];
		   var contractId = objValues[3];
		   
		   objToWaive.checked= true;
		   		   
		   if(feeType==1){// 费用减免类
			 if(chargeToWaiveChg(objToWaive,objValues[2],contractId)!=false){
// 				 chargeToWaive = chargeToWaive + parseFloat(amt);				 
			 }
		   }
		   else if(feeType==2){// 逾期利息类
			 var objValues = objToWaive.value.split("_");
			 var rental = objValues[1];
			 var seq = objValues[2];
			 var contractId = objValues[5];
			 
			 if(odIntToWaiveChg(objToWaive,rental,seq,contractId)!=false){
// 		     	odInt = odInt + parseFloat(amt);
		     }
		   }
		   else if(feeType==3){// 月供利息类
			 var objValues = objToWaive.value.split("_");
			 var rental = objValues[1];
			 var contractId = objValues[2];
			 
			 if(mIntToWaiveChg(objToWaive,rental,contractId)!=false){
// 				 mInt = mInt + parseFloat(amt);
			 }
		   }	    
       }	   
  }
  else{
       // 设置checkbox为非选中状态
       for(var i=0; i< feeItems.length;i++){
          var objToWaive = feeItems[i];
          objToWaive.checked=false;
       }
  }
  
  showSelectedFee();
}

<%--显示选中的费用--%>
function showSelectedFee(){
  var waiverDec;
 
  // 是否已核销
  if('Y'=='<c:out value="${writeOffFlag}" default="N"/>'){
    waiverDec = "<font color='blue' >已选批量减免： CMS打包本金：  " + packagePrincipal.toFixed(2) 
      + " CMS打包利息：" + packageInterest.toFixed(2) + " CMS打包费用：" + packageCharge.toFixed(2) 
      + " WCS利息：" + wcsInterest.toFixed(2) + " WCS产生费用：" + wcsCharge.toFixed(2) 
      + " 总减免金额：" + (packagePrincipal + packageInterest + packageCharge + wcsInterest + wcsCharge).toFixed(2) + " </font>";

	  <c:if test="${notShowButton != 'Y'}">
     waiverDec = waiverDec + " <input type='button' value='批量减免' onclick='batchWaiveWO();'>";
	  </c:if>
  }
  else{
     waiverDec = "<font color='blue' >已选批量减免： 费用减免金额：  " + chargeToWaive.toFixed(2) 
      + " 逾期利息减免金额：" + odInt.toFixed(2) + " 月供利息减免金额：" + mInt.toFixed(2) 
      + " 总减免金额：" + (chargeToWaive + odInt + mInt).toFixed(2) + " </font>";

	  <c:if test="${notShowButton != 'Y'}">
     waiverDec = waiverDec + " <input type='button' value='批量减免' onclick='batchWaive();'>";
	  </c:if>
  }
  
  
  $("#selectedFeeDec").html(waiverDec);
}

function showAbsNotice(){
   var message;
 
    if('Y'== '<c:out value="${absFlag}" default="N"/>'){
     message ="<font color='red' >该案件为ABS案件</font>";
     $("#absNoice").html(message);
   }
   
   
}

// 处理批量减免(核销前)
function batchWaive(){
  if('Y'== '<c:out value="${absFlag}" default="N"/>' && !confirm("这是ABS案件，确认执行费用减免?")){
     return;
  }
  
  var feeArry= $(":checkbox");
  
  var selectedItems = 0;
  
  // 要传到后台的参数
  var paraChargeToWaive = "&paraChargeToWaive=";
  var paraOdIntToWaive = "&paraOdIntToWaive=";
  var paraMIntToWaive = "&paraMIntToWaive=";
  
  for(var i=0;i<feeArry.length;i++){   
    
    if(feeArry[i].checked==true){
        selectedItems++;
        
	    if(feeArry[i].name=='chargeToWaive'){
	      
	      //var objValues = feeArry[i].value.split("_");
          //var param = objValues[1]+"_"+objValues[2] + "_";
          
          var param = feeArry[i].value + "_";
          paraChargeToWaive = paraChargeToWaive + param;
	    }
	    else if(feeArry[i].name=='odIntToWaive'){
	      // var objValues = feeArry[i].value.split("_");
          //var param = objValues[1]+"_"+objValues[2] + "_";
          
          var param = feeArry[i].value + "_";
          paraOdIntToWaive = paraOdIntToWaive + param;
	    }
	    else if(feeArry[i].name=='mIntToWaive'){
	      //var objValues = feeArry[i].value.split("_");
          //var param = objValues[1] + "_";
          
          var param = feeArry[i].value + "_";
          paraMIntToWaive = paraMIntToWaive + param;
	    }
    }
  }
  
  if(selectedItems<1){
     alert("请选择减免项!");
     return;
  }

  var params = '&caseId=<c:out value="${caseId}"/>&taskId=<c:out value="${taskId}"/>&writeOffFlag=<c:out value="${writeOffFlag}"/>';
  params = params + paraChargeToWaive + paraOdIntToWaive + paraMIntToWaive;
  params = params + "&totalSelAmt="+(chargeToWaive + odInt + mInt).toFixed(2);

  parent.parent.showDialog(window,600,400,"批量费用减免","<%=basePath%>base/waiveOff/smeBatchWaiverApply.jsp?objectName=SMEFeeWaiveoff&objectEvent=PreBatchWaiver"+params);
}

// 处理批量减免(核销后)
function batchWaiveWO(){
  if('Y'== '<c:out value="${absFlag}" default="N"/>' && !confirm("这是ABS案件，确认执行费用减免?")){
     return;
  }  
  
 var feeArry= $(":checkbox");
  
  var selectedItems = 0;
  
  // 要传到后台的参数
  var packagePrincipalToWaive = "&paraPrincipalToWaive=";
  var packageInterestToWaive = "&paraInterestToWaive=";
  var packageChargeToWaive = "&paraChargeToWaive=";
  var wcsInterestToWaive = "&paraWcsInterestToWaive=";
  var wcsChargeToWaive = "&paraWcsChargeToWaive=";
 
  for(var i=0;i<feeArry.length;i++){   
    
    if(feeArry[i].checked==true){
        selectedItems++;
        alert(feeArry[i].name)
	    if(feeArry[i].name=='packagePrincipal'){
	      //var objValues = feeArry[i].value.split("_");
          //var param = objValues[1]+"_"+objValues[2] + "_";
          
          var param = feeArry[i].value + "_";
          packagePrincipalToWaive = packagePrincipalToWaive + param;
	    }
	    else if(feeArry[i].name=='packageInterest'){
	      // var objValues = feeArry[i].value.split("_");
          //var param = objValues[1]+"_"+objValues[2] + "_";
          
          var param = feeArry[i].value + "_";
          packageInterestToWaive = packageInterestToWaive + param;
	    }
	    else if(feeArry[i].name=='packageCharge'){
	      //var objValues = feeArry[i].value.split("_");
          //var param = objValues[1] + "_";
          var param = feeArry[i].value + "_";
          packageChargeToWaive = packageChargeToWaive + param;
	    }else if(feeArry[i].name=='wcsInterest'){
		      //var objValues = feeArry[i].value.split("_");
	          //var param = objValues[1] + "_";
          var param = feeArry[i].value + "_";
          wcsInterestToWaive = wcsInterestToWaive + param;
		  
	    }else if(feeArry[i].name=='wcsCharge'){
			      //var objValues = feeArry[i].value.split("_");
		          //var param = objValues[1] + "_";
		   var param = feeArry[i].value + "_";
		   wcsChargeToWaive = wcsChargeToWaive + param;
	    }
    }
  }
  
  var totalSelAmts=packagePrincipal+packageInterest+packageCharge+wcsInterest+wcsCharge;
  var params = '&caseId=<c:out value="${caseId}"/>&taskId=<c:out value="${taskId}"/>&writeOffFlag=<c:out value="${writeOffFlag}"/>';
  params = params + packagePrincipalToWaive+ packageInterestToWaive+ packageChargeToWaive+ wcsInterestToWaive+ wcsChargeToWaive
           + "&totalSelAmts="+totalSelAmts.toFixed(2)
           ;
  
  parent.parent.showDialog(window,600,400,"核销后批量费用减免","<%=basePath%>base/waiveOff/smeWoBatchWaiverApply.jsp?objectName=SMEFeeWaiveoff&objectEvent=PreBatchWaiver"+params);           
}
  
function handleReturnData(rtv){
	if(rtv=="Refresh"){
		window.location.href = window.location.href;
	}
}

//显示减免历史详细信息
function showDetailTab(tabIndex){
	var detailTabObj = document.getElementById("detailInfoTab"+tabIndex);
	if(detailTabObj.style.display == 'none'){
		detailTabObj.style.display = 'block';
	}else{
		detailTabObj.style.display = 'none';
	}
	
}

	
jQuery(document).ready(function() {   
   showSelectedFee();
   showAbsNotice();
         });
         
//取消减免申请
function waiveOffCancel(procInstId){
	var url = "<%=basePath%>base/ajaxpage.jsp?objectName=SMEFeeWaiveoff&objectEvent=CheckState&procInstId="+procInstId;
	$.get(url,function(isCancel) {
		isCancel = isCancel.replace(/\r\n/g, '');
		if (isCancel =='Y') {
			alert('该费用减免已审批或者拒绝，不能取消该申请！');
			return;
		} else {
			if(!confirm("确定取消该条减免申请?")){
		    	 return;
			 }
			 var params = '&caseId=<c:out value="${caseId}"/>&procInstId='+procInstId;
	     	parent.parent.showDialog(window,600,350,"取消费用减免申请","<%=basePath%>base/waiveOff/waiveOffCancel.jsp?objectName=SMEFeeWaiveoff&objectEvent=PreWaiveOffCancel"+params);
		}
	});
}

//查看取消申请信息
function viewCancel(waiveoffId){
 	var params = '&waiveoffId='+waiveoffId;
	parent.parent.showDialog(window,600,350,"取消减免申请 信息","<%=basePath%>base/waiveOff/viewCancel.jsp?objectName=SMEFeeWaiveoff&objectEvent=ViewCancel"+params);
}
String.prototype.getQuery = function(name)
{
	var reg = new RegExp("(^|&)"+ name +"=([^&]*)(&|$)");
	var r = this.substr(this.indexOf("\?")+1).match(reg);
	if (r!=null) return unescape(r[2]); return null;
}
function showWriteOff(obj){
	var url = window.location.search;
	var writeOffType = url.getQuery("writeOffType");
	if (writeOffType != null){
		url = url.replace("writeOffType="+writeOffType,
				"writeOffType=" + obj.value);
	}else{
		 url = url + "&writeOffType=Y";
	}
	window.location = window.location.pathname + url;
}
</script>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div id="head">
<div style="height: 20px;">
<label><input type="radio"  name="writeOffType" <c:if test="${writeOffFlag !='Y'}">checked="checked"</c:if> onclick = "showWriteOff(this)"  value="N">非核销类型合同减免</label>
<label><input type="radio" name="writeOffType" <c:if test="${writeOffFlag =='Y'}">checked="checked"</c:if> onclick = "showWriteOff(this)" value="Y">核销类型合同减免</label>
</div>
</div>
<div id="main">
<div style="float:left;" id="absNoice"></div>
<div style="float:right;" id="selectedFeeDec"></div>
</div>
<div class="page-content" style="padding:0px;width:100%;height:95%;line-height:100px;overflow:auto;overflow-x:hidden;">
	<c:if test="${isCaseView != 'Y'}">
		<c:if test="${writeOffFlag =='Y'}">
			<div class="portlet colors">
			<div class="portlet-title">
		        <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="writeOff" /><fmt:message key="WaiveOff" /></span></div>
		    </div>
		    <c:forEach items="${writeOffFee}" var="record" >
				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
						    <td align="center"><input type="checkbox" name="packagePrincipal" value='<c:out value="${record.value.PACKAGE_PRINCIPAL}" default="0"/>_<c:out value="${record.value.CONTRACT_ID }"/>' onclick="wOToWaiveChg(this,'4','<c:out value="${record.value.CONTRACT_ID}"/>',);"></td>
							<td><c:out value="${record.value.CONTRACTNO }"/></td>
							<td><fmt:message key="packagePrincipal" /></td>
							<td><c:out value="${record.value.PACKAGE_PRINCIPAL }"/></td>
							<%--<td><a href="javascript:afterWriteOff('<c:out value="${record.value.CONTRACT_ID}"/>','4','<c:out value="${record.value.PACKAGE_PRINCIPAL }"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
						</tr>
						<tr>
						    <td align="center"><input type="checkbox" name="packageInterest" value='<c:out value="${record.value.PACKAGE_INTEREST}" default="0"/>_<c:out value="${record.value.CONTRACT_ID }"/>' onclick="wOToWaiveChg(this,'5','<c:out value="${record.value.CONTRACT_ID}"/>',);"></td>
							<td><c:out value="${record.value.CONTRACTNO }"/></td>
							<td><fmt:message key="packageInterest" /></td>
							<td><c:out value="${record.value.PACKAGE_INTEREST }"/></td>
							<%--<td><a href="javascript:afterWriteOff('<c:out value="${record.value.CONTRACT_ID}"/>','5','<c:out value="${record.value.PACKAGE_INTEREST }"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
						</tr>
						<tr>
						    <td align="center"><input type="checkbox" name="packageCharge" value='<c:out value="${record.value.PACKAGE_CHARGE}" default="0"/>_<c:out value="${record.value.CONTRACT_ID }"/>' onclick="wOToWaiveChg(this,'6','<c:out value="${record.value.CONTRACT_ID}"/>',);"></td>
							<td><c:out value="${record.value.CONTRACTNO }"/></td>
							<td><fmt:message key="packageCharge" /></td>
							<td><c:out value="${record.value.PACKAGE_CHARGE }"></c:out></td>
							<%--<td><a href="javascript:afterWriteOff('<c:out value="${record.value.CONTRACT_ID}"/>','6','<c:out value="${record.value.PACKAGE_CHARGE }"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
						</tr>
						<tr>
						    <td align="center"><input type="checkbox" name="wcsInterest" value='<c:out value="${record.value.WCS_INTEREST}" default="0"/>_<c:out value="${record.value.CONTRACT_ID }"/>' onclick="wOToWaiveChg(this,'7','<c:out value="${record.value.CONTRACT_ID}"/>',);"></td>
							<td><c:out value="${record.value.CONTRACTNO }"/></td>
							<td><fmt:message key="wcsInterest" /></td>
							<td><c:out value="${record.value.WCS_INTEREST }"></c:out></td>
							<%--<td><a href="javascript:afterWriteOff('<c:out value="${record.value.CONTRACT_ID}"/>','7','<c:out value="${record.value.WCS_INTEREST }"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
						</tr>
						<tr>
						    <td align="center"><input type="checkbox" name="wcsCharge" value='<c:out value="${record.value.WCS_CHARGE}" default="0"/>_<c:out value="${record.value.CONTRACT_ID }"/>' onclick="wOToWaiveChg(this,'8','<c:out value="${record.value.CONTRACT_ID}"/>',);"></td>
							<td><c:out value="${record.value.CONTRACTNO }"/></td>
							<td><fmt:message key="wcsCharge" /></td>
							<td><c:out value="${record.value.WCS_CHARGE }"></c:out></td>
							<%--<td><a href="javascript:afterWriteOff('<c:out value="${record.value.CONTRACT_ID}"/>','8','<c:out value="${record.value.WCS_CHARGE }"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
						</tr>
					</tbody>
				</table>
			</c:forEach>
		</c:if>
	<c:if test="${writeOffFlag !='Y'}">
	<c:set var="meta" value="${feeResult}" />
	 <!-- BEGIN fee waive off.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="feeWaiveOff" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
			    <th style="text-align:center;"><input type='checkbox' name="allCharge" onclick="seleAll(this, 1)"></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="chargeTypeName" /></th>
				<th><fmt:message key="feeAmt" /></th>
				<th><fmt:message key="chargeSeq" /></th>
				<th><fmt:message key="waivedAmt" /></th>
				<th><fmt:message key="settleAmount" /></th>
				<th><fmt:message key="adjustedAmount" /></th>
				<%--<th><fmt:message key="Operation" /></th>--%>
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${meta.chargeReceivable}" var="record">
				<tr>
					<td align="center"><input type="checkbox" name="chargeToWaive" value='<c:out value="${record.CHARGE_AMT}"/>_<c:out value="${record.CHARGE_CDE}"/>_<c:out value="${record.CHARGE_SEQ}"/>_<c:out value="${record.CONTRACT_ID}"/>_<c:out value="${record.SETTLE_AMT}"/>_<c:out value="${record.WAIVEOFFED_AMT}"/>_<c:out value="${record.ADJUSTED_AMT}"/>'  onclick="chargeToWaiveChg(this,'<c:out value="${record.CHARGE_SEQ}"/>','<c:out value="${record.CONTRACT_ID}"/>');" ></td>
					<td align="center"><c:out value="${record.CONTRACT_NO}"/></td>
					<td align="center"><c:out value="${record.CHARGE_DSC}"/></td>
					<%-- <c:choose>
						<c:when test="${record.SETTLE_AMT > 0}">
						<td><c:out value="${record.SETTLE_AMT}"/></td>
					</c:when>
					<c:otherwise>
						<td><c:out value="${record.CHARGE_AMT}"/></td>
					</c:otherwise>
					</c:choose> --%>
					<td><c:out value="${record.CHARGE_AMT}"/></td>
					<td align="center"><c:out value="${record.CHARGE_SEQ}"/></td>
					<td align="center"><c:out value="${record.WAIVEOFFED_AMT}"/></td>
					<td align="center"><c:out value="${record.SETTLE_AMT}"/></td>
					<td align="center"><c:out value="${record.ADJUSTED_AMT}"/></td>
					<%--<td align="center"><a href="javascript:waiveOff('<c:out value="${record.CONTRACT_ID}"/>','<c:out value="${record.CHARGE_CDE}"/>','<c:out value="${record.CHARGE_SEQ}"/>','<c:out value="${record.SETTLE_AMT}"/>','<c:out value="${record.WAIVEOFFED_AMT}"/>','<c:out value="${record.ADJUSTED_AMT}"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
				</tr>
			</c:forEach>
	</tbody>
	</table>
	</div>
   </div>
   <!-- end fee waive off.-->
     <!-- BEGIN rental int waive off.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="rentalOverInst" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
                        
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
			    <th style="text-align:center;"><input type='checkbox' name="allOdInt" onclick="seleAll(this, 2)"></th>
			    <th align="center"><fmt:message key="contractNo" /></th>
				<th align="center"><fmt:message key="waiveRental" /></th>
				<th align="center"><fmt:message key="ODInterestAmt" /></th>
				<th align="center"><fmt:message key="StartDate" /></th>
				<th align="center"><fmt:message key="EndDate" /></th>
				<th align="center"><fmt:message key="waivedAmt" /></th>
				<%--<th align="center"><fmt:message key="Operation" /></th>--%>
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${meta.rentalOverdue}" var="record1">
				<tr>
				<td align="center"><input type="checkbox" name="odIntToWaive"  value='<c:out value="${record1.NET_OVERDUE_AMT}"/>_<c:out value="${record1.RENTAL_ID}"/>_<c:out value="${record1.RENTAL_OVERDUE_SEQ}"/>_<c:out value="${record1.FROM_OVERDUE_DTE}"/>_<c:out value="${record1.TO_OVERDUE_DTE}"/>_<c:out value="${record1.CONTRACT_ID}"/>'' onclick="odIntToWaiveChg(this,'<c:out value="${record1.RENTAL_ID}"/>','<c:out value="${record1.RENTAL_OVERDUE_SEQ}"/>','<c:out value="${record1.CONTRACT_ID}"/>');"></td>
				<td align="center"><c:out value="${record1.CONTRACT_NO}"/></td>
				<td align="center"><c:out value="${record1.RENTAL_ID}"/></td>
				<td align="center"><c:out value="${record1.NET_OVERDUE_AMT}"/></td>
				<td align="center"><fmt:formatDate value="${record1.FROM_OVERDUE_DTE}" type="date"/></td>
				<td align="center"><fmt:formatDate value="${record1.TO_OVERDUE_DTE}" type="date"/></td>
				<td align="center"><c:out value="${record1.WAIVEOFFED_AMT}"/></td>
				<%--<td align="center"><a href="javascript:rentalOverIns('<c:out value="${record1.CONTRACT_ID}"/>','<c:out value="${record1.RENTAL_ID}"/>','<c:out value="${record1.RENTAL_OVERDUE_SEQ}"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
				</tr>
			</c:forEach>
	</tbody>
	</table>
	</div>
   </div>
   <!-- end rental int waive off.-->
   
   
    <!-- BEGIN int waive off.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="rentalInst" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
                        
	<table class="dataTable table-striped table-hover table-border">
	<thead>
			<tr>
			    <th style="text-align:center;"><input type='checkbox' name="allMInt" onclick="seleAll(this, 3)"></th>
			    <th align="center"><fmt:message key="contractNo" /></th>
				<th align="right"><fmt:message key="waiveRental" /></th>
				<th align="center"><fmt:message key="InterestAmt" /></th>
				<%--<th align="center"><fmt:message key="Operation" /></th>--%>
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${meta.repaymentPlan}" var="record2">
				<tr>
				<td align="center"><input type="checkbox" name="mIntToWaive" value='<c:out value="${record2.INTEREST_AMT}"/>_<c:out value="${record2.RENTAL_ID}"/>_<c:out value="${record2.CONTRACT_ID}"/>'  onclick="mIntToWaiveChg(this,'<c:out value="${record2.RENTAL_ID}"/>','<c:out value="${record2.CONTRACT_ID}"/>');"></td>
				<td align="center"><c:out value="${record2.CONTRACT_NO}"/></td>
				<td align="center"><c:out value="${record2.RENTAL_ID}"/></td>
				<td align="center"><c:out value="${record2.INTEREST_AMT}"/></td>
				<%--<td align="center"><a href="javascript:rentalInst('<c:out value="${record2.CONTRACT_ID}"/>','<c:out value="${record2.RENTAL_ID}"/>','<c:out value="${record2.INTEREST_AMT}"/>')"><fmt:message key="WaiveOff" /></a></td>--%>
				</tr>
			</c:forEach>
	</tbody>
	</table>
	</div>
   </div>
   <!-- end int waive off.-->
	</c:if>
   </c:if>
  
  <!-- BEGIN int waive off list.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"> <fmt:message key="waiveOffList" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
    
    	<!-- 减免汇总信息 -->
	    <c:forEach items="${waiveOffMainList}" var="recordMain" varStatus="status">
			
	    	<table class="dataTable table-striped table-hover table-border">
	    		<thead>
	    			<tr>
		    			<th  width="15%">申请人</th>
		    			<th  width="15%">申请金额</th>
		    			<th  width="20%">已减免金额</th>
		    			<th  width="10%">申请时间</th>
		    			<th  width="20%">审批状态</th>
		    			<th  width="20%">操作</th>
	    			</tr>
	    		</thead>
	    		
	    		<tbody>
	    			<tr <c:if test="${waiveOffHisMainMap[recordMain.proc_inst_id]=='Y' }">style="background-color:red;"</c:if>>
	    				<td><c:out value="${recordMain.PROPOSER}"/></td>
	    				<td><c:out value="${recordMain.WAIVE_AMT}"/></td>
	    				<td>
	    					<c:if test="${recordMain.IS_APPROVE =='0'}"><c:out value="${recordMain.WAIVE_AMT}"/></c:if>
	    					<c:if test="${recordMain.IS_APPROVE !='0'}">0.0</c:if>
	    				</td>
	    				<td><c:out value="${recordMain.CREATE_DT}"/></td>
	    				<td>
	    					<c:if test="${recordMain.IS_APPROVE =='0'}"><fmt:message key="Approved" /></c:if>
							<c:if test="${recordMain.IS_APPROVE =='1'}"><fmt:message key="Reject" /></c:if>
							<c:if test="${recordMain.IS_APPROVE =='2'}"><fmt:message key="notApproved" /></c:if>
							<c:if test="${recordMain.IS_APPROVE =='3'}"><fmt:message key="waitApprove" /></c:if>
							
						</td>
						
	    				<td><a href="javascript:void(0);" onclick="showDetailTab('<c:out value="${status.index}"/>');">查看明细</a>
	    				<c:if test="${recordMain.IS_SYN !='Y'&&recordMain.cancel_status!='Y'&&recordMain.IS_APPROVE !='1'}">
	    				|<a href="javascript:void(0);" onclick="waiveOffCancel('<c:out value="${recordMain.proc_inst_id}"/>');">取消减免申请</a>
	    				</c:if>
	    				</td>
	    			</tr>
	    		</tbody>
	    	</table>
	    	<!-- 详细减免记录 -->
	    	<table style="display: none;" class="dataTable table-striped table-hover table-border" id="detailInfoTab<c:out value="${status.index}"/>">
				<thead>
					<tr>
						<th width="8%"><fmt:message key="contractNo" /></th>
						<th width="8%"><fmt:message key="waiveType" /></th>
						<th width="5%"><fmt:message key="waiveAmt" /></th>
						<th width="5%"><fmt:message key="waivePercent" /></th>
						<th width="5%"><fmt:message key="applyMan" /></th>
						<th width="8%">申请时间</th>
						<%--<th><fmt:message key="writeoffStatus" /></th>
						--%>
						<th width="4%"><fmt:message key="waiveRental" /></th>
						<th width="5%"><fmt:message key="chargeTypeName" /></th>
						<th width="5%"><fmt:message key="isApprove" /></th>
						<th width="5%"><fmt:message key="synStatus" /></th>
						<th width="25%">CMS反馈信息</th>
						<th width="15%"><fmt:message key="Operation" /></th>
						<th width="5%"><fmt:message key="gobackUser"/></th>
						<th width="5%"><fmt:message key="gobackTime"/></th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${waiveOffList}" var="record2">
						<c:if test="${record2[0].procInstId == recordMain.PROC_INST_ID}">
						<tr  <c:if test="${waiveOffHisMap[record2[0].id] !='N' }">style="background-color:red;"</c:if>>
							<td align="center"><c:out value="${record2[1]}"/></td>
							<td align="center">
								<c:if test="${record2[0].waiveType =='1'}"><fmt:message key="feeWaiveOff" /></c:if>
								<c:if test="${record2[0].waiveType =='2'}"><fmt:message key="rentalOverInst" /></c:if>
								<c:if test="${record2[0].waiveType =='3'}"><fmt:message key="rentalInst" /></c:if>
								<c:if test="${record2[0].waiveType =='4'}"><fmt:message key="packagePrincipal" /></c:if>
								<c:if test="${record2[0].waiveType =='5'}"><fmt:message key="packageInterest" /></c:if>
								<c:if test="${record2[0].waiveType =='6'}"><fmt:message key="packageCharge" /></c:if>
								<c:if test="${record2[0].waiveType =='7'}"><fmt:message key="wcsInterest" /></c:if>
								<c:if test="${record2[0].waiveType =='8'}"><fmt:message key="wcsCharge" /></c:if>
							</td>
							<td align="center"><c:out value="${record2[0].waiveAmt}"/></td>
							<td align="center"><c:out value="${record2[0].waivePercent}"/>%</td>
							<td align="center"><c:out value="${record2[0].proposer}"/></td>
							<td align="center"><fmt:formatDate value="${record2[0].createDt}" pattern="yyyy-MM-dd" /></td>
							<%--<td align="center"><c:out value="${record2.writeoffStatus}"/></td>
							--%>
							<td align="center"><c:out value="${record2[0].waiveRental}"/></td>
							<td align="center"><c:out value="${record2[0].chargeCode}"/></td>
							<td align="center">
								<c:if test="${record2[0].isApprove =='0'}"><fmt:message key="Approved" /></c:if>
								<c:if test="${record2[0].isApprove =='1'}"><fmt:message key="Reject" /></c:if>
								<c:if test="${record2[0].isApprove =='2'}"><fmt:message key="notApproved" /></c:if>
								<c:if test="${record2[0].isApprove =='3'}"><fmt:message key="waitApprove" /></c:if>
								<c:if test="${record2[0].cancelStatus =='Y'}">已取消减免申请</c:if>
							</td>
							<td align="center"><c:if test="${record2[0].isSyn =='Y'}"><fmt:message key="hasSyn" /></c:if><c:if test="${record2[0].isSyn =='N'}"><fmt:message key="noSyn" /></c:if></td>
							
							<td align="center"><c:out value="${record2[0].synMsg}"/></td>
							<td align="center">
								<c:if test="${(record2[0].isApprove =='0'||record2[0].isApprove =='2') && record2[0].isSyn =='N' && record2[0].cancelStatus !='Y'}"><!-- 审批完成且同步失败 -->
									<a href="javascript:singleSyn('<c:out value="${record2[0].id}"/>')"><fmt:message key="syn" /></a>
								</c:if>
								<c:if test="${record2[0].cancelStatus =='Y'}">
									<a href="javascript:viewCancel('<c:out value="${record2[0].id}"/>')">已取消减免申请</a><!-- 查看取消申请 信息-->
								</c:if>
								
							</td>
							<!-- 新增撤销信息 -->
							<c:if test="${waiveOffHisMap[record2[0].id] !='N' }">
								
								<td><c:out value="${waiveOffHisMap[record2[0].id].gobackUser}"/></td>
								<td><fmt:formatDate value="${waiveOffHisMap[record2[0].id].gobackTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
							</c:if>
							<c:if test="${waiveOffHisMap[record2[0].id]=='N' }">
								<td>&nbsp;</td>
								<td>&nbsp;</td>
							</c:if>
						</tr>
						</c:if>
					</c:forEach>
				</tbody>
			</table>
	    </c:forEach>
	</div>
   </div>
   <!-- end int waive off. list-->
   <!-- END PAGE -->

</div>
   <!-- END CONTAINER -->
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
<br/><br/>
</div>
</body>
<!-- END BODY -->
</html>