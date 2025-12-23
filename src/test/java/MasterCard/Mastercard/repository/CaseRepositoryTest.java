package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseEntity;
import MasterCard.Mastercard.model.UserEntity;
import MasterCard.Mastercard.model.TeamEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CaseRepositoryTest {

    @Autowired
    private CaseRepository caseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Test
    @DisplayName("should find cases by status")
    void shouldFindCasesByStatus() {
        // Arrange: create minimal user + team + case
        TeamEntity team = new TeamEntity("Test Team");
        team = teamRepository.save(team);

        UserEntity user = new UserEntity();
        user.setUsername("testuser");
        user.setDisplayName("Test User");
        user.setEmail("test@example.com");
        user.setTeam(team);
        user.setIsActive(true);
        user = userRepository.save(user);

        CaseEntity c = new CaseEntity();
        c.setCaseNumber("CASE-1");
        c.setStatus("OPEN");
        c.setCaseType("AUTH_FRAUD");
        c.setPriority((short) 1);
        c.setOpenedBy(user);
        c.setCreatedAt(OffsetDateTime.now());
        c.setUpdatedAt(OffsetDateTime.now());
        caseRepository.save(c);

        // Act
        List<CaseEntity> openCases = caseRepository.findByStatus("OPEN");

        // Assert
        assertThat(openCases)
                .isNotEmpty()
                .anyMatch(caseEntity -> "CASE-1".equals(caseEntity.getCaseNumber()));
    }
}

