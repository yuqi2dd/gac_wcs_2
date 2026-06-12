package workbench.functions.common.web.servlet;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import workbench.functions.message.MessageManager;
import workbench.functions.security.AuthenticateException;
import workbench.functions.security.SessionManager;
import workbench.functions.security.UserSession;

public class MessageServlet extends HttpServlet
{

	/**
	 * Constructor of the object.
	 */
	public MessageServlet()
	{
		super();
	}

	/**
	 * Destruction of the servlet. <br>
	 */
	public void destroy()
	{
		super.destroy(); // Just puts "destroy" string in log
		// Put your code here
	}

	/**
	 * The doGet method of the servlet. <br>
	 *
	 * This method is called when a form has its tag value method equals to get.
	 * 
	 * @param request the request send by the client to the server
	 * @param response the response send by the server to the client
	 * @throws ServletException if an error occurred
	 * @throws IOException if an error occurred
	 */
	public void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException
	{
		doPost(request,response);
	}

	/**
	 * The doPost method of the servlet. <br>
	 *
	 * This method is called when a form has its tag value method equals to post.
	 * 
	 * @param request the request send by the client to the server
	 * @param response the response send by the server to the client
	 * @throws ServletException if an error occurred
	 * @throws IOException if an error occurred
	 */
	public void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException
	{
		try
		{
			String userId = getUserId(request);
			//MessageService ms = (MessageService) WorkbenchContextLoaderServlet.getBean("messageService");
		
			List messages = MessageManager.getMessageHandler().findUnreadSystemByUser(userId);
			OutputStream out = response.getOutputStream();
			response(out,messages);
		} catch (Exception e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}

	protected void response(OutputStream out, List messages)
	{
		// TODO Auto-generated method stub
		
	}

	/**
	 * Initialization of the servlet. <br>
	 *
	 * @throws ServletException if an error occure
	 */
	public void init() throws ServletException
	{
		// Put your code here
	}
	
	protected String getUserId(HttpServletRequest request) throws Exception{
		HttpSession session = request.getSession();
		String sessionId = (String) session.getAttribute("sessionid");
		UserSession userSession = SessionManager.getSession(sessionId);
		if(userSession == null)
			throw new AuthenticateException("invalid user");
		return userSession.getUserName();
	}

}
