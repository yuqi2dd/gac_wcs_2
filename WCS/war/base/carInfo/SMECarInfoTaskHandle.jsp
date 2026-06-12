<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
function del(){
	if (!confirm("Are you sure delete?")) {
		window.event.returnValue = false;
	}else{
		var delUrl = "<%=basePath%>base/carInfo/CarInfoTaskHandle.jsp?objectName=CarInfo&objectEvent=DelCarInfo";
		document.getElementById("form1").action = delUrl;
		document.getElementById("form1").submit();
	}
}

var rules = {
	formName:'form1',
	vehicleNo:{minLength: 0,maxLength:12,type:"string"},
	carColor:{minLength:0,maxLength: 12,type:"string"},
	isStrawbuyer:{minLength:0,maxLength: 1,type:"string"},
	isGps:{minLength:0,maxLength: 1,type:"string"},
	vinNbr:{minLength:0,maxLength: 20,type:"string"},
	engineNo:{minLength:0,maxLength: 60,type:"string"},
	assetModelDsc:{minLength:0,maxLength: 100,type:"string"},
	carYear:{minLength:0,maxLength: 8,type:"Number"},
	isReposs:{minLength:0,maxLength: 1,type:"string"},
	repossPerson:{minLength:0,maxLength: 60,type:"string"},
	isSell:{minLength:0,maxLength: 1,type:"string"},
	beforeRepossStatus:{minLength:0,maxLength: 1,type:"string"},
	carLocation:{minLength:0,maxLength: 60,type:"string"},
	carAppearance:{minLength:0,maxLength: 1,type:"string"},
	carStatus:{minLength:0,maxLength: 1,type:"string"},
	carStatusInfo:{minLength:0,maxLength: 100,type:"string"},
	carControlman:{minLength:0,maxLength: 1,type:"string"},
	carControlmanRel:{minLength:0,maxLength: 1,type:"string"},
	carControlmanPhone:{minLength:0,maxLength: 20,type:"string"},
	carControlmanName:{minLength:0,maxLength: 30,type:"string"},
	carControlmanAddr:{minLength:0,maxLength: 60,type:"string"},
	drivingDistance:{minLength:0,maxLength: 10,type:"string"},
};

//提交表单
function submitForm(){
	if(document.getElementById("drivingDistance").value!='' && !isFloat(document.getElementById("drivingDistance").value)){
		alert('<fmt:message key="carInfo.drivingDistance"/>'+"只能输入整数或浮点数");
		document.getElementById("drivingDistance").focus();
		return;
	}
	var vehicleNo = document.getElementById("vehicleNo").value;
	if (strlen(vehicleNo) > 12) {
		alert("车牌号码长度超过了12");
		return;
	} else {
		validateForm(rules);
	}
}

function strlen(str){  
    var len = 0;  
    for (var i=0; i<str.length; i++) {   
     var c = str.charCodeAt(i);   
    //单字节加1   
     if ((c >= 0x0001 && c <= 0x007e) || (0xff60<=c && c<=0xff9f)) {   
       len++;   
     }   
     else {   
      len+=2;   
     }   
    }   
    return len;  
}

//验证数字(整数、浮点数都可以通过)
function isFloat(oNum){
	if(!oNum) return false;
 		var strP=/^\d+(\.\d+)?$/;
 	if(!strP.test(oNum)) return false;
 	try{
  		if(parseFloat(oNum)!=oNum) return false;
 	}catch(ex){
   		return false;
 	}
 	return true;
}

//验证正整数
function isNumber(oNum){
  	if(!oNum) return false;
  	var strP=/^\d+$/; //正整数
  	if(!strP.test(oNum)) return false;
  	return true;
}

//显示详细信息
function showDetail(val0,val1,val2,val3,val4,val5,val6,val7,val8,val9,val10,val11,val12,val13,val14,val15,val16,val17,val18,val19,val20,val21,val22,val23,val24){
	
	document.getElementById("carInfoId").value=val0;
	//document.getElementById("caseId").value=val1;
	//document.getElementById("contractId").value=val1;
	//document.getElementById("contractNo").value=val2;
	document.getElementById("vehicleNo").value=val3;
	document.getElementById("carColor").value=val4;
	document.getElementById("isStrawbuyer").value=val5;
	document.getElementById("isGps").value=val6;
	document.getElementById("vinNbr").value=val7;
	document.getElementById("engineNo").value=val8;
	document.getElementById("assetModelDsc").value=val9;
	document.getElementById("carYear").value=val10;
	document.getElementById("isReposs").value=val11;
	document.getElementById("repossPerson").value=val12;
	document.getElementById("isSell").value=val13;
	document.getElementById("beforeRepossStatus").value=val14;
	document.getElementById("carLocation").value=val15;
	document.getElementById("carAppearance").value=val16;
	document.getElementById("carStatus").value=val17;
	document.getElementById("carStatusInfo").value=val18;
	document.getElementById("carControlman").value=val19;
	document.getElementById("carControlmanRel").value=val20;
	document.getElementById("carControlmanPhone").value=val21;
	document.getElementById("carControlmanName").value=val22;
	document.getElementById("carControlmanAddr").value=val23;
	document.getElementById("drivingDistance").value=val24;
}

//重置表单
function resetForm(){
	document.getElementById("form1").reset();
}

function bdOnload(carInfoList,repossStatus){
 		//alert('存在车辆信息记录-获取最新车辆信息记录');
	showDetail('<c:out value='${carInfoList[0].id}'/>','<c:out value='${carInfoList[0].caseId}'/>','<c:out value='${carInfoList[0].contractNo}'/>',
	'<c:out value='${caseSum.vehicleRegNbr}'/>','<c:out value='${carInfoMain.carColor}'/>','<c:out value='${carInfoList[0].isStrawbuyer}'/>',
	'<c:out value='${carInfoList[0].isGps}'/>','<c:out value='${caseSum.vinNbr}'/>','<c:out value='${caseSum.engineNo}'/>',
	'<c:out value='${caseSum.assetModelDsc}'/>','<c:out value='${carInfoList[0].carYear}'/>','<c:out value='${carInfoList[0].isReposs}'/>',
	'<c:out value='${carInfoList[0].repossPerson}'/>','<c:out value='${carInfoList[0].isSell}'/>',
	'<c:out value='${carInfoList[0].beforeRepossStatus}'/>','<c:out value='${carInfoList[0].carLocation}'/>',
	'<c:out value='${carInfoList[0].carAppearance}'/>','<c:out value='${carInfoList[0].carStatus}'/>',
	'<c:out value='${carInfoList[0].carStatusInfo}'/>','<c:out value='${carInfoList[0].carControlman}'/>',
	'<c:out value='${carInfoList[0].carControlmanRel}'/>','<c:out value='${carInfoList[0].carControlmanPhone}'/>',
	'<c:out value='${carInfoList[0].carControlmanName}'/>','<c:out value='${carInfoList[0].carControlmanAddr}'/>',
	'<c:out value='${carInfoList[0].drivingDistance}'/>');
	document.getElementById("isReposs").value = repossStatus;
}

</script>

<style type="text/css">
	.AutoNewline {
	  Word-break: break-all;/*必须*/
	  width :950px;/*这里是设置多宽就进行换行 */
	}
</style>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body onload="bdOnload('<c:out value="${carInfoList}"/>','<c:out value="${caseSum.repossStatus}"/>');">
	<!-- Car list info -->
	<div class="portlet colors">
		<div class="portlet-title">
	         <div class="caption"><span><fmt:message key="taskTabName.carInfo"/></span></div>
	    </div>
	</div>
	<table class="dataTable table-striped table-hover table-border">
		<tr>
			<td align="center"><div><fmt:message key="carInfo.vehicleNo"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.carColor"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.isStrawbuyer"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.isGps"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.vinNbr"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.engineNo"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.assetModelDsc"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.carYear"/></div></td>
			<td align="center"><div><fmt:message key="carInfo.isReposs"/></div></td>
			
			<td align="center"><div><fmt:message key="Operation"/></div></td>
		</tr>
		
		<c:forEach var="carInfo" items="${carInfoList}">
			<tr>
				<td align="center"><div><c:out value="${carInfo.vehicleNo}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.carColor}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.isStrawbuyer}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.isGps}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.vinNbr}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.engineNo}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.assetModelDsc}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.carYear}"/></div></td>
				<td align="center"><div><c:out value="${carInfo.isReposs}"/></div></td>
				
				<td  align="center">
					<span><a href="javascript:void(0);" onclick="showDetail('<c:out value='${carInfo.id}'/>','<c:out value='${carInfo.caseId}'/>',
					'<c:out value='${carInfo.contractNo}'/>','<c:out value='${carInfo.vehicleNo}'/>',
					'<c:out value='${carInfo.carColor}'/>','<c:out value='${carInfo.isStrawbuyer}'/>',
					'<c:out value='${carInfo.isGps}'/>','<c:out value='${carInfo.vinNbr}'/>',
					'<c:out value='${carInfo.engineNo}'/>','<c:out value='${carInfo.assetModelDsc}'/>',
					'<c:out value='${carInfo.carYear}'/>','<c:out value='${carInfo.isReposs}'/>',
					'<c:out value='${carInfo.repossPerson}'/>','<c:out value='${carInfo.isSell}'/>',
					'<c:out value='${carInfo.beforeRepossStatus}'/>','<c:out value='${carInfo.carLocation}'/>',
					'<c:out value='${carInfo.carAppearance}'/>','<c:out value='${carInfo.carStatus}'/>',
					'<c:out value='${carInfo.carStatusInfo}'/>','<c:out value='${carInfo.carControlman}'/>',
					'<c:out value='${carInfo.carControlmanRel}'/>','<c:out value='${carInfo.carControlmanPhone}'/>',
					'<c:out value='${carInfo.carControlmanName}'/>','<c:out value='${carInfo.carControlmanAddr}'/>',
					'<c:out value='${carInfo.drivingDistance}'/>');"><fmt:message key="view"/></a></span>
					<span style="display: none;"><a href="javascript:void(0);" onclick="del();"><fmt:message key="delete"/></a></span>
				</td>
			</tr>
		</c:forEach>
	</table>
	
	<!-- car info -->
	<form id="form1" name="form1" action="<%=basePath%>base/carInfo/SMECarInfoTaskHandle.jsp?objectName=SMECarInfo&objectEvent=AddCarInfo" method="post">	
		<input type="hidden" id="carInfoId" name="carInfoId" value="<c:out value="${carInfoId}"/>"/>
		<input type="hidden" id="caseId" name="caseId" value="<c:out value="${caseId}"/>"/>
		<input type="hidden" id="contractId" name="contractId" value="<c:out value="${contractId}"/>"/>
		<input type="hidden" id="contractNo" name="contractNo" value="<c:out value="${contractNo}"/>"/>
	
		<div class="portlet colors">
			<div class="portlet-title">
		         <div class="caption">
		         	
		         		<input type="button" value="新增" 
		         		onclick="showDetail('<c:out value='${carInfoList[0].id}'/>','<c:out value='${carInfoList[0].caseId}'/>','<c:out value='${carInfoList[0].contractNo}'/>',
							'<c:out value='${caseSum.vehicleRegNbr}'/>','<c:out value='${carInfoMain.carColor}'/>','<c:out value='${carInfoList[0].isStrawbuyer}'/>',
							'<c:out value='${carInfoList[0].isGps}'/>','<c:out value='${caseSum.vinNbr}'/>','<c:out value='${caseSum.engineNo}'/>',
							'<c:out value='${caseSum.assetModelDsc}'/>','<c:out value='${carInfoList[0].carYear}'/>','<c:out value='${caseSum.repossStatus}'/>',
							'<c:out value='${carInfoList[0].repossPerson}'/>','<c:out value='${carInfoList[0].isSell}'/>',
							'<c:out value='${carInfoList[0].beforeRepossStatus}'/>','<c:out value='${carInfoList[0].carLocation}'/>',
							'<c:out value='${carInfoList[0].carAppearance}'/>','<c:out value='${carInfoList[0].carStatus}'/>',
							'<c:out value='${carInfoList[0].carStatusInfo}'/>','<c:out value='${carInfoList[0].carControlman}'/>',
							'<c:out value='${carInfoList[0].carControlmanRel}'/>','<c:out value='${carInfoList[0].carControlmanPhone}'/>',
							'<c:out value='${carInfoList[0].carControlmanName}'/>','<c:out value='${carInfoList[0].carControlmanAddr}'/>',
							'<c:out value='${carInfoList[0].drivingDistance}'/>');"/>
		         </div>
		    </div>
		</div>
		<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td><div><fmt:message key="carInfo.vehicleNo"/></div></td>
				<td><div><input type="text" id="vehicleNo" name="vehicleNo" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.carColor"/></div></td>
				<td><div><input type="text" id="carColor" name="carColor" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.isStrawbuyer"/></div></td>
				<td>
					<div>
						<select name="isStrawbuyer" id="isStrawbuyer">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="Y">Y</option>
						    <option value="N">N</option>
						</select>
					</div>
				</td>
				
				<td><div><fmt:message key="carInfo.isGps"/></div></td>
				<td>
					<div>
						<select name="isGps" id="isGps">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="Y">Y</option>
						    <option value="N">N</option>
						</select>
					</div>
				</td>
			</tr>
			
			<tr>
				<td><div><fmt:message key="carInfo.vinNbr"/></div></td>
				<td><div><input type="text" id="vinNbr" name="vinNbr" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.engineNo"/></div></td>
				<td><div><input type="text" id="engineNo" name="engineNo" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.assetModelDsc"/></div></td>
				<td><div><input type="text" id="assetModelDsc" name="assetModelDsc" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.carYear"/></div></td>
				<td><div><input type="text" id="carYear" name="carYear" value=""/></div></td>
			</tr>
			
			<tr>
				<td><div><fmt:message key="carInfo.isReposs"/></div></td>
				<td>
					<div>
						<select name="isReposs" id="isReposs">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="Y">Y</option>
						    <option value="N">N</option>
						</select>
					</div>
				</td>
				
				<td><div><fmt:message key="carInfo.repossPerson"/></div></td>
				<td><div><input type="text" id="repossPerson" name="repossPerson" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.isSell"/></div></td>
				<td>
					<div>
						<select name="isSell" id="isSell">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="Y">Y</option>
						    <option value="N">N</option>
						</select>
					</div>
				</td>
				
				<td><div><fmt:message key="carInfo.beforeRepossStatus"/></div></td>
				<td>
					<div>
						<select name="beforeRepossStatus" id="beforeRepossStatus">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="1">电催</option>
						    <option value="2">诉讼</option>
						    <option value="3">外包</option>
						</select>
					</div>
				</td>
			</tr>
			
			<tr>
				<td><div><fmt:message key="carInfo.carLocation"/></div></td>
				<td><div><input type="text" id="carLocation" name="carLocation" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.carAppearance"/></div></td>
				<td>
					<div>
						<select name="carAppearance" id="carAppearance">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="1">好</option>
						    <option value="2">中</option>
						    <option value="3">差</option>
						</select>
					</div>
				</td>
				
				<td><div><fmt:message key="carInfo.carStatus"/></div></td>
				<td>
					<div>
						<select name="carStatus" id="carStatus">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="1">查封</option>
						    <option value="2">盗抢</option>
						    <option value="3">正常</option>
						    <option value="4">事故</option>
						</select>
					</div>
				</td>
				
				<td><div><fmt:message key="carInfo.carControlman"/></div></td>
				<td>
					<div>
						<select name="carControlman" id="carControlman">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="1">客人</option>
						    <option value="2">第三方</option>
						    <option value="3">其他</option>
						</select>
					</div>
				</td>
			</tr>
			
			<tr>
				<td><div><fmt:message key="carInfo.carControlmanRel"/></div></td>
				<td>
					<div>
						<select name="carControlmanRel" id="carControlmanRel">
							<option value=""><fmt:message key='cfv_select_def_txt'/></option>
						    <option value="1">亲戚</option>
						    <option value="2">配偶</option>
						    <option value="3">债主</option>
						    <option value="4">朋友</option>
						</select>
					</div>
				</td>
				
				<td><div><fmt:message key="carInfo.carControlmanPhone"/></div></td>
				<td><div><input type="text" id="carControlmanPhone" name="carControlmanPhone" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.carControlmanName"/></div></td>
				<td><div><input type="text" id="carControlmanName" name="carControlmanName" value=""/></div></td>
				
				<td><div><fmt:message key="carInfo.drivingDistance"/></div></td>
				<td><div><input type="text" id="drivingDistance" name="drivingDistance" value=""/></div></td>
			</tr>
			
			<tr>
				<td><div><fmt:message key="carInfo.carStatusInfo"/></div></td>
				<td colspan="3">
					<div>
<!-- 						<input type="text" id="carStatusInfo" name="carStatusInfo" value="<c:out value='${repossinfo.color}'/>"/> -->
						<textarea rows="4" cols="36" id="carStatusInfo" name="carStatusInfo" value=""></textarea>
					</div>
				</td>
				
				<td><div><fmt:message key="carInfo.carControlmanAddr"/></div></td>
				<td colspan="3">
					<div>
<!-- 						<input type="text" id="carControlmanAddr" name="carControlmanAddr" value="<c:out value='${repossinfo.carEngineNbr}'/>"/> -->
						<textarea rows="4" cols="36" id="carControlmanAddr" name="carControlmanAddr" value=""></textarea>
					</div>
				</td>
			</tr>

			<tr>
				<td colspan="8"><div align="right"><input type="button" onclick="submitForm()"    value="<fmt:message key="OK"/>"/></div></td>
			</tr>
			<tr>
				<td colspan="8">&nbsp;&nbsp;</td>
			</tr>
			<tr>
				<td colspan="8">&nbsp;&nbsp;</td>
			</tr>	
			<tr>
				<td colspan="8">&nbsp;&nbsp;</td>
			</tr>
			<tr>
				<td colspan="8">&nbsp;&nbsp;</td>
			</tr>
			<tr>
				<td colspan="8">&nbsp;&nbsp;</td>
			</tr>	
			<tr>
				<td colspan="8">&nbsp;&nbsp;</td>
			</tr>	
		</table>
	</form>
</body>

</html>