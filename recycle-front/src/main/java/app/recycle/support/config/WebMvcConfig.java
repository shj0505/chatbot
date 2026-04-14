package app.recycle.support.config;

import app.recycle.support.web.interceptor.FrontURIInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.Locale;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${path.upload.public:#{null}}")
    private String publicPath;

    private final FrontURIInterceptor frontURIInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/assets/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("/webjars/");

        // 파일 업로드 경로 설정 (있는 경우에만)
        if (publicPath != null && !publicPath.isEmpty()) {
            registry.addResourceHandler("/content-disposition/inline/**")
                    .addResourceLocations("file:///" + publicPath + "/")
                    .setCachePeriod(20);
        }
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/login").setViewName("security/login");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // FrontURIInterceptor 등록
        registry.addInterceptor(frontURIInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/assets/**",
                        "/webjars/**",
                        "/favicon.ico",
                        "/error/**",
                        "/api/**",
                        "/h2-console/**",
                        "/actuator/**"
                );

        // 다국어 지원 인터셉터
        registry.addInterceptor(localeChangeInterceptor());
    }

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(Locale.KOREA);
        resolver.setCookieMaxAge(31536000); // 1년
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }
}
