package tbricks.escrow.beans;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.JacksonJsonDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tbricks.escrow.service.AuthService;

@Component
@Slf4j
public class MpesaWebClientBean {
    @Autowired
    AuthService authService;
    @Value("${mpesa.api.url}")
    private String apiUrl;
    @PostConstruct
    public void mpesaWebClientBean() {
        this.webClient = WebClient.builder()
                .codecs(configurer -> new JacksonJsonDecoder())
///               .codecs(configurer -> configurer.defaultCodecs().jackson2JsonDecoder(new JacksonJsonDecoder()))
                .baseUrl(apiUrl)
                .build();
    }

    public WebClient webClient;
    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            System.out.println("Request: {} {} "+clientRequest.method()+" "+ clientRequest.url());
            clientRequest.headers().forEach((name, values) ->
                    values.forEach(value -> log.info("Header: {} = {}", name, value))
            );
            return Mono.just(clientRequest);
        });
    }
}
