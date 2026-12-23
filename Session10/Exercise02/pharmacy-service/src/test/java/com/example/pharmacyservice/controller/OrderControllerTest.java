package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.exception.EventPublishException;
import com.example.pharmacyservice.producer.OrderProducer;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {
    @Autowired MockMvc mvc;
    @MockBean OrderProducer producer;

    @Test
    void kafkaFailureReturns503() throws Exception {
        when(producer.sendOrder(any())).thenReturn(CompletableFuture.failedFuture(
            new EventPublishException(new IllegalStateException("Kafka unavailable"))));
        var result = mvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"medicineId\":1,\"quantity\":2}"))
            .andExpect(request().asyncStarted()).andReturn();
        mvc.perform(asyncDispatch(result))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void invalidQuantityIsRejectedBeforePublishing() throws Exception {
        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                .content("{\"medicineId\":1,\"quantity\":0}"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(producer);
    }
}
