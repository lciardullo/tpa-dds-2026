package ar.edu.utn.frba.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.client.RestClient;

@Configuration
public class PublicacionInsigniaConfig {
  @Bean(defaultCandidate = false)
  public ThreadPoolTaskScheduler publicacionesScheduler() {
    var scheduler = new ThreadPoolTaskScheduler();
    scheduler.setThreadNamePrefix("publicaciones-discord-");
    return scheduler;
  }

  @Bean
  public RestClient publicacionInsigniaClient() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(5000);
    factory.setReadTimeout(20000);
    return RestClient.builder().requestFactory(factory)
            .requestInterceptor(new ar.edu.utn.frba.observability.ServiceCallLog("n8n")).build();
  }
}
