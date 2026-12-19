package com.portfolio.kg.common;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Accessors(chain = true)
@Data
public class BasePage<T> implements Serializable {

    private int page;

    private int size;

    private int total;

    private List<T> rows;

}
