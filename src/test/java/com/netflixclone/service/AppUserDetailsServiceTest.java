package com.netflixclone.service;

import com.netflixclone.model.AppUser;
import com.netflixclone.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AppUserDetailsServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AppUserRepository userRepository;

    private AppUserDetailsService userDetailsService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        userDetailsService = new AppUserDetailsService(userRepository);
    }

    @Test
    void testLoadUserByUsername_Success() {
        AppUser user = new AppUser("testuser", "test@example.com",
                passwordEncoder.encode("password123"), AppUser.Role.USER);
        entityManager.persistAndFlush(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo("testuser");
        assertThat(userDetails.getAuthorities()).hasSize(1);
    }

    @Test
    void testLoadUserByUsername_NotFound() {
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("nonexistent"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void testLoadUserByUsername_AdminRole() {
        AppUser admin = new AppUser("admin", "admin@example.com",
                passwordEncoder.encode("admin123"), AppUser.Role.ADMIN);
        entityManager.persistAndFlush(admin);

        UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

        assertThat(userDetails.getAuthorities())
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }
}
