package ar.edu.utn.frba.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class PublicacionInsigniaConfig {
  @Bean
  public RestClient publicacionInsigniaClient() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(5000);
    factory.setReadTimeout(20000);
    return RestClient.builder().requestFactory(factory).build();
  }
}
