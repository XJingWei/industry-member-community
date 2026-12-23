package dev.samples.network;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.http.HttpStatus.*;

@RestController
@CrossOrigin(origins="http://127.0.0.1:4189")
@RequestMapping("/api")
public class MemberApi {
    private final JdbcTemplate db;

    public MemberApi(JdbcTemplate db) {
        this.db = db;
    }

    record Member(String id,String name,String expertise) {}
    record Group(String code,List<String> topics,List<Member> members) {}
    record Draft(@NotBlank String member,@NotNull @Pattern(regexp="need|offer") String kind,
                 @NotBlank String topic,@NotBlank @Size(max=160) String body) {}
    record Entry(long id,String member,String kind,String topic,String body,boolean closed) {}
    record Match(Entry item,List<Entry> matches) {}
    record Board(List<String> topics,List<Member> directory,List<Match> listings) {}

    private static final List<Group> GROUPS = List.of(
        new Group("factory",List.of("打样","包装"),List.of(
            new Member("lin","林禾","产品设计"),new Member("yu","余江","金属加工"))),
        new Group("tour",List.of("研学","住宿"),List.of(
            new Member("lin","林禾","路线策划"),new Member("shan","山野","民宿运营"),
            new Member("yu","余江","自然教育"))),
        new Group("alumni",List.of("实习","分享会"),List.of(
            new Member("lin","林禾","职业辅导"),new Member("yu","余江","视觉设计")))
    );

    private Group group(String org) {
        return GROUPS.stream().filter(g -> g.code.equals(org)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND,"组织不存在"));
    }

    private void requireMember(Group g,String member) {
        if (g.members.stream().noneMatch(m -> m.id.equals(member)))
            throw new ResponseStatusException(FORBIDDEN,"当前成员不在该组织内");
    }

    @GetMapping("/{org}/board")
    public Board board(@PathVariable String org,@RequestParam(defaultValue="") String q) {
        Group g = group(org);
        var directory = g.members.stream().filter(m -> (m.name+m.expertise).contains(q.strip())).toList();
        var all = db.query("""
            SELECT id,member,kind,topic,body,closed FROM listings WHERE org=? ORDER BY closed, id DESC
            """, (rs,i) -> new Entry(rs.getLong(1),rs.getString(2),rs.getString(3),
                rs.getString(4),rs.getString(5),rs.getBoolean(6)),org);
        var listings = all.stream().map(a -> new Match(a, a.closed ? List.of() : all.stream()
            .filter(b -> !b.closed && !a.member.equals(b.member) && !a.kind.equals(b.kind)
                && a.topic.equals(b.topic)).toList())).toList();
        return new Board(g.topics,directory,listings);
    }

    @PostMapping("/{org}/listings")
    @ResponseStatus(CREATED)
    public void publish(@PathVariable String org,@RequestBody @Valid Draft draft) {
        Group g = group(org);
        requireMember(g,draft.member);
        if (!g.topics.contains(draft.topic))
            throw new ResponseStatusException(BAD_REQUEST,"请选择本组织的分类");
        db.update("INSERT INTO listings(org,member,kind,topic,body) VALUES(?,?,?,?,?)",
            org,draft.member,draft.kind,draft.topic,draft.body.strip());
    }

    @PostMapping("/{org}/listings/{id}/close")
    public void close(@PathVariable String org,@PathVariable long id,@RequestParam String member) {
        requireMember(group(org),member);
        if (db.update("UPDATE listings SET closed=TRUE WHERE org=? AND id=? AND member=? AND closed=FALSE",
                org,id,member)!=1)
            throw new ResponseStatusException(CONFLICT,"请核对所属组织、发布人和当前状态");
    }
}
