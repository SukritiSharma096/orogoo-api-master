package com.tuespotsolutions.models;

import lombok.Data;

import java.util.List;

@Data
public class ContactUsModelWithPagination {

    private List<ContactUsModel> content;
    private int pageNumber;
    private int pageSize;
    private long totalElement;
    private int totalPages;
    private boolean lastPage;
}
