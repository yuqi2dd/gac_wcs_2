package com.worldline.wcs.web.system.base.dto;

import java.util.ArrayList;
import java.util.List;

public class MenuItemDto {
    private String id;
    private String name;
    private String nameFallback;
    private String url;
    private String icon;
    private String soft;
    private List<MenuItemDto> subMenus = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNameFallback() { return nameFallback; }
    public void setNameFallback(String nameFallback) { this.nameFallback = nameFallback; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getSoft() { return soft; }
    public void setSoft(String soft) { this.soft = soft; }
    public List<MenuItemDto> getSubMenus() { return subMenus; }
    public void setSubMenus(List<MenuItemDto> subMenus) { this.subMenus = subMenus; }
}
