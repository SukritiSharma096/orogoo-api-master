package com.tuespotsolutions.models;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
public class PaymentStatusResponseWithPagination{
    List<PaymentStatusModel> content;
    private int pageNumber;
    private int pageSize;
    private long totalElement;
    private int totalPages;
    private boolean lastPage;
}
