package TPGrupalOO2Hito2Grupo04.configuration;

import TPGrupalOO2Hito2Grupo04.services.implementation.UsuarioService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

	private final UsuarioService usuarioService;

	public SecurityConfiguration(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
		return http
				.csrf(AbstractHttpConfigurer::disable)
				.cors(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(auth -> {
					auth.requestMatchers("/css/*", "/imgs/*", "/js/*", "/vendor/bootstrap/css/*",
							"/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
							"/vendor/jquery/*", "/vendor/bootstrap/js/*", "/api/v1/**").permitAll();
					// Página de inicio pública (el enunciado pide verla sin iniciar sesión)
					auth.requestMatchers(
							HttpMethod.GET,
							"/", "/index",
							"/unidadVenta/simular-canon",
							"/unidadVenta/nuevo/food-truck",
							"/unidadVenta/nuevo/puesto-desarmable"
					).permitAll();
					auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/unidadVenta/guardar/food-truck", "/unidadVenta/guardar/puesto-desarmable").permitAll();
					auth.anyRequest().authenticated();
				})
				.formLogin(login -> {
					login.loginPage("/login");
					login.loginProcessingUrl("/loginprocess");
					login.usernameParameter("username");
					login.passwordParameter("password");
					// Siempre al inicio después del login (no a la última página guardada, que puede ser de otro rol)
					login.defaultSuccessUrl("/loginsuccess", true);
					login.permitAll();
				})

				.logout(logout -> {
					logout.logoutUrl("/logout");
					logout.logoutSuccessUrl("/index");
					logout.permitAll();
				})

				.build();
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(usuarioService);
		provider.setPasswordEncoder(passwordEncoder());
		return provider;
	}

	@Bean
	PasswordEncoder passwordEncoder(){
		return new BCryptPasswordEncoder();
	}
}

