package io.github.hyfsy.frame.examples.service.rest;

import lombok.Data;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/send/mock")
public class MockApi {

    @Resource
    private MockService mockService;

    @GetMapping
    public Response get() {
        return mockService.get(1);
    }

    @Data
    public static class Response {
        private int id;
        private String name;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static interface MockService {
        Response get(Integer id);
    }

    @Service
    public static class MockServiceImpl implements MockService {

        @Override
        public Response get(Integer id) {
            Response response = new Response();
            response.setId(id);
            response.setName(String.valueOf(id));
            return response;
        }
    }
}
