<html>
<head>
<title>
</title>

<script src="/workbench/base/js/win.js"></script>
<script>
   js.win.init();

function _page_fix(){
    var d = document.getElementById("x");
    var b = document.body;
    alert(d.clientHeight);alert(b.clientHeight);
    // why this must be called twice to relly work

    window.resizeBy(d.clientWidth - b.clientWidth, d.clientHeight - b.clientHeight);
   window.resizeBy(d.clientWidth - b.clientWidth, d.clientHeight - b.clientHeight);
   // d.style.width="100%";
   // d.style.height="100%";
}
</script>
</head>

<%
String dlgUrl = request.getParameter("dlgUrl");
dlgUrl = dlgUrl == null ? "about:blank" : dlgUrl;
%>

<body onunload="js.win.clear()" style="margin:0px;padding:0px;">
<iframe src="<%=dlgUrl%>" style="border:0px solid #000000; margin:0px; padding:0px;" width="100%" height="100%" frameborder="0" scrolling="auto" id="dialogFrame" name="dialogFrame"></iframe>
</body>
</html>