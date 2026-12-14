package ma.ensa.registration.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

 @Bean
 RestClient academicRestClient(
         @Value("${academic.service.url:http://localhost:8081}")
         String url,

         @Value("${academic.service.connect-timeout-ms:1000}")
         int connectTimeout,

         @Value("${academic.service.read-timeout-ms:2000}")
         int readTimeout) {

  SimpleClientHttpRequestFactory factory =
          new SimpleClientHttpRequestFactory();

  factory.setConnectTimeout(connectTimeout);
  factory.setReadTimeout(readTimeout);

  return RestClient.builder()
          .baseUrl(url)
          .requestFactory(factory)
          .build();
 }
}