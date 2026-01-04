package com.apigateway.service;

import com.apigateway.dto.OrderDTO;
import com.apigateway.model.Order;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public byte[] exportOrdersToExcel(List<OrderDTO> orders) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh sách đơn hàng");

            // Tạo style cho header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Tạo header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "Mã đơn hàng", "Máy", "Trạng thái", "Thanh toán", 
                "Tổng tiền", "Phương thức TT", "Khách hàng", "SĐT", 
                "Ngày tạo", "Ngày hoàn thành"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Tạo data rows
            int rowNum = 1;
            for (OrderDTO order : orders) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(order.getOrderCode());
                row.createCell(1).setCellValue(order.getMachine() != null ? order.getMachine().getName() : "");
                row.createCell(2).setCellValue(order.getOrderStatus() != null ? order.getOrderStatus().getDisplayName() : "");
                row.createCell(3).setCellValue(order.getPaymentStatus() != null ? order.getPaymentStatus().getDisplayName() : "");
                row.createCell(4).setCellValue(order.getTotalAmount() != null ? order.getTotalAmount() : 0.0);
                row.createCell(5).setCellValue(order.getPaymentMethod() != null ? order.getPaymentMethod() : "");
                row.createCell(6).setCellValue(order.getCustomerName() != null ? order.getCustomerName() : "");
                row.createCell(7).setCellValue(order.getCustomerPhone() != null ? order.getCustomerPhone() : "");
                row.createCell(8).setCellValue(order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FORMATTER) : "");
                row.createCell(9).setCellValue(order.getCompletedAt() != null ? order.getCompletedAt().format(DATE_FORMATTER) : "");
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] exportOrdersToCSV(List<OrderDTO> orders) throws IOException {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("Mã đơn hàng,Máy,Trạng thái,Thanh toán,Tổng tiền,Phương thức TT,Khách hàng,SĐT,Ngày tạo,Ngày hoàn thành\n");
        
        // Data rows
        for (OrderDTO order : orders) {
            csv.append(escapeCSV(order.getOrderCode())).append(",");
            csv.append(escapeCSV(order.getMachine() != null ? order.getMachine().getName() : "")).append(",");
            csv.append(escapeCSV(order.getOrderStatus() != null ? order.getOrderStatus().getDisplayName() : "")).append(",");
            csv.append(escapeCSV(order.getPaymentStatus() != null ? order.getPaymentStatus().getDisplayName() : "")).append(",");
            csv.append(order.getTotalAmount() != null ? order.getTotalAmount() : 0.0).append(",");
            csv.append(escapeCSV(order.getPaymentMethod() != null ? order.getPaymentMethod() : "")).append(",");
            csv.append(escapeCSV(order.getCustomerName() != null ? order.getCustomerName() : "")).append(",");
            csv.append(escapeCSV(order.getCustomerPhone() != null ? order.getCustomerPhone() : "")).append(",");
            csv.append(escapeCSV(order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FORMATTER) : "")).append(",");
            csv.append(escapeCSV(order.getCompletedAt() != null ? order.getCompletedAt().format(DATE_FORMATTER) : "")).append("\n");
        }
        
        return csv.toString().getBytes("UTF-8");
    }

    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}


