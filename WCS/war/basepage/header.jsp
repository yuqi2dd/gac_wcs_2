<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>
<meta http-equiv="Content-Type" content="text/html; charset=GBK" />
   
<link href="<%=basePath%>ui/css/style.css" rel="stylesheet" type="text/css"/>
<link href="<%=basePath%>ui/css/gray.css" path="<%=basePath%>" rel="stylesheet" type="text/css" id="style_color"/>
<link href="<%=basePath%>ui/css/font-awesome.min.css" rel="stylesheet" type="text/css"/>
<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/home.js" type="text/javascript"></script>

<script src="<%=basePath%>ui/scripts/validation/tips_zh.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/validation/validate.js" type="text/javascript"></script>
<script language="JavaScript" src="<%=basePath%>base/js/Messages/Messages_zh_CN.js"></script>