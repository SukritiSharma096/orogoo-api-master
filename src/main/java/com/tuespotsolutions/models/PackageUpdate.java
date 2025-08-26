package com.tuespotsolutions.models;

import lombok.Data;

@Data
public class PackageUpdate {

    private Long id;
    private boolean company;
    private boolean candidate;
    private boolean defaultPackage;
}
