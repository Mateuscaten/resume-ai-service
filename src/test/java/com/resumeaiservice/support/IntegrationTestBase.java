package com.resumeaiservice.support;

import com.resumeaiservice.domain.AppUser;
import com.resumeaiservice.domain.Discipline;
import com.resumeaiservice.domain.Lesson;
import com.resumeaiservice.domain.Summary;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.domain.UserRole;
import com.resumeaiservice.repository.AppUserRepository;
import com.resumeaiservice.repository.DisciplineRepository;
import com.resumeaiservice.repository.LessonRepository;
import com.resumeaiservice.repository.SummaryRepository;
import com.resumeaiservice.repository.TagRepository;
import com.resumeaiservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.jwt.secret=12345678901234567890123456789012",
        "app.jwt.expiration-ms=3600000",
        "app.cors.allowed-origins=*"
})
public abstract class IntegrationTestBase {

    @Autowired
    protected AppUserRepository appUserRepository;

    @Autowired
    protected DisciplineRepository disciplineRepository;

    @Autowired
    protected LessonRepository lessonRepository;

    @Autowired
    protected SummaryRepository summaryRepository;

    @Autowired
    protected TagRepository tagRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected JwtService jwtService;

    @BeforeEach
    void cleanDatabase() {
        SecurityContextHolder.clearContext();
        summaryRepository.deleteAll();
        lessonRepository.deleteAll();
        disciplineRepository.deleteAll();
        tagRepository.deleteAll();
        appUserRepository.deleteAll();
    }

    protected AppUser createUser(String username, String rawPassword, UserRole role) {
        AppUser user = new AppUser();
        user.setUsername(username.toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setActive(true);
        return appUserRepository.save(user);
    }

    protected String bearerToken(AppUser user) {
        return "Bearer " + jwtService.generateToken(user.getUsername(), List.of(user.getRole().name()));
    }

    protected String authHeaderValue(AppUser user) {
        return bearerToken(user);
    }

    protected void authenticateAs(AppUser user) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user.getUsername(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    protected Discipline createDisciplineEntity(AppUser user, String name) {
        Discipline discipline = new Discipline();
        discipline.setUser(user);
        discipline.setName(name);
        discipline.setDescription("desc");
        discipline.setActive(true);
        return disciplineRepository.save(discipline);
    }

    protected Lesson createLessonEntity(AppUser user, Discipline discipline, String title) {
        Lesson lesson = new Lesson();
        lesson.setUser(user);
        lesson.setDiscipline(discipline);
        lesson.setTitle(title);
        lesson.setDescription("desc");
        return lessonRepository.save(lesson);
    }

    protected Summary createSummaryEntity(AppUser user, Lesson lesson, String title, String content) {
        Summary summary = new Summary();
        summary.setUser(user);
        summary.setLesson(lesson);
        summary.setTitle(title);
        summary.setContent(content);
        summary.setOrigin(SummaryOrigin.MANUAL);
        return summaryRepository.save(summary);
    }

    protected UUID randomId() {
        return UUID.randomUUID();
    }
}
