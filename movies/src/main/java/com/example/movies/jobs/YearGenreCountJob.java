package com.example.movies.jobs;

import java.io.IOException;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.client.Put;
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.mapreduce.TableMapReduceUtil;
import org.apache.hadoop.hbase.mapreduce.TableMapper;
import org.apache.hadoop.hbase.mapreduce.TableReducer;
import org.apache.hadoop.hbase.io.ImmutableBytesWritable;
import org.apache.hadoop.hbase.util.Bytes;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;

public class YearGenreCountJob {
  private static final byte[] CF_D = Bytes.toBytes("d");
  private static final byte[] Q_YEAR = Bytes.toBytes("year");
  private static final byte[] Q_GENRE = Bytes.toBytes("genre");
  private static final byte[] CF_S = Bytes.toBytes("s");

  // Mapper: HBase 2.x -> TableMapper kullan
  public static class M extends TableMapper<Text, IntWritable> {
    private static final IntWritable ONE = new IntWritable(1);
    private final Text out = new Text();

    @Override
    protected void map(ImmutableBytesWritable row, Result r, Context ctx) throws IOException, InterruptedException {
      byte[] yb = r.getValue(CF_D, Q_YEAR);
      byte[] gb = r.getValue(CF_D, Q_GENRE);
      if (yb == null || gb == null) return;

      String year = Bytes.toString(yb).trim();
      String[] genres = Bytes.toString(gb).split("\\s*,\\s*");
      for (String g : genres) {
        if (g.isEmpty()) continue;
        String slug = g.toLowerCase().replaceAll("[^a-z0-9]+", "_");
        out.set(year + "|" + slug);
        ctx.write(out, ONE);
      }
    }
  }

  // Reducer: TableReducer ile Put yaz
  public static class R extends TableReducer<Text, IntWritable, ImmutableBytesWritable> {
    @Override
    protected void reduce(Text key, Iterable<IntWritable> vals, Context ctx) throws IOException, InterruptedException {
      int sum = 0; for (IntWritable v : vals) sum += v.get();

      String[] p = key.toString().split("\\|", 2);
      String rowKey = "y#" + p[0] + "#" + p[1];

      Put put = new Put(Bytes.toBytes(rowKey));
      put.addColumn(CF_S, Bytes.toBytes("count"), Bytes.toBytes(sum));

      ctx.write(new ImmutableBytesWritable(Bytes.toBytes(rowKey)), put);
    }
  }

  public static void main(String[] args) throws Exception {
    Configuration conf = HBaseConfiguration.create();
    conf.set("hbase.zookeeper.quorum", "192.168.213.3");   // kendi IP
    conf.set("hbase.zookeeper.property.clientPort", "2181");
    conf.set("zookeeper.znode.parent", "/hbase");

    Job job = Job.getInstance(conf, "year-genre-count");

    Scan scan = new Scan()
        .addColumn(CF_D, Q_YEAR)
        .addColumn(CF_D, Q_GENRE);
    scan.setCaching(500);
    scan.setCacheBlocks(false);

    TableMapReduceUtil.initTableMapperJob(
        "mc:movies", scan, M.class, Text.class, IntWritable.class, job);
    TableMapReduceUtil.initTableReducerJob(
        "mc:stats", R.class, job);

    job.setNumReduceTasks(1);
    System.exit(job.waitForCompletion(true) ? 0 : 1);
  }
}
