package com.isa.fullstacktodoapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.isa.fullstacktodoapp.service.UserService;

@Configuration
public class SecurityConfig {

    private final UserService userService;

    // @Lazy ekledim çünkü SecurityConfig ve UserService birbirlerine bağımlı ve bu bir döngü oluşturuyor.
    public SecurityConfig(@Lazy UserService userService) {
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        http.authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/js/**","/images/**","/css/**").permitAll()
                .requestMatchers("/","/login","/terms","/custom-error","/register").permitAll()
                .anyRequest().authenticated()
        );


        http.formLogin(form -> form
                .loginPage("/login")
                //.loginProcessingUrl("/login")//Ben ekledim
                .defaultSuccessUrl("/dashboard")
                .failureUrl("/login?error")
                .permitAll()
        );

        http.logout(logout -> logout
                //.logoutSuccessUrl("/login?logout") //Ben ekledim
                .permitAll());

        http.csrf(csrf -> csrf.disable());


        return http.build();

    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception{
        AuthenticationManagerBuilder auth = http.getSharedObject(AuthenticationManagerBuilder.class);
        auth.userDetailsService(userService).passwordEncoder(passwordEncoder());
        return auth.build();
    }



}
