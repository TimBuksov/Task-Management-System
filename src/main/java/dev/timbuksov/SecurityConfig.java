package dev.timbuksov;
import org.springframework.context.annotation.*;import org.springframework.security.config.Customizer;import org.springframework.security.config.annotation.web.builders.HttpSecurity;import org.springframework.security.core.userdetails.*;import org.springframework.security.crypto.factory.PasswordEncoderFactories;import org.springframework.security.provisioning.InMemoryUserDetailsManager;import org.springframework.security.web.SecurityFilterChain;import org.springframework.http.HttpMethod;
@Configuration public class SecurityConfig {
 @Bean SecurityFilterChain security(HttpSecurity http)throws Exception {return http.csrf(c->c.disable()).authorizeHttpRequests(a->a.requestMatchers("/","/index.html","/app.js","/style.css").permitAll().anyRequest().authenticated()).httpBasic(Customizer.withDefaults()).build();}
 @Bean UserDetailsService users(org.springframework.core.env.Environment env){var encoder=PasswordEncoderFactories.createDelegatingPasswordEncoder();String password=env.getProperty("DEMO_PASSWORD","change-me-locally");return new InMemoryUserDetailsManager(User.withUsername("demo").password(encoder.encode(password)).roles("USER").build());}
}
