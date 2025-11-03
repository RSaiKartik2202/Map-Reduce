import java.io.IOException;
import java.util.Random;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.fs.FileSystem;
import java.io.BufferedReader;
import java.io.FileReader;

public class map_only_program
{
	private static final String fileName="long-doc.txt";
    private static final int avgLineSize=165;
    
    private static long totalLinesEstimate() throws IOException
    {
        Configuration conf=new Configuration();
        FileSystem fs=FileSystem.get(conf);
        Path path=new Path(fileName);
        long sizeOfFile=fs.getFileStatus(path).getLen();
        return sizeOfFile/avgLineSize;
    }
    
    public static class DocIdMapper extends Mapper<LongWritable,Text,NullWritable,Text>
    {
        private int expectedUniqueDocs;
        private Random random;
        
        private static final int[] docSizes={1000,5000,10000,15000};
        private static final double[] cumulativeProbabilities={1.0/31.0,6.0/31.0,16.0/31.0,31.0/31.0};
        private int[][] docIdRanges;

        protected void setup(Context context)throws IOException,InterruptedException
        {
            Configuration conf=context.getConfiguration();
            expectedUniqueDocs=conf.getInt("expected.unique.docs",1800);
            
            docIdRanges=new int[4][2];
            int start=1;
            int end;
            for(int i=0;i<4;i++)
            {
            	if(i==3)
            	{
            		end=expectedUniqueDocs;
            	}
            	else
            	{
            		end=start+(int)(expectedUniqueDocs/4);
            	}
            	
            	docIdRanges[i][0]=start;
            	docIdRanges[i][1]=end;
            	start=end+1;
            	
            }
            
            random=new Random();
        }

        protected void map(LongWritable key,Text value,Context context)throws IOException,InterruptedException
        {
        	int rangeIndex=pickDocRange();
            int documentId=random.nextInt(docIdRanges[rangeIndex][1]-docIdRanges[rangeIndex][0])+docIdRanges[rangeIndex][0];
            
            String lineWithDocId=value.toString()+" doc"+documentId;
            context.write(NullWritable.get(),new Text(lineWithDocId));
        }
        
        private int pickDocRange()
        {
        	double randomNumber=random.nextDouble();
        	
        	for(int i=0;i<cumulativeProbabilities.length;i++)
        	{
        		if(randomNumber<cumulativeProbabilities[i])
        		{
        			return i;
        		}
        	}
        	return 0;
        }
    }
    

    public static void main(String[] args)throws Exception
    {
        
        long totalLines=0;
        try
        {
            totalLines=totalLinesEstimate();
        }
        catch(Exception e)
        {
            System.out.println("Failed to estimate the total number of lines in program.");
        }

        
        int[] docSizes={1000,5000,10000,15000};
		int sumOfDocSizes=0;
		for(int val:docSizes)
		    sumOfDocSizes+=val;
		int meanDocSize=sumOfDocSizes/docSizes.length;
        int expectedUniqueDocs=(int)(totalLines/(long)meanDocSize);

        Configuration conf=new Configuration();
        conf.setInt("expected.unique.docs",expectedUniqueDocs);

        Job job=Job.getInstance(conf,"Document ID Assigner");
        job.setJarByClass(map_only_program.class);
        job.setMapperClass(DocIdMapper.class);
        job.setNumReduceTasks(0);
        job.setOutputKeyClass(NullWritable.class);
        job.setOutputValueClass(Text.class);
        FileInputFormat.addInputPath(job,new Path(args[0]));
        FileOutputFormat.setOutputPath(job,new Path(args[1]));

		long startTime=System.currentTimeMillis();
        boolean success=job.waitForCompletion(true);
        long endTime=System.currentTimeMillis();
        System.out.println("Execution time:"+(endTime-startTime)+"ms");
        System.exit(success?0:1);
    }
}

