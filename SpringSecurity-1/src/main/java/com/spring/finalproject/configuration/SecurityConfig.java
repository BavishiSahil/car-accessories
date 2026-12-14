package com.spring.finalproject.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService() {
		return new UserDetailsServiceImpl();
	}

	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
		authenticationProvider.setUserDetailsService(userDetailsService());
		authenticationProvider.setPasswordEncoder(passwordEncoder());
		return authenticationProvider;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity security) throws Exception {
		security.csrf().disable();

		security.authorizeHttpRequests(auth -> auth.requestMatchers("/user/**").hasAuthority("USER")
				.requestMatchers("/admin/**").hasAuthority("ADMIN").anyRequest().permitAll());

//		security.formLogin(Customizer.withDefaults());
		security.formLogin(login -> login.loginPage("/login").usernameParameter("uEmail").passwordParameter("uPassword")
				.loginProcessingUrl("/loginprocess").successHandler(customAuthenticationSuccessHandler()).permitAll());

		return security.build();
	}

	@Bean
	public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
	    return (request, response, authentication) -> {
	        String redirectUrl = "/"; // Default redirect for users
	        SavedRequest savedRequest = new HttpSessionRequestCache().getRequest(request, response);
	        if(savedRequest != null) {
	        	redirectUrl = savedRequest.getRedirectUrl();
	        }
	        else if (authentication.getAuthorities().stream()
	                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"))) {
	            redirectUrl = "/admin/home";
	        }
	        response.sendRedirect(redirectUrl);
	    };

}
	
}
