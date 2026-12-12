package com.chessrank;
import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.support.TransactionTemplate;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
@Service
public class ChessService {
 private final JdbcTemplate db; private final ObjectMapper mapper; private final TransactionTemplate tx; private final String agent;
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 public ChessService(JdbcTemplate db,ObjectMapper mapper,TransactionTemplate tx,@Value("${chess.user-agent}") String agent){this.db=db;this.mapper=mapper;this.tx=tx;this.agent=agent;}
 public record Result(JsonNode data,long fetchedAt,boolean stale){}
 public synchronized Result fetch(String path,long ttl){
  var rows=db.query("SELECT payload,fetched_at FROM api_cache WHERE cache_key=?",(r,n)->new Result(parse(r.getString(1)),r.getLong(2),false),path);
  Result old=rows.isEmpty()?null:rows.get(0); long now=System.currentTimeMillis();
  if(old!=null && now-old.fetchedAt()<ttl)return old;
  try{
   var req=HttpRequest.newBuilder(URI.create("https://api.chess.com/pub/"+path)).header("User-Agent",agent).header("Accept","application/json").timeout(Duration.ofSeconds(20)).GET().build();
   var res=http.send(req,HttpResponse.BodyHandlers.ofString());
   if(res.statusCode()==404)throw new NoSuchElementException("Player or resource not found");
   if(res.statusCode()!=200)throw new IllegalStateException("Chess.com returned HTTP "+res.statusCode());
   JsonNode data=parse(res.body());
   if(!data.isObject())throw new IllegalStateException("Unexpected API response");
   tx.executeWithoutResult(s->{db.update("DELETE FROM api_cache WHERE cache_key=?",path);db.update("INSERT INTO api_cache VALUES(?,?,?)",path,res.body(),now);
    if(path.equals("leaderboards"))data.fields().forEachRemaining(e->{if(e.getValue().isArray())for(JsonNode p:e.getValue())if(p.has("player_id"))db.update("INSERT INTO snapshots VALUES(?,?,?,?,?,?)",e.getKey(),p.path("player_id").asLong(),p.path("username").asText(),p.path("score").asInt(),p.path("rank").asInt(),now);});});
   return new Result(data,now,false);
  }catch(NoSuchElementException e){throw e;}catch(Exception e){if(e instanceof InterruptedException)Thread.currentThread().interrupt();if(old!=null)return new Result(old.data(),old.fetchedAt(),true);throw new IllegalStateException("Chess.com unavailable: "+e.getMessage());}
 }
 private JsonNode parse(String s){try{return mapper.readTree(s);}catch(Exception e){throw new IllegalStateException("Invalid JSON",e);}}
 @Scheduled(initialDelay=60000,fixedDelay=900000) public void sync(){try{fetch("leaderboards",900000);}catch(Exception e){System.err.println(e.getMessage());}}
 public List<Map<String,Object>> history(String category,String username){return db.queryForList("SELECT captured_at AS captured_at,rating AS rating,player_rank AS player_rank FROM snapshots WHERE category=? AND LOWER(username)=LOWER(?) ORDER BY captured_at DESC LIMIT 100",category,username);}
}
