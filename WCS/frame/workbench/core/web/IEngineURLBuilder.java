package workbench.core.web;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2005-10-19
 */
public interface IEngineURLBuilder {
	public IEngineURL buildEngineURL(HttpServletRequest request, HttpServletResponse response);
}
