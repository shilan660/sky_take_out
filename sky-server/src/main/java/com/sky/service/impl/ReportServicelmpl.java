package com.sky.service.impl;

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
        LocalDate begin_tem = begin;
        while (!(begin_tem.isAfter(end))) {
            dateList.add(begin_tem);
            begin_tem = begin_tem.plusDays(1);
        }
//        计算当天营业额
//        TODO 换成单次查询
//        for (int i = 0; i < dateList.size(); i++) {
//            LocalDate date = dateList.get(i);
//            ReportTurnoverVO reportTurnoverVO = new ReportTurnoverVO();
//            reportTurnoverVO.setDate(date);
//            reportTurnoverVO.setStatus(Orders.COMPLETED);
//            Double turnover = reportMapper.getNowTurnover(reportTurnoverVO);
//            turnoverList.add(turnover.toString());
//        }

        List<Double> turnoverList = reportMapper.getTurnover(dateList);

        turnoverReportVO.setTurnoverList(
                turnoverList.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(","))
        );
        turnoverReportVO.setDateList(dateList.stream()
                .map(LocalDate::toString)
                .collect(Collectors.joining(",")));

        return turnoverReportVO;
    }

//    用户统计
    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        UserReportVO userReportVO = new UserReportVO();
        List<LocalDate> dateList = new ArrayList<>();
        List<String> totalUserList = new ArrayList<>();

        LocalDate begin_tem = begin;
        while (!(begin_tem.isAfter(end))) {
            dateList.add(begin_tem);
            begin_tem = begin_tem.plusDays(1);
        }
//        先获取用户总量

//        TODO 换成单次查询 , 获取每天新增用户
        Integer totalUser = reportMapper.getTotalUser(begin);
        List<Integer> newUserList = reportMapper.getUserNum(dateList);
        for (Integer i : newUserList) {
            totalUser += i;
            totalUserList.add(totalUser.toString());
        }

        userReportVO.setDateList(
                dateList.stream()
                        .map(LocalDate::toString)
                        .collect(Collectors.joining(","))
        );
        userReportVO.setTotalUserList(
                String.join(",", totalUserList)
        );
        userReportVO.setNewUserList(
                newUserList.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","))
        );
        return userReportVO;

    }

    //    订单统计
    @Override
    public OrderReportVO orderStatistics(LocalDate begin, LocalDate end) {
        OrderReportVO orderReportVO = new OrderReportVO();
        List<LocalDate> dateList = new ArrayList<>();
        List<String> orderCountList = new ArrayList<>();
        List<String> validOrderCountList = new ArrayList<>();
//        获取订单总数
        Integer totalOrderCount = 0;
        Integer validOrderCount = 0;
        Double orderCompletionRate = 0.0;

        LocalDate beginDay = begin;
        while (!(beginDay.isAfter(end))) {
            dateList.add(beginDay);
            beginDay = beginDay.plusDays(1);
        }
        List<OrderCheckVO> orderCheckVOList = reportMapper.getOrderNumList(
                dateList
        );
        for (int i = 0; i < orderCheckVOList.size(); i++) {
            OrderCheckVO orderCheckVO = orderCheckVOList.get(i);
            Integer orderNum = orderCheckVO.getOrderNum();
            Integer validOrderNum = orderCheckVO.getValidOrderNum();
            orderCountList.add(orderNum.toString());
            validOrderCountList.add(validOrderNum.toString());
            totalOrderCount += orderNum;
            validOrderCount += validOrderNum;
        }

//            计算订单完成率
        if (totalOrderCount == 0) {
            orderCompletionRate = 0.0;
        } else {
            orderCompletionRate = (double) validOrderCount / totalOrderCount;
        }

        return orderReportVO.builder()
                .dateList(dateList.stream()
                        .map(LocalDate::toString)
                        .collect(Collectors.joining(","))
                )
                .orderCountList(orderCountList.stream()
                        .collect(Collectors.joining(","))
                )
                .validOrderCountList(validOrderCountList.stream()
                        .collect(Collectors.joining(","))
                )
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    //    销量排名Top10
    @Override
    public SalesTop10ReportVO salesStatistics(LocalDate begin, LocalDate end) {
        SalesTop10ReportVO vo = new SalesTop10ReportVO();

        List<String> salesTop10Name = reportMapper.getSalesName(begin, end);
        if (salesTop10Name == null || salesTop10Name.isEmpty()) {
            vo.setNameList("");
            vo.setNumberList("");
            return vo;
        }

        List<SalesCheckVO> salesTop10Number = reportMapper.getSales(
                begin.atStartOfDay(),
                end.plusDays(1).atStartOfDay(),
                salesTop10Name
        );

        Map<String, Integer> salesMap = new HashMap<>();
        for (SalesCheckVO item : salesTop10Number) {
            salesMap.put(item.getName(), item.getNumber());
        }

        List<String> numberList = new ArrayList<>();
        for (String name : salesTop10Name) {
            numberList.add(String.valueOf(salesMap.getOrDefault(name, 0)));
        }

        vo.setNameList(String.join(",", salesTop10Name));
        vo.setNumberList(String.join(",", numberList));
        return vo;
    }

    @Override
    public void exportBusinessData(HttpServletResponse response) {
        LocalDateTime begin = LocalDateTime.now().minusDays(30);
        LocalDateTime end = LocalDateTime.now();

        try (
                InputStream inputStream = this.getClass().getClassLoader()
                        .getResourceAsStream("template/运营数据报表模板.xlsx");
                Workbook workbook = new XSSFWorkbook(inputStream);
                ServletOutputStream outputStream = response.getOutputStream()
        ) {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=%E8%BF%90%E8%90%A5%E6%95%B0%E6%8D%AE%E6%8A%A5%E8%A1%A8.xlsx");

            BusinessDataVO businessDataVO = workspaceService.getBusinessData(begin, end);

            Sheet sheet = workbook.getSheetAt(0);

            Row row4 = sheet.getRow(3);
            row4.getCell(2).setCellValue(businessDataVO.getTurnover());
            row4.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row4.getCell(6).setCellValue(businessDataVO.getNewUsers());

            Row row5 = sheet.getRow(4);
            row5.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row5.getCell(4).setCellValue(businessDataVO.getUnitPrice());

            List<LocalDate> dateList = new ArrayList<>();
            LocalDateTime temp = begin;
            while (!temp.isAfter(end)) {
                dateList.add(temp.toLocalDate());
                temp = temp.plusDays(1);
            }

            for (int i = 0; i < dateList.size(); i++) {
                LocalDate date = dateList.get(i);
                BusinessDataVO dailyData = workspaceService.getBusinessData(
                        date.atStartOfDay(),
                        date.plusDays(1).atStartOfDay()
                );

                Row row = sheet.getRow(7 + i);
                if (row == null) {
                    row = sheet.createRow(7 + i);
                }

                Cell cell = row.getCell(1);
                if (cell == null) cell = row.createCell(1);
                cell.setCellValue(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

                cell = row.getCell(2);
                if (cell == null) cell = row.createCell(2);
                cell.setCellValue(dailyData.getTurnover());

                cell = row.getCell(3);
                if (cell == null) cell = row.createCell(3);
                cell.setCellValue(dailyData.getValidOrderCount());

                cell = row.getCell(4);
                if (cell == null) cell = row.createCell(4);
                cell.setCellValue(dailyData.getOrderCompletionRate());

                cell = row.getCell(5);
                if (cell == null) cell = row.createCell(5);
                cell.setCellValue(dailyData.getUnitPrice());

                cell = row.getCell(6);
                if (cell == null) cell = row.createCell(6);
                cell.setCellValue(dailyData.getNewUsers());
            }

            workbook.write(outputStream);
            outputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
