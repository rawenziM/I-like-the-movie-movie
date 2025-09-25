package com.example.movies.HbaseClient;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.util.Bytes;

public class HBaseClientExample {

    private static final String TABLE = "mc:movies";
    private static final byte[] CF_D = Bytes.toBytes("d");
    private static final byte[] Q_TITLE = Bytes.toBytes("title");

    public static void main(String[] args) {
        Configuration conf = HBaseConfiguration.create();
        conf.set("hbase.zookeeper.quorum", "192.168.213.3");
        conf.set("hbase.zookeeper.property.clientPort", "2181");
        conf.set("zookeeper.znode.parent", "/hbase");
        conf.setInt("hbase.client.operation.timeout", 30000);
        conf.setInt("hbase.rpc.timeout", 30000);

        try (Connection connection = ConnectionFactory.createConnection(conf)) {
            scanAll(connection);
            // readOne(connection, "m#000001"); // gerekirse tek satır oku
        } catch (Exception e) {
            System.err.println("HBase bağlantı/okuma hatası:");
            e.printStackTrace();
        }
    }

    private static void scanAll(Connection connection) throws Exception {
        TableName tn = TableName.valueOf(TABLE);
        try (Table table = connection.getTable(tn)) {
            Scan scan = new Scan()
                    .addFamily(CF_D)        // sadece 'd' aile
                    .setCaching(100)        // RS başına batch
                    .setBatch(100)
                    .setReadType(Scan.ReadType.PREAD)
                    .setLimit(Integer.MAX_VALUE); // tüm satırlar

            try (ResultScanner rs = table.getScanner(scan)) {
                int count = 0;
                for (Result r : rs) {
                    String rowKey = Bytes.toString(r.getRow());
                    byte[] v = r.getValue(CF_D, Q_TITLE);
                    String title = v == null ? "(title yok)" : Bytes.toString(v);
                    System.out.println(rowKey + " => " + title);
                    count++;
                }
                System.out.println("Toplam kayıt: " + count);
            }
        }
    }

    @SuppressWarnings("unused")
    private static void readOne(Connection connection, String rowKey) throws Exception {
        try (Table table = connection.getTable(TableName.valueOf(TABLE))) {
            Get get = new Get(Bytes.toBytes(rowKey)).addFamily(CF_D);
            Result r = table.get(get);
            if (r == null || r.isEmpty()) {
                System.out.println(rowKey + " bulunamadı.");
                return;
            }
            String title = Bytes.toString(r.getValue(CF_D, Q_TITLE));
            System.out.println(rowKey + " => " + title);
        }
    }
}
