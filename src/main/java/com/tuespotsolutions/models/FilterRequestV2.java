package com.tuespotsolutions.models;

import lombok.Data;

import java.util.List;

@Data
public class FilterRequestV2 {

    private List<String> titles;
    private List<String> locations;
    private List<String> experiences;

}
