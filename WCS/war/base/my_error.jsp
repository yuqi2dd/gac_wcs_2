<%@ page isErrorPage="true"%>

<%@ page import="workbench.utils.ResourceBundleUtil, workbench.exceptions.global.exceptions.CommonException"%>
<body>
<%
    String title = ResourceBundleUtil.getErrorCode("message.error.title");
    Throwable realcause = null;
    if( exception != null )        
    {   
        if( exception instanceof javax.servlet.jsp.JspException )
        {
            realcause = ((javax.servlet.jsp.JspException)exception).getRootCause();
        }
    	else if(exception instanceof javax.servlet.ServletException)
    	{
    		realcause = ((javax.servlet.ServletException)exception).getRootCause();
    	}
        if( realcause == null ) realcause = exception;    
    }
    else
    {
        realcause = new CommonException("global.err_unknown");
    }
 
	realcause.printStackTrace();
	if(realcause.getCause() != null && realcause.getCause() != realcause)
	     realcause.getCause().printStackTrace();
	out.write(title);
	out.write("<br/>");
	out.write(ResourceBundleUtil.getErrorCode("message.error.root_cause"));
	out.write(": ");
	out.write(ResourceBundleUtil.getErrorMessage(realcause));
%>

</body>