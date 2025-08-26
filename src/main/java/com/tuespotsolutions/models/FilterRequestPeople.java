package com.tuespotsolutions.models;


import lombok.Data;

import java.util.List;

@Data
public class FilterRequestPeople {

    private List<String> course;
    private List<String> locations;
    private List<String> experiences;
    private List<String> university;
}
