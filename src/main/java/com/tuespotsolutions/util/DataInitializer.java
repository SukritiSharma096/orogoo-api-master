package com.tuespotsolutions.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.tuespotsolutions.entity.CompanyEmailTemplates;
import com.tuespotsolutions.enums.CompanyEmailTemplateName;
import com.tuespotsolutions.repository.CompanyEmailTemplateRepository;

@Component
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private CompanyEmailTemplateRepository companyEmailTemplateRepository;

	@Override
	public void run(String... args) throws Exception {
		
		if(companyEmailTemplateRepository.count() == 0) {
			CompanyEmailTemplates templateOne = new CompanyEmailTemplates();
			templateOne.setTemplateName(CompanyEmailTemplateName.TEMPLATE_ONE);
			companyEmailTemplateRepository.save(templateOne);
		}

	}

}
