package com.chessrank;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.*;
@RestController @RequestMapping("/api")
public class ChessController {
 private final ChessService service; public ChessController(ChessService service){this.service=service;}
 private String user(String u){if(!u.matches("[A-Za-z0-9_-]{1,100}"))throw new IllegalArgumentException("Invalid username");return u.toLowerCase(Locale.ROOT);}
 @GetMapping("/leaderboards") public Object boards(){return service.fetch("leaderboards",900000);}
 @GetMapping("/player/{username}") public Object player(@PathVariable String username){return service.fetch("player/"+user(username),300000);}
 @GetMapping("/player/{username}/stats") public Object stats(@PathVariable String username){return service.fetch("player/"+user(username)+"/stats",300000);}
 @GetMapping("/puzzle") public Object puzzle(){return service.fetch("puzzle",3600000);}
 @GetMapping("/history") public Object history(@RequestParam String category,@RequestParam String username){return service.history(category,user(username));}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<?> bad(Exception e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<?> missing(Exception e){return ResponseEntity.status(404).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(IllegalStateException.class) public ResponseEntity<?> unavailable(Exception e){return ResponseEntity.status(503).body(Map.of("error",e.getMessage()));}
}
