package io.github.hyfsy.frame.examples.dubbo.api;

import lombok.Data;

import java.io.Serializable;

@Data
public class Response implements Serializable {
    private String id;
    private Long time;
}
