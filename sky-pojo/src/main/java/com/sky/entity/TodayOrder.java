package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodayOrder implements Serializable {

    private Integer todayOrder;

    private Integer todayValidOrder;

    private Integer status;

}
