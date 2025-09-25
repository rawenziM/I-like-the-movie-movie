// src/main/java/com/example/movies/config/HBaseConfig.java
package com.example.movies.config;

import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.client.ConnectionFactory;
import org.apache.hadoop.hbase.client.Connection; // HBase client connection
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HBaseConfig {

  @Value("${hbase.zk.quorum}") private String quorum;
  @Value("${hbase.zk.port}")   private String port;
  @Value("${hbase.zk.parent}") private String parent;

  @Bean
  public org.apache.hadoop.conf.Configuration hbaseConf() {
    org.apache.hadoop.conf.Configuration conf = HBaseConfiguration.create();
    conf.set("hbase.zookeeper.quorum", quorum);
    conf.set("hbase.zookeeper.property.clientPort", port);
    conf.set("zookeeper.znode.parent", parent);
    return conf;
  }

  @Bean(destroyMethod = "close")
  public Connection hbaseConnection(org.apache.hadoop.conf.Configuration conf) throws Exception {
    return ConnectionFactory.createConnection(conf);
  }
}
