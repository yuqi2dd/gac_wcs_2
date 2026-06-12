var calldata = "ivr_id=2|custcode=cu001234|custlevel=vip3";
var softphone;
function login() {
	var ret;
	try {
		softphone.AgentID = document.getElementById("agentid").value;
		softphone.Extension = document.getElementById("extension").value;
		
		ret = softphone.Login();
			//alert(ret);
	}
	catch (err) {
		alert(err);
	}
}
function logout() {
	try {
		softphone.Logout();
	}
	catch (err) {
		//alert(err);
	}
}
function agentready() {
	softphone.agentready(2);
}
function agentnotready() {
	softphone.agentnotready(3);
}
function setaps() {
	softphone.CommonCall("setaps", document.getElementById("apsconfig").value);
}
function setlogininfo() {
	softphone.CommonCall("SetLoginInfo", document.getElementById("logininfo").value);
}
function onagentstatechange() {
	switch (softphone.AgentState) {
	  case 2:
		document.getElementById("agentstate").value = "\u793a\u95f2";
		break;
	  case 3:
		if (softphone.AgentMode == 4) {
			document.getElementById("agentstate").value = "\u8bdd\u540e\u5904\u7406";
		} else {
			document.getElementById("agentstate").value = "\u793a\u5fd9";
		}
		break;
	  default:
		document.getElementById("agentstate").value = "";
	}
}
function oncallstatechange() {
	switch (softphone.CallInfo.CallState2) {
	  case 1:
		document.getElementById("callstate").value = "\u632f\u94c3";
		break;
	  case 2:
		document.getElementById("callstate").value = "\u63a5\u901a";
		break;
	  case 3:
		document.getElementById("callstate").value = "\u4fdd\u6301";
		break;
	  case 4:
		document.getElementById("callstate").value = "\u62e8\u53f7";
		break;
	  case 32:
		document.getElementById("callstate").value = "\u8f6c\u63a5\u901a\u8bdd";
		break;
	  case 34:
		document.getElementById("callstate").value = "\u53d1\u8d77\u8f6c\u63a5";
		break;
	  default:
		document.getElementById("callstate").value = "";
		break;
	}
}
function hold() {
	softphone.HoldCall();
}
function retrieve() {
	softphone.RetrieveCall();
}
function answercall() {
	softphone.AnswerCall(false);
}
function makecall() {
	softphone.MakeCall(document.getElementById("phoneno").value, calldata, true);
}

function callPhone(phoneNum,taskcategoryId) {
	var url = getContextPath() + "/base/ajaxpage.jsp?objectName=AgentPhone&objectEvent=GetRandomExtension&taskCate="+taskcategoryId;
    url = url +"&C="+Math.random();
    $.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var calldatanew = calldata + '|UU_DATA='+result;
//		alert(calldatanew);
		softphone.MakeCall(phoneNum, calldatanew, true);
	 });
	
}

function transfer() {
	softphone.InitTransfer(document.getElementById("transferphone").value, calldata, true);
}
function completeTransfer() {
	softphone.CompleteTransfer();
}
function reconnect() {
	softphone.Reconnect();
}
function getattachdata() {
		//document.getElementById("dataval").value=softphone.CallInfo.AttachData(document.getElementById("datakey").value);
	document.getElementById("dataval").value = softphone.CommonCall("AttachData", document.getElementById("datakey").value);
}
function ibsearsh(PhoneNumber) {
	document.getElementById("ani").value = softphone.CallInfo.ANI;
	document.getElementById("dnis").value = softphone.CallInfo.DNIS;
	
		//document.getElementById("IBResult").innerHTML="Pls wait";
		//_onjsload=function(obj){};
		//var URL="http://127.0.0.1:8080/WebPhoneIB/IBSearch.do?"+"phone="+PhoneNumber+"&datetime=" + new Date().toString();
		//queryscript.src=URL;
}
void function userverify() {
	softphone.WaitUserChoice();
	alert("\u9a8c\u8bc1\u7ed3\u675f");
	alert("UserChoice=");
	alert(softphone.CallInfo.AttachData("UserChoice"));
	alert(softphone.CallInfo.AttachData("NotifyByIVR"));
	if (softphone.CallInfo.AttachData("UserChoice") == "1") {
		alert("\u5bc6\u7801\u9a8c\u8bc1\u901a\u8fc7");
	} else {
		alert("\u5bc6\u7801\u9a8c\u8bc1\u5931\u8d25");
	}
};
function jsLoadReady() {
	if (_onjsload !== null) {
		_onjsload(document.getElementById("IBResult"));
		_onjsload = null;
	}
}
function onloadsoftphone() {
	softphone = document.getElementById("Phone");
}
function unloadphone() {
	softphone.QuitSoftphone();
}
function addhtmllog(slog) {
	document.getElementById("left").innerHTML += slog;
}
function clearlog() {
	document.getElementById("left").innerHTML = "\u4e8b\u4ef6\u65e5\u5fd7<BR>";
}
function showProc() {
	callcenter.style.visibility = "visible";
}
 //�϶�
function drag(obj) {
	var s = obj.style;
	var b = document.body;
	var x = event.clientX + b.scrollLeft - s.pixelLeft;
	var y = event.clientY + b.scrollTop - s.pixelTop;
	var m = function () {
		if (event.button == 1) {
			s.pixelLeft = event.clientX + b.scrollLeft - x;
			s.pixelTop = event.clientY + b.scrollTop - y;
		} else {
			document.detachEvent("onmousemove", m);
		}
	};
	document.attachEvent("onmousemove", m);
	if (!this.z) {
		this.z = 999;
	}
	s.zIndex = ++this.z;
	event.cancelBubble = true;
}
function closeProc() {
	callcenter.style.visibility = "hidden";
	procbg.style.visibility = "hidden";
}


