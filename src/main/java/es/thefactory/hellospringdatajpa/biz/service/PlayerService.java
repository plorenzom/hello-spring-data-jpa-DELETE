package es.thefactory.hellospringdatajpa.biz.service;

import es.thefactory.hellospringdatajpa.biz.domain.Player;
import es.thefactory.hellospringdatajpa.biz.exception.PlayerNotFoundException;
import es.thefactory.hellospringdatajpa.biz.mapper.PlayerMapper;
import es.thefactory.hellospringdatajpa.dal.entity.PlayerEntity;
import es.thefactory.hellospringdatajpa.dal.repo.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * @author Pablo Lorenzo Manzano.
 */
@Service
@RequiredArgsConstructor
public class PlayerService {

    /**
     *
     */
    private final PlayerMapper playerMapper;

    /**
     *
     */
    private final PlayerRepository playerRepository;

    /**
     *
     * @param player
     * @return Player
     */
    public Player create(Player player) {
        PlayerEntity playerEntity = playerMapper.toEntity(player);
        playerEntity = playerRepository.save(playerEntity);

        return (playerMapper.toDomain(playerEntity));
    }

    /**
     *
     * @param playerId
     */
    @Transactional
    public void deleteById(UUID playerId) {
        if (playerRepository.deleteByPlayerId(playerId) == 0) {
            throw new PlayerNotFoundException();
        }
    }

    /**
     *
     * @return List<Player>
     */
    public List<Player> getAll() {
        List<PlayerEntity> playerEntities = playerRepository.findAll();

        return (playerMapper.toDomain(playerEntities));
    }

    /**
     *
     * @param playerId
     * @return Optional<Player>
     */
    public Optional<Player> getById(UUID playerId) {
        Optional<PlayerEntity> optionalPlayerEntity = playerRepository.findById(playerId);

        return (optionalPlayerEntity.map(playerMapper::toDomain));
    }

    /**
     *
     * @param player
     */
    public void update(Player player) {
        Optional<PlayerEntity> optionalPlayerEntity = playerRepository.findById(player.playerId());
        PlayerEntity playerEntity = optionalPlayerEntity.orElseThrow(PlayerNotFoundException::new);
        playerMapper.updateEntity(player, playerEntity);
        playerRepository.save(playerEntity);
    }
}
