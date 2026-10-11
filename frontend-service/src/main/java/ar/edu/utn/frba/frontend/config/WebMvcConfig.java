package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.frontend.security.SesionRechazadaInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final SesionRechazadaInterceptor sesionRechazada;

    public WebMvcConfig(SesionRechazadaInterceptor sesionRechazada) {
        this.sesionRechazada = sesionRechazada;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sesionRechazada).excludePathPatterns("/css/**", "/js/**");
    }
}
