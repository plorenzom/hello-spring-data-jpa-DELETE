package es.thefactory.hellospringdatajpa.biz.service;

import es.thefactory.hellospringdatajpa.biz.domain.Team;
import es.thefactory.hellospringdatajpa.biz.domain.TeamBuilder;
import es.thefactory.hellospringdatajpa.biz.exception.TeamNotFoundException;
import es.thefactory.hellospringdatajpa.config.AppConfig;
import es.thefactory.hellospringdatajpa.dal.entity.TeamEntity;
import es.thefactory.hellospringdatajpa.dal.entity.TeamEntityBuilder;
import es.thefactory.hellospringdatajpa.dal.repo.TeamRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.TransactionSystemException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Pablo Lorenzo Manzano.
 */
@SpringJUnitConfig(classes = AppConfig.class)
class TeamServiceIT {

    /**
     *
     */
    private final TeamRepository teamRepository;

    /**
     *
     */
    private final TeamService teamService;

    /**
     *
     * @param teamRepository
     * @param teamService
     */
    @Autowired
    TeamServiceIT(TeamRepository teamRepository, TeamService teamService) {
        this.teamRepository = teamRepository;
        this.teamService = teamService;
    }

    /**
     *
     */
    @BeforeEach
    void resetTestData() {
        teamRepository.deleteAllInBatch();
    }

    /**
     *
     */
    @Test
    void create_withAllFields_savesTeam() {
        Team inputTeam = TeamBuilder.aTeam().build();

        Team actualTeam = teamService.create(inputTeam);

        assertThat(actualTeam).isNotNull();
        assertThat(actualTeam.teamId()).isNotNull();
        assertThat(actualTeam).usingRecursiveComparison().ignoringFields("teamId").isEqualTo(inputTeam);

        UUID teamId = actualTeam.teamId();
        TeamEntity actualTeamEntity = teamRepository.findById(teamId).orElseThrow();
        TeamEntity expectedTeamEntity =
            TeamEntityBuilder.aTeamEntity().withTeamId(teamId).withName(inputTeam.name()).build();

        assertThat(actualTeamEntity).usingRecursiveComparison().isEqualTo(expectedTeamEntity);
    }

    /**
     *
     */
    @Test
    void create_withInvalidTeam_throwsTransactionSystemException() {
        Team inputTeam = TeamBuilder.aTeam().withName(null).build();

        assertThatThrownBy(() -> teamService.create(inputTeam)).isInstanceOf(TransactionSystemException.class)
            .hasRootCauseInstanceOf(ConstraintViolationException.class);

        assertThat(teamRepository.count()).isZero();
    }

    /**
     *
     */
    @Test
    void deleteById_withExistingId_deletesTeam() {
        UUID teamId = teamRepository.save(TeamEntityBuilder.aTeamEntity().build()).getTeamId();

        teamService.deleteById(teamId);

        assertThat(teamRepository.existsById(teamId)).isFalse();
    }

    /**
     *
     */
    @Test
    void deleteById_withNonExistingId_throwsTeamNotFoundException() {
        UUID teamId = UUID.randomUUID();

        assertThatThrownBy(() -> teamService.deleteById(teamId)).isInstanceOf(TeamNotFoundException.class);
    }

    /**
     *
     */
    @Test
    void getAll_whenTeamsExist_returnsAllTeams() {
        List<TeamEntity> existingTeamEntities = List.of(
            TeamEntityBuilder.aTeamEntity().build(),
            TeamEntityBuilder.aTeamEntity().withName("Equipo 2").build());
        existingTeamEntities = teamRepository.saveAll(existingTeamEntities);

        List<Team> actualTeams = teamService.getAll();

        assertThat(actualTeams).isNotNull().hasSize(existingTeamEntities.size());
        assertThat(actualTeams).extracting(Team::teamId).containsExactlyInAnyOrder(
            existingTeamEntities.getFirst().getTeamId(),
            existingTeamEntities.get(1).getTeamId());
    }

    /**
     *
     */
    @Test
    void getAll_whenNoTeamsExist_returnsEmpty() {
        List<Team> actualTeams = teamService.getAll();

        assertThat(actualTeams).isEmpty();
    }

    /**
     *
     */
    @Test
    void getById_withExistingId_returnsTeam() {
        TeamEntity existingTeamEntity = teamRepository.save(TeamEntityBuilder.aTeamEntity().build());
        UUID teamId = existingTeamEntity.getTeamId();

        Team actualTeam = teamService.getById(teamId).orElseThrow();

        Team expectedTeam = TeamBuilder.aTeam().withTeamId(teamId).withName(existingTeamEntity.getName()).build();

        assertThat(actualTeam).usingRecursiveComparison().isEqualTo(expectedTeam);
    }

    /**
     *
     */
    @Test
    void getById_withNonExistingId_returnsEmpty() {
        UUID teamId = UUID.randomUUID();

        Optional<Team> optionalTeam = teamService.getById(teamId);

        assertThat(optionalTeam).isEmpty();
    }

    /**
     *
     */
    @Test
    void update_whenTeamExists_updatesTeam() {
        UUID teamId = teamRepository.save(TeamEntityBuilder.aTeamEntity().build()).getTeamId();
        Team inputTeam = TeamBuilder.aTeam().withTeamId(teamId).withName("Equipo X").build();

        teamService.update(inputTeam);

        TeamEntity actualTeamEntity = teamRepository.findById(teamId).orElseThrow();
        TeamEntity expectedTeamEntity =
            TeamEntityBuilder.aTeamEntity().withTeamId(teamId).withName(inputTeam.name()).build();

        assertThat(actualTeamEntity).usingRecursiveComparison().isEqualTo(expectedTeamEntity);
    }

    /**
     *
     */
    @Test
    void update_whenTeamDoesNotExist_throwsTeamNotFoundException() {
        UUID teamId = UUID.randomUUID();
        Team inputTeam = TeamBuilder.aTeam().withTeamId(teamId).build();

        assertThatThrownBy(() -> teamService.update(inputTeam)).isInstanceOf(TeamNotFoundException.class);
    }

    /**
     *
     */
    @Test
    void update_withInvalidTeam_throwsTransactionSystemException() {
        TeamEntity existingTeamEntity = teamRepository.save(TeamEntityBuilder.aTeamEntity().build());
        UUID teamId = existingTeamEntity.getTeamId();
        Team inputTeam = TeamBuilder.aTeam().withTeamId(teamId).withName(null).build();

        assertThatThrownBy(() -> teamService.update(inputTeam)).isInstanceOf(TransactionSystemException.class)
            .hasRootCauseInstanceOf(ConstraintViolationException.class);

        TeamEntity actualTeamEntity = teamRepository.findById(teamId).orElseThrow();
        TeamEntity expectedTeamEntity = existingTeamEntity;

        assertThat(actualTeamEntity).usingRecursiveComparison().isEqualTo(expectedTeamEntity);
    }
}
