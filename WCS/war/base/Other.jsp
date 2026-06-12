<%@ include file="/base/IncludeTop.jsp"%>
<script>
	var stop = false;
	var oPopup = window.createPopup();
	var notices = new Array();
	var noticeList = new Array();
	var noticeIndex = 0;
	//<c:set var="i" value="0"/>
	//<c:forEach items="${notice}" var="n">
  	//notices[<c:out value="${i}"/>]="div<c:out value="${n.id}"/>";
  	//noticeList[<c:out value="${i}"/>]="<c:out value="${n}" escapeXml="false"/>";
  	//<c:set var="i" value="${i+1}"/>
	//</c:forEach>
	function start()
	{
		showNotice();
		//stop now.if you want to show message auto,you can open it
		//getMessages();
		
	}
	function getMessages()
	{
	  
	   
		if(stop)
			return;
	   
		var url = 'http://'+window.location.host+'/workbench/base/general/message/Message.jsp?objectName=Message&objectEvent=Message';
        var myAjax = new Ajax.Request(url, {method: 'post', onComplete: showMsg});
        setTimeout("getMessages()",60000);
        
	}
	function showMsg(t)
	{
		var str = t.responseText.replace(/(^\s+)|(\s+$)/g, "");
		
		if(str==''||str.lastIndexOf('{server_no_message}')!=-1)
		{
		
			return;
		}
		if(str=='stop'||str.lastIndexOf('{server_shutdown}')!=-1)
		{
		 
		    
			stop=true;
			return;
		}		
		popshow(str);
	}
	function read()
	{
		//var w = parent.parent.window;
		//var url = 'message.do?operation=retrieve';
		//w.showModelessDialog(url,w);
		
		Popup_Hide();
		//openMessageList('retrieve',window);
		var url = '/workbench/base/general/message/MessageList.jsp?objectName=Message&objectEvent=Message&operation=retrieve';
		window.showModalDialog(url,window);		
	}
	function popshow(str){
		if(oPopup==null)
			oPopup = window.createPopup();
		oPopup.document.createStyleSheet('base/css/message.css');
		oPopup.document.body.innerHTML = str;
		var toastWidth = 329;//this.win.Win.offsetWidth;
		var toastHeight = 74;//this.win.Win.offsetHeight;
		var toastVerticalMargin = 28;
		var toastHorizontalMargin = 16;
		var screenWidth = window.screen.width;
		var screenHeight = window.screen.height;
		oPopup.show(screenWidth - toastWidth - toastHorizontalMargin, screenHeight - toastHeight - toastVerticalMargin,
				toastWidth, toastHeight);
		setTimeout("Popup_Hide();",100000);
	}
	function Popup_Hide()
	{
		
		if (oPopup != null && oPopup.isOpen)
		{
			oPopup.hide();
		}
	
		oPopup = null;
	}
	function showNotice()
	{
		//alert('get next data');
		document.getElementById('noticeContent').src ='/workbench/base/general/notice/noticeList.jsp?objectName=Notice&objectEvent=PreAdd';
		setTimeout("showNotice()",300000);
	}
	window.onload=start;
</script>
<script>
<!--
    window.parent.other.document.onkeydown = function(){
		if(window.parent.event.ctrlKey && window.parent.event.keyCode == 78){
			return false;
		}
		if(window.parent.event.altKey && window.parent.event.keyCode==115){
	    	window.showModelessDialog();
	    	return false;
	    }
	    if(window.parent.event.ctrlKey && window.parent.event.keyCode == 82){
	    	return false;
	    }
	    if(window.parent.event.keyCode == 116 || window.parent.event.keyCode == 8)  {
	    	return false;
	    }	   
 		if(window.parent.event.altKey && (window.parent.event.keyCode == 37 || window.parent.event.keycode == 39)){
 			return false;
 		}  
    }
-->
</script>
<body leftmargin="0" topmargin="0">
<table width="120%" border="0" cellpadding="0" cellspacing="0">
	<tr align="justify" valign="top">
		<td class="titlebgLeft"><img
			src="/workbench/base/images/common/leftl03.gif" width="25"
			height="23" hspace="10" align="absmiddle"><fmt:message key="Notice" /></td>
		<td class="titlebgLeft" valign="middle" align="center"><!-- a href="/workbench/base/Other.jsp?objectName=Notice&objectEvent=Notice"><fmt:message
			key="Reflesh" /></a--></td>
	</tr>
</table>
<iframe id="noticeContent" width="110%" height="100%" frameborder="0" framespacing="1" scrolling="yes" style="overflow-y:auto;overflow-x:auto;" noresize="noresize">
</iframe>
</body>

