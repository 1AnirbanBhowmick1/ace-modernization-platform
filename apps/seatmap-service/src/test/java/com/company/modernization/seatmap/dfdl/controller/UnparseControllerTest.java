package com.company.modernization.seatmap.dfdl.controller;

import com.company.modernization.seatmap.dfdl.exception.DfdlExceptionHandler;
import com.company.modernization.seatmap.dfdl.service.SeatMapUnparseService;
import com.company.modernization.seatmap.dfdl.util.EdifactCodec;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UnparseController.class)
@Import(DfdlExceptionHandler.class)
class UnparseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeatMapUnparseService seatMapUnparseService;

    @Test
    void unparse_returnsEdifactJson() throws Exception {
        String edifact = "UNB+IATB:1+SENDER+RECEIVER+260722:1200+1'";
        byte[] binary = EdifactCodec.toBinary(edifact);
        when(seatMapUnparseService.unparseSeatMapResponse(any(JsonNode.class))).thenReturn(binary);

        String body = """
                {"flightInfo":{"marketingFlightNumber":1275},"cabins":[]}
                """;

        mockMvc.perform(post("/api/v1/dfdl/unparse")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.edifact").value(edifact))
                .andExpect(jsonPath("$.binaryEncoding").value("IBM037"))
                .andExpect(jsonPath("$.binaryEncodingName").value("EBCDIC"))
                .andExpect(jsonPath("$.binaryBase64").exists());
    }
}
