package com.iotplatform.datacollection.infrastructure.timeseries;

import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.datacollection.domain.entity.DeviceEvent;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ClickHouse 时序数据库适配器
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@Component("clickhouseAdapter")
public class ClickHouseAdapter implements TimeSeriesAdapter {

    @Value("${timeseries.clickhouse.url:jdbc:clickhouse://localhost:8123/default}")
    private String url;

    @Value("${timeseries.clickhouse.username:default}")
    private String username;

    @Value("${timeseries.clickhouse.password:Abc123456}")
    private String password;

    @PostConstruct
    public void init() {
        log.info("ClickHouse datasource: url={}, username={}, passwordSet={}",
                url, username, password != null && !password.isEmpty());
    }

    private static final String TABLE_NAME = "device_data";

    private static final String EVENT_TABLE_NAME = "device_event";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /** 统一时区：Asia/Shanghai(UTC+8)，与设备&浏览器一致 */
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private LocalDateTime now() {
        return ZonedDateTime.now(ZONE).toLocalDateTime();
    }

    @Override
    public void insert(DeviceData data) {
        String sql = String.format(
            "INSERT INTO %s (id, device_id, device_code, product_id, tenant_id, data_type, data_value, unit, event_time, create_time) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            TABLE_NAME
        );

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, data.getId() != null ? data.getId() : IdGenerator.nextIdStr());
            stmt.setString(2, data.getDeviceId());
            stmt.setString(3, data.getDeviceCode());
            stmt.setString(4, data.getProductId());
            stmt.setLong(5, data.getTenantId() != null ? data.getTenantId() : 1L);
            stmt.setString(6, data.getDataType());
            stmt.setString(7, data.getDataValue());
            stmt.setString(8, data.getUnit());
            stmt.setString(9, formatDateTime(data.getEventTime()));
            stmt.setString(10, formatDateTime(data.getCreateTime() != null ? data.getCreateTime() : now()));

            stmt.executeUpdate();
            log.debug("ClickHouse insert success: deviceId={}, dataType={}", data.getDeviceId(), data.getDataType());
        } catch (SQLException e) {
            log.error("ClickHouse insert failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to insert data to ClickHouse", e);
        }
    }

    @Override
    public void batchInsert(List<DeviceData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }

        String sql = String.format(
            "INSERT INTO %s (id, device_id, device_code, product_id, tenant_id, data_type, data_value, unit, event_time, create_time) VALUES ",
            TABLE_NAME
        );

        StringBuilder values = new StringBuilder();
        for (int i = 0; i < dataList.size(); i++) {
            DeviceData data = dataList.get(i);
            if (i > 0) {
                values.append(", ");
            }
            values.append("('")
                    .append(data.getId() != null ? data.getId() : IdGenerator.nextIdStr()).append("', '")
                    .append(data.getDeviceId()).append("', '")
                    .append(data.getDeviceCode()).append("', '")
                    .append(data.getProductId()).append("', ")
                    .append(data.getTenantId() != null ? data.getTenantId() : 1L).append(", '")
                    .append(data.getDataType()).append("', '")
                    .append(data.getDataValue()).append("', '")
                    .append(data.getUnit()).append("', '")
                    .append(formatDateTime(data.getEventTime())).append("', '")
                    .append(formatDateTime(data.getCreateTime() != null ? data.getCreateTime() : now()))
                    .append("')");
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql + values.toString());
            log.info("ClickHouse batch insert success: count={}", dataList.size());
        } catch (SQLException e) {
            log.error("ClickHouse batch insert failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to batch insert data to ClickHouse", e);
        }
    }

    @Override
    public List<DeviceData> query(String deviceId, LocalDateTime start, LocalDateTime end) {
        // 用 Statement 拼接 SQL 替代 PreparedStatement：
        // clickhouse-jdbc 0.6.0 的 SqlBasedPreparedStatement 对 DateTime64 列做参数绑定时会 Query failed
        String sql = String.format(
            "SELECT id, device_id, device_code, product_id, tenant_id, data_type, data_value, unit, event_time, create_time " +
            "FROM %s WHERE device_id = '%s' AND create_time >= '%s' AND create_time <= '%s' ORDER BY create_time DESC",
            TABLE_NAME, escapeSql(deviceId), formatDateTime(start), formatDateTime(end)
        );

        List<DeviceData> result = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                DeviceData data = new DeviceData();
                data.setId(rs.getString("id"));
                data.setDeviceId(rs.getString("device_id"));
                data.setDeviceCode(rs.getString("device_code"));
                data.setProductId(rs.getString("product_id"));
                data.setTenantId(rs.getLong("tenant_id"));
                data.setDataType(rs.getString("data_type"));
                data.setDataValue(rs.getString("data_value"));
                data.setUnit(rs.getString("unit"));
                data.setEventTime(parseDateTime(rs.getString("event_time")));
                data.setCreateTime(parseDateTime(rs.getString("create_time")));
                result.add(data);
            }
        } catch (SQLException e) {
            log.error("ClickHouse query failed, sql={}, error={}", sql, e.getMessage(), e);
            throw new RuntimeException("Failed to query data from ClickHouse", e);
        }

        return result;
    }

    @Override
    public void createTableIfNotExists() {
        String sql = String.format(
            "CREATE TABLE IF NOT EXISTS %s (" +
            "  id String," +
            "  device_id String," +
            "  device_code String," +
            "  product_id String," +
            "  tenant_id UInt64," +
            "  data_type String," +
            "  data_value String," +
            "  unit String," +
            "  event_time DateTime64(3)," +
            "  create_time DateTime64(3)" +
            ") ENGINE = MergeTree() " +
            "ORDER BY (device_id, event_time)",
            TABLE_NAME
        );

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            log.info("ClickHouse table created or already exists: {}", TABLE_NAME);
        } catch (SQLException e) {
            log.error("ClickHouse create table failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create table in ClickHouse", e);
        }
    }

    @Override
    public List<DeviceEvent> queryEvent(String deviceId, LocalDateTime start, LocalDateTime end, String severity) {
        // 用 Statement 拼接替代 PreparedStatement,同 query() 原因
        StringBuilder sql = new StringBuilder(
            "SELECT id, device_id, event_id, event_name, event_type, severity, message, params, event_time, create_time " +
            "FROM " + EVENT_TABLE_NAME + " WHERE device_id = '" + escapeSql(deviceId) +
            "' AND create_time >= '" + formatDateTime(start) + "' AND create_time <= '" + formatDateTime(end) + "'"
        );
        if (severity != null && !severity.isEmpty()) {
            sql.append(" AND severity = '").append(escapeSql(severity)).append("'");
        }
        sql.append(" ORDER BY create_time DESC LIMIT 500");

        List<DeviceEvent> result = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {

            while (rs.next()) {
                DeviceEvent event = new DeviceEvent();
                event.setId(rs.getString("id"));
                event.setDeviceId(rs.getString("device_id"));
                event.setEventId(rs.getString("event_id"));
                event.setEventName(rs.getString("event_name"));
                event.setEventType(rs.getString("event_type"));
                event.setSeverity(rs.getString("severity"));
                event.setMessage(rs.getString("message"));
                event.setParams(rs.getString("params"));
                event.setEventTime(parseDateTime(rs.getString("event_time")));
                event.setCreateTime(parseDateTime(rs.getString("create_time")));
                result.add(event);
            }
        } catch (SQLException e) {
            log.error("ClickHouse queryEvent failed, sql={}, error={}", sql, e.getMessage(), e);
            throw new RuntimeException("Failed to query event from ClickHouse", e);
        }
        return result;
    }

    @Override
    public String getType() {
        return "clickhouse";
    }

    // ===== 设备事件 =====

    @Override
    public void insertEvent(DeviceEvent event) {
        batchInsertEvent(List.of(event));
    }

    @Override
    public void batchInsertEvent(List<DeviceEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        String sql = String.format(
            "INSERT INTO %s (id, device_id, event_id, event_name, event_type, severity, message, params, event_time, create_time) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            EVENT_TABLE_NAME
        );

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (DeviceEvent event : events) {
                stmt.setString(1, event.getId() != null ? event.getId() : IdGenerator.nextIdStr());
                stmt.setString(2, nz(event.getDeviceId()));
                stmt.setString(3, nz(event.getEventId()));
                stmt.setString(4, nz(event.getEventName()));
                stmt.setString(5, nz(event.getEventType()));
                stmt.setString(6, nz(event.getSeverity()));
                stmt.setString(7, nz(event.getMessage()));
                stmt.setString(8, nz(event.getParams()));
                stmt.setString(9, formatDateTime(event.getEventTime()));
                stmt.setString(10, formatDateTime(event.getCreateTime() != null ? event.getCreateTime() : now()));
                stmt.addBatch();
            }
            stmt.executeBatch();
            log.info("ClickHouse batch insert event success: count={}", events.size());
        } catch (SQLException e) {
            log.error("ClickHouse batch insert event failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to batch insert event to ClickHouse", e);
        }
    }

    @Override
    public void createEventTableIfNotExists() {
        String sql = String.format(
            "CREATE TABLE IF NOT EXISTS %s (" +
            "  id String," +
            "  device_id String," +
            "  event_id String," +
            "  event_name String," +
            "  event_type String," +
            "  severity String," +
            "  message String," +
            "  params String," +
            "  event_time DateTime64(3)," +
            "  create_time DateTime64(3)" +
            ") ENGINE = MergeTree() " +
            "ORDER BY (device_id, event_time)",
            EVENT_TABLE_NAME
        );

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            log.info("ClickHouse table created or already exists: {}", EVENT_TABLE_NAME);
        } catch (SQLException e) {
            log.error("ClickHouse create event table failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create event table in ClickHouse", e);
        }
    }

    /**
     * 转义 ClickHouse 字符串中的单引号（Statement 拼接用）
     */
    private String escapeSql(String s) {
        return s != null ? s.replace("'", "\\'") : "";
    }

    private String nz(String s) {
        return s != null ? s : "";
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return now().format(FORMATTER);
        }
        return dateTime.format(FORMATTER);
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
}