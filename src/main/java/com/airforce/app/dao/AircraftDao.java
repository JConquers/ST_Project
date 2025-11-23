package com.airforce.app.dao;

import com.airforce.app.model.Aircraft;
import com.airforce.app.model.Chopper;
import com.airforce.app.model.Fighter;
import com.airforce.app.model.Reconnaissance;
import com.airforce.app.model.Transport;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AircraftDao {
    private final DataSource ds;

    public AircraftDao(DataSource ds) {
        this.ds = ds;
    }

    public void initSchema() throws SQLException {
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            for (String stmt : InitScript.SQL.split(";")) {
                if (stmt.trim().isEmpty())
                    continue;
                s.execute(stmt);
            }
        }
    }

    public void save(Aircraft a) throws SQLException {
        try (Connection c = ds.getConnection()) {
            String upsert = """
                        INSERT INTO aircraft(
                            aid, type, max_time_between_overhaul, flight_hours, base_code, number_of_overhauls_done
                        )
                        VALUES (?, ?, ?, ?, ?, ?)
                        ON DUPLICATE KEY UPDATE
                            flight_hours = VALUES(flight_hours),
                            base_code = VALUES(base_code),
                            number_of_overhauls_done = VALUES(number_of_overhauls_done),
                            max_time_between_overhaul = VALUES(max_time_between_overhaul)
                    """;
            try (PreparedStatement ps = c.prepareStatement(upsert)) {
                ps.setString(1, a.getAid());
                ps.setString(2, a.getType());
                ps.setLong(3, a.getMaxTimeBetweenOverhaul());
                ps.setLong(4, a.getFlightHours());
                ps.setString(5, a.getBaseCode());
                ps.setInt(6, a.getNumberOfOverhaulsDone());
                ps.executeUpdate();
            }
            // ---- insert into subtype table ----
            switch (a.getType()) {
                case "Fighter" -> {
                    String sql = """
                                INSERT INTO fighter_details(aid, has_afterburner)
                                VALUES(?, ?)
                                ON DUPLICATE KEY UPDATE has_afterburner = VALUES(has_afterburner)
                            """;
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setString(1, a.getAid());
                        ps.setBoolean(2, ((Fighter) a).hasAfterburner());
                        ps.executeUpdate();
                    }
                }

                case "Transport" -> {
                    String sql = """
                                INSERT INTO transport_details(aid, payload_capacity_kg)
                                VALUES(?, ?)
                                ON DUPLICATE KEY UPDATE payload_capacity_kg = VALUES(payload_capacity_kg)
                            """;
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setString(1, a.getAid());
                        ps.setInt(2, ((Transport) a).getPayloadCapacityKg());
                        ps.executeUpdate();
                    }
                }

                case "Chopper" -> {
                    String sql = """
                                INSERT INTO chopper_details(aid, has_rotor_escape_system)
                                VALUES(?, ?)
                                ON DUPLICATE KEY UPDATE has_rotor_escape_system = VALUES(has_rotor_escape_system)
                            """;
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setString(1, a.getAid());
                        ps.setBoolean(2, ((Chopper) a).hasRotorEscapeSystem());
                        ps.executeUpdate();
                    }
                }

                case "Reconnaissance" -> {
                    String sql = """
                                INSERT INTO reconnaissance_details(aid, has_stealth)
                                VALUES(?, ?)
                                ON DUPLICATE KEY UPDATE has_stealth = VALUES(has_stealth)
                            """;
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setString(1, a.getAid());
                        ps.setBoolean(2, ((Reconnaissance) a).hasStealth());
                        ps.executeUpdate();
                    }
                }
            }
        }
    }

    public List<Aircraft> findByBaseCode(String baseCode) throws SQLException {
        List<Aircraft> out = new ArrayList<>();
        try (Connection c = ds.getConnection()) {
            String sql = "SELECT aid, type, flight_hours FROM aircraft WHERE base_code = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, baseCode);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String aid = rs.getString(1);
                        String type = rs.getString(2);
                        long fh = rs.getLong(3);
                        Aircraft a;
                        if ("Fighter".equals(type))
                            a = new Fighter(aid, 2, 1000, true);
                        else if ("Transport".equals(type))
                            a = new Transport(aid, 2, 1000, 2000);
                        else
                            a = new Fighter(aid, 2, 1000, true);
                        if (fh > 0)
                            a.addFlightHours(fh);
                        out.add(a);
                    }
                }
            }
        }
        return out;
    }

    private Aircraft createWithSubtypeDetails(Connection c, String aid, String type, long maxTimeBetweenOverhaulHours)
            throws SQLException {
        return switch (type) {
            case "Fighter" -> {
                String q = "SELECT has_afterburner FROM fighter_details WHERE aid = ?";
                try (PreparedStatement ps = c.prepareStatement(q)) {
                    ps.setString(1, aid);
                    ResultSet rs = ps.executeQuery();
                    boolean ab = rs.next() && rs.getBoolean(1);
                    yield new Fighter(aid, 2, maxTimeBetweenOverhaulHours, ab);
                }
            }

            case "Transport" -> {
                String q = "SELECT payload_capacity_kg FROM transport_details WHERE aid = ?";
                try (PreparedStatement ps = c.prepareStatement(q)) {
                    ps.setString(1, aid);
                    ResultSet rs = ps.executeQuery();
                    int payload = rs.next() ? rs.getInt(1) : 0;
                    yield new Transport(aid, 2, maxTimeBetweenOverhaulHours, payload);
                }
            }

            case "Chopper" -> {
                String q = "SELECT has_rotor_escape_system FROM chopper_details WHERE aid = ?";
                try (PreparedStatement ps = c.prepareStatement(q)) {
                    ps.setString(1, aid);
                    ResultSet rs = ps.executeQuery();
                    boolean rotor = rs.next() && rs.getBoolean(1);
                    yield new Chopper(aid, 1, maxTimeBetweenOverhaulHours, rotor);
                }
            }

            case "Reconnaissance" -> {
                String q = "SELECT has_stealth FROM reconnaissance_details WHERE aid = ?";
                try (PreparedStatement ps = c.prepareStatement(q)) {
                    ps.setString(1, aid);
                    ResultSet rs = ps.executeQuery();
                    boolean stealth = rs.next() && rs.getBoolean(1);
                    yield new Reconnaissance(aid, 2, maxTimeBetweenOverhaulHours, stealth);
                }
            }

            default -> throw new IllegalStateException("Unknown aircraft type: " + type);
        };
    }

    public List<Aircraft> findFullByBaseCode(String baseCode) throws SQLException {
        List<Aircraft> out = new ArrayList<>();

        try (Connection c = ds.getConnection()) {

            String sql = """
                        SELECT aid, type, max_time_between_overhaul,flight_hours, base_code
                        FROM aircraft
                        WHERE base_code = ?
                    """;

            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, baseCode);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String aid = rs.getString("aid");
                        String type = rs.getString("type");
                        long fh = rs.getLong("flight_hours");
                        long maxTimeBetweenOverhaulHours = rs.getLong("max_time_between_overhaul");
                        String base = rs.getString("base_code");

                        Aircraft a = createWithSubtypeDetails(c, aid, type, maxTimeBetweenOverhaulHours);
                        if (fh > 0)
                            a.addFlightHours(fh);
                        a.setBaseCode(base);

                        out.add(a);
                    }
                }
            }
        }
        return out;
    }

    public void assignToBase(String aid, String baseCode) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c.prepareStatement("UPDATE aircraft SET base_code = ? WHERE aid = ?")) {
            ps.setString(1, baseCode);
            ps.setString(2, aid);
            ps.executeUpdate();
        }
    }

    public Aircraft findByAid(String aid) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c
                        .prepareStatement(
                                "SELECT aid, type, max_time_between_overhaul, flight_hours , base_code, number_of_overhauls_done FROM aircraft WHERE aid = ?")) {
            ps.setString(1, aid);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                String type = rs.getString(2);
                long maxTimeBetweenOverhaulHours = rs.getLong(3);
                long fh = rs.getLong(4);

                String baseCode = rs.getString("base_code");
                int numOfOverhaulsDone = rs.getInt(6);

                Aircraft a = createWithSubtypeDetails(c, aid, type, maxTimeBetweenOverhaulHours);
                a.setNumberOfOverhaulsDone(numOfOverhaulsDone); // set number of overhauls done till moment

                if (fh > 0)
                    a.addFlightHours(fh);
                a.setBaseCode(baseCode);
                return a;
            }
        }
    }
}