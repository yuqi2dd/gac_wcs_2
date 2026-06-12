/**
 * 
 */
package workbench.functions.common.services;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Colin
 *	2008-06-25
 */
public class TokenProcessor {
	private TokenProcessor(){
		
	}
	
	private static Map tokens = new HashMap(30000);
	
	private static Map tempTokens = new HashMap(15000);
	
	private static TokenProcessor token = null;
	
	public static synchronized TokenProcessor getInstance(){
		if(token == null){
			token = new TokenProcessor();
		}
		return token;
	}
	
	public void clearTokens(){
		synchronized(tokens){
			tokens.clear();
		}
		synchronized(tempTokens){
			tempTokens.clear();
		}
	}
	
	public String recoverToken(String userId){
		synchronized(tokens){
			String token = null;
			synchronized(tempTokens){
				token = (String)tempTokens.get(userId);
			}
			tokens.put(userId, token);
			return token;
			
		}
	}
	
	public  String generateToken(String userId){
		String result = new StringBuffer().append(System.currentTimeMillis()).toString();
		synchronized(tokens){
			tokens.put(userId, result);
		}
		return result;
	}
	
	public boolean isValidToken(String userId,String _token){
		if(null == _token){
			return false;
		}else{
			synchronized(tokens){
				return _token.equals((String)tokens.get(userId));
			}
		}
	}
	
	public String getToken(String userId){
		synchronized(tokens){
			return (String)tokens.get(userId);
		}
	}
	
	public String validateTokenAndGenerateToken(String userId,String _token){
		String result = null;
		synchronized(tokens){
			if(null != _token && _token.equals((String)tokens.get(userId)))
			{
				synchronized(tempTokens){
					tempTokens.put(userId, _token);
				}
				result = new StringBuffer().append(System.currentTimeMillis()).toString();
				tokens.put(userId, result);
			}
		}
		return result;
	}
	
	public String validateApplyTokenAndGenerateToken(String userId,String _token){
		String result = null;
		synchronized(tokens){
			if(null != _token && _token.equals((String)tokens.get(userId)))
			{
				result = new StringBuffer().append(System.currentTimeMillis()).toString();
				tokens.put(userId, result);
			}
		}
		return result;
	}
}
