package com.example.movies.repo;

import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.Get;
import org.apache.hadoop.hbase.client.Put;
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.Table;
import org.apache.hadoop.hbase.TableName;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Repository
@ConditionalOnProperty(prefix = "hbase", name = "enabled", havingValue = "true")
public class HBaseUserRepository {
    private final Connection conn;
    private final byte[] CF = "d".getBytes(StandardCharsets.UTF_8);

    public HBaseUserRepository(Connection conn) {
        this.conn = conn;
    }

    public void ensureTable() throws Exception {
        // create table programmatically if it doesn't exist to avoid startup failures when seeder runs
        try (var admin = conn.getAdmin()) {
            TableName tn = TableName.valueOf("mc:users");
            if (!admin.tableExists(tn)) {
                var descriptor = org.apache.hadoop.hbase.client.TableDescriptorBuilder.newBuilder(tn)
                        .setColumnFamily(org.apache.hadoop.hbase.client.ColumnFamilyDescriptorBuilder.of("d"))
                        .build();
                admin.createTable(descriptor);
            }
        }
    }

    public void upsert(String username, String bcryptPassword, String role) throws Exception {
        try (Table t = conn.getTable(TableName.valueOf("mc:users"))) {
            Put p = new Put(username.getBytes(StandardCharsets.UTF_8));
            p.addColumn(CF, "pwd".getBytes(StandardCharsets.UTF_8), bcryptPassword.getBytes(StandardCharsets.UTF_8));
            p.addColumn(CF, "role".getBytes(StandardCharsets.UTF_8), role.getBytes(StandardCharsets.UTF_8));
            t.put(p);
        }
    }

    public Optional<UserRow> findByUsername(String username) throws Exception {
        try (Table t = conn.getTable(TableName.valueOf("mc:users"))) {
            Get g = new Get(username.getBytes(StandardCharsets.UTF_8));
            Result r = t.get(g);
            if (r == null || r.isEmpty()) return Optional.empty();
            String pwd = new String(r.getValue(CF, "pwd".getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
            String role = new String(r.getValue(CF, "role".getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
            return Optional.of(new UserRow(username, pwd, role));
        }
    }

    public static record UserRow(String username, String bcryptPassword, String role) {}
}
