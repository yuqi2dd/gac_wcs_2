//alert("begin win.js");

////////////////////////////////////////////////////////////
// ??????????????????????????
//
var js;
if(typeof(js) == "undefined")
    js = function(){}

js.win = function(){ alert("win.js"); }

//////////////////////////////////////////////////////////////
// ??????????????????????????????????
js.win.DIALOG_FEATURES = 'width:500px;status:no;center:yes;scroll:yes';


//////////////////////////////////////////////////////////////////////////
// ??js.win.dialog?????????????????????? ????????????id??????????????????.
// ????????????????????js.win.init().
//
js.win.getExtById = function(extId){
    if(!window.ext)
        return null;
    
    var x;
    for(x in window.ext){
        var ctrl = window.ext[x];
        if(ctrl.id && ctrl.id == extId)
            return ctrl;
    }    
    return null;
}

function _setExt(ary){
    if(!ary)
        return;
    if(!ary.length){
		alert("extAry="+ary);
		window.ext[0] = ary;
		return;
	}
    var i,n=ary.length;
    for(i=0;i<n;i++){
        var ctrl = ary[i];
        window.ext[i] = ctrl;        
    }    
    
    if(false){
    for(var idx in ary){
        alert(ary[idx].id);
    }       
    }
}

//////////////////////////////////////////////////////////////////
// ??js.win.dialog??????????????????????
// allow mutliple call ???
//
js.win.init = function(){
    //if(!window.ext){
    window.ext = new Array();
    
    if(window.dialogArguments){
        window.extOpener = window.dialogArguments[0];
        // resource leak ????
        //window.dialogArguments[0] = null;
        //alert(window.extOpener.location.href);
        //window.extOpener.location.href="test.html"
        _setExt(window.dialogArguments[1]);
    }else if(window.opener && window.opener.extArgs){
        _setExt(window.opener.extArgs);
       // window.opener.extArgs = null;
    }    
}

//////////////////////////////////////////////////////////
// ????????????. ??????IE??MF????????????????????????????
//
// ????????: dialog(url, ????????????????[????, ??????html????????], ????????[????])
// features: width, height, left, top, center
//
js.win._dialog = function(url,args,features, dialogName){
    if(args != null && !args.length){
        alert("err_args_not_array");
        return;
    }
    if(!window.showModalDialog)
        window.extArgs = args;
        
    if(!features)
        features = js.win.DIALOG_FEATURES;//"";
       // alert(features);
        
    // IE/MF will open the same window if dialogName is not specified
    if(!dialogName)
        dialogName = "__dialog__"+parseInt(Math.random()*1200000);

	if(typeof(window.showModalDialog) == "undefined"){
	    // if mozilla
	    features +=",modal";
	    features = features.replace("center","centerscreen");
	    //alert(features);
	    //features = "centerscreen,modal,resizable,status,width=500px,height=500px";
		window.open(url,dialogName,features);
    }else{
        features = features.replace("width","dialogWidth");
        features = features.replace("height","dialogHeight");
        features = features.replace("left","dialogLeft");
        features = features.replace("top","dialogTop");
        features = features.replace(/,/g,";");
		if(features.toLowerCase().indexOf('status') < 0){
			if(features.length > 0){
				features += ';';
			}
			features += 'status:no';
		}
		//alert(window,args);
		//alert(features);
    	return window.showModalDialog(url,[window,args],features);
    }
}

js.win.dialog = function(url,args,features, dialogName){
    //alert(url);
    //alert(features);
    //alert(encodeURIComponent(url));
    if(!url)
        alert("CAN_err_dialog_no_url_arg");
    if(url.indexOf('/') != 0 && url.indexOf("://") < 0){
        var href = window.location.href;
        var pos = href.indexOf('?');
        if(pos >= 0){
            href = href.substring(0,pos);
        }
        pos = href.lastIndexOf('/');
        if(pos >0 ){
            url = href.substring(0,pos+1) + url;
        }
    }
    //alert(url);
    // have checked Chinese encoding
     return js.win._dialog("/workbench/base/std/dialog_frame.jsp?dlgUrl="+encodeURIComponent(url),args,features,dialogName);
}
js.win.open=function(url,windowName,oFeaturePara){
      var oFeature=oFeaturePara;
      if(oFeature==undefined||oFeature==null)
             oFeature='top=50,left=50,Minimize=yes,Maximize=yes,resizable=yes,toolbar=no,menubar=no,scrollbars=yes,location=no,status=yes';
       
		if(window.screen){
			var h = screen.availHeight - 300;
			var w = screen.availWidth - 100;
			oFeature = oFeature + ',height='+h + ',width='+w;
		}else{
			oFeature = oFeature + ',resizable=yes';
		}
		window.open(url,windowName,oFeature);
}
/////////////////////////////////////////////////////////////////////
// ??????????????html????id, ??????????????????????(Array)
//
js.win.getElements = function(){
    var ret = new Array();
    var i,n=arguments.length;
    for(i=0;i<n;i++){
        var elm = arguments[i];
        if(typeof(elm) == "string")
            elm = document.getElementById(arguments[i]);
        if(!elm){
            alert("err_missing_element::"+arguments[i]);
        }        
       // alert(elm.id);
        ret[ret.length] = elm;
    }    
    return ret;
}

js.win.getOpener = function(winObj){
    if(!winObj){
		//??????window??????dialog??????????iframe??????????????opener????????????window.top
        winObj = window.top;
	}
    if(winObj.opener && !winObj.opener.closed)
        return winObj.opener;
    if(winObj.extOpener && !winObj.extOpener.closed){
        //winObj.extOpener = null;
        return winObj.extOpener;
    }
    return null;
}

js.win.clear = function(){
  window.ext = [];
}

js.win.refreshTopOpener = function(){
	var opener = js.win.getOpener(window.top);
	if(opener)
	     opener.location.reload();
}

//??????????
js.win.getBaseWindow = function(win){
	if(!win){
		var win = window;
	}
	var oldWin;
	while(win != null){
		oldWin = win;
		win = js.win.getOpener(win.top);
	}
	return oldWin.top;
}
//js.win.init();

js.win.fixPage = function(elmId){
    var d = document.getElementById(elmId);
    var b = window.top.document.body;
    if(typeof(window.top.dialogHeight) != 'undefined'){
        window.top.dialogHeight = (parseInt(window.top.dialogHeight) + d.clientHeight - b.clientHeight)+"px";
        window.top.dialogWidth = (parseInt(window.top.dialogWidth) + d.clientWidth - b.clientWidth)+"px";
        // ugly hack for IE. it seems that IE will reserve the scroll bar space
       window.top.document.getElementById('dialogFrame').width=(parseInt(window.top.dialogWidth)-6)+"px";
    }else{
        window.top.resizeBy(d.clientWidth - b.clientWidth, d.clientHeight - b.clientHeight);
        window.top.resizeBy(d.clientWidth - b.clientWidth, d.clientHeight - b.clientHeight);
    }
    d.style.width="100%";
    d.style.height="100%";
}
  
/*
features:
dialogWidth     pixel       IE3/IE4  Sets the width of the window, in pixels.  
dialogHeight    pixel       IE3/IE4  Sets the height of the window, in pixels.  
dialogTop       pixel       IE3/IE4  Sets the top position of the window, in pixels, relative to the desktop.  
dialogLeft      pixel       IE3/IE4  Sets the left position of the window, in pixels, relative to the desktop.  
center          yes/no/1/0  Not yet implemented in IE4.  Centered relative to the desktop.  
font            font-family Not yet implemented in IE4.   
font-size                   Not yet implemented in IE4.   
font-weight                 Not yet implemented in IE4.   
font-style                  Not yet implemented in IE4.  Describes the font and font attributes. The syntax should look like CSS. For example, font:3;font-size:4. To define multiple font values, use multiple font attributes.  
edgeStyle                   raised/sunken Not yet implemented in IE4.  Sets the style of the window border.  
borderSize      thick/thin  Not yet implemented in IE4.  Sets the thickness of the window border.  
help            yes/no/1/0  Not yet implemented in IE4.  Determines whether the help icon appears in the title bar  
min             yes/no/1/0  Not yet implemented in IE4.  Determines whether the minimize button appears in the title bar.  
max             yes/no/1/0  Not yet implemented in IE4.  Determines whether the maximize button appears in the title bar.  
system menu     yes/no/1/0  Not yet implemented in IE4.  Determines whether the system menu is available from the border icon.  
sync            yes/no/1/0  Not yet implemented in IE4.  


fullscreen      ={ yes | no | 1 | 0 }  Specifies whether to display the browser in a full-screen or normal window. Default is no. 
                Use full-screen mode carefully. Because this mode hides the browser's title bar and menus, you should always provide a button or other visual clue to help the user close the window. ALT+F4 will also close the new window. 
channelmode     ={ yes | no | 1 | 0 }  Specifies whether to display the window in theater mode and show the channel band.  
toolbar         ={ yes | no | 1 | 0 }  Specifies whether to display the browser toolbar, making buttons such as Back, Forward, and Stop available.  
location        = { yes | no | 1 | 0 }  Specifies whether to display the input field for entering URLs directly into the browser.  
directories     = { yes | no | 1 | 0 }  Specifies whether to add directory buttons. Default is no. 
status          ={ yes | no | 1 | 0 }  Specifies whether to add a status bar at the bottom of the window. Default is yes. 
menubar         ={ yes | no | 1 | 0}  Specifies whether to display the menu bar. Default is yes. 
scrollbars      ={ yes | no | 1 | 0}  Specifies whether to display horizontal and vertical scroll bars. Default is yes. 
resizable       ={ yes | no | 1 | 0}  Specifies whether to display resize handles at the corners of the window.  
width           =number  Sets the width of the window, in pixels. Minimum value should be 100. 
height          =number  Specifies the height of the window, in pixels. Minimum value should be 100. 
top             =number  Specifies the top position, in pixels. This value is relative to the upper-left corner of the screen. 
left            =number  Specifies the left position, in pixels. This value is relative to the upper-left corner of the screen. 

*/

//alert("end win.js");