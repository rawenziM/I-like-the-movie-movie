package com.example.movies.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.ConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

/**
 * HBase configuration for connection management.
 * Creates and manages HBase Connection bean when enabled.
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "hbase", name = "enabled", havingValue = "true")
public class HBaseConfig {
    
    @Value("${hbase.zookeeper.quorum}")
    private String zookeeperQuorum;
    
    @Value("${hbase.zookeeper.port}")
    private String zookeeperPort;
    
    @Bean
    public org.apache.hadoop.conf.Configuration hbaseConfig() {
        org.apache.hadoop.conf.Configuration config = HBaseConfiguration.create();
        config.set("hbase.zookeeper.quorum", zookeeperQuorum);
        config.set("hbase.zookeeper.property.clientPort", zookeeperPort);
        config.set("zookeeper.znode.parent", "/hbase");
        
        log.info("HBase configuration created - ZK: {}:{}", zookeeperQuorum, zookeeperPort);
        return config;
    }
    
    @Bean
    public Connection hbaseConnection(org.apache.hadoop.conf.Configuration hbaseConfig) throws IOException {
        Connection connection = ConnectionFactory.createConnection(hbaseConfig);
        log.info("HBase connection established");
        return connection;
    }
}