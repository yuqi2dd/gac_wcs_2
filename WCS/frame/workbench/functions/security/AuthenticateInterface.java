package workbench.functions.security;

public interface AuthenticateInterface {
public void authenticate(String username,String password) throws AuthenticateException;
}
