package tbricks.escrow.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SwaggerConfig {
//    @Value("${spring.profiles.active}")
//    String profileActive;
//    @Value("${prod.server.url}")
//    String mainServerUrl;

//    private final PasswordEncoder passwordEncoder;


//    public SwaggerConfig(PasswordEncoder passwordEncoder) {
//        this.passwordEncoder = passwordEncoder;
//    }

    @Bean
    OpenAPI openApiInformation() throws Exception {
        Server localServer = new Server().url("http://localhost:8080/tbricks.esc-api")
                .description("Localhost Server URL");

        Server testServer = new Server().url("http://217.199.148.254:25001/tbricks.esc-api")
                .description("Dev Server URL");

//        Server prodServer = new Server().url(mainServerUrl)
//                .description("Test Server URL");

        Contact contact = new Contact().email("info@tbricks.co.ke").name("TBricks Consultancy");
        Info info = new Info().contact(contact).description("TBricks Payment Gateway API(s)")
                .title("Tbricks Payment Gateway").version("2.0.0")
                .license(new License().name("Apache 2.0").url("http://springdoc.org"));
        // Define custom header here
        Components components = new Components();
        components.addHeaders("X-Custom-Header",
                new Header().description("Description of custom header").schema(new StringSchema()));
        components.addSecuritySchemes("Bearer Authentication", createAPIKeyScheme());


        Object example_token = "xy......bearertoken";
        var openApi = new OpenAPI();
        openApi.addSecurityItem(new SecurityRequirement().addList("Bearer Authentication")).components(components

        );
        openApi.info(info).addServersItem(localServer);
//        openApi.info(info).addServersItem(devServer);
        openApi.info(info).addServersItem(testServer);
//        openApi.info(info).addServersItem(prodServer);





        return openApi;
    }

    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme().type(SecurityScheme.Type.HTTP).bearerFormat("JWT").scheme("bearer");
    }
}
