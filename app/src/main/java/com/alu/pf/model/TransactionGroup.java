package com.alu.pf.model;

import java.util.List;

/**
 * 交易分组数据实体类
 * @Autor ALu
 */
public class TransactionGroup {
    public static final int TYPE_DATE_HEADER = 0;
    public static final int TYPE_TRANSACTION = 1;
    
    private int itemType;
    private String date;
    private String weekDay;
    private double dailyIncome;
    private double dailyExpense;
    private List<AccountRecord> transactions;
    private AccountRecord transaction;
    
    public TransactionGroup(String date, String weekDay, double dailyIncome, double dailyExpense, List<AccountRecord> transactions) {
        this.itemType = TYPE_DATE_HEADER;
        this.date = date;
        this.weekDay = weekDay;
        this.dailyIncome = dailyIncome;
        this.dailyExpense = dailyExpense;
        this.transactions = transactions;
    }
    
    public TransactionGroup(AccountRecord transaction) {
        this.itemType = TYPE_TRANSACTION;
        this.transaction = transaction;
    }
    
    public int getItemType() {
        return itemType;
    }
    
    public String getDate() {
        return date;
    }
    
    public String getWeekDay() {
        return weekDay;
    }
    
    public double getDailyIncome() {
        return dailyIncome;
    }
    
    public double getDailyExpense() {
        return dailyExpense;
    }
    
    public List<AccountRecord> getTransactions() {
        return transactions;
    }
    
    public AccountRecord getTransaction() {
        return transaction;
    }
}
