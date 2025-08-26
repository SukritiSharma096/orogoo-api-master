package com.tuespotsolutions.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tuespotsolutions.customexception.FieldAlreadyExistException;
import com.tuespotsolutions.customexception.OtpNotSendedException;
import com.tuespotsolutions.customexception.ResourceNotFoundException;
import com.tuespotsolutions.entity.AssignedPackages;
import com.tuespotsolutions.entity.Candidate;
import com.tuespotsolutions.entity.OnlinePeopleStatus;
import com.tuespotsolutions.entity.Packages;
import com.tuespotsolutions.entity.RegistrationOtp;
import com.tuespotsolutions.entity.Roles;
import com.tuespotsolutions.entity.User;
import com.tuespotsolutions.repository.AdminRepository;
import com.tuespotsolutions.repository.AssignedPackagesRepository;
import com.tuespotsolutions.repository.CandidateRepository;
import com.tuespotsolutions.repository.OnlinePeopleStatusRepository;
import com.tuespotsolutions.repository.PackagesRepository;
import com.tuespotsolutions.repository.RolesRepository;
import com.tuespotsolutions.repository.UserRepository;
import com.tuespotsolutions.security.configuration.JwtUtils;
import com.tuespotsolutions.security.model.LoginResponse;
import com.tuespotsolutions.security.service.UserDetailsImpl;
import com.tuespotsolutions.util.ConstantConfiguration;
import com.tuespotsolutions.util.DateUtils;
import com.tuespotsolutions.util.GetCurrentUserDetails;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

@Service
public class GooglCredentialDecoderService {

	@Autowired
	private RolesRepository rolesRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	private AdminRepository adminRepository;

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	AuthenticationManager authenticationManager;

	@Autowired
	GetCurrentUserDetails currentUserDetails;

	@Autowired
	OnlinePeopleStatusRepository onlinePeopleStatusRepository;
	
	@Autowired
	private AssignedPackagesRepository assignedPackagesRepository;
	
	@Autowired
	private PackagesRepository packagesRepository;

	@Autowired
	JwtUtils jwtUtils;

	public ResponseEntity<?> googleCredentialDecode(String token) {

		String clientId = "983011274441-cku2ovjq353ct7s8duvgjr6q5kck51at.apps.googleusercontent.com"; // Replace with
																										// your actual
		ResponseEntity<?> authenticate = null;																					// Google client
																										// ID
		String tokenToDecode = token; // Replace with the actual credential token

		try {
			String[] tokenParts = tokenToDecode.split("\\.");

			if (tokenParts.length == 3) {
				// Decode the payload part of the JWT
				String decodedPayload = new String(Base64.getUrlDecoder().decode(tokenParts[1]),
						StandardCharsets.UTF_8);

				// Parse the decoded payload as JSON
				JsonObject payloadJson = JsonParser.parseString(decodedPayload).getAsJsonObject();

				// Access the user information from the payload
				String userId = payloadJson.get("sub").getAsString();
				String email = payloadJson.get("email").getAsString();
				String name = payloadJson.get("name").getAsString();

				System.out.println("User ID: " + userId);
				System.out.println("Email: " + email);
				System.out.println("Name: " + name);

				java.util.Date utilDate = new java.util.Date();
				TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
				SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				timeStamp.setTimeZone(istTimeZone);

				String formatedCurrentDate = timeStamp.format(utilDate);
				Date currentDate = timeStamp.parse(formatedCurrentDate);

				java.sql.Date sqlDate = new java.sql.Date(currentDate.getTime());

				if (!userRepository.existsByUsername(email)) {
					
					Candidate candidate = new Candidate();
					candidate.setName(name);
					candidate.setEmail(email);
					candidate.setUsername(email);
					candidate.setStatus(true);
					candidate.setCity(0);
					candidate.setState(0);
					candidate.setDistrict(0);
					candidate.setProfileHeadline("");
					candidate.setMobileNumber("");
					candidate.setCreatedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
					candidate.setModifiedOn(DateUtils.getCurrentDateTimeInAsiaTimeZone());
					Candidate save = this.candidateRepository.save(candidate);
					
					 Optional<Packages> findByCandidateAndDefaultPackage = this.packagesRepository.findByCandidateAndDefaultPackage(true, true);
						
					

					Roles role = this.rolesRepository.findById(2L)
							.orElseThrow(() -> new ResourceNotFoundException("Role Id " + 2 + " is not exist"));
					Set<Roles> roles = new HashSet<Roles>();
					roles.add(role);

					String password = generateRandomPassword(6);
					System.out.println("Generated Password: " + password);
					String encodedPassword = passwordEncoder.encode(password);

					User user = new User();
					user.setApplicantName(name);
					user.setUsername(email);
					user.setEmail(email);
					user.setPassword(encodedPassword);
					user.setCreatedOn(sqlDate);
					user.setModifiedOn(sqlDate);
					user.setUserType(ConstantConfiguration.CANDIDATE);
					user.setTypeId(save.getId());
					user.setRoles(roles);
					user.setStatus(true);
					this.userRepository.save(user);
					
					  if(!findByCandidateAndDefaultPackage.isPresent()) {
							 
					  }else {
						  java.util.Date utilCurrentDate = new java.util.Date();
							TimeZone istCuttentTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
							SimpleDateFormat  timeStampCurrent = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							timeStamp.setTimeZone(istCuttentTimeZone);
							String format = timeStampCurrent.format(utilCurrentDate.getTime());
						  Packages packages = findByCandidateAndDefaultPackage.get();
						  Calendar c = Calendar.getInstance();
							c.setTime(new Date()); // Using today's date
							c.add(Calendar.DATE, packages.getDays()); 
							String endDate = timeStamp.format(c.getTime());
							AssignedPackages assignedPackages = new AssignedPackages();
							assignedPackages.setAssignDate(format);
							assignedPackages.setAssignedDays(packages.getDays());
							assignedPackages.setEndDate(endDate);
							assignedPackages.setPackageId(packages.getId());
							assignedPackages.setPendingDays(packages.getDays());
							assignedPackages.setStatus(true);
							assignedPackages.setUserId(user.getId());
							assignedPackages.setUserType(ConstantConfiguration.CANDIDATE);
							this.assignedPackagesRepository.save(assignedPackages);
										
					  }
					  
				  authenticate = authenticate(email,password);
				} else {
					String password = generateRandomPassword(6);
					System.out.println("Generated Password: " + password);
					String encodedPassword = passwordEncoder.encode(password);
					
					User user = this.userRepository.findByEmail(email).get();
					System.err.println("user "+user.toString());
					user.setId(user.getId());				
					user.setPassword(encodedPassword);
					user.setModifiedOn(sqlDate);
					user.setStatus(true);
					this.userRepository.save(user);
					authenticate=authenticate(email,password);
				}

				// Add more attributes as needed
			} else {
				System.out.println("Invalid token format");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return authenticate;
		// TODO Auto-generated method stub

	}

	public static String generateRandomPassword(int length) {
		String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
		SecureRandom random = new SecureRandom();

		StringBuilder password = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			int randomIndex = random.nextInt(characters.length());
			password.append(characters.charAt(randomIndex));
		}

		return password.toString();
	}

	public ResponseEntity<?> authenticate(String username, String password) {
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(username, password));

		SecurityContextHolder.getContext().setAuthentication(authentication);
		String jwt = jwtUtils.generateJwtToken(authentication);

		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		List<String> roles = userDetails.getAuthorities().stream().map(item -> item.getAuthority())
				.collect(Collectors.toList());

		Optional<User> findById = this.userRepository.findById(userDetails.getId());
		
		Optional<Candidate> candiateDetail = this.candidateRepository.findById(findById.get().getTypeId());

		return ResponseEntity.ok(new LoginResponse(jwt, userDetails.getId(), userDetails.getUsername(),
				userDetails.getEmail(), findById.get().getTypeId(), roles, candiateDetail.get().getResume()));

	}

}
