package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.BulkTaskOperationRequest;
import com.example.taskmanagement.dto.BulkTaskOperationResponse;
import com.example.taskmanagement.response.CustomResponse;

public interface BulkTaskOperationService {
    
    CustomResponse<BulkTaskOperationResponse> performBulkOperation(BulkTaskOperationRequest request, String userId);
}
