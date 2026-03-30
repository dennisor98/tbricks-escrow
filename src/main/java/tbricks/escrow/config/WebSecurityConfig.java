package tbricks.escrow.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.models.User;
import tbricks.jwtauth.config.GenericJwtAuthenticationFilter;
import tbricks.jwtauth.config.JwtAuthAutoConfiguration;

@Configuration
@EnableMethodSecurity
@Slf4j
@EnableAspectJAutoProxy
@Import(JwtAuthAutoConfiguration.class)
public class WebSecurityConfig  {
    @Autowired
    private GenericJwtAuthenticationFilter<Merchant> jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests((authz) -> authz.requestMatchers("/api-docs/**", // Swagger API documentation
                        "/swagger-ui/**", // Swagger UI web interface
                        "/swagger-resources/**",
                        "/swagger-config/**",
                        // Swagger resources like JS and CSS
                        "/webjars/**").permitAll()
                .requestMatchers("/auth/get-otp","/auth/verify-otp").permitAll()
                .requestMatchers("/merchant/register","/merchant/verify-phone").permitAll()
                .requestMatchers("/payment/init").permitAll()
                .anyRequest().authenticated()

        );
        http.httpBasic(basic -> basic.disable());
        http.csrf(csrf -> csrf.disable());
        http.cors(cors -> cors.disable());
        http.headers(headers -> headers.disable());

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();

    }
}
