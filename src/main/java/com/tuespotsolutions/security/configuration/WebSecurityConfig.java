package com.tuespotsolutions.security.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class WebSecurityConfig {

	@Autowired
	AuthEntryPointJwt authEntryPointJwt;

	@Autowired
	AuthTokenFilter authTokenFilter;

	private static final String[] AUTH_BYPASS_ROUTES = { "/hello/**", "/otp/**", "/roles/add", "/state/**",
			"/district/**", "/city/**", "/candidate/registeration", "/candidate/enterotp", "/company/register",
			"/company/enterotp", "/job/search/**", "/job/filters", "/job/titles", "/job/findJobWithFilters",
			"/job/with/**", "/job/withoutauth/**", "/paymentgateway/update/payment/status/**", "/job/all/cities/list",
			"/filter/get/enabled/filters", "/filter/get/location/filter/by/**",
			"/filter/get/job/with/locationfilter/by/**", "/packages/get/company/for/website",
			"/packages/get/candidate/for/website", "/filter/get/postedon/filters", "/filter/get/postedon/job/list/**",
			"/filter/get/workmode/filters", "/filter/get/by/workmode/job/list", "/filter/filterlist/with/values",
			"/filter/filterlist/with/jobcount/by/**", "/filter/list/by/checked/filters/**", "/home/page/job",
			"/home/pills", "/apply/getappliedJob", "/company/byCompanyName", "/google/**", "/home/company/logo",
			"/contactUs/saveContactUsData", "/test/**", "/forgot/**", "/filter/getLocation", "/filter/getSkills",
			"/job/post/test", "/company/registerWithoutOtp", "api/v1/numberverification/**",
			"/job/for/companypanel/joblist/by/**", "/job/list/for/socialmedia/**", "job/home/page/search/**", "api/v2/job/home/page/search/**",
			"/filter/v2/filterlist/with/jobcount/by/**","api/v2/filter/jobs/**","/home/candidate/top10/**","about-us/sections","/api/payment/response",
			"api/payment/checkStatus","api/termsAndConditions/public", "/api/payment/status/**"

	};

	private static final String[] AUTH_WHITELIST_JWT = { "/auth/signin", "/swagger-ui/**", "/v3/api-docs/**",
			"/webjars/**", "/auth/checkuser" };

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.csrf(csrf -> csrf.disable()).cors(cors -> cors.toString())
				.authorizeHttpRequests(auth -> auth.requestMatchers("api").authenticated()
						.requestMatchers(AUTH_WHITELIST_JWT).permitAll().requestMatchers(AUTH_BYPASS_ROUTES).permitAll()
						.anyRequest().authenticated())
				.exceptionHandling(ex -> ex.authenticationEntryPoint(authEntryPointJwt))
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration builder) throws Exception {
		return builder.getAuthenticationManager();
	}

}
