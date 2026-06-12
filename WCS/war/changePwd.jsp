<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
	<head>
		<title>Workbench Collection System Home</title>
		<%@ include file="/basepage/header.jsp"%>
		<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
		<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
		<link href="<%=basePath%>ui/css/nav.css" rel="stylesheet" type="text/css" />
		<script type="text/javascript" src="<%=basePath%>base/js/callcenter.js"></script>
		<script id="clobscript" type="text/javascript" src="<%=basePath%>base/js/clobs/clobs.js?id=gacsofinco&i=9&v=1&20140326"></script> 
		<script language="javascript">
		$(document).ready(function() {
            $("#lg").click(function() {
            	var rm = Math.random();
        		var url="<%=basePath%>base/ajaxpage.jsp?objectName=Logout&objectEvent=LogOut&lockuser=<c:out value="${sessionScope.username}"/>&rm="+rm;
        		$.get(url, function(data){
        			logout();
        			window.location.href="index.jsp";
        		});
            });

            $("#sidebar").hide();
        })
var frameHtml = "<div id='dialog_frame'><iframe style='border:0px;width:100%;height:98%;' frameBorder='0' scrolling='auto' hideFocus='' name='framDialog' id='framDialog' src=''></iframe>"
	+"</div><div class='dialog_bar'>"
	+"<input type='button' class='btn btnSmall colors' onclick='ok(this);' value='<fmt:message key="OK" />'/>"
	+"<input type='button' class='btn btnSmall colors' onclick='closeDialog();' value='<fmt:message key="Cancel" />'/>"
	+"</div>";
var dialogOpener;
var dialogParentOpener;
function showDialog(opener,width,height,title,url){
	dialogOpener = opener;
	document.getElementById("win_dialog").style.display = "";
	
	var top=(screen.height-height)/2-50;  
	var left=(screen.width-width)/2;
	$('#win_dialog').window({  
	    width:width,  
	    height:height,  
	    modal:true,
	    minimizable:false,
	    title:title,
	    resizable:false,
	    top:top,
	    left:left
	});
	
	$('#win_dialog').html(frameHtml);
	$('#dialog_frame').css("height",(height-65) +"px");
	document.getElementById("framDialog").src= url;
	$('#win_dialog').window('open');
}
function closeDialog(){
	/*rDrag.close("div_dialog");*/
	$('#win_dialog').window('close');
}
function closeDialogRefresh(page){
	$('#win_dialog').window('close');
	top.framMain.location.href=page;
}
function ok(obj){
	var popWin=document.getElementById("framDialog");
	if(typeof popWin.contentWindow.getReturnData!='undefined'){
		var data = popWin.contentWindow.getReturnData();
		if(data != false){
			obj.disabled = true;
		}
		if(data != null && typeof dialogOpener.handleReturnData != 'undefined')
			dialogOpener.handleReturnData(data);
	}
	
}
function handleReturn(rtv){
	dialogOpener.handleReturnData(rtv);
}

function handleParentReturn(rtv){
	if(typeof dialogParentOpener != 'undefined')
	dialogParentOpener.handleReturnData(rtv);
	else
	dialogOpener.handleReturnData(rtv);
}

function trim(str){   
    return str.replace(/^(\s|\u00A0)+/,'').replace(/(\s|\u00A0)+$/,'');   
}  
function loadSms(){
   //url=url+ "?r= "+Math.random()
	var u = "<%=basePath%>base/ajax.jsp?objectName=Message&objectEvent=QueryNewMessage";
	var url = u+"&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	 if(isNaN(parseInt(result))){
	  	$("#newmessage").text("0");
	 }  
	 else {
	 	$("#newmessage").text(trim(result));
		if(result!=0){
			$("#blink").css("font","bold 15px");
			setInterval("changeColor()",200);//200毫秒，自动刷新一次颜色
		}
		}
	 });
}
window.setInterval("loadSms()", 60*1000);

function hidden(){
 document.getElementById("callcenter").style.display = 'none';
  document.getElementById("callLi").style.display = '';
 
}

function showCall(){
 document.getElementById("callcenter").style.display = '';
  document.getElementById("callLi").style.display = 'none';
}

function switchPosition(positionId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=Home&objectEvent=SwitchPosition";
	var url = u+"&positionId=" + positionId + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("OK")>-1){
	  	window.location = "<%=basePath%>home.jsp?objectName=Home&objectEvent=Home";
	  }
	 });
}

function changeStyle(id){
	$("h3").removeClass("menuTitle-bg-ok");
	$("h3").addClass("menuTitle menuTitle-bg");
	$("#"+id).addClass("menuTitle menuTitle-bg-ok");
}

//消息字体闪烁
function changeColor(){ 

	var colorString="red|white"; 
	var colorArr=colorString.split("|"); 
	var colorIndex=parseInt(Math.random() * colorArr.length);
	var color=colorArr[colorIndex];
	$("#blink").css("color",color);
} 
</script>
</head>
<body style="overflow: hidden;">
	<!-- dialog code -->
	<div id="win_dialog" style="display:none;">
	</div>
	<!-- dialog code end-->

	<div id="mainDiv">
		<!-- BEGIN TOP Nav -->
		<div id="topDiv" class="topDivBg">
			<img src="<%=basePath%>ui/css/images/workbench.jpg" style="float:left;"/>
			<ul id="jsddm">
				<li id="businessDate" class="home_top_bar">
					<a><c:out value="${businessDate}" /></a>
				</li>
				<li id="callLi" style="display: none">
					<a href="#" onclick="showCall()">
						<span style="background-image: url('AjaxExt/resources/icons/telephone.png');">&nbsp;&nbsp; </span>&nbsp;<fmt:message key="panel.callCenter" />
					</a>
				</li>
				<li>
					<a href="base/message/receivemessage/receivemessagelist.jsp?objectName=Message&objectEvent=QueryReceive" target="framMain">
						<span>&nbsp;&nbsp;&nbsp;</span>&nbsp;
						<span id="blink"><fmt:message key="Message" />(<span id="newmessage" ></span>)</span>
					</a>
				</li>
				<li class="home_top_bar">
					<a href="#"><c:out value="${position.positionNameI18N}"/></a>
					<%--<ul  style="width:auto;max-height:500px;overflow:auto;">
					<c:forEach items="${positions}" var="pos">
						<li><a  href="javascript:switchPosition('<c:out value="${pos.positionId}"/>')"><c:out value="${pos.positionName}" /></a></li>
					</c:forEach>
					</ul>--%>
				</li>
				<li class="home_top_bar">
					<a href="#"><c:out value="${username}" /></a>
					<ul>
						<li>
							<a href="personalinfo.jsp?objectName=User&objectEvent=PersonalDetail&userId=<c:out value="${username}"/>" target="framMain"><fmt:message key="personalInfo"/></a>
						</li>
					</ul>
				</li>
				<%--
				<li>
					<a href="#">Themes</a>
					<ul>
						<li>
							<a href="javascript:setTheme('gray')">Gray</a>
						</li>
					</ul>
				</li>
				--%>
				<li>
					<a id="lg" style="cursor:pointer"><fmt:message key="Logout"/></a>
				</li>
			</ul>
		</div>
		<!-- END TOP Nav -->

		<!-- BEGIN CONTENT -->
		<div id="contentDiv">
			<!-- BEGIN sidebar -->
			<div id="sidebar" class="sidebar-color sidbarWidthS">
				<ul id="siderBarMenu" class="ma">
					<li class="menu-switch">
						<a href="javascript:switchMenuStatus();"> <span
							class="faTitle fa-align-justify"></span> </a>
					</li>
					<li class="menu-home menuhomebg">
						<a target="framMain"
							href="info.jsp?objectName=Notice&objectEvent=Show"> <span
							class="title faTitle fa-home"></span> <span class="title">HOME</span>
						</a>
					</li>
					<c:forEach items="${menuMap}" var="menu" varStatus="status">
						<li>
							<h3 id="bgtitle_<c:out value="${status.index}"/>" class="menuTitle menuTitle-bg"
								title="<c:out value="${menu.value.name}"/>" onclick="changeStyle('bgtitle_<c:out value="${status.index}"/>')">
								<a href="javascript:void(0)"> <i
									class="faTitle title <c:out value="${menu.value.icon}"/>"></i>
									<span class="title"><c:out value="${menu.value.name}" />
								</span> </a>
							</h3>
							<ul>
								<c:forEach items="${menu.value.subMenus}" var="subMenu">
									<li class="subMenu" title="<c:out value="${subMenu.name}"/>">
										<a target="framMain" href="<c:out value="${subMenu.url}"/>"
											onclick="setFrameheight()"><span><c:out
													value="${subMenu.name}" />
										</span>
										</a>
									</li>
								</c:forEach>
							</ul>
						</li>
					</c:forEach>
				</ul>

			</div>
			<!-- END sidebar -->
			<div id="pageContainer" class="pageContainerWidthL">
				<iframe style="border:0px;width:100%;" frameBorder="0"
					scrolling="auto" hideFocus="" name="framMain" id="framMain"
					src="noticePwd.jsp?objectName=User&objectEvent=PersonalDetail&notice=1&userId=<c:out value="${username}"/>"></iframe>
				<script>
 var iframe = document.getElementById("framMain")
    var _reSetIframe = function(){
        try {
        var curHeight = $(window).height();
        /*alert(curHeight);
			var bHeight = iframe.contentWindow.document.body.scrollHeight;
			//alert(bHeight);
			var dHeight = iframe.contentWindow.document.documentElement.scrollHeight;
			//alert("a"+dHeight);
			var height = Math.max(bHeight, dHeight);*/
			$("#framMain").height(curHeight - 35);
			//iframe.height =  curHeight;
			//alert(height);
        }
        catch(ex) {
        	//alert(ex);
            iframe.height = 1000;
        }
        
    }
    
    window.setInterval("_reSetIframe()", 300);

  	</script>

				<%--<%
					String agentId = (String) session.getAttribute("userAgentId");
					if (agentId != null && !"".equals(agentId)) {
						String extension = "8880" + agentId;
				%>
				<!-- call center-->
				<div id="callcenter"
					style="position:absolute;bottom:0; border:0px;width:100%;left:0px; height:29px;background-color: #C6E2FF;">
					<div id="top">
						<span><OBJECT ID="Phone"
								CLASSID="CLSID:36055B6C-912A-42B7-AB5E-E2A966C9969F"
								width="910" height="30"></OBJECT>
						</span>
						<span onClick="hidden()" title="hidden"
							style="display:inline;cursor:hand;"><img
								src="<%=basePath%>ui/css/images/on_off.jpg"> </span>
					</div>
				</div>
				<input id="agentid" type="hidden" value="<%=agentId%>"></input>
				<input id="extension" type="hidden" value="<%=extension%>"/>
				<!-- call center-->
				<script type="text/javascript">
			 	onloadsoftphone();
		            login();
		            showCall();
	 </script>
				<%
				}
				%>--%>
			</div>


		</div>
		<!-- END CONTENT -->
	</div>
		</div>
		<script src="<%=basePath%>ui/scripts/leftMenu.js" type="text/javascript"></script>
		<script src="<%=basePath%>ui/scripts/dropdownMenu.js" type="text/javascript"></script>
		<!-- END CONTAINER -->
		<script>
      jQuery(document).ready(function() {    
         init();
         loadSms();
              });
              //showProc();
   </script>
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table  bgcolor="#EFFFBF" style="width:200px;height:100px;FILTER: Alpha(Opacity=75);border:solid 1px #A1A1A1;"> 
       <tr align="center" valign="middle"> 
         <td style="font-size:13px;"><img src="<%=basePath%>ui/css/images/loading2.gif"/><br/>
         <fmt:message key="PleaseWaiting"/><a href="javascript:showWait(false)">Close</a></td> 
       </tr>
     </table> 
    </td> 
 </tr> 
</table> 
</div> 
	</body>
</html>
