package org.snakeinc.api.player;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/players")
public class PlayerController {

    private final PlayerRepository playerRepository;

    public PlayerController(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @GetMapping("/all")
    public Iterable<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    @GetMapping("/exists")
    public boolean existsByName(@RequestParam String name) {
        return playerRepository.existsByName(name);
    }
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Player createPlayer(@RequestParam String name, @RequestParam Integer age) {
        Player player = new Player(name, age);
        return playerRepository.save(player);
    }
    @PutMapping("/update")
    @ResponseStatus(HttpStatus.OK)
    public Player updatePlayer(@RequestParam Long id, @RequestParam String name, @RequestParam Integer age) {
        Player player = playerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Player not found"));
        player.setName(name);
        player.setAge(age);
        return playerRepository.save(player);
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Player getPlayer(@RequestParam Long id) {
        return playerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Player not found"));
    }
}
