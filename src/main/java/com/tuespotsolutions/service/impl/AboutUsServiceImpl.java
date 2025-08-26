package com.tuespotsolutions.service.impl;

import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.customexception.SectionNotFoundException;
import com.tuespotsolutions.entity.AboutUs;
import com.tuespotsolutions.models.AboutUsDTO;
import com.tuespotsolutions.repository.AboutUsRepository;
import com.tuespotsolutions.service.AboutUsService;
import com.tuespotsolutions.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AboutUsServiceImpl implements AboutUsService {

    @Autowired
    private AboutUsRepository aboutUsRepository;

    @Override
    public AboutUsDTO addSection(AboutUsDTO aboutUsDTO) {
        AboutUs aboutUs = mapToEntity(aboutUsDTO);
        aboutUs.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
        aboutUs.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
        return mapToDto(aboutUsRepository.save(aboutUs));
    }

    @Override
    public List<AboutUsDTO> getAllSections() {
            List<AboutUs> allSectionList = aboutUsRepository.findAll();
            return allSectionList.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public AboutUsDTO getSectionById(Long id) {
        AboutUs aboutUs = aboutUsRepository.findById(id).orElseThrow(() -> new SectionNotFoundException("Section not found with this id "+id));
        return mapToDto(aboutUs);
    }

    @Override
    public AboutUsDTO updateSection(AboutUsDTO aboutUsDTO, Long id)
    {
       AboutUs existingAboutUs =  aboutUsRepository.findById(id).orElseThrow(() -> new SectionNotFoundException("Section not found with this id "+id));
       existingAboutUs.setBgColor(aboutUsDTO.getBgColor());
       existingAboutUs.setAboutSectionTitle(aboutUsDTO.getAboutSectionTitle());
       existingAboutUs.setAboutSectionContent(aboutUsDTO.getAboutSectionContent());
       existingAboutUs.setCreatedOn(aboutUsDTO.getCreatedOn());
       existingAboutUs.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
       AboutUs updatedSection = aboutUsRepository.save(existingAboutUs);
       return mapToDto(updatedSection);
    }

    @Override
    public Map<String, String> deleteSectionById(Long id) {
       AboutUs aboutUs = aboutUsRepository.findById(id).orElseThrow(() -> new SectionNotFoundException("Section not found with this id "+id));
        aboutUsRepository.delete(aboutUs);
       Map<String, String> response = new HashMap<>();
       response.put("message","Section deleted successfully");
       return response;
    }

    private AboutUsDTO mapToDto(AboutUs aboutUs) {
        AboutUsDTO aboutUsDto = new AboutUsDTO();
        aboutUsDto.setId(aboutUs.getId());
        aboutUsDto.setBgColor(aboutUs.getBgColor());
        aboutUsDto.setAboutSectionTitle(aboutUs.getAboutSectionTitle());
        aboutUsDto.setAboutSectionContent(aboutUs.getAboutSectionContent());
        aboutUsDto.setCreatedOn(aboutUs.getCreatedOn());
        aboutUsDto.setModifiedOn(aboutUs.getModifiedOn());
        return aboutUsDto;
    }

    private AboutUs mapToEntity(AboutUsDTO aboutUsDTO) {
        AboutUs aboutUs = new AboutUs();
        aboutUs.setBgColor(aboutUsDTO.getBgColor());
        aboutUs.setAboutSectionTitle(aboutUsDTO.getAboutSectionTitle());
        aboutUs.setAboutSectionContent(aboutUsDTO.getAboutSectionContent());
        return aboutUs;
    }
}
