package com.worldline.wcs.base.enums;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * 兼容旧系统 ListEnum.xml 的轻量枚举加载器。
 * 当前先支持旧配置里最常用的 sql/manual/ResourceManual 三种定义。
 */
@Component
public class EnumLoader {

    static final String RESOURCE_PATTERN = "classpath*:enums/*.xml";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final Map<String, EnumDefinition> definitions;
    private final ConcurrentMap<String, EnumData> cache = new ConcurrentHashMap<>();

    @Autowired
    public EnumLoader(NamedParameterJdbcTemplate jdbcTemplate) {
        this(jdbcTemplate, new PathMatchingResourcePatternResolver());
    }

    EnumLoader(NamedParameterJdbcTemplate jdbcTemplate, ResourcePatternResolver resourcePatternResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.definitions = Collections.unmodifiableMap(loadDefinitions(resourcePatternResolver));
    }

    public EnumData loadByName(String name) {
        return loadByName(null, name);
    }

    /**
     * 为兼容旧系统接口保留 type 参数；新系统当前按枚举名解析，不再依赖调用方传入的类型。
     */
    public EnumData loadByName(String type, String name) {
        String normalizedName = normalizeName(name);
        EnumDefinition definition = definitions.get(normalizedName);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown enum name: " + normalizedName);
        }
        if (!definition.cacheable()) {
            return resolve(definition);
        }
        return cache.computeIfAbsent(normalizedName, key -> resolve(definition));
    }

    public void removeCache(String name) {
        cache.remove(normalizeName(name));
    }

    public List<String> registeredNames() {
        return List.copyOf(definitions.keySet());
    }

    private EnumData resolve(EnumDefinition definition) {
        if ("sql".equals(definition.type())) {
            List<EnumEntry> entries = jdbcTemplate.queryForList(definition.sql(), new MapSqlParameterSource()).stream()
                    .map(row -> new EnumEntry(findValue(row, "id"), findValue(row, "value")))
                    .toList();
            return new EnumData(definition.name(), entries);
        }
        return new EnumData(definition.name(), definition.items());
    }

    private static String findValue(Map<String, Object> row, String expectedKey) {
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (expectedKey.equalsIgnoreCase(entry.getKey())) {
                Object value = entry.getValue();
                return value == null ? null : String.valueOf(value);
            }
        }
        return null;
    }

    private static Map<String, EnumDefinition> loadDefinitions(ResourcePatternResolver resourcePatternResolver) {
        Map<String, EnumDefinition> definitions = new LinkedHashMap<>();
        try {
            for (Resource resource : resourcePatternResolver.getResources(RESOURCE_PATTERN)) {
                parseResource(resource, definitions);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load enum definitions", ex);
        }
        return definitions;
    }

    private static void parseResource(Resource resource, Map<String, EnumDefinition> definitions) {
        try (InputStream inputStream = resource.getInputStream()) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document document = factory.newDocumentBuilder().parse(inputStream);
            NodeList enumNodes = document.getElementsByTagName("enum");
            for (int i = 0; i < enumNodes.getLength(); i++) {
                Node node = enumNodes.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) {
                    continue;
                }
                Element enumElement = (Element) node;
                String name = normalizeName(text(enumElement, "name"));
                if (name == null) {
                    continue;
                }
                String type = normalizeType(text(enumElement, "type"));
                boolean cacheable = parseCacheable(enumElement.getAttribute("cacheable"));
                String sql = text(enumElement, "sql");
                List<EnumEntry> items = parseItems(enumElement);
                definitions.put(name, new EnumDefinition(name, type, cacheable, blankToNull(sql), List.copyOf(items)));
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse enum resource " + resource.getDescription(), ex);
        }
    }

    private static List<EnumEntry> parseItems(Element enumElement) {
        Element dataElement = firstChild(enumElement, "data");
        if (dataElement == null) {
            return List.of();
        }
        NodeList itemNodes = dataElement.getElementsByTagName("item");
        List<EnumEntry> items = new ArrayList<>(itemNodes.getLength());
        for (int i = 0; i < itemNodes.getLength(); i++) {
            Node itemNode = itemNodes.item(i);
            if (itemNode.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element item = (Element) itemNode;
            items.add(new EnumEntry(blankToNull(item.getAttribute("id")), blankToNull(item.getAttribute("value"))));
        }
        return items;
    }

    private static Element firstChild(Element element, String tagName) {
        NodeList nodes = element.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return null;
        }
        Node node = nodes.item(0);
        if (!(node instanceof Element)) {
            return null;
        }
        return (Element) node;
    }

    private static String text(Element parent, String tagName) {
        Element child = firstChild(parent, tagName);
        return child == null ? null : blankToNull(child.getTextContent());
    }

    private static boolean parseCacheable(String raw) {
        if (!StringUtils.hasText(raw)) {
            return true;
        }
        return Boolean.parseBoolean(raw.trim());
    }

    private static String normalizeType(String type) {
        String normalized = blankToNull(type);
        if (normalized == null) {
            return "manual";
        }
        return normalized.toLowerCase(Locale.ROOT);
    }

    private static String normalizeName(String name) {
        String normalized = blankToNull(name);
        if (normalized == null) {
            throw new IllegalArgumentException("enumName is empty");
        }
        return normalized;
    }

    private static String blankToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private record EnumDefinition(
            String name,
            String type,
            boolean cacheable,
            String sql,
            List<EnumEntry> items) {
    }

    public record EnumEntry(String id, String value) {
    }

    public static final class EnumData {

        private final String name;
        private final List<EnumEntry> data;
        private final Map<String, String> dataMap;

        EnumData(String name, List<EnumEntry> data) {
            this.name = name;
            this.data = List.copyOf(data);
            LinkedHashMap<String, String> values = new LinkedHashMap<>();
            for (EnumEntry entry : data) {
                values.put(entry.id(), entry.value());
            }
            this.dataMap = Collections.unmodifiableMap(values);
        }

        public String getName() {
            return name;
        }

        public List<EnumEntry> getData() {
            return data;
        }

        public Map<String, String> getDataMap() {
            return dataMap;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof EnumData)) {
                return false;
            }
            EnumData that = (EnumData) other;
            return Objects.equals(name, that.name) && Objects.equals(data, that.data);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, data);
        }
    }
}
