
function validInput_Num(obj){
	var reg = new RegExp("^[0-9]*$");
	if(!reg.test(obj.value)){
		alert("只能输入数字！");
		obj.focus();
	}
}
function validInput_CharAndNum(obj){
	var reg = new RegExp("^[a-zA-Z0-9]*$");
	if(!reg.test(obj.value)){
		alert("只能输入字母、数字！");
		obj.focus();
	}
}
function validInput_GbkAndChar(obj){
	var reg = new RegExp("^[a-zA-Z\u4e00-\u9fa5]*$");
	if(!reg.test(obj.value)){
		alert("只能输入字母、汉字！");
		obj.focus();
	}
}