package com.taihua.deepsearch.entity;

/**
 * Document entity
 *
 * @author lybugproducer
 * @since 2025/8/18 18:00
 */
public class Document {
    private String content;
    private String title;
    private String url;
    
    public Document(String content, String title, String url) {
        this.content = content;
        this.title = title;
        this.url = url;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public String convertToHTML() {
        return "<div>\n" +
               "  <p>文档标题:" + this.title + "</p>\n" +
               "  <p>文档链接:" + this.url + "</p>\n" +
               "  <p>文档内容:" + this.content + "</p>\n" +
               "</div>";
    }
}