function switchMenuStatus(){
	if($("#sidebar").hasClass("sidbarWidthL")){
		$("#sidebar").removeClass("sidbarWidthL");
		$("#pageContainer").removeClass("pageContainerWidthS");
		$("#sidebar").addClass("sidbarWidthS");
		$("#pageContainer").addClass("pageContainerWidthL");
	}else{
		$("#sidebar").removeClass("sidbarWidthS");
		$("#pageContainer").removeClass("pageContainerWidthL");
		$("#sidebar").addClass("sidbarWidthL");
		$("#pageContainer").addClass("pageContainerWidthS");
	}
	
}

function setTheme(color){
	var path = $('#style_color').attr("path");
	$('#style_color').attr("href", path+"ui/css/" + color + ".css");
	document.cookie = "style_color="+escape(color);
}
function init(){
	var color = getCookie("style_color");
	if(color == undefined)
		color = "gray";
	setTheme(color);
}
function getCookie(objName){
	var arrStr = document.cookie.split("; ");
	for(var i = 0;i < arrStr.length;i ++){
		var temp = arrStr[i].split("=");
		if(temp[0] == objName) return unescape(temp[1]);
	} 
}

function setFrameheight(){
	document.getElementById("framMain").height = 400;
}

function showWait(show)
{
		if(show)
		{
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}