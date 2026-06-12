var js;
if(typeof(js) == 'undefined')
   js = new Object();

js.win = new Object();

js.win.dialog = function(url){
   var ret = window.showModalDialog("/js/dialog_frame.jsp?dialogURL="+encodeURIComponent(url));
   if(ret == 'reload'){
       window.location.reload();
   }
};