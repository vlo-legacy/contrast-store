package vn.f19.contrast.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import vn.f19.contrast.dto.CurrentUserDto;
import vn.f19.contrast.service.IAuthenticationFacade;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class AuthenticationFacadeImpl implements IAuthenticationFacade {

	@Override
	public Authentication getAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}

	@Override
	public CurrentUserDto getCurrentUser() {
		Jwt principal = (Jwt) this.getAuthentication().getPrincipal();
		
		CurrentUserDto.CurrentUserDtoBuilder builder = CurrentUserDto.builder()
				.id(principal.getClaimAsString("sub"))
				.username(principal.getClaimAsString("preferred_username"));
		
		// Extract other claims if available
		if (principal.hasClaim("name")) {
			builder.fullName(principal.getClaimAsString("name"));
		}
		
		if (principal.hasClaim("email")) {
			builder.email(principal.getClaimAsString("email"));
		}
		
		if (principal.hasClaim("phone_number")) {
			builder.phoneNumber(principal.getClaimAsString("phone_number"));
		}
		if (principal.hasClaim("storeID")) {
			builder.storeId(principal.getClaimAsString("storeID"));
		}
		
		// For birth date, we might need to format it if it comes as a string
		if (principal.hasClaim("birthdate")) {
			try {
				String birthDateStr = principal.getClaimAsString("birthdate");
				if (StringUtils.isNotBlank(birthDateStr)) {
					LocalDate birthDate = LocalDate.parse(birthDateStr, DateTimeFormatter.ISO_DATE);
					builder.birthDate(birthDate);
				}
			} catch (Exception e) {
				// Handle date parsing exception, leave birth date as null
			}
		}
		
		return builder.build();
	}

}
