package workbench.utils;

import org.htmlparser.Node;
import org.htmlparser.NodeFilter;
import org.htmlparser.Parser;
import org.htmlparser.filters.NodeClassFilter;
import org.htmlparser.filters.OrFilter;
import org.htmlparser.nodes.TextNode;
import org.htmlparser.tags.AppletTag;
import org.htmlparser.tags.ImageTag;
import org.htmlparser.tags.LinkTag;
import org.htmlparser.util.NodeList;
import org.htmlparser.util.ParserException;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class FormatString {

    /** 得到普通文本和链接的内容.
	 * 
	 * 使用了过滤条件.
	 */
	public static String format(String content) throws ParserException {
		Parser myParser;
		NodeList nodeList = null;
		StringBuffer sb = new StringBuffer();
		myParser = Parser.createParser(content, "GBK");
		NodeFilter textFilter = new NodeClassFilter(TextNode.class);
		NodeFilter linkFilter = new NodeClassFilter(LinkTag.class);
		// 暂时不处理 meta
		// NodeFilter metaFilter = new NodeClassFilter(MetaTag.class);
		OrFilter lastFilter = new OrFilter();
		lastFilter.setPredicates(new NodeFilter[] { textFilter, linkFilter });
		nodeList = myParser.parse(lastFilter);
		Node[] nodes = nodeList.toNodeArray();
		for (int i = 0; i < nodes.length; i++) {
			Node anode = (Node) nodes[i];
			String line = "";
			if (anode instanceof TextNode) {
				TextNode textnode = (TextNode) anode;
				// line = textnode.toPlainTextString().trim();
				line = textnode.getText();
			} else if (anode instanceof LinkTag) {
				LinkTag linknode = (LinkTag) anode;
				line = linknode.getLink();
				// @todo 过滤jsp标签:可以自己实现这个函数
				// line = StringFunc.replace(line, "<%.*%>", "");
			} else if (anode instanceof AppletTag) {
				AppletTag appletnode = (AppletTag) anode;
				line = appletnode.getAppletClass() + " "
						+ appletnode.getArchive();
			} else if (anode instanceof ImageTag) {
				ImageTag imagenode = (ImageTag) anode;
				line = imagenode.getImageURL();
			}
			if (isTrimEmpty(line))
				continue;
			sb.append(line);
		}
		return sb.toString();
	}
	/**
	 * 去掉左右空格后字符串是否为空
	 * 
	 * @param astr
	 *            String
	 * @return boolean
	 */
	private static boolean isTrimEmpty(String astr) {
		if ((null == astr) || (astr.length() == 0)) {
			return true;
		}
		if (isBlank(astr.trim())) {
			return true;
		}
		return false;
	}

	/**
	 * 字符串是否为空:null或者长度为0.
	 * 
	 * @param astr
	 *            源字符串.
	 * @return boolean
	 */
	private static boolean isBlank(String astr) {
		if ((null == astr) || (astr.length() == 0)) {
			return true;
		} else {
			return false;
		}
	}
}
