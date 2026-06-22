package com.sky.service.impl;

import com.sky.mapper.OrderMapper;
import com.sky.mapper.ReportMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = new ArrayList<>();

        dates.add(begin);

        LocalDate now = begin;
        while (!now.equals(end)) {
            now = now.plusDays(1);
            dates.add(now);
        }

        List<Double> turnovers = new ArrayList<>();
        for (LocalDate date : dates) {
            //根据date查询营业额
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Double turnover = orderMapper.getAmountByDay(beginTime, endTime);
            if (turnover == null) {
                turnover = 0.0;
            }
            turnovers.add(turnover);
        }

        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(dates, ","))
                .turnoverList(StringUtils.join(turnovers, ","))
                .build();
    }

    /**
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = new ArrayList<>();

        dates.add(begin);

        LocalDate now = begin;
        while (!now.equals(end)) {
            now = now.plusDays(1);
            dates.add(now);
        }

        List<Integer> totalUserList = new ArrayList<>();
        List<Integer> newUserList = new ArrayList<>();

        LocalDateTime time = LocalDateTime.of(begin.minusDays(1), LocalTime.MAX);
        totalUserList.add(userMapper.getByEndTime(time));

        for (LocalDate date : dates) {
            //查询所有这一天包括之前的日期
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Integer sumUser = userMapper.getByEndTime(endTime);
            Integer addUser = totalUserList.get(totalUserList.size() - 1);
            if (sumUser == null) {
                sumUser = 0;
            }
            if (addUser == null) {
                addUser = 0;
            }
            addUser = sumUser - addUser;
            totalUserList.add(sumUser);
            newUserList.add(addUser);
        }

        totalUserList.remove(0);

        return UserReportVO.builder()
                .dateList(StringUtils.join(dates, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .newUserList(StringUtils.join(newUserList, ","))
                .build();
    }
}
