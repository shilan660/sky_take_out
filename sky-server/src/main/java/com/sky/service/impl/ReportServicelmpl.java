package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServicelmpl implements ReportService {
    private final ReportMapper reportMapper;
    private final WorkspaceService workspaceService;

    //    营业额统计
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {
        TurnoverReportVO turnoverReportVO = new TurnoverReportVO();
        List<LocalDate> dateList = new ArrayList<>();
        List<String> turnoverList = new ArrayList<>();
//        dateList.add(begin);
        while (!(begin.isAfter(end))) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }
//        计算当天营业额
        for (int i = 0; i < dateList.size(); i++) {
            LocalDate date = dateList.get(i);
//            dateList.set(i,String.valueOf(date));
//            TODO 实现一下这个方法
            ReportTurnoverVO reportTurnoverVO = new ReportTurnoverVO();
            reportTurnoverVO.setDate(date);
            reportTurnoverVO.setStatus(Orders.COMPLETED);
            Double turnover = reportMapper.getNowTurnover(reportTurnoverVO);
            turnoverList.add(i, turnover.toString());
        }
        String date = dateList.stream()
                .map(LocalDate::toString)
                .collect(Collectors.joining(","));
        turnoverReportVO.setTurnoverList(String.join(",", turnoverList));
        turnoverReportVO.setDateList(date);

        return turnoverReportVO;
    }

    //    用户统计
    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        UserReportVO userReportVO = new UserReportVO();
        List<LocalDate> dateList = new ArrayList<>();
        List<String> totalUserList = new ArrayList<>();
        List<String> newUserList = new ArrayList<>();

        while (!(begin.isAfter(end))) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }
//        先获取用户总量
//        TODO 这里可以换成动态sql,这样就不需要维护总用户数量了,直接用一个map存放
        Integer totalUser = 0;
        for (int i = 0; i < dateList.size(); i++) {
            LocalDate date = dateList.get(i);
//            获取当天增加用户数量
            Map<String, Object> map = new HashMap<>();
            map.put("begin", date.atStartOfDay());
            map.put("end", date.plusDays(1).atStartOfDay());
            Integer newUser = reportMapper.getNewUser(map);
            totalUser += newUser;
            totalUserList.add(i, totalUser.toString());
            newUserList.add(i, newUser.toString());
        }
        userReportVO.setDateList(
                dateList.stream()
                        .map(LocalDate::toString)
                        .collect(Collectors.joining(","))
        );
        userReportVO.setTotalUserList(
                totalUserList.stream()
                        .collect(Collectors.joining(","))
        );
        userReportVO.setNewUserList(
                newUserList.stream()
                        .collect(Collectors.joining(","))
        );
        return userReportVO;

    }

    //    订单统计
    @Override
    public OrderReportVO orderStatistics(LocalDate begin, LocalDate end) {

//        TODO 需要优化为在sql中count
        OrderReportVO orderReportVO = new OrderReportVO();
        List<LocalDate> dateList = new ArrayList<>();
        List<Orders> orderDayList = new ArrayList<>();
        List<String> orderCountList = new ArrayList<>();
        List<String> validOrderCountList = new ArrayList<>();
        Integer totalOrderCount = 0;
        Integer validOrderCount = 0;
        Double orderCompletionRate = 0.0;


        while (!(begin.isAfter(end))) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }
        for (int i = 0; i < dateList.size(); i++) {
            LocalDate date = dateList.get(i);
//            直接用sql获取当天订单数和有效订单数
            Map<String, Object> map = new HashMap<>();
            map.put("begin", date.atStartOfDay());
            map.put("end", date.plusDays(1).atStartOfDay());
            Integer todayOrder = reportMapper.getTodayAllOrder(map);
            Integer todayValidOrder = reportMapper.getTodayValidOrder(map);
//            计算订单总数
            totalOrderCount += todayOrder;
            validOrderCount += todayValidOrder;
            orderCountList.add(todayOrder.toString());
            validOrderCountList.add(todayValidOrder.toString());
        }
//            计算订单完成率
        if (totalOrderCount == 0) {
            orderCompletionRate = 0.0;
        } else {
            orderCompletionRate = (double) validOrderCount / totalOrderCount;
        }

        orderReportVO.setDateList(
                dateList.stream()
                        .map(LocalDate::toString)
                        .collect(Collectors.joining(","))
        );
        orderReportVO.setOrderCountList(
                orderCountList.stream()
                        .collect(Collectors.joining(","))
        );
        orderReportVO.setValidOrderCountList(
                validOrderCountList.stream()
                        .collect(Collectors.joining(","))
        );
        orderReportVO.setTotalOrderCount(totalOrderCount);
        orderReportVO.setValidOrderCount(validOrderCount);
        orderReportVO.setOrderCompletionRate(orderCompletionRate);

        return orderReportVO;
    }

    //    销量排名Top10
    @Override
    public SalesTop10ReportVO salesStatistics(LocalDate begin, LocalDate end) {
        SalesTop10ReportVO salesTop10ReportVO = new SalesTop10ReportVO();
        List<LocalDate> dateList = new ArrayList<>();
        List<String> nameList = new ArrayList<>();
        List<String> numberList = new ArrayList<>();
        Map<String, Integer> salesMap = new HashMap<>();
        while (!(begin.isAfter(end))) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }
        for (int i = 0; i < dateList.size(); i++) {
            LocalDate date = dateList.get(i);
//            查询当天所有商品的销量
//            先记录所有商品的销量,遍历完成之后再取出销量前十
            Map<String, Object> map_temp = new HashMap<>();
            map_temp.put("begin", date.atStartOfDay());
            map_temp.put("end", date.plusDays(1).atStartOfDay());
            List<Map<String, Object>> salesTop10ReportVO_temp = reportMapper.getSales(map_temp);
            salesTop10ReportVO_temp.forEach((map) -> {
                String name = (String) map.get("name");
                Integer number = ((Number) map.get("number")).intValue();
                if (!salesMap.containsKey(name)) {
                    salesMap.put(name, number);
                } else {
                    salesMap.put(name, salesMap.get(name) + number);
                }
            });
        }
        //取出销量前十
        List<Map.Entry<String, Integer>> salesMapTop10 = salesMap.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        for (Map.Entry<String, Integer> entry : salesMapTop10) {
            nameList.add(entry.getKey());
            numberList.add(entry.getValue().toString());
        }
        salesTop10ReportVO.setNameList(
                nameList.stream()
                        .collect(Collectors.joining(","))
        );
        salesTop10ReportVO.setNumberList(
                numberList.stream()
                        .collect(Collectors.joining(","))
        );
        return salesTop10ReportVO;
    }

    //    获取营业数据报表
    @Override
    public void exportBusinessData(HttpServletResponse response) {
        try {
            LocalDateTime begin = LocalDateTime.now().minusDays(30);
            LocalDateTime end = LocalDateTime.now();
            BusinessDataVO businessDataVO = workspaceService.getBusinessData(
                    begin,
                    end
            );
            InputStream inputStream = this.getClass().getClassLoader()
                    .getResourceAsStream("template/运营数据报表模板.xlsx");

            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            // 填充数据
//            第四行
            Row row_4 = sheet.getRow(3);
            Cell cell_4_2 = row_4.getCell(2);
            cell_4_2.setCellValue(businessDataVO.getTurnover());
            Cell cell_4_4 = row_4.getCell(4);
            cell_4_4.setCellValue(businessDataVO.getOrderCompletionRate());
            Cell cell_4_6 = row_4.getCell(6);
            cell_4_6.setCellValue(businessDataVO.getNewUsers());
            Row row_5 = sheet.getRow(4);
            Cell cell_5_2 = row_5.getCell(2);
            cell_5_2.setCellValue(businessDataVO.getValidOrderCount());
            Cell cell_5_4 = row_5.getCell(4);
            cell_5_4.setCellValue(businessDataVO.getUnitPrice());

            List<LocalDate> dateList = new ArrayList<>();
            while (!(begin.isAfter(end))) {
                dateList.add(begin.toLocalDate());
                begin = begin.plusDays(1);
            }
            for (int i = 0; i < dateList.size(); i++) {
                LocalDate date = dateList.get(i);
                BusinessDataVO businessDataVO_temp = workspaceService.getBusinessData(
                        date.atStartOfDay(),
                        date.plusDays(1).atStartOfDay()
                );
//                获取行

                Row row = sheet.getRow(7 + i);
                if (row == null) {
                    row = sheet.createRow(7 + i);
                }
                Cell cell = row.getCell(1);
                if (cell == null) {
                    cell = row.createCell(1);
                }
                cell.setCellValue(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                cell = row.getCell(2);
                if (cell == null) {
                    cell = row.createCell(2);
                }
                cell.setCellValue(businessDataVO_temp.getTurnover());
                cell = row.getCell(3);
                if (cell == null) {
                    cell = row.createCell(3);
                }

                cell.setCellValue(businessDataVO_temp.getValidOrderCount());
                cell = row.getCell(4);
                if (cell == null) {
                    cell = row.createCell(4);
                }
                cell.setCellValue(businessDataVO_temp.getOrderCompletionRate());
                cell = row.getCell(5);
                if (cell == null) {
                    cell = row.createCell(5);
                }
                cell.setCellValue(businessDataVO_temp.getUnitPrice());
                cell = row.getCell(6);
                if (cell == null) {
                    cell = row.createCell(6);
                }
                cell.setCellValue(businessDataVO_temp.getNewUsers());
            }
            ServletOutputStream outputStream = response.getOutputStream();

            workbook.write(outputStream);

            outputStream.flush();
            workbook.close();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

    }
}
