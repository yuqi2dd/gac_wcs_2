var _show_key_id;
if(typeof(checkIdJs) == "undefined")
    checkIdJs = function(){ alert("checkIdJs") }

checkIdJs.checkResult=function(keyid,className){
if(keyid==null||className==null)
{
   alert("it is null");
   return ;
}
    _show_key_id=keyid;
       var url="/workbench/base/checkIdResult.jsp?objectName=IDCheck&objectEvent=CheckID&id="+keyid+"&className="+className;
       var myAjax = new Ajax.Request(url, {method: 'post', onComplete: checkIdJs.showMsg});
      
}
checkIdJs.checkPKResult=function(keyid,className){
if(keyid==null||className==null)
{
   alert("it is null");
   return ;
}
    _show_key_id=keyid;
       var url="/workbench/base/checkIdResult.jsp?objectName=IDCheck&objectEvent=CheckPKID&keyValue="+keyid+"&className="+className;
       var myAjax = new Ajax.Request(url, {method: 'post', onComplete: checkIdJs.showMsg});
      
}
checkIdJs.checkPKResult_Default=function(keyid,className){
if(keyid==null||className==null)
{
   alert("it is null");
   return ;
}
      
       _show_key_id=checkIdJs.formValue(keyid);
      
       var url="/workbench/base/checkIdResult.jsp?objectName=IDCheck&objectEvent=CheckPKID&keyValue="+keyid+"&className="+className;
       var myAjax = new Ajax.Request(url, {method: 'post', onComplete: checkIdJs.showMsg});
      
}
checkIdJs.checkPKResult_new=function(keyid,className){
if(keyid==null||className==null)
{
   alert("it is null");
   return ;
}
      
       _show_key_id=checkIdJs.formValue_All(keyid);
       //alert(_show_key_id);
       var url="/workbench/base/checkIdResult.jsp?objectName=IDCheck&objectEvent=CheckID"+_show_key_id+"&className="+className;
       var myAjax = new Ajax.Request(url, {method: 'post', onComplete: checkIdJs.showMsg});
      
}
checkIdJs.formValue=function(keyId){
 var allObj=document.form1.all;
 var resultStr="";
 for(var i=0;i<allObj.length;i++){
   if(allObj(i).tagName=='INPUT'||allObj(i).tagName=='SELECT'){
  
   if(allObj(i).name==keyId){
         return allObj(i).value;
   }else if(allObj(i).name.indexOf(keyId+".")==0){
      resultStr=resultStr+allObj(i).name+"="+allObj(i).value+",";
   }
   }
 }
 return resultStr;
}
checkIdJs.formValue_All=function(keyId){
 var allObj=document.form1.all;
 var resultStr="";
 for(var i=0;i<allObj.length;i++){
   if(allObj(i).tagName=='INPUT'||allObj(i).tagName=='SELECT'){
   
   if(allObj(i).name==keyId){
         return "&id="+allObj(i).value;
   }else if(allObj(i).name!=''){
      resultStr=resultStr+"&"+allObj(i).name+"="+allObj(i).value;
   }
   }
 }
 return resultStr;
}

checkIdJs.showMsg=function(t){
  var str = t.responseText.replace(/(^\s+)|(\s+$)/g, "");
  if(str=='N')
   {
      document.form1.submit();
    }
  else
    {  
      alert(Message.getMessage('IDExist')+":"+_show_key_id+"\n"+Message.getMessage('ChangeAnotherID'));
    }
}
