package com.example.lab4;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

@Repository
public class ReportRepository {
    private static final String SELECT_REPORT = "SELECT c.id, c.r, c.created_at, c.total_points, c.both_hit,"
            + " c.both_miss, c.became_hit, c.became_miss,"
            + " va.id AS a_id, va.number AS a_number, va.offset_x AS a_dx, va.offset_y AS a_dy, va.angle_deg AS a_angle,"
            + " vb.id AS b_id, vb.number AS b_number, vb.offset_x AS b_dx, vb.offset_y AS b_dy, vb.angle_deg AS b_angle"
            + " FROM comparison_report c"
            + " JOIN area_version va ON va.id = c.version_a_id"
            + " JOIN area_version vb ON vb.id = c.version_b_id";

    private static final RowMapper<AreaVersionInfo> VERSION = (rs, i) -> new AreaVersionInfo(
            rs.getLong("id"), rs.getInt("number"), rs.getDouble("offset_x"), rs.getDouble("offset_y"),
            rs.getDouble("angle_deg"));

    private static final RowMapper<Report> REPORT = (rs, i) -> new Report(
            rs.getLong("id"),
            new AreaVersionInfo(rs.getLong("a_id"), rs.getInt("a_number"), rs.getDouble("a_dx"),
                    rs.getDouble("a_dy"), rs.getDouble("a_angle")),
            new AreaVersionInfo(rs.getLong("b_id"), rs.getInt("b_number"), rs.getDouble("b_dx"),
                    rs.getDouble("b_dy"), rs.getDouble("b_angle")),
            rs.getDouble("r"), rs.getTimestamp("created_at").toLocalDateTime(), rs.getInt("total_points"),
            rs.getInt("both_hit"), rs.getInt("both_miss"), rs.getInt("became_hit"), rs.getInt("became_miss"));

    private final JdbcTemplate jdbc;

    public ReportRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<AreaVersionInfo> findVersions() {
        return jdbc.query("SELECT id, number, offset_x, offset_y, angle_deg FROM area_version ORDER BY number",
                VERSION);
    }

    public Optional<AreaVersionInfo> findVersion(long id) {
        return jdbc.query("SELECT id, number, offset_x, offset_y, angle_deg FROM area_version WHERE id = ?",
                VERSION, id).stream().findFirst();
    }

    public long insertReport(long userId, AreaVersionInfo a, AreaVersionInfo b, double r, int[] counts) {
        Long id = jdbc.queryForObject("INSERT INTO comparison_report (user_id, version_a_id, version_b_id, r,"
                        + " created_at, total_points, both_hit, both_miss, became_hit, became_miss)"
                        + " VALUES (?, ?, ?, ?, now(), ?, ?, ?, ?, ?) RETURNING id", Long.class,
                userId, a.id(), b.id(), r, counts[0] + counts[1] + counts[2] + counts[3],
                counts[0], counts[1], counts[2], counts[3]);
        return Objects.requireNonNull(id);
    }

    public void insertPoints(long reportId, List<ChangedPoint> points) {
        jdbc.batchUpdate("INSERT INTO report_point (report_id, x, y, hit_a, hit_b) VALUES (?, ?, ?, ?, ?)",
                points, points.size(), (ps, p) -> {
                    ps.setLong(1, reportId);
                    ps.setDouble(2, p.x());
                    ps.setDouble(3, p.y());
                    ps.setBoolean(4, p.hitA());
                    ps.setBoolean(5, p.hitB());
                });
    }

    public List<Report> findReports(long userId) {
        return jdbc.query(SELECT_REPORT + " WHERE c.user_id = ? ORDER BY c.created_at DESC, c.id DESC",
                REPORT, userId);
    }

    public Optional<Report> findReport(long id, long userId) {
        return jdbc.query(SELECT_REPORT + " WHERE c.id = ? AND c.user_id = ?", REPORT, id, userId)
                .stream().findFirst();
    }

    public List<ChangedPoint> findPoints(long reportId) {
        return jdbc.query("SELECT x, y, hit_a, hit_b FROM report_point WHERE report_id = ? ORDER BY x, y",
                (rs, i) -> new ChangedPoint(rs.getDouble("x"), rs.getDouble("y"), rs.getBoolean("hit_a"),
                        rs.getBoolean("hit_b")), reportId);
    }

    public ReportStats stats(long userId) {
        return jdbc.queryForObject("SELECT COALESCE(SUM(total_points), 0), COALESCE(SUM(became_hit), 0),"
                        + " COALESCE(SUM(became_miss), 0) FROM comparison_report WHERE user_id = ?",
                (rs, i) -> new ReportStats(rs.getLong(1), rs.getLong(2), rs.getLong(3)), userId);
    }

    public Optional<LocalDateTime> lastCleanup(long userId) {
        return jdbc.query("SELECT cleared_at FROM report_cleanup WHERE user_id = ?",
                (rs, i) -> rs.getTimestamp(1).toLocalDateTime(), userId).stream().findFirst();
    }

    public void deleteReports(long userId) {
        jdbc.update("DELETE FROM comparison_report WHERE user_id = ?", userId);
        jdbc.update("INSERT INTO report_cleanup (user_id, cleared_at) VALUES (?, ?)"
                        + " ON CONFLICT (user_id) DO UPDATE SET cleared_at = EXCLUDED.cleared_at",
                userId, Timestamp.valueOf(LocalDateTime.now()));
    }
}
