//package raphael.mallari.loginAndRegApp.config;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import raphael.mallari.loginAndRegApp.service.CustomUserDetailService;
//
//@Configuration
//@EnableWebSecurity
//@RequiredArgsConstructor
//public class BasicSecurityConfigJWT {
//
//     /*
//        NOTES
//        1. Every incoming HTTP request goes through Spring Security’s Filter Chain.
//        2. The SecurityFilterChain bean defines:
//           - Which endpoints are public
//           - Which endpoints require authentication
//           - How authentication is performed
//           - Whether sessions are used or not
//        3. Authentication is handled using:
//           - DaoAuthenticationProvider
//           - CustomUserDetailService (loads user from DB)
//           - PasswordEncoder (how passwords are compared)
//        4. This setup is STATELESS:
//           - No HTTP session
//           - Credentials must be sent on every request (e.g., Basic Auth / JWT )
//     */
//
//    // Custom service that implements UserDetailsService
//    // This is where users are loaded from the database
//    private final CustomUserDetailService customUserDetailService;
//
//    private final JwtFilter jwtFilter;
//
//    /*
//        SECURITY FILTER CHAIN IMPORTANT
//        1. CSRF is disabled because:
//        - This is a stateless REST API
//        - CSRF protection is mainly for browser-based session apps
//        - Tools like Postman don’t send CSRF tokens
//
//        2. Authorization rules:
//        - /login and /register are PUBLIC
//        - Any other request MUST be authenticated
//
//        3. Enables HTTP Basic Authentication:
//        - Username + password sent in Authorization header
//        - Mainly for testing (Postman / browser)
//
//        4. Custom AuthenticationProvider:
//        - Uses CustomUserDetailService
//        - Uses the configured PasswordEncoder
//     */
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
//
//        http
//                .csrf(csrf -> csrf.disable()) //1
//                .authorizeHttpRequests(request -> //2
//                        request.requestMatchers("/login", "/register").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .httpBasic(Customizer.withDefaults()) //3
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
//                .authenticationProvider(authenticationProvider()); // 4. | add for testing with Postman / browser
//
//        return http.build();
//
//    }
//
//    /*
//       DaoAuthenticationProvider responsibilities:
//       1. Calls UserDetailsService.loadUserByUsername()
//       2. Retrieves UserDetails from DB
//       3. Uses PasswordEncoder to compare passwords
//    */
//    @Bean
//    public AuthenticationProvider authenticationProvider() {
//        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailService);
//        provider.setPasswordEncoder(passwordEncoder());
//        return provider;
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
//        return config.getAuthenticationManager();
//    }
//
//    /*
//        DelegatingPasswordEncoder:
//        - Supports multiple password encoders
//        - Chooses encoder based on prefix (e.g. {bcrypt}, {noop})
//
//        Example:
//        {bcrypt}$2a$10$...
//        {noop}password
//     */
//    @Bean
//    public PasswordEncoder passwordEncoder() {
////        DelegatingPasswordEncoder encoder =
////                (DelegatingPasswordEncoder) PasswordEncoderFactories.createDelegatingPasswordEncoder();
////        encoder.setDefaultPasswordEncoderForMatches(NoOpPasswordEncoder.getInstance()); //this is for raw password - return encoder for testing purposes
//        return new BCryptPasswordEncoder();
//    }
//
//}
