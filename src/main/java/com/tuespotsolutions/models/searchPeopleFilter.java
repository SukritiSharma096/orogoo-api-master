package com.tuespotsolutions.models;

import lombok.Data;

import java.util.List;

@Data
public class searchPeopleFilter {

    private List<String> location;
    private List<String> experience;
    private List<String>  university;
    private List<String>  course;
 }
