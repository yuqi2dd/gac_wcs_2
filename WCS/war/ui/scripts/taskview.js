function onCollectionSelect(record){
    var value = record.value;	//$('#ac').combobox('getValue');
    var v = value.split(";");

    setAmountDisable(v[1]);
    try{
	    var dateNow = getDate(v[3]);
	    var a = dateNow.valueOf();
	    a = a + parseInt(v[2])*24*60*60*1000;
	    var date = new Date(a);
	    var mon = date.getMonth()+1;
	    if(mon<10)
	    	mon = "0" + mon;
	    var day = date.getDate();
	    if(day<10)
	    	day = "0" + day;
	    var hour = date.getHours();
	    if(hour<10)
	    	hour = "0" + hour;
	    var min = date.getMinutes();
	    if(min<10)
	    	min = "0" + min;
	    var sec = date.getSeconds();
	    if(sec<10)
	    	sec = "0" + sec;
	    var newDate = date.getFullYear()+"-"+mon + "-" + day
	    	+ " " + hour + ":" + min + ":" + sec;
	    $("#notifyDate").val(newDate);
    }catch(err){
    	alert(err);
    }
}

function getDate(strDate) {
    var st = strDate;
    var a = st.split(" ");
    var b = a[0].split("-");
    var c = a[1].split(":");
    var date = new Date(b[0], b[1]-1, b[2], c[0], c[1], c[2]);
    return date;
}


function setAmountDisable(type){
	if(type == "Y"){
    	$("#ptpAmount").attr("disabled",false);
    	$("#ptpDate").attr("disabled",false);
    }else{
    	$("#ptpAmount").attr("disabled",true);
    	$("#ptpDate").attr("disabled",true);
    }
}
function selectCombo(){
	var o = document.getElementById("ac");
	var inputVal = $('#ac').combobox('getValue');
	if(inputVal == "")
		return;
	inputVal = inputVal.toUpperCase();
	for(var i=0;i<o.length;i++){
		var v = o[i].text.toUpperCase();
		if(v.indexOf(inputVal)>-1){
			$('#ac').combobox('setValue', o[i].value);
			var v = o[i].value.split(";");
			setAmountDisable(v[1]);
			return;
		}
	}
	$('#ac').combobox('setValue', '');
}
function openWin(id,name,params){
	if(id== "TRANS"){	// transfer
		var taskCategoryId = $("#taskCategoryId").val();
		showDialog(window,600,300,name,"base/task/casetransfer.jsp?objectName=TaskManager&objectEvent=PreTransfer"+params+"&taskCategoryId="+taskCategoryId);
	}else if(id== "REPOSS")	
		showDialog(window,700,350,name,"base/repossession/repossEntry.jsp?objectName=Reposs&objectEvent=PreAdd"+params);
	//add collection record
	else if(id== "MEMO")	// collection record
		showDialog(window,600,300,name,"base/caseinfo/casememo.jsp?objectName=CaseMemo&objectEvent=PreAdd"+params);
	//stag transmit
	else if(id== "LETTER")	// collection record
		showDialog(window,600,300,name,"collection/cases/actions/Letter.jsp?objectName=CCLetter&objectEvent=PreSendLetter"+params);
	else if(id== "SMS")	// collection record
		showDialog(window,600,300,name,"collection/cases/actions/SMS.jsp?objectName=CCSMS&objectEvent=PreSendSMS"+params);
	else if(id== "STAG_TRANS")
		showDialog(window,480,280,name,"base/task/stagetransfer.jsp?objectName=StageTransfer&objectEvent=PreStageTransfer"+params);
	else if(id== "CUST_INFO")
		showDialog(window,800,450,name,"base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoView"+params);
	else if(id== "STRAW")
		showDialog(window,700,350,name,"collection/cases/actions/StrawBuyerInfoMaintain.jsp?objectName=StrawBuyerInfo&objectEvent=PreUpdate"+params);
	else if(id== "FLAG")
		showDialog(window,800,480,name,"base/task/flagmaintain.jsp?objectName=FlagMaintain&objectEvent=PreSetFlag"+params);
	else if(id== "ATTACH")
		showDialog(window,800,500,name,"collection/cases/actions/AttachmentInfo.jsp?objectName=Attachment&objectEvent=PreUpload"+params);
	else if(id== "EXPORT")
		showDialog(window,480,280,name,"collection/field/FieldDocList.jsp?objectName=FieldExport&objectEvent=DocList"+params);
	else if(id=="SKIP"){
		if(window.confirm(name)){
			form1.action = form1.action + "?objectName=TaskManager&objectEvent=TransferToSkip";
			form1.submit();
		}
	}
	else if(id=="OUTREPAIR"){
		if(window.confirm(name)){
			form1.action = form1.action + "?objectName=TaskManager&objectEvent=TransOutsocInfo"+params;
			form1.submit();
		}
	}
	else if(id=="ASSIST"){
		showDialog(window,480,280,name,"base/task/newparallel.jsp?objectName=TaskManager&objectEvent=PreParallel"+params);
	}
	else if(id=="CLSLITIGA"){
		showDialog(window,480,280,name,"collection/litiga/litiCloseApply.jsp?objectName=LitigaCaseQuit&objectEvent=PreApplyCloseLiti"+params);
	}else if(id=="EXPLITIGA"){
		var url="base/lawsuitDocList.jsp?objectName=LawsuitExport&objectEvent=DocList" +params;
		showDialog(window,600,400,name,url);
	}else if(id=="ATTACHVIEW"){
		showDialog(window,800,500,name,"collection/cases/actions/AttachmentView.jsp?objectName=Attachment&objectEvent=Attachment"+params);
	}else if(id== "SMECSTINFO"){
		showDialog(window,800,450,name,"base/customerInfo/SMEcustomerInfoAlter.jsp?objectName=SMECustomerInfo&objectEvent=CustomerInfoView"+params);
	}else if(id=="SMEASSIST"){
		showDialog(window,480,280,name,"base/task/SMEnewparallel.jsp?objectName=TaskManager&objectEvent=PreParallel"+params);
	}else if(id== "SMEREPOSS")	{
		showDialog(window,700,350,name,"base/repossession/SMErepossEntry.jsp?objectName=SMEReposs&objectEvent=PreAdd"+params);
	}
	
}
function handleReturnData(rtv){
	if(rtv == "getNextTask"){
		var taskCategoryId = $("#taskCategoryId").val();
		var url = path+"base/ajaxpage.jsp?objectName=TaskManager&objectEvent=GetNextTask&taskCategoryId=" + taskCategoryId
			+ "&r="+Math.random();
		
		$.get(url, function(result){
			result = result.replace(/\r\n/g,'');
			if(result == "NONE"){
				window.location.href = "tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList";
			}else{
				var p = result.split(",");
				window.location.href = "taskview.jsp?objectName=TaskManager&objectEvent=QueryTask&taskId="
					+ p[0] + "&caseId="+p[1] + "&categoryId="+p[4]
					+ "&contractNo="+p[2] +"&contractId="+p[3];
			}
		 });
	}
	if(rtv=="Refresh"){
		window.location.href = window.location.href;
	}
}
function saveCollection(){
	if(!checkCollectionCode())
		return;
	
	showWait(true);
	form1.action = form1.action + "?objectName=CustCollection&objectEvent=Save";
	form1.submit();
}
function saveCloseCollection(){
	if(!checkCollectionCode())
		return;
	showWait(true);
	form1.action = form1.action + "?objectName=CustCollection&objectEvent=Save&type=getNextTask";
	form1.submit();
}
function skipCollection(){
	showWait(true);
	form1.action = form1.action + "?objectName=CustCollection&objectEvent=Skip&type=getNextTask";
	form1.submit();
}
function checkCollectionCode(){
	var ac = $('#ac').combobox('getValue');
	if(ac=="")
		return false;
	var acArr = ac.split(";");
	if(acArr[1] == "Y"){
		var ptpAmount = $("#ptpAmount").val();
		var ptpDate = $("#ptpDate").val();
		ptpAmount = ptpAmount.replace(/(^\s*)|(\s*$)/g,'');
		ptpDate = ptpDate.replace(/(^\s*)|(\s*$)/g,'');
		if(ptpAmount == ""){
			alert(Tips.ptpAmount);
			return false;
		}else{
			var mo = /^\d+(\.\d{1,2})?$/;
	 		if(!mo.test(ptpAmount)){
	 			alert(Tips.ptpAmount);
				return false;
	 		}
		}
		if(ptpDate == ""){
			alert(Tips.ptpDate);
			return false;
		}
	}
	return true;
}
function closeManualTask(){
	if(window.confirm("OK?")){
		form1.action = form1.action + "?objectName=TaskManager&objectEvent=CloseManualTask";
		form1.submit();
	}
	
}

function aveLawCase(){
	var caseId = $("#caseId").val();
	document.getElementById("frmlitigaInfo").contentWindow.saveLawCase(caseId);
}