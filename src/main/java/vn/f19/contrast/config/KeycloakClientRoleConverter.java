package vn.f19.contrast.config;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class KeycloakClientRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

	private static final String ROLES = "roles";
	private static final String REALM_ACCESS = "realm_access";
	private static final String RESOURCE_ACCESS = "resource_access";

	@Override
	public Collection<GrantedAuthority> convert(Jwt jwt) {
		// Get realm roles
		Map<String, Object> realmAccess = Optional.ofNullable(jwt.getClaimAsMap(REALM_ACCESS))
				.orElseGet(Collections::emptyMap);
		Collection<GrantedAuthority> realmRoles = Optional.ofNullable((List<?>) realmAccess.get(ROLES))
				.orElseGet(Collections::emptyList)
				.stream()
				.map(Object::toString)
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
				.collect(Collectors.toList());

		// Get client roles
		Map<String, Object> resourceAccess = Optional.ofNullable(jwt.getClaimAsMap(RESOURCE_ACCESS))
				.orElseGet(Collections::emptyMap);
		
		Collection<GrantedAuthority> clientRoles = resourceAccess.values().stream()
				.filter(obj -> obj instanceof Map)
				.map(obj -> (Map<String, Object>) obj)
				.filter(map -> map.containsKey(ROLES))
				.flatMap(map -> ((List<?>) map.get(ROLES)).stream())
				.map(Object::toString)
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
				.collect(Collectors.toList());

		// Combine both roles
		realmRoles.addAll(clientRoles);
		return realmRoles;
	}

}
