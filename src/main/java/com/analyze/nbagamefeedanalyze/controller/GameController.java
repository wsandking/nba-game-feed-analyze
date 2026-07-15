package com.analyze.nbagamefeedanalyze.controller;

import com.analyze.nbagamefeedanalyze.model.scoreboard.Game;
import com.analyze.nbagamefeedanalyze.service.GameService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class GameController {

  private final GameService gameService;

  @RequestMapping(value = "/games", method = RequestMethod.GET)
  public List<Game> getGames() {
    return gameService.getGames();
  }

  @RequestMapping(value = "/follow-games", method = RequestMethod.POST)
  @ResponseStatus(HttpStatus.CREATED)
  public void followGames(@RequestBody List<String> gameIds) {
    gameService.followGames(gameIds);
  }
}
