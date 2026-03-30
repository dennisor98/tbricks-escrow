package tbricks.escrow.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.models.User;
import tbricks.escrow.service.UserService;
import tbricks.jwtauth.config.GenericJwtAuthenticationFilter;
import tbricks.jwtauth.interfaces.UserDetailsAdapter;
import tbricks.jwtauth.service.JwtService;

@Configuration
public class JwtAuthConfig {

    @Bean
    public GenericJwtAuthenticationFilter<Merchant> jwtAuthenticationFilter(
            JwtService jwtService,
            UserDetailsAdapter<Merchant> userDetailsAdapter,
            RedisTemplate<String, String> redisTemplate,
            Gson gson,
            ObjectMapper objectMapper) {

        return new GenericJwtAuthenticationFilter<>(
                jwtService,
                userDetailsAdapter,
                redisTemplate,
                gson,
                objectMapper
        );
    }
}
