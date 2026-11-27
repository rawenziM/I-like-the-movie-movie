package com.example.movies.service;

import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.Admin;
import org.apache.hadoop.hbase.client.Table;
import org.apache.hadoop.hbase.client.Put;
import org.apache.hadoop.hbase.client.ColumnFamilyDescriptorBuilder;
import org.apache.hadoop.hbase.client.TableDescriptor;
import org.apache.hadoop.hbase.client.TableDescriptorBuilder;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@ConditionalOnProperty(prefix = "hbase", name = "enabled", havingValue = "true")
public class HBaseLogService {
    private final Connection connection;
    private final TableName tableName = TableName.valueOf("app_logs");
    private final byte[] cf = Bytes.toBytes("d");

    public HBaseLogService(Connection connection) {
        this.connection = connection;
        ensureTable();
    }

    private void ensureTable() {
        try (Admin admin = connection.getAdmin()) {
            if (!admin.tableExists(tableName)) {
                TableDescriptor td = TableDescriptorBuilder.newBuilder(tableName)
                        .setColumnFamily(ColumnFamilyDescriptorBuilder.of(cf))
                        .build();
                admin.createTable(td);
            }
        } catch (Exception e) {
            System.err.println("HBase tablo kontrolü başarısız: " + e.getMessage());
        }
    }

    public void writeLog(String level, String message) {
        try (Table table = connection.getTable(tableName)) {
            String rowKey = Instant.now().toEpochMilli() + "#" + java.util.UUID.randomUUID();
            Put p = new Put(Bytes.toBytes(rowKey));
            p.addColumn(cf, Bytes.toBytes("level"), Bytes.toBytes(level));
            p.addColumn(cf, Bytes.toBytes("msg"), Bytes.toBytes(message));
            p.addColumn(cf, Bytes.toBytes("ts"), Bytes.toBytes(Instant.now().toString()));
            table.put(p);
        } catch (Exception e) {
            System.err.println("HBase log yazma hatası: " + e.getMessage());
        }
    }
}
