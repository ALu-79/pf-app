package com.alu.pf.model;

import java.util.Date;

/**
 * 记账(支出/收入)实体类
 * @Autor ALu
 */
public class AccountRecord {
    private long id;
    private String category;
    private double amount;
    private boolean isExpense;
    private Date createTime;
    private Date updateTime;
    private String remark;
    private String date;
    private int userId;

    public AccountRecord() {
        this.createTime = new Date();
        this.updateTime = new Date();
    }
    
    public AccountRecord(String category, double amount, boolean isExpense) {
        this.category = category;
        this.amount = amount;
        this.isExpense = isExpense;
        this.createTime = new Date();
        this.updateTime = new Date();
    }
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public boolean isExpense() {
        return isExpense;
    }
    
    public void setExpense(boolean expense) {
        isExpense = expense;
    }
    
    /**
     * 0-收入，1-支出
     */
    public int getType() {
        return isExpense ? 1 : 0;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    public Date getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
    
    public String getRemark() {
        return remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
}
