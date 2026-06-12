window._isCrossOrigin = false;
try {
	window.top && window.top.$
}catch(e){
	_isCrossOrigin = true;
}

/**
 * 
 * �򿪴���
 * 
 * @param url linker of the page
 * @param w width
 * @param h height
 * @param resize is allow resizable
 * @param scroll is allow scroll
 * @param windowName page name
 * @param closeCallback �رջص�
 * @param openCallback�򿪻ص�
 * @return
 */
var _openWindowByEasyui = true;
function openBrWindow(url, w, h, resize, scroll, windowName,closeCallback,openCallback,isShowDialog) {
	if(!_isCrossOrigin && _openWindowByEasyui && window.top.$) {
		if(url) {
			try {
				if(url.indexOf("./") == 0 || url.indexOf("../") == 0) {
					var purl = window.location.pathname;
					url = purl.substr(0,purl.lastIndexOf("/") + 1) + url;
				}
			}catch(eeeeeeee) {}
		}
		var $tbody = window.top.$('body');
		var uuid = createUUID();
		var winDivId = 'div' +uuid;
		var winIframeId = 'iframe' + uuid;
		var winIframeName = winIframeId;
		w = (w || 800);
		h = (h || 600);
		if(w >= $tbody.width() - 50) {
			w = $tbody.width() - 50;
		}
		if(h >= $tbody.height() - 50) {
			h = $tbody.height() - 50;
		}
		var topwin = window.top;
		topwin._frames = topwin._frames || [];
		topwin._frames[winIframeId] = {
			"openwin" : window
		}
		var openwindow = window;
		topwin.$("<div  id='" + winDivId + "'><iframe src='about:blank' id='"+winIframeId+"' name='"+winIframeName+"' frameborder='0' style='width: 100%;height: 100%;display: block;' ></iframe></div>").appendTo($tbody).window({
			 width:w,
			 height:h,
			 minimizable:false,
			 maximizable:!isShowDialog,
			 shadow:true,
			 border:'thin',
			 modal:true,
			 dialog:true,
			 collapsible:false,
			 title:'&nbsp;',
			 tools:isShowDialog ? [] : [{
                 iconCls:'icon_web',
                 handler:function(){
                	//var width = w;
             		//var height = h;
             		var xpwidth = window.screen.width;
             		var xpheight = window.screen.height-70;
             		var width = xpwidth;
             		var height = xpwidth;
             		var resizable = resize;
             		var scrollbars = scroll;
             		var name = windowName;
             		
             		var toolbar = 'no';
             		var location = 'no';
             		var status = 'no';
             		var menubar = 'no';
             		var left = 0;//parseInt((screen.availWidth / 2) - (width / 2));
             		var top = 0;//parseInt((screen.availHeight / 2) - (height / 2));
             		
             		var windowFeatures = "width=" + width + ",height=" + height + ",left=" 
             						+ left + ",top=" + top + ",screenX=" + left + ",screenY=" 
             						+ top + ",toolbar=" + toolbar + ",location=" 
             						+ location + ",status=" + status + ",menubar=" 
             						+ menubar + ",scrollbars=" + scrollbars	+ ",resizable=" + resizable;
             		var _win = openwindow.open(url, name, 'toolbar=no,mennubar=no,location=no,scrollbars=yes,resizable=yes,top=0,left=0,width=' + xpwidth + ',height=' + xpheight);
             		if(_win && _win.focus) {
             			_win.focus();
             		}
             		topwin.$('#'+winDivId).window('destroy');
             		return _win;
                 }
			 	},
			 	{
				 	iconCls:'icon_refresh',
				 	title:'ˢ��',
	                handler:function(){
	               	 	window.top.frames[winIframeName] && (window.top.frames[winIframeName].location.href = window.top.frames[winIframeName].location.href);
	                }
			 	}
			 ],
			 onBeforeClose:function(){
				 try {
					 if($.isFunction( topwin.$('#'+winIframeId)[0].contentWindow._dialogOnBeforeClose)) {
						 return topwin.$('#'+winIframeId)[0].contentWindow._dialogOnBeforeClose();
					 }
				 }catch(e) {
					 console.log(e);
				 }
				 return true;
			 },
			 onClose:function(){
				 if(closeCallback && $.isFunction(closeCallback)) {
					 if(closeCallback() === false) {
						 return false;
					 }
				 }
				 topwin.$('#'+winDivId).window('destroy');
				 delete topwin._frames[winIframeId];
			 }
		});
		topwin.$('#'+winIframeId).attr('src',url).on('load',function(){
			var that = this;
			try {
				topwin.NProgress && topwin.NProgress.done();
				that.contentWindow.close = function(){topwin.$('#'+winDivId).window('close')};
				that.contentWindow._close = function(){topwin.$('#'+winDivId).window('close')};
				that.contentWindow.parent = null;
				that.contentWindow.opener = window;
				that.contentWindow._opener = window;
				that.contentWindow.top = window.top;
				that.contentWindow.name = winIframeId;
				that.contentWindow.focus && that.contentWindow.focus();
				if(openCallback && $.isFunction(openCallback)) {
					openCallback()
				}
			}catch(e) {
				window.console && window.console.log(e);
			}
			topwin.$('#'+winDivId).window('setTitle',this.contentWindow.document.title);
		});
		return;
	}
	var width = w;
	var height = h;
	var resizable = resize;
	var scrollbars = scroll;
	var name = windowName;
	
	var toolbar = 'no';
	var location = 'no';
	var status = 'no';
	var menubar = 'no';
	var left = parseInt((screen.availWidth / 2) - (width / 2));
	var top = parseInt((screen.availHeight / 2) - (height / 2));
	
	var windowFeatures = "width=" + width + ",height=" + height + ",left=" 
					+ left + ",top=" + top + ",screenX=" + left + ",screenY=" 
					+ top + ",toolbar=" + toolbar + ",location=" 
					+ location + ",status=" + status + ",menubar=" 
					+ menubar + ",scrollbars=" + scrollbars	+ ",resizable=" + resizable;
	var _win = window.open(url, name, windowFeatures)
	if(_win && _win.focus) {
		_win.focus();
	}
	return _win;
}


/**
 * 
 * @param ��form��Ԫ�ص�ֵ���л��ɶ���
 * @returns jquery��form����
 */
function serializeForm(form) {
	var o = {};
	$.each(form.serializeArray(), function(index) {
		if (o[this['name']]) {
			o[this['name']] = o[this['name']] + "," + this['value'];
		} else {
			o[this['name']] = this['value'];
		}
	});
	return o;
};

/**
 * ��ȫ������
 * @param url ���ڵ�ַ
 * @param target ��������
 * @returns
 */
function openFullWindow(url,target){
	target = target || ('win' + (new Date()).getTime());
	var xpwidth = window.screen.width;
	var xpheight = window.screen.height-70;
	if(_openWindowByEasyui) {
		return openBrWindow(url,xpwidth,xpheight,true,true,target);
	}else {
		var a = window.open(url,target,'toolbar=no,mennubar=no,location=no,scrollbars=yes,resizable=yes,top=0,left=0,width=' + xpwidth + ',height=' + xpheight);
		if(a) {
			try {
				a.focus();
			}catch(e) {}
		}
		return a;
	}
}

/**
 * ��׼�򿪴���
 * @param url ���ڵ�ַ
 * @param target ��������
 * @returns
 */
function openWindow(url,targetOrWidth,height,target){
	var maxwidth = window.screen.width;
	var maxheight = window.screen.height-70;
	var xpwidth = parseInt(maxwidth * 0.85 * 0.85);
	var xpheight = parseInt(maxheight * 0.85 * 0.85);
	target = target || ('win' + (new Date()).getTime());
	if((typeof targetOrWidth) == "number") {
		xpwidth = targetOrWidth || xpwidth;
		xpheight = height || targetOrWidth;
	}else {
		target = targetOrWidth || target;
	}
	return openBrWindow(url,xpwidth,xpheight,true,true,target);
}

function closeWindow() {
	window._close?window._close():window.close();
}

function _dialogClose(_id) {
	if(_id) {
		$('#'+_id.replace('iframe','div')).window('close')
	}
}

/**
 * ��ȡ��dialog��opener����
 * @param _id
 * @returns
 */
function _dialogOpener(_id) {
	var win = null;
	try {
		if(!_id && window.frameElement && window.frameElement.id) {
			_id = window.frameElement.id;
		}
		_id = _id || window.name;
		if(_id) {
			win = window.top && window.top._frames && window.top._frames[_id] && window.top._frames[_id].openwin;
			return win;
		}
	}catch(e) {
		window.console && window.console.log(e);
	}
	if(!win) {
		win = window.opener;
	}
	return win;
}

/**
 * ��dialog��ˢ�¸�ҳ�棬����dialog��Ҳ����ˢ
 * @param _id ���ڵ�id�����Բ���
 * @returns
 */
function _dialogOpenerRefresh(_id) {
	var win = _dialogOpener(_id);
	if(win) {
		if(win.reflash) {
			win.reflash();
		} else if(win.refresh) {
			win.refresh();
		} else if(win.reload) {
			win.reload();
		} else {
			win.location.href = win.location.href;
		}
	}
}

var windowClose = closeWindow;
var openWindowFull = openFullWindow;



function UUIDcreatePart(length) {
    var uuidpart = "";
    for (var i=0; i<length; i++) {
        var uuidchar = parseInt((Math.random() * 256), 10).toString(16);
        if (uuidchar.length == 1) {
            uuidchar = "0" + uuidchar;
        }
        uuidpart += uuidchar;
    }
    return uuidpart;
}

function createUUID() {
    return UUIDcreatePart(4) +
        UUIDcreatePart(2)  +
        UUIDcreatePart(2)  +
        UUIDcreatePart(2)  +
        UUIDcreatePart(6);
}




/**
 * �ύҳ���е�һ����
 *
 * @param successCallback
 * @param errorCallback
 * @returns
 */
function submitEasyuiForm(callback,tipmsg,before) {
	submitEasyuiFormByDom(document.forms[0],callback,tipmsg,before);
}

function submitEasyuiFormById(id,callback,tipmsg,before) {
	submitEasyuiFormByDom(document.getElementById(id),callback,tipmsg,before);
}

function submitEasyuiFormByDom(form,callback,tipmsg,before) {
	var $form = $(form);
	//���ð�ť
	if($form.form('validate')) {
		$form.form('submit', {
			url:$form.action,
			onLoadSuccess: function(param){
			},onSubmit: function(param){
				if(before != undefined && (typeof before) == "function") {
					return before();
				}
			},
			success: function(d){
				var data = {success:true,msg:"�����ɹ�"};
				try {
					data = $.parseJSON(d);
				}catch(e){};
				if(tipmsg == undefined || tipmsg) {
					alert(data.msg || (data.success?"�����ɹ�":"����ʧ��"))
					var abcc = function(){
						if((typeof callback) == "function") {
							callback(data);
						}else{
							if(data.success) {
								_dialogOpenerRefresh();
								closeWindow();
							}
						}
					};
					abcc();
				}else {
					if((typeof callback) == "function") {
						callback(data);
					}else{
						if(data.success) {
							_dialogOpenerRefresh();
							closeWindow();
						}
					}
				}

			},
			onBeforeLoad: function(param){
			},
			onLoadError: function(param){
			}
		});
	}
}