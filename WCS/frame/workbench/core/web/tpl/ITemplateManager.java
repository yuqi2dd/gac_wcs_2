package workbench.core.web.tpl;

import java.util.Map;

import workbench.core.web.WebContext;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-24
 */
public interface ITemplateManager {
	public void render(String tplName, Map args, WebContext context);
}