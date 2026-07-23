package com.company.modernization.seatmap.dfdl.dto;

import com.company.modernization.seatmap.dfdl.util.EdifactCodec;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * JSON envelope for unparse so callers can view EDIFACT text while still
 * retaining the exact EBCDIC binary (as Base64).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EdifactBinaryResponse {

    private boolean success;
    /**
     * Decoded SMPRES EDIFACT text (IBM037 → Unicode) for viewing/checking.
     */
    private String edifact;
    /**
     * Exact binary payload as Base64 (IBM037 EBCDIC bytes).
     */
    private String binaryBase64;
    private String binaryEncoding = EdifactCodec.ENCODING_NAME;
    private String binaryEncodingName = "EBCDIC";
    private String error;

    public EdifactBinaryResponse() {
    }

    public static EdifactBinaryResponse ok(byte[] binary) {
        EdifactBinaryResponse response = new EdifactBinaryResponse();
        response.success = true;
        response.edifact = EdifactCodec.toEdifact(binary);
        response.binaryBase64 = EdifactCodec.toBase64(binary);
        response.binaryEncoding = EdifactCodec.ENCODING_NAME;
        response.binaryEncodingName = "EBCDIC";
        return response;
    }

    public static EdifactBinaryResponse failure(String error) {
        EdifactBinaryResponse response = new EdifactBinaryResponse();
        response.success = false;
        response.error = error;
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getEdifact() {
        return edifact;
    }

    public void setEdifact(String edifact) {
        this.edifact = edifact;
    }

    public String getBinaryBase64() {
        return binaryBase64;
    }

    public void setBinaryBase64(String binaryBase64) {
        this.binaryBase64 = binaryBase64;
    }

    public String getBinaryEncoding() {
        return binaryEncoding;
    }

    public void setBinaryEncoding(String binaryEncoding) {
        this.binaryEncoding = binaryEncoding;
    }

    public String getBinaryEncodingName() {
        return binaryEncodingName;
    }

    public void setBinaryEncodingName(String binaryEncodingName) {
        this.binaryEncodingName = binaryEncodingName;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
