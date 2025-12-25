package com.alu.pf.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.util.Log;
import androidx.core.content.FileProvider;

import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.model.AccountRecord;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Excel数据导出工具类
 * 用于将收入和支出数据导出为CSV格式文件
 * 支持按日期范围导出数据并提供文件管理器定位功能
 * @Autor ALu
 */
public class ExcelExporter {
    
    private static final String TAG = "ExcelExporter";
    private static final String EXPORT_DIR = "PersonalFinance";
    
    /**
     * 导出收入数据到Excel
     * @param context 上下文
     * @param startDate 开始日期 (yyyy-MM-dd)
     * @param endDate 结束日期 (yyyy-MM-dd)
     * @param userId 用户ID
     * @return 导出文件路径，失败返回null
     */
    public static String exportIncomeData(Context context, String startDate, String endDate, int userId) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        List<AccountRecord> incomeRecords = dbHelper.getIncomeRecordsByDateRange(startDate, endDate, userId);
        
        if (incomeRecords.isEmpty()) {
            return null;
        }
        
        return exportToExcel(context, incomeRecords, "收入数据", startDate, endDate);
    }
    
    /**
     * 导出支出数据到Excel
     * @param context 上下文
     * @param startDate 开始日期 (yyyy-MM-dd)
     * @param endDate 结束日期 (yyyy-MM-dd)
     * @param userId 用户ID
     * @return 导出文件路径，失败返回null
     */
    public static String exportExpenseData(Context context, String startDate, String endDate, int userId) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        List<AccountRecord> expenseRecords = dbHelper.getExpenseRecordsByDateRange(startDate, endDate, userId);
        
        if (expenseRecords.isEmpty()) {
            return null;
        }
        
        return exportToExcel(context, expenseRecords, "支出数据", startDate, endDate);
    }
    
    /**
     * 将数据导出到Excel文件
     * @param context 上下文
     * @param records 账户记录列表
     * @param dataType 数据类型（收入/支出）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 导出文件路径，失败返回null
     */
    private static String exportToExcel(Context context, List<AccountRecord> records, String dataType, String startDate, String endDate) {
        File exportDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), EXPORT_DIR);
        if (!exportDir.exists() && !exportDir.mkdirs()) {
            Log.e(TAG, "无法创建导出目录");
            return null;
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
        String fileName = dataType + "_" + startDate + "_" + endDate + "_" + sdf.format(new Date()) + ".csv";
        File file = new File(exportDir, fileName);
        
        try {
            FileOutputStream fos = new FileOutputStream(file);
            
            String header = "序号,类别名称,金额,日期,备注\n";
            fos.write(header.getBytes("UTF-8"));
            
            for (int i = 0; i < records.size(); i++) {
                AccountRecord record = records.get(i);
                String line = String.format(Locale.getDefault(), "%d,%s,%.2f,%s,%s\n",
                        i + 1,
                        record.getCategory(),
                        record.getAmount(),
                        record.getDate(),
                        record.getRemark() != null ? record.getRemark() : "");
                fos.write(line.getBytes("UTF-8"));
            }
            
            fos.close();
            Log.d(TAG, "数据导出成功: " + file.getAbsolutePath());
            return file.getAbsolutePath();
            
        } catch (IOException e) {
            Log.e(TAG, "导出数据失败", e);
            return null;
        }
    }
    
    /**
     * 打开文件管理器并定位到导出文件
     * @param context 上下文
     * @param filePath 文件路径
     * @return 是否成功打开文件管理器
     */
    public static boolean openFileLocation(Context context, String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                Log.e(TAG, "文件不存在: " + filePath);
                return false;
            }
            
            File directory = file.getParentFile();
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", directory);
                
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, "resource/folder");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Intent fileIntent = new Intent(Intent.ACTION_VIEW);
                    Uri fileUri = FileProvider.getUriForFile(context, 
                        context.getPackageName() + ".fileprovider", file);
                    fileIntent.setDataAndType(fileUri, "text/csv");
                    fileIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    fileIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    fileIntent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, uri);
                    
                    context.startActivity(fileIntent);
                } else {
                    context.startActivity(intent);
                }
            } else {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                Uri uri = Uri.fromFile(directory);
                intent.setDataAndType(uri, "resource/folder");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
            
            return true;
        } catch (Exception e) {
            Log.e(TAG, "打开文件管理器失败", e);
            return false;
        }
    }
    
    /**
     * 获取导出目录的路径，用于显示给用户
     * @return 导出目录的路径
     */
    public static String getExportDirectoryPath() {
        File exportDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), EXPORT_DIR);
        return exportDir.getAbsolutePath();
    }
}