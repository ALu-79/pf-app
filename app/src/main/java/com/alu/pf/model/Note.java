package com.alu.pf.model;

/**
 * 便签实体类
 * @Autor ALu
 */
public class Note {
    private long id;
    private int userId;
    private String title;
    private String content;
    private String createdTime;
    
    public Note() {
    }
    
    public Note(long id, int userId, String title, String content, String createdTime) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.createdTime = createdTime;
    }
    
    public Note(int userId, String title, String content, String createdTime) {
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.createdTime = createdTime;
    }
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getCreatedTime() {
        return createdTime;
    }
    
    public void setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
    }
    
    public String getFormattedDate() {
        if (createdTime == null || createdTime.isEmpty()) {
            return "";
        }
        
        return createdTime.substring(0, 10).replace("-", "/");
    }
    
    public String getFormattedTime() {
        if (createdTime == null || createdTime.isEmpty()) {
            return "";
        }
        
        return createdTime.substring(11, 16);
    }
}
