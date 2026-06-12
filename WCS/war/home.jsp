<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
	<head>
		<title>Workbench Collection System Home</title>
		<meta http-equiv="X-UA-Compatible" content="IE=edge">
		<%@ include file="/basepage/header.jsp"%>
		<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
		<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
		<link href="<%=basePath%>ui/css/nav.css" rel="stylesheet" type="text/css" />
		<script type="text/javascript" src="<%=basePath%>base/js/callcenter.js"></script>
		<script id="clobscript" type="text/javascript" src="<%=basePath%>base/js/clobs/clobs.js?id=gacsofinco&i=9&v=1&20140326"></script>
		<link rel="stylesheet" type="text/css" href="<%=basePath%>base/js/ccbar/ccbar-sdk.css">
		<script src="<%=basePath%>base/js/ccbar/ccbar.js"></script>
		<script src="<%=basePath%>base/js/ccbar/md5.js"></script>
		<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
		<script src="<%=basePath%>base/js/ccbar/ccbar_sdk.js"></script>
		<style>
			.showOut{
			}
		</style>

		<script language="javascript">

		$(document).ready(function() {
            $("#lg").click(function() {
				CallControl.logoff();
				var rm = Math.random();
        		var url="<%=basePath%>base/ajaxpage.jsp?objectName=Logout&objectEvent=LogOut&lockuser=<c:out value="${sessionScope.username}"/>&rm="+rm;
        		$.get(url, function(data){
        			logout();
        			window.location.href="index.jsp";
        		});
            });
        })
var frameHtml = "<div id='dialog_frame'><iframe style='border:0px;width:100%;height:98%;' frameBorder='0' scrolling='auto' hideFocus='' name='framDialog' id='framDialog' src=''></iframe>"
	+"</div><div class='dialog_bar'>"
	+"<input id='ok' type='button' class='btn btnSmall colors' onclick='ok(this);' value='<fmt:message key="OK" />'/>"
	+"<input type='button' class='btn btnSmall colors' onclick='closeDialog();' value='<fmt:message key="Cancel" />'/>"
	+"</div>";
var dialogOpener;
var dialogParentOpener;
var insideChannel = "inside";//常量，从电话条输入号码手工拨号
var outsideChannel = "outside";//常量，在页面点击拨号按钮进行拨号
var ccbarChannel = "";//全局变量，在拨号时记录此次拨号的channel
var callingContractNo = "";//全局变量，在拨号时记录此次拨号关联的合同号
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

	if(url.indexOf("pbcListQuery") != -1){
    var pbcHtml = "<div id='dialog_frame'><iframe style='border:0px;width:100%;height:98%;' frameBorder='0' scrolling='auto' hideFocus='' name='framDialog' id='framDialog' src=''></iframe>"
        +"</div><div class='dialog_bar'>"
        +"<input type='button' class='btn btnSmall colors' onclick='closeDialog();' value='<fmt:message key="Cancel" />'/>"
        +"</div>";
	    $('#win_dialog').html(pbcHtml);
	}else{
	    $('#win_dialog').html(frameHtml);
	}
	$('#dialog_frame').css("height","94%");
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
var timer1="000";
function loadSms(){
   //url=url+ "?r= "+Math.random()
	var u = "<%=basePath%>base/ajax.jsp?objectName=Message&objectEvent=QueryNewMessage";
	var url = u+"&r="+Math.random();
	$.get(url, function(result){
	 if(isNaN(parseInt(result))){
	  	$("#newmessage").text("0");
	  	clearInterval(timer1);//取消闪烁
	 } 
	 else {
	 	$("#newmessage").text(trim(result));
	 	clearInterval(timer1);
		if(result!=0){
			$("#blink").css("font","bold 15px");
			timer1 =setInterval("changeColor()",200)//200毫秒，自动刷新一次颜色
		}
		}
	 });
}
window.setInterval("loadSms()",60*1000);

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


function showCaseQuery(title,url)
{
    var oFeature ='Minimize=yes,Maximize=yes,resizable=yes,toolbar=no,menubar=no,scrollbars=yes,location=no,status=yes';
    var opener = window.open(url, "openNewWin", oFeature);
    opener.focus();
	
}

function openCfvMonitorModel(title,url)
{
    var oFeature ='Minimize=yes,Maximize=yes,resizable=yes,toolbar=no,menubar=no,scrollbars=yes,location=no,status=yes';
    var opener = window.open(url, title, oFeature);
    opener.focus();
	
}
function switchBarStatus(){
	if($("#callcenter").hasClass("showOut")){
		$("#callcenter").removeClass("showOut");
		$("#phonecall").css("display","none");
		$("#blank").css("display","block");
	}else{
		$("#callcenter").addClass("showOut");
		$("#blank").css("display","none");
		$("#phonecall").css("display","block");
	}
	
}

function setSessionModelId(obj){
	var url = "<%=basePath%>base/ajaxpage.jsp?objectName=Home&objectEvent=SetSessionModelId";
	var data={
			sessionModelId: obj	
	};
	$.ajax({
		  type: 'POST',
		  url: url,
		  data: data,
		  async:false,
		  success: function(result){
			$("#ajaxResult").val(result);
	      }
	});	
}
/*CC电话条初始化*/
function iniSDK(){
	var host = '<%=(String) session.getAttribute("host")%>';//云呼平台接入地址，由云呼平台提供
	var entId = '<%=(String) session.getAttribute("entId")%>';//企业ID，由云呼平台提供
	var loginKey = '<%=(String) session.getAttribute("loginKey")%>';//登录密钥，32位长度，由云呼平台提供
	var productId = '<%=(String) session.getAttribute("productId")%>';  //企业订购的产品，由云呼平台提供
	var type = 'advanced';//为空或者true时为默认基础功能界面,advanced为带更多功能的界面,false时只进行初始化,界面自行开发
	//进行ccbar初始化,必填参数为云呼平台接入地址,企业ID，由云呼平台提供,登录密钥,订购产品,可选参数为是否需要ccbar默认界面,默认为true,false表示不使用默认的界面,需要自己实现,实现方式参见demo和代码说明
	ccbarsdk.init(host,entId,productId,loginKey,function(){
		ccbar_plugin.init('','',type);
	});

    ccbarEvent.addEvent('logon',handleLogon);//绑定签入回调函数
	ccbarEvent.addEvent('evtAltering',handleAltering);//振铃
	ccbarEvent.addEvent('evtDisConnected',handleClearcall);//通话结束

	var userAgentId = '<%=(String) session.getAttribute("userAgentId")%>';//坐席工号
	var ccbarToken = '<%=(String) session.getAttribute("ccbarToken")%>';//话务条登录号
	var phoneNum = '<%=(String) session.getAttribute("phoneNum")%>';//话机号码
	// alert(userAgentId + " " + ccbarToken + " " + phoneNum);
	ccbarsdk.logon(userAgentId,ccbarToken,phoneNum);//自动签入
	$('#ccbarCenter').draggable();
	$("#callcenter").addClass("showOut");
}
function handleClearcall(result){
	//fix:解除占用
	try {
		console.log('callEvent.callEventId=' + result.callEventId + ' 挂机事件');
		var tel =  result.createCause=='6'?result.event.caller:result.event.called;

		var data={
			tel: tel,
			bind:"unbind"
		};
		$.ajax({
			type:"POST",
			async: false,
			data: data,
			url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=CcInterfaceBind",
			success:function(resultBind){
				resultBind = resultBind.replace(/\r\n/g,'');
				var bindJson = JSON.parse(resultBind);

				if(bindJson.code=="20000"){

				}else{
					alert("unbind接口调用异常，请联系管理员！");
				}
			}
		});
	}catch (e){
		console.log(e);
		alert("unbind接口调用失败，请联系管理员！");
	}

	if(ccbarChannel == outsideChannel){
		//上传合同号
		try {
			var data={
				serialId: result.event.callSerialId,
				contractNo:callingContractNo
			};
			$.ajax({
				type:"POST",
				async: false,
				data: data,
				url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=CcInterfaceCallEx",
				success:function(resultCallEx){
					resultCallEx = resultCallEx.replace(/\r\n/g,'');
					var callJson = JSON.parse(resultCallEx);

					if(callJson.respCode=="000"){

					}else{
						alert("callEx接口调用异常，请联系管理员！");
					}
				}
			});
		}catch (e){
			console.log(e);
			alert("callEx接口调用失败，请联系管理员！");
		}
	}

	$("#showCalling").html("");
}

//处理签入
function handleLogon(result){
	// alert("签入回调");
    // alert(JSON.stringify(result));
    /*for(var k in result ){//遍历packJson 对象的每个key/value对,k为key
        alert(k + " " + result[k]);
    }*/
	CallControl.agentNotReady();
	<%--var phoneNum = "15149483800";--%>
	<%--var phoneArea = "北京市";--%>
	<%--var url = "<%=basePath%>base/collectionCaseQuery/queryCaseResult.jsp?objectName=TeleCaseQuery&objectEvent=QueryForCcbar&phoneNum="+phoneNum+"&phoneArea="+encodeURI(encodeURI(phoneArea));--%>
	<%--var oFeature ='Minimize=yes,Maximize=yes,resizable=yes,toolbar=no,menubar=no,scrollbars=yes,location=no,status=yes';--%>
	<%--var opener = window.open(url, "openNewWin", oFeature);--%>
	<%--opener.focus();--%>
}

//处理振铃
function handleAltering(result){
	var createCause = result.createCause;
	if(createCause=="1" || createCause=="2"){

		var custPhone = result.event.userData.custPhone;
		// var realCalled = result.event.userData.realCalled;
		var province = result.event.areaInfo.provinceName;
		var city = result.event.areaInfo.name;
		var phoneArea = province+city;
		// console.log("振铃回调,createCause=="+createCause+",custPhone="+custPhone+",realCalled="+realCalled+",province="+province+",city="+city);

		// var phoneNum = "15149483800";
		var url = "<%=basePath%>base/collectionCaseQuery/queryCaseResult.jsp?objectName=TeleCaseQuery&objectEvent=QueryForCcbar&phoneNum="+custPhone+"&phoneArea="+encodeURI(encodeURI(phoneArea));;
		var oFeature ='Minimize=yes,Maximize=yes,resizable=yes,toolbar=no,menubar=no,scrollbars=yes,location=no,status=yes';
		var opener = window.open(url, "openNewWin", oFeature);
		opener.focus();
	}
}

//同步状态
function handelAgentStateSync(result){
	// alert("状态回调");
	// alert(JSON.stringify(result));
}

//
function microPhone(phoneNum, contractNo){
    var callPhone = phoneNum;
    if(phoneNum == insideChannel){//从电话条拨号，则取输入框中号码
		callPhone = $("#callPhone").val();
		ccbarChannel = insideChannel;
	}else{//从页面号码旁边点击“拨号”
    	ccbarChannel = outsideChannel;
		callingContractNo = contractNo;
	}
    //fix:获取回显内容
	try {
		var host = '<%=(String) session.getAttribute("host")%>';

		var data={
			iphone: callPhone
		};
		$.ajax({
			type:"POST",
			async: false,
			data: data,
			url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=CcInterfaceQuery",
			success:function(resultQuery){
				resultQuery = resultQuery.replace(/\r\n/g,'');
				var queryJson = JSON.parse(resultQuery);

				if(queryJson.code=="20000"){
					try {
						var data={
							tel: queryJson.tels.split(",")[1],
							bind:"bind"
						};
						$.ajax({
							type:"POST",
							async: false,
							data: data,
							url:"<%=basePath%>base/ajaxpage.jsp?objectName=Login&objectEvent=CcInterfaceBind",
							success:function(resultBind){
								resultBind = resultBind.replace(/\r\n/g,'');
								var bindJson = JSON.parse(resultBind);

								if(bindJson.code=="20000"){
									$("#showCalling").html("正在呼叫："+queryJson.tels);
								}else{
									$("#showCalling").html("正在呼叫："+queryJson.tels+"。bind返回异常：" + bindJson.code + "--" + bindJson.message);
								}
							}
						});
					}catch (e){
						console.log(e);
						$("#showCalling").html("正在呼叫："+queryJson.tels+"。bind接口调用失败，请联系管理员！");
					}
				}else{
					$("#showCalling").html("query返回异常：" + queryJson.code + "--" + queryJson.message);
				}
			}
		});

	}catch (e){
		console.log(e);
		$("#showCalling").html("query接口调用失败，请联系管理员！");
	}
	var callResult = CallControl.makeCall(callPhone);
	console.log(callResult);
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
				<li class="home_top_message">
					<a href="base/message/receivemessage/receivemessagelist.jsp?objectName=Message&objectEvent=QueryReceive" target="framMain">
						<span>&nbsp;&nbsp;&nbsp;</span>&nbsp;
						<span id="blink"><fmt:message key="Message" />(<span id="newmessage" ></span>)</span>
					</a>
				</li>
				<li class="home_top_bar">
					<a href="#"><c:out value="${position.positionNameI18N}"/></a>
					<ul  style="width:auto;max-height:500px;overflow:auto;">
					<c:forEach items="${positions}" var="pos">
						<li><a  href="javascript:switchPosition('<c:out value="${pos.positionId}"/>')"><c:out value="${pos.positionName}" /></a></li>
					</c:forEach>
					</ul>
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
			<div id="sidebar" class="sidebar-color sidbarWidthL">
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
										<c:choose>
										<%-- 案件查询 合同查询弹出新的窗口 --%>
										<c:when test="${subMenu.id=='0100000005'||subMenu.id=='0000000820' || subMenu.id=='2000070001' || subMenu.id=='2000070003'}">
										    <a onclick="setSessionModelId('<c:out value="${subMenu.id}"/>');showCaseQuery('<c:out value="${subMenu.name}"/>','<c:out value="${subMenu.url}"/>')"><span><c:out
													value="${subMenu.name}" />
										</span>
										</a>
										</c:when>
										<%-- 行程监控 功能 弹出新的窗口  --%>
										<c:when test="${subMenu.id=='4000000203'}">
										    <a onclick="setSessionModelId('<c:out value="${subMenu.id}"/>');openCfvMonitorModel('<c:out value="${subMenu.name}"/>','<c:out value="${subMenu.url}"/>')"><span><c:out
													value="${subMenu.name}" />
										</span>
										</a>
										</c:when>
										<c:otherwise>
										   <a target="framMain" href="<c:out value="${subMenu.url}"/>"
											onclick="setSessionModelId('<c:out value="${subMenu.id}"/>');setFrameheight()"><span><c:out
													value="${subMenu.name}" />
										</span>
										</a>
										</c:otherwise>
									</c:choose>
									</li>
								</c:forEach>
							</ul>
						</li>
					</c:forEach>
				</ul>

			</div>
			<!-- END sidebar -->
			<div id="pageContainer" class="pageContainerWidthS">
				<iframe style="border:0px;width:100%;" frameBorder="0"
					scrolling="auto" hideFocus="" name="framMain" id="framMain"
					src="info.jsp?objectName=Notice&objectEvent=Show"></iframe>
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
			$("#framMain").height(curHeight - 50);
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

				<%
					String agentId = (String) session.getAttribute("userAgentId");
					if (agentId != null && !"".equals(agentId)) {
						String extension = "";
						switch (agentId.length())
						{
							case 3:
								extension = "88800" + agentId;
								break;
							case 5:
								extension = "888" + agentId;
								break;
							case 4:
							default :
								extension = "8880" + agentId;
						}
				%>
				
				<!-- call center-->
				<div id="callcenter" style="padding-bottom:0px;z-index:9;position:absolute;bottom:0; border:0px;width:70%;right:0px;overflow:visible;">
					<span onClick="switchBarStatus();"
						  style="float:right;cursor:hand;width:40px;"><img
							src="<%=basePath%>ui/css/images/on_off.jpg"></span>
					<span id="blank"></span>
					<div id="phonecall" style="background-color: #C6E2FF;">
					<fieldset class="layui-elem-field">
						<%--<legend>电话条</legend>--%>
						<div class="layui-field-box">
                            <div>
                                <input id="callPhone" type="text" />&nbsp;<a href="javascript:microPhone(insideChannel)">拨号</a>
								<span id="showCalling"></span>
                                <div id="ccbar"></div>
                            </div>
						</div>
					</fieldset>
					</div>
				</div>
				<input id="agentid" type="hidden" value="<%=agentId%>"/>
				<input id="extension" type="hidden" value="<%=extension%>"/>
				<!-- call center-->
				<script type="text/javascript">
			 		// onloadsoftphone();
		            // login();
		            // showCall();
					iniSDK();
				</script>
				<%
				}
				%>
			</div>


		</div>
		<!-- END CONTENT -->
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
