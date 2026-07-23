package com.company.modernization.seatmap.dfdl.controller;

import com.company.modernization.seatmap.dfdl.dto.ParseResponse;
import com.company.modernization.seatmap.dfdl.exception.DfdlParseException;
import com.company.modernization.seatmap.dfdl.exception.DfdlExceptionHandler;
import com.company.modernization.seatmap.dfdl.service.DaffodilParserService;
import com.company.modernization.seatmap.dfdl.service.DaffodilUnparserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ParserController.class)
@Import(DfdlExceptionHandler.class)
class ParserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DaffodilParserService parserService;

    @MockitoBean
    private DaffodilUnparserService unparserService;

    @Test
    void health_returnsUpWhenSchemaCompiled() throws Exception {
        when(parserService.isSchemaCompiled()).thenReturn(true);
        when(parserService.getSchemaFileName()).thenReturn("CYO_SMPREQ.xsd");
        when(unparserService.isSchemaCompiled()).thenReturn(true);
        when(unparserService.getSchemaFileName()).thenReturn("CYO_SMPRES.xsd");

        mockMvc.perform(get("/api/v1/dfdl/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.schemaCompiled").value(true))
                .andExpect(jsonPath("$.schema").value("CYO_SMPREQ.xsd"))
                .andExpect(jsonPath("$.responseSchemaCompiled").value(true))
                .andExpect(jsonPath("$.responseSchema").value("CYO_SMPRES.xsd"))
                .andExpect(jsonPath("$.binaryEncoding").value("IBM037"))
                .andExpect(jsonPath("$.binaryEncodingName").value("EBCDIC"));
    }

    @Test
    void health_returnsDownWhenSchemaNotCompiled() throws Exception {
        when(parserService.isSchemaCompiled()).thenReturn(false);
        when(parserService.getSchemaFileName()).thenReturn("CYO_SMPREQ.xsd");
        when(unparserService.isSchemaCompiled()).thenReturn(false);
        when(unparserService.getSchemaFileName()).thenReturn("CYO_SMPRES.xsd");

        mockMvc.perform(get("/api/v1/dfdl/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath("$.schemaCompiled").value(false));
    }

    @Test
    void parse_validUpload_returnsSuccessPayload() throws Exception {
        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("ChannelId", "4101");
        json.put("ChannelName", "1A");
        ParseResponse response = ParseResponse.ok("UNB+IATB:1'", "<SMPREQ/>", json, null);

        when(parserService.parse(any(byte[].class))).thenReturn(response);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "sample.bin",
                MediaType.APPLICATION_OCTET_STREAM_VALUE,
                new byte[] {0x00, 0x01, 0x02});

        mockMvc.perform(multipart("/api/v1/dfdl/parse").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.edifact").value("UNB+IATB:1'"))
                .andExpect(jsonPath("$.xml").exists())
                .andExpect(jsonPath("$.json.ChannelId").value("4101"));
    }

    @Test
    void parse_failure_returnsHttp400() throws Exception {
        when(parserService.parse(any(byte[].class)))
                .thenThrow(new DfdlParseException("DFDL parse failed. Diagnostics: ERROR: Truncated data"));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "bad.bin",
                MediaType.APPLICATION_OCTET_STREAM_VALUE,
                new byte[] {0x00});

        mockMvc.perform(multipart("/api/v1/dfdl/parse").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("parse failed")));
    }

    @Test
    void parseSample_delegatesToService() throws Exception {
        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("ChannelId", "4101");
        when(parserService.parseSampleFile(eq("Request_SMPREQ_1.bin")))
                .thenReturn(ParseResponse.ok("<SMPREQ/>", json));

        mockMvc.perform(post("/api/v1/dfdl/parse/sample/Request_SMPREQ_1.bin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.json.ChannelId").value("4101"));
    }
}
