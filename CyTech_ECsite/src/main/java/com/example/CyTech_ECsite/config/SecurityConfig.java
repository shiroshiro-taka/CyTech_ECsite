package com.example.CyTech_ECsite.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	 @Bean
	    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	        http
	            .authorizeHttpRequests(authorize -> authorize
	                // ログインページと新規登録ページは誰でもアクセス可能
	                .requestMatchers("/login", "/register", "/css/**", "/js/**").permitAll()
	                // その他のリクエストは認証が必要
	                .anyRequest().authenticated()
	            )
	            .formLogin(form -> form
	                // ログインページのURLを指定
	                .loginPage("/login")
	                // ログイン処理を実行するURLを指定
	                .loginProcessingUrl("/authenticate")
	                // ログイン成功後のリダイレクト先
	                .defaultSuccessUrl("/",true)
	                // ログイン失敗時のリダイレクト先
	                .failureUrl("/login?error")
	                .permitAll()
	            )
	            .logout(logout -> logout
	                // ログアウト処理を実行するURL
	                .logoutUrl("/logout")
	                // ログアウト成功後のリダイレクト先
	                .logoutSuccessUrl("/login?logout")
	                .permitAll()
	            );

	        return http.build();
	    }

	    @Bean
	    public PasswordEncoder passwordEncoder() {
	        return new BCryptPasswordEncoder();
	    }
}
