package com.airp.model.dto.response.upload;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 断点续传检查响应DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
@Setter
@Getter
public class UploadCheckResponse {
    
    private List<Integer> uploadedChunks;
    
    public UploadCheckResponse() {
    }
    
    public UploadCheckResponse(List<Integer> uploadedChunks) {
        this.uploadedChunks = uploadedChunks;
    }

    @Override
    public String toString() {
        return "UploadCheckResponse{" +
                "uploadedChunks=" + uploadedChunks +
                '}';
    }
}









