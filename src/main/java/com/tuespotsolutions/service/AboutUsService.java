package com.tuespotsolutions.service;

import com.tuespotsolutions.entity.AboutUs;
import com.tuespotsolutions.models.AboutUsDTO;

import java.util.List;
import java.util.Map;

public interface AboutUsService {

    public AboutUsDTO addSection(AboutUsDTO aboutUsDTO);

    public List<AboutUsDTO> getAllSections();

    public AboutUsDTO getSectionById(Long id);

    public AboutUsDTO updateSection(AboutUsDTO aboutUsDTO, Long id);

    public Map<String, String> deleteSectionById(Long id);
}
