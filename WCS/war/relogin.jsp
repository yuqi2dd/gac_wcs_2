<SCRIPT type="text/javascript">
var myuserid='<%=request.getParameter("lockuser")%>';
var reason = '<%=request.getParameter("reason")%>';
</script>
<%@include file="base/web_engine.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<%

		String path = request.getContextPath();

		String basePath = request.getScheme() + "://" + request.getServerName()
				+ ":" + request.getServerPort() + path + "/";
%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
<title>WCS - Workbench Collection System</title>
<link rel="shortcut icon" href="favicon.ico" />
<link rel="stylesheet" type="text/css"
	href="AjaxExt/resources/css/ext-all.css" />
<link rel="stylesheet" type="text/css"
	href="AjaxExt/resources/css/button.css" />
<link rel="stylesheet" type="text/css"
	href="AjaxExt/resources/workbench.css" />

<script type="text/javascript" src="AjaxExt/adapter/ext/ext-base.js"></script>
<script type="text/javascript" src="AjaxExt/ext-all.js"></script>

<style type="text/css">
	body {
		background-image: url(AjaxExt/resources/images/default/gradient-bg.gif);
	}
	p {
	    margin:5px;
	}


</style>
<SCRIPT type="text/javascript">

var userId='';
if(myuserid!='' && myuserid!=null)userId=myuserid;
if(!userId)userId='';
//if(reason!=''  && reason!=null)alert(reason);
Ext.onReady(function(){   
          //使用表单提示
          Ext.QuickTips.init();
          Ext.form.Field.prototype.msgTarget = 'side';
        
        //定义表单
          var simple = new Ext.FormPanel({
            labelWidth: 75,          
            baseCls: 'x-plain',
            monitorValid:true,
            defaults: {width: 150},
            defaultType: 'textfield',//默认字段类型
            onSubmit: Ext.emptyFn,
			submit:function() {
			  


			},     
            //定义表单元素
            items: [{
                  fieldLabel: '用户代码',
                  xtype:"textfield",
                  name: 'userId',//元素名称
                  //anchor:'95%',//也可用此定义自适应宽度
                  allowBlank:false,//不允许为空
                  blankText:'帐户不能为空！',
                  value:userId
               },{
                  inputType:'password',
                  fieldLabel: '密码',
                  //anchor:'95%',
                  name: 'password',
                  allowBlank:false,
                  blankText:'密码不能为空！'
               }
               ,{
                  inputType:'hidden',
	              name: 'objectName',
	              value:'Login'
               }
               ,{
                  inputType:'hidden',
	              name: 'objectEvent',
                  value: 'LogOn'
               }
               ,{
                  inputType:'hidden',
	              name: 'myAction',
                  value: 'login'
               }
            ], 
            buttons: [{
               text: '登录',
               type: 'submit',
               formBind:true,
               //定义表单提交事件
               handler:function(){
                   if(simple.form.isValid()){//验证合法后使用加载进度条
               			befroeLogin(); //验证用户帐号是否已经登录
                   } 
                                                                          
               }
            },{
               text: '取消',
               handler:function(){simple.form.reset();}//重置表单
            }]
         });    
                //定义窗体
               win = new Ext.Window({
                  id:'win',
                  title:'用户登录',
                  layout:'fit',   //之前提到的布局方式fit，自适应布局               
                  width:400,
                  height:200,
                  plain:true,
                  bodyStyle:'padding:5px;',
                  maximizable:false,//禁止最大化
                  closeAction:'close',
                  closable:false,//禁止关闭
                  collapsible:false,//可折叠
                  plain: true,
                  buttonAlign:'center',
                  items:simple//将表单作为窗体元素嵌套布局
               });
               win.show();//显示窗体
                              
});

function befroeLogin(){
	
	var userId=document.forms[0].userId.value;
	var message='';
	
	var url="base/checkIdResult.jsp?objectName=Login&objectEvent=CheckUser&userId="+userId;

	Ext.Ajax.request({
	    method : 'POST',                             //发送方式.'POST'或'GET',一般是'POST'
	    url: url,
	    success:returnCheck,
	    failure:function(){                          //发送失败的回调函数
		    Ext.Msg.alert("错误", "与后台联系的时候出现了问题");

	    }
    });

	
}
function returnCheck(request){
		    message = request.responseText; 
		    message = message.replace(/(^\s+)|(\s+$)/g, "");	
		    //alert(message);
		    if(message!='N')Ext.MessageBox.confirm("系统","该用户已经登录，你确信要踢出对方重新登录吗？",confirmLogin);
		    else doLogin();

}
function confirmLogin(btn){
	if(btn=='yes'){
  		doLogin();
  		 Ext.MessageBox.wait('系统提示','正在登录中,',
		{
					interval: 100, //速度很快
					duration: 5000,
					increment: 15,
					text: '请稍候',
					scope: this,
					fn: function(e){}
			   	});
  		
	}
}
function doLogin(){

	document.forms[0].action = 'loginAction.jsp';
	document.forms[0].submit();	
 
}

</SCRIPT>

</head>

<body>
<table width="100%" height="100%" border="0" cellpadding="0"
	cellspacing="0">
	<tr bgcolor="#FCFEFC">
		<td width="14%"><img
			src="AjaxExt/resources/images/atosorigin_beijing_logo.gif"
			width="250" height="87" /></td>
		<td width="22%"></td>
		<td width="64%">&nbsp;</td>
	</tr>
	<tr>
		<td align="right">&nbsp;<img
			src="AjaxExt/resources/images/MONEY_ICONS_001.png" width="100"
			height="512" /></td>
		<td></td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
	</tr>
</table>
</body>
</html>
