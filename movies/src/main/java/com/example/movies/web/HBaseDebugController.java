// src/main/java/com/example/movies/web/HBaseDebugController.java
package com.example.movies.web;

import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.Admin;
import org.apache.hadoop.hbase.client.Connection;   // HBase client
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.ResultScanner;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.client.Table;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/debug/hbase")
@ConditionalOnProperty(prefix = "hbase", name = "enabled", havingValue = "true")
public class HBaseDebugController {

    private final Connection connection;

    public HBaseDebugController(Connection connection) {
        this.connection = connection;
    }

    @GetMapping("/ping")
    public Map<String, Object> ping() throws Exception {
        Map<String, Object> out = new HashMap<>();
        TableName tn = TableName.valueOf("mc:movies");

        try (Admin admin = connection.getAdmin()) {
            boolean exists = admin.tableExists(tn);
            out.put("tableExists", exists);

            if (exists) {
                try (Table t = connection.getTable(tn)) {
                    Scan scan = new Scan()
                            .addFamily(Bytes.toBytes("d"))
                            .setLimit(5);

                    List<Map<String, String>> rows = new ArrayList<>();
                    try (ResultScanner rs = t.getScanner(scan)) {
                        for (Result r : rs) {
                            Map<String, String> row = new HashMap<>();
                            row.put("rowkey", Bytes.toString(r.getRow()));
                            byte[] v = r.getValue(Bytes.toBytes("d"), Bytes.toBytes("title"));
                            row.put("title", v == null ? null : Bytes.toString(v));
                            rows.add(row);
                        }
                    }
                    out.put("sample", rows);
                }
            }
        }
        return out;
    }
}
