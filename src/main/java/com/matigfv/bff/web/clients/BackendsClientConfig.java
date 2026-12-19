package com.matigfv.bff.web.clients;

import com.matigfv.bff.shared.exception.BackendUnavailableException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;

import java.io.IOException;

@Configuration
public class BackendsClientConfig {

    @Bean
    public RestClientHttpServiceGroupConfigurer backendsErrorHandling() {
        return groups -> groups.forEachClient((group, clientBuilder) -> clientBuilder
                .requestInterceptor((request, body, execution) -> {
                    try {
                        return execution.execute(request, body);
                    } catch (IOException e) {
                        throw new BackendUnavailableException(request.getURI().getPath() + " unreachable");
                    }
                })
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    throw new BackendUnavailableException(
                            request.getURI().getPath() + " answered " + response.getStatusCode().value());
                }));
    }
}
