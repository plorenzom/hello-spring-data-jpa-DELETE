package es.thefactory.hellospringdatajpa.biz.service;

import es.thefactory.hellospringdatajpa.biz.domain.Player;
import es.thefactory.hellospringdatajpa.biz.domain.PlayerBuilder;
import es.thefactory.hellospringdatajpa.biz.exception.PlayerNotFoundException;
import es.thefactory.hellospringdatajpa.config.AppConfig;
import es.thefactory.hellospringdatajpa.dal.entity.PlayerEntity;
import es.thefactory.hellospringdatajpa.dal.entity.PlayerEntityBuilder;
import es.thefactory.hellospringdatajpa.dal.repo.PlayerRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.TransactionSystemException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Pablo Lorenzo Manzano.
 */
@SpringJUnitConfig(classes = AppConfig.class)
class PlayerServiceIT {

    /**
     *
     */
    private final PlayerRepository playerRepository;

    /**
     *
     */
    private final PlayerService playerService;

    /**
     *
     * @param playerRepository
     * @param playerService
     */
    @Autowired
    PlayerServiceIT(PlayerRepository playerRepository, PlayerService playerService) {
        this.playerRepository = playerRepository;
        this.playerService = playerService;
    }

    /**
     *
     */
    @BeforeEach
    void resetTestData() {
        playerRepository.deleteAllInBatch();
    }

    /**
     *
     */
    @Test
    void create_withAllFields_savesPlayer() {
        Player inputPlayer = PlayerBuilder.aPlayer().build();

        assertPlayerCreation(inputPlayer);
    }

    /**
     *
     */
    @Test
    void create_withOnlyRequiredFields_savesPlayer() {
        Player inputPlayer = PlayerBuilder.aPlayer().withMaternalSurname(null).withNickname(null).build();

        assertPlayerCreation(inputPlayer);
    }

    /**
     *
     */
    @Test
    void create_withInvalidPlayer_throwsTransactionSystemException() {
        Player inputPlayer = PlayerBuilder.aPlayer().withName(null).build();

        assertThatThrownBy(() -> playerService.create(inputPlayer)).isInstanceOf(TransactionSystemException.class)
            .hasRootCauseInstanceOf(ConstraintViolationException.class);

        assertThat(playerRepository.count()).isZero();
    }

    /**
     *
     */
    @Test
    void deleteById_withExistingId_deletesPlayer() {
        UUID playerId = playerRepository.save(PlayerEntityBuilder.aPlayerEntity().build()).getPlayerId();

        playerService.deleteById(playerId);

        assertThat(playerRepository.existsById(playerId)).isFalse();
    }

    /**
     *
     */
    @Test
    void deleteById_withNonExistingId_throwsPlayerNotFoundException() {
        UUID playerId = UUID.randomUUID();

        assertThatThrownBy(() -> playerService.deleteById(playerId)).isInstanceOf(PlayerNotFoundException.class);
    }

    /**
     *
     */
    @Test
    void getAll_whenPlayersExist_returnsAllPlayers() {
        List<PlayerEntity> existingPlayerEntities = List.of(
            PlayerEntityBuilder.aPlayerEntity().build(),
            PlayerEntityBuilder.aPlayerEntity()
                .withName("Jugador 2")
                .withPaternalSurname("Apellido 2")
                .withMaternalSurname("Apellido 2")
                .withNickname("Alias 2")
                .build());
        existingPlayerEntities = playerRepository.saveAll(existingPlayerEntities);

        List<Player> actualPlayers = playerService.getAll();

        assertThat(actualPlayers).isNotNull().hasSize(existingPlayerEntities.size());
        assertThat(actualPlayers).extracting(Player::playerId).containsExactlyInAnyOrder(
            existingPlayerEntities.getFirst().getPlayerId(),
            existingPlayerEntities.get(1).getPlayerId());
    }

    /**
     *
     */
    @Test
    void getAll_whenNoPlayersExist_returnsEmpty() {
        List<Player> actualPlayers = playerService.getAll();

        assertThat(actualPlayers).isEmpty();
    }

    /**
     *
     */
    @Test
    void getById_withExistingId_returnsPlayer() {
        PlayerEntity existingPlayerEntity = playerRepository.save(PlayerEntityBuilder.aPlayerEntity().build());
        UUID playerId = existingPlayerEntity.getPlayerId();

        Player actualPlayer = playerService.getById(playerId).orElseThrow();

        Player expectedPlayer = from(existingPlayerEntity);

        assertThat(actualPlayer).usingRecursiveComparison().isEqualTo(expectedPlayer);
    }

    /**
     *
     */
    @Test
    void getById_withNonExistingId_returnsEmpty() {
        UUID playerId = UUID.randomUUID();

        Optional<Player> optionalPlayer = playerService.getById(playerId);

        assertThat(optionalPlayer).isEmpty();
    }

    /**
     *
     */
    @Test
    void update_whenPlayerExists_updatesPlayer() {
        UUID playerId = playerRepository.save(PlayerEntityBuilder.aPlayerEntity().build()).getPlayerId();
        Player inputPlayer = PlayerBuilder.aPlayer()
            .withPlayerId(playerId)
            .withName("Jugador X")
            .withPaternalSurname("Apellido X")
            .withMaternalSurname(null)
            .withNickname(null)
            .withBirthDate(LocalDate.of(1990, 1, 1))
            .withSex("M")
            .build();

        playerService.update(inputPlayer);

        PlayerEntity actualPlayerEntity = playerRepository.findById(playerId).orElseThrow();
        PlayerEntity expectedPlayerEntity = from(inputPlayer, playerId);

        assertThat(actualPlayerEntity).usingRecursiveComparison().isEqualTo(expectedPlayerEntity);
    }

    /**
     *
     * @param player
     */
    private void assertPlayerCreation(Player player) {
        Player actualPlayer = playerService.create(player);

        assertThat(actualPlayer).isNotNull();
        assertThat(actualPlayer.playerId()).isNotNull();
        assertThat(actualPlayer).usingRecursiveComparison().ignoringFields("playerId").isEqualTo(player);

        UUID playerId = actualPlayer.playerId();
        PlayerEntity actualPlayerEntity = playerRepository.findById(playerId).orElseThrow();
        PlayerEntity expectedPlayerEntity = from(player, playerId);

        assertThat(actualPlayerEntity).usingRecursiveComparison().isEqualTo(expectedPlayerEntity);
    }

    /**
     *
     * @param player
     * @return PlayerEntity
     */
    private PlayerEntity from(Player player, UUID playerId) {
        return (PlayerEntityBuilder.aPlayerEntity()
            .withPlayerId(playerId)
            .withName(player.name())
            .withPaternalSurname(player.paternalSurname())
            .withMaternalSurname(player.maternalSurname())
            .withNickname(player.nickname())
            .withBirthDate(player.birthDate())
            .withSex(player.sex())
            .build());
    }

    /**
     *
     * @param playerEntity
     * @return Player
     */
    private Player from(PlayerEntity playerEntity) {
        return (PlayerBuilder.aPlayer()
            .withPlayerId(playerEntity.getPlayerId())
            .withName(playerEntity.getName())
            .withPaternalSurname(playerEntity.getPaternalSurname())
            .withMaternalSurname(playerEntity.getMaternalSurname())
            .withNickname(playerEntity.getNickname())
            .withBirthDate(playerEntity.getBirthDate())
            .withSex(playerEntity.getSex())
            .build());
    }
}
